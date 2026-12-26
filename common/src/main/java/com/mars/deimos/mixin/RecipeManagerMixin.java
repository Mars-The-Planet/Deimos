package com.mars.deimos.mixin;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mars.deimos.datagen.AppendingHolderLookup;
import com.mars.deimos.datagen.DeimosRecipeGenerator;
import com.mars.deimos.datagen.DeimosRecipeHolders;
import com.mars.deimos.datagen.DeimosRecipeProvider;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.crafting.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

import static com.mars.deimos.Constants.LOG;

@Mixin(value = RecipeManager.class, priority = 1050)
public class RecipeManagerMixin {

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/RecipeMap;create(Lnet/minecraft/core/HolderLookup;)Lnet/minecraft/world/item/crafting/RecipeMap;"))
    private RecipeMap deimos$injectRecipes(HolderLookup<Recipe<?>> original, Operation<RecipeMap> operation, @Local(argsOnly = true) HolderLookup.Provider registries) {
        RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);

        List<JsonElement> staticSnapshot = List.copyOf(DeimosRecipeGenerator.STATIC_RECIPES);
        List<Holder.Reference<Recipe<?>>> staticExtra = DeimosRecipeHolders.build(ops, staticSnapshot, 0);

        HolderLookup<Recipe<?>> lookupForProviders = staticExtra.isEmpty()
                ? original
                : new AppendingHolderLookup<>(original, staticExtra);

        List<JsonElement> dynamicRecipes = new ArrayList<>();
        synchronized (DeimosRecipeGenerator.LOCK) {
            DeimosRecipeGenerator.RECIPES = dynamicRecipes;
            try {
                for (DeimosRecipeProvider provider : DeimosRecipeGenerator.PROVIDERS) {
                    try {
                        provider.generate(lookupForProviders, ops);
                    } catch (Exception e) {
                        LOG.error("Deimos recipe provider failed", e);
                    }
                }
            } finally {
                DeimosRecipeGenerator.RECIPES = DeimosRecipeGenerator.STATIC_RECIPES;
            }
        }

        List<Holder.Reference<Recipe<?>>> dynamicExtra = DeimosRecipeHolders.build(ops, dynamicRecipes, staticSnapshot.size());

        List<Holder.Reference<Recipe<?>>> allExtra = new ArrayList<>(staticExtra.size() + dynamicExtra.size());
        allExtra.addAll(staticExtra);
        allExtra.addAll(dynamicExtra);

        return allExtra.isEmpty()
                ? operation.call(original)
                : operation.call(new AppendingHolderLookup<>(original, allExtra));
    }
}


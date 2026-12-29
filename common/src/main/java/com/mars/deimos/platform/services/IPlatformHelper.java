package com.mars.deimos.platform.services;

import com.google.common.base.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

public interface IPlatformHelper {
    Path getConfigDirectory();

    boolean isClientEnv();

    <R, T extends R> Supplier<T> register(ResourceKey<? extends Registry<R>> registryKey, ResourceLocation id, Supplier<T> supplier);

    CreativeModeTab registerCreativeTab(ResourceLocation id, Supplier<ItemStack> icon, Consumer<List<ItemStack>> displayItems);

}

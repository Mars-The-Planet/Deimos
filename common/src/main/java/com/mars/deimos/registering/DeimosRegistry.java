package com.mars.deimos.registering;

import com.google.common.base.Supplier;
import com.mars.deimos.CommonClass;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.function.Consumer;

public class DeimosRegistry {
    public static <R, T extends R> Supplier<T> register(ResourceKey<? extends Registry<R>> registryKey, ResourceLocation id, Supplier<T> supplier) {
        return CommonClass.PLATFORM.register(registryKey, id, supplier);
    }

    public static <T extends Block> Supplier<T> registerBlock(ResourceLocation id, Supplier<T> block) {
        return register(Registry.BLOCK_REGISTRY, id, block);
    }

    public static <T extends Item> Supplier<T> registerItem(ResourceLocation id, Supplier<T> item) {
        return register(Registry.ITEM_REGISTRY, id, item);
    }

    public static Supplier<BlockItem> registerBlockItem(ResourceLocation id, Supplier<? extends Block> block) {
        return registerBlockItem(id, block, Item.Properties::new);
    }

    public static Supplier<BlockItem> registerBlockItem(ResourceLocation id, Supplier<? extends Block> block, Supplier<Item.Properties> itemProperties) {
        return registerItem(id, () -> new BlockItem(block.get(), itemProperties.get()));
    }

    public static <T extends Block> Supplier<T> registerBlockWithItem(ResourceLocation id, Supplier<T> block) {
        return registerBlockWithItem(id, block, Item.Properties::new);
    }

    public static <T extends Block> Supplier<T> registerBlockWithItem(ResourceLocation id, Supplier<T> block, Supplier<Item.Properties> itemProperties) {
        Supplier<T> registeredBlock = registerBlock(id, block);
        registerBlockItem(id, registeredBlock, itemProperties);
        return registeredBlock;
    }

    public static Supplier<SoundEvent> registerSound(ResourceLocation id, Supplier<SoundEvent> sound) {
        return register(Registry.SOUND_EVENT_REGISTRY, id, sound);
    }

    public static CreativeModeTab registerCreativeTab(ResourceLocation id, Supplier<ItemStack> icon) {
        return CommonClass.PLATFORM.registerCreativeTab(id, icon, null);
    }

    // Populated explicitly like in 1.20.1+
    public static CreativeModeTab registerCreativeTab(ResourceLocation id, Supplier<ItemStack> icon, Consumer<List<ItemStack>> displayItems) {
        return CommonClass.PLATFORM.registerCreativeTab(id, icon, displayItems);
    }
}

package com.mars.deimos.registering;

import com.mars.deimos.CommonClass;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;
import java.util.function.Supplier;

public class DeimosRegistry {
    public static <R, T extends R> Supplier<T> register(
            ResourceKey<? extends Registry<R>> registryKey,
            Identifier id,
            Supplier<T> supplier
    ) {
        return CommonClass.PLATFORM.register(registryKey, id, supplier);
    }

    public static <R, T extends R> Supplier<T> register(ResourceKey<? extends Registry<R>> registryKey, ResourceKey<R> key, Supplier<T> supplier) {
        return register(registryKey, key.identifier(), supplier);
    }

    // --- 26.2 Key Helpers ---

    public static BlockItemId blockItemId(Identifier id) {
        return BlockItemId.create(id, id);
    }

    public static ResourceKey<Block> blockKey(Identifier id) {
        return ResourceKey.create(Registries.BLOCK, id);
    }

    public static ResourceKey<Item> itemKey(Identifier id) {
        return ResourceKey.create(Registries.ITEM, id);
    }

    // --- Blocks ---

    public static <T extends Block> Supplier<T> registerBlock(ResourceKey<Block> key, Function<BlockBehaviour.Properties, T> blockFactory) {
        return registerBlock(key, blockFactory, BlockBehaviour.Properties::of);
    }

    public static <T extends Block> Supplier<T> registerBlock(ResourceKey<Block> key, Function<BlockBehaviour.Properties, T> blockFactory, Supplier<BlockBehaviour.Properties> properties) {
        return register(Registries.BLOCK, key, () -> blockFactory.apply(properties.get().setId(key)));
    }

    public static <T extends Block> Supplier<T> registerBlock(Identifier id, Function<BlockBehaviour.Properties, T> blockFactory) {
        return registerBlock(blockKey(id), blockFactory, BlockBehaviour.Properties::of);
    }

    public static <T extends Block> Supplier<T> registerBlock(Identifier id, Function<BlockBehaviour.Properties, T> blockFactory, Supplier<BlockBehaviour.Properties> properties) {
        return registerBlock(blockKey(id), blockFactory, properties);
    }

    // Caller must call BlockBehaviour.Properties#setId(ResourceKey.create(Registries.BLOCK, id))
    public static <T extends Block> Supplier<T> registerBlock(Identifier id, Supplier<T> block) {
        return register(Registries.BLOCK, id, block);
    }

    // --- Items ---

    public static <T extends Item> Supplier<T> registerItem(ResourceKey<Item> key, Function<Item.Properties, T> itemFactory) {
        return registerItem(key, itemFactory, Item.Properties::new);
    }

    public static <T extends Item> Supplier<T> registerItem(ResourceKey<Item> key, Function<Item.Properties, T> itemFactory, Supplier<Item.Properties> properties) {
        return register(Registries.ITEM, key, () -> itemFactory.apply(properties.get().setId(key)));
    }

    public static <T extends Item> Supplier<T> registerItem(Identifier id, Function<Item.Properties, T> itemFactory) {
        return registerItem(itemKey(id), itemFactory, Item.Properties::new);
    }

    public static <T extends Item> Supplier<T> registerItem(Identifier id, Function<Item.Properties, T> itemFactory, Supplier<Item.Properties> properties) {
        return registerItem(itemKey(id), itemFactory, properties);
    }

    // Caller must call Item.Properties#setId(ResourceKey.create(Registries.ITEM, id))
    public static <T extends Item> Supplier<T> registerItem(Identifier id, Supplier<T> item) {
        return register(Registries.ITEM, id, item);
    }

    // --- Block Items & Block + Item ---

    public static Supplier<BlockItem> registerBlockItem(ResourceKey<Item> key, Supplier<? extends Block> block) {
        return registerBlockItem(key, block, Item.Properties::new);
    }

    public static Supplier<BlockItem> registerBlockItem(ResourceKey<Item> key, Supplier<? extends Block> block, Supplier<Item.Properties> itemProperties) {
        return register(Registries.ITEM, key, () -> new BlockItem(
                block.get(),
                itemProperties.get().setId(key).useBlockDescriptionPrefix()
        ));
    }

    public static Supplier<BlockItem> registerBlockItem(Identifier id, Supplier<? extends Block> block) {
        return registerBlockItem(itemKey(id), block, Item.Properties::new);
    }

    public static Supplier<BlockItem> registerBlockItem(Identifier id, Supplier<? extends Block> block, Supplier<Item.Properties> itemProperties) {
        return registerBlockItem(itemKey(id), block, itemProperties);
    }

    public static <T extends Block> Supplier<T> registerBlockWithItem(BlockItemId id, Function<BlockBehaviour.Properties, T> blockFactory, Supplier<BlockBehaviour.Properties> blockProperties) {
        return registerBlockWithItem(id, blockFactory, blockProperties, Item.Properties::new);
    }

    public static <T extends Block> Supplier<T> registerBlockWithItem(BlockItemId id, Function<BlockBehaviour.Properties, T> blockFactory, Supplier<BlockBehaviour.Properties> blockProperties, Supplier<Item.Properties> itemProperties) {
        Supplier<T> registeredBlock = registerBlock(id.block(), blockFactory, blockProperties);
        registerBlockItem(id.item(), registeredBlock, itemProperties);
        return registeredBlock;
    }

    public static <T extends Block> Supplier<T> registerBlockWithItem(Identifier id, Function<BlockBehaviour.Properties, T> blockFactory, Supplier<BlockBehaviour.Properties> blockProperties) {
        return registerBlockWithItem(blockItemId(id), blockFactory, blockProperties, Item.Properties::new);
    }

    public static <T extends Block> Supplier<T> registerBlockWithItem(Identifier id, Function<BlockBehaviour.Properties, T> blockFactory, Supplier<BlockBehaviour.Properties> blockProperties, Supplier<Item.Properties> itemProperties) {
        return registerBlockWithItem(blockItemId(id), blockFactory, blockProperties, itemProperties);
    }

    public static <T extends Block> Supplier<T> registerBlockWithItem(Identifier id, Supplier<T> block) {
        return registerBlockWithItem(id, block, Item.Properties::new);
    }

    public static <T extends Block> Supplier<T> registerBlockWithItem(Identifier id, Supplier<T> block, Supplier<Item.Properties> itemProperties) {
        Supplier<T> registeredBlock = registerBlock(id, block);
        registerBlockItem(id, registeredBlock, itemProperties);
        return registeredBlock;
    }

    // --- Sounds & Creative Tabs ---

    public static Supplier<SoundEvent> registerSound(Identifier id, Supplier<SoundEvent> sound) {
        return register(Registries.SOUND_EVENT, id, sound);
    }

    public static Supplier<CreativeModeTab> registerCreativeTab(Identifier id, Supplier<CreativeModeTab> tab) {
        return register(Registries.CREATIVE_MODE_TAB, id, tab);
    }

    public static Supplier<CreativeModeTab> registerCreativeTab(Identifier id, Component title, Supplier<ItemStack> icon, CreativeModeTab.DisplayItemsGenerator displayItems) {
        return registerCreativeTab(id, () -> CommonClass.PLATFORM.createCreativeTabBuilder()
                .title(title)
                .icon(icon)
                .displayItems(displayItems)
                .build());
    }
}

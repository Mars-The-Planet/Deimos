package com.mars.deimos.platform.services;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;

import java.nio.file.Path;
import java.util.function.Supplier;

public interface IPlatformHelper {
    Path getConfigDirectory();

    boolean isClientEnv();

    <R, T extends R> Supplier<T> register(ResourceKey<? extends Registry<R>> registryKey, Identifier id, Supplier<T> supplier);

    CreativeModeTab.Builder createCreativeTabBuilder();
}

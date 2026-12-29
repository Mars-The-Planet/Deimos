package com.mars.deimos.platform;

import com.google.common.base.Supplier;
import com.mars.deimos.platform.services.IPlatformHelper;
import com.mars.deimos.registering.DeferredRegistryQueue;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

public class NeoForgePlatformHelper implements IPlatformHelper {
    @Override
    public Path getConfigDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isClientEnv() {
        return FMLEnvironment.dist.isClient();
    }

    @Override
    public <R, T extends R> Supplier<T> register(
            ResourceKey<? extends Registry<R>> registryKey,
            ResourceLocation id,
            Supplier<T> supplier
    ) {
        return (Supplier<T>) DeferredRegistryQueue.enqueue(registryKey, id, supplier);
    }

    @Override
    public CreativeModeTab.Builder createCreativeTabBuilder() {
        return CreativeModeTab.builder();
    }
}

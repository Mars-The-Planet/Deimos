package com.mars.deimos.platform;

import com.mars.deimos.platform.services.IPlatformHelper;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import com.mars.deimos.registering.DeferredRegistryQueue;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;

import java.nio.file.Path;
import java.util.function.Supplier;

public class ForgePlatformHelper implements IPlatformHelper {
    @Override
    public Path getConfigDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isClientEnv() {
        return FMLEnvironment.dist.isClient();
    }


    @Override
    public <R, T extends R> Supplier<T> register(ResourceKey<? extends Registry<R>> registryKey, Identifier id, Supplier<T> supplier) {
        return DeferredRegistryQueue.enqueue(registryKey, id, supplier);
    }

    @Override
    public CreativeModeTab.Builder createCreativeTabBuilder() {
        return CreativeModeTab.builder();
    }
}

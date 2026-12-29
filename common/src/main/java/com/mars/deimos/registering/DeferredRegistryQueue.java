package com.mars.deimos.registering;

import com.google.common.base.Suppliers;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class DeferredRegistryQueue {
    private static final Map<ResourceKey<? extends Registry<?>>, Map<ResourceLocation, Supplier<?>>> REGISTRIES =
            new ConcurrentHashMap<>();
    private static final Set<ResourceKey<? extends Registry<?>>> PROCESSED =
            ConcurrentHashMap.newKeySet();

    private DeferredRegistryQueue() {}

    public static <R, T extends R> Supplier<T> enqueue(ResourceKey<? extends Registry<R>> registryKey, ResourceLocation id, Supplier<T> supplier) {
        if (PROCESSED.contains(registryKey)) {
            throw new IllegalStateException("Attempted to register '" + id + "' into " + registryKey.location() + " after RegisterEvent already ran. Ensure your registry class is loaded in your mod constructor.");
        }

        Supplier<T> memoized = Suppliers.memoize(supplier::get);
        Map<ResourceLocation, Supplier<?>> entries = REGISTRIES.computeIfAbsent(registryKey, k -> Collections.synchronizedMap(new LinkedHashMap<>()));

        synchronized (entries) {
            if (entries.putIfAbsent(id, memoized) != null) {
                throw new IllegalStateException("Duplicate registry entry '" + id + "' in " + registryKey.location());
            }
        }
        return memoized;
    }

    public static boolean markProcessedAndHasEntries(ResourceKey<? extends Registry<?>> registryKey) {
        PROCESSED.add(registryKey);
        return REGISTRIES.containsKey(registryKey);
    }

    @SuppressWarnings("unchecked")
    public static <T> void drain(ResourceKey<? extends Registry<?>> registryKey, BiConsumer<ResourceLocation, T> registrar) {
        Map<ResourceLocation, Supplier<?>> entries = REGISTRIES.remove(registryKey);
        if (entries == null) {
            return;
        }
        synchronized (entries) {
            entries.forEach((id, supplier) -> registrar.accept(id, (T) supplier.get()));
        }
    }
}

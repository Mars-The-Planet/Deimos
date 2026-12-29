package com.mars.deimos.platform;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.google.common.base.Supplier;
import com.mars.deimos.platform.services.IPlatformHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DeferredRegister;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

public class ForgePlatformHelper implements IPlatformHelper {
    private record RegistryKeyPair(ResourceKey<? extends Registry<?>> registryKey, String namespace) {}

    private static final Map<RegistryKeyPair, DeferredRegister<?>> REGISTERS = new ConcurrentHashMap<>();

    @Override
    public Path getConfigDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isClientEnv() {
        return FMLEnvironment.dist.isClient();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, T extends R> Supplier<T> register(ResourceKey<? extends Registry<R>> registryKey, ResourceLocation id, Supplier<T> supplier) {
        DeferredRegister<R> register = (DeferredRegister<R>) REGISTERS.computeIfAbsent(
                new RegistryKeyPair(registryKey, id.getNamespace()),
                k -> {
                    DeferredRegister<R> dr = DeferredRegister.create(registryKey, id.getNamespace());
                    dr.register(FMLJavaModLoadingContext.get().getModEventBus());
                    return dr;
                }
        );

        synchronized (register) {
            return register.register(id.getPath(), supplier)::get;
        }
    }

    @Override
    public CreativeModeTab registerCreativeTab(ResourceLocation id, Supplier<ItemStack> icon, Consumer<List<ItemStack>> displayItems) {
        return new CreativeModeTab(id.getNamespace() + "." + id.getPath()) {
            @Override
            public ItemStack makeIcon() {
                return icon.get();
            }

            @Override
            public void fillItemList(NonNullList<ItemStack> items) {
                if (displayItems != null) {
                    displayItems.accept(items);
                } else {
                    super.fillItemList(items);
                }
            }
        };
    }
}

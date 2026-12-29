package com.mars.deimos;

import com.mars.deimos.config.DeimosConfig;
import com.mars.deimos.registering.DeferredRegistryQueue;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

import static com.mars.deimos.Constants.MOD_ID;
import static com.mars.deimos.config.DeimosConfig.DeimosConfigScreen.getScreen;

@Mod(Constants.MOD_ID)
public class Deimos {
    public Deimos() {
        CommonClass.init();

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(Deimos::register);
    }

    private static void register(RegisterEvent event) {
        ResourceKey<? extends Registry<?>> key = event.getRegistryKey();
        if (DeferredRegistryQueue.markProcessedAndHasEntries(key)) {
            registerEntries(event, key);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> void registerEntries(RegisterEvent event, ResourceKey<? extends Registry<?>> key) {
        event.register((ResourceKey<? extends Registry<T>>) key, helper ->
                DeferredRegistryQueue.<T>drain(key, helper::register)
        );
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onPostInit(FMLClientSetupEvent event) {
            ModList.get().forEachModContainer((modid, modContainer) -> {
                if (DeimosConfig.configClass.containsKey(modid)) {
                    modContainer.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () ->
                            new ConfigScreenHandler.ConfigScreenFactory((client, parent) -> getScreen(parent, modid)));
                }
            });
        }
    }
}

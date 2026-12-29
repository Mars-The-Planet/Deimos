package com.mars.deimos;

import com.mars.deimos.config.DeimosConfig;
import com.mars.deimos.registering.DeferredRegistryQueue;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.registries.RegisterEvent;

import static com.mars.deimos.Constants.MOD_ID;
import static com.mars.deimos.config.DeimosConfig.DeimosConfigScreen.getScreen;

@Mod(MOD_ID)
public class Deimos {
    public Deimos(IEventBus eventBus) {
        CommonClass.init();

        eventBus.addListener(Deimos::register);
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

    @EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onPostInit(FMLClientSetupEvent event) {
            ModList.get().forEachModContainer((modid, modContainer) -> {
                if (DeimosConfig.configClass.containsKey(modid)) {
                    modContainer.registerExtensionPoint(IConfigScreenFactory.class, (minecraftClient, screen) -> getScreen(screen, modid));
                }
            });
        }
    }
}

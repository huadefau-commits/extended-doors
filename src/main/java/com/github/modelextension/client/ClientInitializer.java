package com.github.modelextension.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public final class ClientInitializer {
    private static boolean initialized;

    private ClientInitializer() {}

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        FMLJavaModLoadingContext.get().getModEventBus().addListener(DoorModelBaking::onModifyBakingResult);
        if (ModList.get().isLoaded("create")) {
            MinecraftForge.EVENT_BUS.register(TrainDoorExtensionTracker.class);
        }
    }
}

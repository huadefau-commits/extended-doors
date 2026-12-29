package com.github.modelextension;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;

@Mod(ModelExtensionMod.MOD_ID)
public final class ModelExtensionMod {
    public static final String MOD_ID = "modelextension";

    public ModelExtensionMod() {
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> com.github.modelextension.client.ClientInitializer::init);
    }
}

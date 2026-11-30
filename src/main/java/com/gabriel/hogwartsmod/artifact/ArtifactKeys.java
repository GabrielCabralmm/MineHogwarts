package com.gabriel.hogwartsmod.artifact;

import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

public final class ArtifactKeys {

    private ArtifactKeys() {
    }

    public static Component cloakKeyName() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            return com.gabriel.hogwartsmod.client.ModKeys.CLOAK.getTranslatedKeyMessage();
        }
        return Component.literal("Y");
    }
}

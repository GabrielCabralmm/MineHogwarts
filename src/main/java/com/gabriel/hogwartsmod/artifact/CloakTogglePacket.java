package com.gabriel.hogwartsmod.artifact;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record CloakTogglePacket() {

    public static void encode(CloakTogglePacket packet, FriendlyByteBuf buf) {
    }

    public static CloakTogglePacket decode(FriendlyByteBuf buf) {
        return new CloakTogglePacket();
    }

    public static void handle(CloakTogglePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null) {
            Cloak.toggle(player);
        }
        ctx.get().setPacketHandled(true);
    }
}

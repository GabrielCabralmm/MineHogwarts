package com.gabriel.hogwartsmod.artifact;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record MapPhrasePacket(InteractionHand hand, String phrase) {

    public static void encode(MapPhrasePacket packet, FriendlyByteBuf buf) {
        buf.writeEnum(packet.hand);
        buf.writeUtf(packet.phrase, 120);
    }

    public static MapPhrasePacket decode(FriendlyByteBuf buf) {
        return new MapPhrasePacket(buf.readEnum(InteractionHand.class), buf.readUtf(120));
    }

    public static void handle(MapPhrasePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null) {
            ItemStack stack = player.getItemInHand(packet.hand);
            if (stack.getItem() instanceof MaraudersMapItem) {
                boolean open = MaraudersMapItem.isOpenPhrase(packet.phrase);
                boolean close = MaraudersMapItem.isClosePhrase(packet.phrase);
                if (open || close) {
                    stack.getOrCreateTag().putBoolean(MaraudersMapItem.OPEN, open);
                    player.level().playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0f, open ? 0.8f : 1.2f);
                }
            }
        }
        ctx.get().setPacketHandled(true);
    }
}

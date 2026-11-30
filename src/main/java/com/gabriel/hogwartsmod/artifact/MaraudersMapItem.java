package com.gabriel.hogwartsmod.artifact;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

import java.text.Normalizer;
import java.util.List;

public class MaraudersMapItem extends Item {
    public static final String OPEN = "Aberto";

    public MaraudersMapItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.RARE));
    }

    public static boolean isOpen(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(OPEN);
    }

    public static String normalize(String text) {
        String s = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return s.toLowerCase().replaceAll("[^a-z ]", " ").replaceAll("\\s+", " ").trim();
    }

    public static boolean isOpenPhrase(String text) {
        String s = normalize(text);
        return s.equals("juro solenemente nao fazer nada de bom") || s.equals("juro solenemente que nao pretendo fazer nada de bom")
                || s.equals("i solemnly swear that i am up to no good");
    }

    public static boolean isClosePhrase(String text) {
        String s = normalize(text);
        return s.equals("malfeito feito") || s.equals("mischief managed");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.gabriel.hogwartsmod.client.artifact.MaraudersMapScreen.open(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(isOpen(stack) ? "item.hogwartsmod.mapa_maroto.open" : "item.hogwartsmod.mapa_maroto.closed")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}

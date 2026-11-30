package com.gabriel.hogwartsmod.spell.impl;

import com.gabriel.hogwartsmod.fx.SpellFx;
import com.gabriel.hogwartsmod.item.WandItem;
import com.gabriel.hogwartsmod.magic.MagicData;
import com.gabriel.hogwartsmod.particle.ModParticles;
import com.gabriel.hogwartsmod.spell.Spell;
import com.gabriel.hogwartsmod.spell.SpellCategory;
import com.gabriel.hogwartsmod.spell.SpellDelivery;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ReparoSpell extends Spell {

    public ReparoSpell() {
        super("reparo", SpellCategory.ESSENCIAL, SpellDelivery.EM_SI_MESMO, 4, 20f, 200, 3, 15, 0x8FE0C8);
    }

    private static ItemStack pick(ServerPlayer player) {
        ItemStack off = player.getItemInHand(InteractionHand.OFF_HAND);
        if (off.isDamaged()) {
            return off;
        }
        ItemStack worst = ItemStack.EMPTY;
        float worstRatio = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isDamaged() && !(stack.getItem() instanceof WandItem)) {
                float ratio = stack.getDamageValue() / (float) stack.getMaxDamage();
                if (ratio > worstRatio) {
                    worstRatio = ratio;
                    worst = stack;
                }
            }
        }
        return worst;
    }

    @Override
    public void cast(ServerPlayer caster, MagicData data) {
        if (!(caster.level() instanceof ServerLevel server)) {
            return;
        }
        ItemStack stack = pick(caster);
        Vec3 hand = caster.position().add(0, 1.0, 0).add(caster.getLookAngle().scale(0.5));
        if (stack.isEmpty()) {
            caster.displayClientMessage(Component.translatable("message.hogwartsmod.reparo_nothing").withStyle(ChatFormatting.GRAY), true);
            SpellFx.burst(server, ModParticles.SPARK.get(), getColor(), 0.08f, 10, hand, 6, 0.08);
            return;
        }
        int amount = Math.round(stack.getMaxDamage() * (0.3f + 0.15f * data.getMastery(this)));
        stack.setDamageValue(Math.max(0, stack.getDamageValue() - amount));
        var random = server.getRandom();
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI * 2 / 24;
            Vec3 p = hand.add(Math.cos(a) * 0.9, (random.nextDouble() - 0.5) * 0.6, Math.sin(a) * 0.9);
            SpellFx.particle(server, ModParticles.SPARK.get(), getColor(), 0.1f, 14, p, hand.subtract(p).scale(0.12));
        }
        SpellFx.flash(server, hand, getColor(), 1.0f);
        SpellFx.particle(server, ModParticles.RING.get(), getColor(), 1.2f, 10, hand, Vec3.ZERO);
        server.playSound(null, caster.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.35f, 1.8f);
        server.playSound(null, caster.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.2f);
        caster.displayClientMessage(Component.translatable("message.hogwartsmod.reparo_done", stack.getHoverName()).withStyle(ChatFormatting.GRAY), true);
        data.addMastery(this, 1, getXpPerUse());
    }
}

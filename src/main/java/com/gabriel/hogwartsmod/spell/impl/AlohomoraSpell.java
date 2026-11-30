package com.gabriel.hogwartsmod.spell.impl;

import com.gabriel.hogwartsmod.fx.SpellFx;
import com.gabriel.hogwartsmod.magic.MagicData;
import com.gabriel.hogwartsmod.particle.ModParticles;
import com.gabriel.hogwartsmod.spell.Spell;
import com.gabriel.hogwartsmod.spell.SpellAim;
import com.gabriel.hogwartsmod.spell.SpellCategory;
import com.gabriel.hogwartsmod.spell.SpellDelivery;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class AlohomoraSpell extends Spell {

    public AlohomoraSpell() {
        super("alohomora", SpellCategory.ESSENCIAL, SpellDelivery.ALVO_DIRETO, 2, 8f, 40, 2, 15, 0xFFE08A);
    }

    @Override
    public void cast(ServerPlayer caster, MagicData data) {
        if (!(caster.level() instanceof ServerLevel server)) {
            return;
        }
        double range = (8 + 4 * data.getMastery(this)) * data.wandStats().range();
        BlockHitResult hit = SpellAim.block(caster, range);
        Vec3 tip = wandTip(caster);
        Vec3 to = hit.getLocation();
        Vec3 path = to.subtract(tip);
        int steps = Math.max(4, (int) (path.length() * 2));
        for (int i = 1; i <= steps; i++) {
            SpellFx.particle(server, ModParticles.GLOW.get(), getColor(), 0.25f, 6, tip.add(path.scale(i / (double) steps)), Vec3.ZERO);
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = server.getBlockState(pos);
        Block block = state.getBlock();
        boolean opened = false;
        if (hit.getType() == HitResult.Type.BLOCK && caster.mayInteract(server, pos)) {
            if (block instanceof DoorBlock door && state.hasProperty(BlockStateProperties.OPEN)) {
                BlockPos lower = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
                door.setOpen(caster, server, server.getBlockState(lower), lower, !state.getValue(BlockStateProperties.OPEN));
                opened = true;
            } else if ((block instanceof TrapDoorBlock || block instanceof FenceGateBlock) && state.hasProperty(BlockStateProperties.OPEN)) {
                boolean open = !state.getValue(BlockStateProperties.OPEN);
                server.setBlock(pos, state.setValue(BlockStateProperties.OPEN, open), Block.UPDATE_CLIENTS | Block.UPDATE_NEIGHBORS);
                server.gameEvent(caster, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
                server.playSound(null, pos, open ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1f, 1f);
                opened = true;
            }
        }
        Vec3 center = Vec3.atCenterOf(pos);
        if (opened) {
            SpellFx.flash(server, center, getColor(), 1.0f);
            SpellFx.particle(server, ModParticles.STAR.get(), 0xFFF6D8, 0.9f, 10, center, Vec3.ZERO);
            SpellFx.burst(server, ModParticles.SPARK.get(), getColor(), 0.12f, 18, center, 18, 0.18);
            server.playSound(null, pos, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 0.8f, 1.6f);
            server.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.4f);
            data.addMastery(this, 1, getXpPerUse());
        } else {
            SpellFx.burst(server, ModParticles.SPARK.get(), getColor(), 0.08f, 10, to, 6, 0.08);
            server.playSound(null, caster.blockPosition(), SoundEvents.NOTE_BLOCK_HAT.get(), SoundSource.PLAYERS, 0.6f, 0.7f);
            caster.displayClientMessage(Component.translatable("message.hogwartsmod.alohomora_nothing").withStyle(ChatFormatting.GRAY), true);
        }
    }
}

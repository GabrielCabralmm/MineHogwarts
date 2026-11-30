package com.gabriel.hogwartsmod.spell.impl;

import com.gabriel.hogwartsmod.fx.SpellFx;
import com.gabriel.hogwartsmod.magic.MagicData;
import com.gabriel.hogwartsmod.particle.ModParticles;
import com.gabriel.hogwartsmod.spell.Spell;
import com.gabriel.hogwartsmod.spell.SpellAim;
import com.gabriel.hogwartsmod.spell.SpellCategory;
import com.gabriel.hogwartsmod.spell.SpellDelivery;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WingardiumLeviosaSpell extends Spell {
    private static final float DRAIN_PER_TICK = 3f / 20f;
    private static final Map<UUID, Held> HELD = new HashMap<>();

    private record Held(int entityId, double distance) {
    }

    public WingardiumLeviosaSpell() {
        super("wingardium_leviosa", SpellCategory.CONTROLE, SpellDelivery.FEIXE, 3, 6f, 60, 3, 25, 0xB9E6FF);
    }

    public double getRange(MagicData data) {
        return (10 + 3 * data.getMastery(this)) * data.wandStats().range();
    }

    @Override
    public boolean startHold(ServerPlayer caster, MagicData data) {
        if (!(caster.level() instanceof ServerLevel server)) {
            return false;
        }
        double range = getRange(data);
        EntityHitResult hit = SpellAim.entity(caster, range, e -> (e instanceof LivingEntity || e instanceof ItemEntity || e instanceof FallingBlockEntity)
                && !e.getType().is(Tags.EntityTypes.BOSSES));
        Entity target = hit == null ? null : hit.getEntity();
        if (target instanceof Player defender
                && ProtegoSpell.tryBlock(defender, caster.position(), getCategory(), 0) != ProtegoSpell.BlockResult.NONE) {
            return false;
        }
        if (target == null) {
            BlockHitResult blockHit = SpellAim.block(caster, range);
            if (blockHit.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = blockHit.getBlockPos();
                BlockState state = server.getBlockState(pos);
                if (state.getBlock() instanceof FallingBlock && caster.mayInteract(server, pos)) {
                    FallingBlockEntity falling = FallingBlockEntity.fall(server, pos, state);
                    falling.setNoGravity(true);
                    falling.dropItem = true;
                    target = falling;
                }
            }
        }
        if (target == null) {
            caster.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.hogwartsmod.leviosa_nothing")
                    .withStyle(net.minecraft.ChatFormatting.GRAY), true);
            return false;
        }
        double distance = Math.max(2.5, Math.min(6.0, caster.getEyePosition().distanceTo(target.position())));
        HELD.put(caster.getUUID(), new Held(target.getId(), distance));
        target.setNoGravity(true);
        server.playSound(null, target.blockPosition(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 0.7f, 1.8f);
        SpellFx.burst(server, ModParticles.SPARK.get(), getColor(), 0.12f, 16, target.position().add(0, target.getBbHeight() / 2, 0), 16, 0.2);
        return true;
    }

    @Override
    public boolean tickHold(ServerPlayer caster, MagicData data, int ticksHeld) {
        Held held = HELD.get(caster.getUUID());
        if (held == null || !(caster.level() instanceof ServerLevel server) || !data.spend(DRAIN_PER_TICK)) {
            return false;
        }
        Entity target = server.getEntity(held.entityId());
        if (target == null || !target.isAlive() || target.distanceTo(caster) > getRange(data) + 6) {
            return false;
        }
        Vec3 goal = caster.getEyePosition().add(caster.getLookAngle().scale(held.distance())).subtract(0, target.getBbHeight() / 2, 0);
        Vec3 pull = goal.subtract(target.position());
        Vec3 motion = pull.scale(0.3);
        if (motion.length() > 0.9) {
            motion = motion.normalize().scale(0.9);
        }
        target.setDeltaMovement(motion.add(0, Math.sin(ticksHeld * 0.15) * 0.01, 0));
        target.hurtMarked = true;
        target.fallDistance = 0;
        if (target instanceof FallingBlockEntity falling) {
            falling.time = 1;
        }
        if (target instanceof Mob mob) {
            mob.getNavigation().stop();
        }
        if (ticksHeld % 2 == 0) {
            Vec3 center = target.position().add(0, target.getBbHeight() / 2, 0);
            var random = server.getRandom();
            SpellFx.particle(server, ModParticles.SPARK.get(), getColor(), 0.1f, 14,
                    center.add(random.nextGaussian() * 0.4, -target.getBbHeight() / 2, random.nextGaussian() * 0.4), new Vec3(0, 0.04, 0));
            Vec3 tip = wandTip(caster);
            Vec3 path = center.subtract(tip);
            for (int i = 1; i <= 4; i++) {
                double t = (i + (ticksHeld % 8) / 8.0) / 5.0;
                SpellFx.particle(server, ModParticles.GLOW.get(), getColor(), 0.18f, 4, tip.add(path.scale(t)), Vec3.ZERO);
            }
        }
        if (ticksHeld % 20 == 0) {
            data.addMastery(this, 1, getXpPerUse());
        }
        return true;
    }

    public void releaseStale(net.minecraft.server.MinecraftServer server) {
        for (UUID id : new java.util.ArrayList<>(HELD.keySet())) {
            ServerPlayer caster = server.getPlayerList().getPlayer(id);
            if (caster == null || !caster.isAlive() || !caster.isUsingItem()) {
                if (caster != null) {
                    stopHold(caster, null);
                } else {
                    HELD.remove(id);
                }
            }
        }
    }

    @Override
    public void stopHold(ServerPlayer caster, MagicData data) {
        Held held = HELD.remove(caster.getUUID());
        if (held == null) {
            return;
        }
        Entity target = caster.level().getEntity(held.entityId());
        if (target != null) {
            target.setNoGravity(false);
            target.fallDistance = 0;
        }
    }
}

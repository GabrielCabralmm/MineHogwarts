package com.gabriel.hogwartsmod.spell.impl;

import com.gabriel.hogwartsmod.fx.SpellFx;
import com.gabriel.hogwartsmod.magic.MagicData;
import com.gabriel.hogwartsmod.particle.ModParticles;
import com.gabriel.hogwartsmod.spell.Spell;
import com.gabriel.hogwartsmod.spell.SpellAim;
import com.gabriel.hogwartsmod.spell.SpellCategory;
import com.gabriel.hogwartsmod.spell.SpellDelivery;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class CrucioSpell extends Spell {
    private static final double RANGE = 14.0;
    private static final float DRAIN_PER_TICK = 8f / 20f;

    public CrucioSpell() {
        super("crucio", SpellCategory.IMPERDOAVEL, SpellDelivery.FEIXE, 40, 15f, 400, 3, 20, 0xE0242C);
    }

    @Override
    public boolean tickHold(ServerPlayer caster, MagicData data, int ticksHeld) {
        if (!data.spend(DRAIN_PER_TICK) || !(caster.level() instanceof ServerLevel server)) {
            return false;
        }
        double range = RANGE * data.wandStats().range();
        EntityHitResult hit = SpellAim.entity(caster, range, e -> e instanceof LivingEntity);
        Vec3 tip = wandTip(caster);
        Vec3 end = hit != null ? hit.getLocation() : caster.getEyePosition().add(caster.getLookAngle().scale(range));
        beam(server, tip, end, ticksHeld);
        if (hit == null || !(hit.getEntity() instanceof LivingEntity target)) {
            return true;
        }
        if (target instanceof Player defender
                && ProtegoSpell.tryBlock(defender, tip, getCategory(), 0) != ProtegoSpell.BlockResult.NONE) {
            return true;
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3, false, false));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 2, false, false));
        if (target instanceof Player) {
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, false, false));
        }
        if (target instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setTarget(null);
        }
        var random = server.getRandom();
        if (ticksHeld % 3 == 0) {
            target.setDeltaMovement(target.getDeltaMovement().multiply(0.3, 1, 0.3).add((random.nextDouble() - 0.5) * 0.12, 0, (random.nextDouble() - 0.5) * 0.12));
            target.hurtMarked = true;
        }
        if (ticksHeld % 10 == 0) {
            float damage = (1.5f + 0.5f * data.getMastery(this)) * data.wandStats().damage();
            float allowed = Math.max(0, target.getHealth() - 1f);
            target.invulnerableTime = 0;
            if (allowed > 0) {
                target.hurt(server.damageSources().indirectMagic(caster, caster), Math.min(damage, allowed));
            } else {
                target.hurt(server.damageSources().indirectMagic(caster, caster), 0.0001f);
            }
            Vec3 center = target.position().add(0, target.getBbHeight() / 2, 0);
            SpellFx.burst(server, ModParticles.BOLT.get(), getColor(), 0.35f, 5, center, 4, 0.15);
        }
        if (ticksHeld % 20 == 0) {
            data.addMastery(this, 1, getXpPerUse());
        }
        return true;
    }

    private void beam(ServerLevel server, Vec3 from, Vec3 to, int ticksHeld) {
        var random = server.getRandom();
        Vec3 path = to.subtract(from);
        int steps = Math.max(6, (int) (path.length() * 3));
        Vec3 prev = from;
        for (int i = 1; i <= steps; i++) {
            double t = i / (double) steps;
            double jitter = i == steps ? 0 : 0.18;
            Vec3 p = from.add(path.scale(t)).add(random.nextGaussian() * jitter, random.nextGaussian() * jitter, random.nextGaussian() * jitter);
            SpellFx.particle(server, ModParticles.GLOW.get(), i % 2 == 0 ? getColor() : 0xFF7060, 0.22f, 3, p, Vec3.ZERO);
            prev = p;
        }
        if (ticksHeld % 4 == 0) {
            SpellFx.particle(server, ModParticles.SPARK.get(), 0xFFB0A0, 0.1f, 10, prev, new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(0.1));
        }
        if (ticksHeld % 16 == 0) {
            server.playSound(null, from.x, from.y, from.z, SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.8f, 1.8f);
        }
    }
}

package com.gabriel.hogwartsmod.spell.impl;

import com.gabriel.hogwartsmod.entity.SpellProjectileEntity;
import com.gabriel.hogwartsmod.fx.SpellFx;
import com.gabriel.hogwartsmod.magic.MagicData;
import com.gabriel.hogwartsmod.particle.ModParticles;
import com.gabriel.hogwartsmod.spell.SpellCategory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ConfringoSpell extends ProjectileSpell {

    public ConfringoSpell() {
        super("confringo", SpellCategory.DANO, 12, 25f, 120, 4, 25, 0xFF7A2E);
    }

    @Override
    public float getShieldDamage() {
        return 14f;
    }

    @Override
    public void onProjectileImpact(SpellProjectileEntity projectile, Vec3 at, @Nullable ServerPlayer caster, boolean blocked) {
        if (!(projectile.level() instanceof ServerLevel server)) {
            return;
        }
        MagicData data = caster == null ? null : MagicData.get(caster);
        int mastery = data == null ? 0 : data.getMastery(this);
        float damage = (8f + 1.5f * mastery) * (data == null ? 1f : data.wandStats().damage());
        double radius = 2.5 + 0.4 * mastery;
        var random = server.getRandom();
        SpellFx.particle(server, ModParticles.GLOW.get(), 0xFFB040, (float) radius * 1.6f, 10, at, Vec3.ZERO);
        SpellFx.particle(server, ModParticles.RING.get(), getColor(), (float) radius * 1.4f, 12, at, Vec3.ZERO);
        for (int i = 0; i < 36; i++) {
            Vec3 dir = new Vec3(random.nextGaussian(), random.nextGaussian() + 0.3, random.nextGaussian()).normalize();
            SpellFx.particle(server, ModParticles.FIRE.get(), random.nextBoolean() ? getColor() : 0xFFD060, 0.5f + random.nextFloat() * 0.4f,
                    12 + random.nextInt(8), at, dir.scale(0.25 + random.nextDouble() * 0.25));
        }
        SpellFx.burst(server, ModParticles.SMOKE.get(), 0x3A3634, 1.1f, 40, at, 14, 0.08);
        SpellFx.burst(server, ModParticles.EMBER.get(), 0xFFA040, 0.08f, 30, at, 24, 0.3);
        server.playSound(null, projectile.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2f, 1.1f);
        if (blocked) {
            return;
        }
        for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius))) {
            if (living == caster) {
                continue;
            }
            double dist = living.position().add(0, living.getBbHeight() / 2, 0).distanceTo(at);
            if (dist > radius + living.getBbWidth() / 2) {
                continue;
            }
            if (living instanceof Player defender
                    && ProtegoSpell.tryBlock(defender, at, getCategory(), getShieldDamage()) != ProtegoSpell.BlockResult.NONE) {
                continue;
            }
            float falloff = (float) Math.max(0.4, 1 - dist / (radius + 1));
            living.hurt(caster != null ? server.damageSources().indirectMagic(projectile, caster) : server.damageSources().magic(), damage * falloff);
            living.setSecondsOnFire(2);
            Vec3 push = living.position().subtract(at).normalize().scale(0.7 * falloff).add(0, 0.35, 0);
            living.setDeltaMovement(living.getDeltaMovement().add(push));
            living.hurtMarked = true;
        }
        if (data != null) {
            data.addMastery(this, 1, getXpPerUse());
        }
    }
}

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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import org.jetbrains.annotations.Nullable;

public class AvadaKedavraSpell extends ProjectileSpell {

    public AvadaKedavraSpell() {
        super("avada_kedavra", SpellCategory.IMPERDOAVEL, 48, 90f, 1200, 1, 10, 0x2CFF5A);
    }

    @Override
    public boolean bypassesShield() {
        return true;
    }

    @Override
    public void cast(ServerPlayer caster, MagicData data) {
        super.cast(caster, data);
        caster.level().playSound(null, caster.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.6f, 1.6f);
    }

    @Override
    public void onProjectileHit(SpellProjectileEntity projectile, LivingEntity target, @Nullable ServerPlayer caster) {
        if (!(target.level() instanceof ServerLevel server)) {
            return;
        }
        Vec3 center = target.position().add(0, target.getBbHeight() / 2, 0);
        SpellFx.particle(server, ModParticles.GLOW.get(), getColor(), target.getBbHeight() * 2f, 12, center, Vec3.ZERO);
        SpellFx.burst(server, ModParticles.SPARK.get(), getColor(), 0.18f, 18, center, 30, 0.45);
        SpellFx.burst(server, ModParticles.BOLT.get(), getColor(), 0.6f, 6, center, 6, 0.1);
        server.playSound(null, target.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.8f, 1.6f);
        var source = caster != null ? server.damageSources().indirectMagic(projectile, caster) : server.damageSources().magic();
        if (target.getType().is(Tags.EntityTypes.BOSSES)) {
            target.hurt(source, 30f);
        } else {
            target.invulnerableTime = 0;
            target.hurt(source, 10000f);
            if (target.isAlive() && !(target instanceof net.minecraft.world.entity.player.Player p && p.isCreative())) {
                target.kill();
            }
        }
        MagicData data = caster == null ? null : MagicData.get(caster);
        if (data != null) {
            data.addMastery(this, 1, getXpPerUse());
        }
    }
}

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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class EpiskeySpell extends Spell {

    public EpiskeySpell() {
        super("episkey", SpellCategory.ESSENCIAL, SpellDelivery.ALVO_DIRETO, 7, 25f, 240, 3, 20, 0x9BF0A8);
    }

    @Override
    public void cast(ServerPlayer caster, MagicData data) {
        if (!(caster.level() instanceof ServerLevel server)) {
            return;
        }
        EntityHitResult hit = SpellAim.entity(caster, 10 * data.wandStats().range(),
                e -> e instanceof LivingEntity l && !(l instanceof Enemy) && l.getMobType() != MobType.UNDEAD);
        LivingEntity target = hit != null && hit.getEntity() instanceof LivingEntity l ? l : caster;
        float amount = (6f + 2f * data.getMastery(this)) * data.wandStats().shield();
        target.heal(amount);
        target.removeEffect(MobEffects.POISON);
        target.removeEffect(MobEffects.WITHER);
        target.clearFire();
        Vec3 center = target.position().add(0, target.getBbHeight() / 2, 0);
        if (target != caster) {
            Vec3 tip = wandTip(caster);
            Vec3 path = center.subtract(tip);
            int steps = Math.max(4, (int) (path.length() * 2));
            for (int i = 1; i <= steps; i++) {
                SpellFx.particle(server, ModParticles.GLOW.get(), getColor(), 0.28f, 8, tip.add(path.scale(i / (double) steps)), Vec3.ZERO);
            }
        }
        var random = server.getRandom();
        for (int i = 0; i < 26; i++) {
            Vec3 p = target.position().add(random.nextGaussian() * 0.45, random.nextDouble() * target.getBbHeight(), random.nextGaussian() * 0.45);
            SpellFx.particle(server, random.nextInt(3) == 0 ? ModParticles.STAR.get() : ModParticles.SPARK.get(),
                    random.nextBoolean() ? getColor() : 0xFFFFFF, 0.14f + random.nextFloat() * 0.1f, 20 + random.nextInt(10), p, new Vec3(0, 0.05, 0));
        }
        SpellFx.particle(server, ModParticles.RING.get(), getColor(), target.getBbWidth() * 2.4f, 14, target.position().add(0, 0.1, 0), Vec3.ZERO);
        SpellFx.flash(server, center, getColor(), 1.2f);
        server.playSound(null, target.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 1.6f);
        server.playSound(null, target.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.3f, 1.8f);
        data.addMastery(this, 1, getXpPerUse());
    }
}

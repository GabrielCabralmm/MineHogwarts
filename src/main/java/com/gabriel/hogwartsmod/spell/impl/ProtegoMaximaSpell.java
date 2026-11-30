package com.gabriel.hogwartsmod.spell.impl;

import com.gabriel.hogwartsmod.entity.ShieldDomeEntity;
import com.gabriel.hogwartsmod.fx.SpellFx;
import com.gabriel.hogwartsmod.magic.MagicData;
import com.gabriel.hogwartsmod.particle.ModParticles;
import com.gabriel.hogwartsmod.spell.Spell;
import com.gabriel.hogwartsmod.spell.SpellCategory;
import com.gabriel.hogwartsmod.spell.SpellDelivery;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public class ProtegoMaximaSpell extends Spell {

    public ProtegoMaximaSpell() {
        super("protego_maxima", SpellCategory.PROTECAO, SpellDelivery.AREA, 25, 60f, 900, 4, 15, ShieldDomeEntity.COLOR);
    }

    @Override
    public void cast(ServerPlayer caster, MagicData data) {
        if (!(caster.level() instanceof ServerLevel server)) {
            return;
        }
        int mastery = data.getMastery(this);
        float radius = (4.5f + 0.75f * mastery) * data.wandStats().shield();
        int life = 300 + 60 * mastery;
        for (ShieldDomeEntity old : server.getEntitiesOfClass(ShieldDomeEntity.class, caster.getBoundingBox().inflate(40))) {
            if (old.distanceTo(caster) < 1.5f) {
                old.discard();
            }
        }
        server.addFreshEntity(new ShieldDomeEntity(server, caster.position(), radius, life, caster.getUUID()));
        Vec3 feet = caster.position().add(0, 0.1, 0);
        SpellFx.particle(server, ModParticles.RING.get(), getColor(), radius * 2f, 16, feet, Vec3.ZERO);
        SpellFx.flash(server, wandTip(caster), getColor(), 1.6f);
        SpellFx.burst(server, ModParticles.STAR.get(), getColor(), 0.5f, 12, caster.position().add(0, 1.5, 0), 10, 0.5);
        server.playSound(null, caster.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.2f, 1.4f);
        server.playSound(null, caster.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 0.8f);
        data.addMastery(this, 1, getXpPerUse());
    }
}

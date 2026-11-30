package com.gabriel.hogwartsmod.spell.impl;

import com.gabriel.hogwartsmod.entity.SpellProjectileEntity;
import com.gabriel.hogwartsmod.magic.MagicData;
import com.gabriel.hogwartsmod.registry.ModEffects;
import com.gabriel.hogwartsmod.spell.SpellCategory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.Tags;
import org.jetbrains.annotations.Nullable;

public class PetrificusTotalusSpell extends ProjectileSpell {

    public PetrificusTotalusSpell() {
        super("petrificus_totalus", SpellCategory.CONTROLE, 10, 22f, 160, 3, 20, 0xE8E2D0);
    }

    @Override
    public void onProjectileHit(SpellProjectileEntity projectile, LivingEntity target, @Nullable ServerPlayer caster) {
        MagicData data = caster == null ? null : MagicData.get(caster);
        int mastery = data == null ? 0 : data.getMastery(this);
        int duration = 60 + 20 * mastery;
        if (target.getType().is(Tags.EntityTypes.BOSSES)) {
            duration /= 4;
        }
        target.addEffect(new MobEffectInstance(ModEffects.PETRIFIED.get(), duration, 0, false, true, true));
        target.level().playSound(null, target.blockPosition(), SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 1.0f, 0.6f);
        if (data != null) {
            data.addMastery(this, 1, getXpPerUse());
        }
    }
}

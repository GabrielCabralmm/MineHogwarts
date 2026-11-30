package com.gabriel.hogwartsmod.spell.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class PetrifiedEffect extends MobEffect {

    public PetrifiedEffect() {
        super(MobEffectCategory.HARMFUL, 0x9A9488);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "6c1a4f0e-3b7d-4a8e-9a51-2f0d2c7e5a11", -1.0, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, "a2b8f4c6-1e93-4d07-8c5a-6b9e0d3f7c22", -1.0, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        entity.setDeltaMovement(0, Math.min(0, entity.getDeltaMovement().y), 0);
        entity.setSprinting(false);
        if (entity.level() instanceof net.minecraft.server.level.ServerLevel server && entity.tickCount % 6 == 0) {
            com.gabriel.hogwartsmod.fx.SpellFx.particle(server, com.gabriel.hogwartsmod.particle.ModParticles.SPARK.get(), 0xE8E2D0, 0.09f, 16,
                    entity.position().add((server.random.nextDouble() - 0.5) * entity.getBbWidth(), server.random.nextDouble() * entity.getBbHeight(),
                            (server.random.nextDouble() - 0.5) * entity.getBbWidth()), new net.minecraft.world.phys.Vec3(0, -0.01, 0));
        }
        if (entity instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setTarget(null);
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}

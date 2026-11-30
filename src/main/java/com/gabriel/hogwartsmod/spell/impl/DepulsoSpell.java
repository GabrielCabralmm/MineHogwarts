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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class DepulsoSpell extends Spell {

    public DepulsoSpell() {
        super("depulso", SpellCategory.FORCA, SpellDelivery.ALVO_DIRETO, 6, 14f, 100, 3, 20, 0x9FD4FF);
    }

    @Override
    public void cast(ServerPlayer caster, MagicData data) {
        double range = (14 + 4 * data.getMastery(this)) * data.wandStats().range();
        EntityHitResult hit = SpellAim.entity(caster, range, e -> e instanceof LivingEntity || e instanceof ItemEntity || e instanceof Projectile);
        Vec3 look = caster.getLookAngle();
        if (caster.level() instanceof ServerLevel server) {
            Vec3 tip = wandTip(caster);
            Vec3 to = hit != null ? hit.getLocation() : caster.getEyePosition().add(look.scale(range));
            Vec3 path = to.subtract(tip);
            int steps = Math.max(6, (int) (path.length() * 2));
            SpellFx.flash(server, tip, getColor(), 0.7f);
            for (int i = 1; i <= steps; i++) {
                Vec3 p = tip.add(path.scale(i / (double) steps));
                SpellFx.particle(server, ModParticles.GLOW.get(), 0x3E5878, 0.42f, 10, p, look.scale(0.25));
                if (i % 2 == 0) {
                    SpellFx.particle(server, ModParticles.SPARK.get(), getColor(), 0.1f, 12, p, look.scale(0.3));
                }
            }
            if (hit != null) {
                SpellFx.particle(server, ModParticles.RING.get(), getColor(), 1.6f, 10, hit.getLocation(), Vec3.ZERO);
                SpellFx.burst(server, ModParticles.SPARK.get(), getColor(), 0.14f, 14, hit.getLocation(), 18, 0.3);
            }
        }
        caster.level().playSound(null, caster.blockPosition(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 0.8f, 0.9f);
        if (hit == null) {
            return;
        }
        Entity target = hit.getEntity();
        if (target instanceof Player defender) {
            ProtegoSpell.tryBlock(defender, caster.position(), getCategory(), 0);
        }
        double power = (1.6 + 0.3 * data.getMastery(this)) * data.wandStats().range();
        Vec3 push = target.position().subtract(caster.position()).multiply(1, 0, 1);
        push = (push.lengthSqr() < 1.0E-4 ? look : push.normalize()).scale(power).add(0, 0.45, 0);
        target.setDeltaMovement(push);
        target.hurtMarked = true;
        caster.level().playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 1.0f, 0.8f);
        data.addMastery(this, 1, getXpPerUse());
    }
}

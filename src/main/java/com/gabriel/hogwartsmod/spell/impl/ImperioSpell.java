package com.gabriel.hogwartsmod.spell.impl;

import com.gabriel.hogwartsmod.fx.SpellFx;
import com.gabriel.hogwartsmod.magic.MagicData;
import com.gabriel.hogwartsmod.particle.ModParticles;
import com.gabriel.hogwartsmod.registry.ModEffects;
import com.gabriel.hogwartsmod.spell.Spell;
import com.gabriel.hogwartsmod.spell.SpellAim;
import com.gabriel.hogwartsmod.spell.SpellCategory;
import com.gabriel.hogwartsmod.spell.SpellDelivery;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class ImperioSpell extends Spell {
    private static final Map<UUID, UUID> CONTROLLED = new HashMap<>();

    public ImperioSpell() {
        super("imperio", SpellCategory.IMPERDOAVEL, SpellDelivery.ALVO_DIRETO, 42, 50f, 900, 3, 10, 0xB57BFF);
    }

    @Nullable
    public static UUID masterOf(Entity entity) {
        return CONTROLLED.get(entity.getUUID());
    }

    @Override
    public void cast(ServerPlayer caster, MagicData data) {
        if (!(caster.level() instanceof ServerLevel server)) {
            return;
        }
        double range = 14 * data.wandStats().range();
        EntityHitResult hit = SpellAim.entity(caster, range, e -> e instanceof LivingEntity && !e.getType().is(Tags.EntityTypes.BOSSES));
        Vec3 tip = wandTip(caster);
        Vec3 to = hit != null ? hit.getLocation() : caster.getEyePosition().add(caster.getLookAngle().scale(range));
        Vec3 path = to.subtract(tip);
        int steps = Math.max(6, (int) (path.length() * 2));
        for (int i = 1; i <= steps; i++) {
            double t = i / (double) steps;
            Vec3 p = tip.add(path.scale(t)).add(0, Math.sin(t * Math.PI * 4) * 0.12, 0);
            SpellFx.particle(server, ModParticles.GLOW.get(), getColor(), 0.3f, 10, p, Vec3.ZERO);
        }
        server.playSound(null, caster.blockPosition(), SoundEvents.ILLUSIONER_PREPARE_BLINDNESS, SoundSource.PLAYERS, 0.9f, 1.3f);
        if (hit == null || !(hit.getEntity() instanceof LivingEntity target)) {
            return;
        }
        if (target instanceof Player defender
                && ProtegoSpell.tryBlock(defender, caster.position(), getCategory(), 0) != ProtegoSpell.BlockResult.NONE) {
            return;
        }
        int mastery = data.getMastery(this);
        int duration = target instanceof Player ? 120 + 40 * mastery : 600 + 200 * mastery;
        target.addEffect(new MobEffectInstance(ModEffects.IMPERIO.get(), duration, 0, false, true, true));
        CONTROLLED.put(target.getUUID(), caster.getUUID());
        if (target instanceof Mob mob) {
            mob.setTarget(null);
        }
        if (target instanceof ServerPlayer victim) {
            victim.displayClientMessage(Component.translatable("message.hogwartsmod.imperio_victim", caster.getDisplayName())
                    .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        }
        Vec3 head = target.position().add(0, target.getBbHeight() + 0.3, 0);
        SpellFx.particle(server, ModParticles.RING.get(), getColor(), 1.2f, 16, head, Vec3.ZERO);
        SpellFx.burst(server, ModParticles.SPARK.get(), getColor(), 0.12f, 18, head, 16, 0.2);
        data.addMastery(this, 1, getXpPerUse());
    }

    public void tick(MinecraftServer server) {
        Iterator<Map.Entry<UUID, UUID>> it = CONTROLLED.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, UUID> entry = it.next();
            LivingEntity puppet = find(server, entry.getKey());
            ServerPlayer master = server.getPlayerList().getPlayer(entry.getValue());
            if (puppet == null || !puppet.isAlive() || !puppet.hasEffect(ModEffects.IMPERIO.get()) || master == null
                    || master.level() != puppet.level()) {
                if (puppet != null) {
                    puppet.removeEffect(ModEffects.IMPERIO.get());
                }
                it.remove();
                continue;
            }
            double dist = puppet.distanceTo(master);
            if (puppet instanceof Mob mob) {
                LivingEntity foe = master.getLastHurtMob();
                if (foe == null || !foe.isAlive() || foe == mob || foe.distanceTo(mob) > 24) {
                    foe = master.getLastHurtByMob();
                }
                if (foe != null && foe.isAlive() && foe != mob && master.tickCount - Math.max(master.getLastHurtMobTimestamp(), master.getLastHurtByMobTimestamp()) < 200) {
                    mob.setTarget(foe);
                } else {
                    if (mob.getTarget() == master) {
                        mob.setTarget(null);
                    }
                    if (dist > 4 && mob.tickCount % 10 == 0) {
                        mob.getNavigation().moveTo(master, 1.2);
                    }
                }
            } else if (puppet instanceof Player victim && dist > 4) {
                Vec3 pull = master.position().subtract(victim.position()).normalize().scale(0.18);
                victim.setDeltaMovement(victim.getDeltaMovement().multiply(0.5, 1, 0.5).add(pull.x, 0, pull.z));
                victim.hurtMarked = true;
            }
            if (puppet.tickCount % 8 == 0 && puppet.level() instanceof ServerLevel level) {
                Vec3 head = puppet.position().add(0, puppet.getBbHeight() + 0.35, 0);
                double a = puppet.tickCount * 0.3;
                SpellFx.particle(level, ModParticles.SPARK.get(), getColor(), 0.1f, 12, head.add(Math.cos(a) * 0.35, 0, Math.sin(a) * 0.35), new Vec3(0, 0.01, 0));
            }
        }
    }

    @Nullable
    private static LivingEntity find(MinecraftServer server, UUID id) {
        for (ServerLevel level : server.getAllLevels()) {
            Entity e = level.getEntity(id);
            if (e instanceof LivingEntity living) {
                return living;
            }
        }
        return null;
    }
}

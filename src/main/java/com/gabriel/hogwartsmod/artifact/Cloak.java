package com.gabriel.hogwartsmod.artifact;

import com.gabriel.hogwartsmod.HogwartsMod;
import com.gabriel.hogwartsmod.fx.SpellFx;
import com.gabriel.hogwartsmod.particle.ModParticles;
import com.gabriel.hogwartsmod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HogwartsMod.MOD_ID)
public final class Cloak {
    private static final String KEY = "HogwartsCapa";
    private static final int DRAPE_TICKS = 24;
    private static final java.util.Map<java.util.UUID, Integer> DRAPING = new java.util.HashMap<>();

    private Cloak() {
    }

    public static boolean wears(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.INVISIBILITY_CLOAK.get())
                || CuriosCompat.wears(entity, ModItems.INVISIBILITY_CLOAK.get());
    }

    public static boolean isActive(Player player) {
        return player.getPersistentData().getBoolean(KEY);
    }

    public static void toggle(ServerPlayer player) {
        if (DRAPING.containsKey(player.getUUID())) {
            return;
        }
        if (isActive(player)) {
            set(player, false, "message.hogwartsmod.cloak_off");
            com.gabriel.hogwartsmod.network.ModNetwork.playAnimation(player, "capa_tirar");
        } else if (wears(player)) {
            DRAPING.put(player.getUUID(), 0);
            com.gabriel.hogwartsmod.network.ModNetwork.playAnimation(player, "capa_vestir");
            player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.9f, 0.8f);
        } else {
            player.displayClientMessage(Component.translatable("message.hogwartsmod.cloak_missing").withStyle(ChatFormatting.GRAY), true);
        }
    }

    public static void reveal(Player player) {
        if (player instanceof ServerPlayer sp && DRAPING.remove(sp.getUUID()) != null) {
            com.gabriel.hogwartsmod.network.ModNetwork.playAnimation(sp, "");
        }
        if (player instanceof ServerPlayer sp && isActive(sp)) {
            set(sp, false, "message.hogwartsmod.cloak_revealed");
        }
    }

    private static void set(ServerPlayer player, boolean on, String message) {
        player.getPersistentData().putBoolean(KEY, on);
        if (on) {
            refresh(player);
            for (Mob mob : player.serverLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32), m -> m.getTarget() == player)) {
                mob.setTarget(null);
            }
        } else {
            MobEffectInstance effect = player.getEffect(MobEffects.INVISIBILITY);
            if (effect != null && effect.getDuration() <= 80 && !effect.isVisible()) {
                player.removeEffect(MobEffects.INVISIBILITY);
            }
        }
        ServerLevel level = player.serverLevel();
        Vec3 center = player.position().add(0, 1, 0);
        var random = level.getRandom();
        for (int i = 0; i < 30; i++) {
            Vec3 p = center.add(random.nextGaussian() * 0.35, random.nextGaussian() * 0.6, random.nextGaussian() * 0.35);
            SpellFx.particle(level, ModParticles.SPARK.get(), 0xD8E4F0, 0.08f, 18, p, new Vec3(0, on ? -0.02 : 0.02, 0));
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_ELYTRA, SoundSource.PLAYERS, 1.0f, on ? 1.4f : 0.9f);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.6f, on ? 0.7f : 1.3f);
        player.displayClientMessage(Component.translatable(message).withStyle(ChatFormatting.GRAY), true);
    }

    private static void refresh(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0, false, false, false));
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Integer drape = DRAPING.get(player.getUUID());
        if (drape != null) {
            drape(player, drape + 1);
            return;
        }
        if (!isActive(player)) {
            return;
        }
        if (!wears(player) || !player.isAlive()) {
            set(player, false, "message.hogwartsmod.cloak_off");
            return;
        }
        if (player.tickCount % 20 == 0) {
            refresh(player);
        }
    }

    // -- Puxando a capa invisível por cima do corpo

    private static void drape(ServerPlayer player, int tick) {
        if (!wears(player) || !player.isAlive()) {
            DRAPING.remove(player.getUUID());
            return;
        }
        DRAPING.put(player.getUUID(), tick);
        ServerLevel level = player.serverLevel();
        var random = level.getRandom();
        if (tick >= 8) {
            float t = (tick - 8) / (float) (DRAPE_TICKS - 8);
            double y = player.getY() + 2.1 - t * 2.1;
            for (int i = 0; i < 10; i++) {
                double ang = random.nextDouble() * Math.PI * 2;
                Vec3 p = new Vec3(player.getX() + Math.cos(ang) * 0.42, y + random.nextGaussian() * 0.05, player.getZ() + Math.sin(ang) * 0.42);
                SpellFx.particle(level, ModParticles.SPARK.get(), random.nextBoolean() ? 0xE8F0FF : 0xB8C8E8, 0.06f, 14, p, new Vec3(0, -0.015, 0));
            }
        }
        if (tick == 12) {
            level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_ELYTRA, SoundSource.PLAYERS, 0.8f, 1.5f);
        }
        if (tick >= DRAPE_TICKS) {
            DRAPING.remove(player.getUUID());
            set(player, true, "message.hogwartsmod.cloak_on");
        }
    }

    @SubscribeEvent
    public static void visibility(LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof Player player && isActive(player)) {
            event.modifyVisibility(0.0);
        }
    }

    @SubscribeEvent
    public static void target(LivingChangeTargetEvent event) {
        if (event.getNewTarget() instanceof Player player && isActive(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void attack(AttackEntityEvent event) {
        reveal(event.getEntity());
    }
}

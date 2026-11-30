package com.gabriel.hogwartsmod.artifact;

import com.gabriel.hogwartsmod.HogwartsMod;
import com.gabriel.hogwartsmod.fx.SpellFx;
import com.gabriel.hogwartsmod.network.PlayerFxPacket;
import com.gabriel.hogwartsmod.particle.ModParticles;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = HogwartsMod.MOD_ID)
public final class TimeTurner {
    public static final int SECONDS = 5;
    public static final int COOLDOWN = 20 * 60;
    private static final int HISTORY = SECONDS * 20;
    private static final int REWIND_TICKS = 25;
    private static final Map<UUID, Deque<Snapshot>> HISTORY_BY_PLAYER = new HashMap<>();
    private static final Map<UUID, Rewind> REWINDING = new HashMap<>();

    private record Snapshot(ResourceKey<Level> dimension, Vec3 pos, float yaw, float pitch, float health, int food, float saturation, int fire, int air) {
    }

    private static final class Rewind {
        final List<Snapshot> path;
        int tick;

        Rewind(List<Snapshot> path) {
            this.path = path;
        }
    }

    private TimeTurner() {
    }

    public static boolean isRewinding(ServerPlayer player) {
        return REWINDING.containsKey(player.getUUID());
    }

    public static boolean start(ServerPlayer player) {
        Deque<Snapshot> history = HISTORY_BY_PLAYER.get(player.getUUID());
        if (history == null || history.size() < HISTORY / 2 || isRewinding(player)) {
            player.displayClientMessage(Component.translatable("message.hogwartsmod.time_turner_wait").withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        List<Snapshot> path = new ArrayList<>();
        Iterator<Snapshot> it = history.descendingIterator();
        while (it.hasNext()) {
            Snapshot s = it.next();
            if (s.dimension() != player.level().dimension()) {
                break;
            }
            path.add(s);
        }
        if (path.size() < 10) {
            player.displayClientMessage(Component.translatable("message.hogwartsmod.time_turner_wait").withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        REWINDING.put(player.getUUID(), new Rewind(path));
        history.clear();
        player.stopRiding();
        player.setNoGravity(true);
        SpellFx.sendState(player, PlayerFxPacket.Kind.TIME_TURN, true);
        ServerLevel level = player.serverLevel();
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 0.6f);
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8f, 1.6f);
        return true;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Rewind rewind = REWINDING.get(player.getUUID());
        if (rewind != null) {
            step(player, rewind);
            return;
        }
        if (!player.isAlive()) {
            return;
        }
        Deque<Snapshot> history = HISTORY_BY_PLAYER.computeIfAbsent(player.getUUID(), id -> new ArrayDeque<>());
        history.addLast(new Snapshot(player.level().dimension(), player.position(), player.getYRot(), player.getXRot(), player.getHealth(),
                player.getFoodData().getFoodLevel(), player.getFoodData().getSaturationLevel(), player.getRemainingFireTicks(), player.getAirSupply()));
        while (history.size() > HISTORY) {
            history.removeFirst();
        }
    }

    private static void step(ServerPlayer player, Rewind rewind) {
        rewind.tick++;
        int n = rewind.path.size();
        int index = Math.min(n - 1, Math.round(rewind.tick * (n - 1) / (float) REWIND_TICKS));
        Snapshot s = rewind.path.get(index);
        Vec3 before = player.position();
        player.connection.teleport(s.pos().x, s.pos().y, s.pos().z, s.yaw(), s.pitch());
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        ServerLevel level = player.serverLevel();
        var random = level.getRandom();
        Vec3 mid = before.add(0, 1, 0);
        for (int i = 0; i < 6; i++) {
            Vec3 p = mid.add(random.nextGaussian() * 0.4, random.nextGaussian() * 0.6, random.nextGaussian() * 0.4);
            SpellFx.particle(level, ModParticles.SPARK.get(), random.nextBoolean() ? 0xFFD66E : 0xFFF2C0, 0.1f, 24, p, Vec3.ZERO);
        }
        SpellFx.particle(level, ModParticles.RING.get(), 0xFFD66E, 1.2f, 8, s.pos().add(0, 0.1, 0), Vec3.ZERO);
        if (rewind.tick % 3 == 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_HAT.get(), SoundSource.PLAYERS, 0.5f, 2.0f - rewind.tick * 0.03f);
        }
        if (index >= n - 1) {
            finish(player, s);
        }
    }

    private static void finish(ServerPlayer player, Snapshot s) {
        REWINDING.remove(player.getUUID());
        player.setNoGravity(false);
        player.setHealth(Math.max(player.getHealth(), Math.min(player.getMaxHealth(), s.health())));
        player.getFoodData().setFoodLevel(Math.max(player.getFoodData().getFoodLevel(), s.food()));
        player.getFoodData().setSaturation(Math.max(player.getFoodData().getSaturationLevel(), s.saturation()));
        player.setRemainingFireTicks(s.fire());
        player.setAirSupply(s.air());
        player.fallDistance = 0;
        SpellFx.sendState(player, PlayerFxPacket.Kind.TIME_TURN, false);
        ServerLevel level = player.serverLevel();
        Vec3 center = player.position().add(0, 1, 0);
        SpellFx.flash(level, center, 0xFFD66E, 2.2f);
        SpellFx.particle(level, ModParticles.RING.get(), 0xFFD66E, 2.4f, 14, player.position().add(0, 0.1, 0), Vec3.ZERO);
        SpellFx.burst(level, ModParticles.STAR.get(), 0xFFE9A8, 0.4f, 14, center, 10, 0.35);
        level.playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.9f, 1.4f);
        player.displayClientMessage(Component.translatable("message.hogwartsmod.time_turner_done", SECONDS).withStyle(ChatFormatting.GOLD), true);
    }

    @SubscribeEvent
    public static void invulnerable(LivingAttackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isRewinding(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        HISTORY_BY_PLAYER.remove(event.getEntity().getUUID());
        if (REWINDING.remove(event.getEntity().getUUID()) != null) {
            event.getEntity().setNoGravity(false);
        }
    }

    @SubscribeEvent
    public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        HISTORY_BY_PLAYER.remove(event.getEntity().getUUID());
    }
}

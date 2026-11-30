package com.gabriel.hogwartsmod.spell;

import com.gabriel.hogwartsmod.HogwartsMod;
import com.gabriel.hogwartsmod.registry.ModEffects;
import com.gabriel.hogwartsmod.spell.impl.ImperioSpell;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = HogwartsMod.MOD_ID)
public final class SpellEvents {

    private SpellEvents() {
    }

    public static boolean isPetrified(Entity entity) {
        return entity instanceof LivingEntity living && living.hasEffect(ModEffects.PETRIFIED.get());
    }

    public static boolean isDominated(Entity entity) {
        return entity instanceof LivingEntity living && living.hasEffect(ModEffects.IMPERIO.get());
    }

    @SubscribeEvent
    public static void serverTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Spells.WINGARDIUM_LEVIOSA.releaseStale(event.getServer());
        Spells.IMPERIO.tick(event.getServer());
    }

    @SubscribeEvent
    public static void changeTarget(LivingChangeTargetEvent event) {
        LivingEntity mob = event.getEntity();
        LivingEntity target = event.getNewTarget();
        if (target == null) {
            return;
        }
        if (isPetrified(mob)) {
            event.setCanceled(true);
            return;
        }
        UUID master = ImperioSpell.masterOf(mob);
        if (master != null && isDominated(mob) && (target.getUUID().equals(master) || master.equals(ImperioSpell.masterOf(target)))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void attack(LivingAttackEvent event) {
        Entity source = event.getSource().getEntity();
        if (source == null || source != event.getSource().getDirectEntity()) {
            return;
        }
        if (isPetrified(source)) {
            event.setCanceled(true);
            return;
        }
        UUID master = ImperioSpell.masterOf(source);
        if (master != null && isDominated(source) && event.getEntity().getUUID().equals(master)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void jump(LivingEvent.LivingJumpEvent event) {
        if (isPetrified(event.getEntity())) {
            LivingEntity e = event.getEntity();
            e.setDeltaMovement(e.getDeltaMovement().multiply(1, 0, 1));
        }
    }

    @SubscribeEvent
    public static void breakSpeed(PlayerEvent.BreakSpeed event) {
        if (isPetrified(event.getEntity())) {
            event.setNewSpeed(0);
        }
    }

    @SubscribeEvent
    public static void rightClickItem(PlayerInteractEvent.RightClickItem event) {
        block(event, event.getEntity());
    }

    @SubscribeEvent
    public static void rightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        block(event, event.getEntity());
    }

    @SubscribeEvent
    public static void interactEntity(PlayerInteractEvent.EntityInteract event) {
        block(event, event.getEntity());
    }

    private static void block(PlayerInteractEvent event, Player player) {
        if (isPetrified(player) && event.isCancelable()) {
            event.setCanceled(true);
        }
    }
}

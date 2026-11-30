package com.gabriel.hogwartsmod.entity;

import com.gabriel.hogwartsmod.fx.SpellFx;
import com.gabriel.hogwartsmod.particle.ModParticles;
import com.gabriel.hogwartsmod.registry.ModEntities;
import com.gabriel.hogwartsmod.spell.Spell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.UUID;

public class ShieldDomeEntity extends Entity {
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(ShieldDomeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(ShieldDomeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MAX_LIFE = SynchedEntityData.defineId(ShieldDomeEntity.class, EntityDataSerializers.INT);
    public static final int COLOR = 0x8CC4FF;
    private UUID owner;

    public ShieldDomeEntity(EntityType<? extends ShieldDomeEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public ShieldDomeEntity(Level level, Vec3 pos, float radius, int life, UUID owner) {
        this(ModEntities.SHIELD_DOME.get(), level);
        setPos(pos);
        entityData.set(RADIUS, radius);
        entityData.set(LIFE, life);
        entityData.set(MAX_LIFE, life);
        this.owner = owner;
    }

    public float getRadius() {
        return entityData.get(RADIUS);
    }

    public int getLife() {
        return entityData.get(LIFE);
    }

    public int getMaxLife() {
        return Math.max(1, entityData.get(MAX_LIFE));
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(RADIUS, 5f);
        entityData.define(LIFE, 200);
        entityData.define(MAX_LIFE, 200);
    }

    public boolean contains(Vec3 point) {
        return point.distanceToSqr(position()) < getRadius() * getRadius();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        int life = getLife() - 1;
        entityData.set(LIFE, life);
        if (life <= 0) {
            server.playSound(null, blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0f, 1.2f);
            SpellFx.burst(server, ModParticles.SPARK.get(), COLOR, 0.14f, 20, position().add(0, 1, 0), 30, 0.4);
            discard();
            return;
        }
        float r = getRadius();
        for (Entity e : server.getEntities(this, getBoundingBox().inflate(r + 2))) {
            if (e instanceof Projectile projectile) {
                Entity shooter = projectile.getOwner();
                if (shooter != null && contains(shooter.position())) {
                    continue;
                }
                if (projectile instanceof SpellProjectileEntity spellShot) {
                    Spell spell = spellShot.getSpell();
                    if (spell != null && spell.bypassesShield()) {
                        continue;
                    }
                }
                if (contains(projectile.position().add(projectile.getDeltaMovement()))) {
                    Vec3 hit = projectile.position();
                    SpellFx.flash(server, hit, COLOR, 1.4f);
                    SpellFx.particle(server, ModParticles.RING.get(), COLOR, 1.2f, 10, hit, Vec3.ZERO);
                    SpellFx.burst(server, ModParticles.SPARK.get(), COLOR, 0.14f, 12, hit, 14, 0.3);
                    server.playSound(null, projectile.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f, 1.4f);
                    projectile.discard();
                }
            } else if (e instanceof LivingEntity living && living instanceof Enemy && !living.getUUID().equals(owner)) {
                Vec3 offset = living.position().subtract(position()).multiply(1, 0, 1);
                double dist = offset.length();
                if (dist < r + 0.6) {
                    Vec3 out = (dist < 0.01 ? new Vec3(1, 0, 0) : offset.normalize());
                    living.setDeltaMovement(out.scale(0.6).add(0, 0.2, 0));
                    living.hurtMarked = true;
                    if (tickCount % 10 == 0) {
                        Vec3 at = position().add(out.scale(r)).add(0, living.getBbHeight() / 2, 0);
                        SpellFx.flash(server, at, COLOR, 1.0f);
                    }
                }
            }
        }
        if (tickCount % 3 == 0) {
            var random = server.getRandom();
            double a = random.nextDouble() * Math.PI * 2;
            double b = random.nextDouble() * Math.PI / 2;
            Vec3 p = position().add(Math.cos(a) * Math.cos(b) * r, Math.sin(b) * r, Math.sin(a) * Math.cos(b) * r);
            SpellFx.particle(server, ModParticles.SPARK.get(), COLOR, 0.1f, 20, p, Vec3.ZERO);
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128 * 128;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(RADIUS, tag.getFloat("Radius"));
        entityData.set(LIFE, tag.getInt("Life"));
        entityData.set(MAX_LIFE, tag.getInt("MaxLife"));
        if (tag.hasUUID("Owner")) {
            owner = tag.getUUID("Owner");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Radius", getRadius());
        tag.putInt("Life", getLife());
        tag.putInt("MaxLife", getMaxLife());
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}

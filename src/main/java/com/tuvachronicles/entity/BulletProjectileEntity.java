package com.tuvachronicles.entity;

import com.tuvachronicles.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class BulletProjectileEntity extends ThrownItemEntity {
    private float damage = 10.0f;
    private boolean plasma = false;
    private int lifeTicks = 0;

    public BulletProjectileEntity(EntityType<? extends ThrownItemEntity> type, World world) {
        super(type, world);
    }

    public BulletProjectileEntity(World world, LivingEntity owner, float damage, boolean plasma) {
        super(ModEntities.BULLET_PROJECTILE, owner, world);
        this.damage = damage;
        this.plasma = plasma;
    }

    @Override
    protected Item getDefaultItem() {
        return plasma ? ModItems.PLASMA_BOLT : ModItems.BULLET;
    }

    @Override
    protected float getGravity() {
        return plasma ? 0.001f : 0.008f;
    }

    @Override
    public void tick() {
        super.tick();
        lifeTicks++;
        if (lifeTicks > 60) {
            this.discard();
            return;
        }
        if (this.getWorld() instanceof ServerWorld sw && lifeTicks % 2 == 0) {
            sw.spawnParticles(plasma ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.CRIT,
                    this.getX(), this.getY(), this.getZ(), 1, 0, 0, 0, 0.01);
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
        Entity target = hitResult.getEntity();
        Entity owner = this.getOwner();
        if (target == owner) return;

        target.damage(this.getDamageSources().thrown(this, owner), damage);
        if (target instanceof LivingEntity living) {
            living.timeUntilRegen = 0;
            if (plasma) {
                living.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 80, 0));
                living.setOnFireFor(2);
            }
        }
        this.playSound(SoundEvents.ENTITY_ARROW_HIT, 0.7f, plasma ? 1.5f : 1.0f);
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient) {
            if (this.getWorld() instanceof ServerWorld sw && plasma) {
                sw.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        this.getX(), this.getY(), this.getZ(), 8, 0.2, 0.2, 0.2, 0.05);
            }
            this.discard();
        }
    }
}

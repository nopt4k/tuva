package com.tuvachronicles.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class WarTankEntity extends HostileEntity implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.war_tank.idle");
    private static final RawAnimation DRIVE = RawAnimation.begin().thenLoop("animation.war_tank.drive");
    private static final RawAnimation FIRE = RawAnimation.begin().thenPlay("animation.war_tank.fire");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int cannonCooldown = 65;
    private int recoilTicks = 0;

    public WarTankEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.3f);
    }

    public static DefaultAttributeContainer.Builder createTankAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 220.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 12.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 60.0);
    }

    @Override protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.7));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 36.0f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override public boolean isFireImmune() { return true; }

    @Override public boolean damage(DamageSource source, float amount) {
        boolean ok = super.damage(source, amount);
        if (ok && !this.getWorld().isClient) {
            BloodFx.splashRobotSparks(this, 2);
            this.playSound(SoundEvents.BLOCK_ANVIL_LAND, 0.65f, 1.35f);
        }
        return ok;
    }

    @Override public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        if (recoilTicks > 0) recoilTicks--;
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.canSee(target) && this.squaredDistanceTo(target) < 42 * 42 && --cannonCooldown <= 0) {
            cannonCooldown = 68;
            recoilTicks = 12;
            BulletProjectileEntity shell = new BulletProjectileEntity(this.getWorld(), this, 13.0f, false);
            shell.setVelocity(target.getX() - this.getX(), target.getBodyY(0.5) - shell.getY(), target.getZ() - this.getZ(), 2.8f, 1.0f);
            this.getWorld().spawnEntity(shell);
            this.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE, 1.6f, 0.85f);
            if (this.getWorld() instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 1.8, this.getZ(), 2, 0.8, 0.4, 0.8, 0.05);
            }
        }
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        c.add(new AnimationController<>(this, "drive", 4, s -> s.setAndContinue(s.isMoving() ? DRIVE : IDLE)));
        c.add(new AnimationController<>(this, "fire", 2, s -> recoilTicks > 0 ? s.setAndContinue(FIRE) : PlayState.STOP));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}

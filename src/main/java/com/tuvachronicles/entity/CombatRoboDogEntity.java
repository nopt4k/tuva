package com.tuvachronicles.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CombatRoboDogEntity extends HostileEntity implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.robo_dog.idle");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.robo_dog.run");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.robo_dog.attack");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int laserCooldown = 42;
    private int leapCooldown = 75;

    public CombatRoboDogEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.25f);
    }

    public static DefaultAttributeContainer.Builder createRoboDogAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 110.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.36)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 10.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.65)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 58.0);
    }

    @Override protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.28, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.85));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 32.0f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override public boolean isFireImmune() { return true; }

    @Override public boolean damage(DamageSource source, float amount) {
        boolean ok = super.damage(source, amount);
        if (ok && !this.getWorld().isClient) BloodFx.splashRobotSparks(this, 2);
        return ok;
    }

    @Override public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.canSee(target)) {
            double d2 = this.squaredDistanceTo(target);
            if (d2 < 36 * 36 && --laserCooldown <= 0) {
                laserCooldown = 36;
                BulletProjectileEntity bolt = new BulletProjectileEntity(this.getWorld(), this, 8.5f, true);
                bolt.setVelocity(target.getX() - this.getX(), target.getBodyY(0.5) - bolt.getY(), target.getZ() - this.getZ(), 3.2f, 0.9f);
                this.getWorld().spawnEntity(bolt);
                this.playSound(SoundEvents.BLOCK_BEACON_ACTIVATE, 0.9f, 1.55f);
            }
            if (d2 > 25.0 && d2 < 250.0 && --leapCooldown <= 0) {
                leapCooldown = 80;
                Vec3d dir = target.getPos().subtract(this.getPos()).normalize();
                this.addVelocity(dir.x * 1.15, 0.45, dir.z * 1.15); this.velocityModified = true;
                this.playSound(SoundEvents.ENTITY_WOLF_GROWL, 1.2f, 1.35f);
            }
        }
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        c.add(new AnimationController<>(this, "move", 4, s -> s.setAndContinue(s.isMoving() ? RUN : IDLE)));
        c.add(new AnimationController<>(this, "atk", 2, s -> this.handSwinging ? s.setAndContinue(ATTACK) : PlayState.STOP));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}

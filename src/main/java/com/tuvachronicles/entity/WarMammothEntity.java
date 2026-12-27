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
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class WarMammothEntity extends HostileEntity implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.war_mammoth.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.war_mammoth.walk");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.war_mammoth.attack");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int stompCooldown = 90;

    public WarMammothEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.3f);
    }

    public static DefaultAttributeContainer.Builder createMammothAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 150.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 11.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.85)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 54.0);
    }

    @Override protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.75));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 28.0f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override public boolean damage(DamageSource source, float amount) {
        boolean ok = super.damage(source, amount);
        if (ok && !this.getWorld().isClient) BloodFx.splashBlood(this, 2);
        return ok;
    }

    @Override public void tick() {
        super.tick();
        if (!this.getWorld().isClient && this.getTarget() != null && this.squaredDistanceTo(this.getTarget()) < 64.0 && --stompCooldown <= 0) {
            stompCooldown = 100;
            this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 1.5f, 0.75f);
            if (this.getWorld() instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.4, this.getZ(), 18, 2.2, 0.3, 2.2, 0.08);
                for (PlayerEntity p : sw.getEntitiesByClass(PlayerEntity.class, this.getBoundingBox().expand(5.5, 2.5, 5.5), pl -> !pl.isSpectator())) {
                    Vec3d push = p.getPos().subtract(this.getPos()).normalize().multiply(1.1);
                    p.addVelocity(push.x, 0.65, push.z); p.velocityModified = true;
                    p.damage(this.getDamageSources().mobAttack(this), 7.5f);
                }
            }
        }
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        c.add(new AnimationController<>(this, "move", 4, s -> s.setAndContinue(s.isMoving() ? WALK : IDLE)));
        c.add(new AnimationController<>(this, "atk", 2, s -> this.handSwinging ? s.setAndContinue(ATTACK) : PlayState.STOP));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}

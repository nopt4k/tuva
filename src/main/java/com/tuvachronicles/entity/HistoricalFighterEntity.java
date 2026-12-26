package com.tuvachronicles.entity;

import com.tuvachronicles.item.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * GeckoLib-animated Historical Era Fighter (Scythian, Mongol, 1914 Bandit, 1941 Soldier, Shanghai Drone)
 */
public class HistoricalFighterEntity extends HostileEntity implements GeoEntity {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.historical_fighter.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.historical_fighter.walk");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("animation.historical_fighter.attack");
    private static final RawAnimation ANIM_AIM = RawAnimation.begin().thenLoop("animation.historical_fighter.aim");

    private static final TrackedData<Integer> VARIANT =
            DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> RANGED =
            DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> AIMING =
            DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private int shootCooldown = 30;

    public HistoricalFighterEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createFighterAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 36.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.29)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.5)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(VARIANT, 0);
        this.dataTracker.startTracking(RANGED, false);
        this.dataTracker.startTracking(AIMING, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 24.0f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 4, state -> {
            if (state.isMoving()) {
                return state.setAndContinue(ANIM_WALK);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));

        controllers.add(new AnimationController<>(this, "combat", 2, state -> {
            if (this.isAimingWeapon()) {
                return state.setAndContinue(ANIM_AIM);
            }
            if (this.handSwinging) {
                return state.setAndContinue(ANIM_ATTACK);
            }
            return PlayState.STOP;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    public void configure(int variant, boolean ranged, double maxHealth, double attackDamage, double speed) {
        this.dataTracker.set(VARIANT, variant);
        this.dataTracker.set(RANGED, ranged);
        var hpAttr = this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (hpAttr != null) hpAttr.setBaseValue(maxHealth);
        this.setHealth((float) maxHealth);
        var dmgAttr = this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        if (dmgAttr != null) dmgAttr.setBaseValue(attackDamage);
        var spdAttr = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (spdAttr != null) spdAttr.setBaseValue(speed);

        switch (variant) {
            case 0 -> this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ranged ? ModItems.SCYTHIAN_BOW : ModItems.NOMAD_SABER));
            case 1 -> this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ranged ? ModItems.SCYTHIAN_BOW : ModItems.NOMAD_SABER));
            case 2 -> this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ranged ? ModItems.REVOLVER_1914 : Items.IRON_AXE));
            case 3 -> this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ranged ? ModItems.MOSIN_RIFLE : Items.IRON_SWORD));
            case 4 -> this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.SHANGHAI_PLASMA_CARBINE));
        }
        this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0f);
    }

    public int getVariant() { return this.dataTracker.get(VARIANT); }
    public boolean isRangedFighter() { return this.dataTracker.get(RANGED); }
    public boolean isAimingWeapon() { return this.dataTracker.get(AIMING); }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient && isRangedFighter()) {
            LivingEntity target = this.getTarget();
            boolean shouldAim = false;
            if (target != null && target.isAlive() && this.canSee(target)) {
                double distSq = this.squaredDistanceTo(target);
                if (distSq < 32 * 32 && distSq > 4.0) {
                    shouldAim = true;
                    if (--shootCooldown <= 0) {
                        int v = getVariant();
                        boolean plasma = (v == 4);
                        float dmg = switch (v) {
                            case 2 -> 5.0f;
                            case 3 -> 7.0f;
                            case 4 -> 8.0f;
                            default -> 4.5f;
                        };
                        BulletProjectileEntity shot = new BulletProjectileEntity(this.getWorld(), this, dmg, plasma);
                        double dx = target.getX() - this.getX();
                        double dy = target.getBodyY(0.5) - shot.getY();
                        double dz = target.getZ() - this.getZ();
                        shot.setVelocity(dx, dy, dz, plasma ? 2.6f : 2.1f, 3.0f);
                        this.getWorld().spawnEntity(shot);
                        this.playSound(plasma ? SoundEvents.BLOCK_BEACON_ACTIVATE : SoundEvents.ENTITY_ARROW_SHOOT, 0.8f, 1.1f);
                        shootCooldown = plasma ? 24 : 38;
                    }
                }
            }
            this.dataTracker.set(AIMING, shouldAim);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Variant", getVariant());
        nbt.putBoolean("Ranged", isRangedFighter());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(VARIANT, nbt.getInt("Variant"));
        this.dataTracker.set(RANGED, nbt.getBoolean("Ranged"));
    }
}

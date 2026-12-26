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
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * GeckoLib-animated Historical Era Fighter with Tactical Warrior Classes (Eras 1-4):
 * - CLASS_MELEE  (0): Standard warrior / raider
 * - CLASS_ARCHER (1): Ranged archer / marksman
 * - CLASS_MEDIC  (2): Field Medic / Steppe Healer (heals wounded allies around them!)
 * - CLASS_RIDER  (3): Cavalry Rider (fast mounted horseman!)
 * - CLASS_HEAVY  (4): Shield-Bearer / Heavy Vanguard (shield + knockback resistance)
 */
public class HistoricalFighterEntity extends HostileEntity implements GeoEntity {
    public static final int CLASS_MELEE  = 0;
    public static final int CLASS_ARCHER = 1;
    public static final int CLASS_MEDIC  = 2;
    public static final int CLASS_RIDER  = 3;
    public static final int CLASS_HEAVY  = 4;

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
    private static final TrackedData<Integer> WARRIOR_CLASS =
            DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private int shootCooldown = 30;
    private int healCooldown = 65;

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
        this.dataTracker.startTracking(WARRIOR_CLASS, CLASS_MELEE);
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
        configureClass(variant, ranged ? CLASS_ARCHER : CLASS_MELEE, ranged, maxHealth, attackDamage, speed);
    }

    public void configureClass(int variant, int warriorClass, boolean ranged,
                               double maxHealth, double attackDamage, double speed) {
        this.dataTracker.set(VARIANT, variant);
        this.dataTracker.set(WARRIOR_CLASS, warriorClass);
        this.dataTracker.set(RANGED, ranged);

        var hpAttr = this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (hpAttr != null) hpAttr.setBaseValue(maxHealth);
        this.setHealth((float) maxHealth);
        var dmgAttr = this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        if (dmgAttr != null) dmgAttr.setBaseValue(attackDamage);
        var spdAttr = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (spdAttr != null) spdAttr.setBaseValue(speed);

        if (warriorClass == CLASS_HEAVY) {
            var kb = this.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
            if (kb != null) kb.setBaseValue(0.65);
            this.equipStack(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            this.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
        }

        if (warriorClass == CLASS_MEDIC) {
            this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.TUVA_TEA));
        } else {
            switch (variant) {
                case 0, 1 -> this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ranged ? ModItems.SCYTHIAN_BOW : ModItems.NOMAD_SABER));
                case 2 -> this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ranged ? ModItems.REVOLVER_1914 : Items.IRON_AXE));
                case 3 -> this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ranged ? ModItems.MOSIN_RIFLE : Items.IRON_SWORD));
                case 4 -> this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.SHANGHAI_PLASMA_CARBINE));
                default -> this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.NOMAD_SABER));
            }
        }
        this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0f);
    }

    public int getVariant() { return this.dataTracker.get(VARIANT); }
    public int getWarriorClass() { return this.dataTracker.get(WARRIOR_CLASS); }
    public boolean isRangedFighter() { return this.dataTracker.get(RANGED); }
    public boolean isAimingWeapon() { return this.dataTracker.get(AIMING); }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        // COMBAT MEDIC CLASS: Periodically heals wounded nearby ally warriors!
        if (getWarriorClass() == CLASS_MEDIC && --healCooldown <= 0) {
            healCooldown = 75;
            if (this.getWorld() instanceof ServerWorld sw) {
                List<HostileEntity> allies = sw.getEntitiesByClass(HostileEntity.class,
                        this.getBoundingBox().expand(10.0, 4.0, 10.0),
                        e -> e.isAlive() && e.getHealth() < e.getMaxHealth());
                if (!allies.isEmpty()) {
                    for (HostileEntity ally : allies) {
                        ally.heal(7.0f);
                        sw.spawnParticles(ParticleTypes.HEART, ally.getX(), ally.getBodyY(0.85), ally.getZ(), 4, 0.35, 0.35, 0.35, 0.04);
                    }
                    sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getBodyY(0.7), this.getZ(), 10, 0.8, 0.6, 0.8, 0.05);
                    sw.playSound(null, this.getX(), this.getY(), this.getZ(),
                            SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.HOSTILE, 0.8f, 1.35f);
                }
            }
        }

        // RANGED SHOOTING LOGIC
        if (isRangedFighter()) {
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
        nbt.putInt("WarriorClass", getWarriorClass());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(VARIANT, nbt.getInt("Variant"));
        this.dataTracker.set(RANGED, nbt.getBoolean("Ranged"));
        this.dataTracker.set(WARRIOR_CLASS, nbt.getInt("WarriorClass"));
    }
}

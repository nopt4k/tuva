package com.tuvachronicles.entity;

import com.tuvachronicles.item.ModItems;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.data.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

public class HistoricalFighterEntity extends HostileEntity implements GeoEntity {
    public static final int CLASS_MELEE = 0, CLASS_ARCHER = 1, CLASS_MEDIC = 2, CLASS_RIDER = 3, CLASS_HEAVY = 4;
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.historical_fighter.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.historical_fighter.walk");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("animation.historical_fighter.attack");
    private static final RawAnimation ANIM_AIM = RawAnimation.begin().thenLoop("animation.historical_fighter.aim");

    private static final TrackedData<Integer> VARIANT = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> RANGED = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> AIMING = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> WARRIOR_CLASS = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private int shootCooldown = 26, healCooldown = 55, chargeCooldown = 50;

    public HistoricalFighterEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world); this.setStepHeight(1.1f);
    }

    public static DefaultAttributeContainer.Builder createFighterAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.31)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.5).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 56.0);
    }

    @Override protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(VARIANT, 0); this.dataTracker.startTracking(RANGED, false);
        this.dataTracker.startTracking(AIMING, false); this.dataTracker.startTracking(WARRIOR_CLASS, CLASS_MELEE);
    }

    @Override protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.24, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.85));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 28.0f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 4, s -> s.setAndContinue(s.isMoving() ? ANIM_WALK : ANIM_IDLE)));
        controllers.add(new AnimationController<>(this, "combat", 2, s -> this.isAimingWeapon() ? s.setAndContinue(ANIM_AIM) : (this.handSwinging ? s.setAndContinue(ANIM_ATTACK) : PlayState.STOP)));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return this.geoCache; }

    public void configure(int variant, boolean ranged, double maxHealth, double attackDamage, double speed) {
        configureClass(variant, ranged ? CLASS_ARCHER : CLASS_MELEE, ranged, maxHealth, attackDamage, speed);
    }

    public void configureClass(int variant, int warriorClass, boolean ranged, double maxHealth, double attackDamage, double speed) {
        this.dataTracker.set(VARIANT, variant); this.dataTracker.set(WARRIOR_CLASS, warriorClass); this.dataTracker.set(RANGED, ranged);
        var hp = this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH); if (hp != null) hp.setBaseValue(maxHealth); this.setHealth((float) maxHealth);
        var dm = this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE); if (dm != null) dm.setBaseValue(attackDamage);
        var sp = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED); if (sp != null) sp.setBaseValue(speed);
        if (warriorClass == CLASS_HEAVY) {
            var kb = this.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE); if (kb != null) kb.setBaseValue(0.75);
            this.equipStack(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); this.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
        }
        if (warriorClass == CLASS_MEDIC) this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.TUVA_TEA));
        else {
            Item wep = switch (variant) {
                case 0 -> ranged ? ModItems.SCYTHIAN_BOW : ModItems.NOMAD_SABER;
                case 1 -> ranged ? ModItems.HUNNU_BOW : ModItems.TURKIC_KYLYCH;
                case 2 -> ranged ? ModItems.REVOLVER_1914 : ModItems.CAVALRY_SHASHKA;
                case 3 -> ranged ? ModItems.MOSIN_RIFLE : ModItems.PPSH_41;
                case 4 -> ModItems.SHANGHAI_PLASMA_CARBINE;
                default -> ModItems.NOMAD_SABER;
            };
            this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(wep));
        }
        this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0f);
    }

    public int getVariant() { return this.dataTracker.get(VARIANT); }
    public int getWarriorClass() { return this.dataTracker.get(WARRIOR_CLASS); }
    public boolean isRangedFighter() { return this.dataTracker.get(RANGED); }
    public boolean isAimingWeapon() { return this.dataTracker.get(AIMING); }

    @Override public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        LivingEntity target = this.getTarget();

        if (getWarriorClass() == CLASS_RIDER && target != null && target.isAlive()) {
            Entity mover = this.hasVehicle() ? this.getVehicle() : this;
            if (mover != null) {
                mover.setStepHeight(1.25f);
                double d2 = mover.squaredDistanceTo(target);
                if (d2 > 14.0 && d2 < 45.0 * 45.0 && --chargeCooldown <= 0) {
                    Vec3d dir = target.getPos().subtract(mover.getPos()).normalize();
                    mover.addVelocity(dir.x * 1.0, 0.22, dir.z * 1.0); mover.velocityModified = true;
                    if (this.getWorld() instanceof ServerWorld sw) {
                        sw.spawnParticles(ParticleTypes.CLOUD, mover.getX(), mover.getY() + 0.3, mover.getZ(), 8, 0.5, 0.2, 0.5, 0.05);
                        sw.playSound(null, mover.getX(), mover.getY(), mover.getZ(), SoundEvents.ENTITY_HORSE_GALLOP, SoundCategory.HOSTILE, 1.1f, 1.15f);
                    }
                    chargeCooldown = 44;
                }
            }
        }
        if (getWarriorClass() == CLASS_MEDIC && --healCooldown <= 0) {
            healCooldown = 58;
            if (this.getWorld() instanceof ServerWorld sw) {
                List<HostileEntity> allies = sw.getEntitiesByClass(HostileEntity.class, this.getBoundingBox().expand(12.0, 5.0, 12.0), e -> e.isAlive() && e.getHealth() < e.getMaxHealth());
                if (!allies.isEmpty()) {
                    for (HostileEntity ally : allies) { ally.heal(8.5f); sw.spawnParticles(ParticleTypes.HEART, ally.getX(), ally.getBodyY(0.85), ally.getZ(), 4, 0.35, 0.35, 0.35, 0.04); }
                    sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getBodyY(0.7), this.getZ(), 10, 0.8, 0.6, 0.8, 0.05);
                }
            }
        }
        if (isRangedFighter()) {
            boolean aim = false;
            if (target != null && target.isAlive() && this.canSee(target)) {
                double d2 = this.squaredDistanceTo(target);
                if (d2 < 38 * 38 && d2 > 3.5) {
                    aim = true;
                    if (--shootCooldown <= 0) {
                        int v = getVariant(); boolean plasma = (v == 4);
                        float dmg = switch (v) { case 2 -> 6.0f; case 3 -> 8.0f; case 4 -> 9.5f; default -> 5.5f; };
                        BulletProjectileEntity shot = new BulletProjectileEntity(this.getWorld(), this, dmg, plasma);
                        shot.setVelocity(target.getX() - this.getX(), target.getBodyY(0.5) - shot.getY(), target.getZ() - this.getZ(), plasma ? 2.9f : 2.35f, 2.2f);
                        this.getWorld().spawnEntity(shot);
                        this.playSound(plasma ? SoundEvents.BLOCK_BEACON_ACTIVATE : SoundEvents.ENTITY_ARROW_SHOOT, 0.85f, 1.15f);
                        shootCooldown = plasma ? 19 : 30;
                    }
                }
            }
            this.dataTracker.set(AIMING, aim);
        }
    }

    @Override public void writeCustomDataToNbt(NbtCompound nbt) { super.writeCustomDataToNbt(nbt); nbt.putInt("Variant", getVariant()); nbt.putBoolean("Ranged", isRangedFighter()); nbt.putInt("WarriorClass", getWarriorClass()); }
    @Override public void readCustomDataFromNbt(NbtCompound nbt) { super.readCustomDataFromNbt(nbt); this.dataTracker.set(VARIANT, nbt.getInt("Variant")); this.dataTracker.set(RANGED, nbt.getBoolean("Ranged")); this.dataTracker.set(WARRIOR_CLASS, nbt.getInt("WarriorClass")); }
}

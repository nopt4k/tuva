package com.tuvachronicles.entity;

import com.tuvachronicles.campaign.CampaignManager;
import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.item.PrisonerItem;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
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
    private static final RawAnimation ANIM_DOWNED = RawAnimation.begin()
            .thenPlay("animation.historical_fighter.fall_down")
            .thenLoop("animation.historical_fighter.downed_breathe");

    private static final TrackedData<Integer> VARIANT = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> RANGED = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> AIMING = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> WARRIOR_CLASS = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> WOUND_STAGE = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> WOUND_PATTERN = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> HURT_EXPR = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> DOWNED = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> ROBOTIC = DataTracker.registerData(HistoricalFighterEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private int shootCooldown = 26, healCooldown = 55, chargeCooldown = 50;
    private int downedTimer = 0;
    private boolean canBeDowned = true;
    private String originalDisplayName = "Воин эпохи";

    public HistoricalFighterEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.1f);
    }

    public static DefaultAttributeContainer.Builder createFighterAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.31)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.5).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 56.0);
    }

    @Override protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(VARIANT, 0);
        this.dataTracker.startTracking(RANGED, false);
        this.dataTracker.startTracking(AIMING, false);
        this.dataTracker.startTracking(WARRIOR_CLASS, CLASS_MELEE);
        this.dataTracker.startTracking(WOUND_STAGE, 0);
        this.dataTracker.startTracking(WOUND_PATTERN, 0);
        this.dataTracker.startTracking(HURT_EXPR, 0);
        this.dataTracker.startTracking(DOWNED, false);
        this.dataTracker.startTracking(ROBOTIC, false);
    }

    @Override protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.24, false) {
            @Override public boolean canStart() { return !isDowned() && super.canStart(); }
            @Override public boolean shouldContinue() { return !isDowned() && super.shouldContinue(); }
        });
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.85) {
            @Override public boolean canStart() { return !isDowned() && super.canStart(); }
        });
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 28.0f) {
            @Override public boolean canStart() { return !isDowned() && super.canStart(); }
        });
        this.targetSelector.add(1, new RevengeGoal(this) {
            @Override public boolean canStart() { return !isDowned() && super.canStart(); }
        });
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true) {
            @Override public boolean canStart() { return !isDowned() && super.canStart(); }
        });
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 4, s -> {
            if (this.isDowned()) return s.setAndContinue(ANIM_DOWNED);
            return s.setAndContinue(s.isMoving() ? ANIM_WALK : ANIM_IDLE);
        }));
        controllers.add(new AnimationController<>(this, "combat", 2, s -> {
            if (this.isDowned()) return PlayState.STOP;
            return this.isAimingWeapon() ? s.setAndContinue(ANIM_AIM) : (this.handSwinging ? s.setAndContinue(ANIM_ATTACK) : PlayState.STOP);
        }));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return this.geoCache; }

    public void setBossNonCapturable() { this.canBeDowned = false; }

    public void configure(int variant, boolean ranged, double maxHealth, double attackDamage, double speed) {
        configureClass(variant, ranged ? CLASS_ARCHER : CLASS_MELEE, ranged, maxHealth, attackDamage, speed);
    }

    public void configureClass(int variant, int warriorClass, boolean ranged, double maxHealth, double attackDamage, double speed) {
        this.dataTracker.set(VARIANT, variant);
        this.dataTracker.set(WARRIOR_CLASS, warriorClass);
        this.dataTracker.set(RANGED, ranged);
        this.dataTracker.set(WOUND_STAGE, 0);
        this.dataTracker.set(WOUND_PATTERN, this.random.nextInt(4));
        this.dataTracker.set(DOWNED, false);
        // Variant 14 = Modern Kyzyl Shanghai Drone (robotic!)
        this.dataTracker.set(ROBOTIC, variant == 14);

        var hp = this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH); if (hp != null) hp.setBaseValue(maxHealth); this.setHealth((float) maxHealth);
        var dm = this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE); if (dm != null) dm.setBaseValue(attackDamage);
        var sp = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED); if (sp != null) sp.setBaseValue(speed);
        if (warriorClass == CLASS_HEAVY) {
            var kb = this.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE); if (kb != null) kb.setBaseValue(0.75);
            this.equipStack(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); this.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
        }
        if (warriorClass == CLASS_MEDIC) {
            this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.TUVA_TEA));
        } else {
            Item wep = switch (variant) {
                case 0 -> ModItems.FLINT_SPEAR;
                case 1 -> ModItems.BRONZE_AXE;
                case 2 -> ranged ? ModItems.SCYTHIAN_BOW : ModItems.NOMAD_SABER;
                case 3 -> ranged ? ModItems.HUNNU_BOW : ModItems.NOMAD_SABER;
                case 4 -> ranged ? ModItems.HUNNU_BOW : ModItems.TURKIC_KYLYCH;
                case 5 -> ranged ? ModItems.HUNNU_BOW : ModItems.POR_BAZHYN_HALBERD;
                case 6 -> ranged ? ModItems.SCYTHIAN_BOW : ModItems.NOMAD_SABER;
                case 7 -> ranged ? ModItems.MATCHLOCK_PISHCHAL : ModItems.TURKIC_KYLYCH;
                case 8 -> ranged ? ModItems.FLINTLOCK_RIFLE : Items.IRON_AXE;
                case 9 -> ranged ? ModItems.REVOLVER_1914 : Items.IRON_AXE;
                case 10 -> ranged ? ModItems.REVOLVER_1914 : ModItems.CAVALRY_SHASHKA;
                case 11 -> ranged ? ModItems.MOSIN_RIFLE : ModItems.PPSH_41;
                case 12 -> ModItems.AK_47;
                case 13 -> ranged ? ModItems.SAWED_OFF_SHOTGUN : Items.IRON_SWORD;
                case 14, 16 -> ModItems.SHANGHAI_PLASMA_CARBINE;
                case 15 -> ModItems.IMPERIAL_GLAIVE;
                case 17 -> ModItems.MOON_RAILGUN;
                case 18 -> ModItems.GRAVITY_HAMMER;
                case 19 -> ModItems.THUNDER_VAJRA;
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
    public int getWoundStage() { return this.dataTracker.get(WOUND_STAGE); }
    public int getWoundPattern() { return this.dataTracker.get(WOUND_PATTERN); }
    public int getHurtExpressionTicks() { return this.dataTracker.get(HURT_EXPR); }
    public boolean isDowned() { return this.dataTracker.get(DOWNED); }
    public boolean isRobotic() { return this.dataTracker.get(ROBOTIC); }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient) return super.damage(source, amount);

        // If ALREADY DOWNED: ANY hit executes (finishes them off) dramatically!
        if (isDowned()) {
            if (isRobotic()) BloodFx.splashRobotSparks(this, 3);
            else BloodFx.splashBlood(this, 3);
            this.playSound(isRobotic() ? SoundEvents.ENTITY_GENERIC_EXPLODE : SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 0.85f);
            if (source.getAttacker() instanceof ServerPlayerEntity sp) {
                int reward = 2 + this.random.nextInt(3);
                sp.giveItemStack(new ItemStack(ModItems.TUVA_AKSHA, reward));
                sp.sendMessage(Text.literal(isRobotic()
                        ? "§b⚡ Вы добили робота! §6+" + reward + " Акша"
                        : "§c☠ Вы добили раненого врага! §6+" + reward + " Акша"), true);
            }
            this.setHealth(0.0f);
            this.onDeath(source);
            this.discard();
            return true;
        }

        // Check if this hit would be lethal -> chance to enter DOWNED (barely breathing) state!
        float predictedHp = this.getHealth() - amount;
        if (predictedHp <= 0.0f && canBeDowned && this.random.nextFloat() < 0.72f) {
            enterDownedState(source);
            return true;
        }

        boolean hit = super.damage(source, amount);
        if (hit) {
            // Facial expression pain grimace + Blood/Sparks + Progressive Bruises & Wounds!
            this.dataTracker.set(HURT_EXPR, 20);
            if (isRobotic()) {
                BloodFx.splashRobotSparks(this, 1);
            } else {
                BloodFx.splashBlood(this, amount >= 10f ? 2 : 1);
                float pct = this.getHealth() / Math.max(1f, this.getMaxHealth());
                int stage = pct < 0.28f ? 3 : (pct < 0.58f ? 2 : (pct < 0.88f ? 1 : 0));
                if (stage > getWoundStage()) {
                    this.dataTracker.set(WOUND_STAGE, stage);
                    if (stage == 3) this.dataTracker.set(WOUND_PATTERN, 4);
                }
            }
        }
        return hit;
    }

    private void enterDownedState(DamageSource source) {
        if (this.hasVehicle()) this.stopRiding();
        if (this.hasCustomName()) this.originalDisplayName = this.getCustomName().getString();
        this.dataTracker.set(DOWNED, true);
        this.dataTracker.set(WOUND_STAGE, 4);
        this.dataTracker.set(WOUND_PATTERN, 5); // Critical multi-wound face & torso!
        this.dataTracker.set(HURT_EXPR, 25);
        this.dataTracker.set(AIMING, false);
        this.setHealth(12.0f);
        this.setTarget(null);
        this.getNavigation().stop();
        this.setVelocity(0, 0, 0);
        this.downedTimer = 600; // 30 seconds before bleeding out

        if (isRobotic()) {
            BloodFx.splashRobotSparks(this, 2);
            this.setCustomName(Text.literal("§b⚡ [СЛОМАН — ЛКМ: Добить! В плен нельзя!]"));
        } else {
            BloodFx.splashBlood(this, 2);
            this.setCustomName(Text.literal("§c🩸 [РАНЕН • Еле дышит — ПКМ: В Плен | ЛКМ: Добить]"));
        }
        this.setCustomNameVisible(true);
        this.playSound(SoundEvents.ENTITY_PLAYER_HURT, 1.1f, 0.72f);

        // Immediately count as neutralized for wave progress so waves NEVER get stuck!
        CampaignManager.onEntityIncapacitated(this, source);
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.MAIN_HAND && isDowned()) {
            if (!this.getWorld().isClient && player instanceof ServerPlayerEntity sp) {
                if (isRobotic()) {
                    sp.sendMessage(Text.literal("§c⚡ Робота нельзя взять в плен — его можно только добить (ЛКМ)!"), true);
                    this.playSound(SoundEvents.BLOCK_ANVIL_LAND, 0.6f, 1.5f);
                } else {
                    TuvaEra era = TuvaEra.fromWorld(sp.getServerWorld());
                    ItemStack bond = PrisonerItem.createFor(this.originalDisplayName, era.title);
                    sp.giveItemStack(bond);
                    sp.playSound(SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, SoundCategory.PLAYERS, 1.0f, 0.9f);
                    sp.sendMessage(Text.literal("§a🪢 Вы взяли врага в плен! §eПродай пленника Негативному NPC (врагам за 30 Акша) или в Магазин (за 20 Акша)!"), false);
                    this.discard();
                }
            }
            return ActionResult.SUCCESS;
        }
        return super.interactMob(player, hand);
    }

    @Override public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        int expr = getHurtExpressionTicks();
        if (expr > 0) this.dataTracker.set(HURT_EXPR, expr - 1);

        // Downed barely-breathing state!
        if (isDowned()) {
            this.setTarget(null);
            this.getNavigation().stop();
            this.setVelocity(0, this.getVelocity().y, 0);
            if (this.age % 22 == 0 && this.getWorld() instanceof ServerWorld sw) {
                if (isRobotic()) sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.35, this.getZ(), 4, 0.3, 0.15, 0.3, 0.04);
                else {
                    sw.spawnParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.35, this.getZ(), 1, 0.15, 0.05, 0.15, 0.01);
                    if (this.age % 44 == 0) BloodFx.splashBlood(this, 0);
                }
            }
            if (--downedTimer <= 0) {
                this.discard();
            }
            return;
        }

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
                List<HostileEntity> allies = sw.getEntitiesByClass(HostileEntity.class, this.getBoundingBox().expand(12.0, 5.0, 12.0), e -> e.isAlive() && e.getHealth() < e.getMaxHealth() && !(e instanceof HistoricalFighterEntity hf && hf.isDowned()));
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
                        int v = getVariant(); boolean plasma = (v >= 14 && v <= 19);
                        float dmg = plasma ? 9.5f : (v >= 10 ? 7.5f : 5.5f);
                        BulletProjectileEntity shot = new BulletProjectileEntity(this.getWorld(), this, dmg, plasma);
                        shot.setVelocity(target.getX() - this.getX(), target.getBodyY(0.5) - shot.getY(), target.getZ() - this.getZ(), plasma ? 2.9f : 2.35f, 2.2f);
                        this.getWorld().spawnEntity(shot);
                        this.playSound(plasma ? SoundEvents.BLOCK_BEACON_ACTIVATE : SoundEvents.ENTITY_ARROW_SHOOT, 0.85f, 1.15f);
                        shootCooldown = plasma ? 20 : 30;
                    }
                }
            }
            this.dataTracker.set(AIMING, aim);
        }
    }

    @Override public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Variant", getVariant()); nbt.putBoolean("Ranged", isRangedFighter());
        nbt.putInt("WarriorClass", getWarriorClass()); nbt.putInt("WoundStage", getWoundStage());
        nbt.putInt("WoundPattern", getWoundPattern()); nbt.putBoolean("Downed", isDowned());
        nbt.putBoolean("Robotic", isRobotic());
    }

    @Override public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(VARIANT, nbt.getInt("Variant")); this.dataTracker.set(RANGED, nbt.getBoolean("Ranged"));
        this.dataTracker.set(WARRIOR_CLASS, nbt.getInt("WarriorClass")); this.dataTracker.set(WOUND_STAGE, nbt.getInt("WoundStage"));
        this.dataTracker.set(WOUND_PATTERN, nbt.getInt("WoundPattern")); this.dataTracker.set(DOWNED, nbt.getBoolean("Downed"));
        this.dataTracker.set(ROBOTIC, nbt.getBoolean("Robotic"));
    }
}

package com.tuvachronicles.entity;

import com.tuvachronicles.campaign.DogJokes;
import com.tuvachronicles.network.ModNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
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
 * GeckoLib-animated Bipedal Sentient / Imperial / Cybernetic / Titan Dog!
 */
public class BipedalDogEntity extends HostileEntity implements GeoEntity {
    public static final int VAR_FRIENDLY_TUVA = 0;
    public static final int VAR_IMPERIAL_GUARD = 1;
    public static final int VAR_IMPERIAL_BOSS = 2;
    public static final int VAR_CYBER_DOG = 3;
    public static final int VAR_CYBER_BOSS = 4;
    public static final int VAR_TITAN_DOG = 5;

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.bipedal_dog.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.bipedal_dog.walk");
    private static final RawAnimation ANIM_ENRAGED_RUN = RawAnimation.begin().thenLoop("animation.bipedal_dog.enraged_run");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("animation.bipedal_dog.attack");
    private static final RawAnimation ANIM_SLAM = RawAnimation.begin().thenPlay("animation.bipedal_dog.slam");

    private static final TrackedData<Integer> VARIANT =
            DataTracker.registerData(BipedalDogEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> ENRAGED =
            DataTracker.registerData(BipedalDogEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> SLAMMING =
            DataTracker.registerData(BipedalDogEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Float> RENDER_SCALE =
            DataTracker.registerData(BipedalDogEntity.class, TrackedDataHandlerRegistry.FLOAT);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    private int abilityTimer = 60;
    private int slamChargeTicks = 0;
    private int chatterCooldown = 140;
    private boolean aggroAnnounced = false;

    public BipedalDogEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createDogAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 45.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 7.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.35)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 56.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(VARIANT, VAR_CYBER_DOG);
        this.dataTracker.startTracking(ENRAGED, false);
        this.dataTracker.startTracking(SLAMMING, false);
        this.dataTracker.startTracking(RENDER_SCALE, 1.15f);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.18, false) {
            @Override
            public boolean canStart() {
                return !isFriendly() && super.canStart();
            }
        });
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.75));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 28.0f));
        this.targetSelector.add(1, new RevengeGoal(this) {
            @Override
            public boolean canStart() {
                return !isFriendly() && super.canStart();
            }
        });
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true) {
            @Override
            public boolean canStart() {
                return !isFriendly() && super.canStart();
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 4, state -> {
            if (this.isSlamming()) {
                return state.setAndContinue(ANIM_SLAM);
            }
            if (state.isMoving()) {
                return state.setAndContinue(this.isEnraged() ? ANIM_ENRAGED_RUN : ANIM_WALK);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));

        controllers.add(new AnimationController<>(this, "combat", 2, state -> {
            if (this.handSwinging && !this.isSlamming()) {
                return state.setAndContinue(ANIM_ATTACK);
            }
            return PlayState.STOP;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    public void configure(int variant, float scale, double maxHp, double damage, double speed) {
        this.dataTracker.set(VARIANT, variant);
        this.dataTracker.set(RENDER_SCALE, scale);
        this.dataTracker.set(ENRAGED, false);
        this.dataTracker.set(SLAMMING, false);

        var hp = this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (hp != null) hp.setBaseValue(maxHp);
        this.setHealth((float) maxHp);
        var dmg = this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        if (dmg != null) dmg.setBaseValue(damage);
        var spd = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (spd != null) spd.setBaseValue(speed);
        if (variant == VAR_TITAN_DOG) {
            var kb = this.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
            if (kb != null) kb.setBaseValue(1.0);
        }
        this.calculateDimensions();
    }

    public int getVariant() { return this.dataTracker.get(VARIANT); }
    public boolean isFriendly() { return getVariant() == VAR_FRIENDLY_TUVA; }
    public boolean isEnraged() { return this.dataTracker.get(ENRAGED); }
    public boolean isSlamming() { return this.dataTracker.get(SLAMMING); }
    public float getRenderScale() { return this.dataTracker.get(RENDER_SCALE); }

    @Override
    public boolean isFireImmune() {
        return getVariant() >= VAR_CYBER_DOG;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        int var = getVariant();
        if (var == VAR_FRIENDLY_TUVA) {
            this.setTarget(null);
            return;
        }

        LivingEntity target = this.getTarget();
        MinecraftServer server = this.getServer();

        if ((var == VAR_CYBER_DOG || var == VAR_CYBER_BOSS) && target != null && target.isAlive()) {
            if (!isEnraged() && this.squaredDistanceTo(target) < 32 * 32) {
                this.dataTracker.set(ENRAGED, true);
                this.playSound(SoundEvents.ENTITY_WOLF_GROWL, 1.6f, 0.55f);
                if (!aggroAnnounced && server != null) {
                    aggroAnnounced = true;
                    String msg = (var == VAR_CYBER_BOSS)
                            ? "§c[АЛЬФА-КИБЕРПЁС] §fОБНАРУЖЕНЫ ЧУЖАКИ ИЗ ПРОШЛОГО! ПРОТОКОЛ УНИЧТОЖЕНИЯ!"
                            : "§d[Кибер-Пёс Шанхая] §c*КРАСНЫЕ ГЛАЗА ВСПЫХИВАЮТ* §fГАВ-РРР! ОБНАРУЖЕНЫ НАРУШИТЕЛИ! УБИТЬ!";
                    server.getPlayerManager().broadcast(Text.literal(msg), false);
                    ModNetworking.sendFxToAll(server, ModNetworking.FX_CYBER_GLITCH, 0.85f, 30);
                }
            }
            if (--abilityTimer <= 0 && this.canSee(target)) {
                BulletProjectileEntity bolt = new BulletProjectileEntity(this.getWorld(), this,
                        var == VAR_CYBER_BOSS ? 9.0f : 6.0f, true);
                bolt.setVelocity(target.getX() - this.getX(),
                        target.getBodyY(0.5) - bolt.getY(),
                        target.getZ() - this.getZ(), 2.8f, 1.5f);
                this.getWorld().spawnEntity(bolt);
                this.playSound(SoundEvents.BLOCK_BEACON_DEACTIVATE, 0.9f, 1.6f);
                abilityTimer = (var == VAR_CYBER_BOSS) ? 35 : 65;
            }
        }

        if ((var == VAR_IMPERIAL_GUARD || var == VAR_IMPERIAL_BOSS) && target != null) {
            if (--chatterCooldown <= 0 && server != null) {
                chatterCooldown = 220;
                server.getPlayerManager().broadcast(Text.literal(DogJokes.randomImperialQuote()), false);
            }
            if (var == VAR_IMPERIAL_BOSS && --abilityTimer <= 0) {
                this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 1.4f, 0.85f);
                if (this.getWorld() instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.5, this.getZ(),
                            30, 2.0, 0.5, 2.0, 0.08);
                }
                abilityTimer = 110;
            }
        }

        if (var == VAR_TITAN_DOG && target != null && target.isAlive()) {
            if (slamChargeTicks > 0) {
                slamChargeTicks--;
                this.setVelocity(0, this.getVelocity().y, 0);
                if (this.getWorld() instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 3.5, this.getZ(),
                            18, 2.5, 1.2, 2.5, 0.1);
                }
                if (slamChargeTicks == 0) {
                    executeTitanGroundSlam(server);
                }
            } else if (--abilityTimer <= 0) {
                this.dataTracker.set(SLAMMING, true);
                this.slamChargeTicks = 30;
                this.playSound(SoundEvents.ENTITY_WITHER_SPAWN, 1.6f, 0.6f);
                if (server != null) {
                    server.getPlayerManager().broadcast(
                            Text.literal("§4§l[ТИТАН-ПЁС] §c«ПОЧУВСТВУЙТЕ ГНЕВ РАЗЛОМА ГРОМА!» §e(ПРЫГАЙТЕ! УДАР ПО ЗЕМЛЕ!)"),
                            false
                    );
                }
                boolean phase2 = this.getHealth() < this.getMaxHealth() * 0.5f;
                abilityTimer = phase2 ? 85 : 120;
            }
        }
    }

    private void executeTitanGroundSlam(MinecraftServer server) {
        this.dataTracker.set(SLAMMING, false);
        if (!(this.getWorld() instanceof ServerWorld sw)) return;

        Vec3d center = this.getPos();
        sw.playSound(null, center.x, center.y, center.z,
                SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.HOSTILE, 4.0f, 0.65f);
        sw.playSound(null, center.x, center.y, center.z,
                SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 3.5f, 0.55f);

        if (server != null) {
            ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 2.4f, 35);
            ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 0.95f, 18);
        }

        int rings = this.getHealth() < this.getMaxHealth() * 0.5f ? 8 : 5;
        for (int i = 0; i < rings; i++) {
            double angle = (Math.PI * 2.0 * i) / rings + this.random.nextDouble() * 0.4;
            double dist = 5.5 + this.random.nextDouble() * 8.0;
            double ex = center.x + Math.cos(angle) * dist;
            double ez = center.z + Math.sin(angle) * dist;
            double ey = center.y;

            sw.createExplosion(this, ex, ey, ez, 2.6f, World.ExplosionSourceType.MOB);

            LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
            if (bolt != null) {
                bolt.refreshPositionAfterTeleport(ex, ey, ez);
                bolt.setCosmetic(true);
                sw.spawnEntity(bolt);
            }
        }

        Box shockBox = this.getBoundingBox().expand(14.0, 4.0, 14.0);
        List<ServerPlayerEntity> nearby = sw.getEntitiesByClass(ServerPlayerEntity.class, shockBox, p -> !p.isSpectator());
        for (ServerPlayerEntity p : nearby) {
            if (p.isOnGround()) {
                Vec3d push = p.getPos().subtract(center).normalize().multiply(1.35);
                p.addVelocity(push.x, 0.85, push.z);
                p.velocityModified = true;
                p.damage(this.getDamageSources().mobAttack(this), 7.5f);
            } else {
                p.sendMessage(Text.literal("⚡ Отличное уклонение в прыжке!").formatted(Formatting.AQUA), true);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isEnraged() ? SoundEvents.ENTITY_WOLF_GROWL : SoundEvents.ENTITY_WOLF_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.entity.damage.DamageSource source) {
        return SoundEvents.ENTITY_WOLF_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return getVariant() == VAR_TITAN_DOG ? SoundEvents.ENTITY_ENDER_DRAGON_DEATH : SoundEvents.ENTITY_WOLF_DEATH;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Variant", getVariant());
        nbt.putBoolean("Enraged", isEnraged());
        nbt.putFloat("RenderScale", getRenderScale());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(VARIANT, nbt.getInt("Variant"));
        this.dataTracker.set(ENRAGED, nbt.getBoolean("Enraged"));
        if (nbt.contains("RenderScale")) {
            this.dataTracker.set(RENDER_SCALE, nbt.getFloat("RenderScale"));
        }
    }
}

package com.tuvachronicles.entity;

import com.tuvachronicles.campaign.CampaignManager;
import com.tuvachronicles.campaign.DogJokes;
import com.tuvachronicles.network.ModNetworking;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;

public class BipedalDogEntity extends HostileEntity implements GeoEntity {
    public static final int VAR_FRIENDLY_TUVA = 0, VAR_IMPERIAL_GUARD = 1, VAR_IMPERIAL_BOSS = 2, VAR_CYBER_DOG = 3, VAR_CYBER_BOSS = 4, VAR_TITAN_DOG = 5;
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.bipedal_dog.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.bipedal_dog.walk");
    private static final RawAnimation ANIM_ENRAGED_RUN = RawAnimation.begin().thenLoop("animation.bipedal_dog.enraged_run");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("animation.bipedal_dog.attack");
    private static final RawAnimation ANIM_SLAM = RawAnimation.begin().thenPlay("animation.bipedal_dog.slam");

    private static final TrackedData<Integer> VARIANT = DataTracker.registerData(BipedalDogEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> ENRAGED = DataTracker.registerData(BipedalDogEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> SLAMMING = DataTracker.registerData(BipedalDogEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Float> RENDER_SCALE = DataTracker.registerData(BipedalDogEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Integer> BOSS_PHASE = DataTracker.registerData(BipedalDogEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> SHIELDED = DataTracker.registerData(BipedalDogEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private int abilityTimer = 60, slamChargeTicks = 0, chatterCooldown = 140, telegraphTimer = 0, phaseMinionCooldown = 180;
    private final List<Vec3d> pendingStrikes = new ArrayList<>();
    private boolean aggroAnnounced = false, phase2Triggered = false, phase3Triggered = false;

    public BipedalDogEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world); this.setStepHeight(1.25f);
    }

    public static DefaultAttributeContainer.Builder createDogAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 52.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.40)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0);
    }

    @Override protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(VARIANT, VAR_CYBER_DOG); this.dataTracker.startTracking(ENRAGED, false);
        this.dataTracker.startTracking(SLAMMING, false); this.dataTracker.startTracking(RENDER_SCALE, 1.15f);
        this.dataTracker.startTracking(BOSS_PHASE, 1); this.dataTracker.startTracking(SHIELDED, false);
    }

    @Override protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.22, false) { @Override public boolean canStart() { return !isFriendly() && super.canStart(); } });
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.75));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 32.0f));
        this.targetSelector.add(1, new RevengeGoal(this) { @Override public boolean canStart() { return !isFriendly() && super.canStart(); } });
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true) { @Override public boolean canStart() { return !isFriendly() && super.canStart(); } });
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        c.add(new AnimationController<>(this, "movement", 4, s -> this.isSlamming() ? s.setAndContinue(ANIM_SLAM) : (s.isMoving() ? s.setAndContinue(this.isEnraged() ? ANIM_ENRAGED_RUN : ANIM_WALK) : s.setAndContinue(ANIM_IDLE))));
        c.add(new AnimationController<>(this, "combat", 2, s -> (this.handSwinging && !this.isSlamming()) ? s.setAndContinue(ANIM_ATTACK) : PlayState.STOP));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return this.geoCache; }

    public void configure(int variant, float scale, double maxHp, double damage, double speed) {
        this.dataTracker.set(VARIANT, variant); this.dataTracker.set(RENDER_SCALE, scale);
        this.dataTracker.set(ENRAGED, false); this.dataTracker.set(SLAMMING, false);
        this.dataTracker.set(BOSS_PHASE, 1); this.dataTracker.set(SHIELDED, false);
        var hp = this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH); if (hp != null) hp.setBaseValue(maxHp); this.setHealth((float) maxHp);
        var dm = this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE); if (dm != null) dm.setBaseValue(damage);
        var sp = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED); if (sp != null) sp.setBaseValue(speed);
        if (variant == VAR_TITAN_DOG) { var kb = this.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE); if (kb != null) kb.setBaseValue(1.0); }
        this.calculateDimensions();
    }

    public int getVariant() { return this.dataTracker.get(VARIANT); }
    public boolean isFriendly() { return getVariant() == VAR_FRIENDLY_TUVA; }
    public boolean isEnraged() { return this.dataTracker.get(ENRAGED); }
    public boolean isSlamming() { return this.dataTracker.get(SLAMMING); }
    public float getRenderScale() { return this.dataTracker.get(RENDER_SCALE); }
    public int getBossPhase() { return this.dataTracker.get(BOSS_PHASE); }
    public boolean isShielded() { return this.dataTracker.get(SHIELDED); }
    public void setShielded(boolean shielded) { this.dataTracker.set(SHIELDED, shielded); }
    @Override public boolean isFireImmune() { return getVariant() >= VAR_CYBER_DOG; }

    @Override public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient && getVariant() == VAR_TITAN_DOG && isShielded()) {
            this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.4f, 0.8f);
            if (source.getAttacker() instanceof ServerPlayerEntity sp) {
                sp.sendMessage(Text.literal("§d🛡 ЩИТ РАЗЛОМА НЕПРОБИВАЕМ! Разбейте Кристаллы Разлома по краям арены (осталось: " + CampaignManager.getRemainingRiftCrystals() + ")!"), true);
            }
            if (this.getWorld() instanceof ServerWorld sw) sw.spawnParticles(ParticleTypes.ENCHANT, this.getX(), this.getY() + 2.5, this.getZ(), 12, 1.5, 1.5, 1.5, 0.1);
            return false;
        }
        boolean ok = super.damage(source, amount);
        if (ok && !this.getWorld().isClient) {
            if (getVariant() >= VAR_CYBER_DOG && getVariant() != VAR_TITAN_DOG) BloodFx.splashRobotSparks(this, 1);
            else BloodFx.splashBlood(this, 1);
        }
        return ok;
    }

    @Override public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        int var = getVariant();
        if (var == VAR_FRIENDLY_TUVA) { this.setTarget(null); return; }
        LivingEntity target = this.getTarget();
        MinecraftServer server = this.getServer();

        if ((var == VAR_CYBER_DOG || var == VAR_CYBER_BOSS) && target != null && target.isAlive()) {
            if (!isEnraged() && this.squaredDistanceTo(target) < 36 * 36) {
                this.dataTracker.set(ENRAGED, true);
                this.playSound(SoundEvents.ENTITY_WOLF_GROWL, 1.6f, 0.55f);
                if (!aggroAnnounced && server != null) {
                    aggroAnnounced = true;
                    server.getPlayerManager().broadcast(Text.literal(var == VAR_CYBER_BOSS ? "§c[АЛЬФА-КИБЕРПЁС] §fПРОТОКОЛ УНИЧТОЖЕНИЯ!" : "§d[Кибер-Пёс] §c*КРАСНЫЕ ГЛАЗА ВСПЫХИВАЮТ* §fГАВ-РРР!"), false);
                    ModNetworking.sendFxToAll(server, ModNetworking.FX_CYBER_GLITCH, 0.85f, 30);
                }
            }
            if (--abilityTimer <= 0 && this.canSee(target)) {
                BulletProjectileEntity bolt = new BulletProjectileEntity(this.getWorld(), this, var == VAR_CYBER_BOSS ? 10.5f : 7.0f, true);
                bolt.setVelocity(target.getX() - this.getX(), target.getBodyY(0.5) - bolt.getY(), target.getZ() - this.getZ(), 3.0f, 1.2f);
                this.getWorld().spawnEntity(bolt);
                this.playSound(SoundEvents.BLOCK_BEACON_DEACTIVATE, 0.9f, 1.6f);
                abilityTimer = (var == VAR_CYBER_BOSS) ? 28 : 52;
            }
        }
        if ((var == VAR_IMPERIAL_GUARD || var == VAR_IMPERIAL_BOSS) && target != null) {
            if (--chatterCooldown <= 0 && server != null) { chatterCooldown = 220; server.getPlayerManager().broadcast(Text.literal(DogJokes.randomImperialQuote()), false); }
            if (var == VAR_IMPERIAL_BOSS && --abilityTimer <= 0) {
                this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 1.4f, 0.85f);
                if (this.getWorld() instanceof ServerWorld sw) sw.spawnParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.5, this.getZ(), 30, 2.2, 0.6, 2.2, 0.08);
                abilityTimer = 95;
            }
        }

        // 3-PHASE MEGA-DOG DESTROYER!
        if (var == VAR_TITAN_DOG && this.getWorld() instanceof ServerWorld sw) {
            float hpPct = this.getHealth() / Math.max(1f, this.getMaxHealth());
            if (!phase2Triggered && hpPct <= 0.65f) {
                phase2Triggered = true; this.dataTracker.set(BOSS_PHASE, 2); this.setShielded(true);
                this.playSound(SoundEvents.ENTITY_WITHER_SPAWN, 2.5f, 0.55f);
                if (server != null) {
                    ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 1.0f, 22);
                    ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 2.0f, 30);
                    CampaignManager.spawnPhase2RiftCrystals(server, sw, this);
                }
            }
            if (!phase3Triggered && hpPct <= 0.30f) {
                phase3Triggered = true; this.dataTracker.set(BOSS_PHASE, 3); this.setShielded(false); this.dataTracker.set(ENRAGED, true);
                var spd = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED); if (spd != null) spd.setBaseValue(0.39);
                this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 2.5f, 0.65f);
                if (server != null) {
                    ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 2.8f, 40);
                    ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 1.0f, 25);
                    server.getPlayerManager().broadcast(Text.literal("§4§l⚡ [ФАЗА 3 — ЯРОСТЬ УНИЧТОЖИТЕЛЯ!] §c«ВЫ НЕ ОСТАНОВИТЕ РАЗЛОМ! МЕДИКИ И КИБЕР-ПСЫ, В БОЙ!»"), false);
                    CampaignManager.spawnTitanPhaseReinforcements(sw, this.getPos(), 3);
                }
            }
            if (isShielded() && this.age % 4 == 0) {
                for (int i = 0; i < 8; i++) {
                    double a = (this.age * 0.15) + i * Math.PI * 0.25;
                    sw.spawnParticles(ParticleTypes.WITCH, this.getX() + Math.cos(a) * 2.6, this.getY() + 2.4, this.getZ() + Math.sin(a) * 2.6, 1, 0, 0.2, 0, 0.02);
                }
            }
            if (telegraphTimer > 0) {
                telegraphTimer--;
                for (Vec3d pt : pendingStrikes) for (int k = 0; k < 10; k++) {
                    double a = k * (Math.PI * 2.0 / 10.0);
                    sw.spawnParticles(ParticleTypes.FLAME, pt.x + Math.cos(a) * 2.3, pt.y + 0.15, pt.z + Math.sin(a) * 2.3, 1, 0, 0, 0, 0);
                }
                if (telegraphTimer == 0) {
                    for (Vec3d pt : pendingStrikes) {
                        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
                        if (bolt != null) { bolt.refreshPositionAfterTeleport(pt.x, pt.y, pt.z); bolt.setCosmetic(true); sw.spawnEntity(bolt); }
                        for (ServerPlayerEntity p : sw.getEntitiesByClass(ServerPlayerEntity.class, new Box(pt.x - 2.6, pt.y - 2, pt.z - 2.6, pt.x + 2.6, pt.y + 4, pt.z + 2.6), pl -> !pl.isSpectator()))
                            p.damage(this.getDamageSources().lightningBolt(), 8.5f);
                    }
                    sw.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.HOSTILE, 3.0f, 0.8f);
                    pendingStrikes.clear();
                }
            }
            if (--phaseMinionCooldown <= 0 && target != null) {
                int ph = getBossPhase();
                if (ph == 1 || ph == 3) CampaignManager.spawnTitanPhaseReinforcements(sw, this.getPos(), ph);
                phaseMinionCooldown = (ph == 3) ? 260 : 320;
            }
            if (target != null && target.isAlive()) {
                if (slamChargeTicks > 0) {
                    slamChargeTicks--; this.setVelocity(0, this.getVelocity().y, 0);
                    sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 3.5, this.getZ(), 18, 2.5, 1.2, 2.5, 0.1);
                    if (slamChargeTicks == 0) executeTitanGroundSlam(server);
                } else if (--abilityTimer <= 0) {
                    int ph = getBossPhase();
                    if (ph == 2 && telegraphTimer == 0 && server != null) {
                        pendingStrikes.clear();
                        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) if (p.getWorld() == sw && !p.isSpectator()) pendingStrikes.add(p.getPos());
                        if (!pendingStrikes.isEmpty()) { telegraphTimer = 30; server.getPlayerManager().broadcast(Text.literal("§e⚡ [УНИЧТОЖИТЕЛЬ] Красные круги молний! Уходите с места!"), true); }
                        abilityTimer = 85;
                    } else if (ph == 3 && this.random.nextBoolean()) {
                        Vec3d leap = target.getPos().subtract(this.getPos()).normalize();
                        this.addVelocity(leap.x * 1.35, 0.65, leap.z * 1.35); this.velocityModified = true;
                        for (int b = -1; b <= 1; b++) {
                            BulletProjectileEntity bolt = new BulletProjectileEntity(sw, this, 9.5f, true);
                            bolt.setVelocity(target.getX() - this.getX() + b * 2.2, target.getBodyY(0.5) - bolt.getY(), target.getZ() - this.getZ(), 2.9f, 1.0f);
                            sw.spawnEntity(bolt);
                        }
                        this.playSound(SoundEvents.ENTITY_WITHER_SHOOT, 1.6f, 0.7f); abilityTimer = 65;
                    } else {
                        this.dataTracker.set(SLAMMING, true); this.slamChargeTicks = 28;
                        this.playSound(SoundEvents.ENTITY_WITHER_SPAWN, 1.6f, 0.6f);
                        if (server != null) server.getPlayerManager().broadcast(Text.literal("§4§l[ТИТАН-ПЁС] §c«ПОЧУВСТВУЙТЕ ГНЕВ РАЗЛОМА!» §e(ПРЫГАЙТЕ!)"), true);
                        abilityTimer = (ph == 3) ? 75 : 110;
                    }
                }
            }
        }
    }

    private void executeTitanGroundSlam(MinecraftServer server) {
        this.dataTracker.set(SLAMMING, false);
        if (!(this.getWorld() instanceof ServerWorld sw)) return;
        Vec3d center = this.getPos();
        sw.playSound(null, center.x, center.y, center.z, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.HOSTILE, 4.0f, 0.65f);
        sw.playSound(null, center.x, center.y, center.z, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 3.5f, 0.55f);
        if (server != null) { ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 2.4f, 35); ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 0.95f, 18); }
        int rings = getBossPhase() >= 2 ? 8 : 5;
        for (int i = 0; i < rings; i++) {
            double angle = (Math.PI * 2.0 * i) / rings + this.random.nextDouble() * 0.4;
            double dist = 5.5 + this.random.nextDouble() * 9.0;
            double ex = center.x + Math.cos(angle) * dist, ez = center.z + Math.sin(angle) * dist;
            sw.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, ex, center.y + 0.4, ez, 1, 0, 0, 0, 0);
            LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
            if (bolt != null) { bolt.refreshPositionAfterTeleport(ex, center.y, ez); bolt.setCosmetic(true); sw.spawnEntity(bolt); }
        }
        for (ServerPlayerEntity p : sw.getEntitiesByClass(ServerPlayerEntity.class, this.getBoundingBox().expand(15.0, 4.0, 15.0), pl -> !pl.isSpectator())) {
            if (p.isOnGround()) {
                Vec3d push = p.getPos().subtract(center).normalize().multiply(1.4);
                p.addVelocity(push.x, 0.9, push.z); p.velocityModified = true;
                p.damage(this.getDamageSources().mobAttack(this), 9.0f);
            } else p.sendMessage(Text.literal("⚡ Отличное уклонение в прыжке!").formatted(Formatting.AQUA), true);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return isEnraged() ? SoundEvents.ENTITY_WOLF_GROWL : SoundEvents.ENTITY_WOLF_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ENTITY_WOLF_HURT; }
    @Override protected SoundEvent getDeathSound() { return getVariant() == VAR_TITAN_DOG ? SoundEvents.ENTITY_ENDER_DRAGON_DEATH : SoundEvents.ENTITY_WOLF_DEATH; }
    @Override public void writeCustomDataToNbt(NbtCompound nbt) { super.writeCustomDataToNbt(nbt); nbt.putInt("Variant", getVariant()); nbt.putBoolean("Enraged", isEnraged()); nbt.putFloat("RenderScale", getRenderScale()); nbt.putInt("BossPhase", getBossPhase()); nbt.putBoolean("Shielded", isShielded()); }
    @Override public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt); this.dataTracker.set(VARIANT, nbt.getInt("Variant")); this.dataTracker.set(ENRAGED, nbt.getBoolean("Enraged"));
        if (nbt.contains("RenderScale")) this.dataTracker.set(RENDER_SCALE, nbt.getFloat("RenderScale"));
        if (nbt.contains("BossPhase")) this.dataTracker.set(BOSS_PHASE, nbt.getInt("BossPhase"));
        this.dataTracker.set(SHIELDED, nbt.getBoolean("Shielded"));
    }
}

package com.tuvachronicles.entity;

import com.tuvachronicles.sound.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * Heavenly Buddhist Deities descending from the sky in Era VIII (Thunder Rift)
 * to fight alongside the 3 players against the Mega-Destroyer Dog!
 * Variants:
 *  0 = Золотой Будда Шакьямуни (Golden Beams + Nirvana Heal)
 *  1 = Белая Тара (Protective Shields + Silver Lightning)
 *  2 = Гневный Махакала (Wrathful Dharma Fire & Heavy Strikes)
 *  3 = Авалокитешвара (Four-Armed Compassion + Spirit Orbs)
 */
public class BuddhistDeityEntity extends PathAwareEntity implements GeoEntity {
    public static final int VAR_BUDDHA = 0;
    public static final int VAR_WHITE_TARA = 1;
    public static final int VAR_MAHAKALA = 2;
    public static final int VAR_AVALOKITESHVARA = 3;

    private static final RawAnimation ANIM_DESCEND = RawAnimation.begin().thenLoop("animation.buddhist_deity.descend");
    private static final RawAnimation ANIM_FLOAT = RawAnimation.begin().thenLoop("animation.buddhist_deity.float_idle");
    private static final RawAnimation ANIM_CAST = RawAnimation.begin().thenPlay("animation.buddhist_deity.cast_beam");

    private static final TrackedData<Integer> VARIANT =
            DataTracker.registerData(BuddhistDeityEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> DESCENDING =
            DataTracker.registerData(BuddhistDeityEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> CAST_TICKS =
            DataTracker.registerData(BuddhistDeityEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private double targetHoverY = 70.0;
    private int attackCooldown = 45;
    private int auraCooldown = 120;
    private int orbitOffset = 0;

    public BuddhistDeityEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.setInvulnerable(true);
    }

    public static DefaultAttributeContainer.Builder createDeityAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 500.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.35);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(VARIANT, VAR_BUDDHA);
        this.dataTracker.startTracking(DESCENDING, true);
        this.dataTracker.startTracking(CAST_TICKS, 0);
    }

    public void configureDeity(int variant, double hoverY, int orbitIdx) {
        this.dataTracker.set(VARIANT, variant);
        this.dataTracker.set(DESCENDING, true);
        this.targetHoverY = hoverY;
        this.orbitOffset = orbitIdx;
        this.setNoGravity(true);
        this.setPersistent();
        String name = switch (variant) {
            case VAR_BUDDHA -> "§6§l☸ ЗОЛОТОЙ БУДДА ШАКЬЯМУНИ ☸";
            case VAR_WHITE_TARA -> "§b§l✦ БЕЛАЯ ТАРА — ЗАЩИТНИЦА НЕБЕС ✦";
            case VAR_MAHAKALA -> "§c§l🔥 ГНЕВНЫЙ МАХАКАЛА 🔥";
            default -> "§e§l✧ АВАЛОКИТЕШВАРА ✧";
        };
        this.setCustomName(Text.literal(name));
        this.setCustomNameVisible(true);
    }

    public int getVariant() { return this.dataTracker.get(VARIANT); }
    public boolean isDescending() { return this.dataTracker.get(DESCENDING); }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false; // Immortal heavenly avatars
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.getWorld() instanceof ServerWorld sw)) return;

        int ct = this.dataTracker.get(CAST_TICKS);
        if (ct > 0) this.dataTracker.set(CAST_TICKS, ct - 1);

        // 1. EPIC HEAVENLY DESCENT FROM THE SKY!
        if (isDescending()) {
            double nextY = this.getY() - 0.55;
            sw.spawnParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2.0, this.getZ(), 6, 0.9, 1.5, 0.9, 0.03);
            sw.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 0.5, this.getZ(), 4, 0.7, 0.5, 0.7, 0.05);
            if (nextY <= targetHoverY) {
                this.setPos(this.getX(), targetHoverY, this.getZ());
                this.dataTracker.set(DESCENDING, false);
                sw.playSound(null, this.getX(), this.getY(), this.getZ(),
                        ModSounds.SFX_RITUAL_BELL, SoundCategory.MASTER, 1.5f, 1.0f + getVariant() * 0.08f);
                sw.spawnParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.5, this.getZ(), 1, 0, 0, 0, 0);
            } else {
                this.setPos(this.getX(), nextY, this.getZ());
            }
            this.setVelocity(0, 0, 0);
            return;
        }

        // 2. FIND MEGA-DESTROYER DOG (or any hostile mob in the Thunder Rift!)
        Box search = this.getBoundingBox().expand(60.0, 35.0, 60.0);
        LivingEntity target = null;
        List<BipedalDogEntity> dogs = sw.getEntitiesByClass(BipedalDogEntity.class, search,
                d -> d.isAlive() && !d.isFriendly());
        for (BipedalDogEntity d : dogs) {
            if (d.getVariant() == BipedalDogEntity.VAR_TITAN_DOG) {
                target = d;
                break;
            }
            if (target == null) target = d;
        }
        if (target == null) {
            List<HostileEntity> hostiles = sw.getEntitiesByClass(HostileEntity.class, search, LivingEntity::isAlive);
            if (!hostiles.isEmpty()) target = hostiles.get(0);
        }

        // 3. ORBIT MAJESTICALLY ABOVE THE ARENA
        double ang = (this.age * 0.025) + (orbitOffset * Math.PI * 0.5);
        double cx = (target != null) ? target.getX() : 0.5;
        double cz = (target != null) ? target.getZ() : 20.0;
        double destX = cx + Math.cos(ang) * 14.0;
        double destZ = cz + Math.sin(ang) * 14.0;
        double destY = targetHoverY + Math.sin(this.age * 0.07 + orbitOffset) * 1.4;

        Vec3d move = new Vec3d(destX - this.getX(), destY - this.getY(), destZ - this.getZ()).multiply(0.08);
        this.setVelocity(move);
        this.setPos(this.getX() + move.x, this.getY() + move.y, this.getZ() + move.z);

        if (target != null) {
            this.getLookControl().lookAt(target, 30.0f, 30.0f);
        }

        // Ambient golden/sacred particles
        if (this.age % 4 == 0) {
            sw.spawnParticles(getVariant() == VAR_MAHAKALA ? ParticleTypes.FLAME : ParticleTypes.END_ROD,
                    this.getX(), this.getY() + 1.0, this.getZ(), 2, 0.7, 0.5, 0.7, 0.02);
        }

        // 4. ATTACK THE MEGA-DESTROYER DOG WITH HEAVENLY BEAMS & LIGHTNING!
        if (target != null && target.isAlive() && --attackCooldown <= 0) {
            this.dataTracker.set(CAST_TICKS, 18);
            attackCooldown = 95 + this.random.nextInt(45);
            fireHeavenlyBeam(sw, target);
        }

        // 5. BLESS THE 3-PLAYER SQUAD!
        if (--auraCooldown <= 0) {
            auraCooldown = 190;
            MinecraftServer server = this.getServer();
            if (server != null) {
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                    if (p.getWorld() == sw) {
                        if (getVariant() == VAR_BUDDHA) {
                            p.heal(4.0f);
                            p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 1));
                        } else if (getVariant() == VAR_WHITE_TARA) {
                            p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 180, 1));
                            p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 160, 0));
                        } else if (getVariant() == VAR_AVALOKITESHVARA) {
                            p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 160, 1));
                            p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 160, 1));
                        }
                    }
                }
            }
        }
    }

    private void fireHeavenlyBeam(ServerWorld sw, LivingEntity target) {
        Vec3d start = this.getPos().add(0, 2.2, 0);
        Vec3d end = target.getPos().add(0, target.getHeight() * 0.55, 0);
        Vec3d delta = end.subtract(start);
        int steps = 22;
        var particle = switch (getVariant()) {
            case VAR_MAHAKALA -> ParticleTypes.FLAME;
            case VAR_WHITE_TARA -> ParticleTypes.ELECTRIC_SPARK;
            default -> ParticleTypes.END_ROD;
        };
        for (int i = 0; i <= steps; i++) {
            double f = i / (double) steps;
            sw.spawnParticles(particle,
                    start.x + delta.x * f, start.y + delta.y * f, start.z + delta.z * f,
                    2, 0.15, 0.15, 0.15, 0.02);
        }

        float dmg = (target instanceof BipedalDogEntity bd && bd.getVariant() == BipedalDogEntity.VAR_TITAN_DOG) ? ((getVariant() == VAR_MAHAKALA) ? 6.0f : 4.0f) : ((getVariant() == VAR_MAHAKALA) ? 14.0f : 10.0f);
        target.damage(sw.getDamageSources().magic(), dmg);
        target.timeUntilRegen = 0;
        sw.spawnParticles(ParticleTypes.EXPLOSION, end.x, end.y, end.z, 2, 0.6, 0.6, 0.6, 0.05);

        if (getVariant() == VAR_BUDDHA || getVariant() == VAR_MAHAKALA) {
            LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
            if (bolt != null) {
                bolt.refreshPositionAfterTeleport(target.getX(), target.getY(), target.getZ());
                bolt.setCosmetic(true);
                sw.spawnEntity(bolt);
            }
        }
        sw.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ENTITY_EVOKER_CAST_SPELL, SoundCategory.NEUTRAL, 1.3f, 1.15f);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "deity_ctrl", 4, state -> {
            if (this.dataTracker.get(CAST_TICKS) > 0) {
                return state.setAndContinue(ANIM_CAST);
            }
            if (this.isDescending()) {
                return state.setAndContinue(ANIM_DESCEND);
            }
            return state.setAndContinue(ANIM_FLOAT);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Variant", getVariant());
        nbt.putBoolean("Descending", isDescending());
        nbt.putDouble("HoverY", targetHoverY);
        nbt.putInt("OrbitIdx", orbitOffset);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(VARIANT, nbt.getInt("Variant"));
        this.dataTracker.set(DESCENDING, nbt.getBoolean("Descending"));
        if (nbt.contains("HoverY")) this.targetHoverY = nbt.getDouble("HoverY");
        this.orbitOffset = nbt.getInt("OrbitIdx");
    }
}

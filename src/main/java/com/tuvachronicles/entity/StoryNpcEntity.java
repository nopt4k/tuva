package com.tuvachronicles.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Era-authentic Story NPC & Peaceful Citizen!
 * Replaces vanilla villagers completely so every resident matches their historical/modern/cyber era.
 */
public class StoryNpcEntity extends PathAwareEntity implements GeoEntity {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.story_npc.idle");
    private static final RawAnimation ANIM_TALK = RawAnimation.begin().thenLoop("animation.story_npc.talk");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.story_npc.walk");

    private static final TrackedData<Integer> SKIN_TYPE =
            DataTracker.registerData(StoryNpcEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<String> DIALOGUE_ID =
            DataTracker.registerData(StoryNpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Integer> TALK_TICKS =
            DataTracker.registerData(StoryNpcEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> WANDERER =
            DataTracker.registerData(StoryNpcEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    public StoryNpcEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.setInvulnerable(true);
    }

    public static DefaultAttributeContainer.Builder createNpcAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 200.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SKIN_TYPE, 0);
        this.dataTracker.startTracking(DIALOGUE_ID, "ambient_citizen");
        this.dataTracker.startTracking(TALK_TICKS, 0);
        this.dataTracker.startTracking(WANDERER, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 14.0f));
        this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.65) {
            @Override
            public boolean canStart() {
                return StoryNpcEntity.this.isWanderer() && super.canStart();
            }

            @Override
            public boolean shouldContinue() {
                return StoryNpcEntity.this.isWanderer() && super.shouldContinue();
            }
        });
    }

    public void configureNpc(int skinType, String dialogueId) {
        configureNpc(skinType, dialogueId, false);
    }

    public void configureNpc(int skinType, String dialogueId, boolean wanderer) {
        this.dataTracker.set(SKIN_TYPE, skinType);
        this.dataTracker.set(DIALOGUE_ID, dialogueId);
        this.dataTracker.set(WANDERER, wanderer);
        var spd = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (spd != null) spd.setBaseValue(wanderer ? 0.22 : 0.0);
        this.setPersistent();
        this.setInvulnerable(true);
    }

    public int getSkinType() { return this.dataTracker.get(SKIN_TYPE); }
    public String getDialogueId() { return this.dataTracker.get(DIALOGUE_ID); }
    public boolean isWanderer() { return this.dataTracker.get(WANDERER); }
    public void triggerTalkAnimation() { this.dataTracker.set(TALK_TICKS, 55); }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            int t = this.dataTracker.get(TALK_TICKS);
            if (t > 0) this.dataTracker.set(TALK_TICKS, t - 1);
            if (!isWanderer()) {
                this.setVelocity(0, this.getVelocity().y, 0);
            }
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return isWanderer();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "npc_ctrl", 4, state -> {
            if (this.dataTracker.get(TALK_TICKS) > 0) {
                return state.setAndContinue(ANIM_TALK);
            }
            if (state.isMoving() && this.isWanderer()) {
                return state.setAndContinue(ANIM_WALK);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("SkinType", getSkinType());
        nbt.putString("DialogueId", getDialogueId());
        nbt.putBoolean("Wanderer", isWanderer());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(SKIN_TYPE, nbt.getInt("SkinType"));
        if (nbt.contains("DialogueId")) this.dataTracker.set(DIALOGUE_ID, nbt.getString("DialogueId"));
        boolean w = nbt.getBoolean("Wanderer");
        this.dataTracker.set(WANDERER, w);
        var spd = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (spd != null) spd.setBaseValue(w ? 0.22 : 0.0);
    }
}

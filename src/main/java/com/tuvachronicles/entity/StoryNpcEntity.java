package com.tuvachronicles.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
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
 * Story NPC for every Era! Opens the Dark RPG Dialogue Window on Right-Click.
 * Skins: 0=Shaman, 1=Elder, 2=Commissar/1914 Guide, 3=Minusinsk Vendor, 4=Cyber Hacker, 5=Supreme Lama
 */
public class StoryNpcEntity extends PathAwareEntity implements GeoEntity {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.story_npc.idle");
    private static final RawAnimation ANIM_TALK = RawAnimation.begin().thenLoop("animation.story_npc.talk");

    private static final TrackedData<Integer> SKIN_TYPE =
            DataTracker.registerData(StoryNpcEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<String> DIALOGUE_ID =
            DataTracker.registerData(StoryNpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Integer> TALK_TICKS =
            DataTracker.registerData(StoryNpcEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    public StoryNpcEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.setInvulnerable(true);
    }

    public static DefaultAttributeContainer.Builder createNpcAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 200.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SKIN_TYPE, 0);
        this.dataTracker.startTracking(DIALOGUE_ID, "home_keeper");
        this.dataTracker.startTracking(TALK_TICKS, 0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 16.0f));
    }

    public void configureNpc(int skinType, String dialogueId) {
        this.dataTracker.set(SKIN_TYPE, skinType);
        this.dataTracker.set(DIALOGUE_ID, dialogueId);
        this.setPersistent();
        this.setInvulnerable(true);
    }

    public int getSkinType() { return this.dataTracker.get(SKIN_TYPE); }
    public String getDialogueId() { return this.dataTracker.get(DIALOGUE_ID); }
    public void triggerTalkAnimation() { this.dataTracker.set(TALK_TICKS, 55); }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            int t = this.dataTracker.get(TALK_TICKS);
            if (t > 0) this.dataTracker.set(TALK_TICKS, t - 1);
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false; // Story NPCs cannot be accidentally killed during battles
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "npc_ctrl", 4, state -> {
            if (this.dataTracker.get(TALK_TICKS) > 0) {
                return state.setAndContinue(ANIM_TALK);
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
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(SKIN_TYPE, nbt.getInt("SkinType"));
        if (nbt.contains("DialogueId")) this.dataTracker.set(DIALOGUE_ID, nbt.getString("DialogueId"));
    }
}

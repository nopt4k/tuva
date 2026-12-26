package com.tuvachronicles.client.model;

import com.tuvachronicles.entity.BipedalDogEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

/**
 * Custom Bipedal Dog Model (stands upright on 2 legs!)
 * Used for Sentient Tuva Dogs, Imperial Tuva Superpower Dogs,
 * Cybernetic Shanghai-2099 Dogs, and the Mega Titan-Dog!
 */
public class BipedalDogModel extends SinglePartEntityModel<BipedalDogEntity> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart tail;

    public BipedalDogModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.tail = root.getChild("tail");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        // Upright canine head with snout + pointed ears
        ModelPartData head = root.addChild("head",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-4.0f, -7.0f, -4.0f, 8.0f, 7.0f, 7.0f)
                        .uv(0, 14).cuboid(-2.0f, -3.5f, -8.0f, 4.0f, 3.5f, 4.0f) // snout
                        .uv(30, 0).cuboid(-3.8f, -10.5f, -1.5f, 2.5f, 3.5f, 2.0f) // right ear
                        .uv(30, 6).cuboid(1.3f, -10.5f, -1.5f, 2.5f, 3.5f, 2.0f), // left ear
                ModelTransform.pivot(0.0f, 0.0f, 0.0f));

        // Muscular bipedal torso
        root.addChild("body",
                ModelPartBuilder.create()
                        .uv(16, 16).cuboid(-4.5f, 0.0f, -2.5f, 9.0f, 12.0f, 5.0f),
                ModelTransform.pivot(0.0f, 0.0f, 0.0f));

        // Two arms (raise up when slamming ground or enraged!)
        root.addChild("right_arm",
                ModelPartBuilder.create()
                        .uv(44, 16).cuboid(-3.5f, -1.0f, -2.0f, 3.5f, 12.0f, 4.0f),
                ModelTransform.pivot(-4.5f, 1.5f, 0.0f));

        root.addChild("left_arm",
                ModelPartBuilder.create()
                        .uv(44, 16).mirrored().cuboid(0.0f, -1.0f, -2.0f, 3.5f, 12.0f, 4.0f),
                ModelTransform.pivot(4.5f, 1.5f, 0.0f));

        // Two upright legs
        root.addChild("right_leg",
                ModelPartBuilder.create()
                        .uv(0, 24).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                ModelTransform.pivot(-2.2f, 12.0f, 0.0f));

        root.addChild("left_leg",
                ModelPartBuilder.create()
                        .uv(0, 24).mirrored().cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                ModelTransform.pivot(2.2f, 12.0f, 0.0f));

        // Tail sticking out the back
        root.addChild("tail",
                ModelPartBuilder.create()
                        .uv(18, 34).cuboid(-1.5f, -1.0f, 0.0f, 3.0f, 3.0f, 9.0f),
                ModelTransform.pivot(0.0f, 10.5f, 2.5f));

        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(BipedalDogEntity entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * ((float) Math.PI / 180.0f);
        this.head.pitch = headPitch * ((float) Math.PI / 180.0f);

        // Upright walking leg swing
        this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662f) * 1.15f * limbDistance;
        this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 1.15f * limbDistance;

        if (entity.isSlamming()) {
            // TITAN DOG GROUND SLAM POSE: both massive arms raised high overhead!
            this.rightArm.pitch = -2.65f + MathHelper.sin(animationProgress * 0.8f) * 0.15f;
            this.leftArm.pitch = -2.65f + MathHelper.sin(animationProgress * 0.8f) * 0.15f;
            this.rightArm.roll = 0.25f;
            this.leftArm.roll = -0.25f;
        } else if (entity.isEnraged()) {
            // Cyber-Dog enraged lunging arms forward!
            this.rightArm.pitch = -1.35f + MathHelper.cos(limbAngle * 0.6662f) * 0.4f * limbDistance;
            this.leftArm.pitch = -1.35f + MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 0.4f * limbDistance;
            this.rightArm.roll = 0.08f;
            this.leftArm.roll = -0.08f;
        } else {
            this.rightArm.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 0.9f * limbDistance;
            this.leftArm.pitch = MathHelper.cos(limbAngle * 0.6662f) * 0.9f * limbDistance;
            this.rightArm.roll = 0.0f;
            this.leftArm.roll = 0.0f;
        }

        // Tail wag!
        this.tail.pitch = -0.35f;
        this.tail.yaw = MathHelper.sin(animationProgress * (entity.isFriendly() ? 0.35f : 0.15f)) * 0.45f;
    }
}

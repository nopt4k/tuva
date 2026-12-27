package com.tuvachronicles.client.renderer;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.client.model.HistoricalFighterGeoModel;
import com.tuvachronicles.entity.HistoricalFighterEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class HistoricalFighterRenderer extends GeoEntityRenderer<HistoricalFighterEntity> {
    private static final Identifier[] WOUND_OVERLAYS = {
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/wound_overlay_0.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/wound_overlay_1.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/wound_overlay_2.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/wound_overlay_3.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/wound_overlay_4.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/wound_overlay_5.png")
    };

    public HistoricalFighterRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new HistoricalFighterGeoModel());
        this.shadowRadius = 0.5f;

        // Layer 1: Dynamic Multi-Variant Bruises & Wound Overlay on injured/downed fighters!
        this.addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(MatrixStack poseStack, HistoricalFighterEntity animatable, BakedGeoModel bakedModel,
                               RenderLayer renderType, VertexConsumerProvider bufferSource, VertexConsumer buffer,
                               float partialTick, int packedLight, int packedOverlay) {
                if (animatable.isRobotic() || animatable.getWoundStage() <= 0) return;
                int pat = Math.max(0, Math.min(WOUND_OVERLAYS.length - 1, animatable.getWoundPattern()));
                RenderLayer woundLayer = RenderLayer.getEntityTranslucent(WOUND_OVERLAYS[pat]);
                this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, woundLayer,
                        bufferSource.getBuffer(woundLayer), partialTick, packedLight, OverlayTexture.DEFAULT_UV,
                        1.0f, 1.0f, 1.0f, 1.0f);
            }
        });

        // Layer 2: Held 3D weapons in the fighter's hand!
        this.addRenderLayer(new BlockAndItemGeoLayer<>(this) {
            @Nullable
            @Override
            protected ItemStack getStackForBone(GeoBone bone, HistoricalFighterEntity animatable) {
                if ("right_hand_item".equals(bone.getName()) && !animatable.isDowned()) {
                    return animatable.getMainHandStack();
                }
                return null;
            }

            @Override
            protected ModelTransformationMode getTransformTypeForStack(GeoBone bone, ItemStack stack, HistoricalFighterEntity animatable) {
                return ModelTransformationMode.THIRD_PERSON_RIGHT_HAND;
            }

            @Override
            protected void renderStackForBone(MatrixStack poseStack, GeoBone bone, ItemStack stack,
                                              HistoricalFighterEntity animatable, VertexConsumerProvider bufferSource,
                                              float partialTick, int packedLight, int packedOverlay) {
                poseStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90f));
                super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
            }
        });
    }
}

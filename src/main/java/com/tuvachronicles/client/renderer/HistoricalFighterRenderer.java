package com.tuvachronicles.client.renderer;

import com.tuvachronicles.client.model.HistoricalFighterGeoModel;
import com.tuvachronicles.entity.HistoricalFighterEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

public class HistoricalFighterRenderer extends GeoEntityRenderer<HistoricalFighterEntity> {
    public HistoricalFighterRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new HistoricalFighterGeoModel());
        this.shadowRadius = 0.5f;

        // Render held 3D weapons (Bow, Saber, Revolver, Mosin, Plasma Carbine) in the fighter's hand!
        this.addRenderLayer(new BlockAndItemGeoLayer<>(this) {
            @Nullable
            @Override
            protected ItemStack getStackForBone(GeoBone bone, HistoricalFighterEntity animatable) {
                if ("right_hand_item".equals(bone.getName())) {
                    return animatable.getMainHandStack();
                }
                return null;
            }

            @Override
            protected ModelTransformationMode getTransformTypeForStack(GeoBone bone, ItemStack stack,
                                                                       HistoricalFighterEntity animatable) {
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

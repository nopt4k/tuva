package com.tuvachronicles.client.renderer;

import com.tuvachronicles.client.model.BuddhistDeityGeoModel;
import com.tuvachronicles.entity.BuddhistDeityEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BuddhistDeityRenderer extends GeoEntityRenderer<BuddhistDeityEntity> {
    public BuddhistDeityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BuddhistDeityGeoModel());
        this.shadowRadius = 1.1f;
    }

    @Override
    public void render(BuddhistDeityEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        poseStack.push();
        // Majestic celestial scale (2.1x height) + full-bright heavenly glow!
        poseStack.scale(2.1f, 2.1f, 2.1f);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, 15728880);
        poseStack.pop();
    }
}

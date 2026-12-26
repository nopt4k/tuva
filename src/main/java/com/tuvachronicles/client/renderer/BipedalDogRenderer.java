package com.tuvachronicles.client.renderer;

import com.tuvachronicles.client.model.BipedalDogGeoModel;
import com.tuvachronicles.entity.BipedalDogEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BipedalDogRenderer extends GeoEntityRenderer<BipedalDogEntity> {
    public BipedalDogRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BipedalDogGeoModel());
        this.shadowRadius = 0.6f;
    }

    @Override
    public void render(BipedalDogEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        float s = entity.getRenderScale();
        this.shadowRadius = 0.55f * Math.min(s, 2.5f);
        poseStack.push();
        poseStack.scale(s, s, s);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.pop();
    }
}

package com.tuvachronicles.client.renderer;

import com.tuvachronicles.client.model.WarMammothGeoModel;
import com.tuvachronicles.entity.WarMammothEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class WarMammothRenderer extends GeoEntityRenderer<WarMammothEntity> {
    public WarMammothRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new WarMammothGeoModel());
        this.shadowRadius = 1.4f;
    }
}

package com.tuvachronicles.client.renderer;

import com.tuvachronicles.client.model.WarTankGeoModel;
import com.tuvachronicles.entity.WarTankEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class WarTankRenderer extends GeoEntityRenderer<WarTankEntity> {
    public WarTankRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new WarTankGeoModel());
        this.shadowRadius = 1.5f;
    }
}

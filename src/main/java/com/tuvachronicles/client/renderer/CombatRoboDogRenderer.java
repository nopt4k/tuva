package com.tuvachronicles.client.renderer;

import com.tuvachronicles.client.model.CombatRoboDogGeoModel;
import com.tuvachronicles.entity.CombatRoboDogEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CombatRoboDogRenderer extends GeoEntityRenderer<CombatRoboDogEntity> {
    public CombatRoboDogRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new CombatRoboDogGeoModel());
        this.shadowRadius = 0.75f;
    }
}

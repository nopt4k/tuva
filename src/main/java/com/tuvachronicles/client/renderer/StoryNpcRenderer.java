package com.tuvachronicles.client.renderer;

import com.tuvachronicles.client.model.StoryNpcGeoModel;
import com.tuvachronicles.entity.StoryNpcEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class StoryNpcRenderer extends GeoEntityRenderer<StoryNpcEntity> {
    public StoryNpcRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new StoryNpcGeoModel());
        this.shadowRadius = 0.5f;
    }
}

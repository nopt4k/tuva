package com.tuvachronicles.client.renderer;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.entity.HistoricalFighterEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

public class HistoricalFighterRenderer extends BipedEntityRenderer<HistoricalFighterEntity, BipedEntityModel<HistoricalFighterEntity>> {
    private static final Identifier[] SKINS = {
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/scythian_warrior.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/mongol_warrior.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/bandit_1914.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/soldier_1941.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/shanghai_drone.png")
    };

    public HistoricalFighterRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER)), 0.5f);
    }

    @Override
    public Identifier getTexture(HistoricalFighterEntity entity) {
        int v = entity.getVariant();
        if (v < 0 || v >= SKINS.length) v = 0;
        return SKINS[v];
    }
}

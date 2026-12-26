package com.tuvachronicles.client.model;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.entity.BuddhistDeityEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class BuddhistDeityGeoModel extends GeoModel<BuddhistDeityEntity> {
    private static final Identifier MODEL = new Identifier(TuvaChroniclesMod.MOD_ID, "geo/buddhist_deity.geo.json");
    private static final Identifier ANIM = new Identifier(TuvaChroniclesMod.MOD_ID, "animations/buddhist_deity.animation.json");
    private static final Identifier[] SKINS = {
            tex("deity_buddha.png"),
            tex("deity_white_tara.png"),
            tex("deity_mahakala.png"),
            tex("deity_avalokiteshvara.png")
    };

    private static Identifier tex(String n) {
        return new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/" + n);
    }

    @Override
    public Identifier getModelResource(BuddhistDeityEntity animatable) { return MODEL; }

    @Override
    public Identifier getTextureResource(BuddhistDeityEntity entity) {
        int v = entity.getVariant();
        if (v < 0 || v >= SKINS.length) v = 0;
        return SKINS[v];
    }

    @Override
    public Identifier getAnimationResource(BuddhistDeityEntity animatable) { return ANIM; }
}

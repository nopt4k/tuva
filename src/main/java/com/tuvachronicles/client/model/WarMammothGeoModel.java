package com.tuvachronicles.client.model;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.entity.WarMammothEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class WarMammothGeoModel extends GeoModel<WarMammothEntity> {
    private static final Identifier MODEL = new Identifier(TuvaChroniclesMod.MOD_ID, "geo/war_mammoth.geo.json");
    private static final Identifier TEX = new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/war_mammoth.png");
    private static final Identifier ANIM = new Identifier(TuvaChroniclesMod.MOD_ID, "animations/war_mammoth.animation.json");
    @Override public Identifier getModelResource(WarMammothEntity a) { return MODEL; }
    @Override public Identifier getTextureResource(WarMammothEntity a) { return TEX; }
    @Override public Identifier getAnimationResource(WarMammothEntity a) { return ANIM; }
}

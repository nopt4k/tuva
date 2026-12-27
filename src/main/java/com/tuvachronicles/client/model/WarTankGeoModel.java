package com.tuvachronicles.client.model;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.entity.WarTankEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class WarTankGeoModel extends GeoModel<WarTankEntity> {
    private static final Identifier MODEL = new Identifier(TuvaChroniclesMod.MOD_ID, "geo/war_tank.geo.json");
    private static final Identifier TEX = new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/war_tank.png");
    private static final Identifier ANIM = new Identifier(TuvaChroniclesMod.MOD_ID, "animations/war_tank.animation.json");
    @Override public Identifier getModelResource(WarTankEntity a) { return MODEL; }
    @Override public Identifier getTextureResource(WarTankEntity a) { return TEX; }
    @Override public Identifier getAnimationResource(WarTankEntity a) { return ANIM; }
}

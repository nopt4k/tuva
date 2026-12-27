package com.tuvachronicles.client.model;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.entity.CombatRoboDogEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class CombatRoboDogGeoModel extends GeoModel<CombatRoboDogEntity> {
    private static final Identifier MODEL = new Identifier(TuvaChroniclesMod.MOD_ID, "geo/robo_dog.geo.json");
    private static final Identifier TEX = new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/robo_dog.png");
    private static final Identifier ANIM = new Identifier(TuvaChroniclesMod.MOD_ID, "animations/robo_dog.animation.json");
    @Override public Identifier getModelResource(CombatRoboDogEntity a) { return MODEL; }
    @Override public Identifier getTextureResource(CombatRoboDogEntity a) { return TEX; }
    @Override public Identifier getAnimationResource(CombatRoboDogEntity a) { return ANIM; }
}

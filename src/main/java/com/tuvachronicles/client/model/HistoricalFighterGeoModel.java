package com.tuvachronicles.client.model;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.entity.HistoricalFighterEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class HistoricalFighterGeoModel extends GeoModel<HistoricalFighterEntity> {
    private static final Identifier MODEL = new Identifier(TuvaChroniclesMod.MOD_ID, "geo/historical_fighter.geo.json");
    private static final Identifier ANIMATION = new Identifier(TuvaChroniclesMod.MOD_ID, "animations/historical_fighter.animation.json");

    private static final Identifier[] SKINS = {
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/scythian_warrior.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/mongol_warrior.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/bandit_1914.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/soldier_1941.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/shanghai_drone.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/medic_ancient.png"),
            new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/medic_modern.png")
    };

    @Override
    public Identifier getModelResource(HistoricalFighterEntity animatable) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(HistoricalFighterEntity entity) {
        int v = entity.getVariant();
        if (v < 0 || v >= SKINS.length) v = 0;
        return SKINS[v];
    }

    @Override
    public Identifier getAnimationResource(HistoricalFighterEntity animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(HistoricalFighterEntity animatable, long instanceId,
                                    AnimationState<HistoricalFighterEntity> animationState) {
        CoreGeoBone head = getAnimationProcessor().getBone("head");
        if (head != null) {
            EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            if (entityData != null) {
                head.setRotX(entityData.headPitch() * MathHelper.RADIANS_PER_DEGREE);
                head.setRotY(entityData.netHeadYaw() * MathHelper.RADIANS_PER_DEGREE);
            }
        }
    }
}

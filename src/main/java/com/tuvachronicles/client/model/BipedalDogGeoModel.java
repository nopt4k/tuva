package com.tuvachronicles.client.model;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.entity.BipedalDogEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class BipedalDogGeoModel extends GeoModel<BipedalDogEntity> {
    private static final Identifier MODEL = new Identifier(TuvaChroniclesMod.MOD_ID, "geo/bipedal_dog.geo.json");
    private static final Identifier ANIMATION = new Identifier(TuvaChroniclesMod.MOD_ID, "animations/bipedal_dog.animation.json");

    private static final Identifier TEX_FRIENDLY = tex("bipedal_dog_tuva.png");
    private static final Identifier TEX_IMPERIAL = tex("bipedal_dog_imperial.png");
    private static final Identifier TEX_EMPEROR = tex("bipedal_dog_emperor.png");
    private static final Identifier TEX_CYBER = tex("bipedal_dog_cyber.png");
    private static final Identifier TEX_CYBER_ENRAGED = tex("bipedal_dog_cyber_enraged.png");
    private static final Identifier TEX_REX9000 = tex("bipedal_dog_rex9000.png");
    private static final Identifier TEX_TITAN = tex("bipedal_dog_titan.png");

    private static Identifier tex(String name) {
        return new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/" + name);
    }

    @Override
    public Identifier getModelResource(BipedalDogEntity animatable) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(BipedalDogEntity entity) {
        return switch (entity.getVariant()) {
            case BipedalDogEntity.VAR_FRIENDLY_TUVA -> TEX_FRIENDLY;
            case BipedalDogEntity.VAR_IMPERIAL_GUARD -> TEX_IMPERIAL;
            case BipedalDogEntity.VAR_IMPERIAL_BOSS -> TEX_EMPEROR;
            case BipedalDogEntity.VAR_CYBER_DOG -> entity.isEnraged() ? TEX_CYBER_ENRAGED : TEX_CYBER;
            case BipedalDogEntity.VAR_CYBER_BOSS -> TEX_REX9000;
            case BipedalDogEntity.VAR_TITAN_DOG -> TEX_TITAN;
            default -> TEX_CYBER;
        };
    }

    @Override
    public Identifier getAnimationResource(BipedalDogEntity animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(BipedalDogEntity animatable, long instanceId,
                                    AnimationState<BipedalDogEntity> animationState) {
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

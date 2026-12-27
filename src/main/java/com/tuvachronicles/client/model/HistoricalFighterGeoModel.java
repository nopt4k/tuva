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
            tex("warrior_era01_stone.png"),     // 0
            tex("warrior_era02_bronze.png"),    // 1
            tex("warrior_era03_scythian.png"),  // 2
            tex("warrior_era04_hunnu.png"),     // 3
            tex("warrior_era05_turkic.png"),    // 4
            tex("warrior_era06_porbazhyn.png"), // 5
            tex("warrior_era07_mongol.png"),    // 6
            tex("warrior_era08_dzungar.png"),   // 7
            tex("warrior_era09_uryankhai.png"), // 8
            tex("warrior_era10_1914.png"),      // 9
            tex("warrior_era11_1921.png"),      // 10
            tex("warrior_era12_1941.png"),      // 11
            tex("warrior_era13_soviet.png"),    // 12
            tex("warrior_era14_90s.png"),       // 13
            tex("warrior_era15_drone.png"),     // 14
            tex("warrior_era16_imperial.png"),  // 15
            tex("warrior_era17_shanghai.png"),  // 16
            tex("warrior_era18_lunar.png"),     // 17
            tex("warrior_era19_chrono.png"),    // 18
            tex("warrior_era20_rift.png"),      // 19
            tex("medic_ancient.png"),           // 20
            tex("medic_modern.png")             // 21
    };

    private static Identifier tex(String n) { return new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/" + n); }

    @Override public Identifier getModelResource(HistoricalFighterEntity animatable) { return MODEL; }
    @Override public Identifier getTextureResource(HistoricalFighterEntity entity) {
        int v = entity.getVariant();
        return SKINS[(v < 0 || v >= SKINS.length) ? 0 : v];
    }
    @Override public Identifier getAnimationResource(HistoricalFighterEntity animatable) { return ANIMATION; }

    @Override
    public void setCustomAnimations(HistoricalFighterEntity entity, long instanceId,
                                    AnimationState<HistoricalFighterEntity> animationState) {
        CoreGeoBone head = getAnimationProcessor().getBone("head");
        if (head != null && !entity.isDowned()) {
            EntityModelData data = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            if (data != null) {
                head.setRotX(data.headPitch() * MathHelper.RADIANS_PER_DEGREE);
                head.setRotY(data.netHeadYaw() * MathHelper.RADIANS_PER_DEGREE);
            }
        }

        // DYNAMIC FACIAL EXPRESSIONS (Mimicry on Hit, Attack & Downed Gasping!)
        CoreGeoBone mouth = getAnimationProcessor().getBone("mouth");
        CoreGeoBone browL = getAnimationProcessor().getBone("eyebrow_l");
        CoreGeoBone browR = getAnimationProcessor().getBone("eyebrow_r");

        int hurtT = entity.getHurtExpressionTicks();
        if (entity.isDowned()) {
            // Exhausted weak drooping brows & gasping open mouth!
            if (browL != null) browL.setRotZ(-0.28f);
            if (browR != null) browR.setRotZ(0.28f);
            if (mouth != null) {
                float gasp = 1.25f + (float) Math.sin(entity.age * 0.14f) * 0.45f;
                mouth.setScaleY(gasp);
                mouth.setScaleX(1.15f);
            }
        } else if (hurtT > 0) {
            // Sharp pain grimace when hit!
            if (browL != null) browL.setRotZ(0.38f);
            if (browR != null) browR.setRotZ(-0.38f);
            if (mouth != null) {
                mouth.setScaleY(1.95f);
                mouth.setScaleX(1.30f);
            }
        } else if (entity.handSwinging || entity.isAimingWeapon()) {
            // Fierce battle snarl!
            if (browL != null) browL.setRotZ(0.25f);
            if (browR != null) browR.setRotZ(-0.25f);
            if (mouth != null) {
                mouth.setScaleY(1.45f);
                mouth.setScaleX(1.1f);
            }
        } else {
            if (browL != null) browL.setRotZ(0.05f);
            if (browR != null) browR.setRotZ(-0.05f);
            if (mouth != null) {
                mouth.setScaleY(1.0f);
                mouth.setScaleX(1.0f);
            }
        }
    }
}

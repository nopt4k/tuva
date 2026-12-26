package com.tuvachronicles.client.model;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.entity.StoryNpcEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class StoryNpcGeoModel extends GeoModel<StoryNpcEntity> {
    private static final Identifier MODEL = new Identifier(TuvaChroniclesMod.MOD_ID, "geo/story_npc.geo.json");
    private static final Identifier ANIM = new Identifier(TuvaChroniclesMod.MOD_ID, "animations/story_npc.animation.json");
    private static final Identifier[] SKINS = {
            tex("npc_shaman.png"),
            tex("npc_elder.png"),
            tex("npc_commissar.png"),
            tex("npc_vendor.png"),
            tex("npc_hacker.png"),
            tex("npc_lama.png")
    };

    private static Identifier tex(String n) {
        return new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/" + n);
    }

    @Override
    public Identifier getModelResource(StoryNpcEntity animatable) { return MODEL; }

    @Override
    public Identifier getTextureResource(StoryNpcEntity entity) {
        int s = entity.getSkinType();
        if (s < 0 || s >= SKINS.length) s = 0;
        return SKINS[s];
    }

    @Override
    public Identifier getAnimationResource(StoryNpcEntity animatable) { return ANIM; }

    @Override
    public void setCustomAnimations(StoryNpcEntity animatable, long instanceId,
                                    AnimationState<StoryNpcEntity> animationState) {
        CoreGeoBone head = getAnimationProcessor().getBone("head");
        if (head != null) {
            EntityModelData data = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            if (data != null) {
                head.setRotX(data.headPitch() * MathHelper.RADIANS_PER_DEGREE);
                head.setRotY(data.netHeadYaw() * MathHelper.RADIANS_PER_DEGREE);
            }
        }
    }
}

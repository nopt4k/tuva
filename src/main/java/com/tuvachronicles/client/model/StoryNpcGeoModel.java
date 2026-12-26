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
            tex("npc_shaman.png"),           // 0
            tex("npc_scythian_elder.png"),   // 1
            tex("npc_scythian_warrior.png"), // 2
            tex("npc_scythian_cook.png"),    // 3
            tex("npc_scythian_citizen.png"), // 4
            tex("npc_horde_sotnik.png"),     // 5
            tex("npc_horde_cook.png"),       // 6
            tex("npc_horde_citizen.png"),    // 7
            tex("npc_1914_officer.png"),     // 8
            tex("npc_1914_merchant.png"),    // 9
            tex("npc_1914_citizen.png"),     // 10
            tex("npc_1941_commissar.png"),   // 11
            tex("npc_1941_cook.png"),        // 12
            tex("npc_1941_citizen.png"),     // 13
            tex("npc_kyzyl_officer.png"),    // 14
            tex("npc_kyzyl_chef.png"),       // 15
            tex("npc_kyzyl_vendor.png"),     // 16
            tex("npc_kyzyl_citizen.png"),    // 17
            tex("npc_empire_noble.png"),     // 18
            tex("npc_empire_chef.png"),      // 19
            tex("npc_shanghai_hacker.png"),  // 20
            tex("npc_shanghai_barista.png"), // 21
            tex("npc_shanghai_citizen.png"), // 22
            tex("npc_lama.png"),             // 23
            tex("npc_home_cook.png"),        // 24
            tex("npc_home_villager.png")     // 25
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

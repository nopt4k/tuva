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
            tex("npc_shaman.png"), tex("npc_scythian_elder.png"), tex("npc_scythian_warrior.png"),
            tex("npc_scythian_cook.png"), tex("npc_scythian_citizen.png"), tex("npc_horde_sotnik.png"),
            tex("npc_horde_cook.png"), tex("npc_horde_citizen.png"), tex("npc_1914_officer.png"),
            tex("npc_1914_merchant.png"), tex("npc_1914_citizen.png"), tex("npc_1941_commissar.png"),
            tex("npc_1941_cook.png"), tex("npc_1941_citizen.png"), tex("npc_kyzyl_officer.png"),
            tex("npc_kyzyl_chef.png"), tex("npc_kyzyl_vendor.png"), tex("npc_kyzyl_citizen.png"),
            tex("npc_empire_noble.png"), tex("npc_empire_chef.png"), tex("npc_shanghai_hacker.png"),
            tex("npc_shanghai_barista.png"), tex("npc_shanghai_citizen.png"), tex("npc_lama.png"),
            tex("npc_home_cook.png"), tex("npc_home_villager.png"), tex("npc_stone_chief.png"),
            tex("npc_bronze_smith.png"), tex("npc_turkic_batyr.png"), tex("npc_soviet_worker.png"),
            tex("npc_90s_gopnik.png"), tex("npc_astronaut.png"), tex("npc_chrono_keeper.png"),
            tex("npc_positive_musician.png"), tex("npc_positive_scholar.png"),
            tex("npc_negative_thug.png"), tex("npc_negative_spy.png"), tex("npc_negative_cultist.png")
    };
    private static Identifier tex(String n) { return new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/" + n); }
    @Override public Identifier getModelResource(StoryNpcEntity animatable) { return MODEL; }
    @Override public Identifier getTextureResource(StoryNpcEntity entity) { int s = entity.getSkinType(); return SKINS[(s < 0 || s >= SKINS.length) ? 0 : s]; }
    @Override public Identifier getAnimationResource(StoryNpcEntity animatable) { return ANIM; }
    @Override public void setCustomAnimations(StoryNpcEntity animatable, long instanceId, AnimationState<StoryNpcEntity> animationState) {
        CoreGeoBone head = getAnimationProcessor().getBone("head");
        if (head != null) {
            EntityModelData data = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            if (data != null) { head.setRotX(data.headPitch() * MathHelper.RADIANS_PER_DEGREE); head.setRotY(data.netHeadYaw() * MathHelper.RADIANS_PER_DEGREE); }
        }
    }
}

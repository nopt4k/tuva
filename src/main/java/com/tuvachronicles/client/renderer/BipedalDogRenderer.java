package com.tuvachronicles.client.renderer;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.client.model.BipedalDogModel;
import com.tuvachronicles.client.model.ModModelLayers;
import com.tuvachronicles.entity.BipedalDogEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class BipedalDogRenderer extends MobEntityRenderer<BipedalDogEntity, BipedalDogModel> {
    private static final Identifier TEX_FRIENDLY = tex("bipedal_dog_tuva.png");
    private static final Identifier TEX_IMPERIAL = tex("bipedal_dog_imperial.png");
    private static final Identifier TEX_EMPEROR = tex("bipedal_dog_emperor.png");
    private static final Identifier TEX_CYBER = tex("bipedal_dog_cyber.png");
    private static final Identifier TEX_CYBER_ENRAGED = tex("bipedal_dog_cyber_enraged.png");
    private static final Identifier TEX_REX9000 = tex("bipedal_dog_rex9000.png");
    private static final Identifier TEX_TITAN = tex("bipedal_dog_titan.png");

    public BipedalDogRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BipedalDogModel(ctx.getPart(ModModelLayers.BIPEDAL_DOG)), 0.65f);
    }

    private static Identifier tex(String name) {
        return new Identifier(TuvaChroniclesMod.MOD_ID, "textures/entity/" + name);
    }

    @Override
    protected void scale(BipedalDogEntity entity, MatrixStack matrices, float amount) {
        float s = entity.getRenderScale();
        matrices.scale(s, s, s);
    }

    @Override
    public Identifier getTexture(BipedalDogEntity entity) {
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
}

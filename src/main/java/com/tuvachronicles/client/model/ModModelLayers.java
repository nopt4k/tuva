package com.tuvachronicles.client.model;

import com.tuvachronicles.TuvaChroniclesMod;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class ModModelLayers {
    public static final EntityModelLayer BIPEDAL_DOG =
            new EntityModelLayer(new Identifier(TuvaChroniclesMod.MOD_ID, "bipedal_dog"), "main");
}

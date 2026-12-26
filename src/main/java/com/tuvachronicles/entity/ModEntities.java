package com.tuvachronicles.entity;

import com.tuvachronicles.TuvaChroniclesMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static EntityType<BipedalDogEntity> BIPEDAL_DOG;
    public static EntityType<HistoricalFighterEntity> HISTORICAL_FIGHTER;
    public static EntityType<BulletProjectileEntity> BULLET_PROJECTILE;

    public static void registerAll() {
        BIPEDAL_DOG = Registry.register(
                Registries.ENTITY_TYPE,
                new Identifier(TuvaChroniclesMod.MOD_ID, "bipedal_dog"),
                FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, BipedalDogEntity::new)
                        .dimensions(EntityDimensions.fixed(0.9f, 2.15f))
                        .trackRangeBlocks(96)
                        .build()
        );

        HISTORICAL_FIGHTER = Registry.register(
                Registries.ENTITY_TYPE,
                new Identifier(TuvaChroniclesMod.MOD_ID, "historical_fighter"),
                FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, HistoricalFighterEntity::new)
                        .dimensions(EntityDimensions.fixed(0.65f, 1.95f))
                        .trackRangeBlocks(80)
                        .build()
        );

        BULLET_PROJECTILE = Registry.register(
                Registries.ENTITY_TYPE,
                new Identifier(TuvaChroniclesMod.MOD_ID, "bullet_projectile"),
                FabricEntityTypeBuilder.<BulletProjectileEntity>create(SpawnGroup.MISC, BulletProjectileEntity::new)
                        .dimensions(EntityDimensions.fixed(0.25f, 0.25f))
                        .trackRangeBlocks(64)
                        .trackedUpdateRate(5)
                        .build()
        );

        FabricDefaultAttributeRegistry.register(BIPEDAL_DOG, BipedalDogEntity.createDogAttributes());
        FabricDefaultAttributeRegistry.register(HISTORICAL_FIGHTER, HistoricalFighterEntity.createFighterAttributes());
    }
}

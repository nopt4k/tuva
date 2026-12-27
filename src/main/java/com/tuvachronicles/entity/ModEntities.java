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
    public static EntityType<StoryNpcEntity> STORY_NPC;
    public static EntityType<BuddhistDeityEntity> BUDDHIST_DEITY;
    public static EntityType<WarMammothEntity> WAR_MAMMOTH;
    public static EntityType<WarTankEntity> WAR_TANK;
    public static EntityType<CombatRoboDogEntity> COMBAT_ROBO_DOG;

    public static void registerAll() {
        BIPEDAL_DOG = Registry.register(Registries.ENTITY_TYPE, new Identifier(TuvaChroniclesMod.MOD_ID, "bipedal_dog"),
                FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, BipedalDogEntity::new).dimensions(EntityDimensions.fixed(0.9f, 2.15f)).trackRangeBlocks(110).build());
        HISTORICAL_FIGHTER = Registry.register(Registries.ENTITY_TYPE, new Identifier(TuvaChroniclesMod.MOD_ID, "historical_fighter"),
                FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, HistoricalFighterEntity::new).dimensions(EntityDimensions.fixed(0.65f, 1.95f)).trackRangeBlocks(80).build());
        BULLET_PROJECTILE = Registry.register(Registries.ENTITY_TYPE, new Identifier(TuvaChroniclesMod.MOD_ID, "bullet_projectile"),
                FabricEntityTypeBuilder.<BulletProjectileEntity>create(SpawnGroup.MISC, BulletProjectileEntity::new).dimensions(EntityDimensions.fixed(0.25f, 0.25f)).trackRangeBlocks(64).trackedUpdateRate(5).build());
        STORY_NPC = Registry.register(Registries.ENTITY_TYPE, new Identifier(TuvaChroniclesMod.MOD_ID, "story_npc"),
                FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, StoryNpcEntity::new).dimensions(EntityDimensions.fixed(0.65f, 1.95f)).trackRangeBlocks(80).build());
        BUDDHIST_DEITY = Registry.register(Registries.ENTITY_TYPE, new Identifier(TuvaChroniclesMod.MOD_ID, "buddhist_deity"),
                FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, BuddhistDeityEntity::new).dimensions(EntityDimensions.fixed(1.6f, 3.6f)).trackRangeBlocks(128).build());
        WAR_MAMMOTH = Registry.register(Registries.ENTITY_TYPE, new Identifier(TuvaChroniclesMod.MOD_ID, "war_mammoth"),
                FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, WarMammothEntity::new).dimensions(EntityDimensions.fixed(2.2f, 2.7f)).trackRangeBlocks(96).build());
        WAR_TANK = Registry.register(Registries.ENTITY_TYPE, new Identifier(TuvaChroniclesMod.MOD_ID, "war_tank"),
                FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, WarTankEntity::new).dimensions(EntityDimensions.fixed(2.4f, 1.9f)).trackRangeBlocks(96).build());
        COMBAT_ROBO_DOG = Registry.register(Registries.ENTITY_TYPE, new Identifier(TuvaChroniclesMod.MOD_ID, "combat_robo_dog"),
                FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, CombatRoboDogEntity::new).dimensions(EntityDimensions.fixed(1.0f, 1.35f)).trackRangeBlocks(96).build());

        FabricDefaultAttributeRegistry.register(BIPEDAL_DOG, BipedalDogEntity.createDogAttributes());
        FabricDefaultAttributeRegistry.register(HISTORICAL_FIGHTER, HistoricalFighterEntity.createFighterAttributes());
        FabricDefaultAttributeRegistry.register(STORY_NPC, StoryNpcEntity.createNpcAttributes());
        FabricDefaultAttributeRegistry.register(BUDDHIST_DEITY, BuddhistDeityEntity.createDeityAttributes());
        FabricDefaultAttributeRegistry.register(WAR_MAMMOTH, WarMammothEntity.createMammothAttributes());
        FabricDefaultAttributeRegistry.register(WAR_TANK, WarTankEntity.createTankAttributes());
        FabricDefaultAttributeRegistry.register(COMBAT_ROBO_DOG, CombatRoboDogEntity.createRoboDogAttributes());
    }
}

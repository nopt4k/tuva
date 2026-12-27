package com.tuvachronicles;

import com.tuvachronicles.campaign.CampaignManager;
import com.tuvachronicles.command.TuvaCommands;
import com.tuvachronicles.entity.ModEntities;
import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.network.ModNetworking;
import com.tuvachronicles.sound.ModSounds;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.bernie.geckolib.GeckoLib;

public class TuvaChroniclesMod implements ModInitializer {
    public static final String MOD_ID = "tuvachronicles";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Tuva Time Chronicles v7.0 (GeckoLib 4 + Massive Cities + Verified Quests)...");
        GeckoLib.initialize();

        ModSounds.registerAll();
        ModItems.registerAll();
        ModEntities.registerAll();
        ModNetworking.registerServerPackets();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                TuvaCommands.register(dispatcher));

        ServerTickEvents.END_SERVER_TICK.register(CampaignManager::onServerTick);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                CampaignManager.onPlayerJoin(server, handler.getPlayer()));

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
                CampaignManager.onPlayerRespawn(newPlayer.getServer(), newPlayer));

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) ->
                CampaignManager.onEntityDeath(entity, damageSource));

        UseEntityCallback.EVENT.register(CampaignManager::onPlayerInteractEntity);
        UseBlockCallback.EVENT.register(CampaignManager::onPlayerInteractBlock);

        LOGGER.info("Tuva Time Chronicles v7.0 ready!");
    }
}

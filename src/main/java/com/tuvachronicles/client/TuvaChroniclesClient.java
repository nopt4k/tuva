package com.tuvachronicles.client;

import com.tuvachronicles.client.model.BipedalDogModel;
import com.tuvachronicles.client.model.ModModelLayers;
import com.tuvachronicles.client.renderer.BipedalDogRenderer;
import com.tuvachronicles.client.renderer.HistoricalFighterRenderer;
import com.tuvachronicles.entity.ModEntities;
import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.network.ModNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.util.Identifier;

public class TuvaChroniclesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(ModModelLayers.BIPEDAL_DOG, BipedalDogModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.BIPEDAL_DOG, BipedalDogRenderer::new);
        EntityRendererRegistry.register(ModEntities.HISTORICAL_FIGHTER, HistoricalFighterRenderer::new);
        EntityRendererRegistry.register(ModEntities.BULLET_PROJECTILE, FlyingItemEntityRenderer::new);

        // Bow pulling animations for Scythian Bow
        ModelPredicateProviderRegistry.register(ModItems.SCYTHIAN_BOW, new Identifier("pull"), (stack, world, entity, seed) -> {
            if (entity == null) return 0.0f;
            return entity.getActiveItem() != stack ? 0.0f : (stack.getMaxUseTime() - entity.getItemUseTimeLeft()) / 15.0f;
        });
        ModelPredicateProviderRegistry.register(ModItems.SCYTHIAN_BOW, new Identifier("pulling"), (stack, world, entity, seed) ->
                entity != null && entity.isUsingItem() && entity.getActiveItem() == stack ? 1.0f : 0.0f);

        ClientTickEvents.END_CLIENT_TICK.register(ClientAtmosphereState::tick);
        HudRenderCallback.EVENT.register(EraAtmosphereRenderer::render);

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.FX_PACKET_ID, (client, handler, buf, sender) -> {
            int fxType = buf.readInt();
            float intensity = buf.readFloat();
            int duration = buf.readInt();
            client.execute(() -> ClientAtmosphereState.triggerFx(fxType, intensity, duration));
        });

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.HUD_SYNC_PACKET_ID, (client, handler, buf, sender) -> {
            int eraIdx = buf.readInt();
            int wv = buf.readInt();
            int tw = buf.readInt();
            boolean done = buf.readBoolean();
            int sd = buf.readInt();
            int st = buf.readInt();
            String stLine = buf.readString();
            client.execute(() -> {
                ClientAtmosphereState.eraIndex = eraIdx;
                ClientAtmosphereState.wave = wv;
                ClientAtmosphereState.totalWaves = tw;
                ClientAtmosphereState.eraComplete = done;
                ClientAtmosphereState.sideDone = sd;
                ClientAtmosphereState.sideTarget = st;
                ClientAtmosphereState.statusLine = stLine;
            });
        });
    }
}

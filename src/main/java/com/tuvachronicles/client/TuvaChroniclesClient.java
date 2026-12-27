package com.tuvachronicles.client;

import com.tuvachronicles.client.renderer.BipedalDogRenderer;
import com.tuvachronicles.client.renderer.BuddhistDeityRenderer;
import com.tuvachronicles.client.renderer.HistoricalFighterRenderer;
import com.tuvachronicles.client.renderer.StoryNpcRenderer;
import com.tuvachronicles.client.renderer.WarMammothRenderer;
import com.tuvachronicles.client.renderer.WarTankRenderer;
import com.tuvachronicles.client.renderer.CombatRoboDogRenderer;
import com.tuvachronicles.client.screen.DialogueScreen;
import com.tuvachronicles.entity.ModEntities;
import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.network.ModNetworking;
import com.tuvachronicles.network.ModNetworking.DialogueOption;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class TuvaChroniclesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.BIPEDAL_DOG, BipedalDogRenderer::new);
        EntityRendererRegistry.register(ModEntities.HISTORICAL_FIGHTER, HistoricalFighterRenderer::new);
        EntityRendererRegistry.register(ModEntities.BULLET_PROJECTILE, FlyingItemEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.STORY_NPC, StoryNpcRenderer::new);
        EntityRendererRegistry.register(ModEntities.BUDDHIST_DEITY, BuddhistDeityRenderer::new);
        EntityRendererRegistry.register(ModEntities.WAR_MAMMOTH, WarMammothRenderer::new);
        EntityRendererRegistry.register(ModEntities.WAR_TANK, WarTankRenderer::new);
        EntityRendererRegistry.register(ModEntities.COMBAT_ROBO_DOG, CombatRoboDogRenderer::new);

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

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.OPEN_DIALOGUE_PACKET_ID, (client, handler, buf, sender) -> {
            String dialogueId = buf.readString();
            String speaker = buf.readString();
            String role = buf.readString();
            int accent = buf.readInt();
            String body = buf.readString();
            int count = buf.readInt();
            List<DialogueOption> opts = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                opts.add(new DialogueOption(buf.readString(), buf.readString()));
            }
            client.execute(() -> client.setScreen(new DialogueScreen(dialogueId, speaker, role, accent, body, opts)));
        });
    }
}

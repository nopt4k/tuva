package com.tuvachronicles.network;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.dialogue.DialogueManager;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.List;

public class ModNetworking {
    public static final Identifier FX_PACKET_ID = new Identifier(TuvaChroniclesMod.MOD_ID, "fx_trigger");
    public static final Identifier HUD_SYNC_PACKET_ID = new Identifier(TuvaChroniclesMod.MOD_ID, "hud_sync");
    public static final Identifier OPEN_DIALOGUE_PACKET_ID = new Identifier(TuvaChroniclesMod.MOD_ID, "open_dialogue");
    public static final Identifier DIALOGUE_CHOICE_PACKET_ID = new Identifier(TuvaChroniclesMod.MOD_ID, "dialogue_choice");

    public static final int FX_TIME_JUMP = 1;
    public static final int FX_CAMERA_SHAKE = 2;
    public static final int FX_CYBER_GLITCH = 3;
    public static final int FX_THUNDER_FLASH = 4;
    public static final int FX_VICTORY_WHITE = 5;
    public static final int FX_DRUNK_SYNC = 6;

    public static void registerServerPackets() {
        ServerPlayNetworking.registerGlobalReceiver(DIALOGUE_CHOICE_PACKET_ID, (server, player, handler, buf, responseSender) -> {
            String dialogueId = buf.readString();
            String actionId = buf.readString();
            server.execute(() -> DialogueManager.handleChoice(server, player, dialogueId, actionId));
        });
    }

    public static void sendOpenDialogue(ServerPlayerEntity player, String dialogueId, String speakerName,
                                        String roleTag, int accentColor, String bodyText,
                                        List<DialogueOption> options) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(dialogueId);
        buf.writeString(speakerName);
        buf.writeString(roleTag);
        buf.writeInt(accentColor);
        buf.writeString(bodyText);
        buf.writeInt(options.size());
        for (DialogueOption opt : options) {
            buf.writeString(opt.label);
            buf.writeString(opt.actionId);
        }
        ServerPlayNetworking.send(player, OPEN_DIALOGUE_PACKET_ID, buf);
    }

    public static void sendFxToAll(MinecraftServer server, int fxType, float intensity, int durationTicks) {
        if (server == null) return;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            sendFx(player, fxType, intensity, durationTicks);
        }
    }

    public static void sendFx(ServerPlayerEntity player, int fxType, float intensity, int durationTicks) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(fxType);
        buf.writeFloat(intensity);
        buf.writeInt(durationTicks);
        ServerPlayNetworking.send(player, FX_PACKET_ID, buf);
    }

    public static void syncHudToAll(MinecraftServer server, int eraIndex, int wave, int totalWaves,
                                    boolean eraComplete, int sideDone, int sideTarget, String statusLine) {
        if (server == null) return;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            syncHud(player, eraIndex, wave, totalWaves, eraComplete, sideDone, sideTarget, statusLine);
        }
    }

    public static void syncHud(ServerPlayerEntity player, int eraIndex, int wave, int totalWaves,
                               boolean eraComplete, int sideDone, int sideTarget, String statusLine) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(eraIndex);
        buf.writeInt(wave);
        buf.writeInt(totalWaves);
        buf.writeBoolean(eraComplete);
        buf.writeInt(sideDone);
        buf.writeInt(sideTarget);
        buf.writeString(statusLine == null ? "" : statusLine);
        ServerPlayNetworking.send(player, HUD_SYNC_PACKET_ID, buf);
    }

    public record DialogueOption(String label, String actionId) {}
}

package com.tuvachronicles.network;

import com.tuvachronicles.TuvaChroniclesMod;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class ModNetworking {
    public static final Identifier FX_PACKET_ID = new Identifier(TuvaChroniclesMod.MOD_ID, "fx_trigger");
    public static final Identifier HUD_SYNC_PACKET_ID = new Identifier(TuvaChroniclesMod.MOD_ID, "hud_sync");

    public static final int FX_TIME_JUMP = 1;
    public static final int FX_CAMERA_SHAKE = 2;
    public static final int FX_CYBER_GLITCH = 3;
    public static final int FX_THUNDER_FLASH = 4;
    public static final int FX_VICTORY_WHITE = 5;

    public static void registerServerPackets() {
        // Server-to-client packets only; no C2S handlers required.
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
}

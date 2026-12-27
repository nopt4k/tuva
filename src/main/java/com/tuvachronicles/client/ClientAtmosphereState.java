package com.tuvachronicles.client;

import com.tuvachronicles.network.ModNetworking;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.client.MinecraftClient;

import java.util.Random;

public class ClientAtmosphereState {
    private static final Random RNG = new Random();
    public static int eraIndex = 0, wave = 0, totalWaves = 0, sideDone = 0, sideTarget = 5, shakeTicks = 0, clientTick = 0;
    public static boolean eraComplete = false;
    public static String statusLine = "";
    public static float timeJumpFlash = 0f, thunderFlash = 0f, victoryWhite = 0f, cyberGlitch = 0f, shakeIntensity = 0f, drunkLevel = 0f;

    public static void triggerFx(int fxType, float intensity, int durationTicks) {
        switch (fxType) {
            case ModNetworking.FX_TIME_JUMP -> timeJumpFlash = Math.max(timeJumpFlash, intensity);
            case ModNetworking.FX_CAMERA_SHAKE -> { shakeIntensity = Math.max(shakeIntensity, intensity); shakeTicks = Math.max(shakeTicks, durationTicks); }
            case ModNetworking.FX_CYBER_GLITCH -> cyberGlitch = Math.max(cyberGlitch, intensity);
            case ModNetworking.FX_THUNDER_FLASH -> thunderFlash = Math.max(thunderFlash, intensity);
            case ModNetworking.FX_VICTORY_WHITE -> victoryWhite = Math.max(victoryWhite, intensity);
            case ModNetworking.FX_DRUNK_SYNC -> drunkLevel = Math.max(0f, Math.min(1.0f, intensity));
        }
    }

    public static void tick(MinecraftClient client) {
        clientTick++;
        if (client.world != null) eraIndex = TuvaEra.fromWorld(client.world).index;
        if (timeJumpFlash > 0f) timeJumpFlash = Math.max(0f, timeJumpFlash - 0.022f);
        if (thunderFlash > 0f) thunderFlash = Math.max(0f, thunderFlash - 0.06f);
        if (victoryWhite > 0f) victoryWhite = Math.max(0f, victoryWhite - 0.014f);
        if (cyberGlitch > 0f) cyberGlitch = Math.max(0f, cyberGlitch - 0.025f);
        if (shakeTicks > 0) { shakeTicks--; shakeIntensity *= 0.94f; } else shakeIntensity = 0f;
    }
    public static float getDrunkSwayYaw() { return drunkLevel < 0.15f ? 0f : (float) Math.sin(clientTick * 0.09) * 5.2f * drunkLevel; }
    public static float getDrunkSwayPitch() { return drunkLevel < 0.15f ? 0f : (float) Math.cos(clientTick * 0.07) * 3.4f * drunkLevel; }
    public static float getShakeYaw() { return (shakeTicks <= 0 || shakeIntensity <= 0.01f) ? 0f : (RNG.nextFloat() - 0.5f) * 3.4f * shakeIntensity; }
    public static float getShakePitch() { return (shakeTicks <= 0 || shakeIntensity <= 0.01f) ? 0f : (RNG.nextFloat() - 0.5f) * 2.6f * shakeIntensity; }
}

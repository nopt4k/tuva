package com.tuvachronicles.client;

import com.tuvachronicles.network.ModNetworking;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.client.MinecraftClient;

import java.util.Random;

public class ClientAtmosphereState {
    private static final Random RNG = new Random();

    public static int eraIndex = 0;
    public static int wave = 0;
    public static int totalWaves = 0;
    public static boolean eraComplete = false;
    public static int sideDone = 0;
    public static int sideTarget = 3;
    public static String statusLine = "";

    public static float timeJumpFlash = 0f;
    public static float thunderFlash = 0f;
    public static float victoryWhite = 0f;
    public static float cyberGlitch = 0f;
    public static float shakeIntensity = 0f;
    public static int shakeTicks = 0;
    public static int clientTick = 0;

    public static void triggerFx(int fxType, float intensity, int durationTicks) {
        switch (fxType) {
            case ModNetworking.FX_TIME_JUMP -> timeJumpFlash = Math.max(timeJumpFlash, intensity);
            case ModNetworking.FX_CAMERA_SHAKE -> {
                shakeIntensity = Math.max(shakeIntensity, intensity);
                shakeTicks = Math.max(shakeTicks, durationTicks);
            }
            case ModNetworking.FX_CYBER_GLITCH -> cyberGlitch = Math.max(cyberGlitch, intensity);
            case ModNetworking.FX_THUNDER_FLASH -> thunderFlash = Math.max(thunderFlash, intensity);
            case ModNetworking.FX_VICTORY_WHITE -> victoryWhite = Math.max(victoryWhite, intensity);
        }
    }

    public static void tick(MinecraftClient client) {
        clientTick++;
        if (client.world != null) {
            TuvaEra detected = TuvaEra.fromWorld(client.world);
            eraIndex = detected.index;
        }
        if (timeJumpFlash > 0f) timeJumpFlash = Math.max(0f, timeJumpFlash - 0.035f);
        if (thunderFlash > 0f) thunderFlash = Math.max(0f, thunderFlash - 0.07f);
        if (victoryWhite > 0f) victoryWhite = Math.max(0f, victoryWhite - 0.018f);
        if (cyberGlitch > 0f) cyberGlitch = Math.max(0f, cyberGlitch - 0.025f);
        if (shakeTicks > 0) {
            shakeTicks--;
            shakeIntensity *= 0.94f;
        } else {
            shakeIntensity = 0f;
        }
    }

    public static float getShakeYaw() {
        if (shakeTicks <= 0 || shakeIntensity <= 0.01f) return 0f;
        return (RNG.nextFloat() - 0.5f) * 3.2f * shakeIntensity;
    }

    public static float getShakePitch() {
        if (shakeTicks <= 0 || shakeIntensity <= 0.01f) return 0f;
        return (RNG.nextFloat() - 0.5f) * 2.4f * shakeIntensity;
    }
}

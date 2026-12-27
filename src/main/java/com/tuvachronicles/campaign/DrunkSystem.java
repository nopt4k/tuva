package com.tuvachronicles.campaign;

import com.tuvachronicles.network.ModNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Beer Intoxication System (Система опьянения от пивасика):
 * - 1..30%  : «Лёгкий хмель» (Strength I, warm glow)
 * - 31..65% : «Подшофе» (Strength II, Resistance I, gentle camera sway + hiccup drift)
 * - 66..100%: «В стельку!» (Strength III, Absorption II, Nausea, Slowness I, strong camera sway!)
 * - Sober up quickly with Тувинский чай, Хойтпак or Байкал!
 */
public class DrunkSystem {
    private static final Map<UUID, Integer> DRUNK_LEVEL = new HashMap<>();
    private static final Random RNG = new Random();
    private static final String[] TOASTS = {
            "§6🍺 Эх, хорошо пошёл степной пивасик!",
            "§6🍺 За Тыву и за друзей! *ик!*",
            "§e🍺 Что-то земля слегка покачивается... зато силы прибавилось!",
            "§c🍺 Уууух, крепкий пивасик! Щас всех врагов одной левой!"
    };

    public static int getLevel(ServerPlayerEntity p) {
        return DRUNK_LEVEL.getOrDefault(p.getUuid(), 0);
    }

    public static void addDrunk(ServerPlayerEntity p, int amount, boolean strong) {
        int next = Math.min(100, getLevel(p) + amount);
        DRUNK_LEVEL.put(p.getUuid(), next);
        ModNetworking.sendFx(p, ModNetworking.FX_DRUNK_SYNC, next / 100.0f, 40);

        p.heal(strong ? 5.0f : 3.0f);
        p.getHungerManager().add(3, 0.5f);
        p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.PLAYERS, 0.9f, strong ? 0.82f : 1.0f);

        String stage = next <= 30 ? "§eЛёгкий хмель" : (next <= 65 ? "§6Подшофе" : "§cВ СТЕЛЬКУ!");
        p.sendMessage(Text.literal(TOASTS[RNG.nextInt(TOASTS.length)] + " §7[" + stage + ": " + next + "%]"), false);
        applyEffects(p, next);
    }

    public static void soberUp(ServerPlayerEntity p, int reduceBy, String drinkName) {
        int cur = getLevel(p);
        if (cur <= 0) return;
        int next = Math.max(0, cur - reduceBy);
        DRUNK_LEVEL.put(p.getUuid(), next);
        ModNetworking.sendFx(p, ModNetworking.FX_DRUNK_SYNC, next / 100.0f, 20);
        if (next < 60) p.removeStatusEffect(StatusEffects.NAUSEA);
        p.sendMessage(Text.literal("§b✨ " + drinkName + " протрезвил вас! §7(Опьянение: " + next + "%)"), true);
    }

    public static void tickServer(MinecraftServer server, int tickCounter) {
        if (tickCounter % 30 != 0) return;
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            int lvl = getLevel(p);
            if (lvl <= 0) continue;
            int next = Math.max(0, lvl - 1);
            DRUNK_LEVEL.put(p.getUuid(), next);
            ModNetworking.sendFx(p, ModNetworking.FX_DRUNK_SYNC, next / 100.0f, 40);
            if (next > 0) {
                applyEffects(p, next);
                if (next >= 45 && RNG.nextInt(5) == 0 && p.isOnGround()) {
                    // Subtle drunken stumble / hiccup sideways drift!
                    p.addVelocity((RNG.nextDouble() - 0.5) * 0.22, 0.04, (RNG.nextDouble() - 0.5) * 0.22);
                    p.velocityModified = true;
                    p.sendMessage(Text.literal("§e*ик!* §7(Опьянение: " + next + "%)"), true);
                }
            }
        }
    }

    private static void applyEffects(ServerPlayerEntity p, int lvl) {
        if (lvl >= 66) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 160, 2, false, false));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 160, 1, false, false));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 0, false, false));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 140, 0, false, false));
        } else if (lvl >= 31) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 160, 1, false, false));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 160, 0, false, false));
        } else if (lvl >= 1) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 140, 0, false, false));
        }
    }
}

package com.tuvachronicles.item;

import com.tuvachronicles.sound.ModSounds;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Тувинский Плеер «Кызыл-Бит» — с реальными треками Ишкин Оглу + боевыми хитами!
 */
public class TuvaMusicPlayerItem extends Item {
    private static final String[] TRACK_NAMES = {
            "Ишкин Оглу — Дискошейк (Диска-Диска-Диска Шейк!)",
            "Ишкин Оглу — Чүрээм тып аар",
            "Степной Хоомей-Бит (Горловой Бас)",
            "Кызыл Дрифт — Центр Азии (Phonk)",
            "Марш Разумных Псов Тывы",
            "Шанхай-2099 Кибер-Рейв",
            "Битва Буддийских Богов (Финал)"
    };

    public TuvaMusicPlayerItem(Settings settings) {
        super(settings);
    }

    private static SoundEvent getTrackSound(int idx) {
        return switch (Math.floorMod(idx, TRACK_NAMES.length)) {
            case 0 -> ModSounds.MUSIC_DISKA_SHAKE;
            case 1 -> ModSounds.MUSIC_CHUREEM_TYP_AAR;
            case 2 -> ModSounds.MUSIC_KHOOMEI_BEAT;
            case 3 -> ModSounds.MUSIC_KYZYL_DRIFT;
            case 4 -> ModSounds.MUSIC_DOG_ANTHEM;
            case 5 -> ModSounds.MUSIC_SHANGHAI_RAVE;
            default -> ModSounds.MUSIC_BATTLE_GODS_TITAN;
        };
    }

    public static void stopAllPlayerTracks(MinecraftServer server) {
        if (server == null) return;
        StopSoundS2CPacket stopRecords = new StopSoundS2CPacket(null, SoundCategory.RECORDS);
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.networkHandler.sendPacket(stopRecords);
        }
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity sp) {
            MinecraftServer server = sp.getServer();
            user.getItemCooldownManager().set(this, 15);

            if (user.isSneaking()) {
                stopAllPlayerTracks(server);
                if (server != null) {
                    server.getPlayerManager().broadcast(Text.literal("§7⏹ Плеер «Кызыл-Бит» выключен."), true);
                }
                return TypedActionResult.success(stack, false);
            }

            NbtCompound nbt = stack.getOrCreateNbt();
            int nextIdx = nbt.contains("CurrentTrack")
                    ? (nbt.getInt("CurrentTrack") + 1) % TRACK_NAMES.length
                    : 0;
            nbt.putInt("CurrentTrack", nextIdx);

            stopAllPlayerTracks(server);
            SoundEvent sound = getTrackSound(nextIdx);
            world.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    sound, SoundCategory.RECORDS, 1.0f, 1.0f);

            if (world instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.NOTE, sp.getX(), sp.getY() + 1.8, sp.getZ(),
                        14, 0.7, 0.4, 0.7, 0.5);
            }

            if (server != null) {
                server.getPlayerManager().broadcast(
                        Text.literal("§d🎵 [Плеер] §eИграет: §f" + TRACK_NAMES[nextIdx] + " §7[" + (nextIdx + 1) + "/" + TRACK_NAMES.length + "]"),
                        true
                );
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("Карманный плеер с песнями Ишкин Оглу и тувинскими хитами!").formatted(Formatting.LIGHT_PURPLE));
        tooltip.add(Text.literal("ПКМ — включить / следующий трек (слышит вся команда)").formatted(Formatting.AQUA));
        tooltip.add(Text.literal("Shift + ПКМ — остановить музыку").formatted(Formatting.GRAY));
        NbtCompound nbt = stack.getNbt();
        int idx = (nbt != null && nbt.contains("CurrentTrack")) ? Math.floorMod(nbt.getInt("CurrentTrack"), TRACK_NAMES.length) : 0;
        tooltip.add(Text.literal("Трек: " + TRACK_NAMES[idx]).formatted(Formatting.GOLD));
    }
}

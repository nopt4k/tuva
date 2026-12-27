package com.tuvachronicles.campaign;

import com.tuvachronicles.dialogue.DialogueManager;
import com.tuvachronicles.entity.*;
import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.network.ModNetworking;
import com.tuvachronicles.sound.ModSounds;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.TraderLlamaEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Tuva Time Chronicles v9.0 Campaign Manager:
 * - 20 Historical & Sci-Fi Eras (4-5 waves each) + 10-Wave Interdimensional Void Finale!
 * - Starter 27-slot Tuvan Nomad Backpack given automatically at the start.
 * - Strict 20/20 Relic requirement to summon the 4 Buddhist Deities on the 3-Phase Final Boss!
 * - Phase 2 Rift Crystals (3 End Crystals) shield mechanic + Universe Explosion & Broken Watch sequence.
 * - Active Anti-Stuck Mob & Mounted Rider Recovery every 20 ticks (zero stuck enemies in walls/blocks!).
 * - Fixed 5/5 Side Quests (Relic, Ritual, Resident/Horse/Dog, Chef Quest, Negative Civilian Ambush).
 */
public class CampaignManager {
    private static final Random RNG = new Random();

    private static final Set<UUID> activeWaveMobs = new HashSet<>();
    private static final Set<UUID> activeAmbushMobs = new HashSet<>();
    private static final List<UUID> activeRiftCrystals = new ArrayList<>();
    private static final Map<UUID, Vec3d> mobLastPos = new HashMap<>();
    private static final Map<UUID, Integer> mobStuckCount = new HashMap<>();
    private static final Map<UUID, Vec3d> lastHorsePos = new HashMap<>();
    private static final Map<UUID, Double> horseDistance = new HashMap<>();

    private static UUID activeBossUuid = null;
    private static ServerBossBar bossBar = null;
    private static int pendingWaveDelayTicks = -1;
    private static int pendingVoidTeleportTicks = -1;
    private static int ambushEraIndex = -1;
    private static int tickCounter = 0;

    // =========================================================================
    // PLAYER JOIN, RESPAWN & STARTER BACKPACK DELIVERY
    // =========================================================================
    public static void ensureStarterBackpack(MinecraftServer server, ServerPlayerEntity player) {
        if (server == null || player == null) return;
        CampaignState state = CampaignState.get(server);
        String key = player.getUuidAsString();
        if (!state.givenStarterBackpacks.contains(key)) {
            state.givenStarterBackpacks.add(key);
            state.markDirty();
            player.giveItemStack(new ItemStack(ModItems.TUVA_BACKPACK, 1));
            player.giveItemStack(new ItemStack(ModItems.TUVA_AKSHA, 10));
            player.sendMessage(Text.literal("§6🎒 Вы получили стартовый §eТувинский Кочевой Рюкзак (27 слотов)§6! Нажмите ПКМ, чтобы открыть."), false);
        }
    }

    public static void onPlayerJoin(MinecraftServer server, ServerPlayerEntity player) {
        CampaignState state = CampaignState.get(server);
        if (!state.starterHouseBuilt) {
            setupStarterHouse(server, player);
        }
        ensureStarterBackpack(server, player);
        TuvaEra era = TuvaEra.byIndex(state.currentEraIndex);
        syncHud(server, state, era);
        player.sendMessage(Text.literal("§6§l[Хроники Времени Тывы v9.0] §fДобро пожаловать! В сундуке дома лежат Часы Времени и плеер. Впереди 20 эпох и Межпространство!"), false);
    }

    public static void onPlayerRespawn(MinecraftServer server, ServerPlayerEntity player) {
        if (server == null) return;
        CampaignState state = CampaignState.get(server);
        TuvaEra era = TuvaEra.byIndex(state.currentEraIndex);
        if (era == TuvaEra.HOME) return;
        ServerWorld target = server.getWorld(era.dimensionKey);
        if (target != null) {
            BlockPos safe = ArenaBuilder.findOpenGroundPos(target, 0, 64, era == TuvaEra.INTERDIMENSIONAL_VOID ? -10 : 0, 6);
            player.teleport(target, safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5, 0f, 0f);
            syncHud(server, state, era);
        }
    }

    public static void setupStarterHouse(MinecraftServer server, ServerPlayerEntity trigger) {
        ServerWorld overworld = server.getOverworld();
        CampaignState state = CampaignState.get(server);
        BlockPos origin = new BlockPos(trigger.getBlockX(), Math.max(64, trigger.getBlockY()), trigger.getBlockZ());
        BlockPos spawnPos = ArenaBuilder.buildStarterHouse(overworld, origin);
        state.homePos = spawnPos;
        state.starterHouseBuilt = true;
        state.currentEraIndex = 0;
        state.markDirty();

        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.teleport(overworld, spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 180f, 0f);
            p.setSpawnPoint(World.OVERWORLD, spawnPos, 0f, true, false);
            ensureStarterBackpack(server, p);
        }
        server.getPlayerManager().broadcast(
                Text.literal("§6§l✦ РОДНАЯ ДЕРЕВНЯ ТЫВЫ ПОСТРОЕНА! §fВозьмите в сундуке дома §eЧасы Времени§f и нажмите ПКМ для старта 20 эпох!"),
                false
        );
    }

    // =========================================================================
    // TIME WATCH ACTIVATION & COLORFUL ERA TRANSITIONS
    // =========================================================================
    public static void onTimeWatchActivated(MinecraftServer server, ServerPlayerEntity activator) {
        if (server == null) return;
        CampaignState state = CampaignState.get(server);
        TuvaEra current = TuvaEra.byIndex(state.currentEraIndex);

        if (current == TuvaEra.HOME) {
            jumpAllPlayersToEra(server, TuvaEra.STONE_AGE);
            return;
        }

        if (!state.eraCompleted) {
            activator.sendMessage(Text.literal("§c⏳ Часы ещё не заряжены для прыжка в следующую эпоху!").formatted(Formatting.RED), false);
            if (!state.battleStarted) {
                activator.sendMessage(Text.literal("§eПодсказка: §fОсмотрите поселение, выполните квесты и подойдите к §cКомандиру/Вождю§f, чтобы начать оборону!"), false);
            } else {
                activator.sendMessage(Text.literal("§eОсновная цель: §f" + current.mainObjective), false);
            }
            activator.sendMessage(Text.literal("§bВолны: §f" + state.currentWave + "/" + current.totalWaves
                    + " • §aДоп. квесты: §f" + state.sideQuestProgress[current.index] + "/5"
                    + " • §6Реликвии кампании: §f" + countCollectedRelics(server) + "/20"), false);
            return;
        }

        if (current == TuvaEra.THUNDER_RIFT) {
            jumpAllPlayersToEra(server, TuvaEra.INTERDIMENSIONAL_VOID);
            return;
        }

        if (current == TuvaEra.INTERDIMENSIONAL_VOID) {
            returnHomeFinale(server);
            return;
        }

        jumpAllPlayersToEra(server, current.next());
    }

    public static void jumpAllPlayersToEra(MinecraftServer server, TuvaEra targetEra) {
        if (server == null) return;
        if (targetEra == TuvaEra.HOME) {
            returnHomeFinale(server);
            return;
        }
        ServerWorld targetWorld = server.getWorld(targetEra.dimensionKey);
        if (targetWorld == null) return;

        CampaignState state = CampaignState.get(server);
        clearBossBar();
        activeWaveMobs.clear();
        activeAmbushMobs.clear();
        activeRiftCrystals.clear();
        mobLastPos.clear();
        mobStuckCount.clear();
        pendingWaveDelayTicks = -1;
        pendingVoidTeleportTicks = -1;

        if (!state.builtArenas.contains(targetEra.index)) {
            ArenaBuilder.buildEraArena(targetWorld, targetEra);
            state.builtArenas.add(targetEra.index);
        }

        state.currentEraIndex = targetEra.index;
        state.currentWave = 0;
        state.battleStarted = false;
        state.eraCompleted = false;
        state.shanghaiEnteredBuilding = false;
        state.markDirty();

        // Trigger COLORFUL TEMPORAL VORTEX ANIMATION + Camera Shake!
        ModNetworking.sendFxToAll(server, ModNetworking.FX_TIME_JUMP, 1.0f, 46);
        ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 1.35f, 28);

        int spawnZ = (targetEra == TuvaEra.INTERDIMENSIONAL_VOID) ? -10 : 0;
        BlockPos safePos = ArenaBuilder.findOpenGroundPos(targetWorld, 0, 64, spawnZ, 6);
        List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
        for (int i = 0; i < players.size(); i++) {
            ServerPlayerEntity p = players.get(i);
            BlockPos pSafe = ArenaBuilder.findOpenGroundPos(targetWorld, safePos.getX() + (i - 1) * 2, safePos.getY(), safePos.getZ(), 4);
            p.teleport(targetWorld, pSafe.getX() + 0.5, pSafe.getY(), pSafe.getZ() + 0.5, 0f, 0f);
            p.setHealth(p.getMaxHealth());
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 80, 1));
            p.playSound(SoundEvents.BLOCK_PORTAL_TRAVEL, SoundCategory.MASTER, 0.7f, 1.25f);
            p.playSound(ModSounds.SFX_RITUAL_BELL, SoundCategory.MASTER, 0.9f, 1.15f);
        }

        server.getPlayerManager().broadcast(Text.literal("§6§l══════════════════════════════════════"), false);
        server.getPlayerManager().broadcast(Text.literal("§e§l✦ " + targetEra.title + " ✦"), false);
        server.getPlayerManager().broadcast(Text.literal("§7" + targetEra.subtitle), false);
        server.getPlayerManager().broadcast(Text.literal("§fЦель: §a" + targetEra.mainObjective), false);
        if (targetEra == TuvaEra.THUNDER_RIFT) {
            int rel = countCollectedRelics(server);
            server.getPlayerManager().broadcast(Text.literal(rel >= 20
                    ? "§a§l☸ СОБРАНЫ ВСЕ 20/20 РЕЛИКВИЙ! §fВерховный Лама сможет призвать 4 Буддийских Богов на помощь!"
                    : "§c§l⚠ РЕЛИКВИЙ СОБРАНО: " + rel + "/20! §fБез всех 20 реликвий 4 Буддийских Бога НЕ придут на помощь в битве с Уничтожителем!"), false);
        } else if (targetEra != TuvaEra.INTERDIMENSIONAL_VOID) {
            server.getPlayerManager().broadcast(Text.literal("§bДоп. квесты (5/5): §f" + targetEra.sideObjective), false);
        }
        server.getPlayerManager().broadcast(Text.literal("§6§l══════════════════════════════════════"), false);

        syncHud(server, state, targetEra);
    }

    public static void returnHomeFinale(MinecraftServer server) {
        if (server == null) return;
        ServerWorld overworld = server.getOverworld();
        CampaignState state = CampaignState.get(server);
        clearBossBar();
        activeWaveMobs.clear();
        activeAmbushMobs.clear();
        activeRiftCrystals.clear();
        state.currentEraIndex = 0;
        state.campaignFinished = true;
        state.markDirty();

        ModNetworking.sendFxToAll(server, ModNetworking.FX_VICTORY_WHITE, 1.0f, 65);
        BlockPos hp = state.homePos;
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.teleport(overworld, hp.getX() + 0.5, hp.getY(), hp.getZ() + 0.5, 180f, 0f);
            p.setHealth(p.getMaxHealth());
            p.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.MASTER, 1.2f, 1.0f);
            p.playSound(ModSounds.MUSIC_CHUREEM_TYP_AAR, SoundCategory.RECORDS, 0.9f, 1.0f);
        }
        server.getPlayerManager().broadcast(
                Text.literal("§6§l★ ЧАСЫ ВРЕМЕНИ ПОЧИНЕНЫ! ВСЕ 20 ЭПОХ И МЕЖПРОСТРАНСТВО ПРОЙДЕНЫ! ★ §aВы вернулись в родную деревню Тывы!"),
                false
        );
        syncHud(server, state, TuvaEra.HOME);
    }

    // =========================================================================
    // BATTLE SYSTEM (4-5 WAVES PER ERA + 10-WAVE INTERDIMENSIONAL VOID!)
    // =========================================================================
    public static void startEraBattle(MinecraftServer server, ServerPlayerEntity starter) {
        if (server == null) return;
        CampaignState state = CampaignState.get(server);
        TuvaEra era = TuvaEra.byIndex(state.currentEraIndex);
        if (era == TuvaEra.HOME) return;
        if (state.eraCompleted) {
            starter.sendMessage(Text.literal("§aЭта эпоха уже пройдена! Нажмите ПКМ на Часы Времени."), false);
            return;
        }
        if (state.battleStarted) {
            starter.sendMessage(Text.literal("§eБой уже идёт!"), true);
            return;
        }
        state.battleStarted = true;
        if (era == TuvaEra.SHANGHAI_2099) state.shanghaiEnteredBuilding = true;
        state.markDirty();

        ServerWorld world = server.getWorld(era.dimensionKey);
        if (world != null) {
            world.playSound(null, starter.getX(), starter.getY(), starter.getZ(), SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.HOSTILE, 2.0f, 1.0f);
            SoundEvent track = switch (era) {
                case THUNDER_RIFT, INTERDIMENSIONAL_VOID -> ModSounds.MUSIC_BATTLE_GODS_TITAN;
                case SHANGHAI_2099, MOON_2150, TIME_CRASH_2200 -> ModSounds.MUSIC_SHANGHAI_RAVE;
                case DOG_EMPIRE -> ModSounds.MUSIC_DOG_ANTHEM;
                case MODERN_KYZYL, NINETIES_KYZYL -> ModSounds.MUSIC_KYZYL_DRIFT;
                case FRONT_1941, TNR_1921, SOVIET_TUVA -> ModSounds.MUSIC_BATTLE_FRONT;
                default -> ModSounds.MUSIC_BATTLE_STEPPE;
            };
            playBattleTrack(server, world, track, era.title);
        }
        spawnNextWave(server, state, era);
    }

    private static void spawnNextWave(MinecraftServer server, CampaignState state, TuvaEra era) {
        ServerWorld world = server.getWorld(era.dimensionKey);
        if (world == null) return;

        state.currentWave++;
        state.markDirty();
        int wave = state.currentWave;
        activeWaveMobs.clear();
        mobLastPos.clear();
        mobStuckCount.clear();

        server.getPlayerManager().broadcast(
                Text.literal("§c§l⚔ [" + era.title + "] ВОЛНА " + wave + " ИЗ " + era.totalWaves + "!"),
                false
        );

        // SPECIAL: ERA 21 — INTERDIMENSIONAL VOID (10 ESCALATING WAVES FROM ALL 20 ERAS!)
        if (era == TuvaEra.INTERDIMENSIONAL_VOID) {
            spawnInterdimensionalVoidWave(server, world, wave);
            syncHud(server, state, era);
            return;
        }

        // SPECIAL: ERA 20 WAVE 2 — 3-PHASE MEGA-DOG DESTROYER!
        if (era == TuvaEra.THUNDER_RIFT && wave == era.totalWaves) {
            spawnMegaDogDestroyer(server, world);
            syncHud(server, state, era);
            return;
        }

        // Standard Waves (4-5 waves per era, scaling harder with era & wave!)
        int count = 6 + wave * 2 + (era.index >= 12 ? 2 : 0);
        double minZ = (era == TuvaEra.SHANGHAI_2099) ? 38.0 : (era == TuvaEra.THUNDER_RIFT ? 34.0 : (era.index >= 13 ? 34.0 : 24.0));
        double maxZ = (era == TuvaEra.SHANGHAI_2099) ? 64.0 : (era == TuvaEra.THUNDER_RIFT ? 60.0 : (era.index >= 13 ? 52.0 : 38.0));
        double spreadX = (era.index >= 15) ? 14.0 : 10.0;

        for (int i = 0; i < count; i++) {
            double sx = ((i / (double) Math.max(1, count - 1)) - 0.5) * 2.0 * spreadX + (RNG.nextDouble() - 0.5) * 2.0;
            double sz = minZ + RNG.nextDouble() * (maxZ - minZ);
            BlockPos safe = ArenaBuilder.findOpenGroundPos(world, (int) Math.round(sx), 64, (int) Math.round(sz), 6);
            LivingEntity mob = spawnTacticalEraUnit(world, era, i, safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5);
            if (mob != null) activeWaveMobs.add(mob.getUuid());
        }

        // Mini-Boss / Era Boss on final wave of each era!
        if (wave == era.totalWaves) {
            BlockPos bSafe = ArenaBuilder.findOpenGroundPos(world, 0, 64, (int) ((minZ + maxZ) * 0.5), 6);
            LivingEntity boss = spawnEraBoss(server, world, era, bSafe.getX() + 0.5, bSafe.getY(), bSafe.getZ() + 0.5);
            if (boss != null) activeWaveMobs.add(boss.getUuid());
        }

        syncHud(server, state, era);
    }

    private static void spawnInterdimensionalVoidWave(MinecraftServer server, ServerWorld world, int wave) {
        int count = 8 + wave * 2;
        TuvaEra[] mixPool = {
                TuvaEra.STONE_AGE, TuvaEra.SCYTHIAN, TuvaEra.TURKIC_KHAGANATE, TuvaEra.MONGOL,
                TuvaEra.BELOTSARSK_1914, TuvaEra.FRONT_1941, TuvaEra.MODERN_KYZYL,
                TuvaEra.DOG_EMPIRE, TuvaEra.SHANGHAI_2099, TuvaEra.MOON_2150
        };
        for (int i = 0; i < count; i++) {
            double ang = (Math.PI * 2.0 * i) / count;
            double rad = 20.0 + RNG.nextDouble() * 8.0;
            int sx = (int) Math.round(Math.cos(ang) * rad);
            int sz = (int) Math.round(Math.sin(ang) * rad);
            BlockPos safe = ArenaBuilder.findOpenGroundPos(world, sx, 64, sz, 4);
            TuvaEra pickEra = mixPool[(wave + i) % mixPool.length];
            LivingEntity mob = spawnTacticalEraUnit(world, pickEra, i, safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5);
            if (mob != null) activeWaveMobs.add(mob.getUuid());
        }
        // Mini-Bosses on Waves 5 & 10 in the Void!
        if (wave == 5 || wave == 10) {
            BipedalDogEntity b = ModEntities.BIPEDAL_DOG.create(world);
            if (b != null) {
                boolean finalTen = (wave == 10);
                b.configure(finalTen ? BipedalDogEntity.VAR_CYBER_BOSS : BipedalDogEntity.VAR_IMPERIAL_BOSS,
                        finalTen ? 1.85f : 1.55f, finalTen ? 650.0 : 380.0, finalTen ? 13.0 : 10.0, 0.35);
                String bName = finalTen ? "§d§l⚡ ХРОНО-ПОЖИРАТЕЛЬ МЕЖПРОСТРАНСТВА (ВОЛНА 10/10) ⚡" : "§6§l👑 ПРИЗРАК ИМПЕРАТОРА АЛАБАЯ (ВОЛНА 5/10) 👑";
                b.setCustomName(Text.literal(bName)); b.setCustomNameVisible(true);
                b.refreshPositionAndAngles(0.5, 64.2, 20.5, 180f, 0f);
                world.spawnEntity(b);
                activeWaveMobs.add(b.getUuid());
                setupBossBar(server, b, bName, finalTen ? BossBar.Color.PURPLE : BossBar.Color.YELLOW);
            }
        }
    }

    private static void spawnMegaDogDestroyer(MinecraftServer server, ServerWorld world) {
        BlockPos safe = ArenaBuilder.findOpenGroundPos(world, 0, 64, 52, 6);
        BipedalDogEntity titan = ModEntities.BIPEDAL_DOG.create(world);
        if (titan != null) {
            // Tougher 3-Phase Boss (1250 HP!)
            titan.configure(BipedalDogEntity.VAR_TITAN_DOG, 3.0f, 1250.0, 14.0, 0.31);
            titan.setCustomName(Text.literal("§4§l⚡ МЕГА-СОБАКА-УНИЧТОЖИТЕЛЬ (3 ФАЗЫ) ⚡"));
            titan.setCustomNameVisible(true);
            titan.refreshPositionAndAngles(safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5, 180f, 0f);
            world.spawnEntity(titan);
            activeWaveMobs.add(titan.getUuid());
            setupBossBar(server, titan, "§4§l⚡ МЕГА-СОБАКА-УНИЧТОЖИТЕЛЬ — ФАЗА 1 ⚡", BossBar.Color.RED);

            ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 1.0f, 25);
            ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 2.5f, 40);
            server.getPlayerManager().broadcast(
                    Text.literal("§4§l⚡ [МЕГА-СОБАКА-УНИЧТОЖИТЕЛЬ ВЫШЕЛ В РАЗЛОМ ГРОМА!] §e3 ФАЗЫ: 1) Грозовые удары → 2) Щит и 3 Кристалла Разлома → 3) Ярость с медиками!"),
                    false
            );
            spawnTitanPhaseReinforcements(world, titan.getPos(), 1);
        }
    }

    public static void spawnPhase2RiftCrystals(MinecraftServer server, ServerWorld sw, BipedalDogEntity titan) {
        activeRiftCrystals.clear();
        double[][] spots = {{-20, 42}, {20, 42}, {0, 66}};
        for (int i = 0; i < spots.length; i++) {
            BlockPos p = ArenaBuilder.findOpenGroundPos(sw, (int) spots[i][0], 64, (int) spots[i][1], 4);
            sw.setBlockState(p.down(), Blocks.OBSIDIAN.getDefaultState(), 2);
            EndCrystalEntity crystal = EntityType.END_CRYSTAL.create(sw);
            if (crystal != null) {
                crystal.refreshPositionAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0f, 0f);
                crystal.setShowBottom(true);
                crystal.setCustomName(Text.literal("§d§l✦ КРИСТАЛЛ РАЗЛОМА №" + (i + 1) + " [РАЗБЕЙТЕ!] ✦"));
                crystal.setCustomNameVisible(true);
                sw.spawnEntity(crystal);
                activeRiftCrystals.add(crystal.getUuid());
            }
        }
        server.getPlayerManager().broadcast(
                Text.literal("§d§l🛡 [ФАЗА 2 — НЕУЯЗВИМЫЙ ЩИТ!] §fМега-Собака укрылась Щитом Разлома! §eРазбейте 3 Кристалла Разлома по краям арены (можно стрелять или бить)!"),
                false
        );
        if (bossBar != null) {
            bossBar.setName(Text.literal("§d§l🛡 МЕГА-СОБАКА — ФАЗА 2 (РАЗБЕЙТЕ 3 КРИСТАЛЛА!) 🛡"));
            bossBar.setColor(BossBar.Color.PURPLE);
        }
    }

    public static int getRemainingRiftCrystals() {
        return activeRiftCrystals.size();
    }

    public static void spawnTitanPhaseReinforcements(ServerWorld sw, Vec3d center, int phase) {
        int n = (phase == 3) ? 4 : 3;
        for (int i = 0; i < n; i++) {
            double ang = (Math.PI * 2.0 * i) / n;
            BlockPos safe = ArenaBuilder.findOpenGroundPos(sw, (int) (center.x + Math.cos(ang) * 9), 64, (int) (center.z + Math.sin(ang) * 9), 5);
            if (phase == 3 && i == 0) {
                HistoricalFighterEntity med = ModEntities.HISTORICAL_FIGHTER.create(sw);
                if (med != null) {
                    med.configureClass(6, HistoricalFighterEntity.CLASS_MEDIC, false, 65, 6.0, 0.30);
                    med.setCustomName(Text.literal("§a✚ Кибер-Лекарь Разлома")); med.setCustomNameVisible(true);
                    med.refreshPositionAndAngles(safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5, 180f, 0f);
                    sw.spawnEntity(med);
                }
            } else {
                BipedalDogEntity hound = ModEntities.BIPEDAL_DOG.create(sw);
                if (hound != null) {
                    hound.configure(phase == 3 ? BipedalDogEntity.VAR_CYBER_DOG : BipedalDogEntity.VAR_IMPERIAL_GUARD,
                            1.25f, phase == 3 ? 70 : 55, phase == 3 ? 9.5 : 8.0, 0.34);
                    hound.setCustomName(Text.literal(phase == 3 ? "§d⚡ Кибер-Пёс Ярости" : "§5⚡ Грозовой Пёс"));
                    hound.refreshPositionAndAngles(safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5, 180f, 0f);
                    sw.spawnEntity(hound);
                }
            }
        }
    }

    // =========================================================================
    // FAST CAVALRY, MEDICS, SHIELD-BEARERS & ERA BOSSES (ALL 20 ERAS!)
    // =========================================================================
    private static LivingEntity spawnTacticalEraUnit(ServerWorld world, TuvaEra era, int idx, double sx, double sy, double sz) {
        int eIdx = era.index;

        // HEAVY SPECIAL UNITS: War Mammoth (Eras 1-2), War Tank (Eras 12-14), Combat Robo-Dog (Eras 15-19)!
        if ((eIdx == 1 || eIdx == 2) && idx == 0) {
            WarMammothEntity mam = ModEntities.WAR_MAMMOTH.create(world);
            if (mam != null) {
                mam.setCustomName(Text.literal("§6🦣 Боевой Мамонт Саян"));
                mam.setCustomNameVisible(true);
                mam.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
                world.spawnEntity(mam);
                return mam;
            }
        }
        if ((eIdx == 12 || eIdx == 13 || eIdx == 14) && idx == 0) {
            WarTankEntity tank = ModEntities.WAR_TANK.create(world);
            if (tank != null) {
                tank.setCustomName(Text.literal(eIdx == 12 ? "§7🚜 Вражеский Бронетанк 1941" : "§7🚜 Боевой Танк"));
                tank.setCustomNameVisible(true);
                tank.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
                world.spawnEntity(tank);
                return tank;
            }
        }
        if (eIdx >= 15 && eIdx <= 19 && idx % 4 == 0) {
            CombatRoboDogEntity rdog = ModEntities.COMBAT_ROBO_DOG.create(world);
            if (rdog != null) {
                rdog.setCustomName(Text.literal("§b🤖 Боевая Робособака «Цербер-X»"));
                rdog.setCustomNameVisible(true);
                rdog.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
                world.spawnEntity(rdog);
                return rdog;
            }
        }

        // Eras 16-20: Mix of Unique Era Humanoid Warriors (capturable!), Cyber-Dogs, Robo-Dogs & Medics!
        if (eIdx >= 16 && eIdx <= 20 && idx % 3 == 2) {
            BipedalDogEntity dog = ModEntities.BIPEDAL_DOG.create(world);
            if (dog != null) {
                boolean isImp = (eIdx == 16);
                dog.configure(isImp ? BipedalDogEntity.VAR_IMPERIAL_GUARD : BipedalDogEntity.VAR_CYBER_DOG,
                        1.18f, 48 + eIdx * 2.2, 7.5 + (eIdx - 15) * 0.9, 0.33);
                dog.setCustomName(Text.literal(isImp ? "§6Имперский Пёс-Гвардеец" : "§dКибер-Пёс"));
                dog.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
                world.spawnEntity(dog);
                return dog;
            }
        }

        // EVERY SINGLE ERA (1..20) HAS ITS OWN DEDICATED UNIQUE WARRIOR SKIN (variant = eIdx - 1)!
        HistoricalFighterEntity f = ModEntities.HISTORICAL_FIGHTER.create(world);
        if (f == null) return null;

        int eraSkin = Math.max(0, Math.min(19, eIdx - 1));
        double hpBase = 34.0 + eIdx * 2.4;
        double dmgBase = 5.5 + eIdx * 0.35;
        int role = idx % 5;

        String eraTitleShort = switch (eIdx) {
            case 1 -> "Охотник Саян";
            case 2 -> "Воин Бронзы";
            case 3 -> "Скифский Воин";
            case 4 -> "Всадник Хунну";
            case 5 -> "Тюркский Батыр";
            case 6 -> "Страж Пор-Бажына";
            case 7 -> "Воин Орды";
            case 8 -> "Джунгарский Стрелок";
            case 9 -> "Таёжный Охотник";
            case 10 -> "Налётчик 1914";
            case 11 -> "Боец 1921";
            case 12 -> "Солдат 1941";
            case 13 -> "Диверсант 70-х";
            case 14 -> "Бандит 90-х";
            case 15 -> "Кибер-Дрон «Шанхай-01»";
            case 16 -> "Гвардеец Империи";
            case 17 -> "Кибер-Штурмовик 2099";
            case 18 -> "Лунный Десантник";
            case 19 -> "Хроно-Рейдер 2200";
            default -> "Фанатик Разлома";
        };

        if (eIdx == 15) {
            // Era 15 Modern Kyzyl: Robotic Drone (cannot be captured, only destroyed!)
            f.configureClass(14, HistoricalFighterEntity.CLASS_ARCHER, true, 52, 7.5, 0.33);
            f.setCustomName(Text.literal("§b" + eraTitleShort));
            f.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
            world.spawnEntity(f);
            return f;
        }

        if (role == 0 && eIdx <= 14) {
            // FAST AGGRESSIVE CAVALRY RIDER!
            boolean riderRanged = (eIdx >= 4 && eIdx <= 11);
            f.configureClass(eraSkin, HistoricalFighterEntity.CLASS_RIDER, riderRanged, hpBase + 12, dmgBase + 1.2, 0.37);
            f.setCustomName(Text.literal("§6🐎 Всадник (" + eraTitleShort + ")"));
            f.setCustomNameVisible(true);
            f.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
            world.spawnEntity(f);

            HorseEntity mount = EntityType.HORSE.create(world);
            if (mount != null) {
                mount.setTame(true); mount.saddle(null);
                var mSpd = mount.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED);
                if (mSpd != null) mSpd.setBaseValue(0.36);
                mount.setStepHeight(1.25f);
                mount.equipStack(EquipmentSlot.CHEST, new ItemStack(eIdx <= 4 ? Items.LEATHER_HORSE_ARMOR : (eIdx <= 9 ? Items.GOLDEN_HORSE_ARMOR : Items.IRON_HORSE_ARMOR)));
                mount.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
                world.spawnEntity(mount);
                f.startRiding(mount, true);
            }
            return f;
        } else if (role == 1) {
            f.configureClass(eIdx <= 8 ? 20 : 21, HistoricalFighterEntity.CLASS_MEDIC, false, hpBase + 6, dmgBase - 0.5, 0.30);
            f.setCustomName(Text.literal(eIdx <= 8 ? "§a✚ Знахарь (" + eraTitleShort + ")" : "§a✚ Медик (" + eraTitleShort + ")"));
            f.setCustomNameVisible(true);
        } else if (role == 2) {
            f.configureClass(eraSkin, HistoricalFighterEntity.CLASS_HEAVY, false, hpBase + 26, dmgBase + 1.5, 0.27);
            f.setCustomName(Text.literal("§e🛡 Щитоносец (" + eraTitleShort + ")"));
            f.setCustomNameVisible(true);
        } else if (role == 3) {
            f.configureClass(eraSkin, HistoricalFighterEntity.CLASS_ARCHER, true, hpBase, dmgBase + 0.5, 0.31);
            f.setCustomName(Text.literal("§6🏹 " + eraTitleShort));
        } else {
            f.configureClass(eraSkin, HistoricalFighterEntity.CLASS_MELEE, eIdx >= 12, hpBase + 4, dmgBase + 0.8, 0.33);
            f.setCustomName(Text.literal("§c⚔ " + eraTitleShort));
        }
        f.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
        world.spawnEntity(f);
        return f;
    }

    private static LivingEntity spawnEraBoss(MinecraftServer server, ServerWorld world, TuvaEra era, double sx, double sy, double sz) {
        if (era.index >= 16) {
            BipedalDogEntity b = ModEntities.BIPEDAL_DOG.create(world);
            if (b != null) {
                int var = (era == TuvaEra.DOG_EMPIRE) ? BipedalDogEntity.VAR_IMPERIAL_BOSS : BipedalDogEntity.VAR_CYBER_BOSS;
                b.configure(var, 1.65f, 240.0 + (era.index - 15) * 75.0, 9.5 + (era.index - 15), 0.34);
                String name = switch (era) {
                    case DOG_EMPIRE -> "§6§l👑 ИМПЕРАТОР АЛАБАЙ ВЕЛИКИЙ 👑";
                    case SHANGHAI_2099 -> "§d§l⚡ АЛЬФА-КИБЕРПЁС «РЕКС-9000» ⚡";
                    case MOON_2150 -> "§b§l🚀 КОМАНДОР КИБЕР-ФЛОТА «ОРБИТА-Х» 🚀";
                    default -> "§5§l⏳ ХРОНО-ЦЕРБЕР 2200 ⏳";
                };
                b.setCustomName(Text.literal(name)); b.setCustomNameVisible(true);
                b.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
                world.spawnEntity(b);
                setupBossBar(server, b, name, BossBar.Color.PURPLE);
                return b;
            }
        }
        HistoricalFighterEntity boss = ModEntities.HISTORICAL_FIGHTER.create(world);
        if (boss != null) {
            int skin = Math.max(0, Math.min(19, era.index - 1));
            boss.setBossNonCapturable();
            boss.configureClass(skin, HistoricalFighterEntity.CLASS_HEAVY, era.index >= 10, 120.0 + era.index * 18.0, 8.0 + era.index * 0.4, 0.32);
            String name = "§c§l⚔ ГЛАВАРЬ: " + era.title + " ⚔";
            boss.setCustomName(Text.literal(name)); boss.setCustomNameVisible(true);
            boss.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
            world.spawnEntity(boss);
            setupBossBar(server, boss, name, BossBar.Color.RED);
        }
        return boss;
    }

    // =========================================================================
    // SERVER TICK: BOSSBAR, RIFT CRYSTALS, UNIVERSE EXPLOSION, ANTI-STUCK & QUESTS!
    // =========================================================================
    public static void onServerTick(MinecraftServer server) {
        tickCounter++;
        DrunkSystem.tickServer(server, tickCounter);
        CampaignState state = CampaignState.get(server);
        TuvaEra era = TuvaEra.byIndex(state.currentEraIndex);

        if (tickCounter % 10 == 0) {
            trackHorsebackRidingQuest(server, state);
            trackPhysicalSideQuests(server, state);
        }

        // Countdown after beating Mega-Dog Destroyer -> BLINDING WHITE UNIVERSE EXPLOSION -> INTERDIMENSIONAL VOID!
        if (pendingVoidTeleportTicks > 0) {
            pendingVoidTeleportTicks--;
            if (pendingVoidTeleportTicks == 15) {
                ModNetworking.sendFxToAll(server, ModNetworking.FX_VICTORY_WHITE, 1.0f, 70);
                ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 3.0f, 45);
            }
            if (pendingVoidTeleportTicks == 0) {
                pendingVoidTeleportTicks = -1;
                jumpAllPlayersToEra(server, TuvaEra.INTERDIMENSIONAL_VOID);
                server.getPlayerManager().broadcast(
                        Text.literal("§d§l⏳ [ЧАСЫ ВРЕМЕНИ СЛОМАНЫ!] §fВзрыв вселенной выбросил вас в §bМЕЖПРОСТРАНСТВО§f! Поговорите с Хранителем и переживите §c10 волн врагов из всех 20 эпох!"),
                        false
                );
                return;
            }
        }

        if (era == TuvaEra.HOME) {
            if (tickCounter % 80 == 0) purgeStranniks(server.getOverworld());
            return;
        }
        ServerWorld world = server.getWorld(era.dimensionKey);
        if (world == null) return;

        if (tickCounter % 40 == 0) purgeStranniks(world);

        // 1. BossBar & Phase 2 Rift Crystal Shield Check!
        if (bossBar != null && activeBossUuid != null) {
            Entity boss = world.getEntity(activeBossUuid);
            if (boss instanceof LivingEntity living && living.isAlive()) {
                bossBar.setPercent(Math.max(0f, Math.min(1f, living.getHealth() / living.getMaxHealth())));
                if (living instanceof BipedalDogEntity titan && titan.getVariant() == BipedalDogEntity.VAR_TITAN_DOG && titan.isShielded() && tickCounter % 10 == 0) {
                    activeRiftCrystals.removeIf(uid -> {
                        Entity c = world.getEntity(uid);
                        return c == null || !c.isAlive();
                    });
                    if (activeRiftCrystals.isEmpty()) {
                        titan.setShielded(false);
                        ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 0.9f, 18);
                        server.getPlayerManager().broadcast(
                                Text.literal("§a§l💥 ВСЕ 3 КРИСТАЛЛА РАЗЛОМА РАЗБИТЫ! §eЩит Мега-Собаки пал — добивайте её!"),
                                false
                        );
                        bossBar.setName(Text.literal("§c§l⚡ МЕГА-СОБАКА-УНИЧТОЖИТЕЛЬ (ЩИТ СНЯТ!) ⚡"));
                        bossBar.setColor(BossBar.Color.RED);
                    }
                }
            } else {
                clearBossBar();
            }
        }

        // 2. Pending next wave countdown
        if (pendingWaveDelayTicks > 0) {
            pendingWaveDelayTicks--;
            if (pendingWaveDelayTicks == 0) {
                pendingWaveDelayTicks = -1;
                spawnNextWave(server, state, era);
            }
        }

        // 3. ACTIVE ANTI-STUCK MOB & MOUNTED RIDER RECOVERY (every 20 ticks!)
        if (tickCounter % 20 == 0 && (!activeWaveMobs.isEmpty() || !activeAmbushMobs.isEmpty())) {
            antiStuckSweep(server, world, era, activeWaveMobs, true);
            antiStuckSweep(server, world, era, activeAmbushMobs, false);
            if (state.battleStarted && !state.eraCompleted && activeWaveMobs.isEmpty() && pendingWaveDelayTicks < 0) {
                onWaveCleared(server, state, era);
            }
            if (ambushEraIndex == era.index && activeAmbushMobs.isEmpty()) {
                ambushEraIndex = -1;
                unlockCafeForEra(server, getAnyPlayer(server), era, "Побеждена засада негативного NPC");
                completeSideQuestSlot(server, getAnyPlayer(server), era, 4, "Разгромил засаду и наказал злодея эпохи!");
            }
        }

        // 4. Shanghai 2099 building entrance auto-trigger
        if (era == TuvaEra.SHANGHAI_2099 && !state.battleStarted && !state.eraCompleted && tickCounter % 20 == 0) {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                if (p.getWorld() == world && p.getZ() >= 29.0) {
                    startEraBattle(server, p);
                    break;
                }
            }
        }
    }

    private static void antiStuckSweep(MinecraftServer server, ServerWorld world, TuvaEra era, Set<UUID> mobSet, boolean isWave) {
        Iterator<UUID> it = mobSet.iterator();
        while (it.hasNext()) {
            UUID id = it.next();
            Entity e = world.getEntity(id);
            if (e == null || !e.isAlive()) {
                it.remove();
                mobLastPos.remove(id);
                mobStuckCount.remove(id);
                continue;
            }
            Entity mover = e.hasVehicle() ? e.getVehicle() : e;
            if (mover == null) mover = e;

            Vec3d cur = mover.getPos();
            Vec3d prev = mobLastPos.put(id, cur);
            int stuck = mobStuckCount.getOrDefault(id, 0);
            boolean wallOrVoid = mover.isInsideWall() || cur.y < 61.0 || Math.abs(cur.x) > 58.0 || Math.abs(cur.z) > 74.0;
            if (prev != null && prev.squaredDistanceTo(cur) < 0.12) {
                stuck++;
            } else {
                stuck = 0;
            }
            mobStuckCount.put(id, stuck);

            // If inside wall, out of bounds, or hasn't moved for 4+ seconds (4 checks = 80 ticks) -> rescue onto open road!
            if (wallOrVoid || stuck >= 4) {
                ServerPlayerEntity nearest = findNearestPlayer(server, world, cur);
                int tx = nearest != null ? (int) Math.round(nearest.getX() + (RNG.nextDouble() - 0.5) * 14.0) : 0;
                int tz = nearest != null ? (int) Math.round(nearest.getZ() + (RNG.nextDouble() - 0.5) * 14.0) : (era == TuvaEra.INTERDIMENSIONAL_VOID ? 10 : 20);
                // Keep Void mobs inside the circular Void platform (radius 26)!
                if (era == TuvaEra.INTERDIMENSIONAL_VOID) {
                    double d = Math.hypot(tx, tz);
                    if (d > 26.0) { tx = (int) (tx * 24.0 / d); tz = (int) (tz * 24.0 / d); }
                }
                BlockPos safe = ArenaBuilder.findOpenGroundPos(world, tx, 64, tz, 6);
                mover.refreshPositionAndAngles(safe.getX() + 0.5, safe.getY() + 0.1, safe.getZ() + 0.5, mover.getYaw(), 0f);
                mover.setVelocity(0, 0.15, 0);
                mobStuckCount.put(id, 0);
            }
        }
    }

    @Nullable
    private static ServerPlayerEntity findNearestPlayer(MinecraftServer server, ServerWorld world, Vec3d pos) {
        ServerPlayerEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            if (p.getWorld() == world && !p.isSpectator()) {
                double d = p.getPos().squaredDistanceTo(pos);
                if (d < bestDist) { bestDist = d; best = p; }
            }
        }
        return best;
    }

    @Nullable
    private static ServerPlayerEntity getAnyPlayer(MinecraftServer server) {
        List<ServerPlayerEntity> list = server.getPlayerManager().getPlayerList();
        return list.isEmpty() ? null : list.get(0);
    }

    public static void onEntityIncapacitated(LivingEntity entity, DamageSource source) {
        onEntityDeath(entity, source);
    }

    public static void onEntityDeath(LivingEntity entity, DamageSource source) {
        MinecraftServer server = entity.getServer();
        if (server == null) return;
        UUID id = entity.getUuid();
        mobLastPos.remove(id);
        mobStuckCount.remove(id);

        // Drop Tuva Aksha currency on combat defeat!
        if (source.getAttacker() instanceof ServerPlayerEntity killer
                && (entity instanceof HistoricalFighterEntity || entity instanceof BipedalDogEntity
                || entity instanceof WarMammothEntity || entity instanceof WarTankEntity || entity instanceof CombatRoboDogEntity)) {
            int coins = (entity instanceof WarMammothEntity || entity instanceof WarTankEntity) ? 10
                    : (entity instanceof CombatRoboDogEntity ? 6 : (1 + RNG.nextInt(3)));
            if (!(entity instanceof HistoricalFighterEntity hf && hf.isDowned())) {
                killer.giveItemStack(new ItemStack(ModItems.TUVA_AKSHA, coins));
            }
        }

        if (activeAmbushMobs.remove(id)) {
            if (activeAmbushMobs.isEmpty() && ambushEraIndex >= 1) {
                TuvaEra era = TuvaEra.byIndex(ambushEraIndex);
                ambushEraIndex = -1;
                ServerPlayerEntity p = (source.getAttacker() instanceof ServerPlayerEntity sp) ? sp : getAnyPlayer(server);
                unlockCafeForEra(server, p, era, "Побеждена засада негативного NPC");
                completeSideQuestSlot(server, p, era, 4, "Разгромил засаду и победил бандитов эпохи!");
            }
            return;
        }

        if (!activeWaveMobs.remove(id)) return;
        if (id.equals(activeBossUuid)) clearBossBar();

        CampaignState state = CampaignState.get(server);
        TuvaEra era = TuvaEra.byIndex(state.currentEraIndex);
        if (activeWaveMobs.isEmpty() && !state.eraCompleted) {
            onWaveCleared(server, state, era);
        } else {
            syncHud(server, state, era);
        }
    }

    private static void onWaveCleared(MinecraftServer server, CampaignState state, TuvaEra era) {
        clearBossBar();
        if (state.currentWave < era.totalWaves) {
            server.getPlayerManager().broadcast(
                    Text.literal("§a✔ Волна " + state.currentWave + "/" + era.totalWaves + " отбита! §7Следующая через 4 секунды..."),
                    false
            );
            pendingWaveDelayTicks = 80;
            syncHud(server, state, era);
            return;
        }

        // ALL WAVES OF THIS ERA CLEARED!
        state.eraCompleted = true;
        state.battleStarted = false;
        state.markDirty();

        // ERA 20 (THUNDER RIFT): MEGA-DOG DESTROYER DEFEATED -> UNIVERSE BREAKS -> WHITE FLASH -> 10-WAVE INTERDIMENSIONAL VOID!
        if (era == TuvaEra.THUNDER_RIFT) {
            state.universeBroken = true;
            state.markDirty();
            ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 3.0f, 60);
            ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 1.0f, 25);
            server.getPlayerManager().broadcast(
                    Text.literal("§4§l💥 [МЕГА-СОБАКА ПОВЕРЖЕНА... НО ОНА УСПЕЛА РАЗОРВАТЬ ВСЕЛЕННУЮ!] §fЧасы Времени трескаются! Всё заливает слепящим белым светом!"),
                    false
            );
            pendingVoidTeleportTicks = 55;
            syncHud(server, state, era);
            return;
        }

        // ERA 21 (INTERDIMENSIONAL VOID): ALL 10 WAVES CLEARED -> WATCH REPAIRED!
        if (era == TuvaEra.INTERDIMENSIONAL_VOID) {
            ModNetworking.sendFxToAll(server, ModNetworking.FX_VICTORY_WHITE, 0.9f, 40);
            server.getPlayerManager().broadcast(
                    Text.literal("§a§l★ ВСЕ 10 ВОЛН МЕЖПРОСТРАНСТВА ПЕРЕЖИТЫ! ЧАСЫ ВРЕМЕНИ ПОЧИНЕНЫ! ★ §eНажмите ПКМ по Часам Времени, чтобы вернуться домой!"),
                    false
            );
            syncHud(server, state, era);
            return;
        }

        server.getPlayerManager().broadcast(
                Text.literal("§a§l★ " + era.title + " ЗАЩИЩЕНА! ★ §eНажмите ПКМ по Часам Времени для прыжка в следующую эпоху!"),
                false
        );
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.MASTER, 1.0f, 1.1f);
            p.heal(10.0f);
        }
        syncHud(server, state, era);
    }

    // =========================================================================
    // RELIC CHECK (ALL 20/20 REQUIRED FOR BUDDHIST DEITIES ON FINAL BOSS!)
    // =========================================================================
    public static int countCollectedRelics(MinecraftServer server) {
        if (server == null) return 0;
        CampaignState s = CampaignState.get(server);
        int c = 0;
        for (int i = 1; i <= 20; i++) if (s.relicQuestDone[i]) c++;
        return c;
    }

    public static boolean areAllRelicsCollected(MinecraftServer server) {
        return countCollectedRelics(server) >= 20;
    }

    public static String getMissingRelicErasText(MinecraftServer server) {
        if (server == null) return "";
        CampaignState s = CampaignState.get(server);
        StringBuilder sb = new StringBuilder();
        int shown = 0;
        for (int i = 1; i <= 20; i++) {
            if (!s.relicQuestDone[i]) {
                if (shown > 0) sb.append(", ");
                sb.append("Эп.").append(i);
                shown++;
                if (shown >= 6) { sb.append("..."); break; }
            }
        }
        return sb.toString();
    }

    // =========================================================================
    // RITUALS & BUDDHIST DEITIES SUMMON (STRICT 20/20 RELIC CHECK!)
    // =========================================================================
    public static void performShamanicRitual(MinecraftServer server, ServerPlayerEntity caster) {
        if (server == null || caster == null) return;
        ServerWorld sw = caster.getServerWorld();
        TuvaEra era = TuvaEra.fromWorld(sw);

        sw.playSound(null, caster.getX(), caster.getY(), caster.getZ(), ModSounds.SFX_SHAMAN_DRUM, SoundCategory.PLAYERS, 1.5f, 0.95f);

        // ERA 20 (THUNDER RIFT): CHECK ALL 20 RELICS BEFORE SUMMONING THE 4 BUDDHIST DEITIES!
        if (era == TuvaEra.THUNDER_RIFT) {
            int collected = countCollectedRelics(server);
            if (collected < 20) {
                sw.spawnParticles(ParticleTypes.SMOKE, caster.getX(), caster.getY() + 1.5, caster.getZ(), 24, 1.2, 1.0, 1.2, 0.05);
                server.getPlayerManager().broadcast(
                        Text.literal("§c§l☸ [БОГИ НЕ ОТКЛИКНУЛИСЬ!] §fСобрано реликвий: §e" + collected + "/20§f! Чтобы 4 Буддийских Бога поддержали вас в битве с Уничтожителем, нужно собрать реликвию в §cКАЖДОЙ§f из 20 эпох! Не хватает: §7" + getMissingRelicErasText(server)),
                        false
                );
                caster.playSound(SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.PLAYERS, 1.2f, 0.8f);
                return;
            }
            summonBuddhistDeitiesFromHeaven(server, sw);
            completeSideQuestSlot(server, caster, era, 1, "Собрал 20/20 реликвий и призвал 4 Буддийских Богов!");
            return;
        }

        // Era 7 (Mongol Horde): Summon 2 Spirit Wolves!
        if (era == TuvaEra.MONGOL) {
            spawnPillar(sw, caster.getX(), caster.getY(), caster.getZ(), ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.END_ROD);
            for (int i = 0; i < 2; i++) {
                WolfEntity wolf = EntityType.WOLF.create(sw);
                if (wolf != null) {
                    wolf.setOwner(caster); wolf.setCustomName(Text.literal("§b🐺 Дух-Волк Тывы")); wolf.setCustomNameVisible(true);
                    wolf.refreshPositionAndAngles(caster.getX() + (i == 0 ? -2 : 2), caster.getY(), caster.getZ(), 0f, 0f);
                    sw.spawnEntity(wolf);
                }
            }
        } else {
            spawnPillar(sw, caster.getX(), caster.getY(), caster.getZ(), ParticleTypes.FLAME, ParticleTypes.END_ROD);
        }

        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 700, 1));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 700, 0));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 700, 1));
        }
        server.getPlayerManager().broadcast(Text.literal("§d§l🥁 [РИТУАЛ] §f" + caster.getName().getString() + " провёл: §e" + era.ritualName + "!"), false);
        completeSideQuestSlot(server, caster, era, 1, era.ritualName);
    }

    public static void summonBuddhistDeitiesFromHeaven(MinecraftServer server, ServerWorld world) {
        if (world == null) return;
        world.playSound(null, 0.5, 70.0, 48.0, ModSounds.SFX_RITUAL_BELL, SoundCategory.MASTER, 2.5f, 0.9f);
        world.playSound(null, 0.5, 70.0, 48.0, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.MASTER, 2.0f, 1.1f);
        if (server != null) ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 0.85f, 20);

        double[][] spawnOffsets = {{-16, 38}, {16, 38}, {-16, 58}, {16, 58}};
        for (int i = 0; i < 4; i++) {
            BuddhistDeityEntity deity = ModEntities.BUDDHIST_DEITY.create(world);
            if (deity != null) {
                deity.configureDeity(i, 71.0 + (i % 2) * 2.0, i);
                deity.refreshPositionAndAngles(spawnOffsets[i][0], 98.0 + i * 3.0, spawnOffsets[i][1], 180f, 0f);
                world.spawnEntity(deity);
            }
        }
        if (server != null) {
            server.getPlayerManager().broadcast(
                    Text.literal("§6§l☸ [НЕБЕСА РАЗВЕРЗЛИСЬ!] §eВсе 20/20 реликвий собраны — Золотой Будда, Белая Тара, Махакала и Авалокитешвара спускаются поддержать вас!"),
                    false
            );
        }
    }

    // =========================================================================
    // NEGATIVE CIVILIAN AMBUSH (5TH SIDE QUEST SLOT 4 -> 5/5!)
    // =========================================================================
    public static void triggerNegativeAmbush(MinecraftServer server, ServerPlayerEntity player, TuvaEra era) {
        if (server == null || player == null || era == TuvaEra.HOME) return;
        CampaignState state = CampaignState.get(server);
        if (state.ambushQuestDone[era.index]) {
            player.sendMessage(Text.literal("§aВы уже разобрались с засадой этой эпохи!"), false);
            return;
        }
        if (!activeAmbushMobs.isEmpty() && ambushEraIndex == era.index) {
            player.sendMessage(Text.literal("§cЗасада уже началась — победите нападающих!"), true);
            return;
        }
        ServerWorld sw = player.getServerWorld();
        activeAmbushMobs.clear();
        ambushEraIndex = era.index;
        for (int i = 0; i < 4; i++) {
            double ang = i * Math.PI * 0.5;
            BlockPos safe = ArenaBuilder.findOpenGroundPos(sw, (int) (player.getX() + Math.cos(ang) * 7), 64, (int) (player.getZ() + Math.sin(ang) * 7), 5);
            LivingEntity m = spawnTacticalEraUnit(sw, era, i + 1, safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5);
            if (m != null) activeAmbushMobs.add(m.getUuid());
        }
        server.getPlayerManager().broadcast(
                Text.literal("§4§l☠ [ЗАСАДА НЕГАТИВНОГО NPC!] §c«Ха-ха, попались!» §fПобедите 4 бандитов (включая медика), чтобы выполнить 5-й доп. квест!"),
                false
        );
    }

    // =========================================================================
    // SIDE QUESTS (5/5), RELICS, HORSE QUEST, PHYSICAL WAYPOINTS & CAFE LOCKS
    // =========================================================================
    public static boolean submitSideQuestRelic(MinecraftServer server, ServerPlayerEntity player, TuvaEra era) {
        if (server == null || era == TuvaEra.HOME) return false;
        boolean ok = completeSideQuestSlot(server, player, era, 0, "Реликвия эпохи (" + countCollectedRelics(server) + "+1 / 20)");
        if (ok) {
            int cnt = countCollectedRelics(server);
            server.getPlayerManager().broadcast(Text.literal("§6✦ Всего собрано Реликвий для призыва Богов: §e" + cnt + " / 20"), false);
        }
        return ok;
    }

    public static boolean completeSideQuestSlot(MinecraftServer server, @Nullable ServerPlayerEntity player,
                                                TuvaEra era, int slot, String label) {
        if (server == null || era == TuvaEra.HOME || era == TuvaEra.INTERDIMENSIONAL_VOID) return false;
        CampaignState state = CampaignState.get(server);
        int idx = era.index;
        boolean already = switch (slot) {
            case 0 -> state.relicQuestDone[idx];
            case 1 -> state.ritualQuestDone[idx];
            case 2 -> state.errandQuestDone[idx];
            case 3 -> state.cafeQuestDone[idx];
            default -> state.ambushQuestDone[idx];
        };
        if (already) return false;

        if (slot == 0) state.relicQuestDone[idx] = true;
        else if (slot == 1) state.ritualQuestDone[idx] = true;
        else if (slot == 2) state.errandQuestDone[idx] = true;
        else if (slot == 3) state.cafeQuestDone[idx] = true;
        else state.ambushQuestDone[idx] = true;

        int total = (state.relicQuestDone[idx] ? 1 : 0) + (state.ritualQuestDone[idx] ? 1 : 0)
                + (state.errandQuestDone[idx] ? 1 : 0) + (state.cafeQuestDone[idx] ? 1 : 0) + (state.ambushQuestDone[idx] ? 1 : 0);
        state.sideQuestProgress[idx] = total;
        state.markDirty();

        String who = (player != null) ? player.getName().getString() : "Команда";
        server.getPlayerManager().broadcast(Text.literal("§b[Доп. квест " + total + "/5] §f" + who + ": §e" + label), false);
        if (player != null) player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.25f);

        if (total >= 5 && !state.sideQuestRewarded[idx]) {
            state.sideQuestRewarded[idx] = true;
            state.markDirty();
            server.getPlayerManager().broadcast(Text.literal("§a§l★ ВСЕ 5/5 ДОП. КВЕСТОВ ЭПОХИ ВЫПОЛНЕНЫ! §eКоманда получает Золотые Яблоки и Тувинские Буузы!"), false);
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                p.giveItemStack(new ItemStack(Items.GOLDEN_APPLE, 2));
                p.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
            }
        }
        syncHud(server, state, era);
        return true;
    }

    private static void trackHorsebackRidingQuest(MinecraftServer server, CampaignState state) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            UUID uid = p.getUuid();
            if (p.getVehicle() instanceof AbstractHorseEntity) {
                TuvaEra era = TuvaEra.fromWorld(p.getServerWorld());
                int idx = era.index;
                if (state.horseRideDone[idx]) continue;
                Vec3d cur = p.getPos();
                Vec3d prev = lastHorsePos.put(uid, cur);
                if (prev != null && prev.distanceTo(cur) < 15.0) {
                    double d = horseDistance.getOrDefault(uid, 0.0) + prev.distanceTo(cur);
                    horseDistance.put(uid, d);
                    int m = (int) Math.floor(d);
                    if (m < 40) {
                        p.sendMessage(Text.literal("§6🐴 Скачка на лошади: §e" + m + " / 40 м"), true);
                    } else {
                        state.horseRideDone[idx] = true;
                        state.cafeUnlocked[idx] = true;
                        state.markDirty();
                        horseDistance.remove(uid);
                        p.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.2f);
                        server.getPlayerManager().broadcast(Text.literal("§6§l🐴 [КОННАЯ СКАЧКА 40 М ВЫПОЛНЕНА!] §aМестное кафе открыто!"), false);
                        if (era != TuvaEra.HOME) completeSideQuestSlot(server, p, era, 2, "Проскакал верхом 40 метров");
                    }
                }
            } else lastHorsePos.remove(uid);
        }
    }

    // FIXED CHEF QUESTS FOR ALL 20 ERAS (Guaranteed accurate BlockPos waypoints + generous 5.0-block radius!)
    @Nullable
    public static BlockPos getCafeObjectivePos(CampaignState state, TuvaEra era) {
        return switch (era) {
            case HOME -> new BlockPos(state.homePos.getX(), state.homePos.getY(), state.homePos.getZ() + 11);
            case STONE_AGE -> new BlockPos(-26, 64, 0);
            case BRONZE_AGE -> new BlockPos(14, 64, 14);
            case SCYTHIAN -> new BlockPos(-25, 64, 0);
            case HUNNU -> new BlockPos(-10, 64, 14);
            case TURKIC_KHAGANATE -> new BlockPos(14, 64, 14);
            case POR_BAZHYN -> new BlockPos(-18, 64, 14);
            case MONGOL -> new BlockPos(9, 64, 14);
            case DZUNGAR -> new BlockPos(-16, 64, 14);
            case URYANKHAI -> new BlockPos(-24, 64, 12);
            case BELOTSARSK_1914 -> new BlockPos(-30, 65, -10);
            case TNR_1921 -> new BlockPos(0, 64, 14);
            case FRONT_1941 -> new BlockPos(8, 64, 15);
            case SOVIET_TUVA -> new BlockPos(-14, 64, -32);
            case NINETIES_KYZYL -> new BlockPos(-15, 64, -2);
            case MODERN_KYZYL -> new BlockPos(-17, 64, -26);
            case DOG_EMPIRE -> new BlockPos(0, 64, -46);
            case SHANGHAI_2099 -> new BlockPos(12, 64, 22);
            case MOON_2150 -> new BlockPos(0, 64, -42);
            case TIME_CRASH_2200 -> new BlockPos(0, 64, -42);
            case THUNDER_RIFT -> new BlockPos(0, 65, -26);
            default -> null;
        };
    }

    @Nullable
    public static BlockPos getErrandObjectivePos(TuvaEra era) {
        return switch (era) {
            case FRONT_1941 -> new BlockPos(-12, 64, 10);
            case SHANGHAI_2099 -> new BlockPos(-10, 64, 24);
            case THUNDER_RIFT -> new BlockPos(-24, 64, -6);
            default -> new BlockPos(0, 64, -18); // Default landmark for generic new-era helper errands!
        };
    }

    private static void trackPhysicalSideQuests(MinecraftServer server, CampaignState state) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            ServerWorld sw = p.getServerWorld();
            TuvaEra era = TuvaEra.fromWorld(sw);
            int idx = era.index;
            if (state.cafeQuestStage[idx] == 1) {
                BlockPos target = getCafeObjectivePos(state, era);
                if (target != null) {
                    emitQuestBeacon(sw, target, ParticleTypes.HAPPY_VILLAGER);
                    double dist = Math.hypot(p.getX() - (target.getX() + 0.5), p.getZ() - (target.getZ() + 0.5));
                    if (dist <= 5.0) completePhysicalCafeObjective(server, p, state, era);
                    else if (tickCounter % 10 == 0 && !(p.getVehicle() instanceof AbstractHorseEntity)) {
                        String arrow = directionArrow(p, target);
                        p.sendMessage(Text.literal("§e🧭 КАФЕ-КВЕСТ: §a" + arrow + " §f" + (int) Math.round(dist) + " м §7(X:" + target.getX() + " Z:" + target.getZ() + ")"), true);
                    }
                }
            }
            if (state.errandQuestStage[idx] == 1) {
                BlockPos target = getErrandObjectivePos(era);
                if (target != null) {
                    emitQuestBeacon(sw, target, ParticleTypes.END_ROD);
                    double dist = Math.hypot(p.getX() - (target.getX() + 0.5), p.getZ() - (target.getZ() + 0.5));
                    if (dist <= 5.0) completePhysicalErrandObjective(server, p, state, era);
                    else if (tickCounter % 20 == 0 && state.cafeQuestStage[idx] != 1)
                        p.sendMessage(Text.literal("§b🧭 Цель поручения жителя: §f" + (int) Math.round(dist) + " м §7(X:" + target.getX() + " Z:" + target.getZ() + ")"), true);
                }
            }
        }
    }

    private static void completePhysicalCafeObjective(MinecraftServer server, ServerPlayerEntity player, CampaignState state, TuvaEra era) {
        int idx = era.index;
        if (state.cafeQuestStage[idx] >= 2) return;
        state.cafeQuestStage[idx] = 2;
        state.cafeUnlocked[idx] = true;
        state.markDirty();
        player.getServerWorld().spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.2, player.getZ(), 20, 0.8, 0.6, 0.8, 0.05);
        player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.25f);
        server.getPlayerManager().broadcast(Text.literal("§a§l✔ [ЗАДАНИЕ КАФЕ ВЫПОЛНЕНО!] §fВернитесь к повару этой эпохи за бесплатным обедом и бронёй!"), false);
        if (era != TuvaEra.HOME) completeSideQuestSlot(server, player, era, 3, "Выполнил кулинарное задание кафе");
    }

    private static void completePhysicalErrandObjective(MinecraftServer server, ServerPlayerEntity player, CampaignState state, TuvaEra era) {
        int idx = era.index;
        if (state.errandQuestStage[idx] >= 2) return;
        state.errandQuestStage[idx] = 2;
        state.cafeUnlocked[idx] = true;
        state.markDirty();
        player.getServerWorld().spawnParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 20, 0.8, 0.6, 0.8, 0.05);
        player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.2f);
        completeSideQuestSlot(server, player, era, 2, "Выполнил поручение жителя эпохи");
    }

    public static ActionResult onPlayerInteractEntity(PlayerEntity player, World world, Hand hand, Entity entity, @Nullable EntityHitResult hit) {
        if (!world.isClient && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
            if (entity instanceof StoryNpcEntity npc) {
                npc.triggerTalkAnimation();
                DialogueManager.openDialogue(sp, npc.getDialogueId());
                return ActionResult.SUCCESS;
            }
            if (entity instanceof BipedalDogEntity dog && dog.isFriendly()) {
                DialogueManager.openDialogue(sp, "tuva_dog_leader");
                return ActionResult.SUCCESS;
            }
            if (entity instanceof AnimalEntity && !(entity instanceof AbstractHorseEntity)) {
                TuvaEra era = TuvaEra.fromWorld(world);
                if (era == TuvaEra.SCYTHIAN) {
                    unlockCafeForEra(sp.getServer(), sp, era, "Приласкал животное в скифском загоне");
                    completeSideQuestSlot(sp.getServer(), sp, era, 2, "Приласкал животное в скифском загоне");
                }
            }
        }
        return ActionResult.PASS;
    }

    public static ActionResult onPlayerInteractBlock(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
        if (!world.isClient && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
            MinecraftServer server = sp.getServer();
            if (server == null) return ActionResult.PASS;
            CampaignState state = CampaignState.get(server);
            TuvaEra era = TuvaEra.fromWorld(world);
            int idx = era.index;
            BlockPos clicked = hit.getBlockPos();
            if (era == TuvaEra.THUNDER_RIFT && world.getBlockState(clicked).isOf(Blocks.BELL)) {
                completePhysicalCafeObjective(server, sp, state, era);
                return ActionResult.PASS;
            }
            if (state.cafeQuestStage[idx] == 1) {
                BlockPos target = getCafeObjectivePos(state, era);
                if (target != null && clicked.isWithinDistance(target, 5.5)) completePhysicalCafeObjective(server, sp, state, era);
            }
            if (state.errandQuestStage[idx] == 1) {
                BlockPos target = getErrandObjectivePos(era);
                if (target != null && clicked.isWithinDistance(target, 5.5)) completePhysicalErrandObjective(server, sp, state, era);
            }
        }
        return ActionResult.PASS;
    }

    public static int getCafeQuestStage(MinecraftServer s, TuvaEra e) { return s == null ? 0 : CampaignState.get(s).cafeQuestStage[e.index]; }
    public static int getErrandQuestStage(MinecraftServer s, TuvaEra e) { return s == null ? 0 : CampaignState.get(s).errandQuestStage[e.index]; }

    public static void acceptCafeQuest(MinecraftServer server, ServerPlayerEntity player, TuvaEra era, String instruction) {
        if (server == null) return;
        CampaignState state = CampaignState.get(server);
        if (state.cafeQuestStage[era.index] >= 2) {
            player.sendMessage(Text.literal("§a✔ Задание кафе уже выполнено! Забирайте награду у повара!"), false);
            return;
        }
        state.cafeQuestStage[era.index] = 1;
        state.markDirty();
        BlockPos t = getCafeObjectivePos(state, era);
        String coords = (t != null) ? " §7(X:" + t.getX() + " Z:" + t.getZ() + ")" : "";
        server.getPlayerManager().broadcast(Text.literal("§e📜 [ЗАДАНИЕ КАФЕ ПРИНЯТО!] §f" + instruction + coords + " §a(Следуйте за зелёным лучом и стрелкой внизу экрана!)"), false);
        player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9f, 1.0f);
    }

    public static void acceptErrandQuest(MinecraftServer server, ServerPlayerEntity player, TuvaEra era, String instruction) {
        if (server == null) return;
        CampaignState state = CampaignState.get(server);
        if (state.errandQuestStage[era.index] >= 2) {
            player.sendMessage(Text.literal("§a✔ Поручение уже выполнено!"), false);
            return;
        }
        state.errandQuestStage[era.index] = 1;
        state.markDirty();
        server.getPlayerManager().broadcast(Text.literal("§b📜 [Принято поручение жителя] §f" + instruction), false);
        player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9f, 1.1f);
    }

    public static void unlockCafeForEra(MinecraftServer server, @Nullable ServerPlayerEntity player, TuvaEra era, String reason) {
        if (server == null) return;
        CampaignState state = CampaignState.get(server);
        if (!state.cafeUnlocked[era.index]) {
            state.cafeUnlocked[era.index] = true;
            state.markDirty();
            server.getPlayerManager().broadcast(Text.literal("§e🍽 [Кафе открыто!] §f" + reason + " — теперь можно забрать свой бесплатный обед!"), false);
            if (player != null) player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.2f);
        }
    }

    public static boolean isCafeUnlocked(MinecraftServer s, TuvaEra e) { return s != null && CampaignState.get(s).cafeUnlocked[e.index]; }
    public static boolean hasClaimedCafeMeal(MinecraftServer s, ServerPlayerEntity p, TuvaEra e) { return s != null && p != null && CampaignState.get(s).claimedCafeMeals.contains(p.getUuidAsString() + ":" + e.index); }
    public static boolean tryClaimCafeMeal(MinecraftServer s, ServerPlayerEntity p, TuvaEra e) {
        if (s == null || p == null) return false;
        CampaignState st = CampaignState.get(s);
        String k = p.getUuidAsString() + ":" + e.index;
        if (st.claimedCafeMeals.contains(k)) { p.sendMessage(Text.literal("§c🍽 Вы уже получили свой 1 бесплатный обед в этом кафе!"), false); return false; }
        st.claimedCafeMeals.add(k); st.markDirty(); return true;
    }
    public static boolean tryClaimArmorReward(MinecraftServer s, ServerPlayerEntity p, String rewardKey) {
        if (s == null || p == null) return false;
        CampaignState st = CampaignState.get(s);
        String k = p.getUuidAsString() + ":" + rewardKey;
        if (st.claimedArmorRewards.contains(k)) { p.sendMessage(Text.literal("§7Эту награду вы уже получили!"), false); return false; }
        st.claimedArmorRewards.add(k); st.markDirty(); return true;
    }
    public static boolean hasCompletedAtLeastOneSideQuest(MinecraftServer s, TuvaEra e) {
        if (s == null) return false;
        CampaignState st = CampaignState.get(s);
        return (e == TuvaEra.HOME) ? st.cafeUnlocked[0] : (st.sideQuestProgress[e.index] >= 1);
    }

    // Helpers
    public static void playBattleTrack(MinecraftServer server, ServerWorld world, SoundEvent track, String label) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            if (p.getWorld() == world) p.playSound(track, SoundCategory.RECORDS, 0.75f, 1.0f);
        }
    }

    private static void setupBossBar(MinecraftServer server, LivingEntity boss, String title, BossBar.Color color) {
        clearBossBar();
        activeBossUuid = boss.getUuid();
        bossBar = new ServerBossBar(Text.literal(title), color, BossBar.Style.NOTCHED_10);
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) bossBar.addPlayer(p);
    }

    private static void clearBossBar() {
        if (bossBar != null) { bossBar.clearPlayers(); bossBar = null; }
        activeBossUuid = null;
    }

    private static void emitQuestBeacon(ServerWorld sw, BlockPos pos, ParticleEffect effect) {
        for (int h = 1; h <= 12; h += 2) sw.spawnParticles(effect, pos.getX() + 0.5, pos.getY() + h, pos.getZ() + 0.5, 2, 0.35, 0.2, 0.35, 0.02);
    }

    private static void spawnPillar(ServerWorld sw, double x, double y, double z, ParticleEffect a, ParticleEffect b) {
        for (int h = 0; h < 10; h++) {
            sw.spawnParticles(a, x, y + h * 0.7, z, 6, 0.8, 0.2, 0.8, 0.04);
            sw.spawnParticles(b, x, y + h * 0.7, z, 3, 0.5, 0.2, 0.5, 0.03);
        }
    }

    private static void purgeStranniks(ServerWorld world) {
        if (world == null) return;
        Box area = new Box(-96, 40, -96, 96, 140, 96);
        for (Entity e : world.getEntitiesByClass(WanderingTraderEntity.class, area, Entity::isAlive)) e.discard();
        for (Entity e : world.getEntitiesByClass(TraderLlamaEntity.class, area, Entity::isAlive)) e.discard();
        for (Entity e : world.getEntitiesByClass(EndermanEntity.class, area, Entity::isAlive)) e.discard();
    }

    public static void syncHud(MinecraftServer server, CampaignState state, TuvaEra era) {
        String stLine = !state.battleStarted
                ? (era == TuvaEra.INTERDIMENSIONAL_VOID ? "Поговорите с Хранителем Часов!" : "Осмотрите поселение и начните у Командира")
                : ("Врагов осталось: " + activeWaveMobs.size());
        ModNetworking.syncHudToAll(server, era.index, state.currentWave, era.totalWaves, state.eraCompleted,
                state.sideQuestProgress[era.index], 5, stLine);
    }

    private static String directionArrow(ServerPlayerEntity p, BlockPos target) {
        double dx = (target.getX() + 0.5) - p.getX();
        double dz = (target.getZ() + 0.5) - p.getZ();
        double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
        double rel = ((targetYaw - p.getYaw()) % 360.0 + 540.0) % 360.0 - 180.0;
        if (Math.abs(rel) <= 35.0) return "⬆ ВПЕРЁД";
        if (rel > 35.0 && rel < 135.0) return "➡ ПРАВЕЕ";
        if (rel < -35.0 && rel > -135.0) return "⬅ ЛЕВЕЕ";
        return "⬇ РАЗВЕРНИСЬ";
    }
}

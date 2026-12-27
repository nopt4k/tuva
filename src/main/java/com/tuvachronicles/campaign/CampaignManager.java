package com.tuvachronicles.campaign;

import com.tuvachronicles.dialogue.DialogueManager;
import com.tuvachronicles.entity.BipedalDogEntity;
import com.tuvachronicles.entity.BuddhistDeityEntity;
import com.tuvachronicles.entity.HistoricalFighterEntity;
import com.tuvachronicles.entity.ModEntities;
import com.tuvachronicles.entity.StoryNpcEntity;
import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.item.TuvaMusicPlayerItem;
import com.tuvachronicles.network.ModNetworking;
import com.tuvachronicles.sound.ModSounds;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.passive.TraderLlamaEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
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
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class CampaignManager {
    private static final Set<UUID> activeWaveMobs = new HashSet<>();
    private static UUID activeBossUuid = null;
    private static ServerBossBar bossBar = null;
    private static int tickCounter = 0;
    private static int nextWaveDelay = 0;
    private static int mortarCooldown = 140;
    private static int thunderCooldown = 90;
    private static boolean deitiesSummonedThisFight = false;
    private static final Random RNG = new Random();
    private static final Map<UUID, Vec3d> lastHorsePos = new HashMap<>();
    private static final Map<UUID, Double> horseDistance = new HashMap<>();

    // =========================================================================
    // PLAYER LIFECYCLE & CO-OP SYNC
    // =========================================================================
    public static void onPlayerJoin(MinecraftServer server, ServerPlayerEntity player) {
        disableAnnoyingSpawns(server);
        CampaignState state = CampaignState.get(server);
        if (!state.starterHouseBuilt) {
            setupStarterHouse(server, player);
        }
        TuvaEra era = TuvaEra.byIndex(state.currentEraIndex);
        if (bossBar != null) bossBar.addPlayer(player);
        ModNetworking.syncHud(player, era.index, state.currentWave, era.totalWaves,
                state.eraCompleted, state.sideQuestProgress[era.index], 4, buildStatusLine(state, era));

        if (state.currentEraIndex == 0) {
            player.sendMessage(Text.literal("§6§l[Хроники Времени Тывы v7.0] §fДобро пожаловать в родную деревню! Осмотрите уютный дом, познакомьтесь с соседями, а когда будете готовы — берите §bЧасы Времени §fв сундуке!"), false);
            player.sendMessage(Text.literal("§7Команды: /tuva start • /tuva status • /tuva era <1-8> • /tuva player • /tuva ritual"), false);
        }
    }

    private static void disableAnnoyingSpawns(MinecraftServer server) {
        if (server == null) return;
        for (ServerWorld w : server.getWorlds()) {
            w.getGameRules().get(GameRules.DO_TRADER_SPAWNING).set(false, server);
            w.getGameRules().get(GameRules.DO_PATROL_SPAWNING).set(false, server);
        }
    }

    public static void onPlayerRespawn(MinecraftServer server, ServerPlayerEntity player) {
        if (server == null) return;
        CampaignState state = CampaignState.get(server);
        TuvaEra era = TuvaEra.byIndex(state.currentEraIndex);
        if (era != TuvaEra.HOME) {
            ServerWorld target = server.getWorld(era.dimensionKey);
            if (target != null) {
                player.teleport(target, 0.5, 65.0, -4.5, 0f, 0f);
                player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 1));
                player.sendMessage(Text.literal("§b[Кооператив] §fВы возвращены в поселение эпохи: §e" + era.title), false);
            }
        }
    }

    public static void setupStarterHouse(MinecraftServer server, ServerPlayerEntity anchorPlayer) {
        disableAnnoyingSpawns(server);
        ServerWorld overworld = server.getOverworld();
        CampaignState state = CampaignState.get(server);
        BlockPos spawn = overworld.getSpawnPos();
        int topY = overworld.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ());
        if (topY < 60) topY = 65;
        BlockPos home = ArenaBuilder.buildStarterHouse(overworld, new BlockPos(spawn.getX(), topY, spawn.getZ()));
        state.homePos = home;
        state.starterHouseBuilt = true;
        state.markDirty();

        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.teleport(overworld, home.getX() + 0.5, home.getY() + 0.2, home.getZ() + 0.5, 180f, 0f);
        }
        server.getPlayerManager().broadcast(
                Text.literal("§6§l[СТАРТ] §fВы проснулись в уютном доме тувинской деревни. В сундуке лежат §bЧасы Времени §fи §dПлеер «Кызыл-Бит»§f — а на улице вас ждут соседи и загон с животными!"),
                false
        );
    }

    // =========================================================================
    // TIME WATCH ACTIVATION (SYNCHRONIZED 3-PLAYER JUMP!)
    // =========================================================================
    public static void onTimeWatchActivated(MinecraftServer server, ServerPlayerEntity activator) {
        if (server == null) return;
        CampaignState state = CampaignState.get(server);
        TuvaEra current = TuvaEra.byIndex(state.currentEraIndex);

        if (current == TuvaEra.HOME) {
            jumpAllPlayersToEra(server, TuvaEra.SCYTHIAN);
            return;
        }

        if (!state.eraCompleted) {
            activator.sendMessage(Text.literal("§c⏳ Часы ещё не заряжены для прыжка в следующую эпоху!").formatted(Formatting.RED), false);
            if (!state.battleStarted) {
                activator.sendMessage(Text.literal("§eПодсказка: §fОсмотрите поселение, возьмите оружие и подойдите к §cВоенному/Командиру§f, чтобы начать оборону!"), false);
            } else {
                activator.sendMessage(Text.literal("§eОсновной квест: §f" + current.mainObjective), false);
            }
            activator.sendMessage(Text.literal("§bВолны: §f" + state.currentWave + "/" + current.totalWaves
                    + " • §aДоп. квесты: §f" + state.sideQuestProgress[current.index] + "/4"), false);
            return;
        }

        if (current == TuvaEra.THUNDER_RIFT) {
            returnHomeFinale(server);
        } else {
            jumpAllPlayersToEra(server, current.next());
        }
    }

    public static void jumpAllPlayersToEra(MinecraftServer server, TuvaEra targetEra) {
        disableAnnoyingSpawns(server);
        CampaignState state = CampaignState.get(server);
        clearActiveCombat(server);
        deitiesSummonedThisFight = false;
        TuvaMusicPlayerItem.stopAllPlayerTracks(server);

        if (targetEra == TuvaEra.HOME) {
            returnHomeFinale(server);
            return;
        }

        ServerWorld targetWorld = server.getWorld(targetEra.dimensionKey);
        if (targetWorld == null) {
            server.getPlayerManager().broadcast(Text.literal("§cОшибка загрузки измерения: " + targetEra.id), false);
            return;
        }

        // Build full Tuvan landscape, settlement, animal pen & unique ritual shrine once!
        if (!state.builtArenas.contains(targetEra.index)) {
            ArenaBuilder.buildEraArena(targetWorld, targetEra);
            state.builtArenas.add(targetEra.index);
        }

        state.currentEraIndex = targetEra.index;
        state.currentWave = 0;
        state.battleStarted = false; // PLAYERS EXPLORE PEACEFULLY FIRST!
        state.eraCompleted = false;
        state.shanghaiEnteredBuilding = false;
        state.markDirty();

        if (targetEra == TuvaEra.FRONT_1941 || targetEra == TuvaEra.THUNDER_RIFT) {
            targetWorld.setWeather(0, 120000, true, true);
        } else {
            targetWorld.setWeather(120000, 0, false, false);
        }

        List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
        for (int i = 0; i < players.size(); i++) {
            ServerPlayerEntity p = players.get(i);
            double offsetX = (i - (players.size() - 1) / 2.0) * 2.0;
            p.teleport(targetWorld, offsetX + 0.5, 65.0, -4.5, 0f, 0f);
            p.setHealth(p.getMaxHealth());
            sendTitle(p, targetEra.title, targetEra.subtitle);
        }

        ModNetworking.sendFxToAll(server, ModNetworking.FX_TIME_JUMP, 1.0f, 32);
        ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 1.0f, 20);
        targetWorld.playSound(null, 0, 65, -4, SoundEvents.BLOCK_PORTAL_TRAVEL, SoundCategory.MASTER, 1.0f, 1.15f);

        announceEraIntro(server, targetEra);
        nextWaveDelay = 0; // Do NOT auto-start waves — wait for players to talk to the Commander!
        syncHud(server, state, targetEra);
    }

    /**
     * Triggered when players talk to the era's Military Commander and click "Start Defense"!
     */
    public static void startEraBattle(MinecraftServer server, ServerPlayerEntity starter) {
        if (server == null) return;
        CampaignState state = CampaignState.get(server);
        TuvaEra era = TuvaEra.byIndex(state.currentEraIndex);
        if (era == TuvaEra.HOME) return;
        if (state.eraCompleted) {
            starter.sendMessage(Text.literal("§aЭта эпоха уже защищена! Нажмите ПКМ на Часы Времени."), false);
            return;
        }
        if (state.battleStarted) {
            starter.sendMessage(Text.literal("§eОборона поселения уже идёт!"), true);
            return;
        }

        state.battleStarted = true;
        if (era == TuvaEra.SHANGHAI_2099) state.shanghaiEnteredBuilding = true;
        state.markDirty();

        ServerWorld world = server.getWorld(era.dimensionKey);
        if (world != null) {
            world.playSound(null, starter.getX(), starter.getY(), starter.getZ(),
                    SoundEvents.BLOCK_BELL_USE, SoundCategory.MASTER, 2.0f, 0.85f);
        }

        server.getPlayerManager().broadcast(Text.literal("§c§l🔔 ТРЕВОГА! §f" + starter.getName().getString()
                + " поднял оборону поселения! Враги приближаются с дороги через 4 секунды..."), false);
        nextWaveDelay = 80; // 4 seconds to take positions!
        syncHud(server, state, era);
    }

    private static void announceEraIntro(MinecraftServer server, TuvaEra era) {
        server.getPlayerManager().broadcast(Text.literal("§8§m--------------------------------------------"), false);
        server.getPlayerManager().broadcast(Text.literal("§6§l" + era.title), false);
        server.getPlayerManager().broadcast(Text.literal("§a🌿 Мирное время: §fОсмотрите поселение, природу, загон с животными и поговорите с жителями!"), false);
        server.getPlayerManager().broadcast(Text.literal("§e⚔ Когда будете готовы: §fВозьмите оружие этой эпохи и начните оборону у §cВоенного/Командира§f!"), false);
        server.getPlayerManager().broadcast(Text.literal("§b📜 4 Доп. квеста: §f" + era.sideObjective), false);
        server.getPlayerManager().broadcast(Text.literal("§d🥁 Уникальный ритуал: §f" + era.ritualName), false);
        server.getPlayerManager().broadcast(Text.literal("§8§m--------------------------------------------"), false);
    }

    // =========================================================================
    // SERVER TICK: CLEAN STRANNIKS, ANTI-STUCK, GRADUAL WAVES, HAZARDS & BOSSBAR
    // =========================================================================
    public static void onServerTick(MinecraftServer server) {
        tickCounter++;
        CampaignState state = CampaignState.get(server);
        TuvaEra era = TuvaEra.byIndex(state.currentEraIndex);
        if (tickCounter % 10 == 0) {
            trackHorsebackRidingQuest(server, state);
            trackPhysicalSideQuests(server, state);
        }
        if (era == TuvaEra.HOME) {
            if (tickCounter % 80 == 0) purgeStranniks(server.getOverworld());
            return;
        }

        ServerWorld world = server.getWorld(era.dimensionKey);
        if (world == null) return;

        // 0. Automatically remove Wandering Traders ("Странники"), Trader Llamas & Endermen!
        if (tickCounter % 40 == 0) {
            purgeStranniks(world);
        }

        // 1. Update BossBar HP
        if (bossBar != null && activeBossUuid != null) {
            Entity boss = world.getEntity(activeBossUuid);
            if (boss instanceof LivingEntity living && living.isAlive()) {
                bossBar.setPercent(Math.max(0f, Math.min(1f, living.getHealth() / living.getMaxHealth())));
            }
        }

        // 2. SHANGHAI-2099: Entering the Mega-Building ALSO triggers the assault if not started yet!
        if (era == TuvaEra.SHANGHAI_2099 && !state.battleStarted && !state.eraCompleted) {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                if (p.getWorld() == world && p.getZ() >= 29.0) {
                    state.shanghaiEnteredBuilding = true;
                    state.battleStarted = true;
                    state.markDirty();
                    ModNetworking.sendFxToAll(server, ModNetworking.FX_CYBER_GLITCH, 1.0f, 45);
                    ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 1.0f, 20);
                    server.getPlayerManager().broadcast(
                            Text.literal("§d§l[ТРЕВОГА МЕГА-ЗДАНИЯ] §cКибернетические двуногие собаки заметили вас! Их визоры вспыхнули красным!"),
                            false
                    );
                    world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_WOLF_HOWL, SoundCategory.HOSTILE, 2.0f, 0.6f);
                    nextWaveDelay = 30;
                    syncHud(server, state, era);
                    break;
                }
            }
        }

        // 3. Era IV (1941): Mortar Artillery ONLY while battle is active!
        if (era == TuvaEra.FRONT_1941 && state.battleStarted && !state.eraCompleted && state.currentWave > 0) {
            if (--mortarCooldown <= 0) {
                mortarCooldown = 140 + RNG.nextInt(80);
                List<ServerPlayerEntity> inEra = world.getPlayers();
                if (!inEra.isEmpty()) {
                    ServerPlayerEntity targetP = inEra.get(RNG.nextInt(inEra.size()));
                    double mx = targetP.getX() + (RNG.nextDouble() - 0.5) * 14.0;
                    double mz = targetP.getZ() + (RNG.nextDouble() - 0.5) * 14.0;
                    world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, mx, 65.5, mz, 2, 0.5, 0.5, 0.5, 0.1);
                    world.createExplosion(null, mx, 65.0, mz, 2.0f, World.ExplosionSourceType.NONE);
                    ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 1.1f, 15);
                    targetP.sendMessage(Text.literal("§c💥 Миномётный прилёт! Держитесь укрытий!"), true);
                }
            }
        }

        // 4. Era VIII (Thunder Rift): Dramatic ambient storm lightning in the outer crater
        if (era == TuvaEra.THUNDER_RIFT && !state.eraCompleted) {
            if (--thunderCooldown <= 0) {
                thunderCooldown = 85 + RNG.nextInt(70);
                double lx = (RNG.nextDouble() - 0.5) * 52.0;
                double lz = 50.0 + (RNG.nextDouble() - 0.5) * 44.0;
                LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
                if (bolt != null) {
                    bolt.refreshPositionAfterTeleport(lx, 64.0, lz);
                    bolt.setCosmetic(true);
                    world.spawnEntity(bolt);
                }
                if (state.battleStarted) {
                    ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 0.45f, 10);
                }
            }
        }

        // 5. Wave Spawn Timer
        if (state.battleStarted && !state.eraCompleted && nextWaveDelay > 0) {
            nextWaveDelay--;
            if (nextWaveDelay == 0) {
                spawnNextWave(server, world, state, era);
            }
        }

        // 6. Safety cleanup & ANTI-STUCK rescue so mobs NEVER get stuck inside stones/walls!
        if (tickCounter % 40 == 0 && state.battleStarted && !state.eraCompleted && state.currentWave > 0 && nextWaveDelay == 0) {
            Iterator<UUID> it = activeWaveMobs.iterator();
            while (it.hasNext()) {
                Entity e = world.getEntity(it.next());
                if (e == null || !e.isAlive()) {
                    it.remove();
                    continue;
                }
                // Anti-stuck: if mob is inside solid blocks or wandered off behind mountains, move cleanly onto the open road!
                if (e.isInsideWall() || e.getY() < 62.0 || Math.abs(e.getX()) > 56.0) {
                    double safeZ = (era == TuvaEra.SHANGHAI_2099) ? 44.0 : (era.index >= 5 ? 42.0 : 26.0);
                    double safeY = findSafeSurfaceY(world, 0, (int) safeZ);
                    e.refreshPositionAndAngles((RNG.nextDouble() - 0.5) * 6.0, safeY, safeZ, 180f, 0f);
                }
            }
            if (activeWaveMobs.isEmpty()) {
                onWaveCleared(server, state, era);
            } else {
                syncHud(server, state, era);
            }
        }
    }

    private static void purgeStranniks(ServerWorld world) {
        if (world == null) return;
        Box area = new Box(-96, 40, -96, 96, 140, 96);
        for (Entity e : world.getEntitiesByClass(WanderingTraderEntity.class, area, Entity::isAlive)) e.discard();
        for (Entity e : world.getEntitiesByClass(TraderLlamaEntity.class, area, Entity::isAlive)) e.discard();
        for (Entity e : world.getEntitiesByClass(EndermanEntity.class, area, Entity::isAlive)) e.discard();
    }

    // =========================================================================
    // STUCK-PROOF GRADUAL WAVE, MINI-BOSS & MAIN BOSS SPAWNER!
    // =========================================================================
    private static double findSafeSurfaceY(ServerWorld world, int x, int z) {
        for (int y = 64; y <= 78; y++) {
            BlockPos p = new BlockPos(x, y, z);
            if (!world.getBlockState(p.down()).isAir()
                    && world.getBlockState(p).isAir()
                    && world.getBlockState(p.up()).isAir()) {
                return y + 0.1;
            }
        }
        return 65.1;
    }

    private static void spawnNextWave(MinecraftServer server, ServerWorld world, CampaignState state, TuvaEra era) {
        state.currentWave++;
        state.markDirty();
        activeWaveMobs.clear();
        clearBossBar();

        int wave = state.currentWave;
        if (wave == 1) startEraBattleMusic(server, world, era);
        int playerScale = Math.max(1, server.getPlayerManager().getPlayerList().size());
        boolean isMiniBossWave = (era.totalWaves >= 3 && wave == era.totalWaves - 1);
        boolean isBossWave = (wave >= era.totalWaves);

        int baseCount = 4 + wave * 2 + (playerScale - 1) * 2;
        if (era == TuvaEra.THUNDER_RIFT && isBossWave) baseCount = 2;

        server.getPlayerManager().broadcast(
                Text.literal("§e⚔ [ВОЛНА " + wave + "/" + era.totalWaves + "] §f"
                        + (isBossWave ? "§c§lВЫХОДИТ ГЛАВНЫЙ БОСС ЭПОХИ!" : (isMiniBossWave ? "§6ПОЯВЛЯЕТСЯ МИНИ-БОСС!" : "Враги наступают на поселение по открытой дороге!"))),
                false
        );

        // Open, guaranteed-clear approach corridor coordinates for EVERY era (ZERO stones or walls!)
        double minZ = switch (era) {
            case SHANGHAI_2099 -> 38.0;
            case THUNDER_RIFT -> 34.0;
            case MODERN_KYZYL, DOG_EMPIRE -> 36.0;
            default -> 25.0;
        };
        double maxZ = switch (era) {
            case SHANGHAI_2099 -> 66.0;
            case THUNDER_RIFT -> 62.0;
            case MODERN_KYZYL, DOG_EMPIRE -> 54.0;
            default -> 39.0;
        };
        double spreadX = (era == TuvaEra.SHANGHAI_2099 || era == TuvaEra.THUNDER_RIFT) ? 16.0 : (era.index >= 5 ? 11.0 : 9.0);

        for (int i = 0; i < baseCount; i++) {
            double sx = ((i / (double) Math.max(1, baseCount - 1)) - 0.5) * 2.0 * spreadX + (RNG.nextDouble() - 0.5) * 2.0;
            double sz = minZ + RNG.nextDouble() * (maxZ - minZ);
            double sy = findSafeSurfaceY(world, (int) Math.round(sx), (int) Math.round(sz));
            LivingEntity mob = spawnTacticalEraUnit(world, era, i, sx, sy, sz);
            if (mob != null) {
                activeWaveMobs.add(mob.getUuid());
            }
        }

        double bossZ = switch (era) {
            case SHANGHAI_2099 -> 60.0;
            case THUNDER_RIFT -> 52.0;
            case MODERN_KYZYL, DOG_EMPIRE -> 48.0;
            default -> 35.0;
        };
        if (isMiniBossWave) {
            spawnBoss(server, world, era, false, playerScale, bossZ);
        } else if (isBossWave) {
            spawnBoss(server, world, era, true, playerScale, bossZ);
        }

        syncHud(server, state, era);
    }

    private static LivingEntity createEraMob(ServerWorld world, TuvaEra era, boolean ranged) {
        return switch (era) {
            case SCYTHIAN -> {
                HistoricalFighterEntity f = ModEntities.HISTORICAL_FIGHTER.create(world);
                if (f != null) {
                    f.configure(0, ranged, 34, 5.5, 0.29);
                    f.setCustomName(Text.literal(ranged ? "§6Скифский Лучник" : "§6Кочевник-Грабитель"));
                }
                yield f;
            }
            case MONGOL -> {
                HistoricalFighterEntity f = ModEntities.HISTORICAL_FIGHTER.create(world);
                if (f != null) {
                    f.configure(1, ranged, 42, 6.5, 0.31);
                    f.setCustomName(Text.literal(ranged ? "§bСтепной Конный Лучник" : "§bВоин Каганата"));
                }
                yield f;
            }
            case BELOTSARSK_1914 -> {
                HistoricalFighterEntity f = ModEntities.HISTORICAL_FIGHTER.create(world);
                if (f != null) {
                    f.configure(2, ranged, 46, 7.0, 0.30);
                    f.setCustomName(Text.literal(ranged ? "§eТаёжный Стрелок 1914" : "§eБандит с Заставы"));
                }
                yield f;
            }
            case FRONT_1941 -> {
                HistoricalFighterEntity f = ModEntities.HISTORICAL_FIGHTER.create(world);
                if (f != null) {
                    f.configure(3, true, 54, 7.5, 0.29);
                    f.setCustomName(Text.literal("§7Вражеский Пехотинец 1941"));
                }
                yield f;
            }
            case MODERN_KYZYL -> {
                HistoricalFighterEntity f = ModEntities.HISTORICAL_FIGHTER.create(world);
                if (f != null) {
                    f.configure(4, true, 50, 7.5, 0.32);
                    f.setCustomName(Text.literal("§dДрон-Разведчик Будущего"));
                }
                yield f;
            }
            case DOG_EMPIRE -> {
                BipedalDogEntity d = ModEntities.BIPEDAL_DOG.create(world);
                if (d != null) {
                    d.configure(BipedalDogEntity.VAR_IMPERIAL_GUARD, 1.15f, 65, 8.5, 0.31);
                    d.setCustomName(Text.literal("§6Имперский Пёс-Гвардеец Тывы"));
                }
                yield d;
            }
            case SHANGHAI_2099 -> {
                BipedalDogEntity d = ModEntities.BIPEDAL_DOG.create(world);
                if (d != null) {
                    d.configure(BipedalDogEntity.VAR_CYBER_DOG, 1.2f, 75, 9.5, 0.33);
                    d.setCustomName(Text.literal("§dКибер-Пёс Шанхая"));
                }
                yield d;
            }
            case THUNDER_RIFT -> {
                BipedalDogEntity d = ModEntities.BIPEDAL_DOG.create(world);
                if (d != null) {
                    d.configure(BipedalDogEntity.VAR_CYBER_DOG, 1.25f, 80, 10.0, 0.33);
                    d.setCustomName(Text.literal("§cГрозовой Кибер-Пёс"));
                }
                yield d;
            }
            default -> null;
        };
    }

    private static void spawnBoss(MinecraftServer server, ServerWorld world, TuvaEra era,
                                  boolean mainBoss, int playerScale, double bossZ) {
        double hpMult = 1.0 + (playerScale - 1) * 0.45;
        LivingEntity bossEntity = null;
        String bossTitle = "";
        BossBar.Color barColor = mainBoss ? BossBar.Color.RED : BossBar.Color.YELLOW;

        if (era == TuvaEra.DOG_EMPIRE) {
            BipedalDogEntity d = ModEntities.BIPEDAL_DOG.create(world);
            if (d != null) {
                bossTitle = mainBoss ? "§6§l👑 ИМПЕРАТОР-ПЁС «АЛАБАЙ ВЕЛИКИЙ»" : "§e★ Генерал-Пёс «Барсик I»";
                d.configure(BipedalDogEntity.VAR_IMPERIAL_BOSS, mainBoss ? 1.85f : 1.45f,
                        (mainBoss ? 320 : 180) * hpMult, mainBoss ? 12.0 : 9.0, 0.32);
                bossEntity = d;
                barColor = BossBar.Color.YELLOW;
            }
        } else if (era == TuvaEra.SHANGHAI_2099) {
            BipedalDogEntity d = ModEntities.BIPEDAL_DOG.create(world);
            if (d != null) {
                bossTitle = mainBoss ? "§d§l⚡ АЛЬФА-КИБЕРПЁС «РЕКС-9000»" : "§b★ Кибер-Гончая V2";
                d.configure(BipedalDogEntity.VAR_CYBER_BOSS, mainBoss ? 1.95f : 1.45f,
                        (mainBoss ? 380 : 210) * hpMult, mainBoss ? 13.0 : 10.0, 0.34);
                bossEntity = d;
                barColor = BossBar.Color.PURPLE;
            }
        } else if (era == TuvaEra.THUNDER_RIFT) {
            BipedalDogEntity d = ModEntities.BIPEDAL_DOG.create(world);
            if (d != null) {
                bossTitle = mainBoss
                        ? "§4§l⚡ МЕГА-СОБАКА-УНИЧТОЖИТЕЛЬ РАЗЛОМА ГРОМА ⚡"
                        : "§c★ Грозовой Страж Разлома";
                d.configure(mainBoss ? BipedalDogEntity.VAR_TITAN_DOG : BipedalDogEntity.VAR_CYBER_BOSS,
                        mainBoss ? 4.8f : 1.7f,
                        (mainBoss ? 1150 : 260) * hpMult, mainBoss ? 16.0 : 11.0, mainBoss ? 0.29 : 0.33);
                bossEntity = d;
                barColor = BossBar.Color.RED;
                if (mainBoss && !deitiesSummonedThisFight) {
                    summonBuddhistDeitiesFromHeaven(server, world);
                }
            }
        } else {
            HistoricalFighterEntity f = ModEntities.HISTORICAL_FIGHTER.create(world);
            if (f != null) {
                int v = switch (era) {
                    case SCYTHIAN -> 0;
                    case MONGOL -> 1;
                    case BELOTSARSK_1914 -> 2;
                    case FRONT_1941 -> 3;
                    default -> 4;
                };
                bossTitle = switch (era) {
                    case SCYTHIAN -> mainBoss ? "§6§lСТЕПНОЙ ВОЖДЬ АРЖААНА" : "§e★ Дозорный Всадник";
                    case MONGOL -> mainBoss ? "§b§lХАНСКИЙ ПОЛКОВОДЕЦ" : "§e★ Тысячник Орды";
                    case BELOTSARSK_1914 -> mainBoss ? "§c§lГЛАВАРЬ ТАЁЖНОЙ ШАЙКИ" : "§e★ Атаман Заставы";
                    case FRONT_1941 -> mainBoss ? "§4§lБРОНИРОВАННЫЙ КОМАНДИР 1941" : "§e★ Пулемётный Расчёт";
                    default -> "§d§lРАЗВЕД-ДРОН «ШАНХАЙ-01»";
                };
                f.configure(v, v >= 2, (mainBoss ? 250 : 140) * hpMult, mainBoss ? 10.5 : 8.0, 0.31);
                bossEntity = f;
            }
        }

        if (bossEntity != null) {
            double safeY = findSafeSurfaceY(world, 0, (int) Math.round(bossZ));
            bossEntity.setCustomName(Text.literal(bossTitle));
            bossEntity.setCustomNameVisible(true);
            bossEntity.refreshPositionAndAngles(0.5, safeY, bossZ, 180f, 0f);
            world.spawnEntity(bossEntity);
            activeWaveMobs.add(bossEntity.getUuid());
            activeBossUuid = bossEntity.getUuid();

            bossBar = new ServerBossBar(Text.literal(bossTitle), barColor, BossBar.Style.NOTCHED_10);
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                bossBar.addPlayer(p);
            }
        }
    }

    // =========================================================================
    // COMBAT DEATH, 3 VARIED SIDE QUESTS & ENTITY INTERACTIONS
    // =========================================================================
    public static void onEntityDeath(LivingEntity entity, DamageSource source) {
        MinecraftServer server = entity.getServer();
        if (server == null) return;
        UUID id = entity.getUuid();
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
                    Text.literal("§a✔ Волна " + state.currentWave + " отбита! §7Следующая волна подойдёт через 8 секунд — успейте перевести дух и выпить чаю/напитков!"),
                    false
            );
            nextWaveDelay = 160; // Gradual 8-second breather!
        } else {
            state.eraCompleted = true;
            state.markDirty();
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                p.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.MASTER, 1.0f, 1.0f);
                p.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                if (era == TuvaEra.THUNDER_RIFT) {
                    sendTitle(p, "§a§lУНИЧТОЖИТЕЛЬ ПОВЕРЖЕН!", "§eНажмите ПКМ на Часы Времени, чтобы вернуться ДОМОЙ!");
                } else {
                    sendTitle(p, "§a§lПОСЕЛЕНИЕ СПАСЕНО!", "§bЧасы Времени заряжены! Доделайте квесты или прыгайте дальше!");
                }
            }
            server.getPlayerManager().broadcast(
                    Text.literal("§a§l★ ПОСЕЛЕНИЕ ЗАЩИЩЕНО! §fМожете спокойно доделать доп. квесты, провести ритуал или нажать ПКМ на §bЧасы Времени§f!"),
                    false
            );
        }
        syncHud(server, state, era);
    }

    /**
     * Completes one of the 3 diverse side quests per era:
     * slot 0 = Relic Found, slot 1 = Era's Unique Ritual, slot 2 = Live Villager/Animal/Dog Errand!
     */
    public static boolean completeSideQuestSlot(MinecraftServer server, ServerPlayerEntity player,
                                                TuvaEra era, int slot, String label) {
        if (server == null || era == TuvaEra.HOME) return false;
        CampaignState state = CampaignState.get(server);
        int idx = era.index;
        boolean already = switch (slot) {
            case 0 -> state.relicQuestDone[idx];
            case 1 -> state.ritualQuestDone[idx];
            case 2 -> state.errandQuestDone[idx];
            default -> state.cafeQuestDone[idx];
        };
        if (already) return false;

        if (slot == 0) state.relicQuestDone[idx] = true;
        else if (slot == 1) state.ritualQuestDone[idx] = true;
        else if (slot == 2) state.errandQuestDone[idx] = true;
        else state.cafeQuestDone[idx] = true;

        int total = (state.relicQuestDone[idx] ? 1 : 0)
                + (state.ritualQuestDone[idx] ? 1 : 0)
                + (state.errandQuestDone[idx] ? 1 : 0)
                + (state.cafeQuestDone[idx] ? 1 : 0);
        state.sideQuestProgress[idx] = total;
        state.markDirty();

        server.getPlayerManager().broadcast(
                Text.literal("§b[Доп. квест " + total + "/4] §f" + player.getName().getString() + " выполнил: §e" + label + "!"),
                false
        );
        player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.25f);

        if (total >= 4 && !state.sideQuestRewarded[idx]) {
            state.sideQuestRewarded[idx] = true;
            state.markDirty();
            server.getPlayerManager().broadcast(
                    Text.literal("§a§l★ ВСЕ 4 ДОП. КВЕСТА ЭПОХИ ВЫПОЛНЕНЫ! §eВся команда получает награду эпохи и золотые яблоки!"),
                    false
            );
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                p.giveItemStack(new ItemStack(Items.GOLDEN_APPLE, 2));
                p.giveItemStack(new ItemStack(ModItems.TUVA_BOORZAK, 4));
                p.giveItemStack(new ItemStack(ModItems.MINUSINSK_LEMONADE, 2));
                p.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.2f);
            }
        }
        syncHud(server, state, TuvaEra.byIndex(state.currentEraIndex));
        return true;
    }

    public static boolean submitSideQuestRelic(MinecraftServer server, ServerPlayerEntity player, TuvaEra era) {
        boolean ok = completeSideQuestSlot(server, player, era, 0, "Найдена реликвия эпохи");
        if (!ok) {
            player.sendMessage(Text.literal("§7Реликвия этой эпохи уже зачтена! Выполните Уникальный Ритуал и Поручение жителей."), true);
        }
        return ok;
    }

    public static ActionResult onPlayerInteractEntity(PlayerEntity player, World world, Hand hand,
                                                      Entity entity, @Nullable EntityHitResult hitResult) {
        if (!world.isClient && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
            if (sp.getStackInHand(hand).isOf(ModItems.BEAR_PAW) && entity instanceof BipedalDogEntity) {
                return ActionResult.PASS; // BearPawItem handles petting + completes Era V/VI dog errand!
            }
            if (entity instanceof StoryNpcEntity npc) {
                npc.triggerTalkAnimation();
                DialogueManager.openDialogue(sp, npc.getDialogueId());
                world.playSound(null, npc.getX(), npc.getY(), npc.getZ(),
                        SoundEvents.ENTITY_VILLAGER_AMBIENT, SoundCategory.NEUTRAL, 0.9f, 1.0f);
                return ActionResult.SUCCESS;
            }
            if (entity instanceof BipedalDogEntity dog && dog.isFriendly()) {
                DialogueManager.openDialogue(sp, "tuva_dog_leader");
                world.playSound(null, dog.getX(), dog.getY(), dog.getZ(),
                        SoundEvents.ENTITY_WOLF_AMBIENT, SoundCategory.NEUTRAL, 1.0f, 1.15f);
                return ActionResult.SUCCESS;
            }
            // Era I Live Errand: Pet/check animals in the Scythian corral!
            if (entity instanceof AnimalEntity && TuvaEra.fromWorld(world) == TuvaEra.SCYTHIAN) {
                if (world instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.HEART, entity.getX(), entity.getBodyY(0.9), entity.getZ(), 6, 0.4, 0.4, 0.4, 0.05);
                }
                unlockCafeForEra(sp.getServer(), sp, TuvaEra.SCYTHIAN, "Приласкал животных в скифском загоне");
                if (completeSideQuestSlot(sp.getServer(), sp, TuvaEra.SCYTHIAN, 2, "Проверил и приласкал животных в скифском загоне")) {
                    sp.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                }
            }
        }
        return ActionResult.PASS;
    }

    // =========================================================================
    // FINALE: RETURN HOME AFTER DEFEATING MEGA-DESTROYER DOG!
    // =========================================================================
    public static void returnHomeFinale(MinecraftServer server) {
        CampaignState state = CampaignState.get(server);
        clearActiveCombat(server);
        deitiesSummonedThisFight = false;
        TuvaMusicPlayerItem.stopAllPlayerTracks(server);
        ServerWorld overworld = server.getOverworld();

        state.currentEraIndex = 0;
        state.currentWave = 0;
        state.battleStarted = false;
        state.eraCompleted = false;
        state.campaignFinished = true;
        state.markDirty();

        BlockPos home = state.homePos;
        ModNetworking.sendFxToAll(server, ModNetworking.FX_VICTORY_WHITE, 1.0f, 60);
        playBattleTrack(server, overworld, ModSounds.MUSIC_CHUREEM_TYP_AAR, "Ишкин Оглу — Чүрээм тып аар (Финал)");

        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.teleport(overworld, home.getX() + 0.5, home.getY() + 0.5, home.getZ() + 0.5, 180f, 0f);
            p.setHealth(p.getMaxHealth());
            p.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.MASTER, 1.2f, 1.0f);
            p.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 3));
            sendTitle(p, "§6§lВЫ ВЕРНУЛИСЬ В РОДНУЮ ДЕРЕВНЮ!", "§aХроники Времени Тывы пройдены всей командой!");
        }
        server.getPlayerManager().broadcast(
                Text.literal("§6§l✦ ПОЗДРАВЛЯЕМ! §fГроза стихла — вы защитили все 8 поселений Тывы, провели 8 ритуалов и вернулись домой!"),
                false
        );
        syncHud(server, state, TuvaEra.HOME);
    }

    // =========================================================================
    // 8 COMPLETELY UNIQUE ERA RITUALS!
    // =========================================================================
    public static void performShamanicRitual(MinecraftServer server, ServerPlayerEntity caster) {
        if (server == null || caster == null) return;
        ServerWorld sw = caster.getServerWorld();
        TuvaEra era = TuvaEra.fromWorld(sw);

        sw.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                ModSounds.SFX_SHAMAN_DRUM, SoundCategory.PLAYERS, 1.5f, 0.95f);

        switch (era) {
            case SCYTHIAN -> {
                // ERA I: Ритуал Золотого Оленя (Golden Flame Spiral + Strength/FireRes/Speed + bonus Gold!)
                spawnPillar(sw, caster.getX(), caster.getY(), caster.getZ(), ParticleTypes.FLAME, ParticleTypes.END_ROD);
                buffAll(server, new StatusEffectInstance(StatusEffects.STRENGTH, 700, 1),
                        new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 800, 0),
                        new StatusEffectInstance(StatusEffects.SPEED, 600, 0));
                caster.giveItemStack(new ItemStack(Items.GOLDEN_APPLE, 1));
                server.getPlayerManager().broadcast(Text.literal("§6§l☀ [РИТУАЛ ЗОЛОТОГО ОЛЕНЯ] §fСолнце Кургана Аржаан даровало команде Силу II, Скорость и Золотое яблоко!"), false);
            }
            case MONGOL -> {
                // ERA II: Великий Ритуал Оваа — призыв 2 верных Духов-Волков + Хөөмей!
                sw.playSound(null, caster.getX(), caster.getY(), caster.getZ(), ModSounds.SFX_KHOOMEI_CHANT, SoundCategory.PLAYERS, 1.5f, 1.0f);
                spawnPillar(sw, caster.getX(), caster.getY(), caster.getZ(), ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.SOUL);
                for (int i = 0; i < 2; i++) {
                    WolfEntity spiritWolf = EntityType.WOLF.create(sw);
                    if (spiritWolf != null) {
                        spiritWolf.setOwner(caster);
                        spiritWolf.setCustomName(Text.literal("§bДух-Волк Предков Тывы"));
                        spiritWolf.setCustomNameVisible(true);
                        spiritWolf.setHealth(spiritWolf.getMaxHealth());
                        spiritWolf.refreshPositionAndAngles(caster.getX() + (i == 0 ? -2.0 : 2.0), caster.getY(), caster.getZ(), 0f, 0f);
                        sw.spawnEntity(spiritWolf);
                    }
                }
                buffAll(server, new StatusEffectInstance(StatusEffects.REGENERATION, 500, 1),
                        new StatusEffectInstance(StatusEffects.STRENGTH, 600, 1));
                server.getPlayerManager().broadcast(Text.literal("§d§l🥁 [РИТУАЛ ОВАА] §fИз синего пламени вышли 2 верных Духа-Волка на помощь вашей команде!"), false);
            }
            case BELOTSARSK_1914 -> {
                // ERA III: Обряд Артыш у реки Енисей (Juniper smoke + Resistance II + Luck + Tea/Kvass!)
                sw.playSound(null, caster.getX(), caster.getY(), caster.getZ(), ModSounds.SFX_RITUAL_BELL, SoundCategory.PLAYERS, 1.4f, 1.1f);
                spawnPillar(sw, caster.getX(), caster.getY(), caster.getZ(), ParticleTypes.CAMPFIRE_COSY_SMOKE, ParticleTypes.HAPPY_VILLAGER);
                buffAll(server, new StatusEffectInstance(StatusEffects.RESISTANCE, 800, 1),
                        new StatusEffectInstance(StatusEffects.LUCK, 1200, 1));
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                    p.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 2));
                }
                server.getPlayerManager().broadcast(Text.literal("§e§l🌿 [ОБРЯД «АРТЫШ» У ЕНИСЕЯ] §fДым степного можжевельника очистил дорогу! Команда получила Защиту II и Минусинский Квас!"), false);
            }
            case FRONT_1941 -> {
                // ERA IV: Ритуал Огненного Оберега Воинов (Full Heal + Absorption III + Resistance II!)
                spawnPillar(sw, caster.getX(), caster.getY(), caster.getZ(), ParticleTypes.FLAME, ParticleTypes.LAVA);
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                    p.setHealth(p.getMaxHealth());
                }
                buffAll(server, new StatusEffectInstance(StatusEffects.ABSORPTION, 900, 2),
                        new StatusEffectInstance(StatusEffects.RESISTANCE, 700, 1));
                server.getPlayerManager().broadcast(Text.literal("§c§l🔥 [ОГНЕННЫЙ ОБЕРЕГ ВОИНОВ 1941] §fКоманда полностью исцелена и защищена золотыми сердцами от миномётов!"), false);
            }
            case MODERN_KYZYL -> {
                // ERA V: Обряд Белой Пищи «Ак Чем» (White sparks + Notes + Jump/Speed + Lemonade!)
                sw.playSound(null, caster.getX(), caster.getY(), caster.getZ(), ModSounds.SFX_DOG_PURR_HAPPY, SoundCategory.PLAYERS, 1.4f, 1.0f);
                spawnPillar(sw, caster.getX(), caster.getY(), caster.getZ(), ParticleTypes.CLOUD, ParticleTypes.NOTE);
                buffAll(server, new StatusEffectInstance(StatusEffects.JUMP_BOOST, 800, 1),
                        new StatusEffectInstance(StatusEffects.SPEED, 800, 1),
                        new StatusEffectInstance(StatusEffects.REGENERATION, 400, 1));
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                    p.giveItemStack(new ItemStack(ModItems.MINUSINSK_LEMONADE, 2));
                }
                server.getPlayerManager().broadcast(Text.literal("§b§l🥛 [ОБРЯД БЕЛОЙ ПИЩИ «АК ЧЕМ»] §fПсы Кызыла радостно лают! Вся команда получила Прыгучесть II, Скорость II и Лимонад!"), false);
            }
            case DOG_EMPIRE -> {
                // ERA VI: Ритуал Коронации Степного Ветра (Weakens Imperial enemies + Strength III!)
                spawnPillar(sw, caster.getX(), caster.getY(), caster.getZ(), ParticleTypes.END_ROD, ParticleTypes.ELECTRIC_SPARK);
                for (LivingEntity e : sw.getEntitiesByClass(HostileEntity.class, caster.getBoundingBox().expand(24.0), LivingEntity::isAlive)) {
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 300, 1));
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 300, 1));
                }
                buffAll(server, new StatusEffectInstance(StatusEffects.STRENGTH, 700, 2),
                        new StatusEffectInstance(StatusEffects.SPEED, 700, 1));
                server.getPlayerManager().broadcast(Text.literal("§6§l👑 [РИТУАЛ СТЕПНОГО ВЕТРА] §fИмперские гвардейцы ослаблены, а ваша команда обрела Силу III!"), false);
            }
            case SHANGHAI_2099 -> {
                // ERA VII: Кибер-Шаманский Взлом Матрицы (Cyber glitch + Glow/Slow all cyber-dogs + Speed III!)
                ModNetworking.sendFxToAll(server, ModNetworking.FX_CYBER_GLITCH, 0.9f, 30);
                spawnPillar(sw, caster.getX(), caster.getY(), caster.getZ(), ParticleTypes.ELECTRIC_SPARK, ParticleTypes.PORTAL);
                for (LivingEntity e : sw.getEntitiesByClass(HostileEntity.class, caster.getBoundingBox().expand(36.0), LivingEntity::isAlive)) {
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 600, 0));
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 300, 2));
                }
                buffAll(server, new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1200, 0),
                        new StatusEffectInstance(StatusEffects.SPEED, 700, 2),
                        new StatusEffectInstance(StatusEffects.STRENGTH, 700, 1));
                server.getPlayerManager().broadcast(Text.literal("§d§l⚡ [КИБЕР-ШАМАНСКИЙ ВЗЛОМ МАТРИЦЫ] §fСистемы кибер-псов взломаны и подсвечены! Команда получила Скорость III!"), false);
            }
            case THUNDER_RIFT -> {
                // ERA VIII: Небесная Мандала Призыва 4 Буддийских Богов!
                if (!deitiesSummonedThisFight) {
                    summonBuddhistDeitiesFromHeaven(server, sw);
                } else {
                    sw.playSound(null, caster.getX(), caster.getY(), caster.getZ(), ModSounds.SFX_RITUAL_BELL, SoundCategory.MASTER, 1.8f, 1.0f);
                    spawnPillar(sw, caster.getX(), caster.getY(), caster.getZ(), ParticleTypes.END_ROD, ParticleTypes.TOTEM_OF_UNDYING);
                }
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) p.setHealth(p.getMaxHealth());
                buffAll(server, new StatusEffectInstance(StatusEffects.ABSORPTION, 900, 3),
                        new StatusEffectInstance(StatusEffects.JUMP_BOOST, 900, 1),
                        new StatusEffectInstance(StatusEffects.REGENERATION, 600, 1));
                server.getPlayerManager().broadcast(Text.literal("§6§l☸ [НЕБЕСНАЯ МАНДАЛА БОГОВ] §fБлагословение Будды, Тары, Махакалы и Авалокитешвары наполнило команду!"), false);
            }
            default -> {
                spawnPillar(sw, caster.getX(), caster.getY(), caster.getZ(), ParticleTypes.FLAME, ParticleTypes.HEART);
                buffAll(server, new StatusEffectInstance(StatusEffects.REGENERATION, 300, 1));
                server.getPlayerManager().broadcast(Text.literal("§6🔥 Домашний обряд уюта согрел всю команду!"), true);
            }
        }

        if (era != TuvaEra.HOME) {
            completeSideQuestSlot(server, caster, era, 1, "Проведён ритуал: " + era.ritualName);
        }
    }

    private static void spawnPillar(ServerWorld sw, double x, double y, double z,
                                    net.minecraft.particle.ParticleEffect p1, net.minecraft.particle.ParticleEffect p2) {
        for (int h = 0; h < 16; h++) {
            sw.spawnParticles(p1, x, y + h * 0.65, z, 5, 1.1, 0.2, 1.1, 0.04);
            sw.spawnParticles(p2, x, y + h * 0.65, z, 3, 1.5, 0.2, 1.5, 0.03);
        }
    }

    private static void buffAll(MinecraftServer server, StatusEffectInstance... effects) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            for (StatusEffectInstance eff : effects) {
                p.addStatusEffect(new StatusEffectInstance(eff));
            }
        }
    }

    // =========================================================================
    // BATTLE MUSIC & BUDDHIST DEITIES FROM HEAVEN
    // =========================================================================
    public static void startEraBattleMusic(MinecraftServer server, ServerWorld world, TuvaEra era) {
        switch (era) {
            case SCYTHIAN, MONGOL, BELOTSARSK_1914 ->
                    playBattleTrack(server, world, ModSounds.MUSIC_BATTLE_STEPPE, "Боевые барабаны степи и Хөөмей");
            case FRONT_1941 ->
                    playBattleTrack(server, world, ModSounds.MUSIC_BATTLE_FRONT, "Марш защитников ТНР 1941");
            case MODERN_KYZYL, DOG_EMPIRE ->
                    playBattleTrack(server, world, ModSounds.MUSIC_DISKA_SHAKE, "Ишкин Оглу — Дискошейк!");
            case SHANGHAI_2099 ->
                    playBattleTrack(server, world, ModSounds.MUSIC_SHANGHAI_RAVE, "Шанхай-2099 Кибер-Рейв");
            case THUNDER_RIFT ->
                    playBattleTrack(server, world, ModSounds.MUSIC_BATTLE_GODS_TITAN, "Битва Буддийских Богов против Уничтожителя!");
            default -> {}
        }
    }

    public static void playBattleTrack(MinecraftServer server, ServerWorld world, SoundEvent track, String label) {
        if (server == null || world == null) return;
        TuvaMusicPlayerItem.stopAllPlayerTracks(server);
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            if (p.getWorld() == world) {
                world.playSound(null, p.getX(), p.getY(), p.getZ(), track, SoundCategory.RECORDS, 0.9f, 1.0f);
                break;
            }
        }
        server.getPlayerManager().broadcast(Text.literal("§d♫ [Музыка битвы] §e" + label), true);
    }

    public static void summonBuddhistDeitiesFromHeaven(MinecraftServer server, ServerWorld world) {
        if (server == null || world == null) return;
        deitiesSummonedThisFight = true;

        ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 0.95f, 25);
        ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 1.4f, 25);

        world.playSound(null, 0.5, 70.0, 48.0, ModSounds.SFX_RITUAL_BELL, SoundCategory.MASTER, 3.0f, 0.95f);
        world.playSound(null, 0.5, 70.0, 48.0, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.MASTER, 2.5f, 0.8f);

        server.getPlayerManager().broadcast(Text.literal("§6§m=========================================="), false);
        server.getPlayerManager().broadcast(
                Text.literal("§6§l☸ НЕБЕСА РАЗВЕРЗЛИСЬ! ВСЕ БУДДИЙСКИЕ БОГИ СПУСКАЮТСЯ С НЕБЕС НА БИТВУ С МЕГА-СОБАКОЙ-УНИЧТОЖИТЕЛЕМ! ☸"),
                false
        );
        server.getPlayerManager().broadcast(
                Text.literal("§e• Золотой Будда Шакьямуни • Белая Тара • Гневный Махакала • Авалокитешвара вступили в бой!"),
                false
        );
        server.getPlayerManager().broadcast(Text.literal("§6§m=========================================="), false);

        double[][] spawnOffsets = {{-16, 38}, {16, 38}, {-16, 58}, {16, 58}};
        for (int i = 0; i < 4; i++) {
            BuddhistDeityEntity deity = ModEntities.BUDDHIST_DEITY.create(world);
            if (deity != null) {
                double sx = spawnOffsets[i][0];
                double sz = spawnOffsets[i][1];
                double startY = 98.0 + i * 3.0;
                double hoverY = 70.5 + (i % 2) * 2.5;
                deity.configureDeity(i, hoverY, i);
                deity.refreshPositionAndAngles(sx, startY, sz, 0f, 0f);
                world.spawnEntity(deity);

                for (int y = 65; y <= (int) startY; y += 2) {
                    world.spawnParticles(ParticleTypes.END_ROD, sx, y, sz, 4, 0.6, 0.4, 0.6, 0.02);
                }
                LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
                if (bolt != null) {
                    bolt.refreshPositionAfterTeleport(sx, 65.0, sz);
                    bolt.setCosmetic(true);
                    world.spawnEntity(bolt);
                }
            }
        }
    }

    // =========================================================================
    // HELPERS
    // =========================================================================
    private static void clearActiveCombat(MinecraftServer server) {
        activeWaveMobs.clear();
        clearBossBar();
        nextWaveDelay = 0;
    }

    private static void clearBossBar() {
        if (bossBar != null) {
            bossBar.clearPlayers();
            bossBar = null;
        }
        activeBossUuid = null;
    }

    private static void sendTitle(ServerPlayerEntity player, String title, String subtitle) {
        player.networkHandler.sendPacket(new TitleFadeS2CPacket(10, 70, 20));
        player.networkHandler.sendPacket(new TitleS2CPacket(Text.literal(title)));
        player.networkHandler.sendPacket(new SubtitleS2CPacket(Text.literal(subtitle)));
    }

    private static String buildStatusLine(CampaignState state, TuvaEra era) {
        if (era == TuvaEra.HOME) return "Осмотрите деревню • Часы в сундуке";
        if (state.eraCompleted) return "Спасено! ПКМ по Часам Времени";
        if (!state.battleStarted) return "Изучайте поселение • Бой у Военного!";
        return "Врагов осталось: " + activeWaveMobs.size();
    }

    private static void syncHud(MinecraftServer server, CampaignState state, TuvaEra era) {
        ModNetworking.syncHudToAll(server, era.index, state.currentWave, era.totalWaves,
                state.eraCompleted, state.sideQuestProgress[era.index], 4, buildStatusLine(state, era));
    }

    // =========================================================================
    // HORSEBACK RIDING SIDE QUEST TRACKER & CAFE ERRAND SYSTEM
    // =========================================================================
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
                    int meters = (int) Math.floor(d);
                    if (meters < 25) {
                        p.sendMessage(Text.literal("§6🐴 Скачка на лошади: §e" + meters + " / 25 м"), true);
                    } else {
                        state.horseRideDone[idx] = true;
                        state.cafeUnlocked[idx] = true;
                        state.markDirty();
                        horseDistance.remove(uid);
                        p.playSound(SoundEvents.ENTITY_HORSE_AMBIENT, SoundCategory.PLAYERS, 1.2f, 1.0f);
                        p.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.2f);
                        server.getPlayerManager().broadcast(
                                Text.literal("§6§l🐴 [КОННАЯ СКАЧКА ВЫПОЛНЕНА!] §f" + p.getName().getString()
                                        + " проскакал 25 метров верхом! §aКафе этой эпохи теперь угостит вас тувинскими блюдами!"),
                                false
                        );
                        if (era != TuvaEra.HOME) {
                            completeSideQuestSlot(server, p, era, 2, "Проскакал верхом на степной лошади (25 м)");
                        }
                    }
                }
            } else {
                lastHorsePos.remove(uid);
            }
        }
    }

    public static void unlockCafeForEra(MinecraftServer server, ServerPlayerEntity player, TuvaEra era, String reason) {
        if (server == null) return;
        CampaignState state = CampaignState.get(server);
        if (!state.cafeUnlocked[era.index]) {
            state.cafeUnlocked[era.index] = true;
            state.markDirty();
            server.getPlayerManager().broadcast(
                    Text.literal("§e🍽 [Поручение кафе выполнено!] §f" + reason + " — §aтеперь в местном кафе можно поесть и выпить!"),
                    false
            );
            player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.2f);
        }
    }

    public static boolean isCafeUnlocked(MinecraftServer server, TuvaEra era) {
        if (server == null) return false;
        return CampaignState.get(server).cafeUnlocked[era.index];
    }


    // =========================================================================
    // TACTICAL WARRIOR CLASSES FOR ERAS 1-4 (MEDIC, MOUNTED RIDER, SHIELD-BEARER, ARCHER, MELEE)
    // =========================================================================
    private static LivingEntity spawnTacticalEraUnit(ServerWorld world, TuvaEra era, int idx,
                                                     double sx, double sy, double sz) {
        if (era.index >= 1 && era.index <= 4) {
            HistoricalFighterEntity f = ModEntities.HISTORICAL_FIGHTER.create(world);
            if (f == null) return null;
            int baseSkin = era.index - 1; // 0=Scythian, 1=Mongol, 2=1914, 3=1941
            double hpBase = 34.0 + baseSkin * 7.0;
            double dmgBase = 5.5 + baseSkin * 0.8;

            // Rotate through 5 distinct tactical warrior classes!
            int roleIdx = idx % 5;
            if (roleIdx == 0) {
                // CLASS: MOUNTED CAVALRY RIDER (Всадник на боевом коне!)
                boolean riderRanged = (era == TuvaEra.MONGOL || era == TuvaEra.BELOTSARSK_1914);
                f.configureClass(baseSkin, HistoricalFighterEntity.CLASS_RIDER, riderRanged, hpBase + 8, dmgBase + 1.0, 0.34);
                String rName = switch (era) {
                    case SCYTHIAN -> "§6⚔ Скифский Всадник";
                    case MONGOL -> "§b🏹 Конный Всадник Орды";
                    case BELOTSARSK_1914 -> "§e🐎 Таёжный Всадник 1914";
                    default -> "§7🐎 Разведчик-Кавалерист 1941";
                };
                f.setCustomName(Text.literal(rName));
                f.setCustomNameVisible(true);
                f.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
                world.spawnEntity(f);

                // Spawn armored battle horse & mount the rider!
                HorseEntity mount = EntityType.HORSE.create(world);
                if (mount != null) {
                    mount.setTame(true);
                    mount.saddle(null);
                    mount.equipStack(EquipmentSlot.CHEST, new ItemStack(
                            era == TuvaEra.SCYTHIAN ? Items.LEATHER_HORSE_ARMOR
                                    : (era == TuvaEra.MONGOL ? Items.GOLDEN_HORSE_ARMOR : Items.IRON_HORSE_ARMOR)));
                    mount.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
                    world.spawnEntity(mount);
                    f.startRiding(mount, true);
                }
                return f;
            } else if (roleIdx == 1) {
                // CLASS: COMBAT MEDIC / HEALER (Полевой Медик / Степной Знахарь!)
                int medicSkin = (era.index <= 2) ? 5 : 6; // 5=Ancient Healer, 6=Modern Field Medic
                f.configureClass(medicSkin, HistoricalFighterEntity.CLASS_MEDIC, false, hpBase + 4, dmgBase - 1.0, 0.28);
                String mName = switch (era) {
                    case SCYTHIAN -> "§a✚ Скифский Знахарь-Лекарь";
                    case MONGOL -> "§a✚ Степной Лекарь Орды";
                    case BELOTSARSK_1914 -> "§a✚ Полевой Санитар 1914";
                    default -> "§a✚ Фронтовой Медик 1941";
                };
                f.setCustomName(Text.literal(mName));
                f.setCustomNameVisible(true);
                f.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
                world.spawnEntity(f);
                return f;
            } else if (roleIdx == 2) {
                // CLASS: HEAVY SHIELD-BEARER (Щитоносец / Штурмовик!)
                f.configureClass(baseSkin, HistoricalFighterEntity.CLASS_HEAVY, false, hpBase + 22, dmgBase + 1.5, 0.25);
                String hName = switch (era) {
                    case SCYTHIAN -> "§6🛡 Скифский Щитоносец";
                    case MONGOL -> "§b🛡 Тяжёлый Багатур";
                    case BELOTSARSK_1914 -> "§e🛡 Громила с Заставы";
                    default -> "§7🛡 Штурмовик-Бронебоец";
                };
                f.setCustomName(Text.literal(hName));
                f.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
                world.spawnEntity(f);
                return f;
            } else if (roleIdx == 3) {
                // CLASS: ARCHER / MARKSMAN (Лучник / Стрелок!)
                f.configureClass(baseSkin, HistoricalFighterEntity.CLASS_ARCHER, true, hpBase - 2, dmgBase, 0.29);
                String aName = switch (era) {
                    case SCYTHIAN -> "§6Скифский Лучник";
                    case MONGOL -> "§bСтепной Лучник Орды";
                    case BELOTSARSK_1914 -> "§eТаёжный Стрелок 1914";
                    default -> "§7Снайпер 1941";
                };
                f.setCustomName(Text.literal(aName));
                f.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
                world.spawnEntity(f);
                return f;
            } else {
                // CLASS: FAST MELEE RAIDER (Воин / Пехотинец!)
                f.configureClass(baseSkin, HistoricalFighterEntity.CLASS_MELEE, era == TuvaEra.FRONT_1941, hpBase, dmgBase + 0.5, 0.31);
                String wName = switch (era) {
                    case SCYTHIAN -> "§6Кочевник-Грабитель";
                    case MONGOL -> "§bВоин Каганата";
                    case BELOTSARSK_1914 -> "§eБандит с Заставы";
                    default -> "§7Пехотинец 1941";
                };
                f.setCustomName(Text.literal(wName));
                f.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
                world.spawnEntity(f);
                return f;
            }
        }

        // Eras 5-8 use standard createEraMob (Drones, Imperial Dogs, Cyber-Dogs!)
        LivingEntity mob = createEraMob(world, era, idx % 2 == 0);
        if (mob != null) {
            mob.refreshPositionAndAngles(sx, sy, sz, 180f, 0f);
            world.spawnEntity(mob);
        }
        return mob;
    }

    // =========================================================================
    // ONE-TIME FREE MEAL & ONE-TIME ARMOR CLAIM TRACKING (PER PLAYER, PER ERA!)
    // =========================================================================
    public static boolean hasClaimedCafeMeal(MinecraftServer server, ServerPlayerEntity player, TuvaEra era) {
        if (server == null || player == null) return false;
        String key = player.getUuidAsString() + ":" + era.index;
        return CampaignState.get(server).claimedCafeMeals.contains(key);
    }

    public static boolean tryClaimCafeMeal(MinecraftServer server, ServerPlayerEntity player, TuvaEra era) {
        if (server == null || player == null) return false;
        CampaignState state = CampaignState.get(server);
        String key = player.getUuidAsString() + ":" + era.index;
        if (state.claimedCafeMeals.contains(key)) {
            player.sendMessage(Text.literal("§c🍽 Вы уже получили свой бесплатный обед в этом кафе! Загляните в кафе следующей эпохи!"), false);
            return false;
        }
        state.claimedCafeMeals.add(key);
        state.markDirty();
        return true;
    }

    public static boolean tryClaimArmorReward(MinecraftServer server, ServerPlayerEntity player, String rewardKey) {
        if (server == null || player == null) return false;
        CampaignState state = CampaignState.get(server);
        String key = player.getUuidAsString() + ":" + rewardKey;
        if (state.claimedArmorRewards.contains(key)) {
            player.sendMessage(Text.literal("§7Эту часть тувинской брони вы уже получили!"), false);
            return false;
        }
        state.claimedArmorRewards.add(key);
        state.markDirty();
        return true;
    }


    // =========================================================================
    // REAL IN-WORLD PHYSICAL SIDE QUEST VERIFICATION (NO INSTANT-CLICK EXPLOITS!)
    // =========================================================================
    public static int getCafeQuestStage(MinecraftServer server, TuvaEra era) {
        if (server == null) return 0;
        return CampaignState.get(server).cafeQuestStage[era.index];
    }

    public static int getErrandQuestStage(MinecraftServer server, TuvaEra era) {
        if (server == null) return 0;
        return CampaignState.get(server).errandQuestStage[era.index];
    }

    public static void acceptCafeQuest(MinecraftServer server, ServerPlayerEntity player, TuvaEra era, String instruction) {
        if (server == null) return;
        CampaignState state = CampaignState.get(server);
        int idx = era.index;
        if (state.cafeQuestStage[idx] >= 2) {
            player.sendMessage(Text.literal("§a✔ Поручение кафе уже выполнено! Забирайте награду у повара!"), false);
            return;
        }
        state.cafeQuestStage[idx] = 1;
        state.markDirty();
        server.getPlayerManager().broadcast(
                Text.literal("§e📜 [Принято задание кафе] §f" + instruction + " §7(Следуйте по компасу и лучу частиц!)"),
                false
        );
        player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9f, 1.0f);
    }

    public static void acceptErrandQuest(MinecraftServer server, ServerPlayerEntity player, TuvaEra era, String instruction) {
        if (server == null) return;
        CampaignState state = CampaignState.get(server);
        int idx = era.index;
        if (state.errandQuestStage[idx] >= 2) {
            player.sendMessage(Text.literal("§a✔ Это поручение уже выполнено!"), false);
            return;
        }
        state.errandQuestStage[idx] = 1;
        state.markDirty();
        server.getPlayerManager().broadcast(
                Text.literal("§b📜 [Принято поручение жителя] §f" + instruction),
                false
        );
        player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9f, 1.1f);
    }

    @Nullable
    public static BlockPos getCafeObjectivePos(CampaignState state, TuvaEra era) {
        return switch (era) {
            case HOME -> new BlockPos(state.homePos.getX(), state.homePos.getY(), state.homePos.getZ() + 11);
            case SCYTHIAN -> new BlockPos(-25, 64, 0);
            case MONGOL -> new BlockPos(9, 64, 14);
            case BELOTSARSK_1914 -> new BlockPos(-30, 65, -10);
            case FRONT_1941 -> new BlockPos(8, 64, 15);
            case MODERN_KYZYL -> new BlockPos(-17, 64, -26);
            case DOG_EMPIRE -> new BlockPos(0, 64, -46);
            case SHANGHAI_2099 -> new BlockPos(12, 64, 22);
            case THUNDER_RIFT -> new BlockPos(0, 65, -26);
        };
    }

    @Nullable
    public static BlockPos getErrandObjectivePos(TuvaEra era) {
        return switch (era) {
            case FRONT_1941 -> new BlockPos(-12, 64, 10);
            case SHANGHAI_2099 -> new BlockPos(-10, 64, 24);
            case THUNDER_RIFT -> new BlockPos(-24, 64, -6);
            default -> null;
        };
    }

    private static void completePhysicalCafeObjective(MinecraftServer server, ServerPlayerEntity player,
                                                      CampaignState state, TuvaEra era) {
        int idx = era.index;
        if (state.cafeQuestStage[idx] >= 2) return;
        state.cafeQuestStage[idx] = 2;
        state.cafeUnlocked[idx] = true;
        state.markDirty();

        ServerWorld sw = player.getServerWorld();
        sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.2, player.getZ(), 18, 0.8, 0.6, 0.8, 0.05);
        player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.25f);

        String msg = switch (era) {
            case HOME -> "Вода из колодца набрана! Вернитесь в Чайную «Степной Очаг» за обедом!";
            case SCYTHIAN -> "Степной чабрец у Енисея собран! Вернитесь в Трапезную юрту!";
            case MONGOL -> "Горячий чай доставлен дозорным на вышку! Вернитесь в трактир «Алдын-Шай»!";
            case BELOTSARSK_1914 -> "Бочки с чаем на пристани Енисея проверены! Вернитесь в Чайную 1914!";
            case FRONT_1941 -> "Горячие котелки доставлены в окопы! Вернитесь к Повару Полевой Кухни!";
            case MODERN_KYZYL -> "Буузы доставлены в Подъезд №1 хрущёвки! Вернитесь в кафе «Тос-Карак»!";
            case DOG_EMPIRE -> "Приглашения доставлены к Северной Триумфальной Арке! Вернитесь в «Царский Пир»!";
            case SHANGHAI_2099 -> "Голограмма карпа просканирована! Вернитесь в Кибер-Кафе «Неон-Шай»!";
            case THUNDER_RIFT -> "Священный Храмовый Колокол прозвучал над обителью!";
        };
        server.getPlayerManager().broadcast(Text.literal("§a§l✔ [ЦЕЛЬ КВЕСТА ДОСТИГНУТА!] §f" + msg), false);

        if (era != TuvaEra.HOME) {
            completeSideQuestSlot(server, player, era, 3, msg);
        }
    }

    private static void completePhysicalErrandObjective(MinecraftServer server, ServerPlayerEntity player,
                                                        CampaignState state, TuvaEra era) {
        int idx = era.index;
        if (state.errandQuestStage[idx] >= 2) return;
        state.errandQuestStage[idx] = 2;
        state.cafeUnlocked[idx] = true;
        state.markDirty();

        ServerWorld sw = player.getServerWorld();
        sw.spawnParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 18, 0.8, 0.6, 0.8, 0.05);
        player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.2f);

        String label = switch (era) {
            case FRONT_1941 -> {
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                    p.setHealth(p.getMaxHealth());
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 240, 1));
                }
                yield "Доставил полевую аптечку из ДОТа в медпалатку ТНР";
            }
            case SHANGHAI_2099 -> "Взломал корпоративный терминал у Башни Шанхая-2099";
            case THUNDER_RIFT -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 600, 2));
                yield "Совершил молитву у Золотой Ступы Обители";
            }
            default -> "Выполнил поручение жителя эпохи";
        };
        completeSideQuestSlot(server, player, era, 2, label);
    }

    private static void trackPhysicalSideQuests(MinecraftServer server, CampaignState state) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            ServerWorld sw = p.getServerWorld();
            TuvaEra era = TuvaEra.fromWorld(sw);
            int idx = era.index;

            // 1. Track active Cafe Quest waypoint (stage == 1)
            if (state.cafeQuestStage[idx] == 1) {
                BlockPos target = getCafeObjectivePos(state, era);
                if (target != null) {
                    emitQuestBeacon(sw, target, ParticleTypes.HAPPY_VILLAGER);
                    double dist = Math.hypot(p.getX() - (target.getX() + 0.5), p.getZ() - (target.getZ() + 0.5));
                    if (dist <= 4.0) {
                        completePhysicalCafeObjective(server, p, state, era);
                    } else if (tickCounter % 20 == 0 && !(p.getVehicle() instanceof AbstractHorseEntity)) {
                        p.sendMessage(Text.literal("§e🧭 Цель задания кафе: §f" + (int) Math.round(dist)
                                + " м §7(X:" + target.getX() + " Z:" + target.getZ() + ")"), true);
                    }
                }
            }

            // 2. Track active Resident Errand waypoint (stage == 1)
            if (state.errandQuestStage[idx] == 1) {
                BlockPos target = getErrandObjectivePos(era);
                if (target != null) {
                    emitQuestBeacon(sw, target, ParticleTypes.END_ROD);
                    double dist = Math.hypot(p.getX() - (target.getX() + 0.5), p.getZ() - (target.getZ() + 0.5));
                    if (dist <= 4.2) {
                        completePhysicalErrandObjective(server, p, state, era);
                    } else if (tickCounter % 20 == 0 && state.cafeQuestStage[idx] != 1) {
                        p.sendMessage(Text.literal("§b🧭 Цель поручения: §f" + (int) Math.round(dist)
                                + " м §7(X:" + target.getX() + " Z:" + target.getZ() + ")"), true);
                    }
                }
            }
        }
    }

    private static void emitQuestBeacon(ServerWorld sw, BlockPos pos, net.minecraft.particle.ParticleEffect effect) {
        for (int h = 1; h <= 10; h += 2) {
            sw.spawnParticles(effect, pos.getX() + 0.5, pos.getY() + h, pos.getZ() + 0.5, 2, 0.35, 0.2, 0.35, 0.02);
        }
    }

    /**
     * Also lets players physically right-click quest blocks (Temple Bell, Well, Tea Barrels, Terminal, Stupa)!
     */
    public static ActionResult onPlayerInteractBlock(PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {
        if (!world.isClient && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
            MinecraftServer server = sp.getServer();
            if (server == null) return ActionResult.PASS;
            CampaignState state = CampaignState.get(server);
            TuvaEra era = TuvaEra.fromWorld(world);
            int idx = era.index;
            BlockPos clicked = hitResult.getBlockPos();

            // Era VIII: Ringing the real Monastery Bell always completes Slot 3 even if clicked directly!
            if (era == TuvaEra.THUNDER_RIFT && world.getBlockState(clicked).isOf(net.minecraft.block.Blocks.BELL)) {
                completePhysicalCafeObjective(server, sp, state, era);
                return ActionResult.PASS;
            }

            if (state.cafeQuestStage[idx] == 1) {
                BlockPos target = getCafeObjectivePos(state, era);
                if (target != null && clicked.isWithinDistance(target, 4.5)) {
                    completePhysicalCafeObjective(server, sp, state, era);
                }
            }
            if (state.errandQuestStage[idx] == 1) {
                BlockPos target = getErrandObjectivePos(era);
                if (target != null && clicked.isWithinDistance(target, 4.5)) {
                    completePhysicalErrandObjective(server, sp, state, era);
                }
            }
        }
        return ActionResult.PASS;
    }

    public static boolean hasCompletedAtLeastOneSideQuest(MinecraftServer server, TuvaEra era) {
        if (server == null) return false;
        CampaignState state = CampaignState.get(server);
        if (era == TuvaEra.HOME) return state.cafeUnlocked[0];
        return state.sideQuestProgress[era.index] >= 1;
    }

}

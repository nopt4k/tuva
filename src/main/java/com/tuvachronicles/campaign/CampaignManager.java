package com.tuvachronicles.campaign;

import com.tuvachronicles.dialogue.DialogueManager;
import com.tuvachronicles.entity.BipedalDogEntity;
import com.tuvachronicles.entity.BuddhistDeityEntity;
import com.tuvachronicles.entity.StoryNpcEntity;
import com.tuvachronicles.item.TuvaMusicPlayerItem;
import com.tuvachronicles.sound.ModSounds;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.sound.SoundEvent;
import com.tuvachronicles.entity.HistoricalFighterEntity;
import com.tuvachronicles.entity.ModEntities;
import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.network.ModNetworking;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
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

    // =========================================================================
    // PLAYER LIFECYCLE & CO-OP SYNC
    // =========================================================================
    public static void onPlayerJoin(MinecraftServer server, ServerPlayerEntity player) {
        CampaignState state = CampaignState.get(server);
        if (!state.starterHouseBuilt) {
            setupStarterHouse(server, player);
        }
        TuvaEra era = TuvaEra.byIndex(state.currentEraIndex);
        if (bossBar != null) bossBar.addPlayer(player);
        ModNetworking.syncHud(player, era.index, state.currentWave, era.totalWaves,
                state.eraCompleted, state.sideQuestProgress[era.index], 3, buildStatusLine(state, era));

        if (state.currentEraIndex == 0) {
            player.sendMessage(Text.literal("§6§l[Хроники Времени Тывы] §fДобро пожаловать! Осмотрите стартовый дом — в сундуке лежат §bЧасы Времени§f!"), false);
            player.sendMessage(Text.literal("§7Команды: /tuva start • /tuva status • /tuva era <1-8> • /tuva drinks"), false);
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
                player.giveItemStack(new ItemStack(ModItems.MINUSINSK_LEMONADE, 1));
                player.sendMessage(Text.literal("§b[Кооператив] §fВы возвращены к команде в эпоху: §e" + era.title), false);
            }
        }
    }

    public static void setupStarterHouse(MinecraftServer server, ServerPlayerEntity anchorPlayer) {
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
            p.teleport(overworld, home.getX() + 0.5, home.getY() + 1.0, home.getZ() + 1.5, 180f, 0f);
        }
        server.getPlayerManager().broadcast(
                Text.literal("§6§l[СТАРТ] §fВы оказались в своём доме. В сундуке впереди тикают странные §bЧасы Времени§f..."),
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
            activator.sendMessage(Text.literal("§c⏳ Часы ещё не заряжены для прыжка!").formatted(Formatting.RED), false);
            activator.sendMessage(Text.literal("§eОсновной квест: §f" + current.mainObjective), false);
            activator.sendMessage(Text.literal("§bПрогресс волн: §f" + state.currentWave + "/" + current.totalWaves
                    + " • §aДоп. квест: §f" + state.sideQuestProgress[current.index] + "/3"), false);
            return;
        }

        if (current == TuvaEra.THUNDER_RIFT) {
            returnHomeFinale(server);
        } else {
            jumpAllPlayersToEra(server, current.next());
        }
    }

    public static void jumpAllPlayersToEra(MinecraftServer server, TuvaEra targetEra) {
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

        // Build the era's landmark & relic chests once!
        if (!state.builtArenas.contains(targetEra.index)) {
            ArenaBuilder.buildEraArena(targetWorld, targetEra);
            state.builtArenas.add(targetEra.index);
        }

        state.currentEraIndex = targetEra.index;
        state.currentWave = 0;
        state.eraCompleted = false;
        state.shanghaiEnteredBuilding = false;
        state.markDirty();

        // Weather setup
        if (targetEra == TuvaEra.FRONT_1941 || targetEra == TuvaEra.THUNDER_RIFT) {
            targetWorld.setWeather(0, 120000, true, true);
        } else {
            targetWorld.setWeather(120000, 0, false, false);
        }

        // Synchronized teleport for ALL players (3-player co-op formation!)
        List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
        for (int i = 0; i < players.size(); i++) {
            ServerPlayerEntity p = players.get(i);
            double offsetX = (i - (players.size() - 1) / 2.0) * 2.0;
            p.teleport(targetWorld, offsetX + 0.5, 65.0, -4.5, 0f, 0f);
            p.setHealth(p.getMaxHealth());
            grantEraGear(p, targetEra);
            sendTitle(p, targetEra.title, targetEra.subtitle);
        }

        // Time-jump VFX + Sound + Shake
        ModNetworking.sendFxToAll(server, ModNetworking.FX_TIME_JUMP, 1.0f, 32);
        ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 1.2f, 22);
        targetWorld.playSound(null, 0, 65, -4, SoundEvents.BLOCK_PORTAL_TRAVEL, SoundCategory.MASTER, 1.0f, 1.15f);

        announceEraIntro(server, targetEra);

        // Shanghai-2099 waits until players walk INSIDE the Mega-Building!
        if (targetEra == TuvaEra.SHANGHAI_2099) {
            nextWaveDelay = 0;
        } else if (targetEra == TuvaEra.MODERN_KYZYL) {
            nextWaveDelay = 240; // 12 seconds of chill in Kyzyl to shop Minusinsk drinks & talk to dogs!
        } else {
            nextWaveDelay = 100; // 5 seconds prep before Wave 1!
        }

        syncHud(server, state, targetEra);
    }

    private static void grantEraGear(ServerPlayerEntity p, TuvaEra era) {
        switch (era) {
            case BELOTSARSK_1914 -> {
                if (!hasItem(p, ModItems.REVOLVER_1914)) p.giveItemStack(new ItemStack(ModItems.REVOLVER_1914));
            }
            case FRONT_1941 -> {
                if (!hasItem(p, ModItems.MOSIN_RIFLE)) p.giveItemStack(new ItemStack(ModItems.MOSIN_RIFLE));
                p.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 2));
            }
            case MODERN_KYZYL -> {
                p.giveItemStack(new ItemStack(ModItems.MINUSINSK_LEMONADE, 2));
            }
            case SHANGHAI_2099 -> {
                if (!hasItem(p, ModItems.SHANGHAI_PLASMA_CARBINE)) p.giveItemStack(new ItemStack(ModItems.SHANGHAI_PLASMA_CARBINE));
                p.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 2));
            }
            case THUNDER_RIFT -> {
                p.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 3));
                p.giveItemStack(new ItemStack(ModItems.MINUSINSK_BAIKAL, 3));
            }
            default -> {}
        }
    }

    private static boolean hasItem(ServerPlayerEntity p, net.minecraft.item.Item item) {
        return p.getInventory().count(item) > 0;
    }

    private static void announceEraIntro(MinecraftServer server, TuvaEra era) {
        server.getPlayerManager().broadcast(Text.literal("§8§m----------------------------------------"), false);
        server.getPlayerManager().broadcast(Text.literal("§6§l" + era.title), false);
        server.getPlayerManager().broadcast(Text.literal("§eОсновная цель: §f" + era.mainObjective), false);
        server.getPlayerManager().broadcast(Text.literal("§bДоп. квест: §f" + era.sideObjective + " (ПКМ по найденному предмету)"), false);
        switch (era) {
            case MODERN_KYZYL -> server.getPlayerManager().broadcast(
                    Text.literal("§a[Подсказка] §fСлева у площади стоит ларёк §e«Напитки из Минусинска»§f! А с разумными псами можно поговорить (ПКМ)!"), false);
            case DOG_EMPIRE -> server.getPlayerManager().broadcast(
                    Text.literal("§6[СРОЧНАЯ СВОДКА] §fИстория пошла по другому пути: разумные псы Тывы захватили всю планету! Кызыл — столица Земли!"), false);
            case SHANGHAI_2099 -> server.getPlayerManager().broadcast(
                    Text.literal("§d§l[ШАНХАЙ — 2099] §fПеред вами возвышается гигантское неоновое мега-здание. §eВойдите внутрь, чтобы исследовать его!"), false);
            case THUNDER_RIFT -> server.getPlayerManager().broadcast(
                    Text.literal("§4§l[РАЗЛОМ ГРОМА] §fНебо раскололось! Гигантская двуногая собака-титан сейчас обрушит землю!"), false);
            default -> {}
        }
        server.getPlayerManager().broadcast(Text.literal("§8§m----------------------------------------"), false);
    }

    // =========================================================================
    // SERVER TICK: WAVES, SHANGHAI ENTRY, MORTARS, THUNDER & BOSSBAR
    // =========================================================================
    public static void onServerTick(MinecraftServer server) {
        tickCounter++;
        CampaignState state = CampaignState.get(server);
        TuvaEra era = TuvaEra.byIndex(state.currentEraIndex);
        if (era == TuvaEra.HOME) return;

        ServerWorld world = server.getWorld(era.dimensionKey);
        if (world == null) return;

        // 1. Update BossBar HP
        if (bossBar != null && activeBossUuid != null) {
            Entity boss = world.getEntity(activeBossUuid);
            if (boss instanceof LivingEntity living && living.isAlive()) {
                bossBar.setPercent(Math.max(0f, Math.min(1f, living.getHealth() / living.getMaxHealth())));
            }
        }

        // 2. SHANGHAI-2099: Detect when any player steps INSIDE the Mega-Building (z >= 15)!
        if (era == TuvaEra.SHANGHAI_2099 && !state.shanghaiEnteredBuilding && !state.eraCompleted) {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                if (p.getWorld() == world && p.getZ() >= 15.0) {
                    state.shanghaiEnteredBuilding = true;
                    state.markDirty();
                    ModNetworking.sendFxToAll(server, ModNetworking.FX_CYBER_GLITCH, 1.0f, 45);
                    ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 1.0f, 20);
                    server.getPlayerManager().broadcast(
                            Text.literal("§d§l[ТРЕВОГА МЕГА-ЗДАНИЯ] §cКибернетические двуногие собаки заметили вас! Их визоры вспыхнули красным!"),
                            false
                    );
                    world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_WOLF_HOWL, SoundCategory.HOSTILE, 2.0f, 0.6f);
                    nextWaveDelay = 25;
                    break;
                }
            }
        }

        // 3. Era IV (1941): Timed Mortar Artillery Barrages!
        if (era == TuvaEra.FRONT_1941 && !state.eraCompleted && state.currentWave > 0) {
            if (--mortarCooldown <= 0) {
                mortarCooldown = 130 + RNG.nextInt(80);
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

        // 4. Era VIII (Thunder Rift): Ambient lightning strikes!
        if (era == TuvaEra.THUNDER_RIFT && !state.eraCompleted) {
            if (--thunderCooldown <= 0) {
                thunderCooldown = 70 + RNG.nextInt(70);
                double lx = (RNG.nextDouble() - 0.5) * 38.0;
                double lz = 12.0 + (RNG.nextDouble() - 0.5) * 38.0;
                LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
                if (bolt != null) {
                    bolt.refreshPositionAfterTeleport(lx, 64.0, lz);
                    bolt.setCosmetic(true);
                    world.spawnEntity(bolt);
                }
                ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 0.55f, 10);
            }
        }

        // 5. Wave Spawn Timer
        if (!state.eraCompleted && nextWaveDelay > 0) {
            nextWaveDelay--;
            if (nextWaveDelay == 0) {
                spawnNextWave(server, world, state, era);
            }
        }

        // 6. Safety cleanup if wave mobs somehow despawned
        if (tickCounter % 40 == 0 && !state.eraCompleted && state.currentWave > 0 && nextWaveDelay == 0) {
            activeWaveMobs.removeIf(uuid -> {
                Entity e = world.getEntity(uuid);
                return e == null || !e.isAlive();
            });
            if (activeWaveMobs.isEmpty()) {
                onWaveCleared(server, state, era);
            } else {
                syncHud(server, state, era);
            }
        }
    }

    // =========================================================================
    // WAVE, MINI-BOSS & MAIN BOSS SPAWNER (SCALED FOR 3 PLAYERS!)
    // =========================================================================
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
        if (era == TuvaEra.THUNDER_RIFT && isBossWave) baseCount = 2; // Focus on Titan-Dog!

        server.getPlayerManager().broadcast(
                Text.literal("§e⚔ [ВОЛНА " + wave + "/" + era.totalWaves + "] §f"
                        + (isBossWave ? "§c§lВЫХОДИТ ГЛАВНЫЙ БОСС ЭПОХИ!" : (isMiniBossWave ? "§6ПОЯВЛЯЕТСЯ МИНИ-БОСС!" : "Враги идут в атаку!"))),
                false
        );

        double centerZ = (era == TuvaEra.SHANGHAI_2099) ? 32.0 : 20.0;

        for (int i = 0; i < baseCount; i++) {
            double ang = (Math.PI * 2.0 * i) / Math.max(1, baseCount);
            double dist = 10.0 + RNG.nextDouble() * 8.0;
            double sx = Math.cos(ang) * dist;
            double sz = centerZ + Math.sin(ang) * dist;
            LivingEntity mob = createEraMob(world, era, i % 2 == 0);
            if (mob != null) {
                mob.refreshPositionAndAngles(sx, 65.0, sz, 180f, 0f);
                world.spawnEntity(mob);
                activeWaveMobs.add(mob.getUuid());
            }
        }

        if (isMiniBossWave) {
            spawnBoss(server, world, era, false, playerScale, centerZ);
        } else if (isBossWave) {
            spawnBoss(server, world, era, true, playerScale, centerZ);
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
                                  boolean mainBoss, int playerScale, double centerZ) {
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
            bossEntity.setCustomName(Text.literal(bossTitle));
            bossEntity.setCustomNameVisible(true);
            bossEntity.refreshPositionAndAngles(0.5, 65.0, centerZ + 8.0, 180f, 0f);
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
    // COMBAT DEATH, SIDE QUESTS & TALKING DOGS
    // =========================================================================
    public static void onEntityDeath(LivingEntity entity, DamageSource source) {
        MinecraftServer server = entity.getServer();
        if (server == null) return;
        UUID id = entity.getUuid();
        if (!activeWaveMobs.remove(id)) return;

        if (id.equals(activeBossUuid)) {
            clearBossBar();
        }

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
                    Text.literal("§a✔ Волна " + state.currentWave + " отбита! §7Следующая волна через 6 секунд... Выпейте Минусинских напитков!"),
                    false
            );
            nextWaveDelay = 120;
        } else {
            state.eraCompleted = true;
            state.markDirty();
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                p.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.MASTER, 1.0f, 1.0f);
                p.giveItemStack(new ItemStack(ModItems.MINUSINSK_LEMONADE, 2));
                if (era == TuvaEra.THUNDER_RIFT) {
                    sendTitle(p, "§a§lТИТАН-ПЁС ПОВЕРЖЕН!", "§eНажмите ПКМ на Часы Времени, чтобы вернуться ДОМОЙ!");
                } else {
                    sendTitle(p, "§a§lЭПОХА ПРОЙДЕНА!", "§bЧасы Времени заряжены! Нажмите ПКМ для прыжка дальше!");
                }
            }
            server.getPlayerManager().broadcast(
                    Text.literal("§a§l★ ОСНОВНОЙ КВЕСТ ВЫПОЛНЕН! §fМожете доделать доп. квест или нажать ПКМ на §bЧасы Времени§f!"),
                    false
            );
        }
        syncHud(server, state, era);
    }

    public static boolean submitSideQuestRelic(MinecraftServer server, ServerPlayerEntity player, TuvaEra era) {
        if (server == null) return false;
        CampaignState state = CampaignState.get(server);
        int idx = era.index;
        if (state.sideQuestRewarded[idx]) {
            player.sendMessage(Text.literal("§7Доп. квест этой эпохи уже полностью выполнен!"), true);
            return false;
        }
        state.sideQuestProgress[idx]++;
        int count = state.sideQuestProgress[idx];
        state.markDirty();

        server.getPlayerManager().broadcast(
                Text.literal("§b[Доп. квест] §f" + player.getName().getString() + " зачел реликвию (" + count + "/3)!"),
                false
        );

        if (count >= 3) {
            state.sideQuestRewarded[idx] = true;
            state.markDirty();
            server.getPlayerManager().broadcast(
                    Text.literal("§a§l★ ДОП. КВЕСТ ЭПОХИ ВЫПОЛНЕН! §eВся команда получает набор напитков из Минусинска!"),
                    false
            );
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                p.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 2));
                p.giveItemStack(new ItemStack(ModItems.MINUSINSK_TARKHUN, 2));
                p.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 1));
                p.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.2f);
            }
        }
        syncHud(server, state, TuvaEra.byIndex(state.currentEraIndex));
        return true;
    }

    public static ActionResult onPlayerInteractEntity(PlayerEntity player, World world, Hand hand,
                                                      Entity entity, @Nullable EntityHitResult hitResult) {
        if (!world.isClient && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
            // If holding Bear Paw on a dog, let BearPawItem pet the dog directly!
            if (sp.getStackInHand(hand).isOf(ModItems.BEAR_PAW) && entity instanceof BipedalDogEntity) {
                return ActionResult.PASS;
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
        }
        return ActionResult.PASS;
    }

    // =========================================================================
    // FINALE: RETURN HOME AFTER DEFEATING TITAN-DOG!
    // =========================================================================
    public static void returnHomeFinale(MinecraftServer server) {
        CampaignState state = CampaignState.get(server);
        clearActiveCombat(server);
        deitiesSummonedThisFight = false;
        TuvaMusicPlayerItem.stopAllPlayerTracks(server);
        ServerWorld overworld = server.getOverworld();

        state.currentEraIndex = 0;
        state.currentWave = 0;
        state.eraCompleted = false;
        state.campaignFinished = true;
        state.markDirty();

        BlockPos home = state.homePos;
        ModNetworking.sendFxToAll(server, ModNetworking.FX_VICTORY_WHITE, 1.0f, 60);
        playBattleTrack(server, overworld, ModSounds.MUSIC_CHUREEM_TYP_AAR, "Ишкин Оглу — Чүрээм тып аар (Финал)");

        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.teleport(overworld, home.getX() + 0.5, home.getY() + 1.0, home.getZ() + 1.5, 180f, 0f);
            p.setHealth(p.getMaxHealth());
            p.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.MASTER, 1.2f, 1.0f);
            p.giveItemStack(new ItemStack(ModItems.MINUSINSK_LEMONADE, 3));
            sendTitle(p, "§6§lВЫ ВЕРНУЛИСЬ ДОМОЙ!", "§aХроники Времени Тывы пройдены всей командой!");
        }
        server.getPlayerManager().broadcast(
                Text.literal("§6§l✦ ПОЗДРАВЛЯЕМ! §fГроза стихла, часы замолчали — вы прошли все 8 эпох от Скифов до Разлома Грома и вернулись домой!"),
                false
        );
        syncHud(server, state, TuvaEra.HOME);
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
        if (era == TuvaEra.HOME) return "Найдите Часы Времени в сундуке дома";
        if (state.eraCompleted) return "Эпоха пройдена! ПКМ по Часам Времени";
        if (era == TuvaEra.SHANGHAI_2099 && !state.shanghaiEnteredBuilding) return "Войдите в мега-здание Шанхая!";
        return "Врагов осталось: " + activeWaveMobs.size();
    }

    private static void syncHud(MinecraftServer server, CampaignState state, TuvaEra era) {
        ModNetworking.syncHudToAll(server, era.index, state.currentWave, era.totalWaves,
                state.eraCompleted, state.sideQuestProgress[era.index], 3, buildStatusLine(state, era));
    }

    // =========================================================================
    // BATTLE MUSIC, SHAMANIC RITUALS & HEAVENLY BUDDHIST DEITIES!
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

    public static void performShamanicRitual(MinecraftServer server, ServerPlayerEntity caster) {
        if (server == null || caster == null) return;
        ServerWorld sw = caster.getServerWorld();
        sw.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                ModSounds.SFX_SHAMAN_DRUM, SoundCategory.PLAYERS, 1.6f, 0.9f);
        sw.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                ModSounds.SFX_KHOOMEI_CHANT, SoundCategory.PLAYERS, 1.5f, 1.0f);
        sw.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                ModSounds.SFX_RITUAL_BELL, SoundCategory.PLAYERS, 1.3f, 1.0f);

        // Tall ascending pillar of fire & spirit particles + cosmetic lightning!
        for (int h = 0; h < 18; h++) {
            sw.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    caster.getX(), caster.getY() + h * 0.6, caster.getZ(), 6, 1.2, 0.2, 1.2, 0.04);
            sw.spawnParticles(ParticleTypes.END_ROD,
                    caster.getX(), caster.getY() + h * 0.6, caster.getZ(), 3, 1.6, 0.2, 1.6, 0.03);
        }
        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
        if (bolt != null) {
            bolt.refreshPositionAfterTeleport(caster.getX(), caster.getY(), caster.getZ());
            bolt.setCosmetic(true);
            sw.spawnEntity(bolt);
        }

        ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 0.65f, 14);
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.setHealth(p.getMaxHealth());
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 600, 1));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 600, 1));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 400, 1));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 600, 2));
        }
        server.getPlayerManager().broadcast(
                Text.literal("§6§l🔥 [ВЕЛИКИЙ ШАМАНСКИЙ РИТУАЛ] §fДухи предков Тывы откликнулись на бубен и хөөмей! Вся команда исцелена и усилена!"),
                false
        );
    }

    public static void summonBuddhistDeitiesFromHeaven(MinecraftServer server, ServerWorld world) {
        if (server == null || world == null) return;
        deitiesSummonedThisFight = true;

        ModNetworking.sendFxToAll(server, ModNetworking.FX_THUNDER_FLASH, 0.95f, 25);
        ModNetworking.sendFxToAll(server, ModNetworking.FX_CAMERA_SHAKE, 1.4f, 25);

        world.playSound(null, 0.5, 70.0, 18.0, ModSounds.SFX_RITUAL_BELL, SoundCategory.MASTER, 3.0f, 0.95f);
        world.playSound(null, 0.5, 70.0, 18.0, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.MASTER, 2.5f, 0.8f);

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

        double[][] spawnOffsets = {{-12, 10}, {12, 10}, {-12, 26}, {12, 26}};
        for (int i = 0; i < 4; i++) {
            BuddhistDeityEntity deity = ModEntities.BUDDHIST_DEITY.create(world);
            if (deity != null) {
                double sx = spawnOffsets[i][0];
                double sz = spawnOffsets[i][1];
                double startY = 98.0 + i * 3.0; // HIGH IN THE HEAVENS!
                double hoverY = 70.5 + (i % 2) * 2.5;
                deity.configureDeity(i, hoverY, i);
                deity.refreshPositionAndAngles(sx, startY, sz, 0f, 0f);
                world.spawnEntity(deity);

                // Heavenly vertical beam of light from the clouds down to the ground!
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

}

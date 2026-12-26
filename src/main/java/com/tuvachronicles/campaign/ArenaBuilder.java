package com.tuvachronicles.campaign;

import com.tuvachronicles.entity.BipedalDogEntity;
import com.tuvachronicles.entity.ModEntities;
import com.tuvachronicles.entity.StoryNpcEntity;
import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.Random;

/**
 * Tuva Time Chronicles v5.0 World Builder:
 * - Expanded Tuvan Villages & Cities (7 Scythian yurts, 7+1 Khan Horde yurts, 7 Belotsarsk cabins,
 *   8 TNR 1941 cabins, realistic Kyzyl street with cars & cafes, 5 Imperial Pavilions + hover-cars,
 *   3 Resistance Buildings + Mega-Building + flying cyber-cars, Highland Buddhist Monastery).
 * - Saddled rideable steppe horses, animal pens, furnished Tuvan Cafes, unique ritual shrines,
 *   Sayan mountains, Yenisei river & stuck-proof wide battle approaches!
 */
public class ArenaBuilder {

    // =========================================================================
    // STARTER TUVAN VILLAGE & COZY FURNISHED HOUSE (NO HOME KEEPER!)
    // =========================================================================
    public static BlockPos buildStarterHouse(ServerWorld world, BlockPos origin) {
        int ox = origin.getX();
        int oy = origin.getY();
        int oz = origin.getZ();

        // Level cozy village clearing (radius 28)
        for (int dx = -28; dx <= 28; dx++) {
            for (int dz = -28; dz <= 28; dz++) {
                if (dx * dx + dz * dz <= 28 * 28) {
                    fill(world, ox + dx, oy - 2, oz + dz, ox + dx, oy - 1, oz + dz, Blocks.DIRT);
                    set(world, ox + dx, oy - 1, oz + dz, Blocks.GRASS_BLOCK);
                    fill(world, ox + dx, oy, oz + dz, ox + dx, oy + 12, oz + dz, Blocks.AIR);
                }
            }
        }

        // Village dirt roads
        fill(world, ox - 2, oy - 1, oz + 5, ox + 2, oy - 1, oz + 22, Blocks.DIRT_PATH);
        fill(world, ox - 20, oy - 1, oz + 11, ox + 20, oy - 1, oz + 14, Blocks.DIRT_PATH);

        // 1. OUR MAIN COZY TUVAN TIMBER HOUSE (13x7x11)
        fill(world, ox - 6, oy - 1, oz - 5, ox + 6, oy - 1, oz + 5, Blocks.SPRUCE_PLANKS);
        fill(world, ox - 5, oy - 1, oz - 4, ox + 5, oy - 1, oz + 4, Blocks.OAK_PLANKS);

        for (int y = oy; y <= oy + 3; y++) {
            for (int x = ox - 6; x <= ox + 6; x++) {
                set(world, x, y, oz - 5, Blocks.SPRUCE_PLANKS);
                set(world, x, y, oz + 5, Blocks.SPRUCE_PLANKS);
            }
            for (int z = oz - 5; z <= oz + 5; z++) {
                set(world, ox - 6, y, z, Blocks.SPRUCE_PLANKS);
                set(world, ox + 6, y, z, Blocks.SPRUCE_PLANKS);
            }
        }
        for (int y = oy; y <= oy + 4; y++) {
            set(world, ox - 6, y, oz - 5, Blocks.SPRUCE_LOG);
            set(world, ox + 6, y, oz - 5, Blocks.SPRUCE_LOG);
            set(world, ox - 6, y, oz + 5, Blocks.SPRUCE_LOG);
            set(world, ox + 6, y, oz + 5, Blocks.SPRUCE_LOG);
            set(world, ox - 6, y, oz, Blocks.SPRUCE_LOG);
            set(world, ox + 6, y, oz, Blocks.SPRUCE_LOG);
        }
        for (int step = 0; step <= 4; step++) {
            fill(world, ox - 7 + step, oy + 4 + step, oz - 6, ox + 7 - step, oy + 4 + step, oz + 6,
                    step == 4 ? Blocks.DARK_OAK_SLAB : Blocks.DARK_OAK_PLANKS);
        }
        for (int step = 0; step <= 3; step++) {
            fill(world, ox - 5 + step, oy + 4 + step, oz - 5, ox + 5 - step, oy + 4 + step, oz - 5, Blocks.SPRUCE_PLANKS);
            fill(world, ox - 5 + step, oy + 4 + step, oz + 5, ox + 5 - step, oy + 4 + step, oz + 5, Blocks.SPRUCE_PLANKS);
        }

        // Front porch, door & flower boxes
        fill(world, ox - 3, oy - 1, oz + 6, ox + 3, oy - 1, oz + 7, Blocks.SPRUCE_PLANKS);
        set(world, ox - 3, oy, oz + 7, Blocks.SPRUCE_FENCE);
        set(world, ox + 3, oy, oz + 7, Blocks.SPRUCE_FENCE);
        set(world, ox - 3, oy + 1, oz + 7, Blocks.LANTERN);
        set(world, ox + 3, oy + 1, oz + 7, Blocks.LANTERN);
        set(world, ox, oy, oz + 5, Blocks.AIR);
        set(world, ox, oy + 1, oz + 5, Blocks.AIR);
        for (int wx : new int[]{ox - 4, ox - 3, ox + 3, ox + 4}) {
            set(world, wx, oy + 1, oz + 5, Blocks.GLASS_PANE);
            set(world, wx, oy + 2, oz + 5, Blocks.GLASS_PANE);
        }
        for (int wz : new int[]{oz - 3, oz - 2, oz + 2, oz + 3}) {
            set(world, ox - 6, oy + 1, wz, Blocks.GLASS_PANE);
            set(world, ox + 6, oy + 1, wz, Blocks.GLASS_PANE);
        }
        set(world, ox - 4, oy, oz + 6, Blocks.POTTED_POPPY);
        set(world, ox + 4, oy, oz + 6, Blocks.POTTED_DANDELION);

        // Cozy interior: stove + chimney, 3 beds, bookshelves, table, carpets
        fill(world, ox - 5, oy, oz - 4, ox - 4, oy + 8, oz - 4, Blocks.BRICKS);
        set(world, ox - 5, oy, oz - 3, Blocks.FURNACE);
        set(world, ox - 4, oy, oz - 3, Blocks.SMOKER);
        set(world, ox - 5, oy + 9, oz - 4, Blocks.CAMPFIRE);

        placeBed(world, ox + 5, oy, oz - 3, Blocks.RED_BED, Direction.NORTH);
        placeBed(world, ox + 3, oy, oz - 3, Blocks.LIGHT_BLUE_BED, Direction.NORTH);
        placeBed(world, ox + 1, oy, oz - 3, Blocks.YELLOW_BED, Direction.NORTH);

        fill(world, ox - 5, oy, oz + 1, ox - 5, oy + 2, oz + 3, Blocks.BOOKSHELF);
        set(world, ox - 5, oy, oz, Blocks.CRAFTING_TABLE);
        set(world, ox + 5, oy, oz + 2, Blocks.BARREL);
        set(world, ox + 5, oy + 1, oz + 2, Blocks.POTTED_FERN);
        set(world, ox + 5, oy, oz + 3, Blocks.BARREL);
        set(world, ox + 2, oy, oz + 2, Blocks.OAK_FENCE);
        set(world, ox + 2, oy + 1, oz + 2, Blocks.OAK_PRESSURE_PLATE);
        set(world, ox + 3, oy, oz + 2, Blocks.SPRUCE_STAIRS);
        set(world, ox + 1, oy, oz + 2, Blocks.SPRUCE_STAIRS);
        fill(world, ox - 2, oy, oz - 1, ox + 2, oy, oz + 1, Blocks.RED_CARPET);
        set(world, ox, oy, oz, Blocks.YELLOW_CARPET);
        set(world, ox - 3, oy + 3, oz - 2, Blocks.LANTERN);
        set(world, ox + 3, oy + 3, oz - 2, Blocks.LANTERN);
        set(world, ox - 3, oy + 3, oz + 3, Blocks.LANTERN);
        set(world, ox + 3, oy + 3, oz + 3, Blocks.LANTERN);

        // Starter Chest — ONLY Time Watch, Music Player & Basic Home Essentials!
        BlockPos chestPos = new BlockPos(ox - 1, oy, oz - 4);
        set(world, chestPos.getX(), chestPos.getY(), chestPos.getZ(), Blocks.CHEST);
        BlockEntity be = world.getBlockEntity(chestPos);
        if (be instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(ModItems.TIME_WATCH, 1));
            chest.setStack(1, new ItemStack(ModItems.TUVA_MUSIC_PLAYER, 1));
            chest.setStack(2, new ItemStack(ModItems.TUVA_TEA, 3));
            chest.setStack(3, new ItemStack(ModItems.TUVA_BOORZAK, 6));
            chest.setStack(4, new ItemStack(Items.BREAD, 9));
            chest.setStack(5, new ItemStack(Items.TORCH, 16));
            chest.setStack(6, new ItemStack(Items.WOODEN_SWORD, 3));
            chest.setStack(7, new ItemStack(Items.LEATHER_CHESTPLATE, 3));
        }
        spawnLabel(world, ox - 0.5, oy + 1.4, oz - 3.5, "§6§l✦ СУНДУК ДОМА: ЧАСЫ ВРЕМЕНИ И ПЛЕЕР «КЫЗЫЛ-БИТ» ✦");

        // 2. SURROUNDING TUVAN VILLAGE: 2 Neighbor Cabins + Furnished Village Cafe «Степной Очаг»!
        buildTimberCabin(world, ox - 16, oy, oz + 18, 7, 7, Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, false);
        buildTimberCabin(world, ox + 16, oy, oz + 18, 7, 7, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, false);
        buildCafeCabin(world, ox - 15, oy, oz + 3, "§6§l☕ ЧАЙНАЯ «СТЕПНОЙ ОЧАГ» ☕");
        buildVillageWell(world, ox, oy, oz + 13);

        // Pond & footbridge
        for (int dx = -24; dx <= -16; dx++) {
            for (int dz = -14; dz <= -4; dz++) {
                if ((dx + 20) * (dx + 20) + (dz + 9) * (dz + 9) <= 18) {
                    set(world, ox + dx, oy - 1, oz + dz, Blocks.WATER);
                    set(world, ox + dx, oy - 2, oz + dz, Blocks.SAND);
                }
            }
        }
        fill(world, ox - 22, oy, oz - 9, ox - 18, oy, oz - 9, Blocks.SPRUCE_SLAB);

        // Animal Pen + Saddled Village Horse!
        buildAnimalPen(world, ox + 15, oy, oz - 2, 9, 8, EntityType.SHEEP, EntityType.COW, EntityType.CHICKEN);
        spawnSaddledHorse(world, ox + 10.5, oy, oz + 6.5, "§eСтепной Конь (Можно скакать!)");

        // Trees & flowers
        int[][] startTrees = {{-18, -18}, {-8, -16}, {10, -16}, {20, -14}, {-23, 10}, {24, 6}, {-8, 24}, {9, 24}};
        for (int i = 0; i < startTrees.length; i++) {
            if (i % 2 == 0) buildSpruceTree(world, ox + startTrees[i][0], oy, oz + startTrees[i][1], 6);
            else buildBirchTree(world, ox + startTrees[i][0], oy, oz + startTrees[i][1], 5);
        }
        scatterNature(world, ox, oy, oz, 26, 12, new Random(101));

        // Authentic Tuvan Village NPCs (NO "Дедушка-Хранитель"!)
        spawnStoryNpc(world, ox - 10.5, oy, oz + 4.5, 3, "home_cafe_host", "§6§lХозяйка Чайной «Степной Очаг» §7[ПКМ: Обед за поручение]");
        spawnStoryNpc(world, ox + 9.5, oy, oz + 2.5, 1, "home_neighbor", "§a§lСосед-Табунщик §7[ПКМ: Поручение и Конь]");
        spawnPeacefulVillagers(world, oy, new double[][]{{ox - 9, oz + 12}, {ox + 8, oz + 12}, {ox - 2, oz + 18}, {ox + 5, oz + 18}},
                "§aЖитель деревни");

        return new BlockPos(ox, oy, oz + 2);
    }

    // =========================================================================
    // BUILD ALL 8 ERAS
    // =========================================================================
    public static void buildEraArena(ServerWorld world, TuvaEra era) {
        int y = 64;
        switch (era) {
            case SCYTHIAN -> buildScythianEra(world, y);
            case MONGOL -> buildMongolEra(world, y);
            case BELOTSARSK_1914 -> buildBelotsarsk1914Era(world, y);
            case FRONT_1941 -> buildFront1941Era(world, y);
            case MODERN_KYZYL -> buildModernKyzylEra(world, y);
            case DOG_EMPIRE -> buildDogEmpireEra(world, y);
            case SHANGHAI_2099 -> buildShanghai2099Era(world, y);
            case THUNDER_RIFT -> buildThunderRiftEra(world, y);
            default -> {}
        }
    }

    // =========================================================================
    // ERA I: СКИФЫ — 7 ЮРТ + КОЧЕВАЯ ТРАПЕЗНАЯ + ЗАГОН + ОСЕДЛАННЫЕ КОНИ + КУРГАН НА ХОЛМЕ!
    // =========================================================================
    private static void buildScythianEra(ServerWorld world, int y) {
        Random rng = new Random(1001);
        buildTuvanMountains(world, y, 54, 70, Blocks.STONE, Blocks.GRASS_BLOCK, Blocks.SNOW_BLOCK, rng);
        buildYeniseiRiver(world, y, -32, -40, 50, Blocks.SAND, Blocks.OAK_PLANKS, 0);
        scatterTrees(world, y, 30, 52, 32, true, true, rng);
        scatterNature(world, 0, y, 4, 48, 22, rng);

        // Clean settlement square, branching steppe paths & WIDE OPEN battle road (x=-5..5, z=14..46)!
        fill(world, -24, y - 1, -24, 24, y - 1, 14, Blocks.GRASS_BLOCK);
        fill(world, -5, y - 1, -18, 5, y - 1, 46, Blocks.DIRT_PATH);
        fill(world, -24, y - 1, -2, 24, y - 1, 2, Blocks.DIRT_PATH);
        fill(world, -22, y - 1, -14, 22, y - 1, -12, Blocks.DIRT_PATH);

        // 7 SCYTHIAN YURTS! (6 residential yurts + 1 furnished Nomad Dining Yurt Cafe!)
        buildYurt(world, -16, y, -18, Blocks.WHITE_WOOL, Blocks.ORANGE_WOOL, false);
        buildYurt(world, 0,   y, -22, Blocks.WHITE_WOOL, Blocks.GOLD_BLOCK, false);
        buildYurt(world, 16,  y, -18, Blocks.WHITE_WOOL, Blocks.YELLOW_WOOL, false);
        buildYurt(world, -22, y, -7,  Blocks.WHITE_WOOL, Blocks.RED_WOOL, false);
        buildYurt(world, 22,  y, -7,  Blocks.WHITE_WOOL, Blocks.ORANGE_WOOL, false);
        buildYurt(world, -16, y, 7,   Blocks.WHITE_WOOL, Blocks.YELLOW_WOOL, false);
        // 7th Yurt: Furnished Scythian Tea & Meat Cafe Yurt!
        buildYurt(world, 16,  y, 7,   Blocks.WHITE_WOOL, Blocks.RED_WOOL, true);
        spawnLabel(world, 16.5, y + 5.8, 7.5, "§6§l🍖 КОЧЕВАЯ ТРАПЕЗНАЯ ЮРТА 🍖");

        // Central Square Campfire & Wide Open Palisade Gate (z=15)
        set(world, 0, y, 0, Blocks.CAMPFIRE);
        fill(world, -22, y, 15, -6, y + 2, 15, Blocks.SPRUCE_LOG);
        fill(world, 6, y, 15, 22, y + 2, 15, Blocks.SPRUCE_LOG);
        set(world, -6, y + 3, 15, Blocks.CAMPFIRE);
        set(world, 6, y + 3, 15, Blocks.CAMPFIRE);

        // Animal Pen + 2 Saddled Steppe Horses ready for the Horseback Riding Quest!
        buildAnimalPen(world, -12, y, -7, 9, 8, EntityType.HORSE, EntityType.SHEEP, EntityType.SHEEP, EntityType.COW);
        spawnSaddledHorse(world, -6.5, y, -6.5, "§6Скифский Скакун §7[ПКМ: Поскакать]");
        spawnSaddledHorse(world, -6.5, y, -9.5, "§6Степной Конь §7[ПКМ: Поскакать]");

        // GOLDEN KURGAN ARZHAAN safely on the EASTERN HILL (x = +34, z = +18) — NEVER blocks enemies!
        int kx = 34, kz = 18;
        for (int r = 9; r >= 2; r -= 2) {
            int dy = (9 - r) / 2;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz <= r * r) {
                        Block b = (dy >= 3 && dx * dx + dz * dz <= 9) ? Blocks.GOLD_BLOCK : Blocks.COBBLESTONE;
                        set(world, kx + dx, y + dy, kz + dz, b);
                    }
                }
            }
        }
        for (int s = 0; s < 4; s++) {
            fill(world, kx - 10 + s * 2, y + s, kz - 1, kx - 9 + s * 2, y + s, kz + 1, Blocks.STONE_BRICK_SLAB);
        }
        set(world, kx, y + 4, kz, Blocks.CAMPFIRE);
        set(world, kx - 2, y + 4, kz, Blocks.GOLD_BLOCK);
        set(world, kx + 2, y + 4, kz, Blocks.GOLD_BLOCK);
        spawnLabel(world, kx + 0.5, y + 6.2, kz + 0.5, "§6§l☀ КУРГАН АРЖААН • РИТУАЛ ЗОЛОТОГО ОЛЕНЯ ☀");

        placeSupplyChest(world, new BlockPos(9, y, -4),
                new ItemStack(ModItems.SCYTHIAN_BOW, 3), new ItemStack(ModItems.NOMAD_SABER, 3),
                new ItemStack(Items.ARROW, 64), new ItemStack(Items.SHIELD, 3), new ItemStack(ModItems.TUVA_TEA, 3));
        placeSingleRelicChest(world, new BlockPos(kx, y + 4, kz + 2), ModItems.SCYTHIAN_GOLD, ModItems.TUVA_BOORZAK);

        // NPCs: Commander, Elder, Shepherd, Cafe Host + 6 peaceful residents!
        spawnStoryNpc(world, 3.5, y, 12.5, 2, "scythian_commander", "§c§lСкифский Воевода §7[ПКМ: Оружие и Волны]");
        spawnStoryNpc(world, -3.5, y, -2.5, 1, "scythian_elder", "§6§lСкифский Старейшина §7[ПКМ: Ритуал и Квест]");
        spawnStoryNpc(world, -8.5, y, -4.5, 3, "scythian_shepherd", "§a§lСтепной Табунщик §7[ПКМ: Квест на лошади!]");
        spawnStoryNpc(world, 12.5, y, 9.5, 3, "scythian_cafe_host", "§e§lХозяйка Трапезной Юрты §7[ПКМ: Еда за поручение]");
        spawnPeacefulVillagers(world, y, new double[][]{{-12, 4}, {10, 4}, {-10, -15}, {10, -15}, {-18, -2}, {18, -2}}, "§eСкифский житель");
    }

    // =========================================================================
    // ERA II: КАГАНАТЫ И ОРДА — 7 ОБЫЧНЫХ ЮРТ + 1 БОЛЬШАЯ ХАНСКАЯ ЮРТА!
    // =========================================================================
    private static void buildMongolEra(ServerWorld world, int y) {
        Random rng = new Random(2002);
        buildTuvanMountains(world, y, 54, 70, Blocks.ANDESITE, Blocks.GRASS_BLOCK, Blocks.SNOW_BLOCK, rng);
        buildYeniseiRiver(world, y, -32, -40, 50, Blocks.GRAVEL, Blocks.SPRUCE_PLANKS, 4);
        scatterTrees(world, y, 30, 52, 34, true, true, rng);
        scatterNature(world, 0, y, 4, 48, 24, rng);

        fill(world, -5, y - 1, -22, 5, y - 1, 46, Blocks.DIRT_PATH);
        fill(world, -24, y - 1, -2, 24, y - 1, 2, Blocks.DIRT_PATH);
        fill(world, -22, y - 1, -13, 22, y - 1, -11, Blocks.DIRT_PATH);

        // 1 BIG KHAN'S GREAT YURT (Center-North at 0, y, -24, radius 5, golden dome!)
        buildBigKhanYurt(world, 0, y, -24);
        spawnLabel(world, 0.5, y + 7.8, -23.5, "§b§l👑 БОЛЬШАЯ ХАНСКАЯ ЮРТА 👑");

        // 7 REGULAR NOMADIC YURTS! (6 residential + 1 furnished Tavern Yurt «Алдын-Шай»!)
        buildYurt(world, -16, y, -18, Blocks.WHITE_WOOL, Blocks.BLUE_WOOL, false);
        buildYurt(world, 16,  y, -18, Blocks.WHITE_WOOL, Blocks.CYAN_WOOL, false);
        buildYurt(world, -23, y, -7,  Blocks.WHITE_WOOL, Blocks.YELLOW_WOOL, false);
        buildYurt(world, 23,  y, -7,  Blocks.WHITE_WOOL, Blocks.BLUE_WOOL, false);
        buildYurt(world, -20, y, 7,   Blocks.WHITE_WOOL, Blocks.RED_WOOL, false);
        buildYurt(world, 20,  y, 7,   Blocks.WHITE_WOOL, Blocks.CYAN_WOOL, false);
        // 7th regular yurt: Furnished Steppe Cafe-Yurt «Алдын-Шай»!
        buildYurt(world, -11, y, 7,   Blocks.WHITE_WOOL, Blocks.ORANGE_WOOL, true);
        spawnLabel(world, -10.5, y + 5.8, 7.5, "§6§l☕ ЮРТА-ТРАКТИР «АЛДЫН-ШАЙ» ☕");

        // Watchtowers flanking the wide open road
        buildWatchtower(world, -9, y, 16);
        buildWatchtower(world, 9, y, 16);

        // Animal Pen + 2 Saddled War Horses!
        buildAnimalPen(world, 12, y, -6, 9, 8, EntityType.HORSE, EntityType.GOAT, EntityType.SHEEP, EntityType.SHEEP);
        spawnSaddledHorse(world, 6.5, y, -6.5, "§bХанский Скакун §7[ПКМ: Поскакать]");
        spawnSaddledHorse(world, 6.5, y, -9.5, "§bСтепной Конь §7[ПКМ: Поскакать]");

        // UNIQUE ERA II RITUAL: Sacred Shamanic Ovaa on Western Bluff (-22, y, -22)
        int rx = -22, rz = -22;
        fill(world, rx - 3, y, rz - 3, rx + 3, y, rz + 3, Blocks.MOSSY_COBBLESTONE);
        set(world, rx, y + 1, rz, Blocks.SOUL_CAMPFIRE);
        buildBirchTree(world, rx - 2, y + 1, rz - 2, 6);
        set(world, rx + 2, y + 1, rz, Blocks.OAK_FENCE);
        set(world, rx + 2, y + 2, rz, Blocks.LIGHT_BLUE_WOOL);
        set(world, rx - 2, y + 1, rz + 2, Blocks.OAK_FENCE);
        set(world, rx - 2, y + 2, rz + 2, Blocks.YELLOW_WOOL);
        spawnLabel(world, rx + 0.5, y + 5.0, rz + 0.5, "§d§l🥁 СВЯЩЕННЫЙ ОВАА • РИТУАЛ ДУХОВ-ВОЛКОВ 🥁");

        placeSingleRelicChest(world, new BlockPos(0, y, -24), ModItems.HORDE_SCROLL, ModItems.TUVA_TEA);

        spawnStoryNpc(world, 3.5, y, 13.0, 2, "mongol_commander", "§c§lСотник Степного Аала §7[ПКМ: Начать оборону]");
        spawnStoryNpc(world, rx + 2.5, y, rz + 3.0, 0, "tuva_shaman", "§d§lВеликий Шаман Тывы §7[ПКМ: Бубен, Хөөмей, Ритуал]");
        spawnStoryNpc(world, 8.5, y, -1.5, 1, "mongol_herder", "§b§lХранитель Табуна §7[ПКМ: Квест Хөөмей и Лошади]");
        spawnStoryNpc(world, -10.5, y, 11.5, 3, "mongol_cafe_host", "§e§lПовар «Алдын-Шай» §7[ПКМ: Еда и Броня за квест]");
        spawnPeacefulVillagers(world, y, new double[][]{{-14, -4}, {14, 4}, {-8, -16}, {8, -16}, {-16, 2}, {16, -12}}, "§bЖитель аала");
    }

    // =========================================================================
    // ERA III: БЕЛОЦАРСК 1914 — 7 ДЕРЕВЯННЫХ ИЗБ + ЧАЙНАЯ + ОБОЗ + ЕНИСЕЙ + ЛОШАДИ!
    // =========================================================================
    private static void buildBelotsarsk1914Era(ServerWorld world, int y) {
        Random rng = new Random(3003);
        buildTuvanMountains(world, y, 54, 70, Blocks.STONE, Blocks.PODZOL, Blocks.SNOW_BLOCK, rng);
        buildYeniseiRiver(world, y, -29, -40, 50, Blocks.GRAVEL, Blocks.SPRUCE_PLANKS, 0);
        scatterTrees(world, y, 30, 52, 46, true, false, rng);
        scatterNature(world, 0, y, 4, 46, 24, rng);

        fill(world, -5, y - 1, -24, 5, y - 1, 46, Blocks.DIRT_PATH);
        fill(world, -26, y - 1, -2, 24, y - 1, 2, Blocks.DIRT_PATH);
        fill(world, -22, y - 1, -13, 22, y - 1, -11, Blocks.DIRT_PATH);

        // 7 SIBERIAN LOG CABINS (ИЗБ) lining the Belotsarsk streets!
        buildTimberCabin(world, -14, y, -20, 7, 7, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, 0,   y, -22, 9, 7, Blocks.OAK_PLANKS,    Blocks.SPRUCE_PLANKS,   false);
        buildTimberCabin(world, 14,  y, -20, 7, 7, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, -18, y, -8,  7, 7, Blocks.OAK_PLANKS,    Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, 18,  y, -8,  7, 7, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, 18,  y, 7,   7, 7, Blocks.OAK_PLANKS,    Blocks.SPRUCE_PLANKS,   false);
        // 7th Cabin: Furnished Siberian Tea House «У Енисея»!
        buildCafeCabin(world, -15, y, 8, "§e§l☕ ЧАЙНАЯ «У ЕНИСЕЯ» (1914) ☕");

        // Convoy Wagon parked on square
        fill(world, 7, y, 5, 11, y, 10, Blocks.OAK_PLANKS);
        fill(world, 7, y + 1, 6, 11, y + 2, 9, Blocks.WHITE_WOOL);
        set(world, 7, y, 5, Blocks.DARK_OAK_LOG); set(world, 11, y, 5, Blocks.DARK_OAK_LOG);
        set(world, 7, y, 10, Blocks.DARK_OAK_LOG); set(world, 11, y, 10, Blocks.DARK_OAK_LOG);

        // Frontier Outpost Gate (Wide open center!)
        fill(world, -20, y, 16, -6, y + 2, 16, Blocks.SPRUCE_FENCE);
        fill(world, 6, y, 16, 20, y + 2, 16, Blocks.SPRUCE_FENCE);
        set(world, -6, y + 3, 16, Blocks.LANTERN);
        set(world, 6, y + 3, 16, Blocks.LANTERN);

        // Frontier Stables & Saddled Horses
        buildAnimalPen(world, 11, y, -5, 8, 7, EntityType.HORSE, EntityType.COW, EntityType.COW);
        spawnSaddledHorse(world, 6.5, y, -6.5, "§eОбозный Скакун 1914 §7[ПКМ: Поскакать]");

        // UNIQUE ERA III RITUAL: «Обряд Освящения Дороги (Артыш)» by the Yenisei Bridge (-22, y, 3)
        int rx = -22, rz = 3;
        fill(world, rx - 2, y, rz - 2, rx + 2, y, rz + 2, Blocks.COBBLESTONE);
        set(world, rx, y + 1, rz, Blocks.CAMPFIRE);
        set(world, rx, y + 1, rz - 2, Blocks.SPRUCE_LEAVES);
        set(world, rx - 2, y + 1, rz, Blocks.LANTERN);
        set(world, rx + 2, y + 1, rz, Blocks.LANTERN);
        spawnLabel(world, rx + 0.5, y + 4.0, rz + 0.5, "§e§l🌿 БЕРЕГ ЕНИСЕЯ • ОБРЯД «АРТЫШ» 🌿");

        placeSingleRelicChest(world, new BlockPos(9, y + 1, 7), ModItems.BELOTSARSK_DISPATCH, ModItems.MINUSINSK_KVASS);

        spawnStoryNpc(world, 3.5, y, 14.0, 2, "commander_1914", "§c§lОфицер Заставы 1914 §7[ПКМ: Револьвер и Волны]");
        spawnStoryNpc(world, -6.0, y, -3.5, 1, "guide_1914", "§e§lПроводник Обоза §7[ПКМ: Обряд и Квест]");
        spawnStoryNpc(world, 11.5, y, -12.5, 3, "merchant_1914", "§6§lКупец Белоцарска §7[ПКМ: Посылка]");
        spawnStoryNpc(world, -10.5, y, 9.5, 3, "cafe_1914_host", "§e§lХозяин Чайной 1914 §7[ПКМ: Обед за поручение]");
        spawnPeacefulVillagers(world, y, new double[][]{{-10, -14}, {8, -14}, {-10, 2}, {12, 2}, {0, -15}, {-14, -2}}, "§eЖитель Белоцарска");
    }

    // =========================================================================
    // ERA IV: ФРОНТ ТНР 1941 — 8 ИЗБ + ПОЛЕВАЯ КУХНЯ + МЕДПАЛАТКА + ОКОПЫ + ДОТ!
    // =========================================================================
    private static void buildFront1941Era(ServerWorld world, int y) {
        Random rng = new Random(4004);
        buildTuvanMountains(world, y, 54, 70, Blocks.DEEPSLATE, Blocks.COARSE_DIRT, Blocks.SNOW_BLOCK, rng);
        buildYeniseiRiver(world, y, -32, -40, 50, Blocks.GRAVEL, Blocks.DARK_OAK_PLANKS, -2);
        scatterTrees(world, y, 30, 52, 34, true, false, rng);

        fill(world, -5, y - 1, -24, 5, y - 1, 46, Blocks.COARSE_DIRT);
        fill(world, -26, y - 1, -4, 26, y - 1, 2, Blocks.DIRT_PATH);
        fill(world, -24, y - 1, -15, 24, y - 1, -13, Blocks.DIRT_PATH);

        // 8 WOODEN VILLAGE CABINS (ИЗБ) behind the frontline!
        buildTimberCabin(world, -20, y, -22, 7, 7, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS, false);
        buildTimberCabin(world, -10, y, -22, 7, 7, Blocks.SPRUCE_PLANKS,   Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, 10,  y, -22, 7, 7, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS, false);
        buildTimberCabin(world, 20,  y, -22, 7, 7, Blocks.SPRUCE_PLANKS,   Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, -22, y, -9,  7, 7, Blocks.SPRUCE_PLANKS,   Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, 22,  y, -9,  7, 7, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS, false);
        buildTimberCabin(world, -22, y, 5,   7, 7, Blocks.SPRUCE_PLANKS,   Blocks.DARK_OAK_PLANKS, false);
        // 8th Cabin: Furnished TNR Field Kitchen & Canteen!
        buildCafeCabin(world, 20, y, 5, "§a§l🍲 ПОЛЕВАЯ КУХНЯ ТНР (1941) 🍲");

        // Field Medical Tent
        fill(world, -15, y, -2, -9, y + 3, 4, Blocks.WHITE_WOOL);
        fill(world, -14, y, -1, -10, y + 2, 3, Blocks.AIR);
        set(world, -12, y + 3, 1, Blocks.RED_WOOL);
        fill(world, -9, y, 0, -9, y + 1, 2, Blocks.AIR);
        placeBed(world, -14, y, 0, Blocks.WHITE_BED, Direction.NORTH);
        set(world, -12, y + 2, 1, Blocks.LANTERN);

        // TNR Cavalry Horse Pen + Saddled Cavalry Horse
        buildAnimalPen(world, 12, y, -8, 8, 7, EntityType.HORSE, EntityType.HORSE, EntityType.SHEEP);
        spawnSaddledHorse(world, 7.0, y, -8.5, "§aКавалерийский Конь ТНР");

        // Defensive Trench & Pillbox Line (z=16, wide open center!)
        fill(world, -22, y, 16, -6, y + 1, 16, Blocks.SANDSTONE);
        fill(world, -22, y + 2, 16, -6, y + 2, 16, Blocks.IRON_BARS);
        fill(world, 6, y, 16, 22, y + 1, 16, Blocks.SANDSTONE);
        fill(world, 6, y + 2, 16, 22, y + 2, 16, Blocks.IRON_BARS);
        fill(world, -15, y, 10, -9, y + 3, 14, Blocks.STONE_BRICKS);
        fill(world, -14, y, 11, -10, y + 2, 13, Blocks.AIR);
        fill(world, -13, y + 1, 14, -11, y + 1, 14, Blocks.AIR);

        // UNIQUE ERA IV RITUAL: Eternal Flame Memorial at (0, y, -16)
        fill(world, -3, y, -18, 3, y, -14, Blocks.POLISHED_ANDESITE);
        set(world, 0, y + 1, -16, Blocks.CAMPFIRE);
        set(world, -2, y + 1, -16, Blocks.RED_BANNER);
        set(world, 2, y + 1, -16, Blocks.RED_BANNER);
        spawnLabel(world, 0.5, y + 4.2, -15.5, "§c§l🔥 ВЕЧНЫЙ КОСТЁР ТНР • ОГНЕННЫЙ ОБЕРЕГ ВОИНОВ 🔥");

        placeSingleRelicChest(world, new BlockPos(-12, y, 12), ModItems.FRONTLINE_AMMO, ModItems.MINUSINSK_BAIKAL);

        spawnStoryNpc(world, 3.5, y, 13.5, 2, "commissar_1941", "§c§lКомиссар ТНР 1941 §7[ПКМ: Мосина и Волны]");
        spawnStoryNpc(world, -7.5, y, 1.5, 3, "medic_1941", "§a§lВоенный Фельдшер §7[ПКМ: Медпалатка]");
        spawnStoryNpc(world, 0.5, y, -12.0, 1, "elder_1941", "§6§lСтароста Деревни §7[ПКМ: Огненный Оберег]");
        spawnStoryNpc(world, 15.5, y, 6.5, 3, "cafe_1941_cook", "§e§lПовар Полевой Кухни §7[ПКМ: Обед за поручение]");
        spawnPeacefulVillagers(world, y, new double[][]{{-12, -16}, {12, -16}, {-14, -6}, {10, 6}, {-8, 8}, {14, -2}}, "§7Житель ТНР");
    }

    // =========================================================================
    // ERA V: НАСТОЯЩАЯ УЛИЦА КЫЗЫЛА (Асфальт, Зебра, 6 Домов, Машины, Кафе «Тос-Карак», Ларёк, Центр Азии!)
    // =========================================================================
    private static void buildModernKyzylEra(ServerWorld world, int y) {
        Random rng = new Random(5005);
        // Mount Dogee & Sayan horizon!
        buildTuvanMountains(world, y, 56, 72, Blocks.STONE, Blocks.GRASS_BLOCK, Blocks.WHITE_CONCRETE, rng);
        buildYeniseiRiver(world, y, -32, -42, 50, Blocks.SAND, Blocks.STONE_BRICKS, 4);
        scatterTrees(world, y, 32, 54, 24, true, true, rng);

        // REALISTIC KYZYL STREET (Wide paved sidewalks + 2-lane asphalt street + crosswalks + streetlights!)
        fill(world, -26, y - 1, -28, 26, y - 1, 22, Blocks.SMOOTH_STONE);        // Sidewalks & Embankment Plaza
        fill(world, -7,  y - 1, -28, 7,  y - 1, 46, Blocks.GRAY_CONCRETE);       // Main Kyzyl Asphalt Avenue!
        // White road center dashes
        for (int z = -26; z <= 42; z += 4) {
            set(world, 0, y - 1, z, Blocks.WHITE_CONCRETE);
            set(world, 0, y - 1, z + 1, Blocks.WHITE_CONCRETE);
        }
        // Pedestrian Zebra Crosswalks at z = -8 and z = 12
        for (int x = -6; x <= 6; x += 2) {
            fill(world, x, y - 1, -9, x, y - 1, -7, Blocks.WHITE_CONCRETE);
            fill(world, x, y - 1, 11, x, y - 1, 13, Blocks.WHITE_CONCRETE);
        }
        // Modern Streetlights & Benches along the Kyzyl Boulevard!
        for (int z = -22; z <= 14; z += 12) {
            buildStreetLamp(world, -9, y, z, true);
            buildStreetLamp(world, 9, y, z, false);
        }

        // MULTI-STORY KYZYL STREET BUILDINGS (Left & Right — iconic panel/brick blocks, empty shells inside!)
        buildModernBuilding(world, -18, y, -22, 11, 11, 9, Blocks.BRICKS,              Blocks.WHITE_CONCRETE);
        buildModernBuilding(world, 18,  y, -22, 11, 12, 9, Blocks.LIGHT_GRAY_CONCRETE, Blocks.YELLOW_CONCRETE);
        buildModernBuilding(world, -18, y, -10, 11, 10, 9, Blocks.WHITE_CONCRETE,      Blocks.LIGHT_BLUE_CONCRETE);
        buildModernBuilding(world, 18,  y, -10, 11, 11, 9, Blocks.TERRACOTTA,          Blocks.WHITE_CONCRETE);
        buildModernBuilding(world, -18, y, 14,  10, 9,  8, Blocks.YELLOW_TERRACOTTA,   Blocks.RED_CONCRETE);

        // IMPORTANT FURNISHED BUILDING #1: Кафе «Тос-Карак» (Буузная на улице Кызыла!) at (17, y, 4)
        buildModernCafe(world, 17, y, 4, "§6§l🥟 КАФЕ «ТОС-КАРАК» (БУУЗЫ И ШАЙ) 🥟", Blocks.RED_TERRACOTTA, Blocks.YELLOW_CONCRETE);

        // IMPORTANT FURNISHED BUILDING #2: Ларёк «Напитки из Минусинска» at (-15, y, 2)
        fill(world, -19, y, -1, -12, y + 3, 5, Blocks.BLUE_CONCRETE);
        fill(world, -18, y, 0,  -13, y + 2, 4, Blocks.AIR);
        fill(world, -12, y + 1, 0, -12, y + 2, 4, Blocks.GLASS); // Facing street!
        fill(world, -19, y + 4, -1, -12, y + 4, 5, Blocks.YELLOW_CONCRETE);
        set(world, -15, y + 2, 2, Blocks.SEA_LANTERN);
        spawnLabel(world, -15.5, y + 5.3, 2.0, "§e§l🥤 ЛАРЁК: НАПИТКИ ИЗ МИНУСИНСКА 🥤");

        // Bus Stop Shelter along the sidewalk (-10, y, -16)
        fill(world, -11, y, -18, -10, y + 3, -14, Blocks.LIGHT_BLUE_STAINED_GLASS);
        fill(world, -11, y + 3, -18, -9, y + 3, -14, Blocks.BLUE_CONCRETE);
        set(world, -10, y, -16, Blocks.OAK_STAIRS);

        // GOLDEN «ЦЕНТР АЗИИ» OBELISK MONUMENT on the Plaza (0, y, -2) — shifted to plaza square side (-15, y, -2) or nice central roundabout!
        // Let's place it cleanly on a Roundabout Square at (0, y, 2) so street cars sit neatly before/beside it!
        fill(world, -3, y, -1, 3, y, 5, Blocks.QUARTZ_BLOCK);
        fill(world, -2, y + 1, 0, 2, y + 1, 4, Blocks.GOLD_BLOCK);
        for (int h = 2; h <= 14; h++) {
            set(world, 0, y + h, 2, Blocks.GOLD_BLOCK);
            if (h < 8) {
                set(world, -1, y + h, 2, Blocks.QUARTZ_PILLAR);
                set(world, 1, y + h, 2, Blocks.QUARTZ_PILLAR);
            }
        }
        set(world, 0, y + 15, 2, Blocks.SEA_LANTERN);
        spawnLabel(world, 0.5, y + 16.5, 2.5, "§6§l★ ОБЕЛИСК «ЦЕНТР АЗИИ» — УЛИЦА КЫЗЫЛА ★");

        // 4 DECORATIVE VOXEL CARS ON THE KYZYL STREET (pure vibe, parked neatly on the lanes!)
        buildRoadCar(world, -4, y, -20, Blocks.WHITE_CONCRETE,  true);  // White Sedan (Lada/Toyota vibe)
        buildRoadCar(world,  4, y, -15, Blocks.YELLOW_CONCRETE, false); // Yellow Kyzyl Taxi!
        buildRoadCar(world, -4, y, -12, Blocks.BLUE_CONCRETE,   true);  // Blue SUV
        buildRoadCar(world,  4, y,  16, Blocks.RED_CONCRETE,    false); // Red Hatchback near square

        // Petting Park Yard & «Обряд Белой Пищи (Ак Чем)»
        buildAnimalPen(world, 17, y, 14, 8, 8, EntityType.CAT, EntityType.SHEEP, EntityType.WOLF);
        fill(world, -24, y, 6, -20, y, 10, Blocks.QUARTZ_BLOCK);
        set(world, -22, y + 1, 8, Blocks.CAULDRON);
        set(world, -24, y + 1, 6, Blocks.LIGHT_BLUE_BANNER);
        set(world, -20, y + 1, 10, Blocks.WHITE_BANNER);
        spawnLabel(world, -21.5, y + 3.8, 8.5, "§b§l🥛 НАБЕРЕЖНАЯ • ОБРЯД «АК ЧЕМ» 🥛");

        // 4 Friendly Sentient Tuva Dogs hanging out on Kyzyl street!
        int[][] dogSpots = {{-6, 0}, {6, 0}, {-6, 8}, {6, 8}};
        String[] dogNames = {"§eПёс-Философ", "§eСтарший Пёс Кызыла", "§eПёс-Экономист", "§eУчёный Пёс Тывы"};
        for (int i = 0; i < dogSpots.length; i++) {
            BipedalDogEntity dog = ModEntities.BIPEDAL_DOG.create(world);
            if (dog != null) {
                dog.configure(BipedalDogEntity.VAR_FRIENDLY_TUVA, 1.0f, 120.0, 1.0, 0.24);
                dog.setCustomName(Text.literal(dogNames[i]));
                dog.setCustomNameVisible(true);
                dog.setPersistent();
                dog.refreshPositionAndAngles(dogSpots[i][0] + 0.5, y, dogSpots[i][1] + 0.5, 180f, 0f);
                world.spawnEntity(dog);
            }
        }

        placeSingleRelicChest(world, new BlockPos(-10, y, -16), ModItems.TUVA_SHAWARMA, ModItems.MINUSINSK_TARKHUN);

        spawnStoryNpc(world, 3.5, y, 12.5, 2, "kyzyl_commander", "§c§lОфицер Обороны Кызыла §7[ПКМ: Перехват дронов]");
        spawnStoryNpc(world, -10.5, y, 2.5, 3, "minusinsk_vendor", "§b§lПродавец «Минусинск» §7[ПКМ: Напитки за поручение]");
        spawnStoryNpc(world, 11.0, y, 4.5, 3, "kyzyl_cafe_chef", "§6§lПовар «Тос-Карак» §7[ПКМ: Буузы и Броня за квест]");
        spawnStoryNpc(world, -19.0, y, 8.5, 5, "kyzyl_elder", "§6§lХранитель Центра Азии §7[ПКМ: Обряд]");
        spawnPeacefulVillagers(world, y, new double[][]{{-9, -12}, {9, -12}, {-9, -4}, {9, -4}, {-10, 10}, {10, 10}}, "§fЖитель Кызыла");
    }

    // =========================================================================
    // ERA VI: ВЕЛИКАЯ ИМПЕРИЯ ПСОВ — 5 ЗОЛОТЫХ ПАВИЛЬОНОВ + КАФЕ + ИМПЕРСКИЕ И ЛЕТАЮЩИЕ МАШИНЫ!
    // =========================================================================
    private static void buildDogEmpireEra(ServerWorld world, int y) {
        Random rng = new Random(6006);
        buildTuvanMountains(world, y, 54, 70, Blocks.RED_SANDSTONE, Blocks.GOLD_ORE, Blocks.GOLD_BLOCK, rng);
        buildYeniseiRiver(world, y, -32, -40, 50, Blocks.GOLD_BLOCK, Blocks.QUARTZ_BLOCK, 0);
        scatterTrees(world, y, 32, 52, 22, false, true, rng);

        fill(world, -26, y - 1, -24, 26, y - 1, 22, Blocks.RED_SANDSTONE);
        fill(world, -6, y - 1, -22, 6, y - 1, 46, Blocks.GOLD_BLOCK);

        // 5 GRAND GOLDEN IMPERIAL PAVILIONS! (4 noble pavilions + 1 furnished Imperial Cafe!)
        buildImperialPavilion(world, -18, y, -18, false);
        buildImperialPavilion(world, 0,   y, -22, false);
        buildImperialPavilion(world, 18,  y, -18, false);
        buildImperialPavilion(world, -18, y, -4,  false);
        // 5th Pavilion: Furnished Imperial Cafe «Царский Пир»!
        buildImperialPavilion(world, 18,  y, -4,  true);
        spawnLabel(world, 18.5, y + 8.0, -3.5, "§6§l👑 ИМПЕРСКОЕ КАФЕ «ЦАРСКИЙ ПИР» 👑");

        // Grand Colonnade along the avenue
        for (int z = -12; z <= 14; z += 8) {
            for (int h = 0; h < 7; h++) {
                set(world, -10, y + h, z, h % 2 == 0 ? Blocks.GOLD_BLOCK : Blocks.RED_NETHER_BRICKS);
                set(world, 10,  y + h, z, h % 2 == 0 ? Blocks.GOLD_BLOCK : Blocks.RED_NETHER_BRICKS);
            }
            set(world, -10, y + 7, z, Blocks.GLOWSTONE);
            set(world, 10,  y + 7, z, Blocks.GLOWSTONE);
        }

        // DECORATIVE IMPERIAL GOLDEN CARS + 2 HOVERING ROYAL LIMOUSINES!
        buildRoadCar(world, -4, y, -12, Blocks.GOLD_BLOCK, true);
        buildRoadCar(world,  4, y,  -8, Blocks.RED_CONCRETE, false);
        buildFlyingCar(world, -14, y + 10, 8,  Blocks.GOLD_BLOCK, Blocks.GLOWSTONE, true);
        buildFlyingCar(world,  14, y + 12, -12, Blocks.RED_CONCRETE, Blocks.GOLD_BLOCK, false);

        // Royal Animal Park & Golden Fountain Ritual
        buildAnimalPen(world, 18, y, 10, 8, 8, EntityType.HORSE, EntityType.LLAMA, EntityType.SHEEP);
        int rx = -17, rz = 10;
        fill(world, rx - 3, y, rz - 3, rx + 3, y, rz + 3, Blocks.GOLD_BLOCK);
        fill(world, rx - 2, y, rz - 2, rx + 2, y, rz + 2, Blocks.WATER);
        set(world, rx, y + 1, rz, Blocks.GOLD_BLOCK);
        set(world, rx, y + 2, rz, Blocks.GLOWSTONE);
        spawnLabel(world, rx + 0.5, y + 4.4, rz + 0.5, "§6§l👑 ЗОЛОТОЙ ФОНТАН • РИТУАЛ СТЕПНОГО ВЕТРА 👑");

        // Peaceful Imperial Citizen Dogs
        for (int[] sp : new int[][]{{-7, -8}, {7, -8}, {-7, 4}, {7, 4}}) {
            BipedalDogEntity dog = ModEntities.BIPEDAL_DOG.create(world);
            if (dog != null) {
                dog.configure(BipedalDogEntity.VAR_FRIENDLY_TUVA, 1.05f, 120.0, 1.0, 0.24);
                dog.setCustomName(Text.literal("§6Мирный Пёс-Горожанин Империи"));
                dog.setCustomNameVisible(true);
                dog.setPersistent();
                dog.refreshPositionAndAngles(sp[0] + 0.5, y, sp[1] + 0.5, 180f, 0f);
                world.spawnEntity(dog);
            }
        }

        placeSingleRelicChest(world, new BlockPos(0, y, -22), ModItems.IMPERIAL_DECREE, ModItems.MINUSINSK_BAIKAL);

        spawnStoryNpc(world, 3.5, y, 14.0, 2, "empire_commander", "§c§lКомандир Повстанцев §7[ПКМ: Броня и Бой!]");
        spawnStoryNpc(world, -6.5, y, -2.5, 1, "dog_empire_envoy", "§6§lПосол Империи Тывы §7[ПКМ: Ритуал и Квест]");
        spawnStoryNpc(world, 13.0, y, -4.0, 3, "empire_cafe_chef", "§e§lШеф «Царского Пира» §7[ПКМ: Пир и Броня за квест]");
    }

    // =========================================================================
    // ERA VII: ШАНХАЙ-2099 — 3 ЗДАНИЯ СОПРОТИВЛЕНИЯ + КИБЕР-КАФЕ + МЕГА-ЗДАНИЕ + ЛЕТАЮЩИЕ МАШИНЫ!
    // =========================================================================
    private static void buildShanghai2099Era(ServerWorld world, int y) {
        Random rng = new Random(7007);
        // Horizon cyberpunk skyscrapers
        for (int i = 0; i < 20; i++) {
            double ang = (Math.PI * 2.0 * i) / 20.0;
            int bx = (int) Math.round(Math.cos(ang) * 56.0);
            int bz = 14 + (int) Math.round(Math.sin(ang) * 56.0);
            int bw = 6 + rng.nextInt(5);
            int bh = 20 + rng.nextInt(18);
            Block accent = (i % 2 == 0) ? Blocks.CYAN_STAINED_GLASS : Blocks.MAGENTA_STAINED_GLASS;
            fill(world, bx - bw / 2, y, bz - bw / 2, bx + bw / 2, y + bh, bz + bw / 2, Blocks.BLACK_CONCRETE);
            for (int h = 3; h < bh; h += 4) {
                fill(world, bx - bw / 2, y + h, bz - bw / 2, bx + bw / 2, y + h, bz + bw / 2, accent);
            }
        }

        buildYeniseiRiver(world, y, -29, -36, 52, Blocks.BLACK_CONCRETE, Blocks.CYAN_CONCRETE, 0);

        // Neon Resistance Street District (z = -24..16)
        fill(world, -24, y - 1, -24, 24, y - 1, 16, Blocks.BLACK_CONCRETE);
        for (int z = -22; z <= 14; z += 4) {
            set(world, -6, y - 1, z, Blocks.SEA_LANTERN);
            set(world, 6,  y - 1, z, Blocks.SEA_LANTERN);
        }

        // 3 RESISTANCE BUILDINGS! (2 Cyber-Resistance HQ/Garages + 1 Furnished Cyber-Cafe «Неон-Шай»!)
        buildModernBuilding(world, -16, y, -16, 9, 8, 8, Blocks.GRAY_CONCRETE, Blocks.CYAN_CONCRETE);
        buildModernBuilding(world, 16,  y, -16, 9, 9, 8, Blocks.GRAY_CONCRETE, Blocks.MAGENTA_CONCRETE);
        // 3rd Resistance Building: Furnished Cyber-Cafe «Неон-Шай»!
        buildModernCafe(world, 16, y, -4, "§d§l⚡ КИБЕР-КАФЕ «НЕОН-ШАЙ 2099» ⚡", Blocks.BLACK_CONCRETE, Blocks.CYAN_CONCRETE);

        // PARKED CYBER-CARS + 6 FLYING CYBERPUNK CARS IN THE SKY!
        buildRoadCar(world, -4, y, -14, Blocks.CYAN_CONCRETE, true);
        buildRoadCar(world,  4, y, -18, Blocks.MAGENTA_CONCRETE, false);
        buildFlyingCar(world, -14, y + 9,  -8,  Blocks.CYAN_CONCRETE,    Blocks.SEA_LANTERN, true);
        buildFlyingCar(world,  14, y + 12, -10, Blocks.MAGENTA_CONCRETE, Blocks.SEA_LANTERN, false);
        buildFlyingCar(world, -6,  y + 15,  4,  Blocks.PURPLE_CONCRETE,  Blocks.SEA_LANTERN, true);
        buildFlyingCar(world,  8,  y + 11,  6,  Blocks.LIGHT_BLUE_CONCRETE, Blocks.SEA_LANTERN, false);
        buildFlyingCar(world, -18, y + 14,  8,  Blocks.YELLOW_CONCRETE,  Blocks.SEA_LANTERN, true);
        buildFlyingCar(world,  20, y + 16,  2,  Blocks.MAGENTA_CONCRETE, Blocks.SEA_LANTERN, false);

        // Cyber-Pet Safe Corner & Neon Holo-Altar
        buildAnimalPen(world, 16, y, 8, 7, 7, EntityType.CAT, EntityType.CAT, EntityType.WOLF);
        int rx = -15, rz = 4;
        fill(world, rx - 2, y, rz - 2, rx + 2, y, rz + 2, Blocks.POLISHED_BLACKSTONE);
        set(world, rx, y + 1, rz, Blocks.BEACON);
        set(world, rx - 2, y + 1, rz - 2, Blocks.CYAN_STAINED_GLASS);
        set(world, rx + 2, y + 1, rz + 2, Blocks.MAGENTA_STAINED_GLASS);
        spawnLabel(world, rx + 0.5, y + 4.0, rz + 0.5, "§b§l⚡ ГОЛО-АЛТАРЬ • КИБЕР-ШАМАНСКИЙ ВЗЛОМ ⚡");

        // GIANT SHANGHAI-2099 CYBER-DOG MEGA-BUILDING (z = 18..52)
        fill(world, -18, y - 1, 18, 18, y - 1, 52, Blocks.POLISHED_BLACKSTONE);
        for (int h = 0; h <= 22; h++) {
            Block wall = (h % 5 == 0) ? Blocks.MAGENTA_STAINED_GLASS : (h % 5 == 2 ? Blocks.CYAN_STAINED_GLASS : Blocks.OBSIDIAN);
            for (int x = -18; x <= 18; x++) {
                set(world, x, y + h, 18, wall);
                set(world, x, y + h, 52, wall);
            }
            for (int z = 18; z <= 52; z++) {
                set(world, -18, y + h, z, wall);
                set(world, 18,  y + h, z, wall);
            }
        }
        fill(world, -18, y + 22, 18, 18, y + 22, 52, Blocks.BLACK_CONCRETE);
        fill(world, -14, y + 22, 22, 14, y + 22, 48, Blocks.SEA_LANTERN);
        fill(world, -5, y, 18, 5, y + 7, 18, Blocks.AIR);
        for (int h = 0; h <= 8; h++) {
            set(world, -6, y + h, 17, Blocks.LIGHT_BLUE_CONCRETE);
            set(world, 6,  y + h, 17, Blocks.MAGENTA_CONCRETE);
        }
        fill(world, -6, y + 8, 17, 6, y + 8, 17, Blocks.SEA_LANTERN);
        spawnLabel(world, 0.5, y + 11.0, 16.5, "§d§l⚡ ШАНХАЙ — 2099 • МЕГА-КОРПОРАЦИЯ КИБЕР-ПСОВ ⚡");

        placeSingleRelicChest(world, new BlockPos(-16, y, -16), ModItems.CYBER_CORE, ModItems.SAYANSKY_ENERGY);

        spawnStoryNpc(world, 4.0, y, 12.5, 2, "shanghai_commander", "§c§lКомандир Штурма 2099 §7[ПКМ: Плазма и Штурм!]");
        spawnStoryNpc(world, -8.5, y, 4.5, 4, "shanghai_hacker", "§d§lХакер «Сайбер-Кызыл» §7[ПКМ: Взлом и Ритуал]");
        spawnStoryNpc(world, 10.5, y, -4.0, 3, "shanghai_barista", "§b§lКибер-Бариста «Неон-Шай» §7[ПКМ: Еда за квест]");
        spawnPeacefulVillagers(world, y, new double[][]{{-10, -8}, {9, -10}, {-8, -18}, {8, 4}}, "§bЖитель Шанхая-2099");
    }

    // =========================================================================
    // ERA VIII: ВЫСОКОГОРНЫЙ МОНАСТЫРЬ У РАЗЛОМА ГРОМА (KEPT AS IS!)
    // =========================================================================
    private static void buildThunderRiftEra(ServerWorld world, int y) {
        Random rng = new Random(8008);
        buildTuvanMountains(world, y, 50, 66, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, Blocks.AMETHYST_BLOCK, rng);

        fill(world, -18, y - 1, -18, 18, y - 1, 6, Blocks.POLISHED_BLACKSTONE);
        fill(world, -6, y - 1, -14, 6, y - 1, 40, Blocks.GOLD_BLOCK);

        // Crimson & Gold Buddhist Monastery Pavilion
        fill(world, -7, y, -17, 7, y + 5, -10, Blocks.RED_CONCRETE);
        fill(world, -6, y, -16, 6, y + 4, -11, Blocks.AIR);
        fill(world, -3, y, -10, 3, y + 3, -10, Blocks.AIR);
        fill(world, -8, y + 6, -18, 8, y + 6, -9, Blocks.GOLD_BLOCK);
        fill(world, -6, y + 7, -16, 6, y + 7, -11, Blocks.RED_CONCRETE);
        fill(world, -3, y + 8, -14, 3, y + 8, -13, Blocks.GOLD_BLOCK);
        set(world, 0, y + 9, -13, Blocks.SEA_LANTERN);

        // Golden Stupa Ritual
        int rx = -12, rz = -4;
        fill(world, rx - 3, y, rz - 3, rx + 3, y, rz + 3, Blocks.GOLD_BLOCK);
        fill(world, rx - 2, y + 1, rz - 2, rx + 2, y + 2, rz + 2, Blocks.QUARTZ_BLOCK);
        fill(world, rx - 1, y + 3, rz - 1, rx + 1, y + 4, rz + 1, Blocks.GOLD_BLOCK);
        set(world, rx, y + 5, rz, Blocks.END_ROD);
        spawnLabel(world, rx + 0.5, y + 7.2, rz + 0.5, "§6§l☸ ЗОЛОТАЯ СТУПА • НЕБЕСНАЯ МАНДАЛА БОГОВ ☸");

        buildAnimalPen(world, 13, y, -4, 8, 7, EntityType.GOAT, EntityType.COW, EntityType.GOAT);

        for (int dx = -24; dx <= 24; dx++) {
            for (int dz = -18; dz <= 18; dz++) {
                if (dx * dx + dz * dz <= 24 * 24) {
                    Block b = (dx * dx + dz * dz > 20 * 20) ? Blocks.CRYING_OBSIDIAN : Blocks.POLISHED_BLACKSTONE;
                    set(world, dx, y - 1, 28 + dz, b);
                }
            }
        }
        for (int i = 0; i < 6; i++) {
            double ang = Math.PI * 2.0 * i / 6.0;
            int px = (int) Math.round(Math.cos(ang) * 23);
            int pz = 28 + (int) Math.round(Math.sin(ang) * 23);
            for (int h = 0; h < 11; h++) set(world, px, y + h, pz, h % 2 == 0 ? Blocks.CRYING_OBSIDIAN : Blocks.OBSIDIAN);
            set(world, px, y + 11, pz, Blocks.END_ROD);
        }
        spawnLabel(world, 0.5, y + 9.0, 28.5, "§4§l⚡ РАЗЛОМ ГРОМА — АРЕНА БОГОВ И СОБАКИ-УНИЧТОЖИТЕЛЯ ⚡");

        placeSingleRelicChest(world, new BlockPos(0, y, -14), ModItems.THUNDER_SHARD, ModItems.SAYANSKY_ENERGY);

        spawnStoryNpc(world, 4.0, y, 5.5, 2, "rift_commander", "§c§lСтраж Обители §7[ПКМ: Начать Финальную Битву!]");
        spawnStoryNpc(world, -7.0, y, -2.5, 5, "supreme_lama", "§6§lВерховный Лама Тывы §7[ПКМ: Призвать Богов и Молитва]");
        spawnPeacefulVillagers(world, y, new double[][]{{-4, -12}, {4, -12}, {-8, 2}}, "§6Монах обители");
    }

    // =========================================================================
    // ARCHITECTURAL, VEHICLE, CAFE & LANDSCAPE HELPERS
    // =========================================================================
    private static void buildRoadCar(ServerWorld w, int cx, int y, int cz, Block body, boolean facingNorth) {
        // 3x2x5 sleek voxel street car (coal wheels, colored chassis, glass cabin, headlights/taillights)
        set(w, cx - 1, y, cz - 1, Blocks.COAL_BLOCK);
        set(w, cx + 1, y, cz - 1, Blocks.COAL_BLOCK);
        set(w, cx - 1, y, cz + 2, Blocks.COAL_BLOCK);
        set(w, cx + 1, y, cz + 2, Blocks.COAL_BLOCK);
        fill(w, cx - 1, y, cz, cx + 1, y, cz + 1, body);
        fill(w, cx - 1, y + 1, cz - 2, cx + 1, y + 1, cz + 2, body);
        // Cabin glass roof
        fill(w, cx - 1, y + 2, cz - 1, cx + 1, y + 2, cz + 1, Blocks.LIGHT_BLUE_STAINED_GLASS);
        set(w, cx, y + 2, cz, body);
        // Headlights (Glowstone) & Taillights (Redstone Block)
        int frontZ = facingNorth ? cz - 2 : cz + 2;
        int rearZ  = facingNorth ? cz + 2 : cz - 2;
        set(w, cx - 1, y + 1, frontZ, Blocks.GLOWSTONE);
        set(w, cx + 1, y + 1, frontZ, Blocks.GLOWSTONE);
        set(w, cx - 1, y + 1, rearZ,  Blocks.REDSTONE_BLOCK);
        set(w, cx + 1, y + 1, rearZ,  Blocks.REDSTONE_BLOCK);
    }

    private static void buildFlyingCar(ServerWorld w, int cx, int y, int cz, Block hull, Block thruster, boolean facingNorth) {
        // Sleek hovering sci-fi / imperial sky-car with glowing under-thrusters & canopy!
        fill(w, cx - 1, y, cz - 2, cx + 1, y, cz + 2, hull);
        set(w, cx - 2, y, cz, thruster);
        set(w, cx + 2, y, cz, thruster);
        fill(w, cx - 1, y + 1, cz - 1, cx + 1, y + 1, cz + 1, Blocks.CYAN_STAINED_GLASS);
        int frontZ = facingNorth ? cz - 2 : cz + 2;
        int rearZ  = facingNorth ? cz + 2 : cz - 2;
        set(w, cx, y, frontZ, Blocks.SEA_LANTERN);
        set(w, cx - 1, y, rearZ, Blocks.MAGENTA_CONCRETE);
        set(w, cx + 1, y, rearZ, Blocks.MAGENTA_CONCRETE);
    }

    private static void buildStreetLamp(ServerWorld w, int x, int y, int z, boolean armEast) {
        for (int h = 0; h <= 5; h++) set(w, x, y + h, z, Blocks.COBBLESTONE_WALL);
        int armX = armEast ? x + 1 : x - 1;
        set(w, armX, y + 5, z, Blocks.IRON_BARS);
        set(w, armX, y + 4, z, Blocks.SEA_LANTERN);
    }

    private static void buildCafeCabin(ServerWorld w, int cx, int y, int cz, String label) {
        buildTimberCabin(w, cx, y, cz, 9, 7, Blocks.OAK_PLANKS, Blocks.RED_TERRACOTTA, true);
        spawnLabel(w, cx + 0.5, y + 5.6, cz + 0.5, label);
    }

    private static void buildModernCafe(ServerWorld w, int cx, int y, int cz, String label, Block wall, Block trim) {
        int rx = 4, rz = 4;
        fill(w, cx - rx, y - 1, cz - rz, cx + rx, y - 1, cz + rz, Blocks.POLISHED_ANDESITE);
        fill(w, cx - rx, y, cz - rz, cx + rx, y + 4, cz + rz, wall);
        fill(w, cx - rx + 1, y, cz - rz + 1, cx + rx - 1, y + 3, cz + rz - 1, Blocks.AIR);
        fill(w, cx - rx, y + 4, cz - rz, cx + rx, y + 4, cz + rz, trim);
        // Panoramic storefront windows & doorway facing street (-X)
        fill(w, cx - rx, y + 1, cz - 2, cx - rx, y + 2, cz + 2, Blocks.GLASS);
        set(w, cx - rx, y, cz, Blocks.AIR);
        set(w, cx - rx, y + 1, cz, Blocks.AIR);
        // Furnished Cafe Interior: kitchen counter, smoker, cauldron, tables & stools!
        fill(w, cx + 2, y, cz - 2, cx + 2, y, cz + 2, Blocks.SMOOTH_QUARTZ);
        set(w, cx + 3, y, cz - 1, Blocks.SMOKER);
        set(w, cx + 3, y, cz + 1, Blocks.CAULDRON);
        set(w, cx - 1, y, cz - 2, Blocks.OAK_FENCE); set(w, cx - 1, y + 1, cz - 2, Blocks.OAK_PRESSURE_PLATE);
        set(w, cx - 1, y, cz + 2, Blocks.OAK_FENCE); set(w, cx - 1, y + 1, cz + 2, Blocks.OAK_PRESSURE_PLATE);
        set(w, cx, y + 3, cz, Blocks.SEA_LANTERN);
        spawnLabel(w, cx + 0.5, y + 5.8, cz + 0.5, label);
    }

    private static void buildYurt(ServerWorld world, int cx, int y, int cz, Block wall, Block accent, boolean furnishCafe) {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 >= 7 && d2 <= 12) {
                    for (int h = 0; h < 3; h++) set(world, cx + dx, y + h, cz + dz, wall);
                }
                if (d2 <= 10) set(world, cx + dx, y + 3, cz + dz, Blocks.LIGHT_GRAY_WOOL);
                if (d2 <= 4) set(world, cx + dx, y + 4, cz + dz, accent);
                if (d2 <= 7) set(world, cx + dx, y - 1, cz + dz, Blocks.SPRUCE_PLANKS);
            }
        }
        set(world, cx, y, cz + 3, Blocks.AIR);
        set(world, cx, y + 1, cz + 3, Blocks.AIR);
        set(world, cx, y + 2, cz, Blocks.LANTERN);
        if (furnishCafe) {
            set(world, cx, y, cz - 1, Blocks.CAMPFIRE);
            set(world, cx - 2, y, cz, Blocks.CAULDRON);
            set(world, cx + 2, y, cz, Blocks.BARREL);
            set(world, cx - 1, y, cz + 1, Blocks.RED_CARPET);
            set(world, cx + 1, y, cz + 1, Blocks.YELLOW_CARPET);
        } else {
            set(world, cx, y, cz, Blocks.RED_CARPET);
        }
    }

    private static void buildBigKhanYurt(ServerWorld world, int cx, int y, int cz) {
        // Grand Khan's Yurt (radius 5, height 6, ornate gold & blue royal dome + throne carpet!)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 >= 20 && d2 <= 28) {
                    for (int h = 0; h < 4; h++) set(world, cx + dx, y + h, cz + dz, h == 3 ? Blocks.BLUE_WOOL : Blocks.WHITE_WOOL);
                }
                if (d2 <= 23) set(world, cx + dx, y + 4, cz + dz, Blocks.LIGHT_GRAY_WOOL);
                if (d2 <= 13) set(world, cx + dx, y + 5, cz + dz, Blocks.BLUE_WOOL);
                if (d2 <= 5)  set(world, cx + dx, y + 6, cz + dz, Blocks.GOLD_BLOCK);
                if (d2 <= 20) set(world, cx + dx, y - 1, cz + dz, Blocks.DARK_OAK_PLANKS);
            }
        }
        fill(world, cx - 1, y, cz + 5, cx + 1, y + 2, cz + 5, Blocks.AIR);
        fill(world, cx - 2, y, cz - 2, cx + 2, y, cz + 2, Blocks.RED_CARPET);
        set(world, cx, y + 3, cz, Blocks.LANTERN);
        set(world, cx - 3, y, cz - 2, Blocks.GOLD_BLOCK);
        set(world, cx + 3, y, cz - 2, Blocks.GOLD_BLOCK);
    }

    private static void buildTimberCabin(ServerWorld w, int cx, int y, int cz, int width, int depth,
                                         Block wall, Block roof, boolean furnishCafe) {
        int rx = width / 2, rz = depth / 2;
        fill(w, cx - rx, y - 1, cz - rz, cx + rx, y - 1, cz + rz, Blocks.OAK_PLANKS);
        for (int h = 0; h < 3; h++) {
            for (int x = cx - rx; x <= cx + rx; x++) {
                set(w, x, y + h, cz - rz, wall);
                set(w, x, y + h, cz + rz, wall);
            }
            for (int z = cz - rz; z <= cz + rz; z++) {
                set(w, cx - rx, y + h, z, wall);
                set(w, cx + rx, y + h, z, wall);
            }
            set(w, cx - rx, y + h, cz - rz, Blocks.SPRUCE_LOG);
            set(w, cx + rx, y + h, cz - rz, Blocks.SPRUCE_LOG);
            set(w, cx - rx, y + h, cz + rz, Blocks.SPRUCE_LOG);
            set(w, cx + rx, y + h, cz + rz, Blocks.SPRUCE_LOG);
        }
        fill(w, cx - rx - 1, y + 3, cz - rz - 1, cx + rx + 1, y + 3, cz + rz + 1, roof);
        fill(w, cx - rx, y + 4, cz - rz, cx + rx, y + 4, cz + rz, Blocks.DARK_OAK_SLAB);
        set(w, cx, y, cz + rz, Blocks.AIR);
        set(w, cx, y + 1, cz + rz, Blocks.AIR);
        set(w, cx - 1, y + 1, cz + rz, Blocks.GLASS_PANE);
        set(w, cx + 1, y + 1, cz + rz, Blocks.GLASS_PANE);
        set(w, cx, y + 2, cz, Blocks.LANTERN);
        if (furnishCafe) {
            fill(w, cx - 2, y, cz - rz + 1, cx + 2, y, cz - rz + 1, Blocks.SPRUCE_SLAB);
            set(w, cx - 2, y, cz - rz + 2, Blocks.SMOKER);
            set(w, cx + 2, y, cz - rz + 2, Blocks.CAULDRON);
            set(w, cx - 2, y, cz + 1, Blocks.OAK_FENCE); set(w, cx - 2, y + 1, cz + 1, Blocks.OAK_PRESSURE_PLATE);
            set(w, cx + 2, y, cz + 1, Blocks.OAK_FENCE); set(w, cx + 2, y + 1, cz + 1, Blocks.OAK_PRESSURE_PLATE);
        }
    }

    private static void buildModernBuilding(ServerWorld w, int cx, int y, int cz, int width, int height, int depth, Block wall, Block trim) {
        int rx = width / 2, rz = depth / 2;
        fill(w, cx - rx, y, cz - rz, cx + rx, y + height, cz + rz, wall);
        fill(w, cx - rx + 1, y, cz - rz + 1, cx + rx - 1, y + height - 1, cz + rz - 1, Blocks.AIR);
        fill(w, cx - rx, y + height, cz - rz, cx + rx, y + height, cz + rz, trim);
        for (int h = 1; h < height - 1; h += 3) {
            for (int x = cx - rx + 1; x <= cx + rx - 1; x += 2) {
                set(w, x, y + h, cz + rz, Blocks.LIGHT_BLUE_STAINED_GLASS);
                set(w, x, y + h + 1, cz + rz, Blocks.LIGHT_BLUE_STAINED_GLASS);
                set(w, x, y + h, cz - rz, Blocks.LIGHT_BLUE_STAINED_GLASS);
            }
            for (int z = cz - rz + 1; z <= cz + rz - 1; z += 2) {
                set(w, cx - rx, y + h, z, Blocks.LIGHT_BLUE_STAINED_GLASS);
                set(w, cx + rx, y + h, z, Blocks.LIGHT_BLUE_STAINED_GLASS);
            }
        }
        set(w, cx, y, cz + rz, Blocks.AIR);
        set(w, cx, y + 1, cz + rz, Blocks.AIR);
        set(w, cx, y + 2, cz, Blocks.SEA_LANTERN);
    }

    private static void buildImperialPavilion(ServerWorld w, int cx, int y, int cz, boolean furnishCafe) {
        fill(w, cx - 3, y - 1, cz - 3, cx + 3, y - 1, cz + 3, Blocks.GOLD_BLOCK);
        for (int h = 0; h < 5; h++) {
            set(w, cx - 3, y + h, cz - 3, Blocks.QUARTZ_PILLAR);
            set(w, cx + 3, y + h, cz - 3, Blocks.QUARTZ_PILLAR);
            set(w, cx - 3, y + h, cz + 3, Blocks.QUARTZ_PILLAR);
            set(w, cx + 3, y + h, cz + 3, Blocks.QUARTZ_PILLAR);
        }
        fill(w, cx - 4, y + 5, cz - 4, cx + 4, y + 5, cz + 4, Blocks.RED_CONCRETE);
        fill(w, cx - 2, y + 6, cz - 2, cx + 2, y + 6, cz + 2, Blocks.GOLD_BLOCK);
        set(w, cx, y + 4, cz, Blocks.GLOWSTONE);
        if (furnishCafe) {
            fill(w, cx - 1, y, cz - 1, cx + 1, y, cz + 1, Blocks.RED_CARPET);
            set(w, cx, y, cz, Blocks.OAK_FENCE); set(w, cx, y + 1, cz, Blocks.GOLD_BLOCK);
            set(w, cx + 2, y, cz - 2, Blocks.SMOKER);
            set(w, cx - 2, y, cz - 2, Blocks.CAULDRON);
        }
    }

    private static void buildWatchtower(ServerWorld w, int cx, int y, int cz) {
        for (int h = 0; h < 6; h++) {
            set(w, cx - 1, y + h, cz - 1, Blocks.SPRUCE_LOG);
            set(w, cx + 1, y + h, cz - 1, Blocks.SPRUCE_LOG);
            set(w, cx - 1, y + h, cz + 1, Blocks.SPRUCE_LOG);
            set(w, cx + 1, y + h, cz + 1, Blocks.SPRUCE_LOG);
        }
        fill(w, cx - 2, y + 5, cz - 2, cx + 2, y + 5, cz + 2, Blocks.SPRUCE_PLANKS);
        set(w, cx, y + 6, cz, Blocks.CAMPFIRE);
    }

    private static void buildVillageWell(ServerWorld w, int cx, int y, int cz) {
        fill(w, cx - 1, y, cz - 1, cx + 1, y, cz + 1, Blocks.COBBLESTONE);
        set(w, cx, y, cz, Blocks.WATER); set(w, cx, y - 1, cz, Blocks.WATER);
        set(w, cx - 1, y + 1, cz - 1, Blocks.OAK_FENCE);
        set(w, cx + 1, y + 1, cz + 1, Blocks.OAK_FENCE);
        fill(w, cx - 1, y + 2, cz - 1, cx + 1, y + 2, cz + 1, Blocks.SPRUCE_SLAB);
        set(w, cx, y + 1, cz, Blocks.LANTERN);
    }

    private static void buildTuvanMountains(ServerWorld world, int y, int innerR, int outerR,
                                            Block stone, Block slope, Block peak, Random rng) {
        for (int dx = -outerR; dx <= outerR; dx += 2) {
            for (int dz = -outerR; dz <= outerR; dz += 2) {
                double dist = Math.hypot(dx, dz - 8.0);
                if (dist >= innerR && dist <= outerR) {
                    double angle = Math.atan2(dz - 8.0, dx);
                    double ridge = Math.sin(angle * 5.0) * 4.5 + Math.cos(angle * 9.0) * 3.0;
                    double t = 1.0 - Math.abs(dist - (innerR + outerR) * 0.5) / ((outerR - innerR) * 0.5);
                    int height = Math.max(2, (int) Math.round(t * (13.0 + ridge)));
                    for (int ox = 0; ox < 2; ox++) {
                        for (int oz = 0; oz < 2; oz++) {
                            for (int h = 0; h < height; h++) {
                                Block b = (h >= height - 2 && height >= 12) ? peak : (h == height - 1 ? slope : stone);
                                set(world, dx + ox, y + h, dz + oz, b);
                            }
                        }
                    }
                }
            }
        }
    }

    private static void buildYeniseiRiver(ServerWorld world, int y, int baseX, int zMin, int zMax,
                                          Block bank, Block bridgeMat, int bridgeZ) {
        for (int z = zMin; z <= zMax; z++) {
            int cx = baseX + (int) Math.round(Math.sin(z * 0.11) * 3.5);
            for (int dx = -4; dx <= 4; dx++) {
                int rx = cx + dx;
                if (Math.abs(dx) <= 2) {
                    set(world, rx, y - 3, z, bank);
                    set(world, rx, y - 2, z, Blocks.WATER);
                    set(world, rx, y - 1, z, Blocks.WATER);
                } else {
                    set(world, rx, y - 1, z, bank);
                    if (Math.abs(dx) == 4 && z % 5 == 0 && bank == Blocks.SAND) {
                        set(world, rx, y, z, Blocks.SUGAR_CANE);
                        set(world, rx, y + 1, z, Blocks.SUGAR_CANE);
                    }
                }
            }
            if (Math.abs(z - bridgeZ) <= 1) {
                for (int dx = -4; dx <= 4; dx++) {
                    set(world, cx + dx, y, z, bridgeMat);
                    if (Math.abs(z - bridgeZ) == 1 && (Math.abs(dx) == 4 || dx == 0)) {
                        set(world, cx + dx, y + 1, z, Blocks.OAK_FENCE);
                        if (dx == 0) set(world, cx + dx, y + 2, z, Blocks.LANTERN);
                    }
                }
            }
        }
    }

    private static void scatterTrees(ServerWorld world, int y, int minR, int maxR, int count,
                                     boolean spruce, boolean birch, Random rng) {
        for (int i = 0; i < count; i++) {
            double ang = rng.nextDouble() * Math.PI * 2.0;
            double dist = minR + rng.nextDouble() * (maxR - minR);
            int tx = (int) Math.round(Math.cos(ang) * dist);
            int tz = 6 + (int) Math.round(Math.sin(ang) * dist);
            if (Math.abs(tx) < 12 && tz > 12) continue;
            if (tx < -24 && tx > -40) continue;
            if (tx > 22 && tz > 8 && tz < 28) continue;
            if (spruce && (!birch || rng.nextBoolean())) buildSpruceTree(world, tx, y, tz, 5 + rng.nextInt(3));
            else buildBirchTree(world, tx, y, tz, 4 + rng.nextInt(3));
        }
    }

    private static void buildSpruceTree(ServerWorld w, int x, int y, int z, int h) {
        for (int i = 0; i < h; i++) set(w, x, y + i, z, Blocks.SPRUCE_LOG);
        fill(w, x - 2, y + h - 3, z - 2, x + 2, y + h - 2, z + 2, Blocks.SPRUCE_LEAVES);
        fill(w, x - 1, y + h - 1, z - 1, x + 1, y + h, z + 1, Blocks.SPRUCE_LEAVES);
        set(w, x, y + h + 1, z, Blocks.SPRUCE_LEAVES);
    }

    private static void buildBirchTree(ServerWorld w, int x, int y, int z, int h) {
        for (int i = 0; i < h; i++) set(w, x, y + i, z, Blocks.BIRCH_LOG);
        fill(w, x - 2, y + h - 2, z - 2, x + 2, y + h - 1, z + 2, Blocks.BIRCH_LEAVES);
        fill(w, x - 1, y + h, z - 1, x + 1, y + h, z + 1, Blocks.BIRCH_LEAVES);
    }

    private static void scatterNature(ServerWorld w, int cx, int y, int cz, int radius, int skipCenter, Random rng) {
        for (int i = 0; i < 95; i++) {
            int x = cx + rng.nextInt(radius * 2) - radius;
            int z = cz + rng.nextInt(radius * 2) - radius;
            if (Math.hypot(x - cx, z - cz) < skipCenter) continue;
            BlockPos bp = new BlockPos(x, y, z);
            if (w.getBlockState(bp).isAir() && w.getBlockState(bp.down()).isOf(Blocks.GRASS_BLOCK)) {
                int r = rng.nextInt(10);
                Block plant = (r < 6) ? Blocks.GRASS : (r == 6 ? Blocks.POPPY : (r == 7 ? Blocks.DANDELION : Blocks.AZURE_BLUET));
                set(w, x, y, z, plant);
            }
        }
    }

    private static void buildAnimalPen(ServerWorld world, int cx, int y, int cz, int w, int d,
                                       EntityType<?>... animals) {
        int rx = w / 2, rz = d / 2;
        fill(world, cx - rx, y - 1, cz - rz, cx + rx, y - 1, cz + rz, Blocks.GRASS_BLOCK);
        for (int x = cx - rx; x <= cx + rx; x++) {
            set(world, x, y, cz - rz, Blocks.OAK_FENCE);
            set(world, x, y, cz + rz, Blocks.OAK_FENCE);
        }
        for (int z = cz - rz; z <= cz + rz; z++) {
            set(world, cx - rx, y, z, Blocks.OAK_FENCE);
            set(world, cx + rx, y, z, Blocks.OAK_FENCE);
        }
        set(world, cx, y, cz + rz, Blocks.OAK_FENCE_GATE);
        set(world, cx - rx + 1, y, cz - rz + 1, Blocks.HAY_BLOCK);
        set(world, cx - rx + 2, y, cz - rz + 1, Blocks.HAY_BLOCK);
        set(world, cx + rx - 1, y, cz - rz + 1, Blocks.CAULDRON);
        set(world, cx - rx, y + 1, cz + rz, Blocks.LANTERN);
        set(world, cx + rx, y + 1, cz + rz, Blocks.LANTERN);

        for (int i = 0; i < animals.length; i++) {
            var ent = animals[i].create(world);
            if (ent instanceof MobEntity mob) {
                mob.setPersistent();
                double ax = cx - 1.5 + (i % 3) * 1.5;
                double az = cz - 0.5 + (i / 3) * 1.5;
                mob.refreshPositionAndAngles(ax, y + 0.1, az, i * 90f, 0f);
                world.spawnEntity(mob);
            }
        }
    }

    private static void spawnSaddledHorse(ServerWorld world, double x, double y, double z, String name) {
        HorseEntity horse = EntityType.HORSE.create(world);
        if (horse != null) {
            horse.setTame(true);
            horse.saddle(null);
            horse.setPersistent();
            horse.setCustomName(Text.literal(name));
            horse.setCustomNameVisible(true);
            horse.refreshPositionAndAngles(x, y + 0.1, z, 0f, 0f);
            world.spawnEntity(horse);
        }
    }

    private static void placeBed(ServerWorld w, int x, int y, int z, Block bedBlock, Direction facing) {
        BlockState foot = bedBlock.getDefaultState().with(BedBlock.FACING, facing).with(BedBlock.PART, BedPart.FOOT);
        BlockState head = bedBlock.getDefaultState().with(BedBlock.FACING, facing).with(BedBlock.PART, BedPart.HEAD);
        BlockPos footPos = new BlockPos(x, y, z);
        w.setBlockState(footPos, foot, 2);
        w.setBlockState(footPos.offset(facing), head, 2);
    }

    private static void placeSupplyChest(ServerWorld world, BlockPos pos, ItemStack... stacks) {
        set(world, pos.getX(), pos.getY(), pos.getZ(), Blocks.CHEST);
        if (world.getBlockEntity(pos) instanceof ChestBlockEntity c) {
            for (int i = 0; i < stacks.length; i++) c.setStack(i, stacks[i]);
        }
    }

    private static void placeSingleRelicChest(ServerWorld world, BlockPos pos, Item relic, Item bonusItem) {
        set(world, pos.getX(), pos.getY(), pos.getZ(), Blocks.CHEST);
        if (world.getBlockEntity(pos) instanceof ChestBlockEntity c) {
            c.setStack(0, new ItemStack(relic, 1));
            c.setStack(1, new ItemStack(bonusItem, 3));
        }
        spawnLabel(world, pos.getX() + 0.5, pos.getY() + 1.35, pos.getZ() + 0.5, "§b✦ ТАЙНИК РЕЛИКВИИ ЭПОХИ ✦");
    }

    private static void spawnPeacefulVillagers(ServerWorld world, int y, double[][] spots, String name) {
        for (double[] sp : spots) {
            VillagerEntity v = EntityType.VILLAGER.create(world);
            if (v != null) {
                v.setPersistent();
                v.setCustomName(Text.literal(name));
                v.refreshPositionAndAngles(sp[0], y, sp[1], 180f, 0f);
                world.spawnEntity(v);
            }
        }
    }

    private static void spawnStoryNpc(ServerWorld world, double x, double y, double z,
                                      int skinType, String dialogueId, String displayName) {
        StoryNpcEntity npc = ModEntities.STORY_NPC.create(world);
        if (npc != null) {
            npc.configureNpc(skinType, dialogueId);
            npc.setCustomName(Text.literal(displayName));
            npc.setCustomNameVisible(true);
            npc.refreshPositionAndAngles(x, y, z, 180f, 0f);
            world.spawnEntity(npc);
        }
    }

    private static void spawnLabel(ServerWorld world, double x, double y, double z, String text) {
        ArmorStandEntity stand = EntityType.ARMOR_STAND.create(world);
        if (stand != null) {
            stand.refreshPositionAndAngles(x, y, z, 0, 0);
            stand.setInvisible(true);
            stand.setNoGravity(true);
            stand.setInvulnerable(true);
            stand.setCustomName(Text.literal(text));
            stand.setCustomNameVisible(true);
            world.spawnEntity(stand);
        }
    }

    private static void fill(ServerWorld w, int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
        BlockState state = block.getDefaultState();
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                    w.setBlockState(new BlockPos(x, y, z), state, 2);
                }
            }
        }
    }

    private static void set(ServerWorld w, int x, int y, int z, Block block) {
        w.setBlockState(new BlockPos(x, y, z), block.getDefaultState(), 2);
    }
}

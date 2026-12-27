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
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.SlabType;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.Random;

/**
 * Tuva Time Chronicles v6.0 World Builder:
 * - Distinct Landscapes across ALL 8 Eras (Red-Rock Steppe, Alpine Waterfall Taiga, Deep Siberian Pine Taiga,
 *   Muddy Shell-Cratered 1941 Foothills, Real Kyzyl Khrushchyovka Avenue, Monumental Neo-Imperial Metropolis,
 *   Arasaka-Inspired Cyberpunk Megacity with Holographic Koi & Billboards, Volcanic Buddhist Highland).
 * - 9 Unique Era-Specific Animal Enclosures (Barn-Pen, Nomadic Corral, Hitching-Rail Paddock, Log Stable,
 *   Camo Cavalry Paddock, Urban Dog Park, Royal Menagerie, Cyber Bio-Dome, Highland Yak Terrace).
 * - ZERO vanilla Minecraft villagers: every citizen & quest-giver is a custom era-skinned StoryNpcEntity!
 * - Sleek low-profile stair/slab vehicles (no clunky 3x3 cube cars!).
 */
public class ArenaBuilder {

    // =========================================================================
    // STARTER VILLAGE & DETAILED COZY HOUSE (OVERWORLD)
    // =========================================================================
    public static BlockPos buildStarterHouse(ServerWorld world, BlockPos origin) {
        int ox = origin.getX();
        int oy = origin.getY();
        int oz = origin.getZ();

        for (int dx = -28; dx <= 28; dx++) {
            for (int dz = -28; dz <= 28; dz++) {
                if (dx * dx + dz * dz <= 28 * 28) {
                    fill(world, ox + dx, oy - 2, oz + dz, ox + dx, oy - 1, oz + dz, Blocks.DIRT);
                    set(world, ox + dx, oy - 1, oz + dz, Blocks.GRASS_BLOCK);
                    fill(world, ox + dx, oy, oz + dz, ox + dx, oy + 12, oz + dz, Blocks.AIR);
                }
            }
        }

        fill(world, ox - 2, oy - 1, oz + 5, ox + 2, oy - 1, oz + 23, Blocks.DIRT_PATH);
        fill(world, ox - 21, oy - 1, oz + 11, ox + 21, oy - 1, oz + 14, Blocks.DIRT_PATH);

        // Main Cozy Tuvan Timber House (13x7x11)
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
        fill(world, ox - 3, oy - 1, oz + 6, ox + 3, oy - 1, oz + 7, Blocks.SPRUCE_PLANKS);
        set(world, ox - 3, oy, oz + 7, Blocks.SPRUCE_FENCE); set(world, ox + 3, oy, oz + 7, Blocks.SPRUCE_FENCE);
        set(world, ox - 3, oy + 1, oz + 7, Blocks.LANTERN);  set(world, ox + 3, oy + 1, oz + 7, Blocks.LANTERN);
        set(world, ox, oy, oz + 5, Blocks.AIR); set(world, ox, oy + 1, oz + 5, Blocks.AIR);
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

        // Interior: stove, chimney, 3 beds, bookshelves, table, rug
        fill(world, ox - 5, oy, oz - 4, ox - 4, oy + 8, oz - 4, Blocks.BRICKS);
        set(world, ox - 5, oy, oz - 3, Blocks.FURNACE);
        set(world, ox - 4, oy, oz - 3, Blocks.SMOKER);
        set(world, ox - 5, oy + 9, oz - 4, Blocks.CAMPFIRE);
        placeBed(world, ox + 5, oy, oz - 3, Blocks.RED_BED, Direction.NORTH);
        placeBed(world, ox + 3, oy, oz - 3, Blocks.LIGHT_BLUE_BED, Direction.NORTH);
        placeBed(world, ox + 1, oy, oz - 3, Blocks.YELLOW_BED, Direction.NORTH);
        fill(world, ox - 5, oy, oz + 1, ox - 5, oy + 2, oz + 3, Blocks.BOOKSHELF);
        set(world, ox - 5, oy, oz, Blocks.CRAFTING_TABLE);
        set(world, ox + 5, oy, oz + 2, Blocks.BARREL); set(world, ox + 5, oy + 1, oz + 2, Blocks.POTTED_FERN);
        set(world, ox + 5, oy, oz + 3, Blocks.BARREL);
        set(world, ox + 2, oy, oz + 2, Blocks.OAK_FENCE); set(world, ox + 2, oy + 1, oz + 2, Blocks.OAK_PRESSURE_PLATE);
        set(world, ox + 3, oy, oz + 2, Blocks.SPRUCE_STAIRS); set(world, ox + 1, oy, oz + 2, Blocks.SPRUCE_STAIRS);
        fill(world, ox - 2, oy, oz - 1, ox + 2, oy, oz + 1, Blocks.RED_CARPET);
        set(world, ox, oy, oz, Blocks.YELLOW_CARPET);
        set(world, ox - 3, oy + 3, oz - 2, Blocks.LANTERN); set(world, ox + 3, oy + 3, oz - 2, Blocks.LANTERN);
        set(world, ox - 3, oy + 3, oz + 3, Blocks.LANTERN); set(world, ox + 3, oy + 3, oz + 3, Blocks.LANTERN);

        // Starter Chest — ONLY Time Watch, Music Player & basic home essentials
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
            chest.setStack(8, new ItemStack(ModItems.TUVA_BACKPACK, 1));
            chest.setStack(9, new ItemStack(ModItems.TUVA_BACKPACK, 1));
            chest.setStack(10, new ItemStack(ModItems.TUVA_BACKPACK, 1));
            chest.setStack(11, new ItemStack(ModItems.TUVA_AKSHA, 15));
            chest.setStack(12, new ItemStack(ModItems.TUVA_BEER, 3));
        }
        spawnLabel(world, ox - 0.5, oy + 1.4, oz - 3.5, "§6§l✦ СУНДУК ДОМА: РЮКЗАКИ, ЧАСЫ ВРЕМЕНИ И ПЛЕЕР «КЫЗЫЛ-БИТ» ✦");

        // Surrounding Village + Furnished Cafe «Степной Очаг»
        buildTimberCabin(world, ox - 16, oy, oz + 18, 7, 7, Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, false);
        buildTimberCabin(world, ox + 16, oy, oz + 18, 7, 7, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, false);
        buildCafeCabin(world, ox - 15, oy, oz + 3, "§6§l☕ ЧАЙНАЯ «СТЕПНОЙ ОЧАГ» ☕");
        buildEraShop(world, ox + 15, oy, oz + 12, 0, "ЛАВКА РОДНОЙ ДЕРЕВНИ");
        buildVillageWell(world, ox, oy, oz + 13);
        spawnLabel(world, ox + 0.5, oy + 3.4, oz + 13.5, "§b✦ КОЛОДЕЦ ДЕРЕВНИ (Квест Чайной) ✦");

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

        // Unique Pen #0: Roofed Farmyard Barn-Pen + Saddled Horse!
        buildBarnPen(world, ox + 15, oy, oz - 2, EntityType.SHEEP, EntityType.COW, EntityType.CHICKEN);
        spawnSaddledHorse(world, ox + 10.5, oy, oz + 6.5, "§eДеревенский Конь §7[ПКМ: Поскакать]");

        int[][] startTrees = {{-19,-18},{-10,-17},{10,-17},{20,-15},{-24,10},{24,6},{-9,24},{10,24},{-25,-2},{25,-10}};
        for (int i = 0; i < startTrees.length; i++) {
            if (i % 2 == 0) buildSpruceTree(world, ox + startTrees[i][0], oy, oz + startTrees[i][1], 6 + (i % 2));
            else buildBirchTree(world, ox + startTrees[i][0], oy, oz + startTrees[i][1], 5);
        }
        scatterLushNature(world, ox, oy, oz, 27, 11, 0, new Random(101));

        // Authentic Tuvan Village NPCs (Skins 24 & 25 — ZERO vanilla villagers!)
        spawnStoryNpc(world, ox - 10.5, oy, oz + 4.5, 24, "home_cafe_host", "§6§lХозяйка Чайной «Степной Очаг» §7[ПКМ]");
        spawnStoryNpc(world, ox + 9.5,  oy, oz + 2.5, 25, "home_neighbor",  "§a§lСосед-Табунщик §7[ПКМ: Поручение]");
        spawnStoryNpc(world, ox + 5.5, oy, oz + 12.5, 33, "civ_positive_musician", "§b♫ Деревенский Музыкант (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, ox - 6.5, oy, oz + 15.5, 34, "civ_positive_scholar", "§a✦ Добрый Сказитель (Позитивный) §7[ПКМ]");
        spawnEraCitizens(world, oy, 25, "ambient_home", new double[][]{{ox - 9, oz + 12}, {ox + 8, oz + 12}, {ox - 2, oz + 18}, {ox + 5, oz + 18}},
                "§aЖитель родной деревни");

        return new BlockPos(ox, oy, oz + 2);
    }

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
            case HOME -> {}
            default -> NewErasBuilder.buildNewEra(world, era, y);
        }
    }

    // =========================================================================
    // ERA I: СКИФЫ — КРАСНЫЕ СКАЛЫ, СУХАЯ ЗОЛОТАЯ СТЕПЬ, 7 ЮРТ И КРУГЛЫЙ КОЧЕВОЙ ЗАГОН!
    // =========================================================================
    static void buildScythianEra(ServerWorld world, int y) {
        Random rng = new Random(1001);
        // DISTINCT LANDSCAPE #1: Red Terracotta & Sandstone Steppe Mesas (like Tuva's Arzhaan dry steppe!)
        buildTuvanMountains(world, y, 54, 72, Blocks.RED_SANDSTONE, Blocks.TERRACOTTA, Blocks.ORANGE_TERRACOTTA, rng);
        // Rolling dry steppe sand/terracotta patches
        for (int i = 0; i < 45; i++) {
            int px = rng.nextInt(96) - 48, pz = rng.nextInt(96) - 42;
            if (Math.hypot(px, pz) < 22) continue;
            int r = 2 + rng.nextInt(4);
            Block patch = (i % 3 == 0) ? Blocks.COARSE_DIRT : (i % 3 == 1 ? Blocks.SAND : Blocks.ORANGE_TERRACOTTA);
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++)
                if (dx*dx + dz*dz <= r*r) set(world, px + dx, y - 1, pz + dz, patch);
        }
        // Steppe rock outcrops on the outskirts
        for (int i = 0; i < 12; i++) {
            double ang = (Math.PI * 2.0 * i) / 12.0;
            int rx = (int) Math.round(Math.cos(ang) * 40.0), rz = 4 + (int) Math.round(Math.sin(ang) * 40.0);
            if (Math.abs(rx) < 14 && rz > 12) continue;
            fill(world, rx - 1, y, rz - 1, rx + 1, y + 2 + rng.nextInt(3), rz + 1, Blocks.RED_SANDSTONE);
            set(world, rx, y + 4, rz, Blocks.TERRACOTTA);
        }
        buildYeniseiRiver(world, y, -32, -42, 52, Blocks.SAND, Blocks.OAK_PLANKS, 0);
        scatterTrees(world, y, 28, 52, 42, false, true, true, rng); // Steppe birches & gnarled oaks!
        scatterLushNature(world, 0, y, 4, 50, 20, 1, rng); // Dry grass, dead bushes, poppies, dandelions

        fill(world, -24, y - 1, -24, 24, y - 1, 14, Blocks.GRASS_BLOCK);
        fill(world, -5, y - 1, -18, 5, y - 1, 48, Blocks.DIRT_PATH);
        fill(world, -24, y - 1, -2, 24, y - 1, 2, Blocks.DIRT_PATH);
        fill(world, -22, y - 1, -14, 22, y - 1, -12, Blocks.DIRT_PATH);

        // 7 SCYTHIAN YURTS (6 residential + 1 furnished Nomad Dining Yurt)
        buildYurt(world, -16, y, -18, Blocks.WHITE_WOOL, Blocks.ORANGE_WOOL, false);
        buildYurt(world, 0,   y, -22, Blocks.WHITE_WOOL, Blocks.GOLD_BLOCK, false);
        buildYurt(world, 16,  y, -18, Blocks.WHITE_WOOL, Blocks.YELLOW_WOOL, false);
        buildYurt(world, -22, y, -7,  Blocks.WHITE_WOOL, Blocks.RED_WOOL, false);
        buildYurt(world, 22,  y, -7,  Blocks.WHITE_WOOL, Blocks.ORANGE_WOOL, false);
        buildYurt(world, -16, y, 7,   Blocks.WHITE_WOOL, Blocks.YELLOW_WOOL, false);
        buildYurt(world, 16,  y, 7,   Blocks.WHITE_WOOL, Blocks.RED_WOOL, true);
        spawnLabel(world, 16.5, y + 5.8, 7.5, "§6§l🍖 КОЧЕВАЯ ТРАПЕЗНАЯ ЮРТА 🍖");
        buildEraShop(world, -16, y, 12, 3, "СКИФСКИЙ ТОРГОВЫЙ ШАТЁР");

        set(world, 0, y, 0, Blocks.CAMPFIRE);
        fill(world, -22, y, 15, -6, y + 2, 15, Blocks.SPRUCE_LOG);
        fill(world, 6, y, 15, 22, y + 2, 15, Blocks.SPRUCE_LOG);
        set(world, -6, y + 3, 15, Blocks.CAMPFIRE); set(world, 6, y + 3, 15, Blocks.CAMPFIRE);

        // Unique Pen #1: Circular Nomadic Corral («Кашаа») with bone-topped posts!
        buildCircularCorralPen(world, -12, y, -7, EntityType.HORSE, EntityType.SHEEP, EntityType.SHEEP, EntityType.COW);
        spawnSaddledHorse(world, -6.5, y, -6.5, "§6Скифский Скакун §7[ПКМ: Поскакать]");
        spawnSaddledHorse(world, -6.5, y, -9.5, "§6Степной Конь §7[ПКМ: Поскакать]");

        // Golden Kurgan Arzhaan on Eastern Red Hill (x=34, z=18)
        int kx = 34, kz = 18;
        for (int r = 9; r >= 2; r -= 2) {
            int dy = (9 - r) / 2;
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++)
                if (dx * dx + dz * dz <= r * r)
                    set(world, kx + dx, y + dy, kz + dz, (dy >= 3 && dx*dx + dz*dz <= 9) ? Blocks.GOLD_BLOCK : Blocks.RED_SANDSTONE);
        }
        for (int s = 0; s < 4; s++) fill(world, kx - 10 + s * 2, y + s, kz - 1, kx - 9 + s * 2, y + s, kz + 1, Blocks.RED_SANDSTONE_SLAB);
        set(world, kx, y + 4, kz, Blocks.CAMPFIRE);
        set(world, kx - 2, y + 4, kz, Blocks.GOLD_BLOCK); set(world, kx + 2, y + 4, kz, Blocks.GOLD_BLOCK);
        spawnLabel(world, kx + 0.5, y + 6.2, kz + 0.5, "§6§l☀ КУРГАН АРЖААН • РИТУАЛ ЗОЛОТОГО ОЛЕНЯ ☀");

        placeSupplyChest(world, new BlockPos(9, y, -4),
                new ItemStack(ModItems.SCYTHIAN_BOW, 3), new ItemStack(ModItems.NOMAD_SABER, 3),
                new ItemStack(Items.ARROW, 64), new ItemStack(Items.SHIELD, 3), new ItemStack(ModItems.TUVA_TEA, 3));
        placeSingleRelicChest(world, new BlockPos(kx, y + 4, kz + 2), ModItems.SCYTHIAN_GOLD, ModItems.TUVA_BOORZAK);
        // Physical Cafe Quest Marker: Steppe Herb Basket by the Yenisei Bridge (-25, y, 0)
        set(world, -25, y, 0, Blocks.HAY_BLOCK);
        set(world, -25, y + 1, 0, Blocks.LANTERN);
        set(world, -24, y, 0, Blocks.POPPY);
        set(world, -26, y, 0, Blocks.DANDELION);
        spawnLabel(world, -24.5, y + 2.5, 0.5, "§a✦ СТЕПНОЙ ЧАБРЕЦ (Квест Трапезной) ✦");

        // Era-Specific Scythian Skins (1=Elder, 2=Warlord, 3=Nomad Cook, 4=Citizen/Herder)
        spawnStoryNpc(world, 3.5,  y, 12.5, 2, "scythian_commander", "§c§lСкифский Воевода §7[ПКМ: Оружие и Волны]");
        spawnStoryNpc(world, -3.5, y, -2.5, 1, "scythian_elder",     "§6§lСкифский Старейшина §7[ПКМ: Ритуал]");
        spawnStoryNpc(world, -8.5, y, -4.5, 4, "scythian_shepherd",  "§a§lСтепной Табунщик §7[ПКМ: Квест на лошади]");
        spawnStoryNpc(world, 12.5, y, 9.5,  3, "scythian_cafe_host", "§e§lХозяйка Трапезной Юрты §7[ПКМ: Обед и Квест]");
        spawnStoryNpc(world, -4.5, y, 6.5, 33, "civ_positive_musician", "§b♫ Скифский Сказитель (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, 8.5, y, -8.5, 34, "civ_positive_scholar", "§a✦ Добрый Травник (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, -10.5, y, 10.5, 35, "civ_negative_3", "§4☠ Угрюмый Мародёр (Негативный!) §7[ПКМ]");
        spawnEraCitizens(world, y, 4, "ambient_scythian", new double[][]{{-12, 4}, {10, 4}, {-10, -15}, {10, -15}, {-18, -2}, {18, -2}}, "§eСкифский кочевник");
    }

    // =========================================================================
    // ERA II: КАГАНАТЫ И ОРДА — ГОРНАЯ ДОЛИНА С ВОДОПАДОМ, ТАЙГА, 7+1 ЮРТ, КОНОВЯЗЬ!
    // =========================================================================
    static void buildMongolEra(ServerWorld world, int y) {
        Random rng = new Random(2002);
        // DISTINCT LANDSCAPE #2: Rocky Granite Alpine Valley + LIVE WATERFALL feeding boulder river!
        buildTuvanMountains(world, y, 54, 72, Blocks.ANDESITE, Blocks.MOSSY_COBBLESTONE, Blocks.SNOW_BLOCK, rng);
        buildYeniseiRiver(world, y, -32, -42, 52, Blocks.GRAVEL, Blocks.SPRUCE_PLANKS, 4);
        // Cascading Waterfall pouring off the northwest alpine cliff (-46, y+18, -14) into the river!
        fill(world, -46, y, -16, -42, y + 16, -12, Blocks.STONE);
        fill(world, -43, y, -15, -42, y + 15, -13, Blocks.WATER);
        for (int x = -42; x <= -33; x++) {
            set(world, x, y - 1, -14, Blocks.WATER); set(world, x, y - 2, -14, Blocks.GRAVEL);
            set(world, x, y - 1, -13, Blocks.WATER); set(world, x, y - 2, -13, Blocks.GRAVEL);
        }
        // Alpine mossy boulders + dense mixed mountain taiga
        for (int i = 0; i < 16; i++) {
            int bx = rng.nextInt(80) - 40, bz = rng.nextInt(80) - 36;
            if (Math.hypot(bx, bz) < 25 || (Math.abs(bx) < 12 && bz > 10)) continue;
            set(world, bx, y, bz, Blocks.MOSSY_COBBLESTONE);
            set(world, bx + 1, y, bz, Blocks.COBBLESTONE);
            set(world, bx, y + 1, bz, Blocks.MOSSY_COBBLESTONE);
        }
        scatterTrees(world, y, 28, 52, 56, true, true, true, rng); // Dense mixed spruce + birch + oak!
        scatterLushNature(world, 0, y, 4, 50, 22, 2, rng); // Ferns, berry bushes, blue orchids!

        fill(world, -5, y - 1, -22, 5, y - 1, 48, Blocks.DIRT_PATH);
        fill(world, -24, y - 1, -2, 24, y - 1, 2, Blocks.DIRT_PATH);
        fill(world, -22, y - 1, -13, 22, y - 1, -11, Blocks.DIRT_PATH);

        // 1 BIG KHAN YURT + 7 REGULAR YURTS (incl. Tavern Yurt «Алдын-Шай»)
        buildBigKhanYurt(world, 0, y, -24);
        spawnLabel(world, 0.5, y + 7.8, -23.5, "§b§l👑 БОЛЬШАЯ ХАНСКАЯ ЮРТА 👑");
        buildYurt(world, -16, y, -18, Blocks.WHITE_WOOL, Blocks.BLUE_WOOL, false);
        buildYurt(world, 16,  y, -18, Blocks.WHITE_WOOL, Blocks.CYAN_WOOL, false);
        buildYurt(world, -23, y, -7,  Blocks.WHITE_WOOL, Blocks.YELLOW_WOOL, false);
        buildYurt(world, 23,  y, -7,  Blocks.WHITE_WOOL, Blocks.BLUE_WOOL, false);
        buildYurt(world, -20, y, 7,   Blocks.WHITE_WOOL, Blocks.RED_WOOL, false);
        buildYurt(world, 20,  y, 7,   Blocks.WHITE_WOOL, Blocks.CYAN_WOOL, false);
        buildYurt(world, -11, y, 7,   Blocks.WHITE_WOOL, Blocks.ORANGE_WOOL, true);
        spawnLabel(world, -10.5, y + 5.8, 7.5, "§6§l☕ ЮРТА-ТРАКТИР «АЛДЫН-ШАЙ» ☕");
        buildEraShop(world, 16, y, 12, 7, "КУПЕЧЕСКАЯ ЛАВКА ОРДЫ");

        buildWatchtower(world, -9, y, 16);
        buildWatchtower(world, 9, y, 16);
        set(world, 9, y, 14, Blocks.BARREL);
        set(world, 9, y + 1, 14, Blocks.LANTERN);
        spawnLabel(world, 9.5, y + 2.5, 14.5, "§e✦ ПОСТ ДОЗОРНЫХ (Квест «Алдын-Шай») ✦");

        // Unique Pen #2: Stone-Walled Steppe Horse Paddock + Hitching Rail («Коновязь»)
        buildStonePaddockPen(world, 12, y, -6, EntityType.HORSE, EntityType.GOAT, EntityType.SHEEP, EntityType.SHEEP);
        spawnSaddledHorse(world, 6.5, y, -6.5, "§bХанский Скакун §7[ПКМ: Поскакать]");
        spawnSaddledHorse(world, 6.5, y, -9.5, "§bСтепной Конь §7[ПКМ: Поскакать]");

        int rx = -22, rz = -22;
        fill(world, rx - 3, y, rz - 3, rx + 3, y, rz + 3, Blocks.MOSSY_COBBLESTONE);
        set(world, rx, y + 1, rz, Blocks.SOUL_CAMPFIRE);
        buildBirchTree(world, rx - 2, y + 1, rz - 2, 6);
        set(world, rx + 2, y + 1, rz, Blocks.OAK_FENCE); set(world, rx + 2, y + 2, rz, Blocks.LIGHT_BLUE_WOOL);
        set(world, rx - 2, y + 1, rz + 2, Blocks.OAK_FENCE); set(world, rx - 2, y + 2, rz + 2, Blocks.YELLOW_WOOL);
        spawnLabel(world, rx + 0.5, y + 5.0, rz + 0.5, "§d§l🥁 СВЯЩЕННЫЙ ОВАА • РИТУАЛ ДУХОВ-ВОЛКОВ 🥁");

        placeSingleRelicChest(world, new BlockPos(0, y, -24), ModItems.HORDE_SCROLL, ModItems.TUVA_TEA);

        // Era-Specific Horde Skins (0=Shaman, 5=Sotnik, 6=Tavern Chef, 7=Nomad Citizen)
        spawnStoryNpc(world, 3.5,   y, 13.0,   5, "mongol_commander", "§c§lСотник Степного Аала §7[ПКМ: Оборона]");
        spawnStoryNpc(world, rx+2.5,y, rz+3.0, 0, "tuva_shaman",      "§d§lВеликий Шаман Тывы §7[ПКМ: Шаманизм]");
        spawnStoryNpc(world, 8.5,   y, -1.5,   7, "mongol_herder",    "§b§lХранитель Табуна §7[ПКМ: Хөөмей и Конь]");
        spawnStoryNpc(world, -10.5, y, 11.5,   6, "mongol_cafe_host", "§e§lПовар «Алдын-Шай» §7[ПКМ: Пир и Дээл]");
        spawnStoryNpc(world, -4.5, y, 6.5, 33, "civ_positive_musician", "§b♫ Мастер Хөөмея (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, 8.5, y, -10.5, 34, "civ_positive_scholar", "§a✦ Добрый Летописец (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, 11.5, y, 10.5, 36, "civ_negative_7", "§4☠ Степной Шпион (Негативный!) §7[ПКМ]");
        spawnEraCitizens(world, y, 7, "ambient_mongol", new double[][]{{-14, -4}, {14, 4}, {-8, -16}, {8, -16}, {-16, 2}, {16, -12}}, "§bЖитель ханского аала");
    }

    // =========================================================================
    // ERA III: БЕЛОЦАРСК 1914 — ГУСТАЯ СИБИРСКАЯ ХВОЙНАЯ ТАЙГА, ПРИСТАНЬ, 7 ИЗБ И КОНЮШНЯ!
    // =========================================================================
    static void buildBelotsarsk1914Era(ServerWorld world, int y) {
        Random rng = new Random(3003);
        // DISTINCT LANDSCAPE #3: Deep Podzol Siberian Spruce Taiga + Snowy Peaks + Wooden Yenisei Pier!
        buildTuvanMountains(world, y, 54, 72, Blocks.STONE, Blocks.PODZOL, Blocks.SNOW_BLOCK, rng);
        for (int i = 0; i < 60; i++) {
            int px = rng.nextInt(96) - 48, pz = rng.nextInt(96) - 42;
            if (Math.hypot(px, pz) < 22) continue;
            int r = 2 + rng.nextInt(4);
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++)
                if (dx*dx + dz*dz <= r*r) set(world, px + dx, y - 1, pz + dz, Blocks.PODZOL);
        }
        // Fallen mossy taiga logs
        for (int i = 0; i < 10; i++) {
            int lx = rng.nextInt(76) - 38, lz = rng.nextInt(76) - 34;
            if (Math.hypot(lx, lz) < 24 || (Math.abs(lx) < 12 && lz > 12)) continue;
            fill(world, lx, y, lz, lx + 3, y, lz, Blocks.SPRUCE_LOG);
        }
        buildYeniseiRiver(world, y, -29, -42, 52, Blocks.GRAVEL, Blocks.SPRUCE_PLANKS, 0);
        // Timber Pier / Dock jutting into the Yenisei River at (-26, y, -8)!
        fill(world, -31, y, -10, -25, y, -7, Blocks.SPRUCE_PLANKS);
        set(world, -31, y + 1, -10, Blocks.BARREL); set(world, -30, y + 1, -10, Blocks.BARREL);
        set(world, -31, y + 1, -7, Blocks.LANTERN);
        spawnLabel(world, -30.0, y + 2.8, -9.5, "§e✦ БОЧКИ С ЧАЕМ НА ПРИСТАНИ (Квест Чайной 1914) ✦");
        scatterTrees(world, y, 27, 52, 68, true, false, false, rng); // Thick towering Siberian spruces!
        scatterLushNature(world, 0, y, 4, 50, 22, 3, rng); // Ferns, sweet berries, mushrooms!

        fill(world, -5, y - 1, -24, 5, y - 1, 48, Blocks.DIRT_PATH);
        fill(world, -26, y - 1, -2, 24, y - 1, 2, Blocks.DIRT_PATH);
        fill(world, -22, y - 1, -13, 22, y - 1, -11, Blocks.DIRT_PATH);

        // 7 SIBERIAN LOG CABINS (incl. Tea House «У Енисея»)
        buildTimberCabin(world, -14, y, -20, 7, 7, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, 0,   y, -22, 9, 7, Blocks.OAK_PLANKS,    Blocks.SPRUCE_PLANKS,   false);
        buildTimberCabin(world, 14,  y, -20, 7, 7, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, -18, y, -8,  7, 7, Blocks.OAK_PLANKS,    Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, 18,  y, -8,  7, 7, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, 18,  y, 7,   7, 7, Blocks.OAK_PLANKS,    Blocks.SPRUCE_PLANKS,   false);
        buildCafeCabin(world, -15, y, 8, "§e§l☕ ЧАЙНАЯ «У ЕНИСЕЯ» (1914) ☕");
        buildEraShop(world, 14, y, 12, 10, "МАГАЗИН БЕЛОЦАРСКА 1914");

        // Convoy Wagon
        fill(world, 7, y, 5, 11, y, 10, Blocks.OAK_PLANKS);
        fill(world, 7, y + 1, 6, 11, y + 2, 9, Blocks.WHITE_WOOL);
        set(world, 7, y, 5, Blocks.DARK_OAK_LOG); set(world, 11, y, 5, Blocks.DARK_OAK_LOG);
        set(world, 7, y, 10, Blocks.DARK_OAK_LOG); set(world, 11, y, 10, Blocks.DARK_OAK_LOG);

        fill(world, -20, y, 16, -6, y + 2, 16, Blocks.SPRUCE_FENCE);
        fill(world, 6, y, 16, 20, y + 2, 16, Blocks.SPRUCE_FENCE);
        set(world, -6, y + 3, 16, Blocks.LANTERN); set(world, 6, y + 3, 16, Blocks.LANTERN);

        // Unique Pen #3: Roofed Siberian Log Stable («Конюшня») with stall dividers!
        buildLogStablePen(world, 11, y, -5, EntityType.HORSE, EntityType.COW, EntityType.COW);
        spawnSaddledHorse(world, 6.5, y, -6.5, "§eОбозный Скакун 1914 §7[ПКМ: Поскакать]");

        int rx = -22, rz = 3;
        fill(world, rx - 2, y, rz - 2, rx + 2, y, rz + 2, Blocks.COBBLESTONE);
        set(world, rx, y + 1, rz, Blocks.CAMPFIRE);
        set(world, rx, y + 1, rz - 2, Blocks.SPRUCE_LEAVES);
        set(world, rx - 2, y + 1, rz, Blocks.LANTERN); set(world, rx + 2, y + 1, rz, Blocks.LANTERN);
        spawnLabel(world, rx + 0.5, y + 4.0, rz + 0.5, "§e§l🌿 БЕРЕГ ЕНИСЕЯ • ОБРЯД «АРТЫШ» 🌿");

        placeSingleRelicChest(world, new BlockPos(9, y + 1, 7), ModItems.BELOTSARSK_DISPATCH, ModItems.MINUSINSK_KVASS);

        // Era-Specific 1914 Skins (8=Cossack Officer, 9=Merchant/Tea Host, 10=Townsfolk)
        spawnStoryNpc(world, 3.5,   y, 14.0,  8,  "commander_1914", "§c§lОфицер Заставы 1914 §7[ПКМ: Револьвер и Волны]");
        spawnStoryNpc(world, -6.0,  y, -3.5,  10, "guide_1914",     "§e§lПроводник Обоза §7[ПКМ: Обряд и Квест]");
        spawnStoryNpc(world, 11.5,  y, -12.5, 9,  "merchant_1914",  "§6§lКупец Белоцарска §7[ПКМ: Посылка]");
        spawnStoryNpc(world, -10.5, y, 9.5,   9,  "cafe_1914_host", "§e§lХозяин Чайной 1914 §7[ПКМ: Обед и Шапка]");
        spawnStoryNpc(world, -4.5, y, 6.5, 33, "civ_positive_musician", "§b♫ Гармонист Белоцарска (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, 8.5, y, -8.5, 34, "civ_positive_scholar", "§a✦ Добрый Учитель 1914 (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, 11.5, y, 10.5, 35, "civ_negative_10", "§4☠ Таёжный Налётчик (Негативный!) §7[ПКМ]");
        spawnEraCitizens(world, y, 10, "ambient_1914", new double[][]{{-10, -14}, {8, -14}, {-10, 2}, {12, 2}, {0, -15}, {-14, -2}}, "§eЖитель Белоцарска");
    }

    // =========================================================================
    // ERA IV: ФРОНТ ТНР 1941 — ВОРОНКИ ОТ СНАРЯДОВ, ГРЯЗЬ, ОБГОРЕЛЫЙ ЛЕС, 8 ИЗБ, КАМУФЛЯЖНЫЙ ЗАГОН!
    // =========================================================================
    static void buildFront1941Era(ServerWorld world, int y) {
        Random rng = new Random(4004);
        // DISTINCT LANDSCAPE #4: Muddy Wartime Foothills + Water-Filled Shell Craters + Charred Trunks!
        buildTuvanMountains(world, y, 54, 72, Blocks.DEEPSLATE, Blocks.COARSE_DIRT, Blocks.SNOW_BLOCK, rng);
        for (int i = 0; i < 65; i++) {
            int px = rng.nextInt(96) - 48, pz = rng.nextInt(96) - 42;
            if (Math.hypot(px, pz) < 20) continue;
            int r = 2 + rng.nextInt(3);
            Block mud = (i % 3 == 0) ? Blocks.COARSE_DIRT : (i % 3 == 1 ? Blocks.GRAVEL : Blocks.PODZOL);
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++)
                if (dx*dx + dz*dz <= r*r) set(world, px + dx, y - 1, pz + dz, mud);
        }
        // Artillery Shell Craters along the battle zone & flanks!
        int[][] craters = {{-14, 24}, {15, 22}, {-16, 34}, {14, 35}, {-24, 14}, {26, 12}};
        for (int[] c : craters) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                int d2 = dx*dx + dz*dz;
                if (d2 <= 4) { set(world, c[0]+dx, y - 1, c[1]+dz, Blocks.WATER); set(world, c[0]+dx, y - 2, c[1]+dz, Blocks.MUD); }
                else if (d2 <= 9) set(world, c[0]+dx, y - 1, c[1]+dz, Blocks.COARSE_DIRT);
            }
        }
        // Charred splintered wartime tree trunks on outer field!
        for (int i = 0; i < 14; i++) {
            int tx = rng.nextInt(76) - 38, tz = 18 + rng.nextInt(26);
            if (Math.abs(tx) < 11) continue;
            int h = 2 + rng.nextInt(4);
            for (int k = 0; k < h; k++) set(world, tx, y + k, tz, Blocks.DARK_OAK_LOG);
        }
        buildYeniseiRiver(world, y, -32, -42, 52, Blocks.GRAVEL, Blocks.DARK_OAK_PLANKS, -2);
        scatterTrees(world, y, 29, 52, 42, true, false, false, rng);
        scatterLushNature(world, 0, y, 4, 48, 22, 4, rng);

        fill(world, -5, y - 1, -24, 5, y - 1, 48, Blocks.COARSE_DIRT);
        fill(world, -26, y - 1, -4, 26, y - 1, 2, Blocks.DIRT_PATH);
        fill(world, -24, y - 1, -15, 24, y - 1, -13, Blocks.DIRT_PATH);

        // 8 VILLAGE CABINS (incl. Field Kitchen TNR)
        buildTimberCabin(world, -20, y, -22, 7, 7, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS, false);
        buildTimberCabin(world, -10, y, -22, 7, 7, Blocks.SPRUCE_PLANKS,   Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, 10,  y, -22, 7, 7, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS, false);
        buildTimberCabin(world, 20,  y, -22, 7, 7, Blocks.SPRUCE_PLANKS,   Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, -22, y, -9,  7, 7, Blocks.SPRUCE_PLANKS,   Blocks.DARK_OAK_PLANKS, false);
        buildTimberCabin(world, 22,  y, -9,  7, 7, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS, false);
        buildTimberCabin(world, -22, y, 5,   7, 7, Blocks.SPRUCE_PLANKS,   Blocks.DARK_OAK_PLANKS, false);
        buildCafeCabin(world, 20, y, 5, "§a§l🍲 ПОЛЕВАЯ КУХНЯ ТНР (1941) 🍲");
        buildEraShop(world, -16, y, 12, 12, "ВОЕНТОРГ ТНР 1941");

        // Medical Tent
        fill(world, -15, y, -2, -9, y + 3, 4, Blocks.WHITE_WOOL);
        fill(world, -14, y, -1, -10, y + 2, 3, Blocks.AIR);
        set(world, -12, y + 3, 1, Blocks.RED_WOOL);
        fill(world, -9, y, 0, -9, y + 1, 2, Blocks.AIR);
        placeBed(world, -14, y, 0, Blocks.WHITE_BED, Direction.NORTH);
        set(world, -12, y + 2, 1, Blocks.LANTERN);

        // Unique Pen #4: Camouflaged Wartime Cavalry Paddock (Sandbags + Green Camo Canopy!)
        buildCamoCavalryPen(world, 12, y, -8, EntityType.HORSE, EntityType.HORSE, EntityType.SHEEP);
        spawnSaddledHorse(world, 7.0, y, -8.5, "§aКавалерийский Конь ТНР");

        fill(world, -22, y, 16, -6, y + 1, 16, Blocks.SANDSTONE);
        fill(world, -22, y + 2, 16, -6, y + 2, 16, Blocks.IRON_BARS);
        fill(world, 6, y, 16, 22, y + 1, 16, Blocks.SANDSTONE);
        fill(world, 6, y + 2, 16, 22, y + 2, 16, Blocks.IRON_BARS);
        fill(world, -15, y, 10, -9, y + 3, 14, Blocks.STONE_BRICKS);
        fill(world, -14, y, 11, -10, y + 2, 13, Blocks.AIR);
        fill(world, -13, y + 1, 14, -11, y + 1, 14, Blocks.AIR);

        fill(world, -3, y, -18, 3, y, -14, Blocks.POLISHED_ANDESITE);
        set(world, 0, y + 1, -16, Blocks.CAMPFIRE);
        set(world, -2, y + 1, -16, Blocks.RED_BANNER); set(world, 2, y + 1, -16, Blocks.RED_BANNER);
        spawnLabel(world, 0.5, y + 4.2, -15.5, "§c§l🔥 ВЕЧНЫЙ КОСТЁР ТНР • ОГНЕННЫЙ ОБЕРЕГ ВОИНОВ 🔥");

        placeSingleRelicChest(world, new BlockPos(-12, y, 12), ModItems.FRONTLINE_AMMO, ModItems.MINUSINSK_BAIKAL);
        // Physical Medic Quest Crate inside Pillbox (-12, y, 10) & Field Kitchen Trench Post (8, y, 15)
        set(world, -12, y, 10, Blocks.WHITE_WOOL);
        set(world, -12, y + 1, 10, Blocks.LANTERN);
        spawnLabel(world, -11.5, y + 2.4, 10.5, "§a✦ АПТЕЧКА В ДОТЕ (Квест Медпалатки) ✦");
        set(world, 8, y, 15, Blocks.BARREL);
        set(world, 8, y + 1, 15, Blocks.CAMPFIRE);
        spawnLabel(world, 8.5, y + 2.5, 15.5, "§e✦ ПОСТ В ОКОПАХ (Квест Полевой Кухни) ✦");

        // Era-Specific 1941 Skins (11=Commissar, 12=Medic/Field Cook, 13=Wartime Villager)
        spawnStoryNpc(world, 3.5,  y, 13.5,  11, "commissar_1941", "§c§lКомиссар ТНР 1941 §7[ПКМ: Мосина и Волны]");
        spawnStoryNpc(world, -7.5, y, 1.5,   12, "medic_1941",     "§a§lВоенный Фельдшер §7[ПКМ: Медпалатка]");
        spawnStoryNpc(world, 0.5,  y, -12.0, 13, "elder_1941",     "§6§lСтароста Деревни §7[ПКМ: Огненный Оберег]");
        spawnStoryNpc(world, 15.5, y, 6.5,   12, "cafe_1941_cook", "§e§lПовар Полевой Кухни §7[ПКМ: Паёк за квест]");
        spawnStoryNpc(world, -4.5, y, 6.5, 33, "civ_positive_musician", "§b♫ Фронтовой Баянист (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, 8.5, y, -10.5, 34, "civ_positive_scholar", "§a✦ Добрый Доброволец (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, 11.5, y, 11.5, 36, "civ_negative_12", "§4☠ Вражеский Диверсант (Негативный!) §7[ПКМ]");
        spawnEraCitizens(world, y, 13, "ambient_1941", new double[][]{{-12, -16}, {12, -16}, {-14, -6}, {10, 6}, {-8, 8}, {14, -2}}, "§7Житель ТНР 1941");
    }

    // =========================================================================
    // ERA V: ОГРОМНЫЙ РАЙОН КЫЗЫЛА (8 ХРУЩЁВОК, ТЕАТР, ТЦ, 2 ПЕРЕКРЁСТКА, НАБЕРЕЖНАЯ ЕНИСЕЯ, АВТОБУС И МАШИНЫ!)
    // =========================================================================
    static void buildModernKyzylEra(ServerWorld world, int y) {
        Random rng = new Random(5005);
        // Distant Sayan & Mount Dogee ridge framing the huge city district!
        buildTuvanMountains(world, y, 82, 96, Blocks.STONE, Blocks.GRASS_BLOCK, Blocks.WHITE_CONCRETE, rng);
        buildYeniseiRiver(world, y, -54, -70, 68, Blocks.SAND, Blocks.STONE_BRICKS, -38);
        // Second stone river bridge at z = 8 leading to the riverside promenade!
        for (int z = 7; z <= 9; z++) {
            int cx = -54 + (int) Math.round(Math.sin(z * 0.11) * 3.5);
            for (int dx = -4; dx <= 4; dx++) {
                set(world, cx + dx, y, z, Blocks.STONE_BRICKS);
                if (z != 8 && (Math.abs(dx) == 4 || dx == 0)) {
                    set(world, cx + dx, y + 1, z, Blocks.COBBLESTONE_WALL);
                    if (dx == 0) set(world, cx + dx, y + 2, z, Blocks.LANTERN);
                }
            }
        }

        // MASSIVE URBAN PAVED FOOTPRINT (-48..54 X, -66..36 Z) + 4-LANE MAIN PROSPEKT + TWO CROSS-AVENUES!
        fill(world, -48, y - 1, -66, 54, y - 1, 36, Blocks.SMOOTH_STONE);       // Wide sidewalks, parks & courtyards
        fill(world, -8,  y - 1, -66, 8,  y - 1, 64, Blocks.GRAY_CONCRETE);      // Long 4-Lane Main Kyzyl Prospekt!
        fill(world, -48, y - 1, -42, 54, y - 1, -34, Blocks.GRAY_CONCRETE);     // North Cross-Avenue!
        fill(world, -48, y - 1, -14, 54, y - 1, -6,  Blocks.GRAY_CONCRETE);     // Central Cross-Avenue!

        // Concrete curbs & dashed road lines along the entire avenue
        for (int z = -64; z <= 60; z++) {
            boolean inCross = (z >= -42 && z <= -34) || (z >= -14 && z <= -6);
            if (!inCross) {
                set(world, -9, y - 1, z, Blocks.POLISHED_ANDESITE);
                set(world,  9, y - 1, z, Blocks.POLISHED_ANDESITE);
                if ((z & 3) < 2) set(world, 0, y - 1, z, Blocks.WHITE_CONCRETE);
            }
        }
        // Horizontal cross-street dashed lines
        for (int x = -46; x <= 52; x += 4) {
            if (x >= -9 && x <= 9) continue;
            set(world, x, y - 1, -38, Blocks.WHITE_CONCRETE); set(world, x + 1, y - 1, -38, Blocks.WHITE_CONCRETE);
            set(world, x, y - 1, -10, Blocks.WHITE_CONCRETE); set(world, x + 1, y - 1, -10, Blocks.WHITE_CONCRETE);
        }
        // Zebra Crosswalks at intersections & southern square
        for (int x = -7; x <= 7; x += 2) {
            fill(world, x, y - 1, -45, x, y - 1, -43, Blocks.WHITE_CONCRETE);
            fill(world, x, y - 1, -33, x, y - 1, -31, Blocks.WHITE_CONCRETE);
            fill(world, x, y - 1, -17, x, y - 1, -15, Blocks.WHITE_CONCRETE);
            fill(world, x, y - 1,  -5, x, y - 1,  -3, Blocks.WHITE_CONCRETE);
            fill(world, x, y - 1,  20, x, y - 1,  22, Blocks.WHITE_CONCRETE);
        }

        // Streetlights, traffic lights, green boulevard lawns & flowers!
        for (int z = -62; z <= 32; z += 12) {
            if ((z >= -44 && z <= -32) || (z >= -16 && z <= -4)) continue;
            buildStreetLamp(world, -10, y, z, true);
            buildStreetLamp(world,  10, y, z, false);
            fill(world, -13, y - 1, z - 2, -11, y - 1, z + 2, Blocks.GRASS_BLOCK);
            fill(world,  11, y - 1, z - 2,  13, y - 1, z + 2, Blocks.GRASS_BLOCK);
            set(world, -12, y, z, (z % 24 == 0) ? Blocks.POPPY : Blocks.DANDELION);
            set(world,  12, y, z, (z % 24 == 0) ? Blocks.OXEYE_DAISY : Blocks.POPPY);
        }

        // Lush Courtyard Birch & Oak Trees across the entire microdistrict!
        int[][] cityTrees = {
                {-12,-54},{12,-54},{-32,-54},{32,-54},{-12,-28},{12,-28},
                {-12,2},{12,2},{-32,-2},{32,-2},{-12,26},{12,26},
                {-42,-28},{46,-28},{-42,22},{46,22},{-32,26},{32,26}
        };
        for (int i = 0; i < cityTrees.length; i++) {
            if (i % 2 == 0) buildOakTree(world, cityTrees[i][0], y, cityTrees[i][1], 6);
            else buildBirchTree(world, cityTrees[i][0], y, cityTrees[i][1], 6);
        }

        // 8 AUTHENTIC 5-STORY KHRUSHCHYOVKAS (EXACTLY LIKE THE PHOTO!) forming 4 full residential blocks!
        buildKhrushchyovka(world, -23, y, -54, true,  Blocks.YELLOW_TERRACOTTA, Blocks.TERRACOTTA);
        buildKhrushchyovka(world,  23, y, -54, false, Blocks.SANDSTONE,         Blocks.TERRACOTTA);
        buildKhrushchyovka(world, -40, y, -54, true,  Blocks.YELLOW_TERRACOTTA, Blocks.BRICKS);
        buildKhrushchyovka(world,  42, y, -54, false, Blocks.YELLOW_TERRACOTTA, Blocks.TERRACOTTA);

        buildKhrushchyovka(world, -23, y, -26, true,  Blocks.YELLOW_TERRACOTTA, Blocks.TERRACOTTA);
        buildKhrushchyovka(world,  23, y, -26, false, Blocks.SANDSTONE,         Blocks.TERRACOTTA);
        buildKhrushchyovka(world, -23, y,  24, true,  Blocks.YELLOW_TERRACOTTA, Blocks.BRICKS);
        buildKhrushchyovka(world,  23, y,  24, false, Blocks.YELLOW_TERRACOTTA, Blocks.TERRACOTTA);

        // Physical Cafe Quest Marker right at Khrushchyovka Porch №1 (-17, y, -26)!
        spawnLabel(world, -16.5, y + 3.2, -25.5, "§6✦ ПОДЪЕЗД №1 (Доставка бууз «Тос-Карак») ✦");

        // 4 ADDITIONAL MAJOR KYZYL CITY LANDMARKS (Theatre, Shopping Mall & 2 Tall Apartment Blocks)!
        // 1) National Tuva Theatre / Palace of Culture (White columns & terracotta/gold roof at -40, y, -24)
        buildModernCityBlock(world, -40, y, -24, 14, 14, 14, Blocks.QUARTZ_BLOCK, Blocks.RED_TERRACOTTA);
        for (int z = -29; z <= -19; z += 2) {
            for (int h = 0; h < 10; h++) set(world, -32, y + h, z, Blocks.QUARTZ_PILLAR);
        }
        spawnLabel(world, -39.5, y + 16.0, -23.5, "§e§l🎭 НАЦИОНАЛЬНЫЙ ТЕАТР ТЫВЫ 🎭");

        // 2) Shopping Center «Кызыл-Плаза» (Glass & modern concrete mall at 42, y, -24)
        buildModernCityBlock(world, 42, y, -24, 16, 15, 16, Blocks.LIGHT_GRAY_CONCRETE, Blocks.LIGHT_BLUE_CONCRETE);
        spawnLabel(world, 42.5, y + 17.0, -23.5, "§b§l🏬 ТЦ «КЫЗЫЛ-ПЛАЗА» 🏬");

        // 3-4) Two 7-story modern apartment towers at far corners
        buildModernCityBlock(world, -42, y, 25, 12, 20, 12, Blocks.WHITE_CONCRETE, Blocks.LIGHT_BLUE_CONCRETE);
        buildModernCityBlock(world,  42, y, 25, 12, 20, 12, Blocks.LIGHT_GRAY_CONCRETE, Blocks.ORANGE_TERRACOTTA);

        // Furnished Кафе «Тос-Карак» (18, y, 6) & Ларёк «Минусинск» (-16, y, 8)
        buildModernCafe(world, 18, y, 6, "§6§l🥟 КАФЕ «ТОС-КАРАК» (БУУЗЫ И ШАЙ) 🥟", Blocks.RED_TERRACOTTA, Blocks.YELLOW_CONCRETE);
        buildEraShop(world, -16, y, 16, 15, "МАГАЗИН «ПРОДУКТЫ И ПИВАСИК»");

        fill(world, -19, y, 5, -13, y + 3, 11, Blocks.BLUE_CONCRETE);
        fill(world, -18, y, 6, -14, y + 2, 10, Blocks.AIR);
        fill(world, -13, y + 1, 6, -13, y + 2, 10, Blocks.GLASS);
        fill(world, -19, y + 4, 5, -13, y + 4, 11, Blocks.YELLOW_CONCRETE);
        set(world, -16, y + 2, 8, Blocks.SEA_LANTERN);
        spawnLabel(world, -16.0, y + 5.3, 8.0, "§e§l🥤 ЛАРЁК: НАПИТКИ ИЗ МИНУСИНСКА 🥤");

        // Bus Stop Shelter + Sleek City Bus parked along the boulevard!
        fill(world, -11, y, -2, -10, y + 3, 2, Blocks.LIGHT_BLUE_STAINED_GLASS);
        fill(world, -11, y + 3, -2, -9, y + 3, 2, Blocks.BLUE_CONCRETE);
        set(world, -10, y, 0, Blocks.OAK_STAIRS);
        buildCityBus(world, -5, y, 0);

        // GRAND RIVERSIDE «ЦЕНТР АЗИИ» OBELISK PLAZA on the Western Embankment (-40, y, 8)!
        fill(world, -45, y - 1, 2, -35, y - 1, 14, Blocks.POLISHED_ANDESITE);
        fill(world, -43, y, 5, -37, y, 11, Blocks.QUARTZ_BLOCK);
        fill(world, -42, y + 1, 6, -38, y + 1, 10, Blocks.GOLD_BLOCK);
        for (int h = 2; h <= 16; h++) {
            set(world, -40, y + h, 8, Blocks.GOLD_BLOCK);
            if (h < 9) { set(world, -41, y + h, 8, Blocks.QUARTZ_PILLAR); set(world, -39, y + h, 8, Blocks.QUARTZ_PILLAR); }
        }
        set(world, -40, y + 17, 8, Blocks.SEA_LANTERN);
        spawnLabel(world, -39.5, y + 18.6, 8.5, "§6§l★ ОБЕЛИСК «ЦЕНТР АЗИИ» — НАБЕРЕЖНАЯ ЕНИСЕЯ ★");

        // Ritual «Обряд Белой Пищи (Ак Чем)» on the Embankment Plaza (-30, y, 8)
        fill(world, -32, y, 6, -28, y, 10, Blocks.QUARTZ_BLOCK);
        set(world, -30, y + 1, 8, Blocks.CAULDRON);
        set(world, -32, y + 1, 6, Blocks.LIGHT_BLUE_BANNER); set(world, -28, y + 1, 10, Blocks.WHITE_BANNER);
        spawnLabel(world, -29.5, y + 3.8, 8.5, "§b§l🥛 НАБЕРЕЖНАЯ • ОБРЯД «АК ЧЕМ» 🥛");

        // 7 SLEEK LOW-PROFILE CARS ALONG THE HUGE KYZYL PROSPEKT!
        buildSleekStreetCar(world, -5, y, -54, Blocks.WHITE_CONCRETE,  Blocks.QUARTZ_STAIRS,    Blocks.QUARTZ_SLAB,    true);
        buildSleekStreetCar(world,  5, y, -48, Blocks.YELLOW_CONCRETE, Blocks.SANDSTONE_STAIRS, Blocks.SANDSTONE_SLAB, false);
        buildSleekStreetCar(world, -5, y, -26, Blocks.BLUE_CONCRETE,   Blocks.WARPED_STAIRS,    Blocks.WARPED_SLAB,    true);
        buildSleekStreetCar(world,  5, y, -22, Blocks.RED_CONCRETE,    Blocks.BRICK_STAIRS,     Blocks.BRICK_SLAB,     false);
        buildSleekStreetCar(world,  5, y,   8, Blocks.WHITE_CONCRETE,  Blocks.QUARTZ_STAIRS,    Blocks.QUARTZ_SLAB,    false);
        buildSleekStreetCar(world, -5, y,  18, Blocks.YELLOW_CONCRETE, Blocks.SANDSTONE_STAIRS, Blocks.SANDSTONE_SLAB, true);
        buildSleekStreetCar(world,  5, y,  28, Blocks.BLUE_CONCRETE,   Blocks.WARPED_STAIRS,    Blocks.WARPED_SLAB,    false);

        // Expanded Urban Dog-Walking Park (36, y, 8)
        buildUrbanDogParkPen(world, 36, y, 8, EntityType.WOLF, EntityType.CAT, EntityType.WOLF, EntityType.CAT);

        // 6 Friendly Talking Sentient Tuva Dogs across Kyzyl!
        int[][] dogSpots = {{-6, -2}, {6, -2}, {-6, 10}, {6, 10}, {-34, 8}, {28, 6}};
        String[] dogNames = {"§eПёс-Философ", "§eСтарший Пёс Кызыла", "§eПёс-Экономист", "§eУчёный Пёс Тывы", "§eПёс-Поэт Енисея", "§eПёс-Урбанист"};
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

        placeSingleRelicChest(world, new BlockPos(-36, y, -16), ModItems.TUVA_SHAWARMA, ModItems.MINUSINSK_TARKHUN);

        spawnStoryNpc(world, 4.0,   y, 26.0, 14, "kyzyl_commander",  "§c§lОфицер Обороны Кызыла §7[ПКМ: Волны]");
        spawnStoryNpc(world, -11.5, y, 8.0,  16, "minusinsk_vendor", "§b§lПродавец «Минусинск» §7[ПКМ: Напитки]");
        spawnStoryNpc(world, 12.5,  y, 6.0,  15, "kyzyl_cafe_chef",  "§6§lШеф «Тос-Карак» §7[ПКМ: Буузы и Квесты]");
        spawnStoryNpc(world, -29.5, y, 11.5, 23, "kyzyl_elder",      "§6§lХранитель Центра Азии §7[ПКМ: Обряд]");
        spawnStoryNpc(world, -10.5, y, -2.5, 33, "civ_positive_musician", "§b♫ Уличный Музыкант Кызыла (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, 10.5, y, -18.5, 34, "civ_positive_scholar", "§a✦ Добрый Краевед (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, -10.5, y, 16.5, 30, "civ_negative_15", "§4☠ Районный Хулиган (Негативный!) §7[ПКМ]");
        spawnEraCitizens(world, y, 17, "ambient_kyzyl", new double[][]{
                {-10,-52},{10,-52},{-10,-30},{10,-30},{-10,-16},{10,-16},
                {-10,4},{10,4},{-30,-20},{30,-20},{-10,18},{10,18}
        }, "§fЖитель Кызыла");
    }

    // =========================================================================
    // ERA VI: ОГРОМНЫЙ НЕО-ИМПЕРСКИЙ МЕГАПОЛИС (10 НЕБОСКРЁБОВ, СЕНАТ, 2 ТРИУМФАЛЬНЫЕ АРКИ, 6 ЛИМУЗИНОВ!)
    // =========================================================================
    static void buildDogEmpireEra(ServerWorld world, int y) {
        Random rng = new Random(6006);
        buildTuvanMountains(world, y, 84, 98, Blocks.RED_SANDSTONE, Blocks.GOLD_ORE, Blocks.GOLD_BLOCK, rng);
        buildYeniseiRiver(world, y, -54, -70, 68, Blocks.GOLD_BLOCK, Blocks.QUARTZ_BLOCK, -38);
        for (int z = 7; z <= 9; z++) {
            int cx = -54 + (int) Math.round(Math.sin(z * 0.11) * 3.5);
            for (int dx = -4; dx <= 4; dx++) set(world, cx + dx, y, z, Blocks.QUARTZ_BLOCK);
        }

        // MASSIVE MARBLE & OBSIDIAN IMPERIAL METROPOLIS (-48..54 X, -66..36 Z)
        fill(world, -48, y - 1, -66, 54, y - 1, 36, Blocks.POLISHED_DIORITE);
        fill(world, -9,  y - 1, -66, 9,  y - 1, 64, Blocks.POLISHED_BLACKSTONE);
        fill(world, -1,  y - 1, -64, 1,  y - 1, 30, Blocks.GOLD_BLOCK);
        fill(world, -48, y - 1, -42, 54, y - 1, -34, Blocks.POLISHED_BLACKSTONE);
        fill(world, -48, y - 1, -14, 54, y - 1, -6,  Blocks.POLISHED_BLACKSTONE);

        // TWO GRAND TRIUMPHAL IMPERIAL ARCHES spanning over the Prospekt!
        for (int az : new int[]{-46, -18}) {
            fill(world, -11, y, az - 1, -9, y + 11, az + 1, Blocks.QUARTZ_PILLAR);
            fill(world,   9, y, az - 1, 11, y + 11, az + 1, Blocks.QUARTZ_PILLAR);
            fill(world, -12, y + 11, az - 2, 12, y + 13, az + 2, Blocks.GOLD_BLOCK);
            fill(world, -10, y + 14, az - 1, 10, y + 14, az + 1, Blocks.RED_CONCRETE);
            set(world, 0, y + 15, az, Blocks.SEA_LANTERN);
        }
        // Physical Cafe Quest Post right under the Northern Triumphal Arch (0, y, -46)!
        set(world, 0, y, -46, Blocks.GOLD_BLOCK);
        set(world, 0, y + 1, -46, Blocks.SEA_LANTERN);
        spawnLabel(world, 0.5, y + 2.8, -45.5, "§6✦ ТРИУМФАЛЬНАЯ АРКА (Квест «Царского Пира») ✦");

        // Golden boulevard lanterns & trees along the huge avenue
        for (int z = -62; z <= 30; z += 12) {
            if ((z >= -48 && z <= -32) || (z >= -20 && z <= -4)) continue;
            set(world, -10, y, z, Blocks.GOLD_BLOCK); set(world, -10, y + 1, z, Blocks.QUARTZ_PILLAR);
            set(world, -10, y + 2, z, Blocks.QUARTZ_PILLAR); set(world, -10, y + 3, z, Blocks.SEA_LANTERN);
            set(world,  10, y, z, Blocks.GOLD_BLOCK); set(world,  10, y + 1, z, Blocks.QUARTZ_PILLAR);
            set(world,  10, y + 2, z, Blocks.QUARTZ_PILLAR); set(world,  10, y + 3, z, Blocks.SEA_LANTERN);
        }
        for (int[] t : new int[][]{{-12,-56},{12,-56},{-12,-28},{12,-28},{-12,2},{12,2},{-12,24},{12,24}}) {
            buildBirchTree(world, t[0], y, t[1], 6);
        }

        // 10 MONUMENTAL NEO-IMPERIAL ART-DECO SKYSCRAPERS & MINISTRIES!
        buildImperialSkyscraper(world, -23, y, -56, 14, 30, 12, Blocks.QUARTZ_BLOCK,     Blocks.GOLD_BLOCK, Blocks.RED_CONCRETE);
        buildImperialSkyscraper(world,  23, y, -56, 14, 32, 12, Blocks.QUARTZ_BLOCK,     Blocks.GOLD_BLOCK, Blocks.BLUE_CONCRETE);
        buildImperialSkyscraper(world, -42, y, -56, 14, 24, 12, Blocks.SMOOTH_QUARTZ,    Blocks.GOLD_BLOCK, Blocks.RED_TERRACOTTA);
        buildImperialSkyscraper(world,  42, y, -56, 14, 26, 12, Blocks.POLISHED_DIORITE, Blocks.GOLD_BLOCK, Blocks.RED_CONCRETE);

        buildImperialSkyscraper(world, -23, y, -26, 14, 24, 12, Blocks.SMOOTH_QUARTZ,    Blocks.GOLD_BLOCK, Blocks.RED_CONCRETE);
        buildImperialSkyscraper(world,  23, y, -26, 14, 28, 12, Blocks.QUARTZ_BLOCK,     Blocks.GOLD_BLOCK, Blocks.BLUE_CONCRETE);
        buildImperialSkyscraper(world,  42, y, -26, 14, 22, 12, Blocks.POLISHED_DIORITE, Blocks.GOLD_BLOCK, Blocks.YELLOW_CONCRETE);

        buildImperialSkyscraper(world, -23, y,  24, 14, 22, 12, Blocks.QUARTZ_BLOCK,     Blocks.GOLD_BLOCK, Blocks.RED_CONCRETE);
        buildImperialSkyscraper(world,  23, y,  24, 14, 24, 12, Blocks.SMOOTH_QUARTZ,    Blocks.GOLD_BLOCK, Blocks.BLUE_CONCRETE);
        buildImperialSkyscraper(world,  42, y,  24, 14, 20, 12, Blocks.QUARTZ_BLOCK,     Blocks.GOLD_BLOCK, Blocks.RED_TERRACOTTA);

        // GRAND IMPERIAL SENATE PALACE with Golden Dome on the Western Plaza (-42, y, -24)!
        buildImperialSkyscraper(world, -42, y, -24, 16, 18, 16, Blocks.QUARTZ_BLOCK, Blocks.GOLD_BLOCK, Blocks.GOLD_BLOCK);
        spawnLabel(world, -41.5, y + 23.0, -23.5, "§6§l🏛 ИМПЕРСКИЙ СЕНАТ ВЕЛИКОЙ ТЫВЫ 🏛");

        // Furnished Grand Imperial Cafe «Царский Пир» (18, y, 6)
        buildModernCafe(world, 18, y, 6, "§6§l👑 ИМПЕРСКОЕ КАФЕ «ЦАРСКИЙ ПИР» 👑", Blocks.QUARTZ_BLOCK, Blocks.GOLD_BLOCK);
        buildEraShop(world, -16, y, 16, 16, "ИМПЕРСКИЙ ТОРГОВЫЙ ДОМ");

        // 6 SLEEK HOVERING GOLDEN IMPERIAL LIMOS + 2 PARKED ROYAL CARS!
        buildSleekHoverCar(world, -5, y + 6,  -56, Blocks.GOLD_BLOCK,   Blocks.QUARTZ_STAIRS, Blocks.QUARTZ_SLAB, Blocks.SEA_LANTERN, true);
        buildSleekHoverCar(world,  5, y + 9,  -30, Blocks.RED_CONCRETE, Blocks.QUARTZ_STAIRS, Blocks.GOLD_BLOCK,  Blocks.SEA_LANTERN, false);
        buildSleekHoverCar(world, -5, y + 11,  -4, Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_STAIRS, Blocks.QUARTZ_SLAB, Blocks.GLOWSTONE,   true);
        buildSleekHoverCar(world,  5, y + 14,  14, Blocks.GOLD_BLOCK,   Blocks.QUARTZ_STAIRS, Blocks.RED_CONCRETE,Blocks.SEA_LANTERN, false);
        buildSleekHoverCar(world, -28,y + 12, -10, Blocks.GOLD_BLOCK,   Blocks.QUARTZ_STAIRS, Blocks.QUARTZ_SLAB, Blocks.SEA_LANTERN, true);
        buildSleekHoverCar(world,  28,y + 13, -38, Blocks.RED_CONCRETE, Blocks.QUARTZ_STAIRS, Blocks.GOLD_BLOCK,  Blocks.SEA_LANTERN, false);
        buildSleekStreetCar(world, -5, y, -28, Blocks.GOLD_BLOCK, Blocks.QUARTZ_STAIRS, Blocks.QUARTZ_SLAB, true);
        buildSleekStreetCar(world,  5, y,  12, Blocks.RED_CONCRETE, Blocks.QUARTZ_STAIRS, Blocks.QUARTZ_SLAB, false);

        // Royal Menagerie Park & Golden Fountain Ritual Plaza
        buildRoyalMenageriePen(world, -38, y, 10, EntityType.HORSE, EntityType.LLAMA, EntityType.SHEEP, EntityType.HORSE);
        int rx = -18, rz = 8;
        fill(world, rx - 3, y, rz - 3, rx + 3, y, rz + 3, Blocks.GOLD_BLOCK);
        fill(world, rx - 2, y, rz - 2, rx + 2, y, rz + 2, Blocks.WATER);
        set(world, rx, y + 1, rz, Blocks.GOLD_BLOCK); set(world, rx, y + 2, rz, Blocks.SEA_LANTERN);
        spawnLabel(world, rx + 0.5, y + 4.4, rz + 0.5, "§6§l👑 ЗОЛОТОЙ ФОНТАН • РИТУАЛ СТЕПНОГО ВЕТРА 👑");

        // 6 Peaceful Imperial Citizen Dogs!
        for (int[] sp : new int[][]{{-6, -24}, {6, -24}, {-6, 4}, {6, 4}, {-26, 8}, {28, 6}}) {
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

        placeSingleRelicChest(world, new BlockPos(-32, y, -16), ModItems.IMPERIAL_DECREE, ModItems.MINUSINSK_BAIKAL);

        spawnStoryNpc(world, 4.0,   y, 26.0, 18, "empire_commander", "§c§lКомандир Повстанцев §7[ПКМ: Броня и Бой]");
        spawnStoryNpc(world, -12.5, y, 8.0,  18, "dog_empire_envoy", "§6§lПосол Империи Тывы §7[ПКМ: Ритуал]");
        spawnStoryNpc(world, 12.5,  y, 6.0,  19, "empire_cafe_chef", "§e§lШеф «Царского Пира» §7[ПКМ: Пир и Квесты]");
        spawnStoryNpc(world, -10.5, y, -2.5, 33, "civ_positive_musician", "§b♫ Имперский Менестрель (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, 10.5, y, -18.5, 34, "civ_positive_scholar", "§a✦ Добрый Философ Империи (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, -10.5, y, 18.5, 35, "civ_negative_16", "§4☠ Коррумпированный Чиновник (Негативный!) §7[ПКМ]");
        spawnEraCitizens(world, y, 18, "ambient_empire", new double[][]{
                {-10,-52},{10,-52},{-10,-28},{10,-28},{-10,-4},{10,-4},{-30,-20},{30,-20},{-10,16},{10,16}
        }, "§6Гражданин Великой Империи");
    }

    // =========================================================================
    // ERA VII: ОГРОМНЫЙ ШАНХАЙ-2099 (10 КИБЕР-НЕБОСКРЁБОВ, 2 ВОЗДУШНЫХ МОСТА, 58-БЛОКОВАЯ БАШНЯ ARASAKA!)
    // =========================================================================
    static void buildShanghai2099Era(ServerWorld world, int y) {
        Random rng = new Random(7007);

        // Distant Outer Megacity Horizon Towers (radius 86!)
        for (int i = 0; i < 20; i++) {
            double ang = (Math.PI * 2.0 * i) / 20.0;
            int bx = (int) Math.round(Math.cos(ang) * 86.0);
            int bz = 14 + (int) Math.round(Math.sin(ang) * 86.0);
            int bw = 8 + rng.nextInt(5);
            int bh = 32 + rng.nextInt(26);
            Block accent = (i % 2 == 0) ? Blocks.CYAN_STAINED_GLASS : Blocks.MAGENTA_STAINED_GLASS;
            fill(world, bx - bw / 2, y, bz - bw / 2, bx + bw / 2, y + bh, bz + bw / 2, Blocks.DEEPSLATE_TILES);
            for (int h = 4; h < bh; h += 6) {
                set(world, bx - bw / 2, y + h, bz, accent);
                set(world, bx + bw / 2, y + h, bz, accent);
            }
        }

        buildYeniseiRiver(world, y, -54, -70, 74, Blocks.BLACK_CONCRETE, Blocks.CYAN_CONCRETE, -38);
        for (int z = -11; z <= -9; z++) {
            int cx = -54 + (int) Math.round(Math.sin(z * 0.11) * 3.5);
            for (int dx = -4; dx <= 4; dx++) set(world, cx + dx, y, z, Blocks.CYAN_CONCRETE);
        }

        // MASSIVE NIGHT-CITY CYBERPUNK DISTRICT (-48..54 X, -66..28 Z)
        fill(world, -48, y - 1, -66, 54, y - 1, 28, Blocks.POLISHED_BLACKSTONE);
        fill(world, -8,  y - 1, -66, 8,  y - 1, 28, Blocks.BLACK_CONCRETE);
        fill(world, -48, y - 1, -42, 54, y - 1, -34, Blocks.BLACK_CONCRETE);
        fill(world, -48, y - 1, -14, 54, y - 1, -6,  Blocks.BLACK_CONCRETE);
        for (int z = -64; z <= 26; z += 4) {
            if ((z >= -44 && z <= -32) || (z >= -16 && z <= -4)) continue;
            set(world, -8, y - 1, z, Blocks.SEA_LANTERN);
            set(world,  8, y - 1, z, Blocks.SEA_LANTERN);
            set(world,  0, y - 1, z, Blocks.CYAN_CONCRETE);
        }

        // TWO ELEVATED NEON SKYBRIDGES spanning high above the Night-City Avenue!
        for (int[] sb : new int[][]{{-38, 13}, {-10, 14}}) {
            int sz = sb[0], sh = sb[1];
            fill(world, -17, y + sh, sz - 2, 17, y + sh, sz + 2, Blocks.POLISHED_BLACKSTONE);
            fill(world, -17, y + sh + 1, sz - 2, 17, y + sh + 2, sz - 2, Blocks.CYAN_STAINED_GLASS);
            fill(world, -17, y + sh + 1, sz + 2, 17, y + sh + 2, sz + 2, Blocks.MAGENTA_STAINED_GLASS);
            fill(world, -17, y + sh + 3, sz - 2, 17, y + sh + 3, sz + 2, Blocks.GRAY_CONCRETE);
        }

        // 10 TOWERING DARK BRUTALIST CYBERPUNK SKYSCRAPERS lining all blocks!
        buildCyberBrutalistTower(world, -22, y, -56, 14, 34, 12, Blocks.CYAN_STAINED_GLASS);
        buildCyberBrutalistTower(world,  22, y, -56, 14, 38, 12, Blocks.MAGENTA_STAINED_GLASS);
        buildCyberBrutalistTower(world, -40, y, -56, 14, 28, 12, Blocks.RED_STAINED_GLASS);
        buildCyberBrutalistTower(world,  42, y, -56, 14, 30, 12, Blocks.LIGHT_BLUE_STAINED_GLASS);

        buildCyberBrutalistTower(world, -22, y, -26, 14, 28, 12, Blocks.LIGHT_BLUE_STAINED_GLASS);
        buildCyberBrutalistTower(world,  22, y, -26, 14, 32, 12, Blocks.RED_STAINED_GLASS);
        buildCyberBrutalistTower(world, -40, y, -26, 14, 24, 12, Blocks.MAGENTA_STAINED_GLASS);
        buildCyberBrutalistTower(world,  42, y, -26, 14, 26, 12, Blocks.CYAN_STAINED_GLASS);

        buildCyberBrutalistTower(world, -34, y,  12, 14, 26, 12, Blocks.MAGENTA_STAINED_GLASS);
        buildCyberBrutalistTower(world,  42, y,  16, 14, 28, 12, Blocks.CYAN_STAINED_GLASS);

        // Furnished Кибер-Кафе «Неон-Шай 2099» (18, y, 8)
        buildModernCafe(world, 18, y, 8, "§d§l⚡ КИБЕР-КАФЕ «НЕОН-ШАЙ 2099» ⚡", Blocks.POLISHED_BLACKSTONE, Blocks.CYAN_CONCRETE);
        buildEraShop(world, -16, y, 16, 17, "КИБЕР-МАРКЕТ 2099");

        // =====================================================================
        // COLOSSAL 58-BLOCK-TALL ARASAKA-STYLE MEGA-TOWER (x = -24..24, z = 28..74!)
        // =====================================================================
        fill(world, -26, y - 1, 28, 26, y - 1, 74, Blocks.POLISHED_BLACKSTONE);
        for (int h = 0; h <= 58; h++) {
            int inset = (h >= 50) ? (h - 49) / 2 : 0;
            int x1 = -24 + inset, x2 = 24 - inset;
            int z1 = 28 + inset,  z2 = 74 - inset;
            Block hull = (h % 8 == 0) ? Blocks.GRAY_CONCRETE : Blocks.DEEPSLATE_TILES;
            for (int x = x1; x <= x2; x++) { set(world, x, y + h, z1, hull); set(world, x, y + h, z2, hull); }
            for (int z = z1; z <= z2; z++) { set(world, x1, y + h, z, hull); set(world, x2, y + h, z, hull); }
        }
        // 6 Massive Sloped Brutalist Base Buttresses across the front facade!
        for (int bx : new int[]{-20, -13, -7, 7, 13, 20}) {
            for (int h = 0; h <= 20; h++) {
                int out = (h < 12) ? 4 : (h < 17 ? 2 : 1);
                fill(world, bx - 1, y + h, 28 - out, bx + 1, y + h, 27, Blocks.POLISHED_BLACKSTONE);
            }
        }
        // Towering central vertical glowing slit
        for (int h = 10; h <= 34; h++) {
            set(world, 0, y + h, 27, Blocks.CYAN_STAINED_GLASS);
            set(world, 0, y + h, 28, Blocks.SEA_LANTERN);
        }
        // Giant Glowing White Circular Corporate Emblem high up at y + 46!
        for (int dx = -4; dx <= 4; dx++) for (int dy = -4; dy <= 4; dy++) {
            int d2 = dx*dx + dy*dy;
            if (d2 >= 12 && d2 <= 18) set(world, dx, y + 46 + dy, 27, Blocks.SEA_LANTERN);
        }
        for (int dy = -2; dy <= 2; dy++) set(world, 0, y + 46 + dy, 27, Blocks.WHITE_CONCRETE);
        set(world, -2, y + 47, 27, Blocks.WHITE_CONCRETE); set(world, 2, y + 47, 27, Blocks.WHITE_CONCRETE);

        // TWO TOWERING VERTICAL NEON HOLOGRAPHIC BILLBOARDS flanking the Arasaka Tower!
        for (int h = 16; h <= 56; h++) {
            Block pRight = (h < 26) ? Blocks.WHITE_STAINED_GLASS : (h < 36 ? Blocks.RED_STAINED_GLASS : (h < 46 ? Blocks.CYAN_STAINED_GLASS : Blocks.MAGENTA_STAINED_GLASS));
            Block pLeft  = (h < 28) ? Blocks.CYAN_STAINED_GLASS  : (h < 42 ? Blocks.MAGENTA_STAINED_GLASS : Blocks.YELLOW_STAINED_GLASS);
            fill(world, 25, y + h, 28, 29, y + h, 28, pRight);
            fill(world, -29, y + h, 28, -25, y + h, 28, pLeft);
            if (h % 5 == 0) { set(world, 26, y + h, 29, Blocks.SEA_LANTERN); set(world, -26, y + h, 29, Blocks.SEA_LANTERN); }
        }

        // GIANT GLOWING CYAN HOLOGRAPHIC KOI FISH FLOATING IN FRONT OF THE TOWER (12, y+8, 22)!
        buildHolographicKoi(world, 12, y + 8, 22);
        // Physical Barista Quest Scan Pad right under the Koi Fish (12, y, 22)!
        fill(world, 11, y - 1, 21, 13, y - 1, 23, Blocks.SEA_LANTERN);
        spawnLabel(world, 12.5, y + 2.5, 22.5, "§b✦ СКАН ГОЛОГРАММЫ КАРПА (Квест «Неон-Шай») ✦");

        // Physical Hacker Quest Corporate Security Terminal (-10, y, 24)!
        set(world, -10, y, 24, Blocks.POLISHED_BLACKSTONE);
        set(world, -10, y + 1, 24, Blocks.CYAN_STAINED_GLASS);
        set(world, -10, y + 2, 24, Blocks.SEA_LANTERN);
        spawnLabel(world, -9.5, y + 3.4, 24.5, "§d✦ ТЕРМИНАЛ БАШНИ (Квест Хакера) ✦");

        // Interior battle hall lighting + grand open portal (z = 28, x = -6..6, h = 0..9)
        fill(world, -22, y + 26, 30, 22, y + 26, 72, Blocks.BLACK_CONCRETE);
        fill(world, -16, y + 26, 34, 16, y + 26, 68, Blocks.SEA_LANTERN);
        fill(world, -6, y, 27, 6, y + 9, 28, Blocks.AIR);
        for (int h = 0; h <= 9; h++) {
            set(world, -7, y + h, 26, Blocks.CYAN_CONCRETE);
            set(world,  7, y + h, 26, Blocks.MAGENTA_CONCRETE);
        }
        fill(world, -7, y + 10, 26, 7, y + 10, 26, Blocks.SEA_LANTERN);
        spawnLabel(world, 0.5, y + 12.5, 25.5, "§d§l⚡ БАШНЯ КОРПОРАЦИИ КИБЕР-ПСОВ • ШАНХАЙ 2099 ⚡");

        // 8 SLEEK FLYING CYBERPUNK SPINNERS cruising through the neon sky canyon!
        buildSleekHoverCar(world, -5,  y + 7,  -52, Blocks.BLACK_CONCRETE, Blocks.POLISHED_BLACKSTONE_STAIRS, Blocks.CYAN_CONCRETE,    Blocks.SEA_LANTERN, true);
        buildSleekHoverCar(world,  5,  y + 10, -46, Blocks.GRAY_CONCRETE,  Blocks.POLISHED_BLACKSTONE_STAIRS, Blocks.MAGENTA_CONCRETE, Blocks.SEA_LANTERN, false);
        buildSleekHoverCar(world, -5,  y + 8,  -24, Blocks.BLACK_CONCRETE, Blocks.POLISHED_BLACKSTONE_STAIRS, Blocks.CYAN_CONCRETE,    Blocks.SEA_LANTERN, true);
        buildSleekHoverCar(world,  5,  y + 12, -18, Blocks.GRAY_CONCRETE,  Blocks.POLISHED_BLACKSTONE_STAIRS, Blocks.MAGENTA_CONCRETE, Blocks.SEA_LANTERN, false);
        buildSleekHoverCar(world, -6,  y + 17,   2, Blocks.BLACK_CONCRETE, Blocks.POLISHED_BLACKSTONE_STAIRS, Blocks.CYAN_CONCRETE,    Blocks.SEA_LANTERN, true);
        buildSleekHoverCar(world,  6,  y + 18,  10, Blocks.GRAY_CONCRETE,  Blocks.POLISHED_BLACKSTONE_STAIRS, Blocks.MAGENTA_CONCRETE, Blocks.SEA_LANTERN, false);
        buildSleekHoverCar(world, -28, y + 15, -10, Blocks.BLACK_CONCRETE, Blocks.POLISHED_BLACKSTONE_STAIRS, Blocks.CYAN_CONCRETE,    Blocks.SEA_LANTERN, true);
        buildSleekHoverCar(world,  28, y + 16, -38, Blocks.GRAY_CONCRETE,  Blocks.POLISHED_BLACKSTONE_STAIRS, Blocks.MAGENTA_CONCRETE, Blocks.SEA_LANTERN, false);

        // Futuristic Cyber Bio-Dome & Neon Holo-Altar
        buildCyberBioDomePen(world, 34, y, 4, EntityType.CAT, EntityType.CAT, EntityType.WOLF);
        int rx = -16, rz = 8;
        fill(world, rx - 2, y, rz - 2, rx + 2, y, rz + 2, Blocks.POLISHED_BLACKSTONE);
        set(world, rx, y + 1, rz, Blocks.BEACON);
        set(world, rx - 2, y + 1, rz - 2, Blocks.CYAN_STAINED_GLASS); set(world, rx + 2, y + 1, rz + 2, Blocks.MAGENTA_STAINED_GLASS);
        spawnLabel(world, rx + 0.5, y + 4.0, rz + 0.5, "§b§l⚡ ГОЛО-АЛТАРЬ • КИБЕР-ШАМАНСКИЙ ВЗЛОМ ⚡");

        placeSingleRelicChest(world, new BlockPos(-30, y, -16), ModItems.CYBER_CORE, ModItems.SAYANSKY_ENERGY);

        spawnStoryNpc(world, 4.0,   y, 20.0, 20, "shanghai_commander", "§c§lКомандир Штурма 2099 §7[ПКМ: Плазма и Штурм]");
        spawnStoryNpc(world, -11.5, y, 8.0,  20, "shanghai_hacker",    "§d§lХакер «Сайбер-Кызыл» §7[ПКМ: Взлом и Ритуал]");
        spawnStoryNpc(world, 12.5,  y, 8.0,  21, "shanghai_barista",   "§b§lКибер-Бариста «Неон-Шай» §7[ПКМ: Сет и Квесты]");
        spawnStoryNpc(world, -10.5, y, -2.5, 33, "civ_positive_musician", "§b♫ Синтвейв-Диджей 2099 (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, 10.5, y, -18.5, 34, "civ_positive_scholar", "§a✦ Добрый Кибер-Доктор (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, -10.5, y, 16.5, 36, "civ_negative_17", "§4☠ Кибер-Бандит Шанхая (Негативный!) §7[ПКМ]");
        spawnEraCitizens(world, y, 22, "ambient_shanghai", new double[][]{
                {-10,-52},{10,-52},{-10,-28},{10,-28},{-10,-4},{10,-4},{-26,-16},{26,-16},{-10,16},{10,16}
        }, "§bЖитель Шанхая-2099");
    }

    // =========================================================================
    // ERA VIII: ГРАНДИОЗНЫЙ ВЫСОКОГОРНЫЙ БУДДИЙСКИЙ МОНАСТЫРЬ И ГИГАНТСКИЙ РАЗЛОМ ГРОМА!
    // =========================================================================
    static void buildThunderRiftEra(ServerWorld world, int y) {
        Random rng = new Random(8008);
        // Massive Obsidian & Amethyst Himalayan/Sayan Peaks framing the entire sanctuary & crater!
        buildTuvanMountains(world, y, 78, 94, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, Blocks.AMETHYST_BLOCK, rng);

        // Vast Sacred Highland Monastery Terrace (-42..42 X, -46..14 Z) + Golden Processional Avenue!
        fill(world, -42, y - 1, -46, 42, y - 1, 14, Blocks.POLISHED_BLACKSTONE);
        fill(world, -7,  y - 1, -38, 7,  y - 1, 68, Blocks.GOLD_BLOCK);
        fill(world, -36, y - 1, -24, 36, y - 1, -18, Blocks.GOLD_BLOCK);

        // GRAND CENTRAL BUDDHIST TEMPLE (Хүрээ) at (0, y, -32) — 21x15 with 3-tiered Golden Pagoda Roof!
        fill(world, -10, y, -39, 10, y + 6, -25, Blocks.RED_CONCRETE);
        fill(world, -9,  y, -38,  9, y + 5, -26, Blocks.AIR);
        fill(world, -4,  y, -25,  4, y + 4, -25, Blocks.AIR); // Grand front temple archway
        // 3-Tiered Pagoda Roof
        fill(world, -12, y + 7,  -41, 12, y + 7,  -23, Blocks.GOLD_BLOCK);
        fill(world, -9,  y + 8,  -38,  9, y + 10, -26, Blocks.RED_CONCRETE);
        fill(world, -10, y + 11, -39, 10, y + 11, -25, Blocks.GOLD_BLOCK);
        fill(world, -5,  y + 12, -35,  5, y + 13, -29, Blocks.RED_CONCRETE);
        fill(world, -6,  y + 14, -36,  6, y + 14, -28, Blocks.GOLD_BLOCK);
        set(world, 0, y + 15, -32, Blocks.SEA_LANTERN);
        // Real Ringing Temple Bell inside the Grand Temple (0, y + 1, -26)!
        set(world, -1, y, -26, Blocks.GOLD_BLOCK); set(world, 1, y, -26, Blocks.GOLD_BLOCK);
        set(world, -1, y + 1, -26, Blocks.GOLD_BLOCK); set(world, 1, y + 1, -26, Blocks.GOLD_BLOCK);
        fill(world, -1, y + 2, -26, 1, y + 2, -26, Blocks.GOLD_BLOCK);
        set(world, 0, y + 1, -26, Blocks.BELL);
        spawnLabel(world, 0.5, y + 3.4, -25.5, "§6✦ ХРАМОВЫЙ КОЛОКОЛ (Ударьте ПКМ для квеста!) ✦");

        // TWO FLANKING MONASTERY HALLS (West & East Pavilions at -28, -22 and +28, -22)!
        for (int mx : new int[]{-28, 28}) {
            fill(world, mx - 6, y, -27, mx + 6, y + 5, -17, Blocks.RED_CONCRETE);
            fill(world, mx - 5, y, -26, mx + 5, y + 4, -18, Blocks.AIR);
            fill(world, mx - 2, y, -17, mx + 2, y + 3, -17, Blocks.AIR);
            fill(world, mx - 7, y + 6, -28, mx + 7, y + 6, -16, Blocks.GOLD_BLOCK);
            fill(world, mx - 4, y + 7, -25, mx + 4, y + 7, -19, Blocks.RED_CONCRETE);
            set(world, mx, y + 8, -22, Blocks.SEA_LANTERN);
        }

        // Golden Prayer-Wheel Colonnade flanking the Processional Avenue!
        for (int z = -14; z <= 10; z += 6) {
            for (int px : new int[]{-10, 10}) {
                set(world, px, y, z, Blocks.GOLD_BLOCK);
                set(world, px, y + 1, z, Blocks.RED_CONCRETE);
                set(world, px, y + 2, z, Blocks.GOLD_BLOCK);
                set(world, px, y + 3, z, Blocks.LANTERN);
            }
        }

        // GIANT GOLDEN STUPA COURTYARD on the West Terrace (-24, y, -6) + 4 Corner Stupas!
        int rx = -24, rz = -6;
        fill(world, rx - 4, y, rz - 4, rx + 4, y, rz + 4, Blocks.GOLD_BLOCK);
        fill(world, rx - 3, y + 1, rz - 3, rx + 3, y + 2, rz + 3, Blocks.QUARTZ_BLOCK);
        fill(world, rx - 2, y + 3, rz - 2, rx + 2, y + 4, rz + 2, Blocks.GOLD_BLOCK);
        fill(world, rx - 1, y + 5, rz - 1, rx + 1, y + 6, rz + 1, Blocks.QUARTZ_BLOCK);
        set(world, rx, y + 7, rz, Blocks.GOLD_BLOCK);
        set(world, rx, y + 8, rz, Blocks.END_ROD);
        spawnLabel(world, rx + 0.5, y + 9.6, rz + 0.5, "§6§l☸ ЗОЛОТАЯ СТУПА • МОЛИТВА И НЕБЕСНАЯ МАНДАЛА ☸");
        buildEraShop(world, 14, y, 6, 20, "ЛАВКА ВЫСОКОГОРНОЙ ОБИТЕЛИ");
        for (int[] cs : new int[][]{{-32,-12},{-16,-12},{-32,0},{-16,0}}) {
            set(world, cs[0], y, cs[1], Blocks.GOLD_BLOCK);
            set(world, cs[0], y + 1, cs[1], Blocks.QUARTZ_BLOCK);
            set(world, cs[0], y + 2, cs[1], Blocks.END_ROD);
        }

        // Expanded Highland Yak & Goat Sanctuary on the East Terrace (24, y, -6)!
        buildHighlandYakPen(world, 24, y, -6, EntityType.GOAT, EntityType.COW, EntityType.GOAT, EntityType.COW);

        // COLOSSAL THUNDER RIFT BATTLE CRATER (radius 36, centered at x=0, z=50 -> 72 blocks wide!)
        for (int dx = -36; dx <= 36; dx++) for (int dz = -36; dz <= 36; dz++) {
            int d2 = dx*dx + dz*dz;
            if (d2 <= 36 * 36) {
                Block b = (d2 > 31 * 31) ? Blocks.CRYING_OBSIDIAN
                        : (((dx + dz) % 9 == 0) ? Blocks.AMETHYST_BLOCK : Blocks.POLISHED_BLACKSTONE);
                set(world, dx, y - 1, 50 + dz, b);
            }
        }
        // 10 Towering 18-block Rift Lightning Spires around the colossal crater!
        for (int i = 0; i < 10; i++) {
            double ang = Math.PI * 2.0 * i / 10.0;
            int px = (int) Math.round(Math.cos(ang) * 34);
            int pz = 50 + (int) Math.round(Math.sin(ang) * 34);
            for (int h = 0; h < 17; h++) {
                set(world, px, y + h, pz, (h % 3 == 0) ? Blocks.CRYING_OBSIDIAN : Blocks.OBSIDIAN);
                if (h < 6) { set(world, px + 1, y + h, pz, Blocks.OBSIDIAN); set(world, px, y + h, pz + 1, Blocks.OBSIDIAN); }
            }
            set(world, px, y + 17, pz, Blocks.END_ROD);
        }
        spawnLabel(world, 0.5, y + 12.0, 50.5, "§4§l⚡ ГИГАНТСКИЙ РАЗЛОМ ГРОМА — БИТВА БОГОВ И УНИЧТОЖИТЕЛЯ ⚡");

        placeSingleRelicChest(world, new BlockPos(0, y, -34), ModItems.THUNDER_SHARD, ModItems.SAYANSKY_ENERGY);

        spawnStoryNpc(world, 4.5,   y, 11.5, 5,  "rift_commander", "§c§lСтраж Обители §7[ПКМ: Финальная Битва]");
        spawnStoryNpc(world, -16.5, y, -4.5, 23, "supreme_lama",   "§6§lВерховный Лама Тывы §7[ПКМ: Призвать Богов!]");
        spawnStoryNpc(world, -8.5, y, -14.5, 33, "civ_positive_musician", "§b♫ Монах-Хранитель Мантр (Позитивный) §7[ПКМ]");
        spawnStoryNpc(world, 10.5, y, -12.5, 37, "civ_negative_20", "§4☠ Фанатик Разлома Грома (Негативный!) §7[ПКМ]");
        spawnEraCitizens(world, y, 23, "ambient_monk", new double[][]{
                {-6,-22},{6,-22},{-22,-18},{22,-18},{-14,2},{14,2},{-8,-10},{8,-10}
        }, "§6Монах обители");
    }

    // =========================================================================
    // NEW ARCHITECTURAL BUILDERS: KHRUSHCHYOVKA, NEO-IMPERIAL SKYSCRAPER,
    // ARASAKA BRUTALIST TOWER, HOLOGRAPHIC KOI & SLEEK LOW-PROFILE VEHICLES!
    // =========================================================================

    /**
     * Authentic 5-Story Russian/Tuvan Khrushchyovka modeled directly from the reference photo:
     * - Terracotta/red-brick end wall with crisp white panel seam grid
     * - Warm yellow/ochre main street facade with white panel seam lines
     * - Protruding green-painted glazed balconies on floors 2..5
     * - Entrance porch («подъезд») with dark canopy & warm lamp
     */
    static void buildKhrushchyovka(ServerWorld w, int cx, int y, int cz, boolean faceEast,
                                           Block facadeWall, Block endWall) {
        int rx = 5, rz = 9; // 11 wide x 19 long x 16 tall (5 stories!)
        int height = 16;
        // Solid outer shell (empty inside so zero lag!)
        fill(w, cx - rx, y, cz - rz, cx + rx, y + height, cz + rz, facadeWall);
        fill(w, cx - rx + 1, y, cz - rz + 1, cx + rx - 1, y + height - 1, cz + rz - 1, Blocks.AIR);

        // Brick-red/terracotta end walls (North & South ends) with WHITE PANEL SEAMS!
        for (int h = 0; h < height; h++) {
            for (int x = cx - rx; x <= cx + rx; x++) {
                boolean seam = (h % 3 == 0) || (x == cx - rx) || (x == cx + rx) || (x == cx);
                Block b = seam ? Blocks.WHITE_CONCRETE : endWall;
                set(w, x, y + h, cz - rz, b);
                set(w, x, y + h, cz + rz, b);
            }
        }
        // Windows on the red-brick end walls
        for (int floor = 0; floor < 5; floor++) {
            int wy = y + 1 + floor * 3;
            for (int wx : new int[]{cx - 3, cx - 2, cx + 2, cx + 3}) {
                set(w, wx, wy, cz - rz, Blocks.GLASS_PANE);
                set(w, wx, wy + 1, cz - rz, Blocks.GLASS_PANE);
                set(w, wx, wy, cz + rz, Blocks.GLASS_PANE);
                set(w, wx, wy + 1, cz + rz, Blocks.GLASS_PANE);
            }
        }

        // Main long facades (East & West) with white panel seam lines & windows
        int streetX = faceEast ? (cx + rx) : (cx - rx);
        int balcOutX = faceEast ? (cx + rx + 1) : (cx - rx - 1);
        for (int h = 0; h < height; h++) {
            for (int z = cz - rz; z <= cz + rz; z++) {
                boolean seam = (h % 3 == 0) || ((z - cz) % 4 == 0);
                if (seam) {
                    set(w, cx - rx, y + h, z, Blocks.WHITE_CONCRETE);
                    set(w, cx + rx, y + h, z, Blocks.WHITE_CONCRETE);
                }
            }
        }
        for (int floor = 0; floor < 5; floor++) {
            int wy = y + 1 + floor * 3;
            for (int z = cz - rz + 2; z <= cz + rz - 2; z += 4) {
                set(w, cx - rx, wy, z, Blocks.GLASS_PANE); set(w, cx - rx, wy + 1, z, Blocks.GLASS_PANE);
                set(w, cx + rx, wy, z, Blocks.GLASS_PANE); set(w, cx + rx, wy + 1, z, Blocks.GLASS_PANE);
                set(w, cx - rx, wy, z + 1, Blocks.GLASS_PANE); set(w, cx - rx, wy + 1, z + 1, Blocks.GLASS_PANE);
                set(w, cx + rx, wy, z + 1, Blocks.GLASS_PANE); set(w, cx + rx, wy + 1, z + 1, Blocks.GLASS_PANE);
            }
        }

        // Iconic PROTRUDING GREEN GLAZED BALCONIES (Floors 2..5, just like the photo!)
        for (int floor = 1; floor < 5; floor++) {
            int by = y + floor * 3;
            for (int bz : new int[]{cz - 6, cz + 4}) {
                // Green metal lower panel + glazed glass upper window!
                fill(w, balcOutX, by,     bz, balcOutX, by,     bz + 3, Blocks.GREEN_CONCRETE);
                fill(w, balcOutX, by + 1, bz, balcOutX, by + 1, bz + 3, Blocks.GLASS_PANE);
                fill(w, balcOutX, by + 2, bz, balcOutX, by + 2, bz + 3, Blocks.DARK_OAK_SLAB);
                set(w, balcOutX, by + 1, bz, Blocks.SPRUCE_PLANKS); // Wooden balcony side accent!
            }
        }

        for (int floor = 1; floor < 5; floor++) {
            fill(w, cx - rx + 1, y + floor * 3, cz - rz + 1, cx + rx - 1, y + floor * 3, cz + rz - 1, Blocks.OAK_PLANKS);
            set(w, cx, y + floor * 3 + 2, cz, Blocks.LANTERN);
        }
        fill(w, cx - rx + 1, y - 1, cz - rz + 1, cx + rx - 1, y - 1, cz + rz - 1, Blocks.POLISHED_ANDESITE);
        fill(w, cx - 1, y, cz - 1, cx + 1, y + 2, cz + 1, Blocks.STONE_BRICKS);
        set(w, cx, y, cz - 4, Blocks.OAK_STAIRS); set(w, cx, y, cz + 4, Blocks.OAK_STAIRS);
        set(w, cx - 2, y, cz - 6, Blocks.BARREL); set(w, cx + 2, y, cz - 6, Blocks.BOOKSHELF);
        set(w, cx, y + 2, cz - 4, Blocks.LANTERN); set(w, cx, y + 2, cz + 4, Blocks.LANTERN);
        fill(w, streetX, y, cz - 1, streetX, y + 1, cz, Blocks.AIR);
        fill(w, balcOutX, y + 2, cz - 1, balcOutX, y + 2, cz + 1, Blocks.STONE_BRICK_SLAB);
        set(w, balcOutX, y + 1, cz + 1, Blocks.LANTERN);

        // Flat tar roof with white parapet edge
        fill(w, cx - rx, y + height, cz - rz, cx + rx, y + height, cz + rz, Blocks.GRAY_CONCRETE);
        for (int x = cx - rx; x <= cx + rx; x++) {
            set(w, x, y + height, cz - rz, Blocks.WHITE_CONCRETE);
            set(w, x, y + height, cz + rz, Blocks.WHITE_CONCRETE);
        }
        for (int z = cz - rz; z <= cz + rz; z++) {
            set(w, cx - rx, y + height, z, Blocks.WHITE_CONCRETE);
            set(w, cx + rx, y + height, z, Blocks.WHITE_CONCRETE);
        }
    }

    static void buildModernCityBlock(ServerWorld w, int cx, int y, int cz, int width, int height, int depth, Block wall, Block trim) {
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
    }

    /**
     * Monumental Neo-Imperial Metropolis Skyscraper / Ministry for Era VI (Dog Empire):
     * Tiered Art-Deco white marble & gilded granite facade, grand columns, arched windows & golden spire!
     */
    static void buildImperialSkyscraper(ServerWorld w, int cx, int y, int cz,
                                                int width, int height, int depth,
                                                Block marble, Block gold, Block accent) {
        int rx = width / 2, rz = depth / 2;
        int tier1H = (int) (height * 0.55);
        int tier2H = (int) (height * 0.85);
        // Base Tier 1 (Grand colonnade podium)
        fill(w, cx - rx, y, cz - rz, cx + rx, y + tier1H, cz + rz, marble);
        fill(w, cx - rx + 1, y, cz - rz + 1, cx + rx - 1, y + tier1H - 1, cz + rz - 1, Blocks.AIR);
        for (int fl = 5; fl < tier1H - 1; fl += 5) fill(w, cx - rx + 1, y + fl, cz - rz + 1, cx + rx - 1, y + fl, cz + rz - 1, Blocks.QUARTZ_BLOCK);
        fill(w, cx - rx + 1, y - 1, cz - rz + 1, cx + rx - 1, y - 1, cz + rz - 1, Blocks.POLISHED_DIORITE);
        fill(w, cx - 2, y, cz - 2, cx + 2, y, cz + 2, Blocks.RED_CARPET); set(w, cx, y + 4, cz, Blocks.SEA_LANTERN);
        fill(w, cx - 1, y, cz + rz, cx + 1, y + 2, cz + rz, Blocks.AIR);
        // Gold cornice band + tall grand windows
        for (int x = cx - rx; x <= cx + rx; x++) {
            set(w, x, y + tier1H, cz - rz, gold); set(w, x, y + tier1H, cz + rz, gold);
            set(w, x, y + 4, cz - rz, gold);      set(w, x, y + 4, cz + rz, gold);
        }
        for (int z = cz - rz; z <= cz + rz; z++) {
            set(w, cx - rx, y + tier1H, z, gold); set(w, cx + rx, y + tier1H, z, gold);
            set(w, cx - rx, y + 4, z, gold);      set(w, cx + rx, y + 4, z, gold);
        }
        for (int h = 1; h < tier1H; h++) {
            if (h == 4) continue;
            for (int x = cx - rx + 2; x <= cx + rx - 2; x += 3) {
                set(w, x, y + h, cz - rz, Blocks.YELLOW_STAINED_GLASS);
                set(w, x, y + h, cz + rz, Blocks.YELLOW_STAINED_GLASS);
            }
            for (int z = cz - rz + 2; z <= cz + rz - 2; z += 3) {
                set(w, cx - rx, y + h, z, Blocks.YELLOW_STAINED_GLASS);
                set(w, cx + rx, y + h, z, Blocks.YELLOW_STAINED_GLASS);
            }
        }
        // Tier 2 (Setback monumental tower)
        int rx2 = Math.max(3, rx - 2), rz2 = Math.max(3, rz - 2);
        fill(w, cx - rx2, y + tier1H, cz - rz2, cx + rx2, y + tier2H, cz + rz2, accent);
        fill(w, cx - rx2 + 1, y + tier1H, cz - rz2 + 1, cx + rx2 - 1, y + tier2H - 1, cz + rz2 - 1, Blocks.AIR);
        for (int h = tier1H + 1; h < tier2H; h += 2) {
            set(w, cx - rx2, y + h, cz, gold); set(w, cx + rx2, y + h, cz, gold);
            set(w, cx, y + h, cz - rz2, gold); set(w, cx, y + h, cz + rz2, gold);
        }
        // Gilded Art-Deco Crown & Spire!
        fill(w, cx - 2, y + tier2H, cz - 2, cx + 2, y + tier2H + 1, cz + 2, gold);
        for (int h = tier2H + 2; h <= height + 3; h++) set(w, cx, y + h, cz, h == height + 3 ? Blocks.SEA_LANTERN : gold);
    }

    /**
     * Arasaka-Inspired Dark Brutalist Cyber Skyscraper for Shanghai 2099 street blocks!
     */
    static void buildCyberBrutalistTower(ServerWorld w, int cx, int y, int cz,
                                                 int width, int height, int depth, Block neonGlass) {
        int rx = width / 2, rz = depth / 2;
        fill(w, cx - rx, y, cz - rz, cx + rx, y + height, cz + rz, Blocks.DEEPSLATE_TILES);
        fill(w, cx - rx + 1, y, cz - rz + 1, cx + rx - 1, y + height - 1, cz + rz - 1, Blocks.AIR);
        // Heavy dark vertical ribs at corners
        for (int h = 0; h <= height + 2; h++) {
            set(w, cx - rx, y + h, cz - rz, Blocks.POLISHED_BLACKSTONE);
            set(w, cx + rx, y + h, cz - rz, Blocks.POLISHED_BLACKSTONE);
            set(w, cx - rx, y + h, cz + rz, Blocks.POLISHED_BLACKSTONE);
            set(w, cx + rx, y + h, cz + rz, Blocks.POLISHED_BLACKSTONE);
        }
        // Vertical glowing neon strips & horizontal floor ledges
        for (int h = 3; h < height - 1; h++) {
            if (h % 6 == 0) {
                for (int x = cx - rx; x <= cx + rx; x++) { set(w, x, y + h, cz - rz, Blocks.GRAY_CONCRETE); set(w, x, y + h, cz + rz, Blocks.GRAY_CONCRETE); }
                for (int z = cz - rz; z <= cz + rz; z++) { set(w, cx - rx, y + h, z, Blocks.GRAY_CONCRETE); set(w, cx + rx, y + h, z, Blocks.GRAY_CONCRETE); }
            }
            set(w, cx, y + h, cz - rz, neonGlass);
            set(w, cx, y + h, cz + rz, neonGlass);
            set(w, cx - rx, y + h, cz, neonGlass);
            set(w, cx + rx, y + h, cz, neonGlass);
        }
        set(w, cx, y + height + 1, cz, Blocks.SEA_LANTERN);
    }

    /**
     * Giant Glowing Cyan Holographic Koi Fish (straight from the Arasaka Tower reference image!)
     */
    static void buildHolographicKoi(ServerWorld w, int cx, int y, int cz) {
        // Sculpted glowing fish body
        fill(w, cx - 3, y,     cz,     cx + 2, y + 2, cz,     Blocks.LIGHT_BLUE_STAINED_GLASS);
        fill(w, cx - 2, y + 1, cz - 1, cx + 1, y + 1, cz + 1, Blocks.CYAN_STAINED_GLASS);
        set(w, cx, y + 1, cz, Blocks.SEA_LANTERN); // Glowing core!
        set(w, cx + 2, y + 1, cz, Blocks.SEA_LANTERN); // Eye glow!
        // Sweeping dorsal fin & flowing holographic tail fins
        set(w, cx - 1, y + 3, cz, Blocks.LIGHT_BLUE_STAINED_GLASS);
        set(w, cx,     y + 3, cz, Blocks.CYAN_STAINED_GLASS);
        set(w, cx - 4, y + 1, cz, Blocks.LIGHT_BLUE_STAINED_GLASS);
        set(w, cx - 5, y + 2, cz, Blocks.CYAN_STAINED_GLASS);
        set(w, cx - 5, y,     cz, Blocks.CYAN_STAINED_GLASS);
        set(w, cx - 6, y + 3, cz, Blocks.END_ROD);
        set(w, cx - 6, y - 1, cz, Blocks.END_ROD);
    }

    /**
     * Sleek, Low-Profile Modern Street Car (2 blocks tall max, sloped stair hood/windshield, black wool wheels!)
     */
    static void buildSleekStreetCar(ServerWorld w, int cx, int y, int cz,
                                            Block body, Block stairs, Block slab, boolean facingNorth) {
        // 4 dark wheels
        set(w, cx - 1, y, cz - 1, Blocks.BLACK_WOOL); set(w, cx + 1, y, cz - 1, Blocks.BLACK_WOOL);
        set(w, cx - 1, y, cz + 1, Blocks.BLACK_WOOL); set(w, cx + 1, y, cz + 1, Blocks.BLACK_WOOL);
        // Low chassis spine & front/rear bumpers
        set(w, cx, y, cz - 1, body); set(w, cx, y, cz, body); set(w, cx, y, cz + 1, body);
        set(w, cx - 1, y, cz, slab); set(w, cx + 1, y, cz, slab);
        // Sloped hood & trunk using smooth stairs + sleek tinted cabin roof!
        Direction frontDir = facingNorth ? Direction.SOUTH : Direction.NORTH;
        Direction rearDir  = facingNorth ? Direction.NORTH : Direction.SOUTH;
        BlockState hoodStair = stairs.getDefaultState().with(StairsBlock.FACING, frontDir);
        BlockState rearStair = stairs.getDefaultState().with(StairsBlock.FACING, rearDir);
        int hoodZ = facingNorth ? cz - 2 : cz + 2;
        int rearZ = facingNorth ? cz + 2 : cz - 2;
        w.setBlockState(new BlockPos(cx, y, hoodZ), hoodStair, 2);
        w.setBlockState(new BlockPos(cx, y, rearZ), rearStair, 2);
        // Low glass windshield & roof slab
        fill(w, cx - 1, y + 1, cz - 1, cx + 1, y + 1, cz + 1, Blocks.BLACK_STAINED_GLASS);
        set(w, cx, y + 1, cz, slab);
        set(w, cx - 1, y, hoodZ, Blocks.GLOWSTONE);    // Headlights
        set(w, cx + 1, y, rearZ, Blocks.REDSTONE_BLOCK); // Taillight
    }

    /**
     * Sleek Low-Profile Aerodynamic Flying Car / Spinner for Eras VI & VII!
     */

    static void buildCityBus(ServerWorld w, int cx, int y, int cz) {
        // Sleek Kyzyl City Bus (3 wide x 7 long x 3 tall) parked at the bus stop!
        for (int dz : new int[]{-2, 2}) {
            set(w, cx - 1, y, cz + dz, Blocks.BLACK_WOOL);
            set(w, cx + 1, y, cz + dz, Blocks.BLACK_WOOL);
        }
        fill(w, cx - 1, y, cz - 3, cx + 1, y, cz + 3, Blocks.WHITE_CONCRETE);
        for (int dz : new int[]{-2, 2}) {
            set(w, cx - 1, y, cz + dz, Blocks.BLACK_WOOL);
            set(w, cx + 1, y, cz + dz, Blocks.BLACK_WOOL);
        }
        fill(w, cx - 1, y + 1, cz - 3, cx + 1, y + 1, cz + 3, Blocks.LIGHT_BLUE_STAINED_GLASS);
        set(w, cx - 1, y + 1, cz - 3, Blocks.BLUE_CONCRETE); set(w, cx + 1, y + 1, cz - 3, Blocks.BLUE_CONCRETE);
        fill(w, cx - 1, y + 2, cz - 3, cx + 1, y + 2, cz + 3, Blocks.QUARTZ_SLAB);
        set(w, cx - 1, y, cz - 3, Blocks.GLOWSTONE); set(w, cx + 1, y, cz - 3, Blocks.GLOWSTONE);
        set(w, cx - 1, y, cz + 3, Blocks.REDSTONE_BLOCK); set(w, cx + 1, y, cz + 3, Blocks.REDSTONE_BLOCK);
    }

    static void buildSleekHoverCar(ServerWorld w, int cx, int y, int cz,
                                           Block hull, Block stairs, Block trim, Block thruster, boolean facingNorth) {
        Direction frontDir = facingNorth ? Direction.SOUTH : Direction.NORTH;
        int frontZ = facingNorth ? cz - 2 : cz + 2;
        int rearZ  = facingNorth ? cz + 2 : cz - 2;
        fill(w, cx - 1, y, cz - 1, cx + 1, y, cz + 1, hull);
        w.setBlockState(new BlockPos(cx, y, frontZ), stairs.getDefaultState().with(StairsBlock.FACING, frontDir), 2);
        set(w, cx, y, rearZ, trim);
        set(w, cx - 2, y, cz, thruster);
        set(w, cx + 2, y, cz, thruster);
        // Sleek low tinted glass canopy
        set(w, cx, y + 1, cz, Blocks.CYAN_STAINED_GLASS);
        set(w, cx, y + 1, facingNorth ? cz - 1 : cz + 1, Blocks.BLACK_STAINED_GLASS_PANE);
    }

    // =========================================================================
    // 9 DISTINCT ERA-SPECIFIC ANIMAL PEN ARCHITECTURES!
    // =========================================================================
    static void buildBarnPen(ServerWorld w, int cx, int y, int cz, EntityType<?>... animals) {
        fill(w, cx - 4, y - 1, cz - 4, cx + 4, y - 1, cz + 4, Blocks.GRASS_BLOCK);
        for (int x = cx - 4; x <= cx + 4; x++) { set(w, x, y, cz - 4, Blocks.SPRUCE_FENCE); set(w, x, y, cz + 4, Blocks.SPRUCE_FENCE); }
        for (int z = cz - 4; z <= cz + 4; z++) { set(w, cx - 4, y, z, Blocks.SPRUCE_FENCE); set(w, cx + 4, y, z, Blocks.SPRUCE_FENCE); }
        set(w, cx, y, cz + 4, Blocks.SPRUCE_FENCE_GATE);
        // Half-roofed cozy wooden lean-to shelter with hay & trough!
        for (int h = 0; h < 3; h++) { set(w, cx - 4, y + h, cz - 4, Blocks.SPRUCE_LOG); set(w, cx + 4, y + h, cz - 4, Blocks.SPRUCE_LOG); }
        fill(w, cx - 4, y + 3, cz - 4, cx + 4, y + 3, cz - 2, Blocks.DARK_OAK_SLAB);
        set(w, cx - 3, y, cz - 3, Blocks.HAY_BLOCK); set(w, cx + 3, y, cz - 3, Blocks.CAULDRON);
        set(w, cx, y + 2, cz - 3, Blocks.LANTERN);
        spawnPenAnimals(w, cx, y, cz, animals);
    }

    static void buildCircularCorralPen(ServerWorld w, int cx, int y, int cz, EntityType<?>... animals) {
        // Circular nomadic Scythian corral («Кашаа») with bone-topped steppe totem posts!
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            int d2 = dx*dx + dz*dz;
            if (d2 <= 18) set(w, cx + dx, y - 1, cz + dz, Blocks.GRASS_BLOCK);
            if (d2 >= 13 && d2 <= 18) set(w, cx + dx, y, cz + dz, Blocks.ACACIA_FENCE);
        }
        set(w, cx, y, cz + 4, Blocks.ACACIA_FENCE_GATE);
        for (int[] p : new int[][]{{-3,-3},{3,-3},{-3,3},{3,3}}) {
            set(w, cx + p[0], y, cz + p[1], Blocks.SPRUCE_LOG);
            set(w, cx + p[0], y + 1, cz + p[1], Blocks.BONE_BLOCK);
        }
        set(w, cx, y, cz - 2, Blocks.HAY_BLOCK);
        spawnPenAnimals(w, cx, y, cz, animals);
    }

    static void buildStonePaddockPen(ServerWorld w, int cx, int y, int cz, EntityType<?>... animals) {
        // Mongol/Horde mossy cobblestone paddock + tall Tuvan horse hitching rail («Коновязь»)!
        fill(w, cx - 4, y - 1, cz - 4, cx + 4, y - 1, cz + 4, Blocks.GRASS_BLOCK);
        for (int x = cx - 4; x <= cx + 4; x++) { set(w, x, y, cz - 4, Blocks.MOSSY_COBBLESTONE_WALL); set(w, x, y, cz + 4, Blocks.MOSSY_COBBLESTONE_WALL); }
        for (int z = cz - 4; z <= cz + 4; z++) { set(w, cx - 4, y, z, Blocks.MOSSY_COBBLESTONE_WALL); set(w, cx + 4, y, z, Blocks.MOSSY_COBBLESTONE_WALL); }
        set(w, cx, y, cz + 4, Blocks.OAK_FENCE_GATE);
        // Tall carved hitching posts outside!
        set(w, cx - 3, y + 1, cz + 4, Blocks.SPRUCE_FENCE); set(w, cx - 3, y + 2, cz + 4, Blocks.LIGHT_BLUE_WOOL);
        set(w, cx + 3, y + 1, cz + 4, Blocks.SPRUCE_FENCE); set(w, cx + 3, y + 2, cz + 4, Blocks.YELLOW_WOOL);
        set(w, cx - 2, y, cz - 2, Blocks.HAY_BLOCK); set(w, cx + 2, y, cz - 2, Blocks.CAULDRON);
        spawnPenAnimals(w, cx, y, cz, animals);
    }

    static void buildLogStablePen(ServerWorld w, int cx, int y, int cz, EntityType<?>... animals) {
        // 1914 Roofed Siberian Log Stable («Конюшня») with stall rafters & lanterns!
        fill(w, cx - 4, y - 1, cz - 3, cx + 4, y - 1, cz + 3, Blocks.COARSE_DIRT);
        for (int h = 0; h < 3; h++) {
            set(w, cx - 4, y + h, cz - 3, Blocks.SPRUCE_LOG); set(w, cx + 4, y + h, cz - 3, Blocks.SPRUCE_LOG);
            set(w, cx - 4, y + h, cz + 3, Blocks.SPRUCE_LOG); set(w, cx + 4, y + h, cz + 3, Blocks.SPRUCE_LOG);
        }
        fill(w, cx - 4, y, cz - 3, cx + 4, y + 2, cz - 3, Blocks.SPRUCE_PLANKS);
        for (int x = cx - 4; x <= cx + 4; x++) set(w, x, y, cz + 3, Blocks.SPRUCE_FENCE);
        for (int z = cz - 3; z <= cz + 3; z++) { set(w, cx - 4, y, z, Blocks.SPRUCE_FENCE); set(w, cx + 4, y, z, Blocks.SPRUCE_FENCE); }
        set(w, cx, y, cz + 3, Blocks.SPRUCE_FENCE_GATE);
        fill(w, cx - 5, y + 3, cz - 4, cx + 5, y + 3, cz + 4, Blocks.DARK_OAK_SLAB);
        set(w, cx - 3, y, cz - 2, Blocks.HAY_BLOCK); set(w, cx + 3, y, cz - 2, Blocks.HAY_BLOCK);
        set(w, cx, y + 2, cz, Blocks.LANTERN);
        spawnPenAnimals(w, cx, y, cz, animals);
    }

    static void buildCamoCavalryPen(ServerWorld w, int cx, int y, int cz, EntityType<?>... animals) {
        // 1941 Wartime Sandbag Cavalry Paddock with Green Camouflage Net Roof!
        fill(w, cx - 4, y - 1, cz - 3, cx + 4, y - 1, cz + 3, Blocks.COARSE_DIRT);
        for (int x = cx - 4; x <= cx + 4; x++) { set(w, x, y, cz - 3, Blocks.SANDSTONE); set(w, x, y, cz + 3, Blocks.SANDSTONE); }
        for (int z = cz - 3; z <= cz + 3; z++) { set(w, cx - 4, y, z, Blocks.SANDSTONE); set(w, cx + 4, y, z, Blocks.SANDSTONE); }
        set(w, cx, y, cz + 3, Blocks.OAK_FENCE_GATE);
        for (int h = 1; h <= 3; h++) {
            set(w, cx - 4, y + h, cz - 3, Blocks.DARK_OAK_FENCE); set(w, cx + 4, y + h, cz - 3, Blocks.DARK_OAK_FENCE);
            set(w, cx - 4, y + h, cz + 3, Blocks.DARK_OAK_FENCE); set(w, cx + 4, y + h, cz + 3, Blocks.DARK_OAK_FENCE);
        }
        for (int x = cx - 4; x <= cx + 4; x++) for (int z = cz - 3; z <= cz + 1; z++)
            set(w, x, y + 3, z, ((x + z) % 2 == 0) ? Blocks.GREEN_WOOL : Blocks.BROWN_WOOL);
        set(w, cx - 2, y, cz - 2, Blocks.HAY_BLOCK);
        spawnPenAnimals(w, cx, y, cz, animals);
    }

    static void buildUrbanDogParkPen(ServerWorld w, int cx, int y, int cz, EntityType<?>... animals) {
        // Modern Kyzyl Urban Iron-Fenced Dog-Walking Park with grass, bench & agility ramp!
        fill(w, cx - 4, y - 1, cz - 4, cx + 4, y - 1, cz + 4, Blocks.GRASS_BLOCK);
        for (int x = cx - 4; x <= cx + 4; x++) { set(w, x, y, cz - 4, Blocks.IRON_BARS); set(w, x, y, cz + 4, Blocks.IRON_BARS); }
        for (int z = cz - 4; z <= cz + 4; z++) { set(w, cx - 4, y, z, Blocks.IRON_BARS); set(w, cx + 4, y, z, Blocks.IRON_BARS); }
        set(w, cx - 4, y, cz, Blocks.OAK_FENCE_GATE);
        set(w, cx + 2, y, cz - 2, Blocks.OAK_STAIRS); set(w, cx + 2, y, cz - 1, Blocks.OAK_SLAB); // Agility ramp
        set(w, cx - 2, y, cz + 2, Blocks.SPRUCE_STAIRS); // Park bench
        set(w, cx - 4, y + 1, cz - 4, Blocks.LANTERN); set(w, cx + 4, y + 1, cz + 4, Blocks.LANTERN);
        spawnLabel(w, cx + 0.5, y + 3.2, cz + 0.5, "§a🐾 ПАРК ДЛЯ ВЫГУЛА ПИТОМЦЕВ 🐾");
        spawnPenAnimals(w, cx, y, cz, animals);
    }

    static void buildRoyalMenageriePen(ServerWorld w, int cx, int y, int cz, EntityType<?>... animals) {
        // Neo-Imperial Quartz & Gold Royal Menagerie with pillars & water basin!
        fill(w, cx - 4, y - 1, cz - 4, cx + 4, y - 1, cz + 4, Blocks.GRASS_BLOCK);
        for (int x = cx - 4; x <= cx + 4; x++) { set(w, x, y, cz - 4, Blocks.QUARTZ_SLAB); set(w, x, y, cz + 4, Blocks.QUARTZ_SLAB); }
        for (int z = cz - 4; z <= cz + 4; z++) { set(w, cx - 4, y, z, Blocks.QUARTZ_SLAB); set(w, cx + 4, y, z, Blocks.QUARTZ_SLAB); }
        for (int[] c : new int[][]{{-4,-4},{4,-4},{-4,4},{4,4}}) {
            set(w, cx + c[0], y, cz + c[1], Blocks.GOLD_BLOCK);
            set(w, cx + c[0], y + 1, cz + c[1], Blocks.QUARTZ_PILLAR);
            set(w, cx + c[0], y + 2, cz + c[1], Blocks.SEA_LANTERN);
        }
        set(w, cx, y, cz, Blocks.WATER);
        spawnPenAnimals(w, cx, y, cz, animals);
    }

    static void buildCyberBioDomePen(ServerWorld w, int cx, int y, int cz, EntityType<?>... animals) {
        // Shanghai 2099 Futuristic Cyan-Glass Bio-Dome Pet Sanctuary!
        fill(w, cx - 3, y - 1, cz - 3, cx + 3, y - 1, cz + 3, Blocks.GRASS_BLOCK);
        for (int x = cx - 3; x <= cx + 3; x++) {
            set(w, x, y, cz - 3, Blocks.CYAN_STAINED_GLASS); set(w, x, y + 1, cz - 3, Blocks.CYAN_STAINED_GLASS);
            set(w, x, y, cz + 3, Blocks.CYAN_STAINED_GLASS); set(w, x, y + 1, cz + 3, Blocks.CYAN_STAINED_GLASS);
        }
        for (int z = cz - 3; z <= cz + 3; z++) {
            set(w, cx - 3, y, z, Blocks.CYAN_STAINED_GLASS); set(w, cx - 3, y + 1, z, Blocks.CYAN_STAINED_GLASS);
            set(w, cx + 3, y, z, Blocks.CYAN_STAINED_GLASS); set(w, cx + 3, y + 1, z, Blocks.CYAN_STAINED_GLASS);
        }
        fill(w, cx - 2, y + 2, cz - 2, cx + 2, y + 2, cz + 2, Blocks.LIGHT_BLUE_STAINED_GLASS);
        set(w, cx - 3, y, cz, Blocks.AIR); set(w, cx - 3, y + 1, cz, Blocks.AIR);
        set(w, cx, y + 2, cz, Blocks.SEA_LANTERN);
        spawnLabel(w, cx + 0.5, y + 3.6, cz + 0.5, "§b⚡ БИО-КУПОЛ ПИТОМЦЕВ 2099 ⚡");
        spawnPenAnimals(w, cx, y, cz, animals);
    }

    static void buildHighlandYakPen(ServerWorld w, int cx, int y, int cz, EntityType<?>... animals) {
        fill(w, cx - 4, y - 1, cz - 3, cx + 4, y - 1, cz + 3, Blocks.COARSE_DIRT);
        for (int x = cx - 4; x <= cx + 4; x++) { set(w, x, y, cz - 3, Blocks.BLACKSTONE_WALL); set(w, x, y, cz + 3, Blocks.BLACKSTONE_WALL); }
        for (int z = cz - 3; z <= cz + 3; z++) { set(w, cx - 4, y, z, Blocks.BLACKSTONE_WALL); set(w, cx + 4, y, z, Blocks.BLACKSTONE_WALL); }
        set(w, cx, y, cz + 3, Blocks.CRIMSON_FENCE_GATE);
        set(w, cx - 4, y + 1, cz - 3, Blocks.GOLD_BLOCK); set(w, cx + 4, y + 1, cz - 3, Blocks.GOLD_BLOCK);
        set(w, cx - 3, y, cz - 2, Blocks.HAY_BLOCK);
        spawnPenAnimals(w, cx, y, cz, animals);
    }

    static void spawnPenAnimals(ServerWorld world, int cx, int y, int cz, EntityType<?>... animals) {
        for (int i = 0; i < animals.length; i++) {
            var ent = animals[i].create(world);
            if (ent instanceof MobEntity mob) {
                mob.setPersistent();
                mob.refreshPositionAndAngles(cx - 1.5 + (i % 3) * 1.5, y + 0.1, cz - 0.5 + (i / 3) * 1.5, i * 90f, 0f);
                world.spawnEntity(mob);
            }
        }
    }

    // =========================================================================
    // STANDARD ARCHITECTURE, TREES, RICH FOLIAGE & ERA-STYLED CITIZENS!
    // =========================================================================
    static void buildStreetLamp(ServerWorld w, int x, int y, int z, boolean armEast) {
        for (int h = 0; h <= 5; h++) set(w, x, y + h, z, Blocks.COBBLESTONE_WALL);
        int armX = armEast ? x + 1 : x - 1;
        set(w, armX, y + 5, z, Blocks.IRON_BARS);
        set(w, armX, y + 4, z, Blocks.SEA_LANTERN);
    }

    static void buildCafeCabin(ServerWorld w, int cx, int y, int cz, String label) {
        int rx = 5, rz = 4;
        // Warm checkered wood/brick patio floor
        for (int x = cx - rx; x <= cx + rx; x++) {
            for (int z = cz - rz; z <= cz + rz + 3; z++) {
                boolean pat = ((x + z) & 1) == 0;
                set(w, x, y - 1, z, z > cz + rz ? Blocks.SPRUCE_PLANKS : (pat ? Blocks.OAK_PLANKS : Blocks.STRIPPED_BIRCH_LOG));
            }
        }
        // Timber walls + corner pillars + warm panoramic windows
        for (int h = 0; h <= 3; h++) {
            for (int x = cx - rx; x <= cx + rx; x++) { set(w, x, y + h, cz - rz, Blocks.SPRUCE_PLANKS); set(w, x, y + h, cz + rz, Blocks.OAK_PLANKS); }
            for (int z = cz - rz; z <= cz + rz; z++) { set(w, cx - rx, y + h, z, Blocks.OAK_PLANKS); set(w, cx + rx, y + h, z, Blocks.OAK_PLANKS); }
            set(w, cx - rx, y + h, cz - rz, Blocks.DARK_OAK_LOG); set(w, cx + rx, y + h, cz - rz, Blocks.DARK_OAK_LOG);
            set(w, cx - rx, y + h, cz + rz, Blocks.DARK_OAK_LOG); set(w, cx + rx, y + h, cz + rz, Blocks.DARK_OAK_LOG);
        }
        fill(w, cx - rx + 1, y, cz - rz + 1, cx + rx - 1, y + 3, cz + rz - 1, Blocks.AIR);
        // Gabled warm terracotta & dark-oak roof + smoking brick chimney!
        fill(w, cx - rx - 1, y + 4, cz - rz - 1, cx + rx + 1, y + 4, cz + rz + 1, Blocks.RED_TERRACOTTA);
        fill(w, cx - rx,     y + 5, cz - rz,     cx + rx,     y + 5, cz + rz,     Blocks.DARK_OAK_SLAB);
        fill(w, cx - rx + 1, y + 4, cz - rz + 1, cx - rx + 1, y + 7, cz - rz + 1, Blocks.BRICKS);
        set(w, cx - rx + 1, y + 8, cz - rz + 1, Blocks.CAMPFIRE); // Cozy rising chimney smoke!
        // Wide inviting double doorway & bright windows
        fill(w, cx - 1, y, cz + rz, cx + 1, y + 2, cz + rz, Blocks.AIR);
        for (int wx : new int[]{cx - 3, cx - 2, cx + 2, cx + 3}) {
            set(w, wx, y + 1, cz + rz, Blocks.GLASS_PANE); set(w, wx, y + 2, cz + rz, Blocks.GLASS_PANE);
        }
        // Iconic Red & White Striped Awning over an outdoor patio dining terrace!
        for (int x = cx - rx; x <= cx + rx; x++) {
            set(w, x, y + 3, cz + rz + 1, ((x & 1) == 0) ? Blocks.RED_WOOL : Blocks.WHITE_WOOL);
            set(w, x, y + 2, cz + rz + 2, ((x & 1) == 0) ? Blocks.RED_CARPET : Blocks.WHITE_CARPET);
        }
        set(w, cx - rx, y, cz + rz + 2, Blocks.OAK_FENCE); set(w, cx - rx, y + 1, cz + rz + 2, Blocks.LANTERN);
        set(w, cx + rx, y, cz + rz + 2, Blocks.OAK_FENCE); set(w, cx + rx, y + 1, cz + rz + 2, Blocks.LANTERN);
        // Outdoor patio tables with flower pots!
        set(w, cx - 3, y, cz + rz + 2, Blocks.SPRUCE_FENCE); set(w, cx - 3, y + 1, cz + rz + 2, Blocks.OAK_PRESSURE_PLATE);
        set(w, cx + 3, y, cz + rz + 2, Blocks.SPRUCE_FENCE); set(w, cx + 3, y + 1, cz + rz + 2, Blocks.OAK_PRESSURE_PLATE);
        set(w, cx - 4, y, cz + rz + 1, Blocks.POTTED_POPPY); set(w, cx + 4, y, cz + rz + 1, Blocks.POTTED_DANDELION);
        // Rich Cozy Cafe Interior: Bar counter, barrels, smoker, cauldron, booths & warm chandeliers!
        fill(w, cx - 3, y, cz - 2, cx + 3, y, cz - 2, Blocks.SPRUCE_SLAB);
        set(w, cx - 3, y, cz - 3, Blocks.SMOKER); set(w, cx - 1, y, cz - 3, Blocks.BARREL);
        set(w, cx + 1, y, cz - 3, Blocks.CAULDRON); set(w, cx + 3, y, cz - 3, Blocks.BARREL);
        set(w, cx - 3, y, cz + 1, Blocks.OAK_FENCE); set(w, cx - 3, y + 1, cz + 1, Blocks.OAK_PRESSURE_PLATE);
        set(w, cx + 3, y, cz + 1, Blocks.OAK_FENCE); set(w, cx + 3, y + 1, cz + 1, Blocks.OAK_PRESSURE_PLATE);
        set(w, cx - 2, y, cz + 1, Blocks.SPRUCE_STAIRS); set(w, cx + 2, y, cz + 1, Blocks.SPRUCE_STAIRS);
        set(w, cx - 2, y + 3, cz, Blocks.LANTERN); set(w, cx + 2, y + 3, cz, Blocks.LANTERN);
        spawnLabel(w, cx + 0.5, y + 6.6, cz + 0.5, label);
    }

    static void buildModernCafe(ServerWorld w, int cx, int y, int cz, String label, Block wall, Block trim) {
        int rx = 5, rz = 5;
        // Stylish checkered bistro tile floor + extended street terrace!
        for (int x = cx - rx - 2; x <= cx + rx; x++) {
            for (int z = cz - rz; z <= cz + rz; z++) {
                boolean pat = ((x + z) & 1) == 0;
                set(w, x, y - 1, z, pat ? Blocks.QUARTZ_BLOCK : Blocks.POLISHED_ANDESITE);
            }
        }
        fill(w, cx - rx, y, cz - rz, cx + rx, y + 5, cz + rz, wall);
        fill(w, cx - rx + 1, y, cz - rz + 1, cx + rx - 1, y + 4, cz + rz - 1, Blocks.AIR);
        // Architectural two-tier roof cornice + glowing trim!
        fill(w, cx - rx - 1, y + 5, cz - rz - 1, cx + rx + 1, y + 5, cz + rz + 1, trim);
        fill(w, cx - rx,     y + 6, cz - rz,     cx + rx,     y + 6, cz + rz,     Blocks.SMOOTH_STONE_SLAB);
        // Big panoramic glass storefront + wide glass doors
        fill(w, cx - rx, y + 1, cz - 3, cx - rx, y + 3, cz + 3, Blocks.GLASS);
        fill(w, cx - rx, y, cz - 1, cx - rx, y + 2, cz + 1, Blocks.AIR);
        // Striped Bistro Canopy over outdoor street seating terrace!
        for (int z = cz - 4; z <= cz + 4; z++) {
            set(w, cx - rx - 1, y + 3, z, ((z & 1) == 0) ? trim : Blocks.WHITE_CONCRETE);
            set(w, cx - rx - 2, y + 3, z, ((z & 1) == 0) ? trim : Blocks.WHITE_CONCRETE);
        }
        // Outdoor bistro tables & potted plants!
        set(w, cx - rx - 2, y, cz - 3, Blocks.IRON_BARS); set(w, cx - rx - 2, y + 1, cz - 3, Blocks.WHITE_CARPET);
        set(w, cx - rx - 2, y, cz + 3, Blocks.IRON_BARS); set(w, cx - rx - 2, y + 1, cz + 3, Blocks.WHITE_CARPET);
        set(w, cx - rx - 1, y, cz - 4, Blocks.POTTED_OXEYE_DAISY); set(w, cx - rx - 1, y, cz + 4, Blocks.POTTED_POPPY);
        // Stylish Interior: Bar counter, coffee/tea machines, glowing chandeliers & cozy booths!
        fill(w, cx + 2, y, cz - 3, cx + 2, y, cz + 3, Blocks.SMOOTH_QUARTZ);
        set(w, cx + 3, y, cz - 2, Blocks.SMOKER); set(w, cx + 3, y, cz, Blocks.BREWING_STAND); set(w, cx + 3, y, cz + 2, Blocks.CAULDRON);
        set(w, cx + 3, y + 1, cz - 3, Blocks.BARREL); set(w, cx + 3, y + 1, cz + 3, Blocks.BARREL);
        set(w, cx - 2, y, cz - 3, Blocks.OAK_FENCE); set(w, cx - 2, y + 1, cz - 3, Blocks.OAK_PRESSURE_PLATE);
        set(w, cx - 2, y, cz + 3, Blocks.OAK_FENCE); set(w, cx - 2, y + 1, cz + 3, Blocks.OAK_PRESSURE_PLATE);
        set(w, cx - 1, y + 4, cz - 2, Blocks.SEA_LANTERN); set(w, cx - 1, y + 4, cz + 2, Blocks.SEA_LANTERN);
        set(w, cx + 2, y + 4, cz, Blocks.SEA_LANTERN);
        spawnLabel(w, cx + 0.5, y + 7.4, cz + 0.5, label);
    }

    /**
     * Dedicated Era Shop / Market Pavilion («Магазин Эпохи») where players spend Акша
     * on Beer («Пивасик»), Food, Gear, and Ransom/Sell Prisoners!
     */
    static void buildEraShop(ServerWorld w, int cx, int y, int cz, int eraIndex, String shopTitle) {
        int rx = 4, rz = 3;
        boolean futuristic = (eraIndex >= 17);
        boolean modern = (eraIndex >= 13 && eraIndex < 17);
        Block wall = futuristic ? Blocks.POLISHED_BLACKSTONE : (modern ? Blocks.WHITE_CONCRETE : Blocks.SPRUCE_PLANKS);
        Block accent = futuristic ? Blocks.CYAN_CONCRETE : (eraIndex == 16 ? Blocks.GOLD_BLOCK : (modern ? Blocks.BLUE_CONCRETE : Blocks.YELLOW_WOOL));
        Block pillar = futuristic ? Blocks.CYAN_CONCRETE : (modern ? Blocks.GRAY_CONCRETE : Blocks.DARK_OAK_LOG);

        fill(w, cx - rx, y - 1, cz - rz, cx + rx, y - 1, cz + rz + 2, modern || futuristic ? Blocks.SMOOTH_STONE : Blocks.OAK_PLANKS);
        for (int h = 0; h <= 3; h++) {
            for (int x = cx - rx; x <= cx + rx; x++) set(w, x, y + h, cz - rz, wall);
            for (int z = cz - rz; z <= cz + rz; z++) { set(w, cx - rx, y + h, z, wall); set(w, cx + rx, y + h, z, wall); }
            set(w, cx - rx, y + h, cz - rz, pillar); set(w, cx + rx, y + h, cz - rz, pillar);
            set(w, cx - rx, y + h, cz + rz, pillar); set(w, cx + rx, y + h, cz + rz, pillar);
        }
        // Striped market awning roof!
        for (int x = cx - rx - 1; x <= cx + rx + 1; x++) {
            for (int z = cz - rz - 1; z <= cz + rz + 1; z++) {
                set(w, x, y + 4, z, ((x & 1) == 0) ? accent : Blocks.WHITE_WOOL);
            }
        }
        // Front sales counter + shelves + lanterns + display chests!
        fill(w, cx - rx + 1, y, cz + rz - 1, cx + rx - 1, y, cz + rz - 1, modern || futuristic ? Blocks.QUARTZ_SLAB : Blocks.OAK_SLAB);
        set(w, cx - 2, y, cz - 2, Blocks.BARREL); set(w, cx, y, cz - 2, Blocks.BOOKSHELF); set(w, cx + 2, y, cz - 2, Blocks.BARREL);
        set(w, cx - 2, y + 3, cz, futuristic ? Blocks.SEA_LANTERN : Blocks.LANTERN);
        set(w, cx + 2, y + 3, cz, futuristic ? Blocks.SEA_LANTERN : Blocks.LANTERN);
        spawnLabel(w, cx + 0.5, y + 5.8, cz + 0.5, "§6§l💰 " + shopTitle + " (АКША • ПИВАСИК) 💰");

        int shopSkin = futuristic ? 21 : (eraIndex == 16 ? 19 : (modern ? 16 : 9));
        spawnStoryNpc(w, cx + 0.5, y, cz + rz + 1.5, shopSkin, "era_shop_" + eraIndex, "§6§lТорговец Магазина §7[ПКМ: Купить / Продать Пленных]");
    }

    static void buildYurt(ServerWorld world, int cx, int y, int cz, Block wall, Block accent, boolean furnishCafe) {
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            int d2 = dx * dx + dz * dz;
            if (d2 >= 7 && d2 <= 12) for (int h = 0; h < 3; h++) set(world, cx + dx, y + h, cz + dz, wall);
            if (d2 <= 10) set(world, cx + dx, y + 3, cz + dz, Blocks.LIGHT_GRAY_WOOL);
            if (d2 <= 4)  set(world, cx + dx, y + 4, cz + dz, accent);
            if (d2 <= 7)  set(world, cx + dx, y - 1, cz + dz, Blocks.SPRUCE_PLANKS);
        }
        set(world, cx, y, cz + 3, Blocks.AIR); set(world, cx, y + 1, cz + 3, Blocks.AIR);
        set(world, cx, y + 2, cz, Blocks.LANTERN);
        if (furnishCafe) {
            set(world, cx, y, cz - 1, Blocks.CAMPFIRE); set(world, cx - 2, y, cz, Blocks.CAULDRON);
            set(world, cx + 2, y, cz, Blocks.BARREL);
            set(world, cx - 1, y, cz + 1, Blocks.RED_CARPET); set(world, cx + 1, y, cz + 1, Blocks.YELLOW_CARPET);
        } else {
            set(world, cx, y, cz, Blocks.RED_CARPET);
            set(world, cx - 1, y, cz, Blocks.YELLOW_CARPET); set(world, cx + 1, y, cz, Blocks.YELLOW_CARPET);
            set(world, cx - 2, y, cz - 1, Blocks.BARREL); set(world, cx + 2, y, cz - 1, Blocks.CRAFTING_TABLE);
            set(world, cx, y, cz - 2, Blocks.FURNACE);
            placeBed(world, cx - 1, y, cz + 1, Blocks.RED_BED, Direction.NORTH);
        }
    }

    static void buildBigKhanYurt(ServerWorld world, int cx, int y, int cz) {
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
            int d2 = dx * dx + dz * dz;
            if (d2 >= 20 && d2 <= 28) for (int h = 0; h < 4; h++) set(world, cx + dx, y + h, cz + dz, h == 3 ? Blocks.BLUE_WOOL : Blocks.WHITE_WOOL);
            if (d2 <= 23) set(world, cx + dx, y + 4, cz + dz, Blocks.LIGHT_GRAY_WOOL);
            if (d2 <= 13) set(world, cx + dx, y + 5, cz + dz, Blocks.BLUE_WOOL);
            if (d2 <= 5)  set(world, cx + dx, y + 6, cz + dz, Blocks.GOLD_BLOCK);
            if (d2 <= 20) set(world, cx + dx, y - 1, cz + dz, Blocks.DARK_OAK_PLANKS);
        }
        fill(world, cx - 1, y, cz + 5, cx + 1, y + 2, cz + 5, Blocks.AIR);
        fill(world, cx - 2, y, cz - 2, cx + 2, y, cz + 2, Blocks.RED_CARPET);
        set(world, cx, y + 3, cz, Blocks.LANTERN);
        set(world, cx - 3, y, cz - 2, Blocks.GOLD_BLOCK); set(world, cx + 3, y, cz - 2, Blocks.GOLD_BLOCK);
    }

    static void buildTimberCabin(ServerWorld w, int cx, int y, int cz, int width, int depth,
                                         Block wall, Block roof, boolean furnishCafe) {
        int rx = width / 2, rz = depth / 2;
        fill(w, cx - rx, y - 1, cz - rz, cx + rx, y - 1, cz + rz, Blocks.OAK_PLANKS);
        for (int h = 0; h < 3; h++) {
            for (int x = cx - rx; x <= cx + rx; x++) { set(w, x, y + h, cz - rz, wall); set(w, x, y + h, cz + rz, wall); }
            for (int z = cz - rz; z <= cz + rz; z++) { set(w, cx - rx, y + h, z, wall); set(w, cx + rx, y + h, z, wall); }
            set(w, cx - rx, y + h, cz - rz, Blocks.SPRUCE_LOG); set(w, cx + rx, y + h, cz - rz, Blocks.SPRUCE_LOG);
            set(w, cx - rx, y + h, cz + rz, Blocks.SPRUCE_LOG); set(w, cx + rx, y + h, cz + rz, Blocks.SPRUCE_LOG);
        }
        fill(w, cx - rx - 1, y + 3, cz - rz - 1, cx + rx + 1, y + 3, cz + rz + 1, roof);
        fill(w, cx - rx, y + 4, cz - rz, cx + rx, y + 4, cz + rz, Blocks.DARK_OAK_SLAB);
        set(w, cx, y, cz + rz, Blocks.AIR); set(w, cx, y + 1, cz + rz, Blocks.AIR);
        set(w, cx - 1, y + 1, cz + rz, Blocks.GLASS_PANE); set(w, cx + 1, y + 1, cz + rz, Blocks.GLASS_PANE);
        set(w, cx, y + 2, cz, Blocks.LANTERN);
        if (furnishCafe) {
            fill(w, cx - 2, y, cz - rz + 1, cx + 2, y, cz - rz + 1, Blocks.SPRUCE_SLAB);
            set(w, cx - 2, y, cz - rz + 2, Blocks.SMOKER); set(w, cx + 2, y, cz - rz + 2, Blocks.CAULDRON);
            set(w, cx - 2, y, cz + 1, Blocks.OAK_FENCE); set(w, cx - 2, y + 1, cz + 1, Blocks.OAK_PRESSURE_PLATE);
            set(w, cx + 2, y, cz + 1, Blocks.OAK_FENCE); set(w, cx + 2, y + 1, cz + 1, Blocks.OAK_PRESSURE_PLATE);
        } else {
            set(w, cx - rx + 1, y, cz - rz + 1, Blocks.FURNACE); set(w, cx - rx + 2, y, cz - rz + 1, Blocks.CRAFTING_TABLE);
            set(w, cx + rx - 1, y, cz - rz + 1, Blocks.BARREL);
            set(w, cx, y, cz, Blocks.OAK_FENCE); set(w, cx, y + 1, cz, Blocks.OAK_PRESSURE_PLATE);
            set(w, cx - 1, y, cz, Blocks.SPRUCE_STAIRS); set(w, cx + 1, y, cz, Blocks.RED_CARPET);
            if (rx >= 3 && rz >= 3) placeBed(w, cx + rx - 1, y, cz + 1, Blocks.BLUE_BED, Direction.NORTH);
        }
    }

    static void buildWatchtower(ServerWorld w, int cx, int y, int cz) {
        for (int h = 0; h < 6; h++) {
            set(w, cx - 1, y + h, cz - 1, Blocks.SPRUCE_LOG); set(w, cx + 1, y + h, cz - 1, Blocks.SPRUCE_LOG);
            set(w, cx - 1, y + h, cz + 1, Blocks.SPRUCE_LOG); set(w, cx + 1, y + h, cz + 1, Blocks.SPRUCE_LOG);
        }
        fill(w, cx - 2, y + 5, cz - 2, cx + 2, y + 5, cz + 2, Blocks.SPRUCE_PLANKS);
        set(w, cx, y + 6, cz, Blocks.CAMPFIRE);
    }

    static void buildVillageWell(ServerWorld w, int cx, int y, int cz) {
        fill(w, cx - 1, y, cz - 1, cx + 1, y, cz + 1, Blocks.COBBLESTONE);
        set(w, cx, y, cz, Blocks.WATER); set(w, cx, y - 1, cz, Blocks.WATER);
        set(w, cx - 1, y + 1, cz - 1, Blocks.OAK_FENCE); set(w, cx + 1, y + 1, cz + 1, Blocks.OAK_FENCE);
        fill(w, cx - 1, y + 2, cz - 1, cx + 1, y + 2, cz + 1, Blocks.SPRUCE_SLAB);
        set(w, cx, y + 1, cz, Blocks.LANTERN);
    }

    static void buildTuvanMountains(ServerWorld world, int y, int innerR, int outerR,
                                            Block stone, Block slope, Block peak, Random rng) {
        for (int dx = -outerR; dx <= outerR; dx += 2) for (int dz = -outerR; dz <= outerR; dz += 2) {
            double dist = Math.hypot(dx, dz - 8.0);
            if (dist >= innerR && dist <= outerR) {
                double angle = Math.atan2(dz - 8.0, dx);
                double ridge = Math.sin(angle * 5.0) * 5.0 + Math.cos(angle * 9.0) * 3.0;
                double t = 1.0 - Math.abs(dist - (innerR + outerR) * 0.5) / ((outerR - innerR) * 0.5);
                int height = Math.max(2, (int) Math.round(t * (14.0 + ridge)));
                for (int ox = 0; ox < 2; ox++) for (int oz = 0; oz < 2; oz++) for (int h = 0; h < height; h++) {
                    Block b = (h >= height - 2 && height >= 12) ? peak : (h == height - 1 ? slope : stone);
                    set(world, dx + ox, y + h, dz + oz, b);
                }
            }
        }
    }

    static void buildYeniseiRiver(ServerWorld world, int y, int baseX, int zMin, int zMax,
                                          Block bank, Block bridgeMat, int bridgeZ) {
        for (int z = zMin; z <= zMax; z++) {
            int cx = baseX + (int) Math.round(Math.sin(z * 0.11) * 3.5);
            for (int dx = -4; dx <= 4; dx++) {
                int rx = cx + dx;
                if (Math.abs(dx) <= 2) {
                    set(world, rx, y - 3, z, bank); set(world, rx, y - 2, z, Blocks.WATER); set(world, rx, y - 1, z, Blocks.WATER);
                } else {
                    set(world, rx, y - 1, z, bank);
                    if (Math.abs(dx) == 4 && z % 5 == 0 && bank == Blocks.SAND) {
                        set(world, rx, y, z, Blocks.SUGAR_CANE); set(world, rx, y + 1, z, Blocks.SUGAR_CANE);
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

    static void scatterTrees(ServerWorld world, int y, int minR, int maxR, int count,
                                     boolean spruce, boolean birch, boolean oak, Random rng) {
        for (int i = 0; i < count; i++) {
            double ang = rng.nextDouble() * Math.PI * 2.0;
            double dist = minR + rng.nextDouble() * (maxR - minR);
            int tx = (int) Math.round(Math.cos(ang) * dist);
            int tz = 6 + (int) Math.round(Math.sin(ang) * dist);
            if (Math.abs(tx) < 12 && tz > 12) continue;
            if (tx < -24 && tx > -40) continue;
            if (tx > 22 && tz > 8 && tz < 28) continue;
            int pick = rng.nextInt(3);
            if (spruce && (pick == 0 || (!birch && !oak))) buildSpruceTree(world, tx, y, tz, 6 + rng.nextInt(4));
            else if (birch && (pick == 1 || !oak)) buildBirchTree(world, tx, y, tz, 5 + rng.nextInt(3));
            else buildOakTree(world, tx, y, tz, 5 + rng.nextInt(3));
        }
    }

    static void buildSpruceTree(ServerWorld w, int x, int y, int z, int h) {
        for (int i = 0; i < h; i++) set(w, x, y + i, z, Blocks.SPRUCE_LOG);
        fill(w, x - 2, y + h - 3, z - 2, x + 2, y + h - 2, z + 2, Blocks.SPRUCE_LEAVES);
        fill(w, x - 1, y + h - 1, z - 1, x + 1, y + h, z + 1, Blocks.SPRUCE_LEAVES);
        set(w, x, y + h + 1, z, Blocks.SPRUCE_LEAVES);
    }

    static void buildBirchTree(ServerWorld w, int x, int y, int z, int h) {
        for (int i = 0; i < h; i++) set(w, x, y + i, z, Blocks.BIRCH_LOG);
        fill(w, x - 2, y + h - 2, z - 2, x + 2, y + h - 1, z + 2, Blocks.BIRCH_LEAVES);
        fill(w, x - 1, y + h, z - 1, x + 1, y + h, z + 1, Blocks.BIRCH_LEAVES);
    }

    static void buildOakTree(ServerWorld w, int x, int y, int z, int h) {
        for (int i = 0; i < h; i++) set(w, x, y + i, z, Blocks.OAK_LOG);
        fill(w, x - 2, y + h - 2, z - 2, x + 2, y + h - 1, z + 2, Blocks.OAK_LEAVES);
        fill(w, x - 1, y + h, z - 1, x + 1, y + h, z + 1, Blocks.OAK_LEAVES);
    }

    /**
     * Rich, Era-Specific Undergrowth (Tall grass, ferns, flowers, berry bushes, mushrooms, dead bushes)!
     */
    static void scatterLushNature(ServerWorld w, int cx, int y, int cz, int radius, int skipCenter,
                                          int biomeStyle, Random rng) {
        for (int i = 0; i < 240; i++) {
            int x = cx + rng.nextInt(radius * 2) - radius;
            int z = cz + rng.nextInt(radius * 2) - radius;
            if (Math.hypot(x - cx, z - cz) < skipCenter) continue;
            BlockPos bp = new BlockPos(x, y, z);
            BlockState below = w.getBlockState(bp.down());
            if (!w.getBlockState(bp).isAir()) continue;
            if (biomeStyle == 1 && (below.isOf(Blocks.SAND) || below.isOf(Blocks.ORANGE_TERRACOTTA))) {
                if (rng.nextInt(4) == 0) set(w, x, y, z, Blocks.DEAD_BUSH);
                continue;
            }
            if (!below.isOf(Blocks.GRASS_BLOCK) && !below.isOf(Blocks.PODZOL) && !below.isOf(Blocks.COARSE_DIRT)) continue;
            int r = rng.nextInt(12);
            Block plant = switch (biomeStyle) {
                case 1 -> (r < 7) ? Blocks.GRASS : (r < 9 ? Blocks.DANDELION : (r == 9 ? Blocks.POPPY : Blocks.FERN));
                case 2 -> (r < 5) ? Blocks.GRASS : (r < 8 ? Blocks.FERN : (r < 10 ? Blocks.BLUE_ORCHID : Blocks.SWEET_BERRY_BUSH));
                case 3 -> (r < 5) ? Blocks.FERN  : (r < 8 ? Blocks.GRASS : (r == 8 ? Blocks.SWEET_BERRY_BUSH : (r == 9 ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM)));
                case 4 -> (r < 8) ? Blocks.GRASS : (r < 10 ? Blocks.FERN : Blocks.DEAD_BUSH);
                default -> (r < 6) ? Blocks.GRASS : (r < 8 ? Blocks.FERN : (r == 8 ? Blocks.POPPY : (r == 9 ? Blocks.DANDELION : Blocks.OXEYE_DAISY)));
            };
            if (plant == Blocks.DEAD_BUSH && below.isOf(Blocks.GRASS_BLOCK)) plant = Blocks.FERN;
            set(w, x, y, z, plant);
        }
    }

    static void spawnSaddledHorse(ServerWorld world, double x, double y, double z, String name) {
        HorseEntity horse = EntityType.HORSE.create(world);
        if (horse != null) {
            horse.setTame(true);
            horse.saddle(null);
            horse.setPersistent();
            horse.setCustomName(Text.literal(name));
            horse.setCustomNameVisible(true);
            BlockPos safeH = findOpenGroundPos(world, (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z), 5);
            horse.refreshPositionAndAngles(safeH.getX() + 0.5, safeH.getY() + 0.05, safeH.getZ() + 0.5, 0f, 0f);
            world.spawnEntity(horse);
        }
    }

    /**
     * Replaces vanilla Minecraft Villagers with authentic Era-Skinned Wandering Citizens!
     */
    static void spawnEraCitizens(ServerWorld world, int y, int skinType, String ambientId,
                                         double[][] spots, String name) {
        for (double[] sp : spots) {
            StoryNpcEntity citizen = ModEntities.STORY_NPC.create(world);
            if (citizen != null) {
                citizen.configureNpc(skinType, ambientId, true);
                citizen.setCustomName(Text.literal(name));
                citizen.setCustomNameVisible(false);
                BlockPos safeC = findOpenGroundPos(world, (int) Math.floor(sp[0]), y, (int) Math.floor(sp[1]), 5);
                citizen.refreshPositionAndAngles(safeC.getX() + 0.5, safeC.getY(), safeC.getZ() + 0.5, 180f, 0f);
                world.spawnEntity(citizen);
            }
        }
    }

    public static BlockPos findOpenGroundPos(ServerWorld world, int targetX, int baseY, int targetZ, int maxRadius) {
        for (int r = 0; r <= maxRadius; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) continue;
                    int x = targetX + dx, z = targetZ + dz;
                    for (int dy = 0; dy <= 3; dy++) {
                        int y = baseY + dy;
                        BlockPos pos = new BlockPos(x, y, z);
                        BlockState below = world.getBlockState(pos.down());
                        BlockState feet = world.getBlockState(pos);
                        BlockState head = world.getBlockState(pos.up());
                        if (below.isSolidBlock(world, pos.down())
                                && feet.getCollisionShape(world, pos).isEmpty() && feet.getFluidState().isEmpty()
                                && head.getCollisionShape(world, pos.up()).isEmpty() && head.getFluidState().isEmpty()) {
                            return pos;
                        }
                    }
                }
            }
        }
        return new BlockPos(targetX, baseY + 1, targetZ);
    }

    static void spawnStoryNpc(ServerWorld world, double x, double y, double z,
                                      int skinType, String dialogueId, String displayName) {
        StoryNpcEntity npc = ModEntities.STORY_NPC.create(world);
        if (npc != null) {
            BlockPos safe = findOpenGroundPos(world, (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z), 5);
            npc.configureNpc(skinType, dialogueId, false);
            npc.setCustomName(Text.literal(displayName));
            npc.setCustomNameVisible(true);
            npc.refreshPositionAndAngles(safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5, 180f, 0f);
            world.spawnEntity(npc);
        }
    }

    static void placeBed(ServerWorld w, int x, int y, int z, Block bedBlock, Direction facing) {
        BlockState foot = bedBlock.getDefaultState().with(BedBlock.FACING, facing).with(BedBlock.PART, BedPart.FOOT);
        BlockState head = bedBlock.getDefaultState().with(BedBlock.FACING, facing).with(BedBlock.PART, BedPart.HEAD);
        BlockPos footPos = new BlockPos(x, y, z);
        w.setBlockState(footPos, foot, 2);
        w.setBlockState(footPos.offset(facing), head, 2);
    }

    static void placeSupplyChest(ServerWorld world, BlockPos pos, ItemStack... stacks) {
        set(world, pos.getX(), pos.getY(), pos.getZ(), Blocks.CHEST);
        if (world.getBlockEntity(pos) instanceof ChestBlockEntity c) {
            for (int i = 0; i < stacks.length; i++) c.setStack(i, stacks[i]);
        }
    }

    static void placeSingleRelicChest(ServerWorld world, BlockPos pos, Item relic, Item bonusItem) {
        set(world, pos.getX(), pos.getY(), pos.getZ(), Blocks.CHEST);
        if (world.getBlockEntity(pos) instanceof ChestBlockEntity c) {
            c.setStack(0, new ItemStack(relic, 1));
            c.setStack(1, new ItemStack(bonusItem, 3));
        }
        spawnLabel(world, pos.getX() + 0.5, pos.getY() + 1.35, pos.getZ() + 0.5, "§b✦ ТАЙНИК РЕЛИКВИИ ЭПОХИ ✦");
    }

    static void spawnLabel(ServerWorld world, double x, double y, double z, String text) {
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

    static void fill(ServerWorld w, int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
        BlockState state = block.getDefaultState();
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++)
                    w.setBlockState(new BlockPos(x, y, z), state, 2);
    }

    static void set(ServerWorld w, int x, int y, int z, Block block) {
        w.setBlockState(new BlockPos(x, y, z), block.getDefaultState(), 2);
    }
}

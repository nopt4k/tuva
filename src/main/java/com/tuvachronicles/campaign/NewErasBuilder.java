package com.tuvachronicles.campaign;

import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.Random;

public class NewErasBuilder {

    public static void buildNewEra(ServerWorld world, TuvaEra era, int y) {
        switch (era) {
            case STONE_AGE -> buildStoneAge(world, y);
            case BRONZE_AGE -> buildBronzeAge(world, y);
            case HUNNU -> buildHunnu(world, y);
            case TURKIC_KHAGANATE -> buildTurkicKhaganate(world, y);
            case POR_BAZHYN -> buildPorBazhyn(world, y);
            case DZUNGAR -> buildDzungar(world, y);
            case URYANKHAI -> buildUryankhai(world, y);
            case TNR_1921 -> buildTnr1921(world, y);
            case SOVIET_TUVA -> buildSovietTuva(world, y);
            case NINETIES_KYZYL -> buildNinetiesKyzyl(world, y);
            case MOON_2150 -> buildMoon2150(world, y);
            case TIME_CRASH_2200 -> buildTimeCrash2200(world, y);
            case INTERDIMENSIONAL_VOID -> buildInterdimensionalVoid(world, y);
            default -> {}
        }
    }

    private static void buildStoneAge(ServerWorld w, int y) {
        Random rng = new Random(8101);
        ArenaBuilder.buildTuvanMountains(w, y, 56, 74, Blocks.STONE, Blocks.MOSSY_COBBLESTONE, Blocks.SNOW_BLOCK, rng);
        ArenaBuilder.buildYeniseiRiver(w, y, -34, -44, 54, Blocks.GRAVEL, Blocks.SPRUCE_LOG, 0);
        ArenaBuilder.scatterTrees(w, y, 28, 54, 65, true, true, false, rng);
        ArenaBuilder.scatterLushNature(w, 0, y, 4, 50, 22, 2, rng);

        ArenaBuilder.fill(w, -6, y - 1, -24, 6, y - 1, 50, Blocks.COARSE_DIRT);
        ArenaBuilder.fill(w, -26, y - 1, -4, 26, y - 1, 2, Blocks.DIRT_PATH);

        int[][] chums = {{-18,-20},{0,-24},{18,-20},{-24,-8},{24,-8},{-20,6},{20,6},{-12,-14},{12,-14}};
        for (int i = 0; i < chums.length; i++) buildHunterChum(w, chums[i][0], y, chums[i][1], i == 6);
        ArenaBuilder.spawnLabel(w, 20.5, y + 6.2, 6.5, "§6§l🍖 ОЧАГ ОХОТНИКОВ (КАФЕ) 🍖");

        for (int h = 0; h < 6; h++) { ArenaBuilder.set(w, -7, y + h, 16, Blocks.BONE_BLOCK); ArenaBuilder.set(w, 7, y + h, 16, Blocks.BONE_BLOCK); }
        ArenaBuilder.fill(w, -7, y + 6, 16, 7, y + 6, 16, Blocks.BONE_BLOCK);
        ArenaBuilder.set(w, 0, y, 0, Blocks.CAMPFIRE);

        ArenaBuilder.fill(w, -24, y, -22, -18, y, -16, Blocks.MOSSY_COBBLESTONE);
        ArenaBuilder.set(w, -21, y + 1, -19, Blocks.CAMPFIRE); ArenaBuilder.set(w, -21, y + 1, -21, Blocks.BONE_BLOCK);
        ArenaBuilder.spawnLabel(w, -20.5, y + 4.0, -18.5, "§e§l🔥 СВЯТИЛИЩЕ ПЕРВОГО ОГНЯ САЯН 🔥");

        ArenaBuilder.set(w, -26, y, 0, Blocks.HAY_BLOCK); ArenaBuilder.set(w, -26, y + 1, 0, Blocks.CAMPFIRE);
        ArenaBuilder.spawnLabel(w, -25.5, y + 2.8, 0.5, "§a✦ ХВОРОСТ И КРЕМЕНЬ У РЕКИ (Квест Очага) ✦");

        ArenaBuilder.buildCircularCorralPen(w, 12, y, -4, EntityType.SHEEP, EntityType.COW, EntityType.WOLF);
        ArenaBuilder.spawnSaddledHorse(w, 6.5, y, -4.5, "§eДикий Конь Саян §7[ПКМ: Поскакать]");
        ArenaBuilder.placeSingleRelicChest(w, new BlockPos(-21, y + 1, -17), ModItems.MAMMOTH_TOTEM, ModItems.TUVA_SOGAJA);
        spawnStandardEraNpcs(w, y, TuvaEra.STONE_AGE, 26, 26, 3, 26, "Вождь Охотников", "Старейшина Огня", "Хранительница Очага", "Охотник-Следопыт", "§eОхотник Саян", 35, "Угрюмый Браконьер");
    }

    private static void buildBronzeAge(ServerWorld w, int y) {
        Random rng = new Random(8202);
        ArenaBuilder.buildTuvanMountains(w, y, 56, 74, Blocks.TERRACOTTA, Blocks.SANDSTONE, Blocks.GOLD_ORE, rng);
        ArenaBuilder.buildYeniseiRiver(w, y, -34, -44, 54, Blocks.SAND, Blocks.OAK_PLANKS, 0);
        ArenaBuilder.scatterTrees(w, y, 28, 54, 48, false, true, true, rng);
        ArenaBuilder.scatterLushNature(w, 0, y, 4, 50, 22, 1, rng);

        ArenaBuilder.fill(w, -6, y - 1, -24, 6, y - 1, 50, Blocks.DIRT_PATH);
        ArenaBuilder.fill(w, -26, y - 1, -4, 26, y - 1, 2, Blocks.DIRT_PATH);

        int[][] huts = {{-18,-20},{0,-24},{18,-20},{-24,-8},{24,-8},{-20,6},{20,6},{-12,-14},{12,-14}};
        for (int i = 0; i < huts.length; i++) ArenaBuilder.buildYurt(w, huts[i][0], y, huts[i][1], Blocks.SMOOTH_SANDSTONE, Blocks.COPPER_BLOCK, i == 6);
        ArenaBuilder.spawnLabel(w, 20.5, y + 6.0, 6.5, "§6§l🍲 ТРАПЕЗНАЯ ОКУНЕВСКИХ МАСТЕРОВ 🍲");

        for (int i = 0; i < 6; i++) {
            double ang = i * Math.PI / 3.0;
            int sx = -22 + (int) Math.round(Math.cos(ang) * 5.0), sz = -20 + (int) Math.round(Math.sin(ang) * 5.0);
            ArenaBuilder.fill(w, sx, y, sz, sx, y + 4, sz, Blocks.CHISELED_STONE_BRICKS);
            ArenaBuilder.set(w, sx, y + 5, sz, Blocks.GOLD_BLOCK);
        }
        ArenaBuilder.set(w, -22, y, -20, Blocks.CAMPFIRE);
        ArenaBuilder.spawnLabel(w, -21.5, y + 6.4, -19.5, "§6§l☀ ОКУНЕВСКИЕ СТЕЛЫ • СОЛНЕЧНЫЙ РИТУАЛ ☀");

        ArenaBuilder.fill(w, 13, y, 13, 15, y + 2, 15, Blocks.BRICKS);
        ArenaBuilder.set(w, 14, y, 13, Blocks.BLAST_FURNACE); ArenaBuilder.set(w, 14, y + 3, 14, Blocks.CAMPFIRE);
        ArenaBuilder.spawnLabel(w, 14.5, y + 4.4, 14.5, "§e✦ БРОНЗОВАЯ ПЛАВИЛЬНЯ (Квест Трапезной) ✦");

        ArenaBuilder.buildStonePaddockPen(w, 12, y, -4, EntityType.HORSE, EntityType.SHEEP, EntityType.GOAT);
        ArenaBuilder.spawnSaddledHorse(w, 6.5, y, -4.5, "§6Бронзовый Скакун §7[ПКМ: Поскакать]");
        ArenaBuilder.placeSingleRelicChest(w, new BlockPos(-22, y, -16), ModItems.BRONZE_MIRROR, ModItems.TUVA_BOORZAK);
        spawnStandardEraNpcs(w, y, TuvaEra.BRONZE_AGE, 27, 1, 3, 27, "Вождь Бронзового Века", "Жрец Стел", "Повар Мастеров", "Литейщик Бронзы", "§6Мастер Окунево", 35, "Жадный Меняла");
    }

    private static void buildHunnu(ServerWorld w, int y) {
        Random rng = new Random(8404);
        ArenaBuilder.buildTuvanMountains(w, y, 58, 76, Blocks.RED_SANDSTONE, Blocks.COARSE_DIRT, Blocks.TERRACOTTA, rng);
        ArenaBuilder.buildYeniseiRiver(w, y, -35, -46, 54, Blocks.SAND, Blocks.SPRUCE_PLANKS, 0);
        ArenaBuilder.scatterTrees(w, y, 30, 56, 46, true, true, false, rng);
        ArenaBuilder.scatterLushNature(w, 0, y, 4, 52, 22, 1, rng);

        ArenaBuilder.fill(w, -6, y - 1, -26, 6, y - 1, 50, Blocks.DIRT_PATH);
        ArenaBuilder.fill(w, -28, y - 1, -4, 28, y - 1, 2, Blocks.DIRT_PATH);

        ArenaBuilder.buildBigKhanYurt(w, 0, y, -26);
        ArenaBuilder.spawnLabel(w, 0.5, y + 7.8, -25.5, "§c§l👑 СТАВКА ШАНЬЮЯ ХУННУ 👑");
        int[][] yurts = {{-18,-20},{18,-20},{-24,-8},{24,-8},{-20,7},{20,7},{-12,-12},{12,-12}};
        for (int i = 0; i < yurts.length; i++) ArenaBuilder.buildYurt(w, yurts[i][0], y, yurts[i][1], Blocks.WHITE_WOOL, Blocks.RED_WOOL, i == 5);
        ArenaBuilder.spawnLabel(w, 20.5, y + 6.0, 7.5, "§6§l🍖 ПОХОДНАЯ КУХНЯ ХУННУ 🍖");

        ArenaBuilder.buildWatchtower(w, -10, y, 16); ArenaBuilder.buildWatchtower(w, 10, y, 16);
        ArenaBuilder.set(w, -10, y, 14, Blocks.BARREL);
        ArenaBuilder.spawnLabel(w, -9.5, y + 2.8, 14.5, "§e✦ ЗАПАСЫ КАВАЛЕРИИ (Квест Кухни Хунну) ✦");

        ArenaBuilder.buildCircularCorralPen(w, -12, y, 4, EntityType.HORSE, EntityType.HORSE, EntityType.SHEEP);
        ArenaBuilder.spawnSaddledHorse(w, -6.5, y, 4.5, "§cБоевой Конь Хунну §7[ПКМ: Поскакать]");
        ArenaBuilder.placeSingleRelicChest(w, new BlockPos(0, y, -26), ModItems.HUNNU_SEAL, ModItems.TUVA_SOGAJA);
        spawnStandardEraNpcs(w, y, TuvaEra.HUNNU, 2, 1, 6, 4, "Темник Хунну", "Советник Шаньюя", "Повар Ставки Хунну", "Конюший Хунну", "§cВоин-житель Хунну", 36, "Лазутчик Степи");
    }

    private static void buildTurkicKhaganate(ServerWorld w, int y) {
        Random rng = new Random(8505);
        ArenaBuilder.buildTuvanMountains(w, y, 58, 76, Blocks.STONE, Blocks.GRASS_BLOCK, Blocks.SNOW_BLOCK, rng);
        ArenaBuilder.buildYeniseiRiver(w, y, -35, -46, 54, Blocks.GRAVEL, Blocks.OAK_PLANKS, 0);
        ArenaBuilder.scatterTrees(w, y, 30, 56, 58, true, true, true, rng);
        ArenaBuilder.scatterLushNature(w, 0, y, 4, 52, 22, 2, rng);

        ArenaBuilder.fill(w, -6, y - 1, -26, 6, y - 1, 50, Blocks.DIRT_PATH);
        ArenaBuilder.fill(w, -28, y - 1, -4, 28, y - 1, 2, Blocks.DIRT_PATH);

        ArenaBuilder.buildBigKhanYurt(w, 0, y, -26);
        ArenaBuilder.spawnLabel(w, 0.5, y + 7.8, -25.5, "§b§l⚔ СТАВКА ТЮРКСКОГО КАГАНА ⚔");
        int[][] yurts = {{-18,-20},{18,-20},{-24,-8},{24,-8},{-20,7},{20,7},{-12,-12},{12,-12}};
        for (int i = 0; i < yurts.length; i++) ArenaBuilder.buildYurt(w, yurts[i][0], y, yurts[i][1], Blocks.WHITE_WOOL, Blocks.LIGHT_BLUE_WOOL, i == 5);
        ArenaBuilder.spawnLabel(w, 20.5, y + 6.0, 7.5, "§b§l☕ ЧАЙНАЯ ЮРТА «КӨК-ТЭНГРИ» ☕");

        ArenaBuilder.fill(w, -24, y, -24, -20, y, -20, Blocks.POLISHED_ANDESITE);
        ArenaBuilder.fill(w, -22, y + 1, -22, -22, y + 6, -22, Blocks.CHISELED_STONE_BRICKS);
        ArenaBuilder.set(w, -22, y + 7, -22, Blocks.LAPIS_BLOCK);
        ArenaBuilder.spawnLabel(w, -21.5, y + 8.4, -21.5, "§b§l✦ РУНИЧЕСКАЯ СТЕЛА ТЭНГРИ ✦");

        ArenaBuilder.set(w, 14, y, 14, Blocks.ANVIL); ArenaBuilder.set(w, 15, y, 14, Blocks.BLAST_FURNACE);
        ArenaBuilder.spawnLabel(w, 14.5, y + 2.8, 14.5, "§b✦ КУЗНИЦА БАТЫРОВ (Квест «Көк-Тэнгри») ✦");

        ArenaBuilder.buildStonePaddockPen(w, -12, y, 4, EntityType.HORSE, EntityType.SHEEP, EntityType.GOAT);
        ArenaBuilder.spawnSaddledHorse(w, -6.5, y, 4.5, "§bТюркский Тулпар §7[ПКМ: Поскакать]");
        ArenaBuilder.placeSingleRelicChest(w, new BlockPos(-22, y + 1, -20), ModItems.RUNIC_TABLET, ModItems.TUVA_TEA);
        spawnStandardEraNpcs(w, y, TuvaEra.TURKIC_KHAGANATE, 28, 0, 6, 7, "Тюркский Батыр", "Хранитель Рун", "Хозяйка «Көк-Тэнгри»", "Мастер-Табунщик", "§bЖитель Каганата", 35, "Задиристый Разбойник");
    }

    private static void buildPorBazhyn(ServerWorld w, int y) {
        Random rng = new Random(8606);
        ArenaBuilder.buildTuvanMountains(w, y, 60, 78, Blocks.RED_SANDSTONE, Blocks.TERRACOTTA, Blocks.SNOW_BLOCK, rng);
        ArenaBuilder.scatterTrees(w, y, 36, 58, 52, true, true, false, rng);
        for (int dx = -34; dx <= 34; dx++) for (int dz = -34; dz <= 20; dz++) {
            if ((Math.abs(dx) >= 24 && Math.abs(dx) <= 32) || (dz <= -26 && dz >= -32)) {
                ArenaBuilder.set(w, dx, y - 2, dz, Blocks.SAND); ArenaBuilder.set(w, dx, y - 1, dz, Blocks.WATER);
            }
        }
        for (int h = 0; h < 6; h++) {
            for (int x = -22; x <= 22; x++) {
                ArenaBuilder.set(w, x, y + h, -24, Blocks.TERRACOTTA);
                if (Math.abs(x) >= 7) ArenaBuilder.set(w, x, y + h, 16, Blocks.TERRACOTTA);
            }
            for (int z = -24; z <= 16; z++) { ArenaBuilder.set(w, -22, y + h, z, Blocks.TERRACOTTA); ArenaBuilder.set(w, 22, y + h, z, Blocks.TERRACOTTA); }
        }
        ArenaBuilder.fill(w, -7, y - 1, -24, 7, y - 1, 52, Blocks.SMOOTH_SANDSTONE);
        ArenaBuilder.buildTimberCabin(w, 0, y, -18, 11, 9, Blocks.TERRACOTTA, Blocks.RED_TERRACOTTA, true);
        ArenaBuilder.buildTimberCabin(w, -15, y, -16, 7, 7, Blocks.TERRACOTTA, Blocks.DARK_OAK_PLANKS, false);
        ArenaBuilder.buildTimberCabin(w,  15, y, -16, 7, 7, Blocks.TERRACOTTA, Blocks.DARK_OAK_PLANKS, false);
        ArenaBuilder.buildTimberCabin(w, -15, y,  -4, 7, 7, Blocks.TERRACOTTA, Blocks.DARK_OAK_PLANKS, false);
        ArenaBuilder.buildTimberCabin(w,  15, y,  -4, 7, 7, Blocks.TERRACOTTA, Blocks.DARK_OAK_PLANKS, false);
        ArenaBuilder.buildTimberCabin(w, -15, y,   8, 7, 7, Blocks.TERRACOTTA, Blocks.DARK_OAK_PLANKS, false);
        ArenaBuilder.buildCafeCabin(w, 14, y, 8, "§6§l🥟 ТРАПЕЗНАЯ ПОР-БАЖЫНА 🥟");
        ArenaBuilder.spawnLabel(w, 0.5, y + 6.8, -17.5, "§c§l🏯 ДВОРЕЦ КРЕПОСТИ ПОР-БАЖЫН 🏯");

        ArenaBuilder.set(w, -18, y, 14, Blocks.CAMPFIRE);
        ArenaBuilder.spawnLabel(w, -17.5, y + 2.8, 14.5, "§e✦ СИГНАЛЬНЫЙ КОСТЁР ПОР-БАЖЫНА (Квест Трапезной) ✦");
        ArenaBuilder.buildStonePaddockPen(w, 0, y, -4, EntityType.HORSE, EntityType.SHEEP, EntityType.COW);
        ArenaBuilder.spawnSaddledHorse(w, 6.5, y, -4.5, "§eСкакун Гарнизона §7[ПКМ: Поскакать]");
        ArenaBuilder.placeSingleRelicChest(w, new BlockPos(0, y, -20), ModItems.POR_BAZHYN_SCROLL, ModItems.TUVA_BUUZA);
        spawnStandardEraNpcs(w, y, TuvaEra.POR_BAZHYN, 28, 23, 6, 7, "Комендант Пор-Бажына", "Хранитель Озера", "Повар Крепости", "Страж Ворот", "§6Житель Пор-Бажына", 36, "Тайный Шпион");
    }

    private static void buildDzungar(ServerWorld w, int y) {
        Random rng = new Random(8808);
        ArenaBuilder.buildTuvanMountains(w, y, 58, 76, Blocks.ANDESITE, Blocks.COARSE_DIRT, Blocks.SNOW_BLOCK, rng);
        ArenaBuilder.buildYeniseiRiver(w, y, -35, -46, 54, Blocks.GRAVEL, Blocks.SPRUCE_PLANKS, 0);
        ArenaBuilder.scatterTrees(w, y, 30, 56, 54, true, true, false, rng);
        ArenaBuilder.scatterLushNature(w, 0, y, 4, 52, 22, 2, rng);

        ArenaBuilder.fill(w, -6, y - 1, -26, 6, y - 1, 50, Blocks.DIRT_PATH);
        ArenaBuilder.fill(w, -28, y - 1, -4, 28, y - 1, 2, Blocks.DIRT_PATH);

        ArenaBuilder.buildBigKhanYurt(w, 0, y, -26);
        int[][] yurts = {{-18,-20},{18,-20},{-24,-8},{24,-8},{-20,7},{20,7},{-12,-12},{12,-12}};
        for (int i = 0; i < yurts.length; i++) ArenaBuilder.buildYurt(w, yurts[i][0], y, yurts[i][1], Blocks.WHITE_WOOL, Blocks.ORANGE_WOOL, i == 5);
        ArenaBuilder.spawnLabel(w, 20.5, y + 6.0, 7.5, "§6§l☕ СТЕПНАЯ ЧАЙНАЯ XVII ВЕКА ☕");

        ArenaBuilder.fill(w, -17, y, 13, -15, y + 1, 15, Blocks.BARREL);
        ArenaBuilder.spawnLabel(w, -15.5, y + 3.0, 14.5, "§e✦ ПОРОХОВОЙ СКЛАД (Квест Чайной) ✦");
        ArenaBuilder.buildStonePaddockPen(w, 12, y, -2, EntityType.HORSE, EntityType.GOAT, EntityType.SHEEP);
        ArenaBuilder.spawnSaddledHorse(w, 6.5, y, -2.5, "§eБоевой Конь XVII в. §7[ПКМ: Поскакать]");
        ArenaBuilder.placeSingleRelicChest(w, new BlockPos(0, y, -26), ModItems.DZUNGAR_BANNER, ModItems.TUVA_KHOITPAK);
        spawnStandardEraNpcs(w, y, TuvaEra.DZUNGAR, 5, 0, 6, 7, "Нойон Обороны", "Шаман Ханства", "Повар Чайной XVII в.", "Оружейник", "§eЖитель аала XVII в.", 35, "Степной Грабитель");
    }

    private static void buildUryankhai(ServerWorld w, int y) {
        Random rng = new Random(8909);
        ArenaBuilder.buildTuvanMountains(w, y, 56, 74, Blocks.STONE, Blocks.PODZOL, Blocks.SNOW_BLOCK, rng);
        ArenaBuilder.buildYeniseiRiver(w, y, -32, -46, 54, Blocks.GRAVEL, Blocks.SPRUCE_PLANKS, 0);
        ArenaBuilder.scatterTrees(w, y, 28, 54, 72, true, true, false, rng);
        ArenaBuilder.scatterLushNature(w, 0, y, 4, 50, 22, 3, rng);

        ArenaBuilder.fill(w, -6, y - 1, -26, 6, y - 1, 50, Blocks.DIRT_PATH);
        ArenaBuilder.fill(w, -26, y - 1, -4, 26, y - 1, 2, Blocks.DIRT_PATH);

        int[][] cabins = {{-18,-22},{0,-24},{18,-22},{-20,-9},{20,-9},{-18,8},{18,8},{-10,-14}};
        for (int i = 0; i < cabins.length; i++) {
            if (i == 6) ArenaBuilder.buildCafeCabin(w, cabins[i][0], y, cabins[i][1], "§e§l🍲 ТАЁЖНЫЙ ТРАКТИР УРЯНХАЯ 🍲");
            else ArenaBuilder.buildTimberCabin(w, cabins[i][0], y, cabins[i][1], 7, 7, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, false);
        }
        ArenaBuilder.set(w, -24, y, 12, Blocks.BARREL); ArenaBuilder.set(w, -24, y + 1, 12, Blocks.LANTERN);
        ArenaBuilder.spawnLabel(w, -23.5, y + 2.8, 12.5, "§e✦ ПУШНОЙ ПОСТ ОХОТНИКОВ (Квест Трактира) ✦");
        ArenaBuilder.buildLogStablePen(w, 12, y, -2, EntityType.HORSE, EntityType.COW, EntityType.SHEEP);
        ArenaBuilder.spawnSaddledHorse(w, 6.5, y, -2.5, "§eТаёжный Конь §7[ПКМ: Поскакать]");
        ArenaBuilder.placeSingleRelicChest(w, new BlockPos(0, y, -24), ModItems.TAIGA_AMULET, ModItems.TUVA_TEA);
        spawnStandardEraNpcs(w, y, TuvaEra.URYANKHAI, 8, 1, 9, 10, "Старшина Охотников", "Таёжный Шаман", "Хозяин Трактира", "Промысловик", "§eЖитель Урянхая", 35, "Лесной Контрабандист");
    }

    private static void buildTnr1921(ServerWorld w, int y) {
        Random rng = new Random(9121);
        ArenaBuilder.buildTuvanMountains(w, y, 56, 74, Blocks.STONE, Blocks.COARSE_DIRT, Blocks.SNOW_BLOCK, rng);
        ArenaBuilder.buildYeniseiRiver(w, y, -32, -46, 54, Blocks.GRAVEL, Blocks.OAK_PLANKS, 0);
        ArenaBuilder.scatterTrees(w, y, 28, 54, 56, true, true, false, rng);
        ArenaBuilder.scatterLushNature(w, 0, y, 4, 50, 22, 3, rng);

        ArenaBuilder.fill(w, -6, y - 1, -26, 6, y - 1, 50, Blocks.COARSE_DIRT);
        ArenaBuilder.fill(w, -26, y - 1, -4, 26, y - 1, 2, Blocks.DIRT_PATH);

        int[][] cabins = {{-20,-22},{-8,-22},{8,-22},{20,-22},{-22,-8},{22,-8},{-20,8},{20,8},{0,-14}};
        for (int i = 0; i < cabins.length; i++) {
            if (i == 7) ArenaBuilder.buildCafeCabin(w, cabins[i][0], y, cabins[i][1], "§c§l🍲 НАРОДНАЯ СТОЛОВАЯ ТНР 1921 🍲");
            else ArenaBuilder.buildTimberCabin(w, cabins[i][0], y, cabins[i][1], 7, 7, Blocks.OAK_PLANKS, Blocks.RED_TERRACOTTA, false);
        }
        ArenaBuilder.fill(w, -3, y, 13, 3, y, 15, Blocks.RED_WOOL);
        ArenaBuilder.set(w, 0, y + 1, 14, Blocks.RED_BANNER);
        ArenaBuilder.spawnLabel(w, 0.5, y + 3.4, 14.5, "§c✦ ПЛОЩАДЬ СЪЕЗДА ТНР 1921 (Квест Столовой) ✦");
        ArenaBuilder.buildLogStablePen(w, 12, y, -2, EntityType.HORSE, EntityType.HORSE, EntityType.COW);
        ArenaBuilder.spawnSaddledHorse(w, 6.5, y, -2.5, "§cКонь Кавалерии 1921 §7[ПКМ: Поскакать]");
        ArenaBuilder.placeSingleRelicChest(w, new BlockPos(0, y, -14), ModItems.TNR_1921_DECREE, ModItems.MINUSINSK_KVASS);
        spawnStandardEraNpcs(w, y, TuvaEra.TNR_1921, 11, 10, 12, 10, "Командир Отряда 1921", "Делегат Съезда ТНР", "Повар Столовой 1921", "Курьер Республики", "§cЖитель ТНР 1921", 36, "Белогвардейский Агент");
    }

    private static void buildSovietTuva(ServerWorld w, int y) {
        Random rng = new Random(9370);
        ArenaBuilder.buildTuvanMountains(w, y, 76, 92, Blocks.STONE, Blocks.GRASS_BLOCK, Blocks.WHITE_CONCRETE, rng);
        ArenaBuilder.buildYeniseiRiver(w, y, -46, -60, 62, Blocks.SAND, Blocks.STONE_BRICKS, -24);

        ArenaBuilder.fill(w, -42, y - 1, -56, 44, y - 1, 32, Blocks.SMOOTH_STONE);
        ArenaBuilder.fill(w, -8,  y - 1, -56, 8,  y - 1, 58, Blocks.GRAY_CONCRETE);
        ArenaBuilder.fill(w, -42, y - 1, -24, 44, y - 1, -16, Blocks.GRAY_CONCRETE);
        for (int z = -54; z <= 52; z += 4) if (z < -24 || z > -16) ArenaBuilder.set(w, 0, y - 1, z, Blocks.WHITE_CONCRETE);

        ArenaBuilder.buildKhrushchyovka(w, -23, y, -42, true,  Blocks.YELLOW_TERRACOTTA, Blocks.TERRACOTTA);
        ArenaBuilder.buildKhrushchyovka(w,  23, y, -42, false, Blocks.SANDSTONE,         Blocks.TERRACOTTA);
        ArenaBuilder.buildKhrushchyovka(w, -23, y,  -2, true,  Blocks.YELLOW_TERRACOTTA, Blocks.BRICKS);
        ArenaBuilder.buildKhrushchyovka(w,  23, y,  -2, false, Blocks.SANDSTONE,         Blocks.BRICKS);
        ArenaBuilder.buildKhrushchyovka(w, -23, y,  22, true,  Blocks.YELLOW_TERRACOTTA, Blocks.TERRACOTTA);
        ArenaBuilder.buildKhrushchyovka(w,  23, y,  22, false, Blocks.YELLOW_TERRACOTTA, Blocks.TERRACOTTA);

        ArenaBuilder.buildModernCityBlock(w, -38, y, -4, 14, 12, 14, Blocks.RED_TERRACOTTA, Blocks.WHITE_CONCRETE);
        ArenaBuilder.spawnLabel(w, -37.5, y + 14.0, -3.5, "§c§l★ ДК СТРОИТЕЛЕЙ СОВЕТСКОЙ ТУВЫ ★");
        ArenaBuilder.buildModernCafe(w, 18, y, 8, "§e§l🍲 СОВЕТСКАЯ СТОЛОВАЯ №1 🍲", Blocks.WHITE_CONCRETE, Blocks.RED_CONCRETE);

        ArenaBuilder.fill(w, -14, y, -32, -14, y + 14, -32, Blocks.YELLOW_CONCRETE);
        ArenaBuilder.fill(w, -14, y + 14, -32, -8, y + 14, -32, Blocks.YELLOW_CONCRETE);
        ArenaBuilder.spawnLabel(w, -13.5, y + 3.0, -31.5, "§e✦ СТРОЙПЛОЩАДКА 1975 (Квест Столовой №1) ✦");

        ArenaBuilder.buildSleekStreetCar(w, -5, y, -36, Blocks.RED_CONCRETE, Blocks.BRICK_STAIRS, Blocks.BRICK_SLAB, true);
        ArenaBuilder.buildSleekStreetCar(w,  5, y, -10, Blocks.LIGHT_BLUE_CONCRETE, Blocks.QUARTZ_STAIRS, Blocks.QUARTZ_SLAB, false);
        ArenaBuilder.buildSleekStreetCar(w, -5, y,  14, Blocks.YELLOW_CONCRETE, Blocks.SANDSTONE_STAIRS, Blocks.SANDSTONE_SLAB, true);

        ArenaBuilder.buildUrbanDogParkPen(w, 36, y, 8, EntityType.WOLF, EntityType.CAT);
        ArenaBuilder.placeSingleRelicChest(w, new BlockPos(-36, y, -14), ModItems.SOVIET_BADGE, ModItems.MINUSINSK_LEMONADE);
        spawnStandardEraNpcs(w, y, TuvaEra.SOVIET_TUVA, 29, 29, 15, 29, "Старшина Милиции 1975", "Бригадир Стройки", "Повар Столовой №1", "Инженер-Строитель", "§fЖитель Советской Тувы", 35, "Фарцовщик 70-х");
    }

    private static void buildNinetiesKyzyl(ServerWorld w, int y) {
        Random rng = new Random(9490);
        ArenaBuilder.buildTuvanMountains(w, y, 76, 92, Blocks.STONE, Blocks.COARSE_DIRT, Blocks.GRAY_CONCRETE, rng);
        ArenaBuilder.buildYeniseiRiver(w, y, -46, -60, 62, Blocks.SAND, Blocks.STONE_BRICKS, -24);

        ArenaBuilder.fill(w, -42, y - 1, -56, 44, y - 1, 32, Blocks.POLISHED_ANDESITE);
        ArenaBuilder.fill(w, -8,  y - 1, -56, 8,  y - 1, 58, Blocks.GRAY_CONCRETE);
        ArenaBuilder.fill(w, -42, y - 1, -24, 44, y - 1, -16, Blocks.GRAY_CONCRETE);

        ArenaBuilder.buildKhrushchyovka(w, -23, y, -42, true,  Blocks.TERRACOTTA, Blocks.BRICKS);
        ArenaBuilder.buildKhrushchyovka(w,  23, y, -42, false, Blocks.YELLOW_TERRACOTTA, Blocks.TERRACOTTA);
        ArenaBuilder.buildKhrushchyovka(w, -23, y,  -2, true,  Blocks.SANDSTONE, Blocks.TERRACOTTA);
        ArenaBuilder.buildKhrushchyovka(w,  23, y,  -2, false, Blocks.YELLOW_TERRACOTTA, Blocks.BRICKS);
        ArenaBuilder.buildKhrushchyovka(w, -23, y,  22, true,  Blocks.TERRACOTTA, Blocks.BRICKS);
        ArenaBuilder.buildKhrushchyovka(w,  23, y,  22, false, Blocks.SANDSTONE, Blocks.TERRACOTTA);

        for (int kz : new int[]{-10, -2, 6}) {
            ArenaBuilder.fill(w, -17, y, kz - 2, -13, y + 3, kz + 2, kz == -2 ? Blocks.RED_CONCRETE : Blocks.BLUE_CONCRETE);
            ArenaBuilder.fill(w, -16, y, kz - 1, -14, y + 2, kz + 1, Blocks.AIR);
            ArenaBuilder.set(w, -13, y + 1, kz, Blocks.GLASS); ArenaBuilder.set(w, -15, y + 2, kz, Blocks.LANTERN);
        }
        ArenaBuilder.spawnLabel(w, -14.5, y + 4.8, -2.0, "§d✦ РЫНОК ЛАРЬКОВ 90-х (Квест Шашлычной) ✦");
        ArenaBuilder.buildModernCafe(w, 18, y, 8, "§c§l🍖 ШАШЛЫЧНАЯ 90-х 🍖", Blocks.BRICKS, Blocks.BLACK_CONCRETE);

        ArenaBuilder.buildSleekStreetCar(w, -5, y, -32, Blocks.BLACK_CONCRETE, Blocks.POLISHED_BLACKSTONE_STAIRS, Blocks.POLISHED_BLACKSTONE_SLAB, true);
        ArenaBuilder.buildSleekStreetCar(w,  5, y,  -8, Blocks.BLACK_CONCRETE, Blocks.POLISHED_BLACKSTONE_STAIRS, Blocks.POLISHED_BLACKSTONE_SLAB, false);
        ArenaBuilder.buildSleekStreetCar(w, -5, y,  14, Blocks.WHITE_CONCRETE, Blocks.QUARTZ_STAIRS, Blocks.QUARTZ_SLAB, true);

        ArenaBuilder.buildUrbanDogParkPen(w, 36, y, 8, EntityType.WOLF, EntityType.WOLF);
        ArenaBuilder.placeSingleRelicChest(w, new BlockPos(-15, y, 6), ModItems.CASSETTE_90S, ModItems.TUVA_SHAWARMA);
        spawnStandardEraNpcs(w, y, TuvaEra.NINETIES_KYZYL, 14, 17, 15, 16, "Оперативник 90-х", "Старожил Двора", "Хозяин Шашлычной", "Продавец Кассет", "§7Горожанин 90-х", 30, "Братва с Района 90-х");
    }

    private static void buildMoon2150(ServerWorld w, int y) {
        Random rng = new Random(9850);
        ArenaBuilder.buildTuvanMountains(w, y, 78, 94, Blocks.END_STONE, Blocks.LIGHT_GRAY_CONCRETE, Blocks.WHITE_CONCRETE, rng);

        ArenaBuilder.fill(w, -44, y - 1, -58, 44, y - 1, 36, Blocks.IRON_BLOCK);
        ArenaBuilder.fill(w, -9,  y - 1, -58, 9,  y - 1, 64, Blocks.GRAY_CONCRETE);
        for (int z = -56; z <= 58; z += 4) {
            ArenaBuilder.set(w, -9, y - 1, z, Blocks.SEA_LANTERN); ArenaBuilder.set(w, 9, y - 1, z, Blocks.SEA_LANTERN);
            ArenaBuilder.set(w,  0, y - 1, z, Blocks.LIGHT_BLUE_CONCRETE);
        }

        int[][] domes = {{-24,-42},{24,-42},{-24,-14},{24,-14},{-24,14},{24,18}};
        for (int i = 0; i < domes.length; i++) buildLunarDome(w, domes[i][0], y, domes[i][1], i == 4);
        ArenaBuilder.spawnLabel(w, -23.5, y + 10.5, 14.5, "§b§l🚀 КОСМО-БАР «ОРБИТА-ТЫВА» 🚀");

        ArenaBuilder.fill(w, -5, y, -50, 5, y, -42, Blocks.IRON_BLOCK);
        ArenaBuilder.fill(w, -2, y + 1, -48, 2, y + 18, -44, Blocks.WHITE_CONCRETE);
        ArenaBuilder.fill(w, -1, y + 19, -47, 1, y + 24, -45, Blocks.RED_CONCRETE);
        ArenaBuilder.set(w, 0, y + 25, -46, Blocks.SEA_LANTERN);
        ArenaBuilder.spawnLabel(w, 0.5, y + 4.5, -41.5, "§b✦ СТАРТОВЫЙ СТОЛ РАКЕТЫ «САЯНЫ-М» (Квест Космо-Бара) ✦");

        ArenaBuilder.buildSleekHoverCar(w, -5, y + 8,  -28, Blocks.WHITE_CONCRETE, Blocks.QUARTZ_STAIRS, Blocks.LIGHT_BLUE_CONCRETE, Blocks.SEA_LANTERN, true);
        ArenaBuilder.buildSleekHoverCar(w,  5, y + 11,  -8, Blocks.WHITE_CONCRETE, Blocks.QUARTZ_STAIRS, Blocks.ORANGE_CONCRETE,     Blocks.SEA_LANTERN, false);
        ArenaBuilder.buildSleekHoverCar(w, -6, y + 14,  12, Blocks.WHITE_CONCRETE, Blocks.QUARTZ_STAIRS, Blocks.CYAN_CONCRETE,       Blocks.SEA_LANTERN, true);
        ArenaBuilder.buildSleekHoverCar(w,  6, y + 10, -40, Blocks.WHITE_CONCRETE, Blocks.QUARTZ_STAIRS, Blocks.LIGHT_BLUE_CONCRETE, Blocks.SEA_LANTERN, false);

        ArenaBuilder.buildCyberBioDomePen(w, 36, y, 4, EntityType.CAT, EntityType.WOLF);
        ArenaBuilder.placeSingleRelicChest(w, new BlockPos(-24, y, -42), ModItems.LUNAR_CRYSTAL, ModItems.SAYANSKY_ENERGY);
        spawnStandardEraNpcs(w, y, TuvaEra.MOON_2150, 31, 31, 21, 31, "Командор Луны-2150", "Астрофизик «Саян»", "Космо-Бариста", "Инженер-Космонавт", "§bКолонист Луны-2150", 36, "Орбитальный Саботажник");
    }

    private static void buildTimeCrash2200(ServerWorld w, int y) {
        Random rng = new Random(9920);
        ArenaBuilder.buildTuvanMountains(w, y, 78, 94, Blocks.OBSIDIAN, Blocks.PURPLE_CONCRETE, Blocks.AMETHYST_BLOCK, rng);

        ArenaBuilder.fill(w, -44, y - 1, -58, 44, y - 1, 36, Blocks.POLISHED_BLACKSTONE);
        ArenaBuilder.fill(w, -9,  y - 1, -58, 9,  y - 1, 64, Blocks.OBSIDIAN);
        for (int z = -56; z <= 58; z += 4) {
            ArenaBuilder.set(w, -9, y - 1, z, Blocks.AMETHYST_BLOCK); ArenaBuilder.set(w, 9, y - 1, z, Blocks.AMETHYST_BLOCK);
            ArenaBuilder.set(w,  0, y - 1, z, Blocks.SEA_LANTERN);
        }

        ArenaBuilder.buildCyberBrutalistTower(w, -24, y, -44, 14, 30, 12, Blocks.PURPLE_STAINED_GLASS);
        ArenaBuilder.buildCyberBrutalistTower(w,  24, y, -44, 14, 34, 12, Blocks.MAGENTA_STAINED_GLASS);
        ArenaBuilder.buildCyberBrutalistTower(w, -24, y, -16, 14, 26, 12, Blocks.CYAN_STAINED_GLASS);
        ArenaBuilder.buildCyberBrutalistTower(w,  24, y, -16, 14, 28, 12, Blocks.PURPLE_STAINED_GLASS);
        ArenaBuilder.buildCyberBrutalistTower(w, -24, y,  14, 14, 24, 12, Blocks.MAGENTA_STAINED_GLASS);
        ArenaBuilder.buildCyberBrutalistTower(w,  24, y,  16, 14, 26, 12, Blocks.CYAN_STAINED_GLASS);

        ArenaBuilder.buildModernCafe(w, 16, y, 4, "§d§l⏳ ХРОНО-КАФЕ «ВНЕ ВРЕМЕНИ» ⏳", Blocks.POLISHED_BLACKSTONE, Blocks.AMETHYST_BLOCK);
        ArenaBuilder.fill(w, -3, y, -45, 3, y, -39, Blocks.AMETHYST_BLOCK);
        ArenaBuilder.set(w, 0, y + 1, -42, Blocks.BEACON);
        ArenaBuilder.spawnLabel(w, 0.5, y + 4.0, -41.5, "§d✦ ХРОНО-СТАБИЛИЗАТОР (Квест Хроно-Кафе) ✦");

        for (int i = 0; i < 8; i++) {
            double ang = i * Math.PI * 0.25;
            int fx = (int) Math.round(Math.cos(ang) * 28.0), fz = -12 + (int) Math.round(Math.sin(ang) * 28.0);
            ArenaBuilder.fill(w, fx - 1, y + 16 + (i % 3) * 3, fz - 1, fx + 1, y + 18 + (i % 3) * 3, fz + 1, Blocks.AMETHYST_BLOCK);
        }

        ArenaBuilder.buildCyberBioDomePen(w, -36, y, 4, EntityType.WOLF, EntityType.CAT);
        ArenaBuilder.placeSingleRelicChest(w, new BlockPos(-24, y, -16), ModItems.CHRONO_SPHERE, ModItems.SAYANSKY_ENERGY);
        spawnStandardEraNpcs(w, y, TuvaEra.TIME_CRASH_2200, 32, 32, 21, 32, "Страж Времени 2200", "Архитектор Хроноса", "Хроно-Бариста", "Путник Будущего", "§dБеженец Времени", 37, "Фанатик Разлома");
    }

    private static void buildInterdimensionalVoid(ServerWorld w, int y) {
        for (int dx = -34; dx <= 34; dx++) for (int dz = -34; dz <= 34; dz++) {
            int d2 = dx * dx + dz * dz;
            if (d2 <= 34 * 34) {
                Block floor = (d2 > 31 * 31) ? Blocks.CRYING_OBSIDIAN : (((dx + dz) % 8 == 0) ? Blocks.AMETHYST_BLOCK : (d2 <= 16 ? Blocks.GOLD_BLOCK : Blocks.POLISHED_BLACKSTONE));
                ArenaBuilder.set(w, dx, y - 1, dz, floor);
                for (int h = 0; h < 12; h++) ArenaBuilder.set(w, dx, y + h, dz, Blocks.AIR);
            }
            if (d2 >= 32 * 32 && d2 <= 33 * 33 && ((dx + dz) % 2 == 0)) ArenaBuilder.set(w, dx, y, dz, Blocks.AMETHYST_BLOCK);
        }
        ArenaBuilder.set(w, 0, y, 0, Blocks.BEACON);
        ArenaBuilder.spawnLabel(w, 0.5, y + 3.2, 0.5, "§f§l⏳ СЛОМАННЫЕ ЧАСЫ ВРЕМЕНИ — ВЫЖИВИТЕ 10 ВОЛН ВСЕХ ЭПОХ! ⏳");

        // Floating era debris chunks hovering in the void around the arena!
        ArenaBuilder.fill(w, -48, y + 7, -14, -40, y + 7, -6, Blocks.RED_SANDSTONE);
        ArenaBuilder.buildYurt(w, -44, y + 8, -10, Blocks.WHITE_WOOL, Blocks.GOLD_BLOCK, false);
        ArenaBuilder.fill(w, 40, y + 9, -12, 48, y + 9, -4, Blocks.GRAY_CONCRETE);
        ArenaBuilder.fill(w, 41, y + 10, -11, 47, y + 18, -5, Blocks.YELLOW_TERRACOTTA);
        ArenaBuilder.fill(w, 40, y + 12, -10, 40, y + 13, -6, Blocks.GREEN_CONCRETE);
        ArenaBuilder.fill(w, -5, y + 10, -50, 5, y + 26, -42, Blocks.DEEPSLATE_TILES);
        ArenaBuilder.fill(w, -1, y + 12, -41, 1, y + 24, -41, Blocks.CYAN_STAINED_GLASS);
        ArenaBuilder.fill(w, 36, y + 8, 28, 44, y + 8, 36, Blocks.GOLD_BLOCK);
        ArenaBuilder.fill(w, 39, y + 9, 31, 41, y + 20, 33, Blocks.QUARTZ_PILLAR);
        ArenaBuilder.fill(w, -44, y + 9, 28, -36, y + 9, 36, Blocks.IRON_BLOCK);
        ArenaBuilder.fill(w, -42, y + 10, 30, -38, y + 14, 34, Blocks.LIGHT_BLUE_STAINED_GLASS);

        for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
            int d2 = dx*dx + dz*dz;
            if (d2 >= 25 && d2 <= 36) ArenaBuilder.set(w, dx, y + 28, dz, Blocks.GOLD_BLOCK);
            else if (d2 < 25 && (dx == 0 || dz == 0)) ArenaBuilder.set(w, dx, y + 28, dz, Blocks.SEA_LANTERN);
        }

        ArenaBuilder.placeSupplyChest(w, new BlockPos(-4, y, -4),
                new ItemStack(ModItems.THUNDER_VAJRA, 3), new ItemStack(ModItems.MOON_RAILGUN, 3),
                new ItemStack(Items.GOLDEN_APPLE, 12), new ItemStack(ModItems.TUVA_BUUZA, 12), new ItemStack(ModItems.SAYANSKY_ENERGY, 12));
        ArenaBuilder.placeSupplyChest(w, new BlockPos(4, y, -4),
                new ItemStack(ModItems.CELESTIAL_GUARDIAN_HELMET, 3), new ItemStack(ModItems.CELESTIAL_GUARDIAN_CHESTPLATE, 3),
                new ItemStack(ModItems.CELESTIAL_GUARDIAN_LEGGINGS, 3), new ItemStack(ModItems.CELESTIAL_GUARDIAN_BOOTS, 3));
        ArenaBuilder.spawnStoryNpc(w, 0.5, y, -8.5, 32, "void_commander", "§d§lХранитель Разбитых Часов §7[ПКМ: Начать 10 волн!]");
    }

    private static void buildHunterChum(ServerWorld w, int cx, int y, int cz, boolean isCafe) {
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            int d2 = dx * dx + dz * dz;
            if (d2 <= 10) ArenaBuilder.set(w, cx + dx, y - 1, cz + dz, Blocks.COARSE_DIRT);
            if (d2 >= 7 && d2 <= 11) { ArenaBuilder.set(w, cx + dx, y, cz + dz, Blocks.BROWN_WOOL); ArenaBuilder.set(w, cx + dx, y + 1, cz + dz, Blocks.BROWN_WOOL); }
            if (d2 >= 3 && d2 <= 7) ArenaBuilder.set(w, cx + dx, y + 2, cz + dz, Blocks.BROWN_TERRACOTTA);
            if (d2 <= 3) ArenaBuilder.set(w, cx + dx, y + 3, cz + dz, Blocks.SPRUCE_LOG);
        }
        ArenaBuilder.set(w, cx, y, cz + 3, Blocks.AIR); ArenaBuilder.set(w, cx, y + 1, cz + 3, Blocks.AIR);
        ArenaBuilder.set(w, cx, y, cz, Blocks.CAMPFIRE);
        ArenaBuilder.set(w, cx - 2, y, cz, isCafe ? Blocks.SMOKER : Blocks.HAY_BLOCK);
        ArenaBuilder.set(w, cx + 2, y, cz, Blocks.BARREL);
        ArenaBuilder.set(w, cx - 1, y, cz - 1, Blocks.BROWN_CARPET); ArenaBuilder.set(w, cx + 1, y, cz - 1, Blocks.ORANGE_CARPET);
    }

    private static void buildLunarDome(ServerWorld w, int cx, int y, int cz, boolean isCafe) {
        for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
            int d2 = dx * dx + dz * dz;
            if (d2 <= 36) ArenaBuilder.set(w, cx + dx, y - 1, cz + dz, Blocks.SMOOTH_QUARTZ);
            if (d2 >= 28 && d2 <= 38) for (int h = 0; h < 4; h++) ArenaBuilder.set(w, cx + dx, y + h, cz + dz, h == 0 ? Blocks.IRON_BLOCK : Blocks.LIGHT_BLUE_STAINED_GLASS);
            if (d2 >= 16 && d2 <= 29) ArenaBuilder.set(w, cx + dx, y + 4, cz + dz, Blocks.LIGHT_BLUE_STAINED_GLASS);
            if (d2 <= 18) ArenaBuilder.set(w, cx + dx, y + 5, cz + dz, Blocks.WHITE_STAINED_GLASS);
        }
        ArenaBuilder.fill(w, cx - 1, y, cz + 6, cx + 1, y + 2, cz + 6, Blocks.AIR);
        ArenaBuilder.set(w, cx, y + 4, cz, Blocks.SEA_LANTERN);
        ArenaBuilder.fill(w, cx - 2, y, cz - 3, cx + 2, y, cz - 3, Blocks.QUARTZ_SLAB);
        ArenaBuilder.set(w, cx - 3, y, cz - 2, isCafe ? Blocks.SMOKER : Blocks.CRAFTING_TABLE);
        ArenaBuilder.set(w, cx + 3, y, cz - 2, Blocks.CAULDRON);
    }

    private static void spawnStandardEraNpcs(ServerWorld w, int y, TuvaEra era,
                                             int cmdSkin, int elderSkin, int cafeSkin, int citizenSkin,
                                             String cmdName, String elderName, String cafeName, String helperName,
                                             String citizenName, int negSkin, String negName) {
        ArenaBuilder.spawnStoryNpc(w, 4.5,   y, 12.5, cmdSkin,     "generic_cmd_" + era.index,   "§c§l" + cmdName + " §7[ПКМ: Оружие и Волны]");
        ArenaBuilder.spawnStoryNpc(w, -4.5,  y, -2.5, elderSkin,   "generic_elder_" + era.index, "§6§l" + elderName + " §7[ПКМ: Ритуал]");
        ArenaBuilder.spawnStoryNpc(w, 12.5,  y, 7.5,  cafeSkin,    "generic_cafe_" + era.index,  "§e§l" + cafeName + " §7[ПКМ: Обед и Броня]");
        ArenaBuilder.spawnStoryNpc(w, -8.5,  y, -4.5, citizenSkin, "generic_help_" + era.index,  "§a§l" + helperName + " §7[ПКМ: Поручение]");
        ArenaBuilder.spawnStoryNpc(w, -4.5,  y, 6.5,  33, "civ_positive_musician", "§b♫ Уличный Музыкант (Позитивный) §7[ПКМ]");
        ArenaBuilder.spawnStoryNpc(w,  8.5,  y, -8.5, 34, "civ_positive_scholar",  "§a✦ Добрый Мудрец (Позитивный) §7[ПКМ]");
        ArenaBuilder.buildEraShop(w, -16, y, 14, era.index, "МАГАЗИН ЭПОХИ " + era.index);
        ArenaBuilder.spawnStoryNpc(w, -10.5, y, 10.5, negSkin, "civ_negative_" + era.index, "§4☠ " + negName + " (Негативный!) §7[ПКМ]");
        ArenaBuilder.spawnEraCitizens(w, y, citizenSkin, "ambient_generic_" + era.index,
                new double[][]{{-10, -14}, {10, -14}, {-12, 2}, {12, 2}, {-6, -16}, {6, -16}}, citizenName);
    }
}

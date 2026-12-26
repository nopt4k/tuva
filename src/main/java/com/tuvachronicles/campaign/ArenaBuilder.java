package com.tuvachronicles.campaign;

import com.tuvachronicles.entity.BipedalDogEntity;
import com.tuvachronicles.entity.ModEntities;
import com.tuvachronicles.entity.StoryNpcEntity;
import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

/**
 * Procedurally constructs recognizable landmarks, chests, Minusinsk drink kiosks,
 * Shanghai-2099 Mega-Building, and the Starter House with the Time Watch chest!
 */
public class ArenaBuilder {

    public static BlockPos buildStarterHouse(ServerWorld world, BlockPos origin) {
        int ox = origin.getX();
        int oy = origin.getY();
        int oz = origin.getZ();

        // Clear & build cozy 9x6x9 wooden cabin
        fill(world, ox - 5, oy - 1, oz - 5, ox + 5, oy - 1, oz + 5, Blocks.OAK_PLANKS);
        fill(world, ox - 4, oy, oz - 4, ox + 4, oy + 5, oz + 4, Blocks.AIR);

        // Walls
        for (int y = oy; y <= oy + 3; y++) {
            for (int x = ox - 4; x <= ox + 4; x++) {
                set(world, x, y, oz - 4, Blocks.SPRUCE_PLANKS);
                set(world, x, y, oz + 4, Blocks.SPRUCE_PLANKS);
            }
            for (int z = oz - 4; z <= oz + 4; z++) {
                set(world, ox - 4, y, z, Blocks.SPRUCE_PLANKS);
                set(world, ox + 4, y, z, Blocks.SPRUCE_PLANKS);
            }
        }
        // Corner logs
        for (int y = oy; y <= oy + 4; y++) {
            set(world, ox - 4, y, oz - 4, Blocks.SPRUCE_LOG);
            set(world, ox + 4, y, oz - 4, Blocks.SPRUCE_LOG);
            set(world, ox - 4, y, oz + 4, Blocks.SPRUCE_LOG);
            set(world, ox + 4, y, oz + 4, Blocks.SPRUCE_LOG);
        }
        // Roof
        fill(world, ox - 5, oy + 4, oz - 5, ox + 5, oy + 4, oz + 5, Blocks.DARK_OAK_PLANKS);
        fill(world, ox - 4, oy + 5, oz - 4, ox + 4, oy + 5, oz + 4, Blocks.DARK_OAK_SLAB);

        // Windows & doorway
        set(world, ox, oy, oz + 4, Blocks.AIR);
        set(world, ox, oy + 1, oz + 4, Blocks.AIR);
        set(world, ox - 2, oy + 1, oz + 4, Blocks.GLASS_PANE);
        set(world, ox + 2, oy + 1, oz + 4, Blocks.GLASS_PANE);
        set(world, ox - 4, oy + 1, oz, Blocks.GLASS_PANE);
        set(world, ox + 4, oy + 1, oz, Blocks.GLASS_PANE);

        // Interior lanterns & carpet
        set(world, ox - 3, oy + 3, oz - 3, Blocks.LANTERN);
        set(world, ox + 3, oy + 3, oz - 3, Blocks.LANTERN);
        set(world, ox - 3, oy + 3, oz + 3, Blocks.LANTERN);
        set(world, ox + 3, oy + 3, oz + 3, Blocks.LANTERN);
        fill(world, ox - 2, oy, oz - 1, ox + 2, oy, oz + 1, Blocks.RED_CARPET);

        // THE MYSTERIOUS CHEST with the Time Watch + 3-player starter kit!
        BlockPos chestPos = new BlockPos(ox, oy, oz - 3);
        set(world, chestPos.getX(), chestPos.getY(), chestPos.getZ(), Blocks.CHEST);
        BlockEntity be = world.getBlockEntity(chestPos);
        if (be instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(ModItems.TIME_WATCH, 1));
            chest.setStack(1, new ItemStack(ModItems.SCYTHIAN_BOW, 3));
            chest.setStack(2, new ItemStack(ModItems.NOMAD_SABER, 3));
            chest.setStack(3, new ItemStack(Items.SHIELD, 3));
            chest.setStack(4, new ItemStack(ModItems.MINUSINSK_LEMONADE, 6));
            chest.setStack(5, new ItemStack(ModItems.MINUSINSK_KVASS, 6));
            chest.setStack(6, new ItemStack(Items.COOKED_BEEF, 24));
            chest.setStack(7, new ItemStack(Items.IRON_CHESTPLATE, 3));
            chest.setStack(8, new ItemStack(Items.IRON_LEGGINGS, 3));
            chest.setStack(9, new ItemStack(ModItems.TUVA_MUSIC_PLAYER, 1));
            chest.setStack(10, new ItemStack(ModItems.BEAR_PAW, 3));
            chest.setStack(11, new ItemStack(ModItems.SHAMAN_DRUM, 1));
            chest.setStack(12, new ItemStack(ModItems.KHOOMEI_TALISMAN, 1));
        }

        spawnLabel(world, ox + 0.5, oy + 1.3, oz - 2.5, "§6§l✦ СУНДУК ДОМА: ЧАСЫ ВРЕМЕНИ И ТУВИНСКИЙ ПЛЕЕР! ✦");
        spawnStoryNpc(world, ox + 2.5, oy, oz - 2.0, 1, "home_keeper", "§6§lДедушка-Хранитель §7[ПКМ: Диалог]");
        return new BlockPos(ox, oy, oz);
    }

    public static void buildEraArena(ServerWorld world, TuvaEra era) {
        int y = 64; // Flat surface of custom dimensions
        switch (era) {
            case SCYTHIAN -> buildScythianKurgan(world, y);
            case MONGOL -> buildMongolCamp(world, y);
            case BELOTSARSK_1914 -> buildBelotsarsk1914(world, y);
            case FRONT_1941 -> buildFront1941(world, y);
            case MODERN_KYZYL -> buildModernKyzyl(world, y);
            case DOG_EMPIRE -> buildDogEmpire(world, y);
            case SHANGHAI_2099 -> buildShanghaiMegaBuilding(world, y);
            case THUNDER_RIFT -> buildThunderRiftArena(world, y);
            default -> {}
        }
    }

    private static void buildScythianKurgan(ServerWorld world, int y) {
        // Golden Kurgan Arzhaan mound at z = 24
        for (int r = 10; r >= 2; r -= 2) {
            int dy = (10 - r) / 2;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz <= r * r) {
                        Block b = (dy == 4 && Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? Blocks.GOLD_BLOCK : Blocks.COBBLESTONE;
                        set(world, dx, y + dy, 24 + dz, b);
                    }
                }
            }
        }
        // Standing steppe stones & campfires
        for (int i = -18; i <= 18; i += 6) {
            for (int h = 0; h < 3; h++) set(world, i, y + h, -10, Blocks.MOSSY_COBBLESTONE);
            set(world, i, y + 3, -10, Blocks.CAMPFIRE);
        }
        spawnLabel(world, 0.5, y + 6.5, 24.5, "§6§lКУРГАН АРЖААН — СКИФСКАЯ ЭПОХА");
        spawnStoryNpc(world, -4.5, y, 2.5, 1, "scythian_elder", "§6§lСкифский Старейшина §7[ПКМ]");
        buildOvaaAltar(world, 6, y, 4);
        placeRelicChests(world, y, ModItems.SCYTHIAN_GOLD, ModItems.MINUSINSK_LEMONADE,
                new BlockPos(-16, y, 16), new BlockPos(16, y, 18), new BlockPos(0, y + 5, 24));
    }

    private static void buildMongolCamp(ServerWorld world, int y) {
        // 3 Steppe Yurts
        buildYurt(world, -16, y, 18);
        buildYurt(world, 16, y, 18);
        buildYurt(world, 0, y, 30);
        spawnLabel(world, 0.5, y + 6.5, 30.5, "§b§lХАНСКАЯ СТАВКА — КАГАНАТЫ И ОРДА");
        spawnStoryNpc(world, -4.5, y, 2.5, 0, "tuva_shaman", "§d§lВеликий Шаман Тывы §7[ПКМ: Шаманизм]");
        buildOvaaAltar(world, 5, y, 4);
        placeRelicChests(world, y, ModItems.HORDE_SCROLL, ModItems.MINUSINSK_KVASS,
                new BlockPos(-16, y, 18), new BlockPos(16, y, 18), new BlockPos(0, y, 30));
    }

    private static void buildYurt(ServerWorld world, int cx, int y, int cz) {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 >= 7 && d2 <= 12) {
                    for (int h = 0; h < 3; h++) set(world, cx + dx, y + h, cz + dz, Blocks.WHITE_WOOL);
                }
                if (d2 <= 10) set(world, cx + dx, y + 3, cz + dz, Blocks.LIGHT_GRAY_WOOL);
                if (d2 <= 4) set(world, cx + dx, y + 4, cz + dz, Blocks.RED_WOOL);
            }
        }
        set(world, cx, y, cz - 3, Blocks.AIR);
        set(world, cx, y + 1, cz - 3, Blocks.AIR);
        set(world, cx, y + 2, cz, Blocks.LANTERN);
    }

    private static void buildBelotsarsk1914(ServerWorld world, int y) {
        // Dirt convoy road & wooden supply wagon
        fill(world, -4, y - 1, -8, 4, y - 1, 34, Blocks.DIRT_PATH);
        fill(world, -2, y, 12, 2, y, 18, Blocks.OAK_PLANKS);
        fill(world, -2, y + 1, 13, 2, y + 2, 17, Blocks.WHITE_WOOL);
        set(world, -2, y, 12, Blocks.DARK_OAK_LOG);
        set(world, 2, y, 12, Blocks.DARK_OAK_LOG);
        set(world, -2, y, 18, Blocks.DARK_OAK_LOG);
        set(world, 2, y, 18, Blocks.DARK_OAK_LOG);

        // Spruce taiga trees around clearing
        int[][] trees = {{-14, 8}, {-18, 22}, {15, 10}, {19, 25}, {-12, 32}, {13, 30}};
        for (int[] t : trees) {
            for (int h = 0; h < 6; h++) set(world, t[0], y + h, t[1], Blocks.SPRUCE_LOG);
            fill(world, t[0] - 2, y + 3, t[1] - 2, t[0] + 2, y + 5, t[1] + 2, Blocks.SPRUCE_LEAVES);
            set(world, t[0], y + 6, t[1], Blocks.SPRUCE_LEAVES);
        }
        spawnLabel(world, 0.5, y + 4.2, 15.5, "§e§lОБОЗ НА БЕЛОЦАРСК — 1914 ГОД");
        spawnStoryNpc(world, -4.5, y, 2.5, 2, "guide_1914", "§e§lПроводник Обоза 1914 §7[ПКМ]");
        placeRelicChests(world, y, ModItems.BELOTSARSK_DISPATCH, ModItems.REVOLVER_1914,
                new BlockPos(0, y + 1, 15), new BlockPos(-14, y, 22), new BlockPos(14, y, 24));
    }

    private static void buildFront1941(ServerWorld world, int y) {
        // Sandbag trenches & pillbox bunker
        fill(world, -16, y, 8, 16, y + 1, 8, Blocks.COBBLESTONE_WALL);
        fill(world, -16, y, 18, 16, y + 1, 18, Blocks.SANDSTONE);
        fill(world, -16, y + 2, 18, 16, y + 2, 18, Blocks.IRON_BARS);

        // Concrete bunker at z = 28
        fill(world, -5, y, 26, 5, y + 3, 32, Blocks.STONE_BRICKS);
        fill(world, -4, y, 27, 4, y + 2, 31, Blocks.AIR);
        fill(world, -3, y + 1, 26, 3, y + 1, 26, Blocks.AIR); // firing slit
        set(world, 0, y + 2, 29, Blocks.LANTERN);

        spawnLabel(world, 0.5, y + 5.0, 28.5, "§c§lФРОНТ ТНР 1941–1944 • ДЕРЖИТЕ ОБОРОНУ!");
        spawnStoryNpc(world, -4.5, y, 2.5, 2, "commissar_1941", "§a§lКомиссар ТНР 1941 §7[ПКМ]");
        placeRelicChests(world, y, ModItems.FRONTLINE_AMMO, ModItems.MOSIN_RIFLE,
                new BlockPos(-12, y, 9), new BlockPos(12, y, 9), new BlockPos(0, y, 29));
    }

    private static void buildModernKyzyl(ServerWorld world, int y) {
        // Paved stone plaza
        fill(world, -22, y - 1, -12, 22, y - 1, 34, Blocks.SMOOTH_STONE);
        fill(world, -6, y - 1, 10, 6, y - 1, 22, Blocks.POLISHED_ANDESITE);

        // Golden "Центр Азии" Obelisk Monument at (0, y, 16)
        fill(world, -3, y, 13, 3, y, 19, Blocks.QUARTZ_BLOCK);
        fill(world, -2, y + 1, 14, 2, y + 1, 18, Blocks.GOLD_BLOCK);
        for (int h = 2; h <= 14; h++) {
            set(world, 0, y + h, 16, Blocks.GOLD_BLOCK);
            if (h < 8) {
                set(world, -1, y + h, 16, Blocks.QUARTZ_PILLAR);
                set(world, 1, y + h, 16, Blocks.QUARTZ_PILLAR);
            }
        }
        set(world, 0, y + 15, 16, Blocks.SEA_LANTERN);
        spawnLabel(world, 0.5, y + 16.8, 16.5, "§6§l★ ОБЕЛИСК «ЦЕНТР АЗИИ» — КЫЗЫЛ ★");

        // MINUSINSK DRINKS KIOSK at (-14, y, 10)!
        fill(world, -17, y, 7, -11, y + 3, 13, Blocks.BLUE_CONCRETE);
        fill(world, -16, y, 8, -12, y + 2, 12, Blocks.AIR);
        fill(world, -16, y + 1, 7, -12, y + 2, 7, Blocks.GLASS);
        fill(world, -17, y + 4, 7, -11, y + 4, 13, Blocks.YELLOW_CONCRETE);
        set(world, -14, y + 2, 10, Blocks.SEA_LANTERN);
        spawnLabel(world, -14.0, y + 5.2, 10.0, "§e§l🥤 ЛАРЁК: НАПИТКИ ИЗ МИНУСИНСКА 🥤");
        spawnStoryNpc(world, -10.0, y, 8.5, 3, "minusinsk_vendor", "§b§lПродавец «Минусинск» §7[ПКМ]");
        buildOvaaAltar(world, 10, y, 4);

        BlockPos kioskChest = new BlockPos(-14, y, 8);
        set(world, kioskChest.getX(), kioskChest.getY(), kioskChest.getZ(), Blocks.CHEST);
        if (world.getBlockEntity(kioskChest) instanceof ChestBlockEntity c) {
            c.setStack(0, new ItemStack(ModItems.MINUSINSK_LEMONADE, 12));
            c.setStack(1, new ItemStack(ModItems.MINUSINSK_KVASS, 12));
            c.setStack(2, new ItemStack(ModItems.MINUSINSK_TARKHUN, 12));
            c.setStack(3, new ItemStack(ModItems.MINUSINSK_BAIKAL, 12));
            c.setStack(4, new ItemStack(ModItems.SAYANSKY_ENERGY, 12));
            c.setStack(5, new ItemStack(ModItems.TUVA_SHAWARMA, 1));
        }

        // Spawn 4 Friendly Talking Sentient Tuva Dogs on the plaza!
        int[][] dogSpots = {{-4, 10}, {4, 10}, {-6, 18}, {6, 18}};
        String[] dogNames = {"§eПёс-Философ", "§eСтарший Пёс Кызыла", "§eПёс-Экономист", "§eУчёный Пёс Тывы"};
        for (int i = 0; i < dogSpots.length; i++) {
            BipedalDogEntity dog = ModEntities.BIPEDAL_DOG.create(world);
            if (dog != null) {
                dog.configure(BipedalDogEntity.VAR_FRIENDLY_TUVA, 1.0f, 100.0, 1.0, 0.24);
                dog.setCustomName(Text.literal(dogNames[i]));
                dog.setCustomNameVisible(true);
                dog.setPersistent();
                dog.refreshPositionAndAngles(dogSpots[i][0] + 0.5, y, dogSpots[i][1] + 0.5, 180f, 0f);
                world.spawnEntity(dog);
            }
        }

        placeRelicChests(world, y, ModItems.TUVA_SHAWARMA, ModItems.MINUSINSK_TARKHUN,
                new BlockPos(14, y, 8), new BlockPos(14, y, 22), new BlockPos(-12, y, 24));
    }

    private static void buildDogEmpire(ServerWorld world, int y) {
        // Majestic Golden & Crimson Imperial Plaza of Superpower Tuva!
        fill(world, -24, y - 1, -10, 24, y - 1, 38, Blocks.RED_SANDSTONE);
        fill(world, -4, y - 1, -6, 4, y - 1, 34, Blocks.GOLD_BLOCK);

        // Imperial Pillars along the grand avenue
        for (int z = 4; z <= 28; z += 8) {
            for (int h = 0; h < 9; h++) {
                set(world, -10, y + h, z, h % 2 == 0 ? Blocks.GOLD_BLOCK : Blocks.RED_NETHER_BRICKS);
                set(world, 10, y + h, z, h % 2 == 0 ? Blocks.GOLD_BLOCK : Blocks.RED_NETHER_BRICKS);
            }
            set(world, -10, y + 9, z, Blocks.GLOWSTONE);
            set(world, 10, y + 9, z, Blocks.GLOWSTONE);
        }

        // Giant Golden Throne & Dog Citadel Archway at z = 32
        fill(world, -8, y, 30, 8, y + 1, 36, Blocks.GOLD_BLOCK);
        fill(world, -6, y + 2, 34, 6, y + 10, 36, Blocks.RED_CONCRETE);
        fill(world, -2, y + 2, 33, 2, y + 5, 34, Blocks.GOLD_BLOCK);
        spawnLabel(world, 0.5, y + 12.0, 33.5, "§6§l👑 ВЕЛИКАЯ ИМПЕРИЯ ТЫВЫ — ПЛАНЕТА ПОД ВЛАСТЬЮ ПСОВ! 👑");
        spawnStoryNpc(world, -5.0, y, 2.5, 1, "dog_empire_envoy", "§6§lПосол Империи Тывы §7[ПКМ]");
        buildOvaaAltar(world, 6, y, 3);

        placeRelicChests(world, y, ModItems.IMPERIAL_DECREE, ModItems.MINUSINSK_BAIKAL,
                new BlockPos(-14, y, 12), new BlockPos(14, y, 12), new BlockPos(0, y + 2, 32));
    }

    private static void buildShanghaiMegaBuilding(ServerWorld world, int y) {
        // Neon boulevard leading straight into the GIANT SHANGHAI-2099 MEGA-BUILDING!
        fill(world, -10, y - 1, -10, 10, y - 1, 14, Blocks.BLACK_CONCRETE);
        for (int z = -8; z <= 12; z += 4) {
            set(world, -6, y - 1, z, Blocks.SEA_LANTERN);
            set(world, 6, y - 1, z, Blocks.SEA_LANTERN);
        }

        // Massive towering Mega-Building from z = 14 to z = 48, x = -18 to 18, height = 22 blocks!
        fill(world, -18, y - 1, 14, 18, y - 1, 48, Blocks.POLISHED_BLACKSTONE);
        // Outer walls
        for (int h = 0; h <= 22; h++) {
            Block wallBlock = (h % 5 == 0) ? Blocks.MAGENTA_STAINED_GLASS : (h % 5 == 2 ? Blocks.CYAN_STAINED_GLASS : Blocks.OBSIDIAN);
            for (int x = -18; x <= 18; x++) {
                set(world, x, y + h, 14, wallBlock);
                set(world, x, y + h, 48, wallBlock);
            }
            for (int z = 14; z <= 48; z++) {
                set(world, -18, y + h, z, wallBlock);
                set(world, 18, y + h, z, wallBlock);
            }
        }
        // Roof with neon grid
        fill(world, -18, y + 22, 14, 18, y + 22, 48, Blocks.BLACK_CONCRETE);
        fill(world, -14, y + 22, 18, 14, y + 22, 44, Blocks.SEA_LANTERN);

        // Huge open grand entrance portal into the Mega-Building (z = 14, x = -4..4, y..y+7)
        fill(world, -4, y, 14, 4, y + 7, 14, Blocks.AIR);
        for (int h = 0; h <= 8; h++) {
            set(world, -5, y + h, 13, Blocks.LIGHT_BLUE_CONCRETE);
            set(world, 5, y + h, 13, Blocks.MAGENTA_CONCRETE);
        }
        fill(world, -5, y + 8, 13, 5, y + 8, 13, Blocks.SEA_LANTERN);

        // Interior glowing cyberpunk pillars
        for (int px : new int[]{-10, 10}) {
            for (int pz : new int[]{22, 34, 42}) {
                for (int h = 0; h < 21; h++) {
                    set(world, px, y + h, pz, h % 3 == 0 ? Blocks.SEA_LANTERN : Blocks.PURPLE_CONCRETE);
                }
            }
        }

        // Giant floating hologram signs above the Mega-Building entrance!
        spawnLabel(world, 0.5, y + 11.2, 12.5, "§d§l⚡ ШАНХАЙ — 2099 ⚡");
        spawnLabel(world, 0.5, y + 9.6, 12.5, "§b§l[ МЕГА-КОРПОРАЦИЯ КИБЕР-ПСОВ • ВОЙДИТЕ ВНУТРЬ ]");
        spawnStoryNpc(world, -4.5, y, 6.5, 4, "shanghai_hacker", "§d§lХакер «Сайбер-Кызыл» §7[ПКМ]");

        placeRelicChests(world, y, ModItems.CYBER_CORE, ModItems.SAYANSKY_ENERGY,
                new BlockPos(-14, y, 24), new BlockPos(14, y, 24), new BlockPos(0, y, 44));
    }

    private static void buildThunderRiftArena(ServerWorld world, int y) {
        // Shattered Obsidian & Crying Obsidian Storm Crater Arena
        for (int dx = -24; dx <= 24; dx++) {
            for (int dz = -24; dz <= 24; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 <= 24 * 24) {
                    Block b = (d2 > 20 * 20) ? Blocks.CRYING_OBSIDIAN : ((dx + dz) % 5 == 0 ? Blocks.OBSIDIAN : Blocks.POLISHED_BLACKSTONE);
                    set(world, dx, y - 1, dz + 12, b);
                }
            }
        }
        // 6 Towering Rift Lightning Spires around the arena
        for (int i = 0; i < 6; i++) {
            double ang = Math.PI * 2.0 * i / 6.0;
            int px = (int) Math.round(Math.cos(ang) * 20);
            int pz = 12 + (int) Math.round(Math.sin(ang) * 20);
            for (int h = 0; h < 12; h++) {
                set(world, px, y + h, pz, h % 2 == 0 ? Blocks.CRYING_OBSIDIAN : Blocks.OBSIDIAN);
            }
            set(world, px, y + 12, pz, Blocks.END_ROD);
        }
        spawnLabel(world, 0.5, y + 8.5, 24.5, "§4§l⚡ РАЗЛОМ ГРОМА — БИТВА БОГОВ И СОБАКИ-УНИЧТОЖИТЕЛЯ ⚡");
        spawnStoryNpc(world, -5.0, y, -1.5, 5, "supreme_lama", "§6§lВерховный Лама Тывы §7[ПКМ: Призвать Богов!]");
        buildOvaaAltar(world, 5, y, -1);
        placeRelicChests(world, y, ModItems.THUNDER_SHARD, ModItems.SAYANSKY_ENERGY,
                new BlockPos(-16, y, 12), new BlockPos(16, y, 12), new BlockPos(0, y, 30));
    }

    private static void placeRelicChests(ServerWorld world, int y, Item relic, Item bonusItem, BlockPos... positions) {
        for (BlockPos pos : positions) {
            set(world, pos.getX(), pos.getY(), pos.getZ(), Blocks.CHEST);
            if (world.getBlockEntity(pos) instanceof ChestBlockEntity c) {
                c.setStack(0, new ItemStack(relic, 1));
                c.setStack(1, new ItemStack(bonusItem, 2));
                c.setStack(2, new ItemStack(ModItems.MINUSINSK_LEMONADE, 2));
            }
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

    private static void buildOvaaAltar(ServerWorld world, int cx, int y, int cz) {
        // Sacred Tuva Shamanic Ovaa Stone Cairn + Soul Campfire for Rituals!
        fill(world, cx - 1, y, cz - 1, cx + 1, y, cz + 1, Blocks.MOSSY_COBBLESTONE);
        set(world, cx, y + 1, cz, Blocks.SOUL_CAMPFIRE);
        set(world, cx - 1, y + 1, cz - 1, Blocks.GOLD_BLOCK);
        set(world, cx + 1, y + 1, cz + 1, Blocks.GOLD_BLOCK);
        set(world, cx, y + 2, cz + 1, Blocks.OAK_FENCE);
        set(world, cx, y + 3, cz + 1, Blocks.LIGHT_BLUE_WOOL); // sacred khadag ribbon!
        spawnLabel(world, cx + 0.5, y + 4.3, cz + 0.5, "§d✦ АЛТАРЬ ОВАА: УДАРЬТЕ В БУБЕН ДЛЯ РИТУАЛА! ✦");
    }

}

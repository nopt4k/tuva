package com.tuvachronicles.item;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.world.TuvaEra;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class ModItems {
    public static Item TUVA_AKSHA, TUVA_BEER, DARK_BEER, PRISONER_BOND, TIME_WATCH, TUVA_BACKPACK, TUVA_MUSIC_PLAYER, BEAR_PAW, SHAMAN_DRUM, KHOOMEI_TALISMAN, BULLET, PLASMA_BOLT;
    public static Item TUVA_TEA, TUVA_BOORZAK, TUVA_BUUZA, TUVA_KHUSHUUR, TUVA_SOGAJA, TUVA_KHOITPAK;
    public static Item MINUSINSK_LEMONADE, MINUSINSK_KVASS, MINUSINSK_TARKHUN, MINUSINSK_BAIKAL, SAYANSKY_ENERGY;

    public static Item FLINT_SPEAR, BRONZE_AXE, SCYTHIAN_BOW, NOMAD_SABER, HUNNU_BOW, TURKIC_KYLYCH, POR_BAZHYN_HALBERD;
    public static Item MATCHLOCK_PISHCHAL, FLINTLOCK_RIFLE, REVOLVER_1914, CAVALRY_SHASHKA, MOSIN_RIFLE, PPSH_41;
    public static Item AK_47, SAWED_OFF_SHOTGUN, TACTICAL_PISTOL, IMPERIAL_GLAIVE, SHANGHAI_PLASMA_CARBINE;
    public static Item NEON_KATANA, MOON_RAILGUN, GRAVITY_HAMMER, THUNDER_VAJRA;

    public static Item MAMMOTH_HIDE_HELMET, MAMMOTH_HIDE_CHESTPLATE, MAMMOTH_HIDE_LEGGINGS, MAMMOTH_HIDE_BOOTS;
    public static Item BATYR_LAMELLAR_HELMET, BATYR_LAMELLAR_CHESTPLATE, BATYR_LAMELLAR_LEGGINGS, BATYR_LAMELLAR_BOOTS;
    public static Item TUVA_HAT, TUVA_DEEL, TUVA_TROUSERS, TUVA_BOOTS;
    public static Item TNR_1941_HELMET, TNR_1941_CHESTPLATE, TNR_1941_LEGGINGS, TNR_1941_BOOTS;
    public static Item IMPERIAL_GOLD_HELMET, IMPERIAL_GOLD_CHESTPLATE, IMPERIAL_GOLD_LEGGINGS, IMPERIAL_GOLD_BOOTS;
    public static Item CYBER_EXO_HELMET, CYBER_EXO_CHESTPLATE, CYBER_EXO_LEGGINGS, CYBER_EXO_BOOTS;
    public static Item SAYAN_SPACESUIT_HELMET, SAYAN_SPACESUIT_CHESTPLATE, SAYAN_SPACESUIT_LEGGINGS, SAYAN_SPACESUIT_BOOTS;
    public static Item CELESTIAL_GUARDIAN_HELMET, CELESTIAL_GUARDIAN_CHESTPLATE, CELESTIAL_GUARDIAN_LEGGINGS, CELESTIAL_GUARDIAN_BOOTS;

    public static Item MAMMOTH_TOTEM, BRONZE_MIRROR, SCYTHIAN_GOLD, HUNNU_SEAL, RUNIC_TABLET, POR_BAZHYN_SCROLL;
    public static Item HORDE_SCROLL, DZUNGAR_BANNER, TAIGA_AMULET, BELOTSARSK_DISPATCH, TNR_1921_DECREE, FRONTLINE_AMMO;
    public static Item SOVIET_BADGE, CASSETTE_90S, TUVA_SHAWARMA, IMPERIAL_DECREE, CYBER_CORE, LUNAR_CRYSTAL;
    public static Item CHRONO_SPHERE, THUNDER_SHARD, TIME_SHARD;

    public static ItemGroup TUVA_GROUP;

    private static Item reg(String id, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(TuvaChroniclesMod.MOD_ID, id), item);
    }

    public static void registerAll() {
        TUVA_AKSHA = reg("tuva_aksha", new Item(new FabricItemSettings().maxCount(64).rarity(Rarity.UNCOMMON)));
        TUVA_BEER = reg("tuva_beer", new BeerItem(new FabricItemSettings().maxCount(16), 28, false));
        DARK_BEER = reg("dark_beer", new BeerItem(new FabricItemSettings().maxCount(16).rarity(Rarity.UNCOMMON), 45, true));
        PRISONER_BOND = reg("prisoner_bond", new PrisonerItem(new FabricItemSettings().maxCount(16).rarity(Rarity.RARE)));
        TIME_WATCH = reg("tuva_time_watch", new TimeWatchItem(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC).fireproof()));
        TUVA_BACKPACK = reg("tuva_backpack", new TuvaBackpackItem(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE).fireproof()));
        TUVA_MUSIC_PLAYER = reg("tuva_music_player", new TuvaMusicPlayerItem(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE).fireproof()));
        BEAR_PAW = reg("bear_paw", new BearPawItem(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));
        SHAMAN_DRUM = reg("shaman_drum", new ShamanDrumItem(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC)));
        KHOOMEI_TALISMAN = reg("khoomei_talisman", new KhoomeiTalismanItem(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));
        BULLET = reg("bullet", new Item(new FabricItemSettings().maxCount(64)));
        PLASMA_BOLT = reg("plasma_bolt", new Item(new FabricItemSettings().maxCount(64)));

        TUVA_TEA = reg("tuva_tea", new TuvaTeaItem(new FabricItemSettings().maxCount(16)));
        TUVA_BOORZAK = reg("tuva_boorzak", new Item(new FabricItemSettings().maxCount(32).food(new FoodComponent.Builder().hunger(7).saturationModifier(0.85f).alwaysEdible().build())));
        TUVA_BUUZA = reg("tuva_buuza", new Item(new FabricItemSettings().maxCount(16).food(new FoodComponent.Builder().hunger(9).saturationModifier(0.95f).meat().statusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 240, 0), 1.0f).alwaysEdible().build())));
        TUVA_KHUSHUUR = reg("tuva_khushuur", new Item(new FabricItemSettings().maxCount(16).food(new FoodComponent.Builder().hunger(8).saturationModifier(0.90f).meat().alwaysEdible().build())));
        TUVA_SOGAJA = reg("tuva_sogaja", new Item(new FabricItemSettings().maxCount(16).food(new FoodComponent.Builder().hunger(10).saturationModifier(1.0f).meat().statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 0), 1.0f).alwaysEdible().build())));
        TUVA_KHOITPAK = reg("tuva_khoitpak", new TuvaKhoitpakItem(new FabricItemSettings().maxCount(16)));
        MINUSINSK_LEMONADE = reg("minusinsk_lemonade", new MinusinskDrinkItem(
                new FabricItemSettings().maxCount(16), 8.0f,
                StatusEffects.REGENERATION, 300, 1,
                StatusEffects.SPEED, 400, 0, false,
                "+8 HP • Регенерация II • Скорость I",
                "Ммм, Минусинский Лимонад! Сразу захотелось спасать историю!"
        ));
        MINUSINSK_KVASS = reg("minusinsk_kvass", new MinusinskDrinkItem(
                new FabricItemSettings().maxCount(16), 6.0f,
                StatusEffects.STRENGTH, 500, 1,
                StatusEffects.RESISTANCE, 400, 0, false,
                "+6 HP • Сила II • Сопротивление I",
                "Минусинский Квас ударил в голову — мощь богатырская!"
        ));
        MINUSINSK_TARKHUN = reg("minusinsk_tarkhun", new MinusinskDrinkItem(
                new FabricItemSettings().maxCount(16), 6.0f,
                StatusEffects.SPEED, 600, 1,
                StatusEffects.JUMP_BOOST, 600, 1, false,
                "+6 HP • Скорость II • Прыгучесть II",
                "Минусинский Тархун! Ноги сами несут через эпохи!"
        ));
        MINUSINSK_BAIKAL = reg("minusinsk_baikal", new MinusinskDrinkItem(
                new FabricItemSettings().maxCount(16), 10.0f,
                StatusEffects.ABSORPTION, 600, 2,
                StatusEffects.FIRE_RESISTANCE, 600, 0, true,
                "+10 HP • Снятие дебаффов • Поглощение III",
                "Хвойный Байкал из Минусинска снял всю усталость!"
        ));
        SAYANSKY_ENERGY = reg("sayansky_energy", new MinusinskDrinkItem(
                new FabricItemSettings().maxCount(16).rarity(Rarity.RARE), 8.0f,
                StatusEffects.HASTE, 500, 2,
                StatusEffects.SPEED, 500, 2, false,
                "+8 HP • Спешка III • Скорость III (против кибер-псов и Титана!)",
                "Энергетик «Саянский»! Сердце бьётся как мотор в Шанхае-2099!"
        ));

        FLINT_SPEAR = reg("flint_spear", new SpecialWeaponItem(ToolMaterials.STONE, 4, -2.2f, new FabricItemSettings().maxDamage(260), 0, "Копьё охотников Саян (Эпоха I)"));
        BRONZE_AXE = reg("bronze_axe", new SpecialWeaponItem(ToolMaterials.IRON, 5, -2.5f, new FabricItemSettings().maxDamage(360), 0, "Бронзовый боевой топор (Эпоха II)"));
        SCYTHIAN_BOW = reg("scythian_bow", new ScythianBowItem(new FabricItemSettings().maxDamage(650).rarity(Rarity.UNCOMMON)));
        NOMAD_SABER = reg("nomad_saber", new SpecialWeaponItem(ToolMaterials.IRON, 5, -2.0f, new FabricItemSettings().maxDamage(520), 0, "Степная сабля кочевника (Эпоха III)"));
        HUNNU_BOW = reg("hunnu_bow", new ScythianBowItem(new FabricItemSettings().maxDamage(850).rarity(Rarity.RARE)));
        TURKIC_KYLYCH = reg("turkic_kylych", new SpecialWeaponItem(ToolMaterials.IRON, 6, -2.0f, new FabricItemSettings().maxDamage(640).rarity(Rarity.UNCOMMON), 4, "Тюркская сабля Кылыч (Эпоха V)"));
        POR_BAZHYN_HALBERD = reg("por_bazhyn_halberd", new SpecialWeaponItem(ToolMaterials.DIAMOND, 6, -2.4f, new FabricItemSettings().maxDamage(780).rarity(Rarity.RARE), 4, "Алебарда стража Пор-Бажына (Эпоха VI)"));
        MATCHLOCK_PISHCHAL = reg("matchlock_pishchal", new FirearmItem(new FabricItemSettings().maxCount(1), 13.5f, 3.0f, 22, false, SoundEvents.ENTITY_GENERIC_EXPLODE, "Фитильная пищаль (Эпоха VIII)"));
        FLINTLOCK_RIFLE = reg("flintlock_rifle", new FirearmItem(new FabricItemSettings().maxCount(1), 14.5f, 3.4f, 18, false, SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, "Кремнёвое ружьё таёжника (Эпоха IX)"));
        REVOLVER_1914 = reg("revolver_1914", new FirearmItem(new FabricItemSettings().maxCount(1), 10.5f, 3.2f, 11, false, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, "Револьвер Белоцарска 1914 (Эпоха X)"));
        CAVALRY_SHASHKA = reg("cavalry_shashka", new SpecialWeaponItem(ToolMaterials.DIAMOND, 7, -1.9f, new FabricItemSettings().maxDamage(850).rarity(Rarity.RARE), 4, "Кавалерийская шашка 1921 (Эпоха XI)"));
        MOSIN_RIFLE = reg("mosin_rifle", new FirearmItem(new FabricItemSettings().maxCount(1), 16.5f, 4.2f, 16, false, SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, "Винтовка Мосина 1941 (Эпоха XII)"));
        PPSH_41 = reg("ppsh_41", new FirearmItem(new FabricItemSettings().maxCount(1), 7.5f, 3.6f, 4, false, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, "Скорострельный ППШ-41 (Эпоха XII)"));
        AK_47 = reg("ak_47", new FirearmItem(new FabricItemSettings().maxCount(1), 9.5f, 3.8f, 5, false, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, "АК-47 Советской Тувы (Эпоха XIII)"));
        SAWED_OFF_SHOTGUN = reg("sawed_off_shotgun", new FirearmItem(new FabricItemSettings().maxCount(1), 6.5f, 3.1f, 16, false, SoundEvents.ENTITY_GENERIC_EXPLODE, "Охотничий обрез 90-х — 3 дробины! (Эпоха XIV)", 3, 5.5f));
        TACTICAL_PISTOL = reg("tactical_pistol", new FirearmItem(new FabricItemSettings().maxCount(1), 11.0f, 3.7f, 7, false, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, "Тактический пистолет Кызыла (Эпоха XV)"));
        IMPERIAL_GLAIVE = reg("imperial_glaive", new SpecialWeaponItem(ToolMaterials.NETHERITE, 7, -2.1f, new FabricItemSettings().maxDamage(1200).rarity(Rarity.RARE), 4, "Имперская золотая глефа (Эпоха XVI)"));
        SHANGHAI_PLASMA_CARBINE = reg("shanghai_plasma_carbine", new FirearmItem(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC), 13.0f, 4.6f, 6, true, SoundEvents.BLOCK_BEACON_ACTIVATE, "Плазменный карабин «Шанхай-99» (Эпоха XVII)"));
        NEON_KATANA = reg("neon_katana", new SpecialWeaponItem(ToolMaterials.NETHERITE, 8, -1.6f, new FabricItemSettings().maxDamage(1400).rarity(Rarity.EPIC), 1, "Неоновая катана Сопротивления (Эпоха XVII)"));
        MOON_RAILGUN = reg("moon_railgun", new FirearmItem(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC), 24.0f, 5.8f, 14, true, SoundEvents.ENTITY_WARDEN_SONIC_BOOM, "Орбитальный Рельсотрон «Луна-2150» (Эпоха XVIII)", 1, 0.05f));
        GRAVITY_HAMMER = reg("gravity_hammer", new SpecialWeaponItem(ToolMaterials.NETHERITE, 10, -2.5f, new FabricItemSettings().maxDamage(1600).rarity(Rarity.EPIC), 2, "Гравитационный молот (Эпоха XIX)"));
        THUNDER_VAJRA = reg("thunder_vajra", new SpecialWeaponItem(ToolMaterials.NETHERITE, 11, -1.8f, new FabricItemSettings().maxDamage(2000).rarity(Rarity.EPIC).fireproof(), 3, "Громовой Посох Ваджра (Эпоха XX)"));

        MAMMOTH_HIDE_HELMET = reg("mammoth_hide_helmet", new ArmorItem(TuvaArmorMaterial.MAMMOTH_HIDE, ArmorItem.Type.HELMET, new FabricItemSettings()));
        MAMMOTH_HIDE_CHESTPLATE = reg("mammoth_hide_chestplate", new ArmorItem(TuvaArmorMaterial.MAMMOTH_HIDE, ArmorItem.Type.CHESTPLATE, new FabricItemSettings()));
        MAMMOTH_HIDE_LEGGINGS = reg("mammoth_hide_leggings", new ArmorItem(TuvaArmorMaterial.MAMMOTH_HIDE, ArmorItem.Type.LEGGINGS, new FabricItemSettings()));
        MAMMOTH_HIDE_BOOTS = reg("mammoth_hide_boots", new ArmorItem(TuvaArmorMaterial.MAMMOTH_HIDE, ArmorItem.Type.BOOTS, new FabricItemSettings()));

        BATYR_LAMELLAR_HELMET = reg("batyr_lamellar_helmet", new ArmorItem(TuvaArmorMaterial.BATYR_LAMELLAR, ArmorItem.Type.HELMET, new FabricItemSettings().rarity(Rarity.UNCOMMON)));
        BATYR_LAMELLAR_CHESTPLATE = reg("batyr_lamellar_chestplate", new ArmorItem(TuvaArmorMaterial.BATYR_LAMELLAR, ArmorItem.Type.CHESTPLATE, new FabricItemSettings().rarity(Rarity.UNCOMMON)));
        BATYR_LAMELLAR_LEGGINGS = reg("batyr_lamellar_leggings", new ArmorItem(TuvaArmorMaterial.BATYR_LAMELLAR, ArmorItem.Type.LEGGINGS, new FabricItemSettings().rarity(Rarity.UNCOMMON)));
        BATYR_LAMELLAR_BOOTS = reg("batyr_lamellar_boots", new ArmorItem(TuvaArmorMaterial.BATYR_LAMELLAR, ArmorItem.Type.BOOTS, new FabricItemSettings().rarity(Rarity.UNCOMMON)));

        TUVA_HAT = reg("tuva_hat", new ArmorItem(TuvaArmorMaterial.TUVA_DEEL, ArmorItem.Type.HELMET, new FabricItemSettings().rarity(Rarity.RARE)));
        TUVA_DEEL = reg("tuva_deel", new ArmorItem(TuvaArmorMaterial.TUVA_DEEL, ArmorItem.Type.CHESTPLATE, new FabricItemSettings().rarity(Rarity.RARE)));
        TUVA_TROUSERS = reg("tuva_trousers", new ArmorItem(TuvaArmorMaterial.TUVA_DEEL, ArmorItem.Type.LEGGINGS, new FabricItemSettings().rarity(Rarity.RARE)));
        TUVA_BOOTS = reg("tuva_boots", new ArmorItem(TuvaArmorMaterial.TUVA_DEEL, ArmorItem.Type.BOOTS, new FabricItemSettings().rarity(Rarity.RARE)));

        TNR_1941_HELMET = reg("tnr_1941_helmet", new ArmorItem(TuvaArmorMaterial.TNR_1941, ArmorItem.Type.HELMET, new FabricItemSettings().rarity(Rarity.UNCOMMON)));
        TNR_1941_CHESTPLATE = reg("tnr_1941_chestplate", new ArmorItem(TuvaArmorMaterial.TNR_1941, ArmorItem.Type.CHESTPLATE, new FabricItemSettings().rarity(Rarity.UNCOMMON)));
        TNR_1941_LEGGINGS = reg("tnr_1941_leggings", new ArmorItem(TuvaArmorMaterial.TNR_1941, ArmorItem.Type.LEGGINGS, new FabricItemSettings().rarity(Rarity.UNCOMMON)));
        TNR_1941_BOOTS = reg("tnr_1941_boots", new ArmorItem(TuvaArmorMaterial.TNR_1941, ArmorItem.Type.BOOTS, new FabricItemSettings().rarity(Rarity.UNCOMMON)));

        IMPERIAL_GOLD_HELMET = reg("imperial_gold_helmet", new ArmorItem(TuvaArmorMaterial.IMPERIAL_GOLD, ArmorItem.Type.HELMET, new FabricItemSettings().rarity(Rarity.RARE)));
        IMPERIAL_GOLD_CHESTPLATE = reg("imperial_gold_chestplate", new ArmorItem(TuvaArmorMaterial.IMPERIAL_GOLD, ArmorItem.Type.CHESTPLATE, new FabricItemSettings().rarity(Rarity.RARE)));
        IMPERIAL_GOLD_LEGGINGS = reg("imperial_gold_leggings", new ArmorItem(TuvaArmorMaterial.IMPERIAL_GOLD, ArmorItem.Type.LEGGINGS, new FabricItemSettings().rarity(Rarity.RARE)));
        IMPERIAL_GOLD_BOOTS = reg("imperial_gold_boots", new ArmorItem(TuvaArmorMaterial.IMPERIAL_GOLD, ArmorItem.Type.BOOTS, new FabricItemSettings().rarity(Rarity.RARE)));

        CYBER_EXO_HELMET = reg("cyber_exo_helmet", new ArmorItem(TuvaArmorMaterial.CYBER_EXO, ArmorItem.Type.HELMET, new FabricItemSettings().rarity(Rarity.EPIC)));
        CYBER_EXO_CHESTPLATE = reg("cyber_exo_chestplate", new ArmorItem(TuvaArmorMaterial.CYBER_EXO, ArmorItem.Type.CHESTPLATE, new FabricItemSettings().rarity(Rarity.EPIC)));
        CYBER_EXO_LEGGINGS = reg("cyber_exo_leggings", new ArmorItem(TuvaArmorMaterial.CYBER_EXO, ArmorItem.Type.LEGGINGS, new FabricItemSettings().rarity(Rarity.EPIC)));
        CYBER_EXO_BOOTS = reg("cyber_exo_boots", new ArmorItem(TuvaArmorMaterial.CYBER_EXO, ArmorItem.Type.BOOTS, new FabricItemSettings().rarity(Rarity.EPIC)));

        SAYAN_SPACESUIT_HELMET = reg("sayan_spacesuit_helmet", new ArmorItem(TuvaArmorMaterial.SAYAN_SPACESUIT, ArmorItem.Type.HELMET, new FabricItemSettings().rarity(Rarity.EPIC)));
        SAYAN_SPACESUIT_CHESTPLATE = reg("sayan_spacesuit_chestplate", new ArmorItem(TuvaArmorMaterial.SAYAN_SPACESUIT, ArmorItem.Type.CHESTPLATE, new FabricItemSettings().rarity(Rarity.EPIC)));
        SAYAN_SPACESUIT_LEGGINGS = reg("sayan_spacesuit_leggings", new ArmorItem(TuvaArmorMaterial.SAYAN_SPACESUIT, ArmorItem.Type.LEGGINGS, new FabricItemSettings().rarity(Rarity.EPIC)));
        SAYAN_SPACESUIT_BOOTS = reg("sayan_spacesuit_boots", new ArmorItem(TuvaArmorMaterial.SAYAN_SPACESUIT, ArmorItem.Type.BOOTS, new FabricItemSettings().rarity(Rarity.EPIC)));

        CELESTIAL_GUARDIAN_HELMET = reg("celestial_guardian_helmet", new ArmorItem(TuvaArmorMaterial.CELESTIAL_GUARDIAN, ArmorItem.Type.HELMET, new FabricItemSettings().rarity(Rarity.EPIC).fireproof()));
        CELESTIAL_GUARDIAN_CHESTPLATE = reg("celestial_guardian_chestplate", new ArmorItem(TuvaArmorMaterial.CELESTIAL_GUARDIAN, ArmorItem.Type.CHESTPLATE, new FabricItemSettings().rarity(Rarity.EPIC).fireproof()));
        CELESTIAL_GUARDIAN_LEGGINGS = reg("celestial_guardian_leggings", new ArmorItem(TuvaArmorMaterial.CELESTIAL_GUARDIAN, ArmorItem.Type.LEGGINGS, new FabricItemSettings().rarity(Rarity.EPIC).fireproof()));
        CELESTIAL_GUARDIAN_BOOTS = reg("celestial_guardian_boots", new ArmorItem(TuvaArmorMaterial.CELESTIAL_GUARDIAN, ArmorItem.Type.BOOTS, new FabricItemSettings().rarity(Rarity.EPIC).fireproof()));

        MAMMOTH_TOTEM = reg("mammoth_totem", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.STONE_AGE, "Тотем охотников Саян."));
        BRONZE_MIRROR = reg("bronze_mirror", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.BRONZE_AGE, "Бронзовое зеркало Окунево."));
        SCYTHIAN_GOLD = reg("scythian_gold", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.SCYTHIAN, "Сокровище кургана Аржаан."));
        HUNNU_SEAL = reg("hunnu_seal", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.HUNNU, "Печать Шаньюя."));
        RUNIC_TABLET = reg("runic_tablet", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.TURKIC_KHAGANATE, "Древнетюркская руническая стела."));
        POR_BAZHYN_SCROLL = reg("por_bazhyn_scroll", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.POR_BAZHYN, "Хроника Пор-Бажына."));
        HORDE_SCROLL = reg("horde_scroll", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.MONGOL, "Грамота степного хана."));
        DZUNGAR_BANNER = reg("dzungar_banner", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.DZUNGAR, "Боевой штандарт Джунгарии."));
        TAIGA_AMULET = reg("taiga_amulet", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.URYANKHAI, "Оберег урянхайского охотника."));
        BELOTSARSK_DISPATCH = reg("belotsarsk_dispatch", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.BELOTSARSK_1914, "Запечатанный пакет 1914."));
        TNR_1921_DECREE = reg("tnr_1921_decree", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.TNR_1921, "Декрет ТНР 1921."));
        FRONTLINE_AMMO = reg("frontline_ammo", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.FRONT_1941, "Боезапас добровольцев ТНР."));
        SOVIET_BADGE = reg("soviet_badge", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.SOVIET_TUVA, "Значок строителей Советской Тувы."));
        CASSETTE_90S = reg("cassette_90s", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.NINETIES_KYZYL, "Кассета Кызыла 90-х."));
        TUVA_SHAWARMA = reg("tuva_shawarma", new QuestRelicItem(new FabricItemSettings().maxCount(16).food(new FoodComponent.Builder().hunger(10).saturationModifier(0.9f).alwaysEdible().build()), TuvaEra.MODERN_KYZYL, "Легендарная шаурма у Центра Азии!"));
        IMPERIAL_DECREE = reg("imperial_decree", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.DOG_EMPIRE, "Золотой указ Империи Псов."));
        CYBER_CORE = reg("cyber_core", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.SHANGHAI_2099, "Ядро сервера Шанхая-2099."));
        LUNAR_CRYSTAL = reg("lunar_crystal", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.MOON_2150, "Энергокристалл станции «Саяны-Луна»."));
        CHRONO_SPHERE = reg("chrono_sphere", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.TIME_CRASH_2200, "Стабилизатор времени."));
        THUNDER_SHARD = reg("thunder_shard", new QuestRelicItem(new FabricItemSettings().maxCount(16), TuvaEra.THUNDER_RIFT, "Кристалл Разлома Грома."));
        TIME_SHARD = reg("time_shard", new QuestRelicItem(new FabricItemSettings().maxCount(16).rarity(Rarity.EPIC), TuvaEra.INTERDIMENSIONAL_VOID, "Осколок сломанных Часов Времени."));

        TUVA_GROUP = Registry.register(Registries.ITEM_GROUP, new Identifier(TuvaChroniclesMod.MOD_ID, "tuva_tab"),
                FabricItemGroup.builder().displayName(Text.translatable("itemGroup.tuvachronicles.tuva_tab")).icon(() -> new ItemStack(TIME_WATCH))
                        .entries((ctx, entries) -> {
                            entries.add(TUVA_AKSHA); entries.add(TUVA_BEER); entries.add(DARK_BEER); entries.add(PRISONER_BOND); entries.add(TIME_WATCH); entries.add(TUVA_BACKPACK); entries.add(TUVA_MUSIC_PLAYER);
                            entries.add(BEAR_PAW); entries.add(SHAMAN_DRUM); entries.add(KHOOMEI_TALISMAN);
                            entries.add(TUVA_TEA); entries.add(TUVA_BOORZAK); entries.add(TUVA_BUUZA);
                            entries.add(TUVA_KHUSHUUR); entries.add(TUVA_SOGAJA); entries.add(TUVA_KHOITPAK);
                            entries.add(MINUSINSK_LEMONADE); entries.add(MINUSINSK_KVASS);
                            entries.add(MINUSINSK_TARKHUN); entries.add(MINUSINSK_BAIKAL); entries.add(SAYANSKY_ENERGY);
                            entries.add(FLINT_SPEAR); entries.add(BRONZE_AXE); entries.add(SCYTHIAN_BOW);
                            entries.add(NOMAD_SABER); entries.add(HUNNU_BOW); entries.add(TURKIC_KYLYCH);
                            entries.add(POR_BAZHYN_HALBERD); entries.add(MATCHLOCK_PISHCHAL); entries.add(FLINTLOCK_RIFLE);
                            entries.add(REVOLVER_1914); entries.add(CAVALRY_SHASHKA); entries.add(MOSIN_RIFLE);
                            entries.add(PPSH_41); entries.add(AK_47); entries.add(SAWED_OFF_SHOTGUN);
                            entries.add(TACTICAL_PISTOL); entries.add(IMPERIAL_GLAIVE); entries.add(SHANGHAI_PLASMA_CARBINE);
                            entries.add(NEON_KATANA); entries.add(MOON_RAILGUN); entries.add(GRAVITY_HAMMER); entries.add(THUNDER_VAJRA);
                            entries.add(MAMMOTH_HIDE_HELMET); entries.add(MAMMOTH_HIDE_CHESTPLATE); entries.add(MAMMOTH_HIDE_LEGGINGS); entries.add(MAMMOTH_HIDE_BOOTS);
                            entries.add(BATYR_LAMELLAR_HELMET); entries.add(BATYR_LAMELLAR_CHESTPLATE); entries.add(BATYR_LAMELLAR_LEGGINGS); entries.add(BATYR_LAMELLAR_BOOTS);
                            entries.add(TUVA_HAT); entries.add(TUVA_DEEL); entries.add(TUVA_TROUSERS); entries.add(TUVA_BOOTS);
                            entries.add(TNR_1941_HELMET); entries.add(TNR_1941_CHESTPLATE); entries.add(TNR_1941_LEGGINGS); entries.add(TNR_1941_BOOTS);
                            entries.add(IMPERIAL_GOLD_HELMET); entries.add(IMPERIAL_GOLD_CHESTPLATE); entries.add(IMPERIAL_GOLD_LEGGINGS); entries.add(IMPERIAL_GOLD_BOOTS);
                            entries.add(CYBER_EXO_HELMET); entries.add(CYBER_EXO_CHESTPLATE); entries.add(CYBER_EXO_LEGGINGS); entries.add(CYBER_EXO_BOOTS);
                            entries.add(SAYAN_SPACESUIT_HELMET); entries.add(SAYAN_SPACESUIT_CHESTPLATE); entries.add(SAYAN_SPACESUIT_LEGGINGS); entries.add(SAYAN_SPACESUIT_BOOTS);
                            entries.add(CELESTIAL_GUARDIAN_HELMET); entries.add(CELESTIAL_GUARDIAN_CHESTPLATE); entries.add(CELESTIAL_GUARDIAN_LEGGINGS); entries.add(CELESTIAL_GUARDIAN_BOOTS);
                            entries.add(MAMMOTH_TOTEM); entries.add(BRONZE_MIRROR); entries.add(SCYTHIAN_GOLD);
                            entries.add(HUNNU_SEAL); entries.add(RUNIC_TABLET); entries.add(POR_BAZHYN_SCROLL);
                            entries.add(HORDE_SCROLL); entries.add(DZUNGAR_BANNER); entries.add(TAIGA_AMULET);
                            entries.add(BELOTSARSK_DISPATCH); entries.add(TNR_1921_DECREE); entries.add(FRONTLINE_AMMO);
                            entries.add(SOVIET_BADGE); entries.add(CASSETTE_90S); entries.add(TUVA_SHAWARMA);
                            entries.add(IMPERIAL_DECREE); entries.add(CYBER_CORE); entries.add(LUNAR_CRYSTAL);
                            entries.add(CHRONO_SPHERE); entries.add(THUNDER_SHARD); entries.add(TIME_SHARD);
                        }).alwaysEdible().build()
        );
    }
}

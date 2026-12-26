package com.tuvachronicles.item;

import com.tuvachronicles.TuvaChroniclesMod;
import com.tuvachronicles.world.TuvaEra;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class ModItems {
    // Core & Weapons
    public static Item TIME_WATCH;
    public static Item TUVA_MUSIC_PLAYER;
    public static Item BEAR_PAW;
    public static Item SHAMAN_DRUM;
    public static Item KHOOMEI_TALISMAN;
    public static Item TUVA_TEA;
    public static Item TUVA_BOORZAK;
    public static Item TUVA_BUUZA;
    public static Item TUVA_KHUSHUUR;
    public static Item TUVA_SOGAJA;
    public static Item TUVA_KHOITPAK;
    public static Item TUVA_HAT;
    public static Item TUVA_DEEL;
    public static Item TUVA_TROUSERS;
    public static Item TUVA_BOOTS;
    public static Item SCYTHIAN_BOW;
    public static Item NOMAD_SABER;
    public static Item REVOLVER_1914;
    public static Item MOSIN_RIFLE;
    public static Item SHANGHAI_PLASMA_CARBINE;
    public static Item BULLET;
    public static Item PLASMA_BOLT;

    // Minusinsk Drinks
    public static Item MINUSINSK_LEMONADE;
    public static Item MINUSINSK_KVASS;
    public static Item MINUSINSK_TARKHUN;
    public static Item MINUSINSK_BAIKAL;
    public static Item SAYANSKY_ENERGY;

    // Side Quest Relics
    public static Item SCYTHIAN_GOLD;
    public static Item HORDE_SCROLL;
    public static Item BELOTSARSK_DISPATCH;
    public static Item FRONTLINE_AMMO;
    public static Item TUVA_SHAWARMA;
    public static Item IMPERIAL_DECREE;
    public static Item CYBER_CORE;
    public static Item THUNDER_SHARD;

    public static ItemGroup MAIN_GROUP;

    private static Item reg(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(TuvaChroniclesMod.MOD_ID, name), item);
    }

    public static void registerAll() {
        TIME_WATCH = reg("tuva_time_watch", new TimeWatchItem(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC)));
        TUVA_MUSIC_PLAYER = reg("tuva_music_player", new TuvaMusicPlayerItem(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));
        BEAR_PAW = reg("bear_paw", new BearPawItem(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));
        SHAMAN_DRUM = reg("shaman_drum", new ShamanDrumItem(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC)));
        KHOOMEI_TALISMAN = reg("khoomei_talisman", new KhoomeiTalismanItem(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC)));
        TUVA_TEA = reg("tuva_tea", new TuvaTeaItem(new FabricItemSettings().maxCount(16)));
        TUVA_BOORZAK = reg("tuva_boorzak", new Item(new FabricItemSettings().maxCount(32).food(new FoodComponent.Builder().hunger(7).saturationModifier(0.85f).build())));
        TUVA_BUUZA = reg("tuva_buuza", new Item(new FabricItemSettings().maxCount(16).food(new FoodComponent.Builder().hunger(9).saturationModifier(0.95f).meat().statusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 240, 0), 1.0f).build())));
        TUVA_KHUSHUUR = reg("tuva_khushuur", new Item(new FabricItemSettings().maxCount(16).food(new FoodComponent.Builder().hunger(8).saturationModifier(0.90f).meat().build())));
        TUVA_SOGAJA = reg("tuva_sogaja", new Item(new FabricItemSettings().maxCount(16).food(new FoodComponent.Builder().hunger(10).saturationModifier(1.0f).meat().statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 0), 1.0f).build())));
        TUVA_KHOITPAK = reg("tuva_khoitpak", new TuvaKhoitpakItem(new FabricItemSettings().maxCount(16)));
        TUVA_HAT = reg("tuva_hat", new ArmorItem(TuvaArmorMaterial.TUVA_DEEL, ArmorItem.Type.HELMET, new FabricItemSettings().rarity(Rarity.RARE)));
        TUVA_DEEL = reg("tuva_deel", new ArmorItem(TuvaArmorMaterial.TUVA_DEEL, ArmorItem.Type.CHESTPLATE, new FabricItemSettings().rarity(Rarity.RARE)));
        TUVA_TROUSERS = reg("tuva_trousers", new ArmorItem(TuvaArmorMaterial.TUVA_DEEL, ArmorItem.Type.LEGGINGS, new FabricItemSettings().rarity(Rarity.RARE)));
        TUVA_BOOTS = reg("tuva_boots", new ArmorItem(TuvaArmorMaterial.TUVA_DEEL, ArmorItem.Type.BOOTS, new FabricItemSettings().rarity(Rarity.RARE)));
        SCYTHIAN_BOW = reg("scythian_bow", new ScythianBowItem(new FabricItemSettings().maxDamage(750).rarity(Rarity.RARE)));
        NOMAD_SABER = reg("nomad_saber", new SwordItem(ToolMaterials.DIAMOND, 5, -2.0f, new FabricItemSettings().maxDamage(900).rarity(Rarity.RARE)));

        REVOLVER_1914 = reg("revolver_1914", new FirearmItem(
                new FabricItemSettings().maxDamage(600).rarity(Rarity.UNCOMMON),
                11.0f, 3.4f, 10, false, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST,
                "Надёжный таёжный револьвер 1914 года"
        ));
        MOSIN_RIFLE = reg("mosin_rifle", new FirearmItem(
                new FabricItemSettings().maxDamage(900).rarity(Rarity.RARE),
                19.0f, 4.5f, 17, false, SoundEvents.ENTITY_GENERIC_EXPLODE,
                "Легендарная трёхлинейка защитников ТНР"
        ));
        SHANGHAI_PLASMA_CARBINE = reg("shanghai_plasma_carbine", new FirearmItem(
                new FabricItemSettings().maxDamage(1500).rarity(Rarity.EPIC),
                24.0f, 5.2f, 6, true, SoundEvents.BLOCK_BEACON_ACTIVATE,
                "Трофейный неоновый карабин из Шанхая-2099"
        ));

        BULLET = reg("bullet", new Item(new FabricItemSettings()));
        PLASMA_BOLT = reg("plasma_bolt", new Item(new FabricItemSettings()));

        // Напитки из Минусинска!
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

        // Side-quest Relics
        SCYTHIAN_GOLD = reg("scythian_gold", new QuestRelicItem(new FabricItemSettings().rarity(Rarity.RARE), TuvaEra.SCYTHIAN, "Древний золотой олень из кургана."));
        HORDE_SCROLL = reg("horde_scroll", new QuestRelicItem(new FabricItemSettings().rarity(Rarity.RARE), TuvaEra.MONGOL, "Секретный приказ ханской ставки."));
        BELOTSARSK_DISPATCH = reg("belotsarsk_dispatch", new QuestRelicItem(new FabricItemSettings().rarity(Rarity.RARE), TuvaEra.BELOTSARSK_1914, "Запечатанное письмо в Белоцарск."));
        FRONTLINE_AMMO = reg("frontline_ammo", new QuestRelicItem(new FabricItemSettings().rarity(Rarity.RARE), TuvaEra.FRONT_1941, "Боеприпасы и тушёнка для фронта ТНР."));
        TUVA_SHAWARMA = reg("tuva_shawarma", new QuestRelicItem(new FabricItemSettings().rarity(Rarity.UNCOMMON), TuvaEra.MODERN_KYZYL, "Разумные псы Кызыла за неё душу продадут!"));
        IMPERIAL_DECREE = reg("imperial_decree", new QuestRelicItem(new FabricItemSettings().rarity(Rarity.EPIC), TuvaEra.DOG_EMPIRE, "Указ №1: «Весь мир теперь платит налог косточками!»"));
        CYBER_CORE = reg("cyber_core", new QuestRelicItem(new FabricItemSettings().rarity(Rarity.EPIC), TuvaEra.SHANGHAI_2099, "Зашифрованный чип из мега-здания Шанхая."));
        THUNDER_SHARD = reg("thunder_shard", new QuestRelicItem(new FabricItemSettings().rarity(Rarity.EPIC), TuvaEra.THUNDER_RIFT, "Концентрированная молния Разлома Грома."));

        MAIN_GROUP = Registry.register(
                Registries.ITEM_GROUP,
                new Identifier(TuvaChroniclesMod.MOD_ID, "tuva_group"),
                FabricItemGroup.builder()
                        .icon(() -> new ItemStack(TIME_WATCH))
                        .displayName(Text.translatable("itemGroup.tuvachronicles.main"))
                        .entries((ctx, entries) -> {
                            entries.add(TIME_WATCH);
                            entries.add(TUVA_MUSIC_PLAYER);
                            entries.add(BEAR_PAW);
                            entries.add(SHAMAN_DRUM);
                            entries.add(KHOOMEI_TALISMAN);
                            entries.add(TUVA_TEA);
                            entries.add(TUVA_BOORZAK);
                            entries.add(TUVA_BUUZA);
                            entries.add(TUVA_KHUSHUUR);
                            entries.add(TUVA_SOGAJA);
                            entries.add(TUVA_KHOITPAK);
                            entries.add(TUVA_HAT);
                            entries.add(TUVA_DEEL);
                            entries.add(TUVA_TROUSERS);
                            entries.add(TUVA_BOOTS);
                            entries.add(SCYTHIAN_BOW);
                            entries.add(NOMAD_SABER);
                            entries.add(REVOLVER_1914);
                            entries.add(MOSIN_RIFLE);
                            entries.add(SHANGHAI_PLASMA_CARBINE);
                            entries.add(MINUSINSK_LEMONADE);
                            entries.add(MINUSINSK_KVASS);
                            entries.add(MINUSINSK_TARKHUN);
                            entries.add(MINUSINSK_BAIKAL);
                            entries.add(SAYANSKY_ENERGY);
                            entries.add(SCYTHIAN_GOLD);
                            entries.add(HORDE_SCROLL);
                            entries.add(BELOTSARSK_DISPATCH);
                            entries.add(FRONTLINE_AMMO);
                            entries.add(TUVA_SHAWARMA);
                            entries.add(IMPERIAL_DECREE);
                            entries.add(CYBER_CORE);
                            entries.add(THUNDER_SHARD);
                        })
                        .build()
        );
    }
}

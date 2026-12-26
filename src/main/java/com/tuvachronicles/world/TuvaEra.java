package com.tuvachronicles.world;

import com.tuvachronicles.TuvaChroniclesMod;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public enum TuvaEra {
    HOME(
            0, "overworld", World.OVERWORLD,
            "РОДНАЯ ДЕРЕВНЯ ТЫВЫ", "Уютная деревня перед прыжком во времени",
            "Осмотрите дом и деревню, возьмите Часы Времени в сундуке и нажмите ПКМ",
            "Познакомьтесь с соседями и животными",
            "Домашний очаг",
            0, 0x00000000, 0.0f, 0.0f, 0.0f
    ),
    SCYTHIAN(
            1, "scythian", keyOf("scythian"),
            "ЭПОХА I: СКИФЫ И КУРГАН АРЖААН", "IX–VII века до н.э. — Стойбище в Саянской степи",
            "Осмотрите стойбище, возьмите скифское оружие у Воеводы и начните оборону (3 волны)",
            "Реликвия Аржаана • Ритуал Золотого Оленя • Помощь Пастуху в загоне",
            "Ритуал Золотого Оленя (Солнечный круг на кургане)",
            3, 0x22D9822B, 0.30f, 0.0f, 0.0f
    ),
    MONGOL(
            2, "mongol", keyOf("mongol"),
            "ЭПОХА II: КАГАНАТЫ И СТЕПНОЙ ААЛ", "XIII–XVIII века — Шаманизм, юрты и Орда",
            "Поговорите с Шаманом и Сотником, получите бубен и защитите аал (3 волны)",
            "Свиток Каганата • Ритуал Оваа и Духов • Горловое пение Хөөмей",
            "Великий Ритуал Оваа и Духов-Волков (Северный утёс)",
            3, 0x144AA3FF, 0.08f, 0.0f, 0.0f
    ),
    BELOTSARSK_1914(
            3, "belotsarsk", keyOf("belotsarsk"),
            "ЭПОХА III: БЕЛОЦАРСК — 1914 ГОД", "Сибирский посёлок у Енисея и защита обоза",
            "Получите револьверы у Офицера заставы и отразите 3 волны таёжной шайки",
            "Депеша Белоцарска • Обряд Артыш у реки • Посылка Купцу",
            "Обряд Освящения Дороги «Артыш» (Берег реки у моста)",
            3, 0x207A8F99, 0.22f, 0.0f, 0.0f
    ),
    FRONT_1941(
            4, "front_1941", keyOf("front_1941"),
            "ЭПОХА IV: УКРЕПРАЙОН ТНР — 1941", "Прифронтовая деревня, окопы и миномёты",
            "Возьмите винтовки Мосина у Комиссара и удержите оборону деревни (4 волны)",
            "Ящик ТНР • Ритуал Огненного Оберега • Помощь Медпалатке",
            "Ритуал Огненного Оберега Воинов (Вечный Костёр в штабе)",
            4, 0x2E30414D, 0.10f, 0.0f, 0.15f
    ),
    MODERN_KYZYL(
            5, "modern_kyzyl", keyOf("modern_kyzyl"),
            "ЭПОХА V: КЫЗЫЛ — НАШЕ ВРЕМЯ", "Набережная Енисея, «Центр Азии» и ларёк Минусинск",
            "Закупитесь напитками, погладьте псов и начните бой с дронами у Офицера (2 волны)",
            "Кызыльская Шаурма • Обряд Белой Пищи • Погладить пса Медвежьей лапой",
            "Обряд Белой Пищи «Ак Чем» (Площадка у Центра Азии)",
            2, 0x0688CCFF, 0.0f, 0.0f, 0.0f
    ),
    DOG_EMPIRE(
            6, "dog_empire", keyOf("dog_empire"),
            "ЭПОХА VI: ВЕЛИКАЯ ИМПЕРИЯ ПСОВ", "Золотой квартал Столицы Планеты — Великого Кызыла",
            "Поговорите с Командиром Повстанцев, наденьте броню и свергните Алабая (4 волны)",
            "Имперский Указ • Ритуал Степного Ветра • Погладить Имперского пса",
            "Ритуал Коронации Степного Ветра (Золотой фонтан Империи)",
            4, 0x24E09A24, 0.10f, 0.08f, 0.0f
    ),
    SHANGHAI_2099(
            7, "shanghai_2099", keyOf("shanghai_2099"),
            "ШАНХАЙ — 2099", "Неоновый район сопротивления и Мега-Здание кибер-псов",
            "Возьмите плазму у Хакера и начните штурм Мега-Здания (или войдите внутрь, 4 волны)",
            "Кибер-Ядро • Кибер-Шаманский Взлом • Взлом терминала Хакера",
            "Кибер-Шаманский Взлом Матрицы (Неоновый Голо-Алтарь)",
            4, 0x34320A52, 0.0f, 0.85f, 0.0f
    ),
    THUNDER_RIFT(
            8, "thunder_rift", keyOf("thunder_rift"),
            "ЭПОХА VIII (ФИНАЛ): МОНАСТЫРЬ У РАЗЛОМА ГРОМА", "Высокогорная обитель перед битвой Богов и Уничтожителя",
            "Поговорите с Защитником обители и Верховным Ламой, призовите Богов и победите (2 волны)",
            "Осколок Грома • Небесная Мандала Богов • Молитва у Золотой Ступы",
            "Небесная Мандала Призыва 4 Буддийских Богов (Храм)",
            2, 0x3C2B0516, 0.0f, 0.20f, 0.90f
    );

    public final int index;
    public final String id;
    public final RegistryKey<World> dimensionKey;
    public final String title;
    public final String subtitle;
    public final String mainObjective;
    public final String sideObjective;
    public final String ritualName;
    public final int totalWaves;
    public final int overlayTintArgb;
    public final float sepiaLevel;
    public final float cyberLevel;
    public final float stormLevel;

    TuvaEra(int index, String id, RegistryKey<World> dimensionKey,
            String title, String subtitle, String mainObjective, String sideObjective, String ritualName,
            int totalWaves, int overlayTintArgb, float sepiaLevel, float cyberLevel, float stormLevel) {
        this.index = index;
        this.id = id;
        this.dimensionKey = dimensionKey;
        this.title = title;
        this.subtitle = subtitle;
        this.mainObjective = mainObjective;
        this.sideObjective = sideObjective;
        this.ritualName = ritualName;
        this.totalWaves = totalWaves;
        this.overlayTintArgb = overlayTintArgb;
        this.sepiaLevel = sepiaLevel;
        this.cyberLevel = cyberLevel;
        this.stormLevel = stormLevel;
    }

    private static RegistryKey<World> keyOf(String name) {
        return RegistryKey.of(RegistryKeys.WORLD, new Identifier(TuvaChroniclesMod.MOD_ID, name));
    }

    public static TuvaEra byIndex(int idx) {
        for (TuvaEra e : values()) {
            if (e.index == idx) return e;
        }
        return HOME;
    }

    public static TuvaEra fromWorld(World world) {
        if (world == null) return HOME;
        RegistryKey<World> key = world.getRegistryKey();
        for (TuvaEra e : values()) {
            if (e.dimensionKey.equals(key)) return e;
        }
        return HOME;
    }

    public TuvaEra next() {
        if (this.index >= THUNDER_RIFT.index) return HOME;
        return byIndex(this.index + 1);
    }
}

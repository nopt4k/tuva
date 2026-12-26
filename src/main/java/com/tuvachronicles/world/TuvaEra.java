package com.tuvachronicles.world;

import com.tuvachronicles.TuvaChroniclesMod;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public enum TuvaEra {
    HOME(
            0, "overworld", World.OVERWORLD,
            "ДОМ — НАСТОЯЩЕЕ", "Уютный старт перед прыжком во времени",
            "Найдите Часы Времени в сундуке и нажмите ПКМ",
            "Осмотрите стартовый дом",
            0, 0x00000000, 0.0f, 0.0f, 0.0f
    ),
    SCYTHIAN(
            1, "scythian", keyOf("scythian"),
            "ЭПОХА I: СКИФЫ И КУРГАН АРЖААН", "IX–VII века до н.э. — Золотая степь",
            "Отразите 3 волны кочевников и победите Степного Вождя",
            "Соберите 3 Золота Кургана Аржаан из степных тайников",
            3, 0x26D9822B, 0.35f, 0.0f, 0.0f
    ),
    MONGOL(
            2, "mongol", keyOf("mongol"),
            "ЭПОХА II: КАГАНАТЫ И МОНГОЛЬСКАЯ ИМПЕРИЯ", "XIII–XVIII века — Штурм лагеря",
            "Прорвите 3 волны степного лагеря и победите Ханского Полководца",
            "Найдите 3 Древних Свитка Каганата в юртах",
            3, 0x164AA3FF, 0.08f, 0.0f, 0.0f
    ),
    BELOTSARSK_1914(
            3, "belotsarsk", keyOf("belotsarsk"),
            "ЭПОХА III: БЕЛОЦАРСК — 1914 ГОД", "Протекторат и защита таёжного обоза",
            "Защитите обоз от 3 волн бандитов и одолейте Главаря шайки",
            "Соберите 3 Депеши Белоцарска на заставе",
            3, 0x247A8F99, 0.25f, 0.0f, 0.0f
    ),
    FRONT_1941(
            4, "front_1941", keyOf("front_1941"),
            "ЭПОХА IV: ТНР — 1941–1944 ГОДЫ", "Фронт, обстрелы и оборона позиций",
            "Выстойте под миномётным огнём (4 волны) и уничтожьте Бронированного Командира",
            "Найдите 3 Фронтовых Ящика ТНР в окопах",
            4, 0x3330414D, 0.10f, 0.0f, 0.15f
    ),
    MODERN_KYZYL(
            5, "modern_kyzyl", keyOf("modern_kyzyl"),
            "ЭПОХА V: КЫЗЫЛ — НАШЕ ВРЕМЯ", "Площадь «Центр Азии» и напитки из Минусинска",
            "Поговорите с псами, закупитесь в ларьке и уничтожьте Развед-дрон «Шанхай-01»",
            "Найдите 3 Кызыльские Шаурмы для разумных псов",
            2, 0x0888CCFF, 0.0f, 0.0f, 0.0f
    ),
    DOG_EMPIRE(
            6, "dog_empire", keyOf("dog_empire"),
            "ЭПОХА VI: ВЕЛИКАЯ ИМПЕРИЯ РАЗУМНЫХ ПСОВ", "Тыва — Сверхдержава! Псы захватили планету",
            "Прорвите 4 волны Имперской Гвардии и свергните Императора Алабая Великого",
            "Выкрадите 3 Имперских Указа Великой Тывы",
            4, 0x2AE09A24, 0.12f, 0.10f, 0.0f
    ),
    SHANGHAI_2099(
            7, "shanghai_2099", keyOf("shanghai_2099"),
            "ШАНХАЙ — 2099", "Кибернетическое будущее • Войдите в мега-здание",
            "Войдите в мега-здание, переживите ярость кибер-псов и уничтожьте «Рекса-9000»",
            "Взломайте и соберите 3 Кибер-Ядра Шанхая",
            4, 0x38320A52, 0.0f, 0.90f, 0.0f
    ),
    THUNDER_RIFT(
            8, "thunder_rift", keyOf("thunder_rift"),
            "ЭПОХА VIII (ФИНАЛ): РАЗЛОМ ГРОМА", "Мега-Разумный Титан-Пёс ломает саму реальность",
            "Уклоняйтесь от взрывов земли и победите Титана-Пса, чтобы вернуться домой!",
            "Соберите 3 Осколка Разлома Грома во время битвы",
            2, 0x422B0516, 0.0f, 0.25f, 0.95f
    );

    public final int index;
    public final String id;
    public final RegistryKey<World> dimensionKey;
    public final String title;
    public final String subtitle;
    public final String mainObjective;
    public final String sideObjective;
    public final int totalWaves;
    public final int overlayTintArgb;
    public final float sepiaLevel;
    public final float cyberLevel;
    public final float stormLevel;

    TuvaEra(int index, String id, RegistryKey<World> dimensionKey,
            String title, String subtitle, String mainObjective, String sideObjective,
            int totalWaves, int overlayTintArgb, float sepiaLevel, float cyberLevel, float stormLevel) {
        this.index = index;
        this.id = id;
        this.dimensionKey = dimensionKey;
        this.title = title;
        this.subtitle = subtitle;
        this.mainObjective = mainObjective;
        this.sideObjective = sideObjective;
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

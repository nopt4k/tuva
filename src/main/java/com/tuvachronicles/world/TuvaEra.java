package com.tuvachronicles.world;

import com.tuvachronicles.TuvaChroniclesMod;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public enum TuvaEra {
    HOME(0, "overworld", World.OVERWORLD,
            "РОДНАЯ ДЕРЕВНЯ ТЫВЫ", "Уютная деревня перед великим прыжком во времени",
            "Осмотрите дом, возьмите Рюкзак и Часы Времени в сундуке и нажмите ПКМ",
            "Колодец Чайной • Скачка на коне • Соседи", "Домашний очаг",
            0, 0x00000000, 0.0f, 0.0f, 0.0f, 0xFFE6A832),
    STONE_AGE(1, "stone_age", keyOf("stone_age"),
            "ЭПОХА I: КАМЕННЫЙ ВЕК ТЫВЫ", "Древние охотники Саян — стоянка у скал и костров",
            "Возьмите кремнёвое копьё у Вождя стоянки и отбейте 4 волны",
            "Тотем Мамонта • Ритуал • Поручение • Очаг • Засада", "Ритуал Первого Огня Саян",
            4, 0x16B09A6A, 0.18f, 0.0f, 0.0f, 0xFFD2A668),
    BRONZE_AGE(2, "bronze_age", keyOf("bronze_age"),
            "ЭПОХА II: БРОНЗОВЫЙ ВЕК (ОКУНЕВО)", "Каменные стелы, плавильни и первые воины бронзы",
            "Возьмите бронзовый топор у Вождя и защитите поселение (4 волны)",
            "Бронзовое Зеркало • Стелы • Поручение • Трапезная • Засада", "Ритуал Окуневских Стел",
            4, 0x1CC88E38, 0.22f, 0.0f, 0.0f, 0xFFE09F3E),
    SCYTHIAN(3, "scythian", keyOf("scythian"),
            "ЭПОХА III: СКИФЫ И КУРГАН АРЖААН", "IX–VII века до н.э. — Стойбище в Саянской степи",
            "Возьмите скифское оружие у Воеводы и отразите 4 волны кочевников",
            "Золото Аржаана • Ритуал Оленя • Скачка • Трапезная • Засада", "Ритуал Золотого Оленя",
            4, 0x20D9822B, 0.28f, 0.0f, 0.0f, 0xFFFFAA2B),
    HUNNU(4, "hunnu", keyOf("hunnu"),
            "ЭПОХА IV: ИМПЕРИЯ ХУННУ", "II век до н.э. — Ставка степных всадников",
            "Получите тяжёлый лук хунну у Темника и отразите 4 волны конницы",
            "Печать Шаньюя • Ритуал • Поручение • Кухня • Засада", "Ритуал Знамени Шаньюя",
            4, 0x1ED4722C, 0.24f, 0.0f, 0.0f, 0xFFE86A2C),
    TURKIC_KHAGANATE(5, "turkic_khaganate", keyOf("turkic_khaganate"),
            "ЭПОХА V: ТЮРКСКИЙ КАГАНАТ", "VII–VIII века — Рунические камни и батыры",
            "Возьмите саблю Кылыч у Батыра и отбейте 4 волны всадников",
            "Руническая Табличка • Тэнгри • Поручение • Чайная • Засада", "Ритуал Тэнгри",
            4, 0x143898E8, 0.06f, 0.0f, 0.0f, 0xFF38B6FF),
    POR_BAZHYN(6, "por_bazhyn", keyOf("por_bazhyn"),
            "ЭПОХА VI: КРЕПОСТЬ ПОР-БАЖЫН", "Уйгурский Каганат — Глинобитная крепость на острове",
            "Получите Алебарду стража у Коменданта и удержите крепость (5 волн)",
            "Свиток Пор-Бажына • Ритуал • Поручение • Трапезная • Засада", "Ритуал Огня Пор-Бажына",
            5, 0x1EC86A42, 0.20f, 0.0f, 0.0f, 0xFFE87A48),
    MONGOL(7, "mongol", keyOf("mongol"),
            "ЭПОХА VII: КАГАНАТЫ И ОРДА", "XIII–XVIII века — Шаманизм, юрты и Великий Шаман",
            "Получите набор Шамана, поговорите с Сотником и отбейте 5 волн Орды",
            "Свиток Орды • Оваа • Хөөмей/Скачка • «Алдын-Шай» • Засада", "Великий Ритуал Оваа и Духов-Волков",
            5, 0x144AA3FF, 0.08f, 0.0f, 0.0f, 0xFF4FC3F7),
    DZUNGAR(8, "dzungar", keyOf("dzungar"),
            "ЭПОХА VIII: ДЖУНГАРСКОЕ ХАНСТВО", "XVII век — Степные укрепления и первые пищали",
            "Возьмите фитильную пищаль у Нойона и отразите 4 волны",
            "Знамя Ханства • Громовой Бубен • Поручение • Чайная • Засада", "Ритуал Громового Бубна",
            4, 0x186E8294, 0.16f, 0.0f, 0.0f, 0xFF8AA8C0),
    URYANKHAI(9, "uryankhai", keyOf("uryankhai"),
            "ЭПОХА IX: УРЯНХАЙСКИЙ КРАЙ", "XVIII–XIX века — Таёжные охотники и зимовья",
            "Получите кремнёвое ружьё у Старшины и защитите зимовье (4 волны)",
            "Охотничий Оберег • Дух Тайги • Поручение • Трактир • Засада", "Ритуал Хозяина Тайги",
            4, 0x165A8E62, 0.14f, 0.0f, 0.0f, 0xFF66BB6A),
    BELOTSARSK_1914(10, "belotsarsk", keyOf("belotsarsk"),
            "ЭПОХА X: БЕЛОЦАРСК — 1914 ГОД", "Сибирский посёлок у Енисея и защита обоза",
            "Получите револьверы у Офицера заставы и отразите 4 волны",
            "Депеша • Обряд Артыш • Письмо Купцу • Чайная 1914 • Засада", "Обряд Освящения Дороги «Артыш»",
            4, 0x1E7A8F99, 0.22f, 0.0f, 0.0f, 0xFF90A4AE),
    TNR_1921(11, "tnr_1921", keyOf("tnr_1921"),
            "ЭПОХА XI: РОЖДЕНИЕ ТНР — 1921", "Революционная застава и кавалерийские отряды",
            "Возьмите шашку у Командира отряда и удержите площадь (5 волн)",
            "Декрет ТНР 1921 • Ритуал • Поручение • Столовая • Засада", "Обряд Единства Республики",
            5, 0x22B84A38, 0.20f, 0.0f, 0.0f, 0xFFE5533D),
    FRONT_1941(12, "front_1941", keyOf("front_1941"),
            "ЭПОХА XII: УКРЕПРАЙОН ТНР — 1941", "Прифронтовая деревня, окопы, ДОТ и ППШ-41",
            "Возьмите Мосина и ППШ-41 у Комиссара и удержите рубеж (5 волн)",
            "Ящик ТНР • Вечный Костёр • Аптечка • Полевая Кухня • Засада", "Ритуал Огненного Оберега Воинов",
            5, 0x2C30414D, 0.12f, 0.0f, 0.16f, 0xFF607D8B),
    SOVIET_TUVA(13, "soviet_tuva", keyOf("soviet_tuva"),
            "ЭПОХА XIII: СОВЕТСКАЯ ТУВА — 1970-е", "Большая стройка, ДК, хрущёвки и АК-47",
            "Получите АК-47 у Старшины и отразите 4 волны диверсантов",
            "Значок • Ритуал • Поручение • Столовая №1 • Засада", "Ритуал Енисейского Света",
            4, 0x105CA8E6, 0.05f, 0.0f, 0.0f, 0xFF42A5F5),
    NINETIES_KYZYL(14, "nineties_kyzyl", keyOf("nineties_kyzyl"),
            "ЭПОХА XIV: ЛИХИЕ 90-е В КЫЗЫЛЕ", "Вечерние дворы, ларьки, рынок и разборки",
            "Возьмите охотничий обрез у Оперативника и зачистите район (4 волны)",
            "Кассета 90-х • Ритуал • Поручение • Шашлычная • Засада", "Ритуал Вечерних Дворов",
            4, 0x243E3A58, 0.10f, 0.05f, 0.0f, 0xFF9575CD),
    MODERN_KYZYL(15, "modern_kyzyl", keyOf("modern_kyzyl"),
            "ЭПОХА XV: КЫЗЫЛ — НАШЕ ВРЕМЯ", "Проспект с хрущёвками, театр и «Центр Азии»",
            "Закупитесь в «Минусинске», погладьте псов и отбейте дронов (4 волны)",
            "Шаурма • Ак Чем • Погладить пса • «Тос-Карак» • Засада", "Обряд Белой Пищи «Ак Чем»",
            4, 0x0688CCFF, 0.0f, 0.0f, 0.0f, 0xFF29B6F6),
    DOG_EMPIRE(16, "dog_empire", keyOf("dog_empire"),
            "ЭПОХА XVI: ВЕЛИКАЯ ИМПЕРИЯ ПСОВ", "Мраморно-золотой мегаполис Столицы Планеты",
            "Возьмите Золотую Глефу у Повстанцев и свергните Алабая (5 волн)",
            "Указ • Золотой Фонтан • Пёс • «Царский Пир» • Засада", "Ритуал Степного Ветра",
            5, 0x22E09A24, 0.08f, 0.08f, 0.0f, 0xFFFFCA28),
    SHANGHAI_2099(17, "shanghai_2099", keyOf("shanghai_2099"),
            "ЭПОХА XVII: ШАНХАЙ — 2099", "Неоновый мегаполис и 58-блоковая Башня кибер-псов",
            "Возьмите Плазму и Неоновую Катану и штурмуйте Башню (5 волн)",
            "Кибер-Ядро • Голо-Алтарь • Терминал • «Неон-Шай» • Засада", "Кибер-Шаманский Взлом Матрицы",
            5, 0x30320A52, 0.0f, 0.85f, 0.0f, 0xFFE040FB),
    MOON_2150(18, "moon_2150", keyOf("moon_2150"),
            "ЭПОХА XVIII: ЛУНА — 2150 (СТАНЦИЯ «САЯНЫ»)", "Лунные купола, космопорт и орбитальные кибер-войска",
            "Наденьте скафандр, возьмите Рельсотрон и удержите космопорт (5 волн)",
            "Лунный Кристалл • Ритуал • Поручение • Космо-Бар • Засада", "Ритуал Орбитального Резонанса",
            5, 0x20102848, 0.0f, 0.45f, 0.0f, 0xFF00E5FF),
    TIME_CRASH_2200(19, "time_crash_2200", keyOf("time_crash_2200"),
            "ЭПОХА XIX: КРАХ ВРЕМЕНИ — 2200", "Расколотый город будущего — реальность рушится",
            "Возьмите Гравитационный Молот и прорвитесь к Разлому (5 волн)",
            "Хроно-Сфера • Ритуал • Поручение • Хроно-Кафе • Засада", "Ритуал Хроно-Стабилизации",
            5, 0x2E380C5E, 0.0f, 0.65f, 0.35f, 0xFFB388FF),
    THUNDER_RIFT(20, "thunder_rift", keyOf("thunder_rift"),
            "ЭПОХА XX: РАЗЛОМ ГРОМА (ТИТАН-УНИЧТОЖИТЕЛЬ)", "Высокогорный монастырь и 3-фазный Титан-Уничтожитель",
            "Соберите все 20 Реликвий ради Богов и одолейте 3 фазы Уничтожителя!",
            "Осколок Грома • Небесная Мандала • Ступа • Колокол • Засада", "Небесная Мандала (Нужны 20/20 Реликвий!)",
            2, 0x382B0516, 0.0f, 0.20f, 0.90f, 0xFFFF2244),
    INTERDIMENSIONAL_VOID(21, "interdimensional_void", keyOf("interdimensional_void"),
            "ФИНАЛ: МЕЖПРОСТРАНСТВО (СЛОМАННЫЕ ЧАСЫ!)", "Обломки всех 20 эпох в пустоте — 10 волн на выживание!",
            "Переживите все 10 волн врагов из всех эпох и почините Часы Времени!",
            "Выживание в пустоте — 10 волн всех эпох!", "Импульс Починки Времени",
            10, 0x2A1A0636, 0.0f, 0.55f, 0.70f, 0xFFFFFFFF);

    public final int index;
    public final String id;
    public final RegistryKey<World> dimensionKey;
    public final String title, subtitle, mainObjective, sideObjective, ritualName;
    public final int totalWaves, overlayTintArgb, transitionColorRgb;
    public final float sepiaLevel, cyberLevel, stormLevel;

    TuvaEra(int index, String id, RegistryKey<World> dimensionKey, String title, String subtitle,
            String mainObjective, String sideObjective, String ritualName, int totalWaves,
            int overlayTintArgb, float sepiaLevel, float cyberLevel, float stormLevel, int transitionColorRgb) {
        this.index = index; this.id = id; this.dimensionKey = dimensionKey;
        this.title = title; this.subtitle = subtitle; this.mainObjective = mainObjective;
        this.sideObjective = sideObjective; this.ritualName = ritualName; this.totalWaves = totalWaves;
        this.overlayTintArgb = overlayTintArgb; this.sepiaLevel = sepiaLevel;
        this.cyberLevel = cyberLevel; this.stormLevel = stormLevel; this.transitionColorRgb = transitionColorRgb;
    }

    private static RegistryKey<World> keyOf(String name) {
        return RegistryKey.of(RegistryKeys.WORLD, new Identifier(TuvaChroniclesMod.MOD_ID, name));
    }

    public static TuvaEra byIndex(int idx) {
        for (TuvaEra e : values()) if (e.index == idx) return e;
        return HOME;
    }

    public static TuvaEra fromWorld(World world) {
        if (world == null) return HOME;
        RegistryKey<World> key = world.getRegistryKey();
        for (TuvaEra e : values()) if (e.dimensionKey.equals(key)) return e;
        return HOME;
    }

    public TuvaEra next() {
        if (this.index >= INTERDIMENSIONAL_VOID.index) return HOME;
        return byIndex(this.index + 1);
    }
}

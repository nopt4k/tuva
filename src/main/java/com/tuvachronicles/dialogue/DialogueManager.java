package com.tuvachronicles.dialogue;

import com.tuvachronicles.campaign.CampaignManager;
import com.tuvachronicles.campaign.DogJokes;
import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.network.ModNetworking;
import com.tuvachronicles.network.ModNetworking.DialogueOption;
import com.tuvachronicles.sound.ModSounds;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Random;

/**
 * Tuva Time Chronicles v6.0 Dialogue System:
 * - Extra culinary/delivery side quests right inside every Cafe (4 side quests per era!).
 * - STRICT ONE-TIME free meal per player per cafe (cannot farm infinite free meals!).
 * - Ambient era-specific greetings for wandering settlement citizens (replacing vanilla villagers).
 */
public class DialogueManager {
    private static final Random RNG = new Random();

    public static void openDialogue(ServerPlayerEntity player, String dialogueId) {
        MinecraftServer server = player.getServer();

        // Ambient wandering era citizens reply with atmospheric Russian lines in chat!
        if (dialogueId.startsWith("ambient_")) {
            sendAmbientGreeting(player, dialogueId);
            return;
        }

        switch (dialogueId) {
            // ======================== STARTER VILLAGE ========================
            case "home_neighbor" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Сосед-Табунщик", "РОДНАЯ ДЕРЕВНЯ ТЫВЫ", 0xFF81C784,
                    "Экии, соседи! Рядом с крытым загоном стоит оседланный конь — проскачи на нём 25 метров (ПКМ по лошади) или передай весточку в Чайную «Степной Очаг»! А Часы Времени и плеер ждут в сундуке вашего дома.",
                    List.of(
                            new DialogueOption("📜 Передать весточку от Табунщика в Чайную", "unlock_cafe_home"),
                            new DialogueOption("🐴 Пойду сначала проскачу 25 метров на лошади!", "close")
                    )
            );
            case "home_cafe_host" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.HOME);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.HOME);
                if (!unlocked) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Чайной «Степной Очаг»", "ДЕРЕВЕНСКАЯ ЧАЙНАЯ • ПОРУЧЕНИЕ", 0xFFFFB74D,
                            "Экии! Бесплатный обед выдаю только один раз и только за помощь! Выбери поручение: проскачи 25 м на коне, передай весть от Соседа-Табунщика ИЛИ набери мне свежей воды из деревенского колодца!",
                            List.of(
                                    new DialogueOption("🪣 Поручение: Набрать воды из колодца и растопить печь!", "cafe_task_home"),
                                    new DialogueOption("Пойду к Соседу-Табунщику или на коня!", "close")
                            )
                    );
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Чайной «Степной Очаг»", "ДЕРЕВЕНСКАЯ ЧАЙНАЯ • ОБЕД ПОЛУЧЕН", 0xFF90A4AE,
                            "Ты уже получил свой бесплатный тувинский обед в нашей чайной! Бери Часы Времени в доме — в следующих эпохах тебя ждут новые кафе и блюда!",
                            List.of(
                                    new DialogueOption("👢 Проверить награду: Тувинские сапоги «Кадыг идик»", "armor_boots"),
                                    new DialogueOption("Спасибо, отправляемся в путь!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Чайной «Степной Очаг»", "ДЕРЕВЕНСКАЯ ЧАЙНАЯ • ОТКРЫТО (1 РАЗ!)", 0xFFFFCA28,
                            "Спасибо за помощь! Твой бесплатный обед готов (выдаётся один раз): Буузы, Хуужуур, горячий Сүттүг шай и Хойтпак — и возьми в дорогу Тувинские сапоги «Кадыг идик»!",
                            List.of(
                                    new DialogueOption("🥟 Забрать свой бесплатный Тувинский Обед (1 раз)", "feast_home"),
                                    new DialogueOption("👢 Получить Тувинские сапоги «Кадыг идик» (Броня)", "armor_boots"),
                                    new DialogueOption("Зайду чуть позже", "close")
                            )
                    );
                }
            }

            // ======================== ERA I: SCYTHIAN ========================
            case "scythian_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Скифский Воевода", "ЭПОХА I • ЗАЩИТНИК СТОЙБИЩА", 0xFFFF7043,
                    "На наше стойбище из семи юрт идут не просто разбойники — у них есть Скифские Всадники, Знахари-лекари (лечат своих!) и Щитоносцы! Берите оружие, осмотрите красные скалы и скажите, когда начинать оборону!",
                    List.of(
                            new DialogueOption("🏹 Взять Скифское снаряжение (Лук, Сабля, Щит, Стрелы)", "gear_era1"),
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ СТОЙБИЩА! (3 волны разных классов)", "start_battle"),
                            new DialogueOption("Мы ещё погуляем и выполним квесты", "close")
                    )
            );
            case "scythian_elder" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Скифский Старейшина", "ЭПОХА I • КУРГАН АРЖААН", 0xFFFFB300,
                    "На восточном красном холме сияет Золотой Курган Аржаан. Поднимись по ступеням за Золотом Аржаана, а я помогу провести «Ритуал Золотого Оленя»!",
                    List.of(
                            new DialogueOption("☀ Провести «Ритуал Золотого Оленя»!", "do_ritual"),
                            new DialogueOption("Пойдём на курган!", "close")
                    )
            );
            case "scythian_shepherd" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Степной Табунщик", "ЭПОХА I • КОННАЯ СКАЧКА", 0xFF66BB6A,
                    "У нашего круглого загона «Кашаа» стоят оседланные Скифские Скакуны! Садись верхом (ПКМ по коню) и проскачи 25 метров по степи, или помоги мне накормить стадо!",
                    List.of(
                            new DialogueOption("🐴 Помочь Табунщику накормить стадо в загоне", "errand_era1"),
                            new DialogueOption("Сажусь на коня и скачу по степи!", "close")
                    )
            );
            case "scythian_cafe_host" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.SCYTHIAN);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.SCYTHIAN);
                if (!unlocked) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Трапезной Юрты", "ЭПОХА I • ЗАДАНИЕ ТРАПЕЗНОЙ", 0xFFFF9800,
                            "Бесплатный кочевой пир (1 раз!) нужно заслужить! Можешь проскакать 25 м на скакуне, помочь Табунщику ИЛИ выполнить моё кулинарное поручение — собрать ароматный степной чабрец для бульона!",
                            List.of(
                                    new DialogueOption("🌿 Поручение Трапезной: Собрать степной чабрец и дрова!", "cafe_task_era1"),
                                    new DialogueOption("Иду к Табунщику и скакунам!", "close")
                            )
                    );
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Трапезной Юрты", "ЭПОХА I • ОБЕД УЖЕ ПОЛУЧЕН", 0xFF90A4AE,
                            "Ты уже получил свой бесплатный пир в Скифской трапезной! Удачи в обороне против всадников и знахарей!",
                            List.of(
                                    new DialogueOption("🛡 Проверить награду: Степные поножи «Чүвүр»", "armor_trousers"),
                                    new DialogueOption("Спасибо!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Трапезной Юрты", "ЭПОХА I • ТРАПЕЗНАЯ ОТКРЫТА (1 РАЗ!)", 0xFFFFD54F,
                            "Отличная работа! Забирай свой бесплатный Кочевой Пир (Согажа, Хуужуур, Боорзаки и Сүттүг шай — один раз!) и прими Степные поножи «Чүвүр»!",
                            List.of(
                                    new DialogueOption("🍖 Забрать свой бесплатный Кочевой Пир (1 раз)", "feast_era1"),
                                    new DialogueOption("🛡 Получить Степные поножи «Чүвүр» (Броня)", "armor_trousers"),
                                    new DialogueOption("Позже поем!", "close")
                            )
                    );
                }
            }

            // ======================== ERA II: HORDE ========================
            case "mongol_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Сотник Степного Аала", "ЭПОХА II • ВОЕННЫЙ КОМАНДИР", 0xFF29B6F6,
                    "Осторожно! Вражеские отряды Орды идут с Конными Всадниками, Степными Лекарями и Тяжёлыми Багатурами со щитами! Сначала загляни к Великому Шаману за бубном и Медвежьей лапой, поешь в трактире — и начинаем оборону!",
                    List.of(
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ ААЛА! (3 волны разных классов)", "start_battle"),
                            new DialogueOption("🛡 Выдать стрелы и саблю", "gear_era2"),
                            new DialogueOption("Сначала осмотрим водопад, юрты и Шамана!", "close")
                    )
            );
            case "tuva_shaman" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Великий Шаман Тывы", "ЭПОХА II • ШАМАНИЗМ, БУБЕН И ХӨӨМЕЙ", 0xFFAB47BC,
                    "Прими мой Шаманский Бубен «Дүңгүр», Амулет Горлового Пения «Хөөмей» и Медвежью лапу (чтобы гладить собак). У священного Оваа мы призовём 2 верных Духов-Волков!",
                    List.of(
                            new DialogueOption("🥁 Получить набор Шамана (Бубен + Хөөмей + Медвежья лапа)", "give_shaman_kit"),
                            new DialogueOption("🐺 Провести Ритуал Оваа (Призвать 2 Духов-Волков!)", "do_ritual"),
                            new DialogueOption("Благодарю, Шаман!", "close")
                    )
            );
            case "mongol_herder" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Хранитель Табуна", "ЭПОХА II • ХӨӨМЕЙ И СКАЧКА", 0xFF4DD0E1,
                    "У нашего каменного загона с коновязью ждут Ханские Скакуны! Проскачи 25 метров верхом ИЛИ исполни горловое пение Хөөмей — откроешь трактир «Алдын-Шай»!",
                    List.of(
                            new DialogueOption("🎶 Исполнить Хөөмей для табуна", "errand_era2"),
                            new DialogueOption("Поскачу на Ханском Скакуне!", "close")
                    )
            );
            case "mongol_cafe_host" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.MONGOL);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.MONGOL);
                if (!unlocked) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Трактира «Алдын-Шай»", "ЭПОХА II • ЗАДАНИЕ ТРАКТИРА", 0xFFFF9800,
                            "Даром в ханском трактире не кормим! Проскачи 25 м на коне, спой Хөөмей табуну ИЛИ выполни моё поручение — разнеси горячий чай дозорным на вышках!",
                            List.of(
                                    new DialogueOption("🍵 Поручение Трактира: Разнести чай дозорным на вышках!", "cafe_task_era2"),
                                    new DialogueOption("Пойду к Хранителю Табуна!", "close")
                            )
                    );
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Трактира «Алдын-Шай»", "ЭПОХА II • ОБЕД УЖЕ ПОЛУЧЕН", 0xFF90A4AE,
                            "Ты уже получил свой бесплатный ханский пир здесь! Береги силы для боя с конными лучниками!",
                            List.of(
                                    new DialogueOption("👘 Проверить награду: Тувинский халат-броня «Дээл»", "armor_deel"),
                                    new DialogueOption("Спасибо!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Трактира «Алдын-Шай»", "ЭПОХА II • ТРАКТИР ОТКРЫТ (1 РАЗ!)", 0xFFFFD54F,
                            "За отличную помощь держи свой бесплатный Ханский Пир (выдаётся 1 раз!) и главный доспех — Тувинский халат-броню «Дээл»!",
                            List.of(
                                    new DialogueOption("🥟 Забрать свой бесплатный Ханский Пир (1 раз)", "feast_era2"),
                                    new DialogueOption("👘 Получить Тувинский халат-броню «Дээл» (Нагрудник!)", "armor_deel"),
                                    new DialogueOption("Зайду позже!", "close")
                            )
                    );
                }
            }

            // ======================== ERA III: BELOTSARSK 1914 ========================
            case "commander_1914" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Офицер Заставы 1914", "ЭПОХА III • БЕЛОЦАРСК (7 ИЗБ)", 0xFFFF8A65,
                    "У банды из сибирской тайги есть Таёжные Всадники, Полевые Санитары и Громилы со щитами! Осмотрите посёлок, пристань на Енисее, конюшню и Чайную — и берите у меня Револьвер 1914!",
                    List.of(
                            new DialogueOption("🔫 Получить Револьвер 1914", "gear_era3"),
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ БЕЛОЦАРСКА! (3 волны)", "start_battle"),
                            new DialogueOption("Сначала осмотрим тайгу и пристань", "close")
                    )
            );
            case "guide_1914" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Проводник Обоза 1914", "ЭПОХА III • ОБРЯД АРТЫШ", 0xFFFFCA28,
                    "У моста через Енисей тлеет можжевельник «Артыш» — проведём обряд освящения дороги! А ещё передай Купцу Белоцарска, что обоз пришёл без потерь.",
                    List.of(
                            new DialogueOption("🌿 Провести Обряд «Артыш» у Енисея!", "do_ritual"),
                            new DialogueOption("🩺 Подлечить команду", "heal_team"),
                            new DialogueOption("Передам весть купцу!", "close")
                    )
            );
            case "merchant_1914" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Купец Белоцарска", "ЭПОХА III • ПОРУЧЕНИЕ КУПЦА", 0xFFFFB74D,
                    "Весть от Проводника обоза? Товар в целости? Золотые люди! В Чайной «У Енисея» вас теперь угостят обедом и подарят Тувинскую шапку «Бөрт»!",
                    List.of(
                            new DialogueOption("📜 Передать весть от Проводника", "errand_era3"),
                            new DialogueOption("Удачной торговли!", "close")
                    )
            );
            case "cafe_1914_host" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.BELOTSARSK_1914);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.BELOTSARSK_1914);
                if (!unlocked) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяин Чайной «У Енисея» (1914)", "ЭПОХА III • ЗАДАНИЕ ЧАЙНОЙ", 0xFFFF9800,
                            "Просто так не угощаю! Помоги Купцу с вестью, проскачи 25 м на коне из конюшни ИЛИ проверь для меня бочки с чаем на деревянной пристани у Енисея!",
                            List.of(
                                    new DialogueOption("🛢 Поручение Чайной: Проверить бочки с чаем на пристани!", "cafe_task_era3"),
                                    new DialogueOption("Иду к Купцу!", "close")
                            )
                    );
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяин Чайной «У Енисея» (1914)", "ЭПОХА III • ОБЕД УЖЕ ПОЛУЧЕН", 0xFF90A4AE,
                            "Твой бесплатный сибирско-тувинский обед уже выдан! Держите крепче револьверы!",
                            List.of(
                                    new DialogueOption("👒 Проверить награду: Тувинская шапка «Бөрт»", "armor_hat"),
                                    new DialogueOption("Спасибо!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяин Чайной «У Енисея» (1914)", "ЭПОХА III • ЧАЙНАЯ ОТКРЫТА (1 РАЗ!)", 0xFFFFD54F,
                            "Вот это помощники! Забирай свой бесплатный обед с квасом (1 раз!) и нарядную Тувинскую шапку «Бөрт»!",
                            List.of(
                                    new DialogueOption("🥟 Забрать бесплатный Обед Чайной 1914 (1 раз)", "feast_era3"),
                                    new DialogueOption("👒 Получить Тувинскую шапку «Бөрт» (Шлем!)", "armor_hat"),
                                    new DialogueOption("Позже!", "close")
                            )
                    );
                }
            }

            // ======================== ERA IV: FRONT 1941 ========================
            case "commissar_1941" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Комиссар ТНР (1941)", "ЭПОХА IV • ПРИФРОНТОВАЯ ДЕРЕВНЯ (8 ИЗБ)", 0xFF66BB6A,
                    "Товарищи! Враг бросает в бой Кавалеристов, Фронтовых Медиков (снимайте их первыми!), Штурмовиков и Снайперов под прикрытием миномётов! Возьмите Мосина и начинаем оборону!",
                    List.of(
                            new DialogueOption("🎯 Получить Винтовку Мосина 1941", "gear_era4"),
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ РУБЕЖА 1941! (4 волны)", "start_battle"),
                            new DialogueOption("Сначала проверим медпалатку и Полевую Кухню", "close")
                    )
            );
            case "medic_1941" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Военный Фельдшер", "ЭПОХА IV • МЕДПАЛАТКА", 0xFF81C784,
                    "Помогите перевязать раненых в медпалатке — за это Повар Полевой Кухни выдаст вам фронтовой тувинский паёк!",
                    List.of(
                            new DialogueOption("🩺 Помочь в медпалатке (+ Хил команды)", "errand_era4"),
                            new DialogueOption("Скоро вернусь!", "close")
                    )
            );
            case "elder_1941" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Староста Деревни ТНР", "ЭПОХА IV • ВЕЧНЫЙ КОСТЁР", 0xFFFF7043,
                    "У Вечного Костра проведём «Огненный Оберег Воинов» — золотые сердца защитят от миномётных прилётов!",
                    List.of(
                            new DialogueOption("🔥 Провести Ритуал «Огненный Оберег Воинов»!", "do_ritual"),
                            new DialogueOption("Держимся!", "close")
                    )
            );
            case "cafe_1941_cook" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.FRONT_1941);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.FRONT_1941);
                if (!unlocked) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Полевой Кухни ТНР", "ЭПОХА IV • ЗАДАНИЕ КУХНИ", 0xFFFF9800,
                            "Фронтовой паёк — один раз в руки и только за дело! Помоги Фельдшеру в медпалатке, обкатай кавалерийского коня 25 м ИЛИ помоги мне доставить котелки в окопы!",
                            List.of(
                                    new DialogueOption("🍲 Поручение Кухни: Отнести горячие котелки к окопам!", "cafe_task_era4"),
                                    new DialogueOption("Иду в медпалатку!", "close")
                            )
                    );
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Полевой Кухни ТНР", "ЭПОХА IV • ПАЁК УЖЕ ВЫДАН", 0xFF90A4AE,
                            "Ты уже получил свой фронтовой паёк! Ни шагу назад, товарищ!",
                            List.of(new DialogueOption("Так точно!", "close"))
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Полевой Кухни ТНР", "ЭПОХА IV • КУХНЯ ОТКРЫТА (1 РАЗ!)", 0xFF81C784,
                            "Молодцы! Вот твой фронтовой тувинский паёк (выдаётся 1 раз): Согажа, Буузы, Боорзаки и Байкал!",
                            List.of(
                                    new DialogueOption("🍲 Забрать свой Фронтовой Паёк (1 раз)", "feast_era4"),
                                    new DialogueOption("Позже!", "close")
                            )
                    );
                }
            }

            // ======================== ERA V: MODERN KYZYL (KHRUSHCHYOVKA STREET!) ========================
            case "kyzyl_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Офицер Обороны Кызыла", "ЭПОХА V • ПРОСПЕКТ КЫЗЫЛА", 0xFF29B6F6,
                    "Добро пожаловать на родную улицу Кызыла! Вдоль дороги стоят знакомые пятиэтажки-хрущёвки, кафе «Тос-Карак», ларёк «Минусинск» и парк выгула питомцев. Познакомьтесь с псами, поешьте — и запускаем перехват дронов!",
                    List.of(
                            new DialogueOption("⚔ НАЧАТЬ ПЕРЕХВАТ ДРОНОВ «ШАНХАЙ-01»! (2 волны)", "start_battle"),
                            new DialogueOption("🐾 Потерял Медвежью лапу — дай новую!", "give_bear_paw"),
                            new DialogueOption("Погуляем ещё по улице Кызыла!", "close")
                    )
            );
            case "kyzyl_elder" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Хранитель Центра Азии", "ЭПОХА V • ОБРЯД БЕЛОЙ ПИЩИ", 0xFFFFD54F,
                    "У обелиска «Центр Азии» на набережной Енисея проведём светлый «Обряд Белой Пищи (Ак Чем)»!",
                    List.of(
                            new DialogueOption("🥛 Провести «Обряд Белой Пищи (Ак Чем)»!", "do_ritual"),
                            new DialogueOption("Отличная набережная!", "close")
                    )
            );
            case "tuva_dog_leader" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Мудрый Пёс Центра Азии", "РАЗУМНЫЕ ПСЫ КЫЗЫЛА", 0xFFFFD54F,
                    "Гав... экии! На нашей улице с хрущёвками сегодня отличный вайб! Погладь меня (или нажми Медвежьей лапой) — и я договорюсь, чтобы тебя угостили в «Тос-Карак» и в ларьке «Минусинск»!",
                    List.of(
                            new DialogueOption("😂 Расскажи прикол про псов Тывы", "tell_dog_joke"),
                            new DialogueOption("🐾 Погладить пса (Открыть Кафе и Ларёк!)", "pet_dialogue_dog"),
                            new DialogueOption("До встречи, дружище!", "close")
                    )
            );
            case "kyzyl_cafe_chef" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.MODERN_KYZYL);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.MODERN_KYZYL);
                if (!unlocked) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Шеф-Повар Кафе «Тос-Карак»", "ЭПОХА V • ЗАДАНИЕ БУУЗНОЙ", 0xFFFF9800,
                            "Бесплатный обед (1 раз!) у нас за помощь! Подружись с разумным псом на проспекте ИЛИ выполни курьерское поручение — отнеси горячие буузы жильцам хрущёвки через дорогу!",
                            List.of(
                                    new DialogueOption("🛵 Поручение «Тос-Карак»: Доставить заказ жильцам хрущёвки!", "cafe_task_era5"),
                                    new DialogueOption("Иду гладить псов!", "close")
                            )
                    );
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Шеф-Повар Кафе «Тос-Карак»", "ЭПОХА V • ОБЕД УЖЕ ПОЛУЧЕН", 0xFF90A4AE,
                            "Ты уже получил свой бесплатный тувинский обед в «Тос-Карак»! Надеюсь, буузы понравились!",
                            List.of(
                                    new DialogueOption("👘 Проверить награду: Полная Тувинская Броня", "armor_full"),
                                    new DialogueOption("Очень вкусно, спасибо!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Шеф-Повар Кафе «Тос-Карак»", "ЭПОХА V • БУУЗНАЯ ОТКРЫТА (1 РАЗ!)", 0xFFFFD54F,
                            "Добро пожаловать в «Тос-Карак»! Забирай свой бесплатный Полный Тувинский Обед (1 раз!) и недостающие части Тувинской Брони!",
                            List.of(
                                    new DialogueOption("🥟 Забрать бесплатный Полный Тувинский Обед (1 раз)", "feast_era5"),
                                    new DialogueOption("👘 Получить Полный Комплект Тувинской Брони (1 раз)", "armor_full"),
                                    new DialogueOption("Спасибо!", "close")
                            )
                    );
                }
            }
            case "minusinsk_vendor" -> {
                if (CampaignManager.isCafeUnlocked(server, TuvaEra.MODERN_KYZYL)) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Продавец Ларька «Минусинск»", "ЭПОХА V • ЛАРЁК ОТКРЫТ!", 0xFF4FC3F7,
                            "Друзьям Кызыла — свежие напитки из Минусинска: Лимонад, Квас, Тархун, Байкал и Энергетик «Саянский»!",
                            List.of(
                                    new DialogueOption("🥤 Забрать набор напитков из Минусинска!", "give_drinks"),
                                    new DialogueOption("🌯 Взять Кызыльскую шаурму", "give_shawarma"),
                                    new DialogueOption("Спасибо, брат!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Продавец Ларька «Минусинск»", "ЭПОХА V • ПОРУЧЕНИЕ", 0xFFFF9800,
                            "Сначала погладь любого разумного пса на улице или помоги с доставкой в кафе «Тос-Карак» — тогда выдам ящик Минусинских напитков!",
                            List.of(new DialogueOption("Понял, скоро вернусь!", "close"))
                    );
                }
            }

            // ======================== ERA VI: NEO-IMPERIAL METROPOLIS ========================
            case "empire_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Командир Повстанцев", "ЭПОХА VI • ПРОСПЕКТ ВЕЛИКОЙ ИМПЕРИИ", 0xFFFFCA28,
                    "Посмотри на этот грандиозный мраморно-золотой мегаполис и Триумфальную Арку! Осмотрите Имперские небоскрёбы, загляните к Послу и в «Царский Пир», берите алмазную броню — и начинаем штурм!",
                    List.of(
                            new DialogueOption("💎 Взять Алмазную броню Повстанцев", "gear_era6"),
                            new DialogueOption("⚔ НАЧАТЬ ШТУРМ ИМПЕРИИ ПСОВ! (4 волны)", "start_battle"),
                            new DialogueOption("Сначала осмотрим имперский проспект", "close")
                    )
            );
            case "dog_empire_envoy" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Посол Псовой Сверхдержавы", "ЭПОХА VI • СТОЛИЦА ПЛАНЕТЫ", 0xFFFFB300,
                    "У Золотого Фонтана проведём «Ритуал Степного Ветра», а если задобришь наших псов-горожан — откроется Имперское Кафе «Царский Пир»!",
                    List.of(
                            new DialogueOption("👑 Провести «Ритуал Коронации Степного Ветра»!", "do_ritual"),
                            new DialogueOption("🐾 Задобрить псов Империи", "errand_era6"),
                            new DialogueOption("Скоро увидимся!", "close")
                    )
            );
            case "empire_cafe_chef" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.DOG_EMPIRE);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.DOG_EMPIRE);
                if (!unlocked) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Шеф-Повар «Царского Пира»", "ЭПОХА VI • ЗАДАНИЕ КАФЕ", 0xFFFF9800,
                            "В «Царском Пире» бесплатный стол только один раз и за заслуги! Задобри псов у Посла ИЛИ выполни моё поручение — проверь приглашения у Триумфальной Арки проспекта!",
                            List.of(
                                    new DialogueOption("📜 Поручение «Царского Пира»: Доставить приглашения к Арке!", "cafe_task_era6"),
                                    new DialogueOption("Иду к Послу!", "close")
                            )
                    );
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Шеф-Повар «Царского Пира»", "ЭПОХА VI • ПИР УЖЕ ПОЛУЧЕН", 0xFF90A4AE,
                            "Ты уже получил свой королевский бесплатный обед здесь! Желаю победы над Императором Алабаем!",
                            List.of(new DialogueOption("Спасибо, Шеф!", "close"))
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Шеф-Повар «Царского Пира»", "ЭПОХА VI • КАФЕ ОТКРЫТО (1 РАЗ!)", 0xFFFFD54F,
                            "Почётный гость! Забирай свой бесплатный Имперский Тувинский Пир (1 раз)!",
                            List.of(
                                    new DialogueOption("👑 Забрать бесплатный Имперский Пир (1 раз)", "feast_era6"),
                                    new DialogueOption("Позже!", "close")
                            )
                    );
                }
            }

            // ======================== ERA VII: SHANGHAI 2099 (ARASAKA TOWER!) ========================
            case "shanghai_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Командир Штурма 2099", "ЭПОХА VII • УЛИЦА БАШНИ КОРПОРАЦИИ", 0xFFE040FB,
                    "Впереди возвышается гигантская монолитная Башня Кибер-Псов с голограммой карпа и неоновыми билбордами! Помогите Хакеру и Кибер-Баристе, берите плазму — и начинаем штурм!",
                    List.of(
                            new DialogueOption("⚡ Взять Плазменный Карабин «Шанхай-99»", "gear_era7"),
                            new DialogueOption("⚔ НАЧАТЬ ШТУРМ БАШНИ! (4 волны)", "start_battle"),
                            new DialogueOption("Сначала осмотрим неоновую улицу и голограмму", "close")
                    )
            );
            case "shanghai_hacker" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Кибер-Хакер «Сайбер-Кызыл»", "ЭПОХА VII • ВЗЛОМ И РИТУАЛ", 0xFF00E5FF,
                    "Йо! Помоги мне взломать терминал Башни — откроешь Кибер-Кафе «Неон-Шай», а ещё мы можем запустить «Кибер-Шаманский Взлом Матрицы»!",
                    List.of(
                            new DialogueOption("⚡ Провести «Кибер-Шаманский Взлом Матрицы»!", "do_ritual"),
                            new DialogueOption("💻 Взломать терминал кибер-псов", "errand_era7"),
                            new DialogueOption("🎵 Врубить «Дискошейк» на полную!", "play_diskoshejk")
                    )
            );
            case "shanghai_barista" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.SHANGHAI_2099);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.SHANGHAI_2099);
                if (!unlocked) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Кибер-Бариста «Неон-Шай»", "ЭПОХА VII • ЗАДАНИЕ КИБЕР-КАФЕ", 0xFFFF9800,
                            "Бесплатный Кибер-Сет (1 раз!) только за задание! Помоги Хакеру через дорогу ИЛИ просканируй для меня сигнал голограммы карпа перед Башней!",
                            List.of(
                                    new DialogueOption("🐟 Поручение «Неон-Шай»: Просканировать голограмму карпа!", "cafe_task_era7"),
                                    new DialogueOption("Иду к Хакеру!", "close")
                            )
                    );
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Кибер-Бариста «Неон-Шай»", "ЭПОХА VII • СЕТ УЖЕ ПОЛУЧЕН", 0xFF90A4AE,
                            "Твой бесплатный Кибер-Сет уже выдан! Разнесите «Рекса-9000» внутри Башни!",
                            List.of(new DialogueOption("Принято!", "close"))
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Кибер-Бариста «Неон-Шай»", "ЭПОХА VII • КИБЕР-КАФЕ ОТКРЫТО (1 РАЗ!)", 0xFF00E5FF,
                            "Крипто-купон подтверждён! Забирай свой бесплатный Кибер-Сет (Неон-Буузы, Хойтпак и Саянский Энергетик — 1 раз)!",
                            List.of(
                                    new DialogueOption("⚡ Забрать бесплатный Кибер-Сет (1 раз)", "feast_era7"),
                                    new DialogueOption("Позже!", "close")
                            )
                    );
                }
            }

            // ======================== ERA VIII: THUNDER RIFT ========================
            case "rift_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Страж Высокогорной Обители", "ЭПОХА VIII • ФИНАЛЬНАЯ БИТВА", 0xFFFF5252,
                    "Впереди Разлом Грома и Мега-Огромная Собака-Уничтожитель! Поговорите с Верховным Ламой у Золотой Ступы, призовите 4 Буддийских Богов с небес — и начинаем финал!",
                    List.of(
                            new DialogueOption("🍎 Получить финальный запас (Золотые яблоки + Буузы + Чай)", "gear_era8"),
                            new DialogueOption("⚔ НАЧАТЬ ФИНАЛЬНУЮ БИТВУ В РАЗЛОМЕ ГРОМА!", "start_battle"),
                            new DialogueOption("Сначала к Верховному Ламе!", "close")
                    )
            );
            case "supreme_lama" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Верховный Лама Тывы", "ЭПОХА VIII • ХРАМ И НЕБЕСНАЯ МАНДАЛА", 0xFFFFD54F,
                    "Проведи со мной «Небесную Мандалу» — и Золотой Будда, Белая Тара, Гневный Махакала и Авалокитешвара спустятся прямо с небес на битву с Уничтожителем!",
                    List.of(
                            new DialogueOption("☸ Провести Небесную Мандалу (ПРИЗВАТЬ 4 БОГОВ С НЕБЕС!)", "do_ritual"),
                            new DialogueOption("🙏 Помолиться у Золотой Ступы", "errand_era8"),
                            new DialogueOption("🔔 Ударить в Храмовый Колокол (Доп. квест 4/4!)", "cafe_task_era8")
                    )
            );
            default -> {}
        }
    }

    private static void sendAmbientGreeting(ServerPlayerEntity player, String id) {
        String[] lines = switch (id) {
            case "ambient_home" -> new String[]{
                    "§a[Житель деревни] §f«Экии! Загляни в Чайную «Степной Очаг» — там вкуснейшие буузы!»",
                    "§a[Житель деревни] §f«Слыхал, в сундуке вашего дома тикают странные Часы Времени!»"
            };
            case "ambient_scythian" -> new String[]{
                    "§e[Скифский кочевник] §f«Красные скалы сегодня горячие, а курган Аржаан сияет золотом!»",
                    "§e[Скифский кочевник] §f«Остерегайся вражеских знахарей — они лечат своих воинов в бою!»"
            };
            case "ambient_mongol" -> new String[]{
                    "§b[Житель аала] §f«Наш водопад в горах чист, как хрусталь. А Великий Шаман ждёт у Оваа!»",
                    "§b[Житель аала] §f«Ханская юрта сегодня особенно красива! Прокатись на нашем скакуне!»"
            };
            case "ambient_1914" -> new String[]{
                    "§e[Житель Белоцарска] §f«Новый посёлок растёт! На пристани у Енисея только что разгрузили чай.»",
                    "§e[Житель Белоцарска] §f«У таёжных бандитов появились всадники и санитары — будьте начеку!»"
            };
            case "ambient_1941" -> new String[]{
                    "§7[Житель ТНР 1941] §f«Тувинская Республика помогает фронту всем, чем может! Держимся!»",
                    "§7[Житель ТНР 1941] §f«Осторожнее у воронок от снарядов — вражеские медики прячутся за пехотой!»"
            };
            case "ambient_kyzyl" -> new String[]{
                    "§f[Житель Кызыла] §f«Обожаю нашу улицу с хрущёвками! Зайдёшь в «Тос-Карак» за буузами?»",
                    "§f[Житель Кызыла] §f«Разумные псы у «Центра Азии» опять спорят про экономику, ха-ха!»"
            };
            case "ambient_empire" -> new String[]{
                    "§6[Гражданин Империи] §f«Слава Великой Тыве! Какой проспект и какие золотые небоскрёбы!»",
                    "§6[Гражданин Империи] §f«Видел летающий лимузин Императора Алабая? Роскошно!»"
            };
            case "ambient_shanghai" -> new String[]{
                    "§b[Житель Шанхая-2099] §f«Эта монолитная Башня корпорации кибер-псов внушает ужас...»",
                    "§b[Житель Шанхая-2099] §f«Голограмма гигантского карпа у входа светится всю ночь напролёт!»"
            };
            default -> new String[]{
                    "§6[Монах обители] §f«Ом мани падме хум... Буддийские Боги услышат ваш зов с небес!»"
            };
        };
        player.sendMessage(Text.literal(lines[RNG.nextInt(lines.length)]), false);
    }

    public static void handleChoice(MinecraftServer server, ServerPlayerEntity player, String dialogueId, String actionId) {
        if ("close".equals(actionId)) return;
        TuvaEra curEra = TuvaEra.fromWorld(player.getServerWorld());

        switch (actionId) {
            case "start_battle" -> CampaignManager.startEraBattle(server, player);
            case "do_ritual" -> CampaignManager.performShamanicRitual(server, player);

            // NEW DIRECT CAFE CULINARY SIDE QUESTS (Unlock Cafe + Complete Side Quest Slot 3 -> 4/4!)
            case "unlock_cafe_home" -> CampaignManager.unlockCafeForEra(server, player, TuvaEra.HOME,
                    "Передана весточка от Соседа-Табунщика");
            case "cafe_task_home" -> CampaignManager.unlockCafeForEra(server, player, TuvaEra.HOME,
                    "Набрана свежая вода из колодца и растоплена печь Чайной");
            case "cafe_task_era1" -> {
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.SCYTHIAN, "Собран степной чабрец и дрова для Трапезной");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.SCYTHIAN, 3, "Кулинарное поручение Трапезной (чабрец)");
            }
            case "cafe_task_era2" -> {
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.MONGOL, "Горячий чай доставлен дозорным на вышки");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.MONGOL, 3, "Кулинарное поручение «Алдын-Шай» (чай дозорным)");
            }
            case "cafe_task_era3" -> {
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.BELOTSARSK_1914, "Бочки с чаем на пристани Енисея проверены");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.BELOTSARSK_1914, 3, "Поручение Чайной 1914 (бочки на пристани)");
            }
            case "cafe_task_era4" -> {
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.FRONT_1941, "Горячие котелки доставлены бойцам в окопы");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.FRONT_1941, 3, "Поручение Полевой Кухни (котелки в окопы)");
            }
            case "cafe_task_era5" -> {
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.MODERN_KYZYL, "Заказ горячих бууз доставлен жильцам хрущёвки");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.MODERN_KYZYL, 3, "Доставка бууз от «Тос-Карак» в хрущёвку");
            }
            case "cafe_task_era6" -> {
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.DOG_EMPIRE, "Приглашения доставлены к Триумфальной Арке");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.DOG_EMPIRE, 3, "Поручение «Царского Пира» у Триумфальной Арки");
            }
            case "cafe_task_era7" -> {
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.SHANGHAI_2099, "Просканирован сигнал голограммы карпа у Башни");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.SHANGHAI_2099, 3, "Поручение «Неон-Шай» (скан голограммы карпа)");
            }
            case "cafe_task_era8" -> {
                player.getServerWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.SFX_RITUAL_BELL, SoundCategory.MASTER, 1.8f, 1.0f);
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.THUNDER_RIFT, 3, "Ударил в Священный Колокол Обители");
            }

            // STRICT ONE-TIME FREE MEALS PER PLAYER PER CAFE!
            case "feast_home" -> {
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.HOME)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                    player.sendMessage(Text.literal("§6🥟 Получен ваш бесплатный обед в Чайной «Степной Очаг»!"), false);
                }
            }
            case "feast_era1" -> {
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.SCYTHIAN)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BOORZAK, 4));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                    player.sendMessage(Text.literal("§6🍖 Получен ваш бесплатный Кочевой Пир (Эпоха I)!"), false);
                }
            }
            case "feast_era2" -> {
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.MONGOL)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                    player.sendMessage(Text.literal("§6🥟 Получен ваш бесплатный Ханский Пир в «Алдын-Шай»!"), false);
                }
            }
            case "feast_era3" -> {
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.BELOTSARSK_1914)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                    player.sendMessage(Text.literal("§e🥟 Получен ваш бесплатный обед в Чайной 1914!"), false);
                }
            }
            case "feast_era4" -> {
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.FRONT_1941)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BOORZAK, 4));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_BAIKAL, 3));
                    player.sendMessage(Text.literal("§a🍲 Получен ваш бесплатный паёк Полевой Кухни ТНР!"), false);
                }
            }
            case "feast_era5" -> {
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.MODERN_KYZYL)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BOORZAK, 4));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                    player.sendMessage(Text.literal("§6🥟 Получен ваш бесплатный Полный Тувинский Обед в «Тос-Карак»!"), false);
                }
            }
            case "feast_era6" -> {
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.DOG_EMPIRE)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 4));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_TARKHUN, 3));
                    player.sendMessage(Text.literal("§6👑 Получен ваш бесплатный Имперский Пир в «Царском Пире»!"), false);
                }
            }
            case "feast_era7" -> {
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.SHANGHAI_2099)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 4));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                    player.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 4));
                    player.sendMessage(Text.literal("§b⚡ Получен ваш бесплатный Кибер-Сет в «Неон-Шай 2099»!"), false);
                }
            }

            // ONE-TIME TUVAN ARMOR REWARDS!
            case "armor_boots" -> {
                if (CampaignManager.tryClaimArmorReward(server, player, "boots")) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BOOTS, 1));
                    player.sendMessage(Text.literal("§6👢 Получены Тувинские сапоги «Кадыг идик»!"), false);
                }
            }
            case "armor_trousers" -> {
                if (CampaignManager.tryClaimArmorReward(server, player, "trousers")) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TROUSERS, 1));
                    player.sendMessage(Text.literal("§6🛡 Получены Степные поножи «Чүвүр»!"), false);
                }
            }
            case "armor_deel" -> {
                if (CampaignManager.tryClaimArmorReward(server, player, "deel")) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_DEEL, 1));
                    player.sendMessage(Text.literal("§6👘 Получен Тувинский халат-броня «Дээл»!"), false);
                }
            }
            case "armor_hat" -> {
                if (CampaignManager.tryClaimArmorReward(server, player, "hat")) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_HAT, 1));
                    player.sendMessage(Text.literal("§6👒 Получена Тувинская шапка «Бөрт»!"), false);
                }
            }
            case "armor_full" -> {
                if (CampaignManager.tryClaimArmorReward(server, player, "full_kyzyl")) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_HAT, 1));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_DEEL, 1));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TROUSERS, 1));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BOOTS, 1));
                    player.sendMessage(Text.literal("§6👘 Выдан полный комплект Тувинской Национальной Брони!"), false);
                }
            }

            // ERA WEAPONS & GEAR
            case "gear_era1" -> {
                player.giveItemStack(new ItemStack(ModItems.SCYTHIAN_BOW, 1));
                player.giveItemStack(new ItemStack(ModItems.NOMAD_SABER, 1));
                player.giveItemStack(new ItemStack(Items.ARROW, 48));
                player.giveItemStack(new ItemStack(Items.SHIELD, 1));
                player.sendMessage(Text.literal("§6🏹 Воевода выдал Скифский лук, Саблю кочевника, стрелы и щит!"), false);
            }
            case "gear_era2" -> {
                player.giveItemStack(new ItemStack(ModItems.NOMAD_SABER, 1));
                player.giveItemStack(new ItemStack(Items.ARROW, 48));
                player.sendMessage(Text.literal("§b🛡 Сотник выдал саблю и колчан стрел!"), false);
            }
            case "give_shaman_kit" -> {
                player.giveItemStack(new ItemStack(ModItems.SHAMAN_DRUM, 1));
                player.giveItemStack(new ItemStack(ModItems.KHOOMEI_TALISMAN, 1));
                player.giveItemStack(new ItemStack(ModItems.BEAR_PAW, 1));
                player.sendMessage(Text.literal("§d🥁 Великий Шаман вручил: Шаманский Бубен, Амулет Хөөмей и Медвежью Лапу!"), false);
            }
            case "give_bear_paw" -> {
                player.giveItemStack(new ItemStack(ModItems.BEAR_PAW, 1));
                player.sendMessage(Text.literal("§6🐾 Вы получили шаманскую Медвежью лапу!"), false);
            }
            case "gear_era3" -> {
                player.giveItemStack(new ItemStack(ModItems.REVOLVER_1914, 1));
                player.sendMessage(Text.literal("§e🔫 Офицер выдал Револьвер 1914!"), false);
            }
            case "gear_era4" -> {
                player.giveItemStack(new ItemStack(ModItems.MOSIN_RIFLE, 1));
                player.sendMessage(Text.literal("§a🎯 Комиссар ТНР выдал Винтовку Мосина 1941!"), false);
            }
            case "give_drinks" -> {
                if (CampaignManager.tryClaimArmorReward(server, player, "minusinsk_crate")) {
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_LEMONADE, 3));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 3));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_TARKHUN, 3));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_BAIKAL, 3));
                    player.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 3));
                    player.sendMessage(Text.literal("§b🥤 Продавец выдал ваш ящик напитков из Минусинска!"), false);
                }
            }
            case "give_shawarma" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_SHAWARMA, 1));
                player.sendMessage(Text.literal("§e🌯 Получена горячая Кызыльская шаурма!"), false);
            }
            case "gear_era6" -> {
                player.giveItemStack(new ItemStack(Items.DIAMOND_CHESTPLATE, 1));
                player.giveItemStack(new ItemStack(Items.DIAMOND_LEGGINGS, 1));
                player.sendMessage(Text.literal("§b💎 Командир Повстанцев выдал алмазную броню!"), false);
            }
            case "gear_era7" -> {
                player.giveItemStack(new ItemStack(ModItems.SHANGHAI_PLASMA_CARBINE, 1));
                player.sendMessage(Text.literal("§d⚡ Получен Плазменный Карабин «Шанхай-99»!"), false);
            }
            case "gear_era8" -> {
                player.giveItemStack(new ItemStack(Items.GOLDEN_APPLE, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 4));
                player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 3));
                player.sendMessage(Text.literal("§6🍎 Страж обители выдал золотые яблоки, буузы и чай для финала!"), false);
            }

            // RESIDENT ERRANDS (Slot 2)
            case "errand_era1" -> {
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.SCYTHIAN, "Помощь Степному Табунщику");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.SCYTHIAN, 2, "Помог Степному Табунщику с табуном");
            }
            case "errand_era2" -> {
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.MONGOL, "Исполнено горловое пение Хөөмей");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.MONGOL, 2, "Исполнил Горловое пение Хөөмей для табуна");
                player.getServerWorld().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.SFX_KHOOMEI_CHANT, SoundCategory.PLAYERS, 1.3f, 1.0f);
            }
            case "errand_era3" -> {
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.BELOTSARSK_1914, "Передана весть Купцу Белоцарска");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.BELOTSARSK_1914, 2, "Передал весть об обозе Купцу Белоцарска");
            }
            case "errand_era4" -> {
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                    p.setHealth(p.getMaxHealth());
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 240, 1));
                }
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.FRONT_1941, "Помощь раненым в медпалатке ТНР");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.FRONT_1941, 2, "Помог раненым бойцам в медпалатке ТНР");
            }
            case "pet_dialogue_dog" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 300, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 300, 1));
                player.sendMessage(Text.literal("§e🐾 Пёс радостно замахал хвостом! Кафе «Тос-Карак» и Ларёк «Минусинск» открыты!"), false);
                if (curEra == TuvaEra.MODERN_KYZYL) {
                    CampaignManager.unlockCafeForEra(server, player, TuvaEra.MODERN_KYZYL, "Подружился с разумным псом Кызыла");
                    CampaignManager.completeSideQuestSlot(server, player, TuvaEra.MODERN_KYZYL, 2, "Погладил и подружился с разумным псом Кызыла");
                }
            }
            case "errand_era6" -> {
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.DOG_EMPIRE, "Задобрены псы Золотой Империи");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.DOG_EMPIRE, 2, "Задобрил мирных псов Золотой Империи");
            }
            case "errand_era7" -> {
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.SHANGHAI_2099, "Взломан терминал Башни");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.SHANGHAI_2099, 2, "Взломал терминал безопасности Башни");
            }
            case "errand_era8" -> {
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.THUNDER_RIFT, 2, "Совершил молитву у Золотой Ступы Обители");
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 600, 2));
            }
            case "tell_dog_joke" -> {
                server.getPlayerManager().broadcast(Text.literal(DogJokes.randomTuvaJoke()), false);
                openDialogue(player, "tuva_dog_leader");
            }
            case "play_diskoshejk" -> CampaignManager.playBattleTrack(server, player.getServerWorld(),
                    ModSounds.MUSIC_DISKA_SHAKE, "Ишкин Оглу — Дискошейк!");
            case "heal_team" -> {
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                    p.setHealth(p.getMaxHealth());
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 1));
                }
                server.getPlayerManager().broadcast(Text.literal("§a🩺 Вся команда полностью исцелена!"), true);
            }
        }
        player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.MASTER, 0.8f, 1.0f);
    }
}

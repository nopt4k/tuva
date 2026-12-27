package com.tuvachronicles.dialogue;

import com.tuvachronicles.campaign.CampaignManager;
import com.tuvachronicles.campaign.CampaignState;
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
 * Tuva Time Chronicles v8.0 Dialogue System:
 * - Covers ALL 20 Eras + Starter Village + Interdimensional Void!
 * - Positive Civilians (Musician & Scholar give buffs/hints) & Negative Civilians (rude thugs/spies -> 5th side quest ambush!).
 * - Fixed Chef Quests with guaranteed waypoints across all 20 eras + strict 1-time meal claim.
 * - Supreme Lama strictly requires 20/20 Relics across all 20 eras for Buddhist Deities support on the final boss!
 */
public class DialogueManager {
    private static final Random RNG = new Random();

    public static void openDialogue(ServerPlayerEntity player, String dialogueId) {
        MinecraftServer server = player.getServer();
        if (dialogueId.startsWith("ambient_")) {
            sendAmbientGreeting(player, dialogueId);
            return;
        }

        // ERA SHOPKEEPER NPC (Local Currency Акша + Beer + Food + Sell Prisoners!)
        if (dialogueId.startsWith("era_shop_")) {
            int bal = countItem(player, ModItems.TUVA_AKSHA);
            int pris = countItem(player, ModItems.PRISONER_BOND);
            ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Торговец Магазина Тывы", "МАГАЗИН • У ВАС: " + bal + " АКША" + (pris > 0 ? " | ПЛЕННЫХ: " + pris : ""), 0xFFFFCA28,
                    "Экии, заходи в наш магазин! Плати местной валютой — Тувинским Акша (падают с врагов и даются за выкуп пленных). У нас есть пенный пивасик, буузы, чай (чтобы протрезветь) и золотые яблоки!",
                    List.of(
                            new DialogueOption("🍺 Купить «Степной Пивасик» (3 Акша)", "shop_buy_beer"),
                            new DialogueOption("🍺 Купить «Крепкий Тёмный Пивасик» (5 Акша)", "shop_buy_dark_beer"),
                            new DialogueOption("🥟 Купить Буузы x3 (4 Акша) / 🍵 Чай x2 от опьянения (3 Акша)", "shop_buy_combo"),
                            new DialogueOption("🍎 Купить Золотое Яблоко (8 Акша)", "shop_buy_gapple"),
                            new DialogueOption("💰 Продать Пленника в Магазин (+20 Акша!)", "sell_prisoner_shop"),
                            new DialogueOption("Выйти из магазина", "close")
                    ));
            return;
        }

        // POSITIVE CIVILIAN NPCs (Available across all 20 eras!)
        if ("civ_positive_musician".equals(dialogueId)) {
            ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Уличный Музыкант Тывы", "ПОЗИТИВНЫЙ ГРАЖДАНСКИЙ", 0xFF4DD0E1,
                    "Экии, путники! Моя музыка Хөөмей поднимает боевой дух! Хотите сыграю для вашей команды на ускорение и регенерацию перед волнами?",
                    List.of(
                            new DialogueOption("♫ Послушать живой Хөөмей (+Скорость и Регенерация!)", "pos_musician_buff"),
                            new DialogueOption("Спасибо, до встречи!", "close")
                    ));
            return;
        }
        if ("civ_positive_scholar".equals(dialogueId)) {
            int rel = CampaignManager.countCollectedRelics(server);
            ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Добрый Мудрец-Хранитель", "ПОЗИТИВНЫЙ ГРАЖДАНСКИЙ", 0xFF81C784,
                    "Приветствую, храбрые герои! Важный секрет: сейчас у вас собрано " + rel + " из 20 Реликвий. Если соберёте реликвию в КАЖДОЙ из 20 эпох, то на финальном боссе в Разломе Грома с небес спустятся 4 Буддийских Бога! А если хоть одной не хватит — придётся биться без их поддержки! Не забывайте носить трофеи в Рюкзаке!",
                    List.of(
                            new DialogueOption("✦ Принять благословение Мудреца (+Золотые сердца!)", "pos_scholar_buff"),
                            new DialogueOption("Спасибо за ценный совет!", "close")
                    ));
            return;
        }

        // NEGATIVE CIVILIAN NPCs (Trigger 5th Side Quest Ambush in ANY Era!)
        if (dialogueId.startsWith("civ_negative_")) {
            int eraNum = parseTrailingInt(dialogueId, TuvaEra.fromWorld(player.getServerWorld()).index);
            TuvaEra era = TuvaEra.byIndex(eraNum);
            CampaignState st = CampaignState.get(server);
            if (st.ambushQuestDone[era.index]) {
                ModNetworking.sendOpenDialogue(player, dialogueId,
                        "Притихший Хулиган", "НЕГАТИВНЫЙ ГРАЖДАНСКИЙ • ПРОУЧЕН", 0xFF90A4AE,
                        "Эй, ладно-ладно, хватит! Вы уже разнесли моих дружков, больше не лезу...",
                        List.of(new DialogueOption("💰 Продать Пленника за ВЫКУП (+30 Акша!)", "sell_prisoner_enemy"), new DialogueOption("То-то же!", "close")));
            } else {
                ModNetworking.sendOpenDialogue(player, dialogueId,
                        "Подозрительный Тип", "НЕГАТИВНЫЙ ГРАЖДАНСКИЙ • ОПАСНО!", 0xFFEF5350,
                        "Чего вылупились, приезжие?! Думаете, самые смелые тут со своими часами и рюкзаками? Попробуй только возразить — мои ребята сейчас живо с вами разберутся!",
                        List.of(
                                new DialogueOption("⚔ Дать отпор! (Начать засаду — 5-й доп. квест!)", "neg_ambush_" + era.index),
                                new DialogueOption("💰 Продать им Пленника за ВЫКУП (+30 Акша!)", "sell_prisoner_enemy"),
                                new DialogueOption("Ладно, уходим отсюда...", "close")
                        ));
            }
            return;
        }

        // GENERIC HANDLERS FOR THE 12 NEW ERAS (Commander, Elder, Cafe Chef, Resident Helper!)
        if (dialogueId.startsWith("generic_cmd_")) {
            TuvaEra era = TuvaEra.byIndex(parseTrailingInt(dialogueId, 1));
            ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Командир Эпохи", era.title, 0xFFFF7043,
                    "Путники! В этой эпохе вас ждёт " + era.totalWaves + " тяжёлых волн — с быстрыми всадниками, медиками и щитоносцами! Заберите оружие эпохи и броню, выполните все 5 доп. квестов (и не забудьте Реликвию ради Богов в финале!) и начинаем оборону!",
                    List.of(
                            new DialogueOption("⚔ Взять Оружие и Броню этой эпохи", "gen_gear_" + era.index),
                            new DialogueOption("🔥 НАЧАТЬ ОБОРОНУ (" + era.totalWaves + " волн)!", "start_battle"),
                            new DialogueOption("Сначала осмотрим поселение!", "close")
                    ));
            return;
        }
        if (dialogueId.startsWith("generic_elder_")) {
            TuvaEra era = TuvaEra.byIndex(parseTrailingInt(dialogueId, 1));
            ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Старейшина / Хранитель", era.title + " • РИТУАЛ", 0xFFFFB300,
                    "Приветствую! Проведи со мной «" + era.ritualName + "» — духи усилят всю вашу команду, а квест ритуала засчитается в 5/5!",
                    List.of(
                            new DialogueOption("🥁 Провести «" + era.ritualName + "»!", "do_ritual"),
                            new DialogueOption("Скоро вернусь!", "close")
                    ));
            return;
        }
        if (dialogueId.startsWith("generic_help_")) {
            TuvaEra era = TuvaEra.byIndex(parseTrailingInt(dialogueId, 1));
            int eStage = CampaignManager.getErrandQuestStage(server, era);
            ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Местный Помощник", era.title + " • ПОРУЧЕНИЕ", 0xFF66BB6A,
                    eStage == 0
                            ? "Экии! Помоги мне осмотреть северную точку поселения (X:0 Z:-18) — или проскачи 40 м на коне — и я открою для тебя местное кафе!"
                            : (eStage == 1 ? "Цель поручения отмечена белым лучом частиц на севере (X:0 Z:-18)! Добеги туда!" : "Спасибо за помощь, дружище!"),
                    eStage == 0 ? List.of(
                            new DialogueOption("📜 Взять поручение жителя (дойти до цели!)", "gen_errand_" + era.index),
                            new DialogueOption("Позже!", "close")
                    ) : List.of(new DialogueOption("Хорошо!", "close")));
            return;
        }
        if (dialogueId.startsWith("generic_cafe_")) {
            TuvaEra era = TuvaEra.byIndex(parseTrailingInt(dialogueId, 1));
            boolean unlocked = CampaignManager.isCafeUnlocked(server, era);
            boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, era);
            int qStage = CampaignManager.getCafeQuestStage(server, era);
            if (!unlocked) {
                if (qStage == 1) {
                    ModNetworking.sendOpenDialogue(player, dialogueId,
                            "Повар Местного Кафе", "ЗАДАНИЕ КАФЕ В ПРОЦЕССЕ", 0xFFFF9800,
                            "Ты ещё не дошёл до цели задания кафе! Следуй за зелёным лучом частиц и компасом над хотбаром — как только дойдёшь, возвращайся за бесплатным обедом!",
                            List.of(new DialogueOption("Уже бегу к цели!", "close")));
                } else {
                    ModNetworking.sendOpenDialogue(player, dialogueId,
                            "Повар Местного Кафе", era.title + " • НУЖЕН КВЕСТ", 0xFFFF9800,
                            "Бесплатный тувинский обед (1 раз на игрока) выдаю только за работу! Возьми у меня задание кафе (дойди до отмеченной точки по лучу частиц) — или помоги жителям / победи засаду!",
                            List.of(
                                    new DialogueOption("📋 ВЗЯТЬ ЗАДАНИЕ КАФЕ (включится зелёный луч и стрелка!)", "gen_cafe_task_" + era.index),
                                    new DialogueOption("🥟 Купить обед + пивасик сразу за 5 Акша", "shop_buy_cafe_meal"),
                                    new DialogueOption("Зайду позже!", "close")
                            ));
                }
            } else if (claimed) {
                ModNetworking.sendOpenDialogue(player, dialogueId,
                        "Повар Местного Кафе", "ОБЕД УЖЕ ПОЛУЧЕН (1/1)", 0xFF90A4AE,
                        "Ты уже получил свой 1 бесплатный обед в нашем кафе! Удачи в следующих эпохах!",
                        List.of(new DialogueOption("Спасибо!", "close")));
            } else {
                ModNetworking.sendOpenDialogue(player, dialogueId,
                        "Повар Местного Кафе", "КВЕСТ ВЫПОЛНЕН — ОТКРЫТО!", 0xFFFFD54F,
                        "Отличная работа! Забирай свой заслуженный бесплатный тувинский обед (выдаётся 1 раз)!",
                        List.of(
                                new DialogueOption("🥟 Забрать бесплатный Тувинский Обед (1 раз)", "gen_feast_" + era.index),
                                new DialogueOption("Позже!", "close")
                        ));
            }
            return;
        }

        // INTERDIMENSIONAL VOID COMMANDER (10 WAVES FINALE!)
        if ("void_commander".equals(dialogueId)) {
            ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Хранитель Разбитых Часов", "ФИНАЛ • МЕЖПРОСТРАНСТВО (10 ВОЛН)", 0xFFE040FB,
                    "Вселенная разорвана, а Часы Времени треснули! Сейчас из всех 20 эпох сюда хлынут враги вперемешку: всадники, медики, солдаты 1941, кибер-псы и боссы! Берите Ваджру, Рельсотрон и Небесную Броню в сундуках рядом и переживите все 10 волн!",
                    List.of(
                            new DialogueOption("⚡ НАЧАТЬ 10 ВОЛН МЕЖПРОСТРАНСТВА!", "start_battle"),
                            new DialogueOption("Сначала экипируемся из сундуков!", "close")
                    ));
            return;
        }

        // ======================== CLASSIC 8 ERAS + STARTER VILLAGE ========================
        switch (dialogueId) {
            case "home_neighbor" -> ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Сосед-Табунщик", "РОДНАЯ ДЕРЕВНЯ ТЫВЫ", 0xFF81C784,
                    "Экии! Вам выдали Тувинский Рюкзак (27 слотов) — открывай его на ПКМ! Чтобы открыть Чайную, проскачи 40 м на коне у загона или набери воды из колодца для Хозяйки Чайной!",
                    List.of(new DialogueOption("🐴 Понял! Погнали!", "close")));

            case "home_cafe_host" -> openChefDialog(player, server, TuvaEra.HOME, "Хозяйка Чайной «Степной Очаг»",
                    "Набери воды из деревенского колодца (зелёный луч на площади) или проскачи 40 м на коне!",
                    "cafe_task_home", "feast_home", "armor_boots", "👢 Тувинские сапоги «Кадыг идик»");

            case "scythian_commander" -> ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Скифский Воевода", "ЭПОХА III • СКИФЫ", 0xFFFF7043,
                    "На стойбище идут быстрые Всадники, Знахари-лекари и Щитоносцы! Возьмите скифское оружие и начинайте 4 волны обороны!",
                    List.of(new DialogueOption("🏹 Взять Скифское снаряжение", "gear_era1"),
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ (4 волны)!", "start_battle"),
                            new DialogueOption("Позже!", "close")));

            case "scythian_elder" -> ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Скифский Старейшина", "ЭПОХА III • КУРГАН АРЖААН", 0xFFFFB300,
                    "Не забудь забрать Золото Аржаана на кургане (нужно для 20/20 реликвий!) и проведи со мной Ритуал Золотого Оленя!",
                    List.of(new DialogueOption("☀ Провести «Ритуал Золотого Оленя»!", "do_ritual"), new DialogueOption("Иду!", "close")));

            case "scythian_shepherd" -> ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Степной Табунщик", "ЭПОХА III • СКАЧКА", 0xFF66BB6A,
                    "Проскачи 40 метров на Скифском Скакуне или погладь животное в круглом загоне «Кашаа»!",
                    List.of(new DialogueOption("🐴 Понял!", "close")));

            case "scythian_cafe_host" -> openChefDialog(player, server, TuvaEra.SCYTHIAN, "Хозяйка Трапезной Юрты",
                    "Собери степной чабрец у моста через Енисей (X:-25 Z:0) или проскачи 40 м на скакуне!",
                    "cafe_task_era1", "feast_era1", "armor_trousers", "🛡 Степные поножи «Чүвүр»");

            case "mongol_commander" -> ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Сотник Степного Аала", "ЭПОХА VII • ОРДА", 0xFF29B6F6,
                    "Отбейте 5 волн Орды! Сначала загляните к Великому Шаману за бубном, Хөөмеем и Медвежьей лапой!",
                    List.of(new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ ААЛА (5 волн)!", "start_battle"),
                            new DialogueOption("🛡 Взять саблю и стрелы", "gear_era2"), new DialogueOption("Позже!", "close")));

            case "tuva_shaman" -> ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Великий Шаман Тывы", "ЭПОХА VII • ШАМАНИЗМ", 0xFFAB47BC,
                    "Прими Бубен «Дүңгүр», Амулет «Хөөмей» и Медвежью лапу! У Оваа мы призовём 2 верных Духов-Волков!",
                    List.of(new DialogueOption("🥁 Получить набор Шамана", "give_shaman_kit"),
                            new DialogueOption("🐺 Провести Ритуал Оваа!", "do_ritual"), new DialogueOption("Спасибо!", "close")));

            case "mongol_herder" -> ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Хранитель Табуна", "ЭПОХА VII • ХӨӨМЕЙ", 0xFF4DD0E1,
                    "Спой Амулетом «Хөөмей» или проскачи 40 м на Ханском Скакуне!",
                    List.of(new DialogueOption("🎶 Понял!", "close")));

            case "mongol_cafe_host" -> openChefDialog(player, server, TuvaEra.MONGOL, "Повар Трактира «Алдын-Шай»",
                    "Отнеси горячий чай дозорным на Восточную Вышку (X:9 Z:14) или проскачи 40 м!",
                    "cafe_task_era2", "feast_era2", "armor_deel", "👘 Тувинский халат «Дээл»");

            case "commander_1914" -> ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Офицер Заставы 1914", "ЭПОХА X • БЕЛОЦАРСК", 0xFFFF8A65,
                    "Берите Револьвер 1914 и отбейте 4 волны таёжной шайки!",
                    List.of(new DialogueOption("🔫 Взять Револьвер 1914", "gear_era3"),
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ (4 волны)!", "start_battle"), new DialogueOption("Позже!", "close")));

            case "guide_1914" -> {
                int eStage = CampaignManager.getErrandQuestStage(server, TuvaEra.BELOTSARSK_1914);
                ModNetworking.sendOpenDialogue(player, dialogueId, "Проводник Обоза 1914", "ЭПОХА X • ПИСЬМО", 0xFFFFCA28,
                        eStage == 0 ? "Отнеси моё письмо Купцу Белоцарска (X:11 Z:-12) и проведи Обряд «Артыш»!" : "Отнеси письмо Купцу (X:11 Z:-12)!",
                        List.of(new DialogueOption("✉ Взять письмо для Купца", "errand_era3_start"),
                                new DialogueOption("🌿 Провести Обряд «Артыш»!", "do_ritual"),
                                new DialogueOption("🩺 Подлечить команду", "heal_team")));
            }
            case "merchant_1914" -> {
                int eStage = CampaignManager.getErrandQuestStage(server, TuvaEra.BELOTSARSK_1914);
                ModNetworking.sendOpenDialogue(player, dialogueId, "Купец Белоцарска", "ЭПОХА X • ПОСЫЛКА", 0xFFFFD54F,
                        eStage == 1 ? "Принёс письмо от Проводника? Вручай — открою Чайную!" : "Сначала возьми письмо у Проводника в центре посёлка!",
                        eStage == 1 ? List.of(new DialogueOption("📜 Вручить письмо Купцу!", "errand_era3_deliver")) : List.of(new DialogueOption("Иду!", "close")));
            }
            case "cafe_1914_host" -> openChefDialog(player, server, TuvaEra.BELOTSARSK_1914, "Хозяин Чайной 1914",
                    "Проверь бочки с чаем на пристани Енисея (X:-30 Z:-10) или доставь письмо Купцу!",
                    "cafe_task_era3", "feast_era3", "armor_hat", "👒 Тувинская шапка «Бөрт»");

            case "commissar_1941" -> ModNetworking.sendOpenDialogue(player, dialogueId,
                    "Комиссар ТНР (1941)", "ЭПОХА XII • ФРОНТ 1941", 0xFF66BB6A,
                    "Берите Винтовку Мосина, скорострельный ППШ-41 и форму ТНР — и удержите 5 волн!",
                    List.of(new DialogueOption("🎯 Взять Мосина + ППШ-41 + Форму ТНР", "gear_era4"),
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ (5 волн)!", "start_battle"), new DialogueOption("Позже!", "close")));

            case "medic_1941" -> ModNetworking.sendOpenDialogue(player, dialogueId, "Военный Фельдшер", "ЭПОХА XII • МЕДПАЛАТКА", 0xFF81C784,
                    "Сбегай в бетонный ДОТ (X:-12 Z:10) за полевой аптечкой!",
                    List.of(new DialogueOption("🩺 Взять задание: Аптечка из ДОТа!", "errand_era4_start"), new DialogueOption("Позже!", "close")));

            case "elder_1941" -> ModNetworking.sendOpenDialogue(player, dialogueId, "Староста ТНР", "ЭПОХА XII • ВЕЧНЫЙ КОСТЁР", 0xFFFF7043,
                    "Проведём Огненный Оберег Воинов!", List.of(new DialogueOption("🔥 Провести Ритуал!", "do_ritual"), new DialogueOption("Позже!", "close")));

            case "cafe_1941_cook" -> openChefDialog(player, server, TuvaEra.FRONT_1941, "Повар Полевой Кухни",
                    "Отнеси горячие котелки на пост в окопах (X:8 Z:15) или принеси аптечку Фельдшеру!",
                    "cafe_task_era4", "feast_era4", null, null);

            case "kyzyl_commander" -> ModNetworking.sendOpenDialogue(player, dialogueId, "Офицер Обороны Кызыла", "ЭПОХА XV • КЫЗЫЛ", 0xFF29B6F6,
                    "Берите Тактический пистолет и отбейте 4 волны дронов «Шанхай-01»!",
                    List.of(new DialogueOption("🔫 Взять Тактический пистолет Кызыла", "gear_era15"),
                            new DialogueOption("⚔ НАЧАТЬ ПЕРЕХВАТ (4 волны)!", "start_battle"),
                            new DialogueOption("🐾 Выдать Медвежью лапу", "give_bear_paw")));

            case "kyzyl_elder" -> ModNetworking.sendOpenDialogue(player, dialogueId, "Хранитель Центра Азии", "ЭПОХА XV • АК ЧЕМ", 0xFFFFD54F,
                    "Проведём светлый Обряд Белой Пищи!", List.of(new DialogueOption("🥛 Провести «Ак Чем»!", "do_ritual"), new DialogueOption("Позже!", "close")));

            case "tuva_dog_leader" -> ModNetworking.sendOpenDialogue(player, dialogueId, "Мудрый Пёс Кызыла", "РАЗУМНЫЕ ПСЫ ТЫВЫ", 0xFFFFD54F,
                    "Гав... экии! Погладь меня Медвежьей лапой (ПКМ лапой по мне), чтобы открыть кафе и ларёк «Минусинск»!",
                    List.of(new DialogueOption("😂 Расскажи шутку про псов", "tell_dog_joke"), new DialogueOption("🐾 Сейчас поглажу!", "close")));

            case "kyzyl_cafe_chef" -> openChefDialog(player, server, TuvaEra.MODERN_KYZYL, "Шеф «Тос-Карак»",
                    "Доставь буузы в Подъезд №1 хрущёвки (X:-17 Z:-26) или погладь пса Медвежьей лапой!",
                    "cafe_task_era5", "feast_era5", "armor_full", "👘 Полная Тувинская Броня (нужно 2/5 квестов)");

            case "minusinsk_vendor" -> ModNetworking.sendOpenDialogue(player, dialogueId, "Продавец «Минусинск»", "ЭПОХА XV • НАПИТКИ", 0xFF4FC3F7,
                    CampaignManager.isCafeUnlocked(server, TuvaEra.MODERN_KYZYL) ? "Забирайте ящик свежих напитков из Минусинска (1 раз)!" : "Сначала погладь пса лапой или выполни доставку «Тос-Карак»!",
                    CampaignManager.isCafeUnlocked(server, TuvaEra.MODERN_KYZYL) ? List.of(new DialogueOption("🥤 Забрать ящик напитков (1 раз)", "give_drinks")) : List.of(new DialogueOption("Понял!", "close")));

            case "empire_commander" -> ModNetworking.sendOpenDialogue(player, dialogueId, "Командир Повстанцев", "ЭПОХА XVI • ИМПЕРИЯ ПСОВ", 0xFFFFCA28,
                    "Берите Имперскую Золотую Глефу и Золотую броню Гвардейца — и на штурм 5 волн!",
                    List.of(new DialogueOption("👑 Взять Золотую Глефу и Имперскую Броню", "gear_era6"),
                            new DialogueOption("⚔ НАЧАТЬ ШТУРМ (5 волн)!", "start_battle"), new DialogueOption("Позже!", "close")));

            case "dog_empire_envoy" -> ModNetworking.sendOpenDialogue(player, dialogueId, "Посол Империи", "ЭПОХА XVI • РИТУАЛ", 0xFFFFB300,
                    "Проведём Ритуал Степного Ветра! А чтобы задобрить псов — погладь любого Медвежьей лапой!",
                    List.of(new DialogueOption("👑 Провести Ритуал!", "do_ritual"), new DialogueOption("Позже!", "close")));

            case "empire_cafe_chef" -> openChefDialog(player, server, TuvaEra.DOG_EMPIRE, "Шеф «Царского Пира»",
                    "Доставь приглашения к Северной Триумфальной Арке (X:0 Z:-46) или погладь пса лапой!",
                    "cafe_task_era6", "feast_era6", null, null);

            case "shanghai_commander" -> ModNetworking.sendOpenDialogue(player, dialogueId, "Командир Штурма 2099", "ЭПОХА XVII • ШАНХАЙ-2099", 0xFFE040FB,
                    "Берите Плазму, Неоновую Катану и Кибер-Экзокостюм — и штурмуем 58-блоковую Башню (5 волн)!",
                    List.of(new DialogueOption("⚡ Взять Плазму + Неоновую Катану + Кибер-Броню", "gear_era7"),
                            new DialogueOption("⚔ НАЧАТЬ ШТУРМ БАШНИ (5 волн)!", "start_battle"), new DialogueOption("Позже!", "close")));

            case "shanghai_hacker" -> ModNetworking.sendOpenDialogue(player, dialogueId, "Хакер «Сайбер-Кызыл»", "ЭПОХА XVII • ВЗЛОМ", 0xFF00E5FF,
                    "Взломай терминал у входа в Башню (X:-10 Z:24) и запустим Кибер-Шаманский Взлом!",
                    List.of(new DialogueOption("💻 Взять квест: Взломать терминал у Башни!", "errand_era7_start"),
                            new DialogueOption("⚡ Кибер-Шаманский Взлом Матрицы!", "do_ritual"),
                            new DialogueOption("🎵 Врубить «Дискошейк»!", "play_diskoshejk")));

            case "shanghai_barista" -> openChefDialog(player, server, TuvaEra.SHANGHAI_2099, "Кибер-Бариста «Неон-Шай»",
                    "Встань под гигантской голограммой карпа (X:12 Z:22) или взломай терминал Хакера!",
                    "cafe_task_era7", "feast_era7", null, null);

            case "rift_commander" -> ModNetworking.sendOpenDialogue(player, dialogueId, "Страж Высокогорной Обители", "ЭПОХА XX • РАЗЛОМ ГРОМА", 0xFFFF5252,
                    "Впереди 3-фазная Мега-Собака-Уничтожитель! Возьмите Громовой Посох Ваджра и Небесную Броню! Помните: Буддийские Боги придут ТОЛЬКО если собраны все 20/20 Реликвий!",
                    List.of(new DialogueOption("⚡ Взять Громовой Посох Ваджра + Небесную Броню + Еду", "gear_era8"),
                            new DialogueOption("⚔ НАЧАТЬ БИТВУ С 3-ФАЗНЫМ УНИЧТОЖИТЕЛЕМ!", "start_battle"), new DialogueOption("Сначала к Ламе!", "close")));

            case "supreme_lama" -> {
                int rel = CampaignManager.countCollectedRelics(server);
                String relStatus = (rel >= 20)
                        ? "§aВСЕ 20/20 РЕЛИКВИЙ СОБРАНЫ! §fЯ могу призвать 4 Буддийских Богов прямо с небес!"
                        : "§cСОБРАНО ТОЛЬКО " + rel + "/20 РЕЛИКВИЙ! §fБез реликвии из КАЖДОЙ эпохи Боги НЕ смогут спуститься помочь вам! (Не хватает: " + CampaignManager.getMissingRelicErasText(server) + ")";
                ModNetworking.sendOpenDialogue(player, dialogueId, "Верховный Лама Тывы", "ЭПОХА XX • РЕЛИКВИИ " + rel + "/20", 0xFFFFD54F,
                        relStatus,
                        List.of(new DialogueOption(rel >= 20 ? "☸ ПРИЗВАТЬ 4 БУДДИЙСКИХ БОГОВ С НЕБЕС!" : "☸ Попытаться призвать Богов (" + rel + "/20 реликвий)", "do_ritual"),
                                new DialogueOption("🙏 Квест: Помолиться у Золотой Ступы (X:-24 Z:-6)", "errand_era8_start"),
                                new DialogueOption("🔔 Квест: Ударить в Колокол в Главном Храме (X:0 Z:-26)", "cafe_task_era8")));
            }
            default -> {}
        }
    }

    private static void openChefDialog(ServerPlayerEntity player, MinecraftServer server, TuvaEra era,
                                       String name, String questHint, String taskAction, String feastAction,
                                       String armorAction, String armorLabel) {
        boolean unlocked = CampaignManager.isCafeUnlocked(server, era);
        boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, era);
        int qStage = CampaignManager.getCafeQuestStage(server, era);
        if (!unlocked) {
            ModNetworking.sendOpenDialogue(player, "chef_" + era.index, name, qStage == 1 ? "ЗАДАНИЕ В ПРОЦЕССЕ" : "НУЖНО ВЫПОЛНИТЬ КВЕСТ", 0xFFFF9800,
                    qStage == 1 ? "Ты ещё не дошёл до цели задания! " + questHint : "Бесплатный обед (1 раз) только за помощь! " + questHint,
                    qStage == 1 ? List.of(new DialogueOption("📋 Показать координаты цели ещё раз", taskAction), new DialogueOption("🥟 Купить обед за 5 Акша", "shop_buy_cafe_meal"), new DialogueOption("Уже бегу к цели!", "close"))
                            : List.of(new DialogueOption("📋 ВЗЯТЬ ЗАДАНИЕ КАФЕ (включится зелёный луч и стрелка!)", taskAction),
                                    new DialogueOption("🥟 Купить обед + пивасик сразу за 5 Акша", "shop_buy_cafe_meal"),
                                    new DialogueOption("Позже!", "close")));
        } else if (claimed) {
            List<DialogueOption> opts = (armorAction != null)
                    ? List.of(new DialogueOption(armorLabel, armorAction), new DialogueOption("Спасибо!", "close"))
                    : List.of(new DialogueOption("Спасибо!", "close"));
            ModNetworking.sendOpenDialogue(player, "chef_" + era.index, name, "ОБЕД УЖЕ ПОЛУЧЕН (1/1)", 0xFF90A4AE,
                    "Ты уже получил свой 1 бесплатный обед в этом кафе!", opts);
        } else {
            List<DialogueOption> opts = (armorAction != null)
                    ? List.of(new DialogueOption("🥟 Забрать бесплатный Обед (1 раз)", feastAction), new DialogueOption(armorLabel, armorAction), new DialogueOption("Позже!", "close"))
                    : List.of(new DialogueOption("🥟 Забрать бесплатный Обед (1 раз)", feastAction), new DialogueOption("Позже!", "close"));
            ModNetworking.sendOpenDialogue(player, "chef_" + era.index, name, "КВЕСТ ВЫПОЛНЕН — ОТКРЫТО!", 0xFFFFD54F,
                    "Отличная работа! Забирай свой заслуженный бесплатный тувинский обед (выдаётся 1 раз)!", opts);
        }
    }

    private static void sendAmbientGreeting(ServerPlayerEntity player, String id) {
        String[] lines = {
                "§e[Местный житель] §f«Экии! Не забудьте найти тайник с Реликвией — для Богов в финале нужны все 20/20!»",
                "§e[Местный житель] §f«Осторожнее с подозрительными типами на окраине — они могут устроить засаду!»",
                "§e[Местный житель] §f«Складывай лишнюю броню и еду в Тувинский Рюкзак — в 20 эпохах пригодится всё!»"
        };
        player.sendMessage(Text.literal(lines[RNG.nextInt(lines.length)]), false);
    }

    private static int parseTrailingInt(String s, int fallback) {
        try {
            int idx = s.lastIndexOf('_');
            return Integer.parseInt(s.substring(idx + 1));
        } catch (Exception e) { return fallback; }
    }

    public static void handleChoice(MinecraftServer server, ServerPlayerEntity player, String dialogueId, String actionId) {
        if ("close".equals(actionId)) return;

        // SHOP PURCHASES & PRISONER RANSOM!
        if ("shop_buy_beer".equals(actionId)) {
            if (takeItem(player, ModItems.TUVA_AKSHA, 3)) {
                player.giveItemStack(new ItemStack(ModItems.TUVA_BEER, 1));
                player.sendMessage(Text.literal("§6🍺 Куплен «Степной Пивасик» за 3 Акша!"), false);
            } else player.sendMessage(Text.literal("§cНедостаточно Акша! Нужно 3 Акша."), false);
            return;
        }
        if ("shop_buy_dark_beer".equals(actionId)) {
            if (takeItem(player, ModItems.TUVA_AKSHA, 5)) {
                player.giveItemStack(new ItemStack(ModItems.DARK_BEER, 1));
                player.sendMessage(Text.literal("§6🍺 Куплен «Крепкий Тёмный Пивасик» за 5 Акша!"), false);
            } else player.sendMessage(Text.literal("§cНедостаточно Акша! Нужно 5 Акша."), false);
            return;
        }
        if ("shop_buy_combo".equals(actionId)) {
            if (takeItem(player, ModItems.TUVA_AKSHA, 6)) {
                player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                player.sendMessage(Text.literal("§a🥟 Куплены Буузы x3 и Сүттүг шай x2 за 6 Акша!"), false);
            } else player.sendMessage(Text.literal("§cНедостаточно Акша! Нужно 6 Акша."), false);
            return;
        }
        if ("shop_buy_cafe_meal".equals(actionId)) {
            if (takeItem(player, ModItems.TUVA_AKSHA, 5)) {
                player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 2));
                player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 2));
                player.giveItemStack(new ItemStack(ModItems.TUVA_BEER, 1));
                player.sendMessage(Text.literal("§6🥟 Куплен сытный обед и пивасик за 5 Акша!"), false);
            } else player.sendMessage(Text.literal("§cНедостаточно Акша! Нужно 5 Акша (или возьми бесплатное задание кафе!)."), false);
            return;
        }
        if ("shop_buy_gapple".equals(actionId)) {
            if (takeItem(player, ModItems.TUVA_AKSHA, 8)) {
                player.giveItemStack(new ItemStack(Items.GOLDEN_APPLE, 1));
                player.sendMessage(Text.literal("§6🍎 Куплено Золотое Яблоко за 8 Акша!"), false);
            } else player.sendMessage(Text.literal("§cНедостаточно Акша! Нужно 8 Акша."), false);
            return;
        }
        if ("sell_prisoner_shop".equals(actionId)) {
            if (takeItem(player, ModItems.PRISONER_BOND, 1)) {
                player.giveItemStack(new ItemStack(ModItems.TUVA_AKSHA, 20));
                player.sendMessage(Text.literal("§a💰 Вы сдали Пленника в Магазин и получили §6+20 Акша!"), false);
            } else player.sendMessage(Text.literal("§cУ вас нет взятых в плен врагов! (Когда враг упадёт раненым — нажмите по нему ПКМ!)"), false);
            return;
        }
        if ("sell_prisoner_enemy".equals(actionId)) {
            if (takeItem(player, ModItems.PRISONER_BOND, 1)) {
                player.giveItemStack(new ItemStack(ModItems.TUVA_AKSHA, 30));
                player.sendMessage(Text.literal("§6💰 [ВЫКУП!] §fВражеский переговорщик выкупил своего бойца за §e+30 Акша!"), false);
            } else player.sendMessage(Text.literal("§cУ вас нет пленников для выкупа! (Раните человека-врага, пока он не упадёт, и нажмите ПКМ!)"), false);
            return;
        }

        // Positive Civilian Buffs
        if ("pos_musician_buff".equals(actionId)) {
            player.getServerWorld().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.SFX_KHOOMEI_CHANT, SoundCategory.PLAYERS, 1.1f, 1.05f);
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 480, 1));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 240, 0));
            }
            player.sendMessage(Text.literal("§b♫ Музыкант сыграл Хөөмей! Команда получила Скорость II и Регенерацию!"), false);
            return;
        }
        if ("pos_scholar_buff".equals(actionId)) {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 600, 1));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.LUCK, 600, 0));
            }
            player.sendMessage(Text.literal("§a✦ Добрый Мудрец благословил команду золотыми сердцами!"), false);
            return;
        }

        // Negative Civilian Ambush (5th Side Quest!)
        if (actionId.startsWith("neg_ambush_")) {
            TuvaEra era = TuvaEra.byIndex(parseTrailingInt(actionId, 1));
            CampaignManager.triggerNegativeAmbush(server, player, era);
            return;
        }

        // Generic New-Era Gear, Errands, Cafe Tasks & One-Time Feasts!
        if (actionId.startsWith("gen_gear_")) {
            giveEraGear(player, TuvaEra.byIndex(parseTrailingInt(actionId, 1)));
            return;
        }
        if (actionId.startsWith("gen_errand_")) {
            TuvaEra era = TuvaEra.byIndex(parseTrailingInt(actionId, 1));
            CampaignManager.acceptErrandQuest(server, player, era, "Дойдите до отмеченной северной точки поселения (X:0 Z:-18)!");
            return;
        }
        if (actionId.startsWith("gen_cafe_task_")) {
            TuvaEra era = TuvaEra.byIndex(parseTrailingInt(actionId, 1));
            CampaignManager.acceptCafeQuest(server, player, era, "Дойдите до цели задания кафе (следуйте за зелёным лучом и компасом)!");
            return;
        }
        if (actionId.startsWith("gen_feast_")) {
            TuvaEra era = TuvaEra.byIndex(parseTrailingInt(actionId, 1));
            if (!CampaignManager.isCafeUnlocked(server, era)) {
                player.sendMessage(Text.literal("§c🔒 Сначала выполните задание кафе, поручение жителя или засаду!"), false);
                return;
            }
            if (CampaignManager.tryClaimCafeMeal(server, player, era)) {
                player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                player.sendMessage(Text.literal("§6🥟 Получен ваш бесплатный Тувинский Обед (" + era.title + ")!"), false);
            }
            return;
        }

        switch (actionId) {
            case "start_battle" -> CampaignManager.startEraBattle(server, player);
            case "do_ritual" -> CampaignManager.performShamanicRitual(server, player);

            // Physical Cafe & Resident Tasks (Classic Eras)
            case "cafe_task_home" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.HOME, "Подойдите к Деревенскому Колодцу на площади!");
            case "cafe_task_era1" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.SCYTHIAN, "Сходите к мосту через Енисей (X:-25 Z:0) за чабрецом!");
            case "cafe_task_era2" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.MONGOL, "Отнесите чай на Восточную Вышку (X:9 Z:14)!");
            case "cafe_task_era3" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.BELOTSARSK_1914, "Проверьте бочки с чаем на пристани Енисея (X:-30 Z:-10)!");
            case "cafe_task_era4" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.FRONT_1941, "Доставьте котелки в окопы (X:8 Z:15)!");
            case "cafe_task_era5" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.MODERN_KYZYL, "Доставьте буузы в Подъезд №1 хрущёвки (X:-17 Z:-26)!");
            case "cafe_task_era6" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.DOG_EMPIRE, "Отнесите приглашения к Северной Триумфальной Арке (X:0 Z:-46)!");
            case "cafe_task_era7" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.SHANGHAI_2099, "Встаньте под голограммой карпа перед Башней (X:12 Z:22)!");
            case "cafe_task_era8" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.THUNDER_RIFT, "Ударьте ПКМ в Колокол внутри Главного Храма (X:0 Z:-26)!");

            case "errand_era3_start" -> CampaignManager.acceptErrandQuest(server, player, TuvaEra.BELOTSARSK_1914, "Отнесите письмо Проводника Купцу (X:11 Z:-12)!");
            case "errand_era3_deliver" -> {
                if (CampaignManager.getErrandQuestStage(server, TuvaEra.BELOTSARSK_1914) == 1) {
                    CampaignState state = CampaignState.get(server);
                    state.errandQuestStage[TuvaEra.BELOTSARSK_1914.index] = 2; state.markDirty();
                    CampaignManager.unlockCafeForEra(server, player, TuvaEra.BELOTSARSK_1914, "Доставлено письмо Купцу");
                    CampaignManager.completeSideQuestSlot(server, player, TuvaEra.BELOTSARSK_1914, 2, "Передал письмо Купцу Белоцарска");
                }
            }
            case "errand_era4_start" -> CampaignManager.acceptErrandQuest(server, player, TuvaEra.FRONT_1941, "Заберите аптечку из ДОТа (X:-12 Z:10)!");
            case "errand_era7_start" -> CampaignManager.acceptErrandQuest(server, player, TuvaEra.SHANGHAI_2099, "Взломайте терминал у входа в Башню (X:-10 Z:24)!");
            case "errand_era8_start" -> CampaignManager.acceptErrandQuest(server, player, TuvaEra.THUNDER_RIFT, "Подойдите к Золотой Ступе (X:-24 Z:-6)!");

            // Guarded One-Time Classic Cafe Feasts
            case "feast_home" -> giveGuardedFeast(server, player, TuvaEra.HOME);
            case "feast_era1" -> giveGuardedFeast(server, player, TuvaEra.SCYTHIAN);
            case "feast_era2" -> giveGuardedFeast(server, player, TuvaEra.MONGOL);
            case "feast_era3" -> giveGuardedFeast(server, player, TuvaEra.BELOTSARSK_1914);
            case "feast_era4" -> giveGuardedFeast(server, player, TuvaEra.FRONT_1941);
            case "feast_era5" -> giveGuardedFeast(server, player, TuvaEra.MODERN_KYZYL);
            case "feast_era6" -> giveGuardedFeast(server, player, TuvaEra.DOG_EMPIRE);
            case "feast_era7" -> giveGuardedFeast(server, player, TuvaEra.SHANGHAI_2099);

            // Guarded Armor & Drinks
            case "armor_boots" -> { if (CampaignManager.hasCompletedAtLeastOneSideQuest(server, TuvaEra.HOME) && CampaignManager.tryClaimArmorReward(server, player, "boots")) player.giveItemStack(new ItemStack(ModItems.TUVA_BOOTS, 1)); }
            case "armor_trousers" -> { if (CampaignManager.hasCompletedAtLeastOneSideQuest(server, TuvaEra.SCYTHIAN) && CampaignManager.tryClaimArmorReward(server, player, "trousers")) player.giveItemStack(new ItemStack(ModItems.TUVA_TROUSERS, 1)); }
            case "armor_deel" -> { if (CampaignManager.hasCompletedAtLeastOneSideQuest(server, TuvaEra.MONGOL) && CampaignManager.tryClaimArmorReward(server, player, "deel")) player.giveItemStack(new ItemStack(ModItems.TUVA_DEEL, 1)); }
            case "armor_hat" -> { if (CampaignManager.hasCompletedAtLeastOneSideQuest(server, TuvaEra.BELOTSARSK_1914) && CampaignManager.tryClaimArmorReward(server, player, "hat")) player.giveItemStack(new ItemStack(ModItems.TUVA_HAT, 1)); }
            case "armor_full" -> {
                if (CampaignState.get(server).sideQuestProgress[TuvaEra.MODERN_KYZYL.index] < 2) {
                    player.sendMessage(Text.literal("§c🔒 Нужно минимум 2/5 доп. квестов Кызыла!"), false); return;
                }
                if (CampaignManager.tryClaimArmorReward(server, player, "full_kyzyl")) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_HAT, 1)); player.giveItemStack(new ItemStack(ModItems.TUVA_DEEL, 1));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TROUSERS, 1)); player.giveItemStack(new ItemStack(ModItems.TUVA_BOOTS, 1));
                }
            }
            case "give_drinks" -> {
                if (CampaignManager.isCafeUnlocked(server, TuvaEra.MODERN_KYZYL) && CampaignManager.tryClaimArmorReward(server, player, "minusinsk_crate")) {
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_LEMONADE, 3)); player.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 3));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_TARKHUN, 3)); player.giveItemStack(new ItemStack(ModItems.MINUSINSK_BAIKAL, 3));
                    player.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 3));
                }
            }

            // Classic Era Weapons & Kits
            case "gear_era1" -> giveEraGear(player, TuvaEra.SCYTHIAN);
            case "gear_era2" -> giveEraGear(player, TuvaEra.MONGOL);
            case "gear_era3" -> giveEraGear(player, TuvaEra.BELOTSARSK_1914);
            case "gear_era4" -> giveEraGear(player, TuvaEra.FRONT_1941);
            case "gear_era15" -> giveEraGear(player, TuvaEra.MODERN_KYZYL);
            case "gear_era6" -> giveEraGear(player, TuvaEra.DOG_EMPIRE);
            case "gear_era7" -> giveEraGear(player, TuvaEra.SHANGHAI_2099);
            case "gear_era8" -> giveEraGear(player, TuvaEra.THUNDER_RIFT);
            case "give_shaman_kit" -> {
                player.giveItemStack(new ItemStack(ModItems.SHAMAN_DRUM, 1));
                player.giveItemStack(new ItemStack(ModItems.KHOOMEI_TALISMAN, 1));
                player.giveItemStack(new ItemStack(ModItems.BEAR_PAW, 1));
            }
            case "give_bear_paw" -> player.giveItemStack(new ItemStack(ModItems.BEAR_PAW, 1));
            case "tell_dog_joke" -> { server.getPlayerManager().broadcast(Text.literal(DogJokes.randomTuvaJoke()), false); openDialogue(player, "tuva_dog_leader"); }
            case "play_diskoshejk" -> CampaignManager.playBattleTrack(server, player.getServerWorld(), ModSounds.MUSIC_DISKA_SHAKE, "Дискошейк!");
            case "heal_team" -> { for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) p.setHealth(p.getMaxHealth()); }
        }
        player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.MASTER, 0.8f, 1.0f);
    }

    private static void giveGuardedFeast(MinecraftServer server, ServerPlayerEntity player, TuvaEra era) {
        if (!CampaignManager.isCafeUnlocked(server, era)) {
            player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание этой эпохи!"), false);
            return;
        }
        if (CampaignManager.tryClaimCafeMeal(server, player, era)) {
            player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
            player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
            player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
            player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
            player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
            player.sendMessage(Text.literal("§6🥟 Получен ваш бесплатный Тувинский Обед!"), false);
        }
    }

    public static void giveEraGear(ServerPlayerEntity p, TuvaEra era) {
        switch (era) {
            case STONE_AGE -> {
                p.giveItemStack(new ItemStack(ModItems.FLINT_SPEAR)); p.giveItemStack(new ItemStack(ModItems.MAMMOTH_HIDE_HELMET));
                p.giveItemStack(new ItemStack(ModItems.MAMMOTH_HIDE_CHESTPLATE)); p.giveItemStack(new ItemStack(ModItems.MAMMOTH_HIDE_LEGGINGS)); p.giveItemStack(new ItemStack(ModItems.MAMMOTH_HIDE_BOOTS));
            }
            case BRONZE_AGE -> p.giveItemStack(new ItemStack(ModItems.BRONZE_AXE));
            case SCYTHIAN -> { p.giveItemStack(new ItemStack(ModItems.SCYTHIAN_BOW)); p.giveItemStack(new ItemStack(ModItems.NOMAD_SABER)); p.giveItemStack(new ItemStack(Items.ARROW, 64)); p.giveItemStack(new ItemStack(Items.SHIELD)); }
            case HUNNU -> { p.giveItemStack(new ItemStack(ModItems.HUNNU_BOW)); p.giveItemStack(new ItemStack(Items.ARROW, 64)); }
            case TURKIC_KHAGANATE -> {
                p.giveItemStack(new ItemStack(ModItems.TURKIC_KYLYCH)); p.giveItemStack(new ItemStack(ModItems.BATYR_LAMELLAR_HELMET));
                p.giveItemStack(new ItemStack(ModItems.BATYR_LAMELLAR_CHESTPLATE)); p.giveItemStack(new ItemStack(ModItems.BATYR_LAMELLAR_LEGGINGS)); p.giveItemStack(new ItemStack(ModItems.BATYR_LAMELLAR_BOOTS));
            }
            case POR_BAZHYN -> p.giveItemStack(new ItemStack(ModItems.POR_BAZHYN_HALBERD));
            case MONGOL -> { p.giveItemStack(new ItemStack(ModItems.NOMAD_SABER)); p.giveItemStack(new ItemStack(Items.ARROW, 48)); }
            case DZUNGAR -> p.giveItemStack(new ItemStack(ModItems.MATCHLOCK_PISHCHAL));
            case URYANKHAI -> p.giveItemStack(new ItemStack(ModItems.FLINTLOCK_RIFLE));
            case BELOTSARSK_1914 -> p.giveItemStack(new ItemStack(ModItems.REVOLVER_1914));
            case TNR_1921 -> p.giveItemStack(new ItemStack(ModItems.CAVALRY_SHASHKA));
            case FRONT_1941 -> {
                p.giveItemStack(new ItemStack(ModItems.MOSIN_RIFLE)); p.giveItemStack(new ItemStack(ModItems.PPSH_41));
                p.giveItemStack(new ItemStack(ModItems.TNR_1941_HELMET)); p.giveItemStack(new ItemStack(ModItems.TNR_1941_CHESTPLATE));
                p.giveItemStack(new ItemStack(ModItems.TNR_1941_LEGGINGS)); p.giveItemStack(new ItemStack(ModItems.TNR_1941_BOOTS));
            }
            case SOVIET_TUVA -> p.giveItemStack(new ItemStack(ModItems.AK_47));
            case NINETIES_KYZYL -> p.giveItemStack(new ItemStack(ModItems.SAWED_OFF_SHOTGUN));
            case MODERN_KYZYL -> p.giveItemStack(new ItemStack(ModItems.TACTICAL_PISTOL));
            case DOG_EMPIRE -> {
                p.giveItemStack(new ItemStack(ModItems.IMPERIAL_GLAIVE)); p.giveItemStack(new ItemStack(ModItems.IMPERIAL_GOLD_HELMET));
                p.giveItemStack(new ItemStack(ModItems.IMPERIAL_GOLD_CHESTPLATE)); p.giveItemStack(new ItemStack(ModItems.IMPERIAL_GOLD_LEGGINGS)); p.giveItemStack(new ItemStack(ModItems.IMPERIAL_GOLD_BOOTS));
            }
            case SHANGHAI_2099 -> {
                p.giveItemStack(new ItemStack(ModItems.SHANGHAI_PLASMA_CARBINE)); p.giveItemStack(new ItemStack(ModItems.NEON_KATANA));
                p.giveItemStack(new ItemStack(ModItems.CYBER_EXO_HELMET)); p.giveItemStack(new ItemStack(ModItems.CYBER_EXO_CHESTPLATE));
                p.giveItemStack(new ItemStack(ModItems.CYBER_EXO_LEGGINGS)); p.giveItemStack(new ItemStack(ModItems.CYBER_EXO_BOOTS));
            }
            case MOON_2150 -> {
                p.giveItemStack(new ItemStack(ModItems.MOON_RAILGUN)); p.giveItemStack(new ItemStack(ModItems.SAYAN_SPACESUIT_HELMET));
                p.giveItemStack(new ItemStack(ModItems.SAYAN_SPACESUIT_CHESTPLATE)); p.giveItemStack(new ItemStack(ModItems.SAYAN_SPACESUIT_LEGGINGS)); p.giveItemStack(new ItemStack(ModItems.SAYAN_SPACESUIT_BOOTS));
            }
            case TIME_CRASH_2200 -> p.giveItemStack(new ItemStack(ModItems.GRAVITY_HAMMER));
            case THUNDER_RIFT, INTERDIMENSIONAL_VOID -> {
                p.giveItemStack(new ItemStack(ModItems.THUNDER_VAJRA)); p.giveItemStack(new ItemStack(ModItems.CELESTIAL_GUARDIAN_HELMET));
                p.giveItemStack(new ItemStack(ModItems.CELESTIAL_GUARDIAN_CHESTPLATE)); p.giveItemStack(new ItemStack(ModItems.CELESTIAL_GUARDIAN_LEGGINGS)); p.giveItemStack(new ItemStack(ModItems.CELESTIAL_GUARDIAN_BOOTS));
                p.giveItemStack(new ItemStack(Items.GOLDEN_APPLE, 3)); p.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 4));
            }
            default -> {}
        }
        p.sendMessage(Text.literal("§a⚔ Выдано снаряжение: " + era.title + "!"), false);
    }

    private static int countItem(ServerPlayerEntity p, net.minecraft.item.Item item) {
        int total = 0;
        for (int i = 0; i < p.getInventory().size(); i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (st.isOf(item)) total += st.getCount();
        }
        return total;
    }

    private static boolean takeItem(ServerPlayerEntity p, net.minecraft.item.Item item, int count) {
        if (countItem(p, item) < count) return false;
        int rem = count;
        for (int i = 0; i < p.getInventory().size() && rem > 0; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (st.isOf(item)) {
                int take = Math.min(rem, st.getCount());
                st.decrement(take);
                rem -= take;
            }
        }
        return true;
    }
}

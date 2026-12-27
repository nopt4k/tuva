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
 * Tuva Time Chronicles v7.0 Dialogue System:
 * - ZERO instant-click quest exploits! Accepting a quest sets an active in-world objective with a glowing beacon & compass.
 * - Rewards (Cafe Feasts, Tuvan Armor, Minusinsk Crates) are STRICTLY locked server-side until the side quest is physically completed!
 * - Free cafe meals remain strictly ONE-TIME per player per era.
 */
public class DialogueManager {
    private static final Random RNG = new Random();

    public static void openDialogue(ServerPlayerEntity player, String dialogueId) {
        MinecraftServer server = player.getServer();

        if (dialogueId.startsWith("ambient_")) {
            sendAmbientGreeting(player, dialogueId);
            return;
        }

        switch (dialogueId) {
            // ======================== STARTER VILLAGE ========================
            case "home_neighbor" -> {
                int stage = CampaignManager.getErrandQuestStage(server, TuvaEra.HOME);
                if (stage == 0) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Сосед-Табунщик", "РОДНАЯ ДЕРЕВНЯ ТЫВЫ", 0xFF81C784,
                            "Экии, соседи! Хотите заслужить вкусный обед в Чайной «Степной Очаг» и тувинские сапоги? Садитесь верхом на оседланного коня рядом с загоном и проскачите 25 метров (ПКМ по лошади) — или возьмите поручение с колодцем у Хозяйки Чайной!",
                            List.of(
                                    new DialogueOption("🐴 Понял! Сажусь на коня и проскачу 25 метров!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Сосед-Табунщик", "РОДНАЯ ДЕРЕВНЯ ТЫВЫ", 0xFF81C784,
                            "Отличная работа! Загляните в сундук вашего дома за Часами Времени и плеером «Кызыл-Бит»!",
                            List.of(new DialogueOption("Спасибо, сосед!", "close"))
                    );
                }
            }
            case "home_cafe_host" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.HOME);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.HOME);
                int qStage = CampaignManager.getCafeQuestStage(server, TuvaEra.HOME);
                if (!unlocked) {
                    if (qStage == 1) {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Хозяйка Чайной «Степной Очаг»", "ЗАДАНИЕ В ПРОЦЕССЕ • КОЛОДЕЦ", 0xFFFFB74D,
                                "Ты ещё не набрал воды! Подойди к деревенскому колодцу на площади (у него светится зелёный луч частиц) и нажми ПКМ — ИЛИ проскачи 25 метров на лошади. Только после этого откроется обед и сапоги!",
                                List.of(new DialogueOption("Уже бегу к колодцу!", "close"))
                        );
                    } else {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Хозяйка Чайной «Степной Очаг»", "ДЕРЕВЕНСКАЯ ЧАЙНАЯ • НУЖЕН КВЕСТ", 0xFFFFB74D,
                                "Экии! Бесплатный обед (1 раз) и тувинские сапоги просто так не выдаю! Возьми поручение — сбегай за водой к деревенскому колодцу (или проскачи 25 м на коне у загона) — и возвращайся!",
                                List.of(
                                        new DialogueOption("🪣 Взять задание: Набрать воды из колодца!", "cafe_task_home"),
                                        new DialogueOption("Поскачу на коне 25 метров!", "close")
                                )
                        );
                    }
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Чайной «Степной Очаг»", "ДЕРЕВЕНСКАЯ ЧАЙНАЯ • ОБЕД ПОЛУЧЕН", 0xFF90A4AE,
                            "Ты уже получил свой бесплатный обед в нашей чайной! Бери Часы Времени в доме и отправляйся в путь!",
                            List.of(
                                    new DialogueOption("👢 Забрать награду: Тувинские сапоги «Кадыг идик»", "armor_boots"),
                                    new DialogueOption("Спасибо, погнали!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Чайной «Степной Очаг»", "ДЕРЕВЕНСКАЯ ЧАЙНАЯ • КВЕСТ ВЫПОЛНЕН!", 0xFFFFCA28,
                            "Молодец, задание выполнено честно! Забирай свой бесплатный Тувинский Обед (1 раз) и Тувинские сапоги «Кадыг идик»!",
                            List.of(
                                    new DialogueOption("🥟 Забрать бесплатный Тувинский Обед (1 раз)", "feast_home"),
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
                    "На стойбище идут Скифские Всадники, Знахари-лекари (лечат врагов!) и Щитоносцы! Берите оружие, выполните доп. задания жителей и скажите, когда начинать оборону!",
                    List.of(
                            new DialogueOption("🏹 Взять Скифское снаряжение (Лук, Сабля, Щит, Стрелы)", "gear_era1"),
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ СТОЙБИЩА! (3 волны)", "start_battle"),
                            new DialogueOption("Мы ещё осмотрим стойбище", "close")
                    )
            );
            case "scythian_elder" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Скифский Старейшина", "ЭПОХА I • КУРГАН АРЖААН", 0xFFFFB300,
                    "На восточном красном холме возвышается Золотой Курган Аржаан. Поднимись по ступеням за Золотом Аржаана, а я помогу провести «Ритуал Золотого Оленя»!",
                    List.of(
                            new DialogueOption("☀ Провести «Ритуал Золотого Оленя»!", "do_ritual"),
                            new DialogueOption("Пойдём на курган!", "close")
                    )
            );
            case "scythian_shepherd" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Степной Табунщик", "ЭПОХА I • КОННАЯ СКАЧКА И ЗАГОН", 0xFF66BB6A,
                    "Хочешь выполнить доп. задание и открыть Трапезную юрту? Сделай это по-настоящему: садись на Скифского Скакуна и проскачи 25 метров ИЛИ зайди в наш круглый загон «Кашаа» и погладь любое животное (ПКМ по овце/лошади)!",
                    List.of(new DialogueOption("🐴 Понял, иду на скакуна / в загон!", "close"))
            );
            case "scythian_cafe_host" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.SCYTHIAN);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.SCYTHIAN);
                int qStage = CampaignManager.getCafeQuestStage(server, TuvaEra.SCYTHIAN);
                if (!unlocked) {
                    if (qStage == 1) {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Хозяйка Трапезной Юрты", "ЗАДАНИЕ В ПРОЦЕССЕ • ЧАБРЕЦ", 0xFFFF9800,
                                "Чабрец ещё не собран! Иди на запад к мосту через Енисей (X:-25 Z:0, ориентируйся по лучу частиц и компасу) и забери корзину со степным чабрецом — тогда открою пир и поножи!",
                                List.of(new DialogueOption("Иду к мосту через Енисей!", "close"))
                        );
                    } else {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Хозяйка Трапезной Юрты", "ЭПОХА I • НУЖНО ВЫПОЛНИТЬ КВЕСТ", 0xFFFF9800,
                                "Без выполненного задания еду и броню не выдаю! Возьми у меня квест — сбегай за степным чабрецом к мосту через Енисей — ИЛИ проскачи 25 м на Скифском Скакуне!",
                                List.of(
                                        new DialogueOption("🌿 Взять задание: Собрать степной чабрец у Енисея!", "cafe_task_era1"),
                                        new DialogueOption("Поскачу на скакуне!", "close")
                                )
                        );
                    }
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Трапезной Юрты", "ЭПОХА I • ОБЕД УЖЕ ПОЛУЧЕН", 0xFF90A4AE,
                            "Бесплатный Кочевой Пир ты уже получил! Удачи в бою против всадников и знахарей!",
                            List.of(
                                    new DialogueOption("🛡 Забрать награду: Степные поножи «Чүвүр»", "armor_trousers"),
                                    new DialogueOption("Спасибо!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Трапезной Юрты", "ЭПОХА I • КВЕСТ ВЫПОЛНЕН!", 0xFFFFD54F,
                            "Отличная работа! Забирай свой заслуженный Кочевой Пир (1 раз) и Степные поножи «Чүвүр»!",
                            List.of(
                                    new DialogueOption("🍖 Забрать бесплатный Кочевой Пир (1 раз)", "feast_era1"),
                                    new DialogueOption("🛡 Получить Степные поножи «Чүвүр» (Броня)", "armor_trousers"),
                                    new DialogueOption("Позже!", "close")
                            )
                    );
                }
            }

            // ======================== ERA II: HORDE ========================
            case "mongol_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Сотник Степного Аала", "ЭПОХА II • ВОЕННЫЙ КОМАНДИР", 0xFF29B6F6,
                    "Вражеские отряды Орды идут с Конными Всадниками, Степными Лекарями и Багатурами! Посетите Великого Шамана у Оваа, выполните задания аала — и запускаем оборону!",
                    List.of(
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ ААЛА! (3 волны)", "start_battle"),
                            new DialogueOption("🛡 Выдать стрелы и саблю", "gear_era2"),
                            new DialogueOption("Сначала осмотрим аал и водопад!", "close")
                    )
            );
            case "tuva_shaman" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Великий Шаман Тывы", "ЭПОХА II • ШАМАНИЗМ, БУБЕН И ХӨӨМЕЙ", 0xFFAB47BC,
                    "Прими мой Шаманский Бубен «Дүңгүр», Амулет «Хөөмей» и Медвежью лапу (чтобы гладить собак). У священного Оваа мы призовём 2 верных Духов-Волков!",
                    List.of(
                            new DialogueOption("🥁 Получить набор Шамана (Бубен + Хөөмей + Медвежья лапа)", "give_shaman_kit"),
                            new DialogueOption("🐺 Провести Ритуал Оваа (Призвать 2 Духов-Волков!)", "do_ritual"),
                            new DialogueOption("Благодарю, Шаман!", "close")
                    )
            );
            case "mongol_herder" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Хранитель Табуна", "ЭПОХА II • ХӨӨМЕЙ И СКАЧКА", 0xFF4DD0E1,
                    "Чтобы выполнить моё доп. задание по-настоящему: возьми Амулет «Хөөмей» у Великого Шамана и спой им (ПКМ по амулету) ИЛИ проскачи 25 метров на Ханском Скакуне у коновязи!",
                    List.of(new DialogueOption("🎶 Понял, иду к Шаману за Хөөмей / на скакуна!", "close"))
            );
            case "mongol_cafe_host" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.MONGOL);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.MONGOL);
                int qStage = CampaignManager.getCafeQuestStage(server, TuvaEra.MONGOL);
                if (!unlocked) {
                    if (qStage == 1) {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Повар Трактира «Алдын-Шай»", "ЗАДАНИЕ В ПРОЦЕССЕ • ДОЗОРНАЯ ВЫШКА", 0xFFFF9800,
                                "Чай ещё не доставлен! Отнеси его к Восточной Дозорной Вышке у ворот (X:9 Z:14, иди на луч частиц) и возвращайся за Ханским Пиром и халатом «Дээл»!",
                                List.of(new DialogueOption("Несу чай к дозорной вышке!", "close"))
                        );
                    } else {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Повар Трактира «Алдын-Шай»", "ЭПОХА II • НУЖНО ВЫПОЛНИТЬ КВЕСТ", 0xFFFF9800,
                                "Даром в «Алдын-Шай» не кормим! Возьми у меня задание — отнеси горячий чай дозорным на Восточную Вышку — ИЛИ проскачи 25 м на Ханском Скакуне!",
                                List.of(
                                        new DialogueOption("🍵 Взять задание: Доставить чай на дозорную вышку!", "cafe_task_era2"),
                                        new DialogueOption("Поскачу на Ханском Скакуне!", "close")
                                )
                        );
                    }
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Трактира «Алдын-Шай»", "ЭПОХА II • ОБЕД УЖЕ ПОЛУЧЕН", 0xFF90A4AE,
                            "Ты уже получил свой бесплатный ханский пир здесь!",
                            List.of(
                                    new DialogueOption("👘 Забрать награду: Тувинский халат-броня «Дээл»", "armor_deel"),
                                    new DialogueOption("Спасибо!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Трактира «Алдын-Шай»", "ЭПОХА II • КВЕСТ ВЫПОЛНЕН!", 0xFFFFD54F,
                            "Задание выполнено! Забирай свой бесплатный Ханский Пир (1 раз) и Тувинский халат-броню «Дээл»!",
                            List.of(
                                    new DialogueOption("🥟 Забрать бесплатный Ханский Пир (1 раз)", "feast_era2"),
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
                    "В сибирской тайге засели Таёжные Всадники и Санитары! Загляните к Проводнику, Купцу и в Чайную, берите у меня Револьвер 1914 — и начинаем оборону!",
                    List.of(
                            new DialogueOption("🔫 Получить Револьвер 1914", "gear_era3"),
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ БЕЛОЦАРСКА! (3 волны)", "start_battle"),
                            new DialogueOption("Сначала осмотрим посёлок и пристань", "close")
                    )
            );
            case "guide_1914" -> {
                int eStage = CampaignManager.getErrandQuestStage(server, TuvaEra.BELOTSARSK_1914);
                ModNetworking.sendOpenDialogue(
                        player, dialogueId,
                        "Проводник Обоза 1914", "ЭПОХА III • ОБРЯД И ПИСЬМО КУПЦУ", 0xFFFFCA28,
                        eStage == 0
                                ? "У моста через Енисей тлеет «Артыш» — проведём обряд! А ещё возьми у меня запечатанное письмо и отнеси его Купцу Белоцарска на другой конец посёлка!"
                                : (eStage == 1 ? "Письмо у тебя! Отнеси его Купцу Белоцарска (на северо-востоке посёлка, X:11 Z:-12)!" : "Спасибо, Купец получил письмо!"),
                        eStage == 0 ? List.of(
                                new DialogueOption("✉ Взять письмо и отнести Купцу Белоцарска", "errand_era3_start"),
                                new DialogueOption("🌿 Провести Обряд «Артыш» у Енисея!", "do_ritual"),
                                new DialogueOption("🩺 Подлечить команду", "heal_team")
                        ) : List.of(
                                new DialogueOption("🌿 Провести Обряд «Артыш» у Енисея!", "do_ritual"),
                                new DialogueOption("🩺 Подлечить команду", "heal_team"),
                                new DialogueOption("Хорошо!", "close")
                        )
                );
            }
            case "merchant_1914" -> {
                int eStage = CampaignManager.getErrandQuestStage(server, TuvaEra.BELOTSARSK_1914);
                if (eStage == 1) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Купец Белоцарска", "ЭПОХА III • ДОСТАВКА ПИСЬМА!", 0xFFFFD54F,
                            "Ага, ты принёс запечатанное письмо прямо от Проводника обоза! Весь товар дошёл целым! Передаю тебе благодарность и открываю стол в Чайной «У Енисея»!",
                            List.of(
                                    new DialogueOption("📜 Вручить письмо Проводника Купцу!", "errand_era3_deliver"),
                                    new DialogueOption("Позже!", "close")
                            )
                    );
                } else if (eStage >= 2) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Купец Белоцарска", "ЭПОХА III • ПИСЬМО ДОСТАВЛЕНО", 0xFF90A4AE,
                            "Спасибо за доставленное письмо! Можешь забрать обед и Тувинскую шапку «Бөрт» в Чайной «У Енисея»!",
                            List.of(new DialogueOption("Удачной торговли!", "close"))
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Купец Белоцарска", "ЭПОХА III • ЖДУ ВЕСТЕЙ", 0xFFFFB74D,
                            "Я жду запечатанное письмо от Проводника Обоза! Сначала подойди к нему в центре посёлка (X:-6 Z:-3), забери письмо и принеси мне!",
                            List.of(new DialogueOption("Иду к Проводнику за письмом!", "close"))
                    );
                }
            }
            case "cafe_1914_host" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.BELOTSARSK_1914);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.BELOTSARSK_1914);
                int qStage = CampaignManager.getCafeQuestStage(server, TuvaEra.BELOTSARSK_1914);
                if (!unlocked) {
                    if (qStage == 1) {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Хозяин Чайной «У Енисея» (1914)", "ЗАДАНИЕ В ПРОЦЕССЕ • ПРИСТАНЬ", 0xFFFF9800,
                                "Бочки ещё не проверены! Сходи на деревянную пристань на реке Енисей (X:-30 Z:-10, иди по лучу частиц) и проверь бочки с чаем — тогда накрою стол и подарю шапку «Бөрт»!",
                                List.of(new DialogueOption("Иду на пристань Енисея!", "close"))
                        );
                    } else {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Хозяин Чайной «У Енисея» (1914)", "ЭПОХА III • НУЖНО ВЫПОЛНИТЬ КВЕСТ", 0xFFFF9800,
                                "Просто так обед и шапку не даю! Возьми у меня задание — проверь бочки с чаем на пристани Енисея — ИЛИ доставь письмо от Проводника Купцу / проскачи 25 м на коне!",
                                List.of(
                                        new DialogueOption("🛢 Взять задание: Проверить бочки с чаем на пристани!", "cafe_task_era3"),
                                        new DialogueOption("Пойду к Проводнику / на коня!", "close")
                                )
                        );
                    }
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяин Чайной «У Енисея» (1914)", "ЭПОХА III • ОБЕД УЖЕ ПОЛУЧЕН", 0xFF90A4AE,
                            "Твой бесплатный обед уже выдан!",
                            List.of(
                                    new DialogueOption("👒 Забрать награду: Тувинская шапка «Бөрт»", "armor_hat"),
                                    new DialogueOption("Спасибо!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяин Чайной «У Енисея» (1914)", "ЭПОХА III • КВЕСТ ВЫПОЛНЕН!", 0xFFFFD54F,
                            "Задание выполнено! Забирай свой бесплатный обед с квасом (1 раз) и Тувинскую шапку «Бөрт»!",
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
                    "Комиссар ТНР (1941)", "ЭПОХА IV • ПРИФРОНТОВАЯ ДЕРЕВНЯ", 0xFF66BB6A,
                    "Враг бросает Кавалеристов, Фронтовых Медиков (снимайте их первыми!), Штурмовиков и Снайперов! Возьмите Мосина, выполните поручения медпалатки и кухни — и начинаем оборону!",
                    List.of(
                            new DialogueOption("🎯 Получить Винтовку Мосина 1941", "gear_era4"),
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ РУБЕЖА 1941! (4 волны)", "start_battle"),
                            new DialogueOption("Сначала проверим медпалатку и кухню", "close")
                    )
            );
            case "medic_1941" -> {
                int eStage = CampaignManager.getErrandQuestStage(server, TuvaEra.FRONT_1941);
                if (eStage == 0) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Военный Фельдшер", "ЭПОХА IV • ПОРУЧЕНИЕ МЕДПАЛАТКИ", 0xFF81C784,
                            "Бойцам срочно нужны бинты! Сбегай в бетонный ДОТ у передовой (X:-12 Z:10) и забери полевую аптечку — это сразу подлечит команду и откроет Полевую Кухню!",
                            List.of(
                                    new DialogueOption("🩺 Взять задание: Принести аптечку из бетонного ДОТа!", "errand_era4_start"),
                                    new DialogueOption("Чуть позже!", "close")
                            )
                    );
                } else if (eStage == 1) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Военный Фельдшер", "ЗАДАНИЕ В ПРОЦЕССЕ • ДОТ", 0xFFFFB74D,
                            "Аптечка лежит внутри бетонного ДОТа на юге деревни (X:-12 Z:10, ориентируйся на белый луч частиц)! Сбегай туда!",
                            List.of(new DialogueOption("Бегу в ДОТ за аптечкой!", "close"))
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Военный Фельдшер", "ЭПОХА IV • АПТЕЧКА ДОСТАВЛЕНА!", 0xFF81C784,
                            "Спасибо за полевую аптечку! Вся команда подлечена, а Повар Полевой Кухни ждёт вас!",
                            List.of(new DialogueOption("Служим ТНР!", "close"))
                    );
                }
            }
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
                int qStage = CampaignManager.getCafeQuestStage(server, TuvaEra.FRONT_1941);
                if (!unlocked) {
                    if (qStage == 1) {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Повар Полевой Кухни ТНР", "ЗАДАНИЕ В ПРОЦЕССЕ • ОКОПЫ", 0xFFFF9800,
                                "Котелки ещё не донесены! Отнеси их на пост в окопах (X:8 Z:15, иди по зелёному лучу частиц) и возвращайся за фронтовым пайком!",
                                List.of(new DialogueOption("Несу котелки к окопам!", "close"))
                        );
                    } else {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Повар Полевой Кухни ТНР", "ЭПОХА IV • НУЖНО ВЫПОЛНИТЬ КВЕСТ", 0xFFFF9800,
                                "Фронтовой паёк выдаю строго 1 раз и только за дело! Возьми у меня задание — отнеси горячие котелки на пост в окопах — ИЛИ принеси аптечку Фельдшеру / обкатай коня 25 м!",
                                List.of(
                                        new DialogueOption("🍲 Взять задание: Отнести горячие котелки в окопы!", "cafe_task_era4"),
                                        new DialogueOption("Пойду к Фельдшеру!", "close")
                                )
                        );
                    }
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Полевой Кухни ТНР", "ЭПОХА IV • ПАЁК УЖЕ ВЫДАН", 0xFF90A4AE,
                            "Ты уже получил свой фронтовой паёк! Ни шагу назад!",
                            List.of(new DialogueOption("Так точно!", "close"))
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Полевой Кухни ТНР", "ЭПОХА IV • КВЕСТ ВЫПОЛНЕН!", 0xFF81C784,
                            "Бойцы накормлены! Вот твой заслуженный Фронтовой Паёк (1 раз): Согажа, Буузы, Боорзаки и Байкал!",
                            List.of(
                                    new DialogueOption("🍲 Забрать свой Фронтовой Паёк (1 раз)", "feast_era4"),
                                    new DialogueOption("Позже!", "close")
                            )
                    );
                }
            }

            // ======================== ERA V: HUGE MODERN KYZYL DISTRICT ========================
            case "kyzyl_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Офицер Обороны Кызыла", "ЭПОХА V • БОЛЬШОЙ РАЙОН КЫЗЫЛА", 0xFF29B6F6,
                    "Добро пожаловать на широкий проспект Кызыла! Вокруг 8 хрущёвок, Национальный театр, ТЦ «Кызыл-Плаза», набережная Енисея с «Центром Азии», кафе «Тос-Карак» и ларёк «Минусинск». Погладьте псов Медвежьей лапой, выполните доставку — и перехватим дронов!",
                    List.of(
                            new DialogueOption("⚔ НАЧАТЬ ПЕРЕХВАТ ДРОНОВ «ШАНХАЙ-01»! (2 волны)", "start_battle"),
                            new DialogueOption("🐾 Потерял Медвежью лапу — дай новую!", "give_bear_paw"),
                            new DialogueOption("Погуляем по большому Кызылу!", "close")
                    )
            );
            case "kyzyl_elder" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Хранитель Центра Азии", "ЭПОХА V • НАБЕРЕЖНАЯ ЕНИСЕЯ", 0xFFFFD54F,
                    "У обелиска «Центр Азии» на набережной Енисея проведём светлый «Обряд Белой Пищи (Ак Чем)»!",
                    List.of(
                            new DialogueOption("🥛 Провести «Обряд Белой Пищи (Ак Чем)»!", "do_ritual"),
                            new DialogueOption("Какая красивая набережная!", "close")
                    )
            );
            case "tuva_dog_leader" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Мудрый Пёс Центра Азии", "РАЗУМНЫЕ ПСЫ КЫЗЫЛА", 0xFFFFD54F,
                    "Гав... экии! На нашем большом проспекте с хрущёвками и театром отлично гуляется! Хочешь выполнить моё задание и открыть кафе «Тос-Карак» и ларёк «Минусинск»? Возьми в руки Медвежью лапу и погладь меня по-настоящему (ПКМ лапой по мне)!",
                    List.of(
                            new DialogueOption("😂 Расскажи прикол про псов Тывы", "tell_dog_joke"),
                            new DialogueOption("🐾 Сейчас возьму Медвежью лапу и поглажу тебя!", "close")
                    )
            );
            case "kyzyl_cafe_chef" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.MODERN_KYZYL);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.MODERN_KYZYL);
                int qStage = CampaignManager.getCafeQuestStage(server, TuvaEra.MODERN_KYZYL);
                if (!unlocked) {
                    if (qStage == 1) {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Шеф-Повар Кафе «Тос-Карак»", "ДОСТАВКА В ПРОЦЕССЕ • ХРУЩЁВКА", 0xFFFF9800,
                                "Заказ ещё не доставлен! Перейди проспект и донеси горячие буузы до Подъезда №1 хрущёвки (X:-17 Z:-26, иди по зелёному лучу частиц) — тогда угощу обедом!",
                                List.of(new DialogueOption("Несу буузы в Подъезд №1!", "close"))
                        );
                    } else {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Шеф-Повар Кафе «Тос-Карак»", "ЭПОХА V • НУЖНО ВЫПОЛНИТЬ КВЕСТ", 0xFFFF9800,
                                "Бесплатный обед (1 раз) просто так не отдаю! Возьми доставку горячих бууз в Подъезд №1 хрущёвки через дорогу ИЛИ погладь разумного пса Медвежьей лапой!",
                                List.of(
                                        new DialogueOption("🛵 Взять доставку: Отнести буузы в Подъезд №1 хрущёвки!", "cafe_task_era5"),
                                        new DialogueOption("Пойду поглажу пса Медвежьей лапой!", "close")
                                )
                        );
                    }
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Шеф-Повар Кафе «Тос-Карак»", "ЭПОХА V • ОБЕД УЖЕ ПОЛУЧЕН", 0xFF90A4AE,
                            "Ты уже получил свой бесплатный тувинский обед в «Тос-Карак»! А если выполнишь минимум 2 доп. квеста Кызыла, можешь забрать полный комплект Тувинской Брони!",
                            List.of(
                                    new DialogueOption("👘 Забрать Полную Тувинскую Броню (нужно 2/4 квестов)", "armor_full"),
                                    new DialogueOption("Спасибо!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Шеф-Повар Кафе «Тос-Карак»", "ЭПОХА V • КВЕСТ ВЫПОЛНЕН!", 0xFFFFD54F,
                            "Заказ выполнен на отлично! Забирай свой бесплатный Полный Тувинский Обед (1 раз), а за 2 выполненных доп. квеста — ещё и полный комплект Тувинской Брони!",
                            List.of(
                                    new DialogueOption("🥟 Забрать бесплатный Полный Тувинский Обед (1 раз)", "feast_era5"),
                                    new DialogueOption("👘 Получить Полную Тувинскую Броню (нужно 2/4 квестов)", "armor_full"),
                                    new DialogueOption("Позже!", "close")
                            )
                    );
                }
            }
            case "minusinsk_vendor" -> {
                if (CampaignManager.isCafeUnlocked(server, TuvaEra.MODERN_KYZYL)) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Продавец Ларька «Минусинск»", "ЭПОХА V • ЛАРЁК ОТКРЫТ!", 0xFF4FC3F7,
                            "За отличную работу в Кызыле — держите свежий ящик напитков из Минусинска (1 раз на игрока)! А шаурму-реликвию ищите в тайнике у Национального театра на западе!",
                            List.of(
                                    new DialogueOption("🥤 Забрать ящик напитков из Минусинска (1 раз)", "give_drinks"),
                                    new DialogueOption("Спасибо, брат!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Продавец Ларька «Минусинск»", "ЭПОХА V • НУЖНО ВЫПОЛНИТЬ КВЕСТ", 0xFFFF9800,
                            "Просто так ящик не отдаю! Погладь разумного пса Медвежьей лапой ИЛИ выполни доставку бууз для кафе «Тос-Карак» в хрущёвку — тогда выдам напитки!",
                            List.of(new DialogueOption("Понял, иду выполнять задание!", "close"))
                    );
                }
            }

            // ======================== ERA VI: HUGE NEO-IMPERIAL METROPOLIS ========================
            case "empire_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Командир Повстанцев", "ЭПОХА VI • МЕГАПОЛИС ВЕЛИКОЙ ИМПЕРИИ", 0xFFFFCA28,
                    "Посмотри на этот гигантский проспект: 10 мраморно-золотых небоскрёбов, Имперский Сенат и две Триумфальные Арки! Выполните задания города, берите алмазную броню — и начинаем штурм!",
                    List.of(
                            new DialogueOption("💎 Взять Алмазную броню Повстанцев", "gear_era6"),
                            new DialogueOption("⚔ НАЧАТЬ ШТУРМ ИМПЕРИИ ПСОВ! (4 волны)", "start_battle"),
                            new DialogueOption("Сначала исследуем мегаполис!", "close")
                    )
            );
            case "dog_empire_envoy" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Посол Псовой Сверхдержавы", "ЭПОХА VI • СТОЛИЦА ПЛАНЕТЫ", 0xFFFFB300,
                    "У Золотого Фонтана проведём «Ритуал Степного Ветра»! А чтобы задобрить наших псов-горожан и выполнить поручение — погладь любого имперского пса на проспекте Медвежьей лапой!",
                    List.of(
                            new DialogueOption("👑 Провести «Ритуал Коронации Степного Ветра»!", "do_ritual"),
                            new DialogueOption("🐾 Пойду гладить имперских псов Медвежьей лапой!", "close")
                    )
            );
            case "empire_cafe_chef" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.DOG_EMPIRE);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.DOG_EMPIRE);
                int qStage = CampaignManager.getCafeQuestStage(server, TuvaEra.DOG_EMPIRE);
                if (!unlocked) {
                    if (qStage == 1) {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Шеф-Повар «Царского Пира»", "ЗАДАНИЕ В ПРОЦЕССЕ • ТРИУМФАЛЬНАЯ АРКА", 0xFFFF9800,
                                "Приглашения ещё не доставлены! Пройди по грандиозному проспекту на север к Северной Триумфальной Арке (X:0 Z:-46, иди по лучу частиц) — тогда открою пир!",
                                List.of(new DialogueOption("Иду к Северной Триумфальной Арке!", "close"))
                        );
                    } else {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Шеф-Повар «Царского Пира»", "ЭПОХА VI • НУЖНО ВЫПОЛНИТЬ КВЕСТ", 0xFFFF9800,
                                "Королевский обед (1 раз) нужно заработать! Возьми у меня задание — отнеси приглашения к Северной Триумфальной Арке проспекта — ИЛИ погладь Имперского пса Медвежьей лапой!",
                                List.of(
                                        new DialogueOption("📜 Взять задание: Доставить приглашения к Арке!", "cafe_task_era6"),
                                        new DialogueOption("Пойду гладить имперских псов!", "close")
                                )
                        );
                    }
                } else if (claimed) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Шеф-Повар «Царского Пира»", "ЭПОХА VI • ПИР УЖЕ ПОЛУЧЕН", 0xFF90A4AE,
                            "Ты уже получил свой бесплатный Имперский Пир! Удачи в штурме!",
                            List.of(new DialogueOption("Спасибо, Шеф!", "close"))
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Шеф-Повар «Царского Пира»", "ЭПОХА VI • КВЕСТ ВЫПОЛНЕН!", 0xFFFFD54F,
                            "Заслуженный приём! Забирай свой бесплатный Имперский Тувинский Пир (1 раз)!",
                            List.of(
                                    new DialogueOption("👑 Забрать бесплатный Имперский Пир (1 раз)", "feast_era6"),
                                    new DialogueOption("Позже!", "close")
                            )
                    );
                }
            }

            // ======================== ERA VII: HUGE SHANGHAI 2099 MEGACITY ========================
            case "shanghai_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Командир Штурма 2099", "ЭПОХА VII • ОГРОМНЫЙ ШАНХАЙ-2099", 0xFFE040FB,
                    "Над улицами тянутся два неоновых моста, 10 бруталистских небоскрёбов и гигантская 58-блоковая Башня корпорации с голограммой карпа! Выполните задания Хакера и Баристы, берите плазму — и на штурм!",
                    List.of(
                            new DialogueOption("⚡ Взять Плазменный Карабин «Шанхай-99»", "gear_era7"),
                            new DialogueOption("⚔ НАЧАТЬ ШТУРМ БАШНИ! (4 волны)", "start_battle"),
                            new DialogueOption("Сначала исследуем мегаполис 2099", "close")
                    )
            );
            case "shanghai_hacker" -> {
                int eStage = CampaignManager.getErrandQuestStage(server, TuvaEra.SHANGHAI_2099);
                ModNetworking.sendOpenDialogue(
                        player, dialogueId,
                        "Кибер-Хакер «Сайбер-Кызыл»", "ЭПОХА VII • ВЗЛОМ И РИТУАЛ", 0xFF00E5FF,
                        eStage == 0
                                ? "Йо! Проберись к терминалу безопасности корпорации перед входом в Башню (X:-10 Z:24) и взломай его — откроешь Кибер-Кафе «Неон-Шай»! Плюс можем запустить «Кибер-Шаманский Взлом»!"
                                : (eStage == 1 ? "Терминал прямо перед входом в Башню (X:-10 Z:24, иди по белому лучу частиц)! Доберись до него!" : "Отличный взлом! Система Башни ослаблена, а «Неон-Шай» ждёт тебя!"),
                        eStage == 0 ? List.of(
                                new DialogueOption("💻 Взять задание: Взломать терминал у Башни!", "errand_era7_start"),
                                new DialogueOption("⚡ Провести «Кибер-Шаманский Взлом Матрицы»!", "do_ritual"),
                                new DialogueOption("🎵 Врубить «Дискошейк» на полную!", "play_diskoshejk")
                        ) : List.of(
                                new DialogueOption("⚡ Провести «Кибер-Шаманский Взлом Матрицы»!", "do_ritual"),
                                new DialogueOption("🎵 Врубить «Дискошейк» на полную!", "play_diskoshejk"),
                                new DialogueOption("Иду к Башне!", "close")
                        )
                );
            }
            case "shanghai_barista" -> {
                boolean unlocked = CampaignManager.isCafeUnlocked(server, TuvaEra.SHANGHAI_2099);
                boolean claimed = CampaignManager.hasClaimedCafeMeal(server, player, TuvaEra.SHANGHAI_2099);
                int qStage = CampaignManager.getCafeQuestStage(server, TuvaEra.SHANGHAI_2099);
                if (!unlocked) {
                    if (qStage == 1) {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Кибер-Бариста «Неон-Шай»", "ЗАДАНИЕ В ПРОЦЕССЕ • ГОЛОГРАММА КАРПА", 0xFFFF9800,
                                "Сигнал ещё не снят! Подойди прямо под гигантскую голограмму карпа перед Башней (X:12 Z:22, там светится платформа и зелёный луч) — и возвращайся за Кибер-Сетом!",
                                List.of(new DialogueOption("Иду под голограмму карпа!", "close"))
                        );
                    } else {
                        ModNetworking.sendOpenDialogue(
                                player, dialogueId,
                                "Кибер-Бариста «Неон-Шай»", "ЭПОХА VII • НУЖНО ВЫПОЛНИТЬ КВЕСТ", 0xFFFF9800,
                                "Бесплатный Кибер-Сет (1 раз) только за работу! Возьми у меня задание — подойди под гигантскую голограмму карпа и просканируй сигнал — ИЛИ взломай терминал для Хакера!",
                                List.of(
                                        new DialogueOption("🐟 Взять задание: Просканировать голограмму карпа!", "cafe_task_era7"),
                                        new DialogueOption("Пойду к Хакеру!", "close")
                                )
                        );
                    }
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
                            "Кибер-Бариста «Неон-Шай»", "ЭПОХА VII • КВЕСТ ВЫПОЛНЕН!", 0xFF00E5FF,
                            "Скан принят! Забирай свой бесплатный Кибер-Сет (Неон-Буузы, Хойтпак и Саянский Энергетик — 1 раз)!",
                            List.of(
                                    new DialogueOption("⚡ Забрать бесплатный Кибер-Сет (1 раз)", "feast_era7"),
                                    new DialogueOption("Позже!", "close")
                            )
                    );
                }
            }

            // ======================== ERA VIII: HUGE HIGHLAND MONASTERY & GIANT RIFT ========================
            case "rift_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Страж Высокогорной Обители", "ЭПОХА VIII • ГРАНДИОЗНЫЙ МОНАСТЫРЬ", 0xFFFF5252,
                    "Позади — великий буддийский Хүрээ и Золотая Ступа, а впереди — гигантский 72-блоковый Разлом Грома! Посетите Верховного Ламу, ударьте в настоящий Храмовый Колокол — и начинаем финал!",
                    List.of(
                            new DialogueOption("🍎 Получить финальный запас (Золотые яблоки + Буузы + Чай)", "gear_era8"),
                            new DialogueOption("⚔ НАЧАТЬ ФИНАЛЬНУЮ БИТВУ В РАЗЛОМЕ ГРОМА!", "start_battle"),
                            new DialogueOption("Сначала осмотрим монастырь и храм!", "close")
                    )
            );
            case "supreme_lama" -> {
                int eStage = CampaignManager.getErrandQuestStage(server, TuvaEra.THUNDER_RIFT);
                int cStage = CampaignManager.getCafeQuestStage(server, TuvaEra.THUNDER_RIFT);
                ModNetworking.sendOpenDialogue(
                        player, dialogueId,
                        "Верховный Лама Тывы", "ЭПОХА VIII • ХРАМ И НЕБЕСНАЯ МАНДАЛА", 0xFFFFD54F,
                        "Добро пожаловать в великую обитель! Проведи со мной «Небесную Мандалу», чтобы 4 Буддийских Бога спустились с небес. Для доп. квестов — физически подойди к Золотой Ступе (X:-24 Z:-6) и ударь ПКМ в настоящий Колокол внутри Главного Храма (X:0 Z:-26)!",
                        List.of(
                                new DialogueOption("☸ Провести Небесную Мандалу (ПРИЗВАТЬ 4 БОГОВ!)", "do_ritual"),
                                new DialogueOption(eStage == 0 ? "🙏 Взять квест: Помолиться у Золотой Ступы" : "🙏 Квест Ступы уже активен/выполнен", "errand_era8_start"),
                                new DialogueOption(cStage == 0 ? "🔔 Взять квест: Ударить в Колокол в Главном Храме" : "🔔 Квест Колокола уже активен/выполнен", "cafe_task_era8")
                        )
                );
            }
            default -> {}
        }
    }

    private static void sendAmbientGreeting(ServerPlayerEntity player, String id) {
        String[] lines = switch (id) {
            case "ambient_home" -> new String[]{
                    "§a[Житель деревни] §f«Экии! Сбегай к колодцу или прокатись на коне — и в Чайной накормят буузами!»",
                    "§a[Житель деревни] §f«Слыхал, в сундуке вашего дома тикают странные Часы Времени!»"
            };
            case "ambient_scythian" -> new String[]{
                    "§e[Скифский кочевник] §f«Красные скалы сегодня горячие, а курган Аржаан сияет золотом!»",
                    "§e[Скифский кочевник] §f«Остерегайся вражеских знахарей — они лечат своих воинов в бою!»"
            };
            case "ambient_mongol" -> new String[]{
                    "§b[Житель аала] §f«Наш водопад в горах чист, как хрусталь. А Великий Шаман ждёт у Оваа!»",
                    "§b[Житель аала] §f«Отнеси чай дозорным на вышку — в «Алдын-Шай» за это выдают халат «Дээл»!»"
            };
            case "ambient_1914" -> new String[]{
                    "§e[Житель Белоцарска] §f«На пристани у Енисея только что разгрузили бочки с чаем.»",
                    "§e[Житель Белоцарска] §f«У таёжных бандитов появились всадники и санитары — будьте начеку!»"
            };
            case "ambient_1941" -> new String[]{
                    "§7[Житель ТНР 1941] §f«В бетонном ДОТе осталась полевая аптечка для медпалатки!»",
                    "§7[Житель ТНР 1941] §f«Осторожнее у воронок от снарядов — вражеские медики прячутся за пехотой!»"
            };
            case "ambient_kyzyl" -> new String[]{
                    "§f[Житель Кызыла] §f«Какой огромный наш район Кызыла: и хрущёвки, и театр, и «Кызыл-Плаза»!»",
                    "§f[Житель Кызыла] §f«Разумные псы обожают, когда их гладят Медвежьей лапой!»"
            };
            case "ambient_empire" -> new String[]{
                    "§6[Гражданин Империи] §f«Прогуляйся до Северной Триумфальной Арки и Имперского Сената — дух захватывает!»",
                    "§6[Гражданин Империи] §f«Видел летающие золотые лимузины над проспектом? Роскошно!»"
            };
            case "ambient_shanghai" -> new String[]{
                    "§b[Житель Шанхая-2099] §f«Эта 58-блоковая Башня корпорации кибер-псов уходит прямо в облака!»",
                    "§b[Житель Шанхая-2099] §f«Голограмма гигантского карпа у входа светится всю ночь напролёт!»"
            };
            default -> new String[]{
                    "§6[Монах обители] §f«Ударь в настоящий Храмовый Колокол в главном Хүрээ и помолись у Золотой Ступы!»"
            };
        };
        player.sendMessage(Text.literal(lines[RNG.nextInt(lines.length)]), false);
    }

    public static void handleChoice(MinecraftServer server, ServerPlayerEntity player, String dialogueId, String actionId) {
        if ("close".equals(actionId)) return;

        switch (actionId) {
            case "start_battle" -> CampaignManager.startEraBattle(server, player);
            case "do_ritual" -> CampaignManager.performShamanicRitual(server, player);

            // =========================================================================
            // ACCEPT PHYSICAL SIDE QUESTS (NEVER INSTANT-UNLOCKS REWARDS!)
            // =========================================================================
            case "cafe_task_home" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.HOME,
                    "Подойдите к Деревенскому Колодцу на площади (наберите воды) и вернитесь в Чайную!");
            case "cafe_task_era1" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.SCYTHIAN,
                    "Сходите к мосту через Енисей (X:-25 Z:0) за степным чабрецом для Трапезной юрты!");
            case "cafe_task_era2" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.MONGOL,
                    "Отнесите горячий чай на Восточную Дозорную Вышку (X:9 Z:14)!");
            case "cafe_task_era3" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.BELOTSARSK_1914,
                    "Сходите на деревянную пристань Енисея (X:-30 Z:-10) и проверьте бочки с чаем!");
            case "cafe_task_era4" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.FRONT_1941,
                    "Доставьте горячие котелки на пост в окопах (X:8 Z:15)!");
            case "cafe_task_era5" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.MODERN_KYZYL,
                    "Доставьте заказ горячих бууз в Подъезд №1 хрущёвки через дорогу (X:-17 Z:-26)!");
            case "cafe_task_era6" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.DOG_EMPIRE,
                    "Отнесите приглашения к Северной Триумфальной Арке проспекта (X:0 Z:-46)!");
            case "cafe_task_era7" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.SHANGHAI_2099,
                    "Встаньте под гигантской голограммой карпа перед Башней (X:12 Z:22), чтобы снять сигнал!");
            case "cafe_task_era8" -> CampaignManager.acceptCafeQuest(server, player, TuvaEra.THUNDER_RIFT,
                    "Войдите в Главный Буддийский Храм (X:0 Z:-26) и ударьте ПКМ в настоящий Колокол!");

            // MULTI-STEP RESIDENT ERRANDS (Physical travel required!)
            case "errand_era3_start" -> CampaignManager.acceptErrandQuest(server, player, TuvaEra.BELOTSARSK_1914,
                    "Отнесите запечатанное письмо Проводника Купцу Белоцарска (X:11 Z:-12)!");
            case "errand_era3_deliver" -> {
                if (CampaignManager.getErrandQuestStage(server, TuvaEra.BELOTSARSK_1914) == 1) {
                    CampaignState state = CampaignState.get(server);
                    state.errandQuestStage[TuvaEra.BELOTSARSK_1914.index] = 2;
                    state.markDirty();
                    CampaignManager.unlockCafeForEra(server, player, TuvaEra.BELOTSARSK_1914, "Доставлено письмо от Проводника Купцу");
                    CampaignManager.completeSideQuestSlot(server, player, TuvaEra.BELOTSARSK_1914, 2, "Передал запечатанное письмо Купцу Белоцарска");
                } else {
                    player.sendMessage(Text.literal("§c🔒 Сначала возьмите письмо у Проводника Обоза в центре посёлка!"), false);
                }
            }
            case "errand_era4_start" -> CampaignManager.acceptErrandQuest(server, player, TuvaEra.FRONT_1941,
                    "Принесите полевую аптечку из бетонного ДОТа у передовой (X:-12 Z:10)!");
            case "errand_era7_start" -> CampaignManager.acceptErrandQuest(server, player, TuvaEra.SHANGHAI_2099,
                    "Доберитесь до корпоративного терминала перед входом в Башню (X:-10 Z:24) и взломайте его!");
            case "errand_era8_start" -> CampaignManager.acceptErrandQuest(server, player, TuvaEra.THUNDER_RIFT,
                    "Подойдите к Золотой Ступе на западной террасе (X:-24 Z:-6), чтобы совершить молитву!");

            // =========================================================================
            // STRICTLY GUARDED ONE-TIME FREE MEALS (SERVER VERIFIES QUEST COMPLETION!)
            // =========================================================================
            case "feast_home" -> {
                if (!CampaignManager.isCafeUnlocked(server, TuvaEra.HOME)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание (вода из колодца или скачка 25 м на коне)!"), false);
                    return;
                }
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.HOME)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                    player.sendMessage(Text.literal("§6🥟 Получен ваш бесплатный обед в Чайной «Степной Очаг»!"), false);
                }
            }
            case "feast_era1" -> {
                if (!CampaignManager.isCafeUnlocked(server, TuvaEra.SCYTHIAN)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание (чабрец у Енисея, скачка на коне или загон)!"), false);
                    return;
                }
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.SCYTHIAN)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BOORZAK, 4));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                    player.sendMessage(Text.literal("§6🍖 Получен ваш бесплатный Кочевой Пир (Эпоха I)!"), false);
                }
            }
            case "feast_era2" -> {
                if (!CampaignManager.isCafeUnlocked(server, TuvaEra.MONGOL)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание (чай на вышку, Хөөмей или скачка на коне)!"), false);
                    return;
                }
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.MONGOL)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                    player.sendMessage(Text.literal("§6🥟 Получен ваш бесплатный Ханский Пир в «Алдын-Шай»!"), false);
                }
            }
            case "feast_era3" -> {
                if (!CampaignManager.isCafeUnlocked(server, TuvaEra.BELOTSARSK_1914)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание (бочки на пристани, письмо Купцу или скачка)!"), false);
                    return;
                }
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.BELOTSARSK_1914)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                    player.sendMessage(Text.literal("§e🥟 Получен ваш бесплатный обед в Чайной 1914!"), false);
                }
            }
            case "feast_era4" -> {
                if (!CampaignManager.isCafeUnlocked(server, TuvaEra.FRONT_1941)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание (котелки в окопы, аптечка из ДОТа или конь)!"), false);
                    return;
                }
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.FRONT_1941)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BOORZAK, 4));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_BAIKAL, 3));
                    player.sendMessage(Text.literal("§a🍲 Получен ваш бесплатный паёк Полевой Кухни ТНР!"), false);
                }
            }
            case "feast_era5" -> {
                if (!CampaignManager.isCafeUnlocked(server, TuvaEra.MODERN_KYZYL)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание (доставка в хрущёвку или погладьте пса лапой)!"), false);
                    return;
                }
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
                if (!CampaignManager.isCafeUnlocked(server, TuvaEra.DOG_EMPIRE)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание (приглашения у Арки или погладьте пса лапой)!"), false);
                    return;
                }
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.DOG_EMPIRE)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 4));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_TARKHUN, 3));
                    player.sendMessage(Text.literal("§6👑 Получен ваш бесплатный Имперский Пир в «Царском Пире»!"), false);
                }
            }
            case "feast_era7" -> {
                if (!CampaignManager.isCafeUnlocked(server, TuvaEra.SHANGHAI_2099)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание (скан голограммы карпа или взлом терминала)!"), false);
                    return;
                }
                if (CampaignManager.tryClaimCafeMeal(server, player, TuvaEra.SHANGHAI_2099)) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 4));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                    player.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 4));
                    player.sendMessage(Text.literal("§b⚡ Получен ваш бесплатный Кибер-Сет в «Неон-Шай 2099»!"), false);
                }
            }

            // =========================================================================
            // STRICTLY GUARDED ONE-TIME TUVAN ARMOR & MINUSINSK REWARDS!
            // =========================================================================
            case "armor_boots" -> {
                if (!CampaignManager.hasCompletedAtLeastOneSideQuest(server, TuvaEra.HOME)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание в родной деревне (колодец или конь 25 м)!"), false);
                    return;
                }
                if (CampaignManager.tryClaimArmorReward(server, player, "boots")) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BOOTS, 1));
                    player.sendMessage(Text.literal("§6👢 Получены Тувинские сапоги «Кадыг идик»!"), false);
                }
            }
            case "armor_trousers" -> {
                if (!CampaignManager.hasCompletedAtLeastOneSideQuest(server, TuvaEra.SCYTHIAN)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание в Скифской эпохе!"), false);
                    return;
                }
                if (CampaignManager.tryClaimArmorReward(server, player, "trousers")) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TROUSERS, 1));
                    player.sendMessage(Text.literal("§6🛡 Получены Степные поножи «Чүвүр»!"), false);
                }
            }
            case "armor_deel" -> {
                if (!CampaignManager.hasCompletedAtLeastOneSideQuest(server, TuvaEra.MONGOL)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание в эпохе Орды!"), false);
                    return;
                }
                if (CampaignManager.tryClaimArmorReward(server, player, "deel")) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_DEEL, 1));
                    player.sendMessage(Text.literal("§6👘 Получен Тувинский халат-броня «Дээл»!"), false);
                }
            }
            case "armor_hat" -> {
                if (!CampaignManager.hasCompletedAtLeastOneSideQuest(server, TuvaEra.BELOTSARSK_1914)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала выполните доп. задание в Белоцарске 1914!"), false);
                    return;
                }
                if (CampaignManager.tryClaimArmorReward(server, player, "hat")) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_HAT, 1));
                    player.sendMessage(Text.literal("§6👒 Получена Тувинская шапка «Бөрт»!"), false);
                }
            }
            case "armor_full" -> {
                CampaignState state = CampaignState.get(server);
                if (state.sideQuestProgress[TuvaEra.MODERN_KYZYL.index] < 2) {
                    player.sendMessage(Text.literal("§c🔒 Для полного комплекта Тувинской Брони нужно выполнить минимум 2 из 4 доп. квестов Кызыла (сейчас: "
                            + state.sideQuestProgress[TuvaEra.MODERN_KYZYL.index] + "/4)!"), false);
                    return;
                }
                if (CampaignManager.tryClaimArmorReward(server, player, "full_kyzyl")) {
                    player.giveItemStack(new ItemStack(ModItems.TUVA_HAT, 1));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_DEEL, 1));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_TROUSERS, 1));
                    player.giveItemStack(new ItemStack(ModItems.TUVA_BOOTS, 1));
                    player.sendMessage(Text.literal("§6👘 Выдан полный комплект Тувинской Национальной Брони!"), false);
                }
            }
            case "give_drinks" -> {
                if (!CampaignManager.isCafeUnlocked(server, TuvaEra.MODERN_KYZYL)) {
                    player.sendMessage(Text.literal("§c🔒 Сначала погладьте разумного пса Медвежьей лапой или доставьте буузы в хрущёвку!"), false);
                    return;
                }
                if (CampaignManager.tryClaimArmorReward(server, player, "minusinsk_crate")) {
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_LEMONADE, 3));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 3));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_TARKHUN, 3));
                    player.giveItemStack(new ItemStack(ModItems.MINUSINSK_BAIKAL, 3));
                    player.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 3));
                    player.sendMessage(Text.literal("§b🥤 Продавец выдал ваш ящик напитков из Минусинска!"), false);
                }
            }

            // =========================================================================
            // ERA COMBAT WEAPONS & MISC
            // =========================================================================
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

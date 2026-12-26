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

/**
 * Tuva Time Chronicles v5.0 Dialogue Engine:
 * - Authentic Tuvan villagers, herders, cafe chefs, merchants, shamans & military commanders in every era (NO Home Keeper!).
 * - Cafes & Minusinsk Kiosk serve Tuvan Food & Drinks ONLY AFTER completing a fun errand (riding horses, helping locals, petting dogs, rituals!).
 * - Earn the full 4-piece Traditional Tuvan Armor Set («Бөрт», «Дээл», «Чүвүр», «Кадыг идик») across the eras!
 */
public class DialogueManager {

    public static void openDialogue(ServerPlayerEntity player, String dialogueId) {
        MinecraftServer server = player.getServer();
        TuvaEra curEra = TuvaEra.fromWorld(player.getServerWorld());

        switch (dialogueId) {
            // ======================== STARTER VILLAGE (NO HOME KEEPER!) ========================
            case "home_neighbor" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Сосед-Табунщик", "РОДНАЯ ДЕРЕВНЯ ТЫВЫ", 0xFF81C784,
                    "Экии, соседи! Рядом с загоном стоит оседланный степной конь — можешь прокатиться на нём 25 метров (ПКМ по лошади) или помочь мне передать привет Хозяйке Чайной «Степной Очаг»! А Часы Времени и плеер ждут в сундуке вашего дома.",
                    List.of(
                            new DialogueOption("📜 Передать весточку от Табунщика в Чайную (Открыть обед!)", "unlock_cafe_home"),
                            new DialogueOption("🐴 Пойду сначала проскачу 25 метров на лошади!", "close")
                    )
            );
            case "home_cafe_host" -> {
                if (CampaignManager.isCafeUnlocked(server, TuvaEra.HOME)) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Чайной «Степной Очаг»", "ДЕРЕВЕНСКАЯ ЧАЙНАЯ • ОТКРЫТО!", 0xFFFFCA28,
                            "Спасибо за помощь, гости дорогие! Садитесь за стол — сегодня свежие Буузы, Хуужуур, горячий Сүттүг шай и Хойтпак! А ещё держите в дорогу настоящие Тувинские сапоги «Кадыг идик»!",
                            List.of(
                                    new DialogueOption("🥟 Забрать Тувинский Обед (Буузы, Хуужуур, Чай, Хойтпак)", "feast_basic"),
                                    new DialogueOption("👢 Получить Тувинские сапоги «Кадыг идик» (Броня)", "armor_boots"),
                                    new DialogueOption("Спасибо, очень вкусно!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Чайной «Степной Очаг»", "ДЕРЕВЕНСКАЯ ЧАЙНАЯ • НУЖНО ПОРУЧЕНИЕ", 0xFFFFB74D,
                            "Экии! У нас в чайной пахнет буузами и горячим чаем, но просто так не угощаем — выполните маленькое поручение: проскачите 25 метров верхом на нашем коне ИЛИ зайдите к Соседу-Табунщику у загона и передайте мне весточку!",
                            List.of(
                                    new DialogueOption("Понял, сейчас выполню поручение!", "close")
                            )
                    );
                }
            }

            // ======================== ERA I: SCYTHIAN (7 YURTS) ========================
            case "scythian_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Скифский Воевода", "ЭПОХА I • ЗАЩИТНИК СТОЙБИЩА", 0xFFFF7043,
                    "Путники! Наше стойбище из семи юрт у Кургана Аржаан ждёт набега грабителей. Осмотрите юрты, проскачите на степном коне, поешьте в Трапезной юрте, возьмите у меня скифское оружие — и скажите, когда начинать оборону!",
                    List.of(
                            new DialogueOption("🏹 Взять Скифское снаряжение (Лук, Сабля, Щит, Стрелы)", "gear_era1"),
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ СТОЙБИЩА! (3 волны)", "start_battle"),
                            new DialogueOption("Мы ещё осмотрим стойбище и курган", "close")
                    )
            );
            case "scythian_elder" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Скифский Старейшина", "ЭПОХА I • КУРГАН АРЖААН", 0xFFFFB300,
                    "На восточном холме сияет Золотой Курган Аржаан. Поднимись по каменным ступеням за Золотом Аржаана, а я помогу провести древний «Ритуал Золотого Оленя»!",
                    List.of(
                            new DialogueOption("☀ Провести «Ритуал Золотого Оленя»!", "do_ritual"),
                            new DialogueOption("Пойдём на курган!", "close")
                    )
            );
            case "scythian_shepherd" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Степной Табунщик", "ЭПОХА I • КОННАЯ СКАЧКА", 0xFF66BB6A,
                    "Рядом со мной стоят оседланные Скифские Скакуны! Садись верхом (ПКМ по коню) и проскачи 25 метров по степи — выполнишь доп. задание, откроешь Трапезную юрту и заслужишь Степные поножи!",
                    List.of(
                            new DialogueOption("🐴 Помочь Табунщику накормить стадо в загоне (Открыть Трапезную!)", "errand_era1"),
                            new DialogueOption("Сажусь на коня и скачу по степи!", "close")
                    )
            );
            case "scythian_cafe_host" -> {
                if (CampaignManager.isCafeUnlocked(server, TuvaEra.SCYTHIAN)) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Трапезной Юрты", "ЭПОХА I • ТРАПЕЗНАЯ ОТКРЫТА!", 0xFFFFD54F,
                            "Отличная скачка и помощь с табуном! Угощайтесь горячей Согажа на шампуре, Хуужууром, Боорзаками и Сүттүг шай — и примите в награду Степные поножи «Чүвүр»!",
                            List.of(
                                    new DialogueOption("🍖 Взять Кочевой Пир (Согажа, Хуужуур, Боорзаки, Чай)", "feast_steppe"),
                                    new DialogueOption("🛡 Получить Степные поножи «Чүвүр» (Тувинская броня)", "armor_trousers"),
                                    new DialogueOption("Благодарю!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяйка Трапезной Юрты", "ЭПОХА I • ОБЕД ЗА ПОРУЧЕНИЕ", 0xFFFF9800,
                            "В нашей трапезной шкворчит сочная Согажа, но даром не кормим! Проскачи 25 метров на Скифском Скакуне у загона (или помоги Степному Табунщику) — и я накрою стол и подарю тувинские поножи!",
                            List.of(
                                    new DialogueOption("Иду к Табунщику и скакунам!", "close")
                            )
                    );
                }
            }

            // ======================== ERA II: HORDE (7 + 1 KHAN YURT) ========================
            case "mongol_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Сотник Степного Аала", "ЭПОХА II • ВОЕННЫЙ КОМАНДИР", 0xFF29B6F6,
                    "Добро пожаловать в ханский аал! Здесь семь юрт, Большая Ханская Юрта и трактир «Алдын-Шай». Обязательно зайди на западный утёс к Великому Шаману за бубном и Медвежьей лапой, а потом запускаем оборону!",
                    List.of(
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ ААЛА! (3 волны)", "start_battle"),
                            new DialogueOption("🛡 Выдать стрелы и саблю", "gear_era2"),
                            new DialogueOption("Сначала осмотрим аал и зайдём к Шаману!", "close")
                    )
            );
            case "tuva_shaman" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Великий Шаман Тывы", "ЭПОХА II • ШАМАНИЗМ, БУБЕН И ХӨӨМЕЙ", 0xFFAB47BC,
                    "Ты пришёл в эпоху духов! Возьми Шаманский Бубен «Дүңгүр», Амулет Горлового Пения «Хөөмей» и Медвежью лапу (чтобы гладить собак). У священного Оваа мы призовём 2 верных Духов-Волков!",
                    List.of(
                            new DialogueOption("🥁 Получить набор Шамана (Бубен + Хөөмей + Медвежья лапа)", "give_shaman_kit"),
                            new DialogueOption("🐺 Провести Ритуал Оваа (Призвать 2 Духов-Волков!)", "do_ritual"),
                            new DialogueOption("Благодарю, Шаман!", "close")
                    )
            );
            case "mongol_herder" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Хранитель Табуна", "ЭПОХА II • ХӨӨМЕЙ И СКАЧКА", 0xFF4DD0E1,
                    "Хочешь заслужить обед в трактире «Алдын-Шай» и настоящий Тувинский халат-броню «Дээл»? Проскачи 25 метров на Ханском Скакуне ИЛИ исполни для табуна горловое пение Хөөмей!",
                    List.of(
                            new DialogueOption("🎶 Исполнить Хөөмей для табуна (Открыть Трактир!)", "errand_era2"),
                            new DialogueOption("Поскачу на Ханском Скакуне!", "close")
                    )
            );
            case "mongol_cafe_host" -> {
                if (CampaignManager.isCafeUnlocked(server, TuvaEra.MONGOL)) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Юрты-Трактира «Алдын-Шай»", "ЭПОХА II • ТРАКТИР ОТКРЫТ!", 0xFFFFD54F,
                            "Слыхал твой Хөөмей и топот копыт по степи! За такое дело держи полный ханский стол (Буузы, Согажа, Хойтпак) и главный доспех — Тувинский халат-броню «Дээл»!",
                            List.of(
                                    new DialogueOption("🥟 Забрать Ханский Пир (Буузы, Согажа, Хойтпак, Чай)", "feast_full"),
                                    new DialogueOption("👘 Получить Тувинский халат-броню «Дээл» (Нагрудник!)", "armor_deel"),
                                    new DialogueOption("Спасибо, повар!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Юрты-Трактира «Алдын-Шай»", "ЭПОХА II • НУЖНО ПОРУЧЕНИЕ", 0xFFFF9800,
                            "Просто так в «Алдын-Шай» не наливаем! Проскачи 25 м на Ханском Скакуне ИЛИ помоги Хранителю Табуна с горловым пением Хөөмей — тогда накрою пир и вручу тувинский халат-броню «Дээл»!",
                            List.of(
                                    new DialogueOption("Понял, иду к Табунщику!", "close")
                            )
                    );
                }
            }

            // ======================== ERA III: BELOTSARSK 1914 (7 CABINS) ========================
            case "commander_1914" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Офицер Заставы 1914", "ЭПОХА III • БЕЛОЦАРСК (7 ИЗБ)", 0xFFFF8A65,
                    "Здравия желаю! Посмотрите, какой крепкий посёлок Белоцарск вырос у Енисея — семь изб и своя чайная! Загляните к Проводнику, Купцу и в Чайную, берите у меня Револьверы 1914 — и начинаем оборону!",
                    List.of(
                            new DialogueOption("🔫 Получить Револьвер 1914", "gear_era3"),
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ БЕЛОЦАРСКА! (3 волны)", "start_battle"),
                            new DialogueOption("Сначала прогуляемся по посёлку", "close")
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
                    "Весть от Проводника обоза? Товар в целости? Золотые вы люди! Я уже распорядился в Чайной «У Енисея» — вас там накормят и подарят праздничную Тувинскую шапку «Бөрт»!",
                    List.of(
                            new DialogueOption("📜 Передать весть от Проводника (Открыть Чайную!)", "errand_era3"),
                            new DialogueOption("Удачной торговли!", "close")
                    )
            );
            case "cafe_1914_host" -> {
                if (CampaignManager.isCafeUnlocked(server, TuvaEra.BELOTSARSK_1914)) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяин Чайной «У Енисея» (1914)", "ЭПОХА III • ЧАЙНАЯ ОТКРЫТА!", 0xFFFFD54F,
                            "Купец сказал, вы помогли с обозом! Заходите греться — горячие Буузы, Хуужуур, квас и чай! А на голову держите нарядную Тувинскую шапку «Бөрт»!",
                            List.of(
                                    new DialogueOption("🥟 Получить Сибирско-Тувинский Обед + Квас", "feast_1914"),
                                    new DialogueOption("👒 Получить Тувинскую шапку «Бөрт» (Шлем!)", "armor_hat"),
                                    new DialogueOption("Спасибо!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Хозяин Чайной «У Енисея» (1914)", "ЭПОХА III • НУЖНО ПОРУЧЕНИЕ", 0xFFFF9800,
                            "Эх, без дела чай не наливаю! Передайте весть от Проводника Купцу Белоцарска (или проскачите 25 м на Обозном Скакуне) — тогда накрою стол и подарю Тувинскую шапку «Бөрт»!",
                            List.of(
                                    new DialogueOption("Иду к Купцу!", "close")
                            )
                    );
                }
            }

            // ======================== ERA IV: FRONT 1941 (8 CABINS) ========================
            case "commissar_1941" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Комиссар ТНР (1941)", "ЭПОХА IV • ПРИФРОНТОВАЯ ДЕРЕВНЯ (8 ИЗБ)", 0xFF66BB6A,
                    "Товарищи! Деревня ТНР и рубеж обороны готовы. Помогите Фельдшеру в медпалатке, чтобы Полевая Кухня выдала вам горячий паёк, возьмите Винтовки Мосина — и дайте сигнал к началу обороны!",
                    List.of(
                            new DialogueOption("🎯 Получить Винтовку Мосина 1941", "gear_era4"),
                            new DialogueOption("⚔ НАЧАТЬ ОБОРОНУ РУБЕЖА 1941! (4 волны + миномёты)", "start_battle"),
                            new DialogueOption("Сначала проверим деревню и медпалатку", "close")
                    )
            );
            case "medic_1941" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Военный Фельдшер", "ЭПОХА IV • ПОРУЧЕНИЕ МЕДПАЛАТКИ", 0xFF81C784,
                    "Помогите перевязать раненых бойцов в медпалатке! За это я дам записку Повару Полевой Кухни — он накормит всю вашу тройку от души!",
                    List.of(
                            new DialogueOption("🩺 Помочь в медпалатке (Открыть Полевую Кухню + Хил!)", "errand_era4"),
                            new DialogueOption("Скоро вернусь!", "close")
                    )
            );
            case "elder_1941" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Староста Деревни ТНР", "ЭПОХА IV • ВЕЧНЫЙ КОСТЁР", 0xFFFF7043,
                    "У Вечного Костра проведём «Огненный Оберег Воинов» — золотые сердца защитят от вражеских миномётов!",
                    List.of(
                            new DialogueOption("🔥 Провести Ритуал «Огненный Оберег Воинов»!", "do_ritual"),
                            new DialogueOption("Держимся!", "close")
                    )
            );
            case "cafe_1941_cook" -> {
                if (CampaignManager.isCafeUnlocked(server, TuvaEra.FRONT_1941)) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Полевой Кухни ТНР", "ЭПОХА IV • КУХНЯ ОТКРЫТА!", 0xFF81C784,
                            "Фельдшер передал, что вы помогли раненым! Вот вам двойной фронтовой тувинский паёк: горячая Согажа, Буузы, Боорзаки и Байкал!",
                            List.of(
                                    new DialogueOption("🍲 Забрать Фронтовой Тувинский Паёк", "feast_1941"),
                                    new DialogueOption("Спасибо, товарищ повар!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Полевой Кухни ТНР", "ЭПОХА IV • ПО ЗАПИСКЕ ФЕЛЬДШЕРА", 0xFFFF9800,
                            "Без дела паёк не положен! Помогите сначала Военному Фельдшеру в белой медпалатке (или обкатайте Кавалерийского Коня 25 м) — и сразу накормлю до отвала!",
                            List.of(
                                    new DialogueOption("Иду в медпалатку!", "close")
                            )
                    );
                }
            }

            // ======================== ERA V: MODERN KYZYL STREET ========================
            case "kyzyl_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Офицер Обороны Кызыла", "ЭПОХА V • УЛИЦА КЫЗЫЛА", 0xFF29B6F6,
                    "Добро пожаловать на главную улицу Кызыла! Прогуляйтесь среди машин и зданий, погладьте наших разумных псов Медвежьей лапой — тогда откроются и Буузная «Тос-Карак», и ларёк «Минусинск»! А как будете готовы — перехватим дронов!",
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
                            new DialogueOption("Красивая улица!", "close")
                    )
            );
            case "tuva_dog_leader" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Мудрый Пёс Центра Азии", "РАЗУМНЫЕ ПСЫ КЫЗЫЛА", 0xFFFFD54F,
                    "Гав... экии! На нашей улице Кызыла сегодня пробок нет, «Дискошейк» качает! Погладь меня (или нажми Медвежьей лапой) — и я договорюсь, чтобы тебя накормили в «Тос-Карак» и угостили напитками из Минусинска!",
                    List.of(
                            new DialogueOption("😂 Расскажи прикол про псов Тывы", "tell_dog_joke"),
                            new DialogueOption("🐾 Погладить пса (Открыть Кафе и Ларёк «Минусинск»!)", "pet_dialogue_dog"),
                            new DialogueOption("До встречи, дружище!", "close")
                    )
            );
            case "kyzyl_cafe_chef" -> {
                if (CampaignManager.isCafeUnlocked(server, TuvaEra.MODERN_KYZYL)) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Кафе «Тос-Карак»", "ЭПОХА V • БУУЗНАЯ ОТКРЫТА!", 0xFFFFD54F,
                            "Наши разумные псы вас похвалили! Добро пожаловать в «Тос-Карак» — лучшие тувинские Буузы, Хуужуур, Согажа, Хойтпак и Сүттүг шай! А если кто не собрал полный тувинский наряд — держите весь комплект брони!",
                            List.of(
                                    new DialogueOption("🥟 Заказать Полный Тувинский Обед (Все 6 блюд!)", "feast_full"),
                                    new DialogueOption("👘 Получить Полный Комплект Тувинской Брони (4 части!)", "armor_full"),
                                    new DialogueOption("Спасибо, лучшее кафе в Кызыле!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Повар Кафе «Тос-Карак»", "ЭПОХА V • НУЖНО ПОРУЧЕНИЕ", 0xFFFF9800,
                            "У нас бесплатный стол только для друзей наших разумных псов! Подойди к любому разумному псу у «Центра Азии» и погладь его (ПКМ или Медвежьей лапой) — и кухня сразу откроется!",
                            List.of(
                                    new DialogueOption("Иду гладить псов у «Центра Азии»!", "close")
                            )
                    );
                }
            }
            case "minusinsk_vendor" -> {
                if (CampaignManager.isCafeUnlocked(server, TuvaEra.MODERN_KYZYL)) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Продавец Ларька «Минусинск»", "ЭПОХА V • ЛАРЁК ОТКРЫТ!", 0xFF4FC3F7,
                            "Друзьям разумных псов — скидка 100%! Забирайте свежайшие напитки из Минусинска: Лимонад, Квас, Тархун, Байкал и Энергетик «Саянский»!",
                            List.of(
                                    new DialogueOption("🥤 Забрать полный ящик напитков из Минусинска!", "give_drinks"),
                                    new DialogueOption("🌯 Взять Кызыльскую шаурму", "give_shawarma"),
                                    new DialogueOption("Спасибо, брат!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Продавец Ларька «Минусинск»", "ЭПОХА V • ПОРУЧЕНИЕ", 0xFFFF9800,
                            "Напитки из Минусинска — товар ценный! Сначала подружись с любым разумным псом на площади (погладь его через диалог или Медвежьей лапой) — тогда выдам целый ящик бесплатно!",
                            List.of(
                                    new DialogueOption("Сейчас поглажу пса и вернусь!", "close")
                            )
                    );
                }
            }

            // ======================== ERA VI: DOG EMPIRE (5 PAVILIONS) ========================
            case "empire_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Командир Повстанцев", "ЭПОХА VI • ИМПЕРИЯ ПСОВ (5 ПАВИЛЬОНОВ)", 0xFFFFCA28,
                    "Посмотри на эти пять золотых павильонов и летающие лимузины! Осмотрите город, зайдите к Послу и в Имперское Кафе «Царский Пир», берите алмазную броню — и начинаем штурм Империи!",
                    List.of(
                            new DialogueOption("💎 Взять Алмазную броню Повстанцев", "gear_era6"),
                            new DialogueOption("⚔ НАЧАТЬ ШТУРМ ИМПЕРИИ ПСОВ! (4 волны)", "start_battle"),
                            new DialogueOption("Сначала осмотрим золотой квартал", "close")
                    )
            );
            case "dog_empire_envoy" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Посол Псовой Сверхдержавы", "ЭПОХА VI • ВЕЛИКАЯ ИМПЕРИЯ ТЫВЫ", 0xFFFFB300,
                    "У Золотого Фонтана проведём «Ритуал Степного Ветра», а если задобришь наших псов-горожан — откроется Имперское Кафе «Царский Пир»!",
                    List.of(
                            new DialogueOption("👑 Провести «Ритуал Коронации Степного Ветра»!", "do_ritual"),
                            new DialogueOption("🐾 Задобрить псов Империи (Открыть «Царский Пир»!)", "errand_era6"),
                            new DialogueOption("Скоро увидимся!", "close")
                    )
            );
            case "empire_cafe_chef" -> {
                if (CampaignManager.isCafeUnlocked(server, TuvaEra.DOG_EMPIRE)) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Шеф-Повар «Царского Пира»", "ЭПОХА VI • КАФЕ ОТКРЫТО!", 0xFFFFD54F,
                            "Посол дал добро! Для почётных гостей Империи — лучшие золотые Буузы, Согажа, Хойтпак и Минусинский Тархун!",
                            List.of(
                                    new DialogueOption("👑 Забрать Имперский Тувинский Пир", "feast_full"),
                                    new DialogueOption("Благодарю, Шеф!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Шеф-Повар «Царского Пира»", "ЭПОХА VI • ТОЛЬКО ПО ПРИГЛАШЕНИЮ", 0xFFFF9800,
                            "В «Царский Пир» просто так не пускаем! Задобрите псов Империи у Посла (или погладьте пса Медвежьей лапой) — и получите королевский обед!",
                            List.of(
                                    new DialogueOption("Понял, иду к Послу!", "close")
                            )
                    );
                }
            }

            // ======================== ERA VII: SHANGHAI 2099 (3 RESISTANCE BLDGS + MEGA) ========================
            case "shanghai_commander" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Командир Штурма 2099", "ЭПОХА VII • УЛИЦА СОПРОТИВЛЕНИЯ", 0xFFE040FB,
                    "Над головой носятся летающие машины, а впереди — Мега-Здание кибер-псов! Помогите Хакеру, чтобы открылось Кибер-Кафе «Неон-Шай», берите плазму — и начинаем штурм!",
                    List.of(
                            new DialogueOption("⚡ Взять Плазменный Карабин «Шанхай-99»", "gear_era7"),
                            new DialogueOption("⚔ НАЧАТЬ ШТУРМ МЕГА-ЗДАНИЯ! (4 волны)", "start_battle"),
                            new DialogueOption("Сначала зайдём к Хакеру и в Кибер-Кафе", "close")
                    )
            );
            case "shanghai_hacker" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Кибер-Хакер «Сайбер-Кызыл»", "ЭПОХА VII • ВЗЛОМ И РИТУАЛ", 0xFF00E5FF,
                    "Йо! Помоги мне взломать терминал кибер-псов — за это я скину тебе крипто-купон в Кибер-Кафе «Неон-Шай», и мы запустим «Кибер-Шаманский Взлом Матрицы»!",
                    List.of(
                            new DialogueOption("⚡ Провести «Кибер-Шаманский Взлом Матрицы»!", "do_ritual"),
                            new DialogueOption("💻 Взломать терминал кибер-псов (Открыть «Неон-Шай»!)", "errand_era7"),
                            new DialogueOption("🎵 Врубить «Дискошейк» на полную!", "play_diskoshejk")
                    )
            );
            case "shanghai_barista" -> {
                if (CampaignManager.isCafeUnlocked(server, TuvaEra.SHANGHAI_2099)) {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Кибер-Бариста «Неон-Шай»", "ЭПОХА VII • КИБЕР-КАФЕ ОТКРЫТО!", 0xFF00E5FF,
                            "Крипто-купон от Хакера принят! Держи Неон-Буузы, горячий Сүттүг шай 2099, Хойтпак и Энергетик «Саянский»!",
                            List.of(
                                    new DialogueOption("⚡ Забрать Кибер-Сет (Буузы, Хойтпак, Саянский Энергетик)", "feast_cyber"),
                                    new DialogueOption("Спасибо, увидимся после штурма!", "close")
                            )
                    );
                } else {
                    ModNetworking.sendOpenDialogue(
                            player, dialogueId,
                            "Кибер-Бариста «Неон-Шай»", "ЭПОХА VII • НУЖЕН КУПОН ХАКЕРА", 0xFFFF9800,
                            "Кредитов нет? Помоги Хакеру «Сайбер-Кызыл» через дорогу взломать терминал — и я бесплатно налью энергетика и выдам горячих бууз!",
                            List.of(
                                    new DialogueOption("Иду к Хакеру!", "close")
                            )
                    );
                }
            }

            // ======================== ERA VIII: THUNDER RIFT MONASTERY ========================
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
                            new DialogueOption("🙏 Помолиться у Золотой Ступы (Выполнить поручение!)", "errand_era8"),
                            new DialogueOption("Мы готовы к финалу!", "close")
                    )
            );
            default -> {}
        }
    }

    public static void handleChoice(MinecraftServer server, ServerPlayerEntity player, String dialogueId, String actionId) {
        if ("close".equals(actionId)) return;
        TuvaEra curEra = TuvaEra.fromWorld(player.getServerWorld());

        switch (actionId) {
            case "start_battle" -> CampaignManager.startEraBattle(server, player);
            case "do_ritual" -> CampaignManager.performShamanicRitual(server, player);

            // CAFE FEASTS (Earned via Errands!)
            case "unlock_cafe_home" -> CampaignManager.unlockCafeForEra(server, player, TuvaEra.HOME,
                    "Передана весточка от Соседа-Табунщика");
            case "feast_basic" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                player.sendMessage(Text.literal("§6🥟 Получен деревенский тувинский обед: Буузы, Хуужуур, Чай и Хойтпак!"), false);
            }
            case "feast_steppe" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_BOORZAK, 4));
                player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                player.sendMessage(Text.literal("§6🍖 Получен кочевой пир: Согажа, Хуужуур, Боорзаки и Сүттүг шай!"), false);
            }
            case "feast_1914" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
                player.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                player.sendMessage(Text.literal("§e🥟 Получен обед из Чайной 1914: Буузы, Хуужуур, Чай и Квас!"), false);
            }
            case "feast_1941" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_BOORZAK, 4));
                player.giveItemStack(new ItemStack(ModItems.MINUSINSK_BAIKAL, 3));
                player.sendMessage(Text.literal("§a🍲 Получен горячий паёк Полевой Кухни ТНР!"), false);
            }
            case "feast_full" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 3));
                player.giveItemStack(new ItemStack(ModItems.TUVA_BOORZAK, 4));
                player.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 2));
                player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                player.sendMessage(Text.literal("§6🥟 Получен полный тувинский пир из 6 национальных блюд!"), false);
            }
            case "feast_cyber" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 4));
                player.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 2));
                player.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 4));
                player.sendMessage(Text.literal("§b⚡ Получен Кибер-Сет «Неон-Шай»: Неон-Буузы, Хойтпак и Саянский Энергетик!"), false);
            }

            // TUVAN NATIONAL ARMOR REWARDS!
            case "armor_boots" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_BOOTS, 1));
                player.sendMessage(Text.literal("§6👢 Получены Тувинские сапоги «Кадыг идик»!"), false);
            }
            case "armor_trousers" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_TROUSERS, 1));
                player.sendMessage(Text.literal("§6🛡 Получены Степные поножи «Чүвүр»!"), false);
            }
            case "armor_deel" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_DEEL, 1));
                player.sendMessage(Text.literal("§6👘 Получен Тувинский халат-броня «Дээл»!"), false);
            }
            case "armor_hat" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_HAT, 1));
                player.sendMessage(Text.literal("§6👒 Получена Тувинская шапка «Бөрт»!"), false);
            }
            case "armor_full" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_HAT, 1));
                player.giveItemStack(new ItemStack(ModItems.TUVA_DEEL, 1));
                player.giveItemStack(new ItemStack(ModItems.TUVA_TROUSERS, 1));
                player.giveItemStack(new ItemStack(ModItems.TUVA_BOOTS, 1));
                player.sendMessage(Text.literal("§6👘 Выдан полный комплект Тувинской Национальной Брони!"), false);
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
                player.giveItemStack(new ItemStack(ModItems.MINUSINSK_LEMONADE, 3));
                player.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 3));
                player.giveItemStack(new ItemStack(ModItems.MINUSINSK_TARKHUN, 3));
                player.giveItemStack(new ItemStack(ModItems.MINUSINSK_BAIKAL, 3));
                player.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 3));
                player.sendMessage(Text.literal("§b🥤 Продавец выдал полный ящик свежих напитков из Минусинска!"), false);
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
                player.sendMessage(Text.literal("§6🍎 Страж обители выдал золотые яблоки, буузы и тувинский чай для финала!"), false);
            }

            // ERRANDS THAT UNLOCK CAFES & COMPLETE SIDE QUEST SLOT 2!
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
                player.sendMessage(Text.literal("§e🐾 Пёс радостно замахал хвостом! Кафе «Тос-Карак» и Ларёк «Минусинск» теперь открыты для вас!"), false);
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
                CampaignManager.unlockCafeForEra(server, player, TuvaEra.SHANGHAI_2099, "Взломан терминал Мега-Здания");
                CampaignManager.completeSideQuestSlot(server, player, TuvaEra.SHANGHAI_2099, 2, "Взломал терминал безопасности Мега-Здания");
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

package com.tuvachronicles.dialogue;

import com.tuvachronicles.campaign.CampaignManager;
import com.tuvachronicles.campaign.DogJokes;
import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.network.ModNetworking;
import com.tuvachronicles.network.ModNetworking.DialogueOption;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.List;

/**
 * RPG Branching Dialogue Engine for all 8 Eras + Friendly Tuva Dogs!
 */
public class DialogueManager {

    public static void openDialogue(ServerPlayerEntity player, String dialogueId) {
        switch (dialogueId) {
            case "home_keeper" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Дедушка-Хранитель Времени", "ДОМ • НАЧАЛО ПУТИ", 0xFFFFCA28,
                    "Ааа, проснулись, герои! В сундуке тикают древние Часы Времени Тывы, а рядом лежит плеер «Кызыл-Бит» с песнями Ишкин Оглу и Медвежья лапа, чтобы гладить собак. Готовы к прыжку через восемь эпох?",
                    List.of(
                            new DialogueOption("🎵 Дай плеер и Медвежью лапу!", "give_starter_toys"),
                            new DialogueOption("⏳ Расскажи, что нас ждёт дальше", "home_lore"),
                            new DialogueOption("Понял, открываем сундук!", "close")
                    )
            );
            case "scythian_elder" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Скифский Старейшина Аржаана", "ЭПОХА I • КУРГАН АРЖААН", 0xFFFF9800,
                    "Приветствую путников из будущего! На наш золотой курган Аржаан идут волны кочевников. Возьмите благословение степи — и не забудьте проверить тайники с Золотом Аржаана!",
                    List.of(
                            new DialogueOption("🐾 Дай шаманскую Медвежью лапу", "give_bear_paw"),
                            new DialogueOption("🔥 Проведи обряд силы для команды", "bless_team"),
                            new DialogueOption("Мы защитим курган!", "close")
                    )
            );
            case "tuva_shaman" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Великий Шаман Тывы", "ЭПОХА II • ШАМАНИЗМ И ХӨӨМЕЙ", 0xFFAB47BC,
                    "Слышишь ветер степи? Я — хранитель духов предков. Возьми мой Шаманский Бубен (Дүңгүр), Амулет Горлового Пения (Хөөмей) и Медвежью лапу! Ударь в бубен рядом с костром Оваа, чтобы призвать силу ритуала!",
                    List.of(
                            new DialogueOption("🥁 Получить полный набор Шамана (Бубен + Хөөмей + Лапа)", "give_shaman_kit"),
                            new DialogueOption("🔥 Начать Великий Шаманский Ритуал прямо сейчас!", "do_ritual"),
                            new DialogueOption("Спасибо, Шаман!", "close")
                    )
            );
            case "guide_1914" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Проводник Обоза 1914", "ЭПОХА III • БЕЛОЦАРСК", 0xFF8D6E63,
                    "Эй, ребята! Мы везём важные депеши в новый Белоцарск, а в тайге засела банда! Берите револьверы, держитесь у повозки и соберите три запечатанные депеши!",
                    List.of(
                            new DialogueOption("🔫 Выдай Револьвер 1914 и Квас", "give_1914_pack"),
                            new DialogueOption("🩺 Подлечи всю команду", "heal_team"),
                            new DialogueOption("Прикроем обоз!", "close")
                    )
            );
            case "commissar_1941" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Комиссар ТНР (1941)", "ЭПОХА IV • ФРОНТ ТНР", 0xFF66BB6A,
                    "Товарищи из будущего! Тувинская Народная Республика первой встала на защиту фронта. Осторожно — работает вражеский миномёт! Держите винтовки Мосина и ищите фронтовые ящики в окопах!",
                    List.of(
                            new DialogueOption("🎯 Выдай Винтовку Мосина и Байкал", "give_1941_pack"),
                            new DialogueOption("🔥 Поднять боевой дух команды (Сила + Защита)", "bless_team"),
                            new DialogueOption("Так точно, держим оборону!", "close")
                    )
            );
            case "minusinsk_vendor" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Продавец Ларька «Минусинск»", "ЭПОХА V • КЫЗЫЛ (НАШЕ ВРЕМЯ)", 0xFF29B6F6,
                    "Добро пожаловать на площадь «Центр Азии»! Самые свежие напитки прямиком из Минусинска — Лимонад, Квас, Тархун, Байкал и Энергетик «Саянский»! Для спасителей истории сегодня всё бесплатно!",
                    List.of(
                            new DialogueOption("🥤 Забрать полный ящик напитков из Минусинска!", "give_drinks"),
                            new DialogueOption("🌯 Есть шаурма для разумных псов?", "give_shawarma"),
                            new DialogueOption("Спасибо, брат!", "close")
                    )
            );
            case "tuva_dog_leader" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Мудрый Пёс Центра Азии", "РАЗУМНЫЕ ПСЫ ТЫВЫ", 0xFFFFD54F,
                    "Гав... то есть, здравствуйте! Да, в Тыве разумных собак много — мы уже и экономику просчитали, и дискошейк танцуем. Если погладишь меня Медвежьей лапой — вообще станешь лучшим другом стаи!",
                    List.of(
                            new DialogueOption("😂 Расскажи свежий прикол про псов Тывы", "tell_dog_joke"),
                            new DialogueOption("🐾 Погладить пса и получить благословение", "pet_dialogue_dog"),
                            new DialogueOption("Скоро увидимся, дружище!", "close")
                    )
            );
            case "dog_empire_envoy" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Посол Псовой Сверхдержавы", "ЭПОХА VI • ВЕЛИКАЯ ИМПЕРИЯ ТЫВЫ", 0xFFFFB300,
                    "Приветствую в Столице Мира — Великом Кызыле! Разумные псы захватили планету, ООН переехала к Енисею, а из фонтанов течёт Минусинский Лимонад. Вы точно хотите свергнуть Императора Алабая?",
                    List.of(
                            new DialogueOption("⚔️ Да! Время должно идти правильно!", "bless_team"),
                            new DialogueOption("🐾 А можно просто погладить всех псов Медвежьей лапой?", "give_bear_paw"),
                            new DialogueOption("Посмотрим, кто кого!", "close")
                    )
            );
            case "shanghai_hacker" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Кибер-Хакер «Сайбер-Кызыл»", "ЭПОХА VII • ШАНХАЙ — 2099", 0xFFE040FB,
                    "Тише! Внутри этого мега-здания — армия кибернетических двуногих собак под управлением «Рекса-9000». Как только переступите порог, их визоры вспыхнут красным. Возьмите энергетик и плазму — а ещё их можно на пару секунд сбить с толку Медвежьей лапой!",
                    List.of(
                            new DialogueOption("⚡ Дай Энергетик «Саянский» и Плазму!", "give_cyber_pack"),
                            new DialogueOption("🎵 Вруби «Дискошейк» на полную для битвы!", "play_diskoshejk"),
                            new DialogueOption("Входим в мега-здание!", "close")
                    )
            );
            case "supreme_lama" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Верховный Лама Тывы", "ЭПОХА VIII • РАЗЛОМ ГРОМА (ФИНАЛ)", 0xFFFF5252,
                    "Небеса раскололись! Мега-Огромная Собака-Уничтожитель сокрушает саму землю, но вы не одни! Прочитай со мной мантру — и ВСЕ БУДДИЙСКИЕ БОГИ (Золотой Будда, Белая Тара, Гневный Махакала и Авалокитешвара) спустятся прямо с небес на битву с ней!",
                    List.of(
                            new DialogueOption("☸ ПРИЗВАТЬ БУДДИЙСКИХ БОГОВ С НЕБЕС!", "summon_deities"),
                            new DialogueOption("🔥 Провести финальный ритуал + исцеление команды!", "do_ritual"),
                            new DialogueOption("Мы победим Разлом Грома!", "close")
                    )
            );
            default -> {}
        }
    }

    public static void handleChoice(MinecraftServer server, ServerPlayerEntity player, String dialogueId, String actionId) {
        if ("close".equals(actionId)) return;

        switch (actionId) {
            case "home_lore" -> ModNetworking.sendOpenDialogue(
                    player, dialogueId,
                    "Дедушка-Хранитель Времени", "СЕКРЕТ ХРОНИК", 0xFFFFCA28,
                    "Вы пройдёте Скифов, Орду, 1914 год, Фронт 1941, современный Кызыл, Империю Разумных Псов, Шанхай-2099 и финальную битву Буддийских Богов против Собаки-Уничтожителя! Нажимай ПКМ на Часы в сундуке, когда команда готова!",
                    List.of(
                            new DialogueOption("🎵 Дай плеер и Медвежью лапу!", "give_starter_toys"),
                            new DialogueOption("Погнали в приключение!", "close")
                    )
            );
            case "give_starter_toys" -> {
                player.giveItemStack(new ItemStack(ModItems.TUVA_MUSIC_PLAYER, 1));
                player.giveItemStack(new ItemStack(ModItems.BEAR_PAW, 1));
                player.sendMessage(Text.literal("§a✔ Получен Тувинский Плеер «Кызыл-Бит» и Медвежья лапа!"), false);
            }
            case "give_bear_paw" -> {
                player.giveItemStack(new ItemStack(ModItems.BEAR_PAW, 1));
                player.sendMessage(Text.literal("§6🐾 Вы получили шаманскую Медвежью лапу! Нажимайте ПКМ по собакам, чтобы гладить их!"), false);
            }
            case "give_shaman_kit" -> {
                player.giveItemStack(new ItemStack(ModItems.SHAMAN_DRUM, 1));
                player.giveItemStack(new ItemStack(ModItems.KHOOMEI_TALISMAN, 1));
                player.giveItemStack(new ItemStack(ModItems.BEAR_PAW, 1));
                player.sendMessage(Text.literal("§d🥁 Великий Шаман вручил вам: Шаманский Бубен, Амулет Хөөмей и Медвежью Лапу!"), false);
            }
            case "do_ritual" -> CampaignManager.performShamanicRitual(server, player);
            case "give_1914_pack" -> {
                player.giveItemStack(new ItemStack(ModItems.REVOLVER_1914, 1));
                player.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 3));
                player.sendMessage(Text.literal("§e🔫 Получен Револьвер 1914 и 3 бутылки Минусинского Кваса!"), false);
            }
            case "give_1941_pack" -> {
                player.giveItemStack(new ItemStack(ModItems.MOSIN_RIFLE, 1));
                player.giveItemStack(new ItemStack(ModItems.MINUSINSK_BAIKAL, 3));
                player.sendMessage(Text.literal("§a🎯 Получена Винтовка Мосина и 3 бутылки Минусинского Байкала!"), false);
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
                player.sendMessage(Text.literal("§e🌯 Держи горячую Кызыльскую шаурму для доп. квеста!"), false);
            }
            case "give_cyber_pack" -> {
                player.giveItemStack(new ItemStack(ModItems.SHANGHAI_PLASMA_CARBINE, 1));
                player.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 4));
                player.sendMessage(Text.literal("§d⚡ Хакер выдал Плазменный Карабин и 4 банки Энергетика «Саянский»!"), false);
            }
            case "play_diskoshejk" -> CampaignManager.playBattleTrack(server, player.getServerWorld(),
                    com.tuvachronicles.sound.ModSounds.MUSIC_DISKA_SHAKE, "Ишкин Оглу — Дискошейк!");
            case "tell_dog_joke" -> {
                server.getPlayerManager().broadcast(Text.literal(DogJokes.randomTuvaJoke()), false);
                openDialogue(player, "tuva_dog_leader");
            }
            case "pet_dialogue_dog" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 300, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 300, 1));
                player.sendMessage(Text.literal("§e🐾 Пёс радостно замахал хвостом и дал тебе Регенерацию II + Скорость II!"), false);
            }
            case "heal_team" -> {
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                    p.setHealth(p.getMaxHealth());
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 1));
                }
                server.getPlayerManager().broadcast(Text.literal("§a🩺 Вся команда полностью исцелена!"), true);
            }
            case "bless_team" -> {
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 400, 1));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 400, 0));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 400, 1));
                }
                server.getPlayerManager().broadcast(Text.literal("§6✦ Вся команда получила благословение! (Сила II, Защита, Поглощение)"), true);
            }
            case "summon_deities" -> CampaignManager.summonBuddhistDeitiesFromHeaven(server, player.getServerWorld());
        }
        player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.MASTER, 0.8f, 1.0f);
    }
}

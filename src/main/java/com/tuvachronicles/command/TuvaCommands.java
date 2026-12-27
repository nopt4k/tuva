package com.tuvachronicles.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.tuvachronicles.campaign.CampaignManager;
import com.tuvachronicles.campaign.CampaignState;
import com.tuvachronicles.campaign.DogJokes;
import com.tuvachronicles.dialogue.DialogueManager;
import com.tuvachronicles.entity.ModEntities;
import com.tuvachronicles.item.ModItems;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class TuvaCommands {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("tuva")
                .then(CommandManager.literal("start").executes(ctx -> {
                    CampaignManager.setupStarterHouse(ctx.getSource().getServer(), ctx.getSource().getPlayerOrThrow());
                    return 1;
                }))
                .then(CommandManager.literal("era")
                        .then(CommandManager.argument("number", IntegerArgumentType.integer(1, 21)).executes(ctx -> {
                            int num = IntegerArgumentType.getInteger(ctx, "number");
                            CampaignManager.jumpAllPlayersToEra(ctx.getSource().getServer(), TuvaEra.byIndex(num));
                            return 1;
                        })))
                .then(CommandManager.literal("gear")
                        .then(CommandManager.argument("era", IntegerArgumentType.integer(1, 21)).executes(ctx -> {
                            DialogueManager.giveEraGear(ctx.getSource().getPlayerOrThrow(), TuvaEra.byIndex(IntegerArgumentType.getInteger(ctx, "era")));
                            return 1;
                        })))
                .then(CommandManager.literal("aksha").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    p.giveItemStack(new ItemStack(ModItems.TUVA_AKSHA, 30));
                    p.sendMessage(Text.literal("§6💰 Выдано 30 Тувинских Акша!"), false);
                    return 1;
                }))
                .then(CommandManager.literal("beer").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    p.giveItemStack(new ItemStack(ModItems.TUVA_BEER, 4));
                    p.giveItemStack(new ItemStack(ModItems.DARK_BEER, 4));
                    p.sendMessage(Text.literal("§6🍺 Выдан Степной и Крепкий Тёмный Пивасик!"), false);
                    return 1;
                }))
                .then(CommandManager.literal("mammoth").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    var m = ModEntities.WAR_MAMMOTH.create(p.getServerWorld());
                    if (m != null) { m.refreshPositionAndAngles(p.getX() + 4, p.getY(), p.getZ() + 4, 0, 0); p.getServerWorld().spawnEntity(m); }
                    return 1;
                }))
                .then(CommandManager.literal("tank").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    var t = ModEntities.WAR_TANK.create(p.getServerWorld());
                    if (t != null) { t.refreshPositionAndAngles(p.getX() + 5, p.getY(), p.getZ() + 5, 0, 0); p.getServerWorld().spawnEntity(t); }
                    return 1;
                }))
                .then(CommandManager.literal("robodog").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    var r = ModEntities.COMBAT_ROBO_DOG.create(p.getServerWorld());
                    if (r != null) { r.refreshPositionAndAngles(p.getX() + 4, p.getY(), p.getZ() + 4, 0, 0); p.getServerWorld().spawnEntity(r); }
                    return 1;
                }))
                .then(CommandManager.literal("backpack").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    p.giveItemStack(new ItemStack(ModItems.TUVA_BACKPACK, 1));
                    p.sendMessage(Text.literal("§6🎒 Выдан Тувинский Кочевой Рюкзак (27 слотов)!"), false);
                    return 1;
                }))
                .then(CommandManager.literal("relics").executes(ctx -> {
                    int cnt = CampaignManager.countCollectedRelics(ctx.getSource().getServer());
                    String miss = CampaignManager.getMissingRelicErasText(ctx.getSource().getServer());
                    ctx.getSource().sendFeedback(() -> Text.literal("§6✦ Собрано Реликвий для призыва Богов: §e" + cnt + "/20"
                            + (cnt < 20 ? " §7(Не хватает: " + miss + ")" : " §a(ВСЕ СОБРАНЫ!)")), false);
                    return 1;
                }))
                .then(CommandManager.literal("home").executes(ctx -> { CampaignManager.returnHomeFinale(ctx.getSource().getServer()); return 1; }))
                .then(CommandManager.literal("status").executes(ctx -> {
                    CampaignState s = CampaignState.get(ctx.getSource().getServer());
                    TuvaEra e = TuvaEra.byIndex(s.currentEraIndex);
                    ctx.getSource().sendFeedback(() -> Text.literal(
                            "§6[" + e.title + "] §fВолна: " + s.currentWave + "/" + e.totalWaves
                                    + " • Доп. квесты: " + s.sideQuestProgress[e.index] + "/5"
                                    + " • Реликвии: " + CampaignManager.countCollectedRelics(ctx.getSource().getServer()) + "/20"
                                    + " • Завершена: " + (s.eraCompleted ? "§aДА" : "§cНЕТ")
                    ), false);
                    return 1;
                }))
                .then(CommandManager.literal("armor").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    p.giveItemStack(new ItemStack(ModItems.TUVA_HAT)); p.giveItemStack(new ItemStack(ModItems.TUVA_DEEL));
                    p.giveItemStack(new ItemStack(ModItems.TUVA_TROUSERS)); p.giveItemStack(new ItemStack(ModItems.TUVA_BOOTS));
                    return 1;
                }))
                .then(CommandManager.literal("food").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    p.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 4)); p.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 4));
                    p.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 4)); p.giveItemStack(new ItemStack(ModItems.TUVA_BOORZAK, 6));
                    p.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 3)); p.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 3));
                    return 1;
                }))
                .then(CommandManager.literal("drinks").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    p.giveItemStack(new ItemStack(ModItems.MINUSINSK_LEMONADE, 2)); p.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 2));
                    p.giveItemStack(new ItemStack(ModItems.MINUSINSK_TARKHUN, 2)); p.giveItemStack(new ItemStack(ModItems.MINUSINSK_BAIKAL, 2));
                    p.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 2));
                    return 1;
                }))
                .then(CommandManager.literal("player").executes(ctx -> { ctx.getSource().getPlayerOrThrow().giveItemStack(new ItemStack(ModItems.TUVA_MUSIC_PLAYER)); return 1; }))
                .then(CommandManager.literal("shaman").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    p.giveItemStack(new ItemStack(ModItems.BEAR_PAW)); p.giveItemStack(new ItemStack(ModItems.SHAMAN_DRUM)); p.giveItemStack(new ItemStack(ModItems.KHOOMEI_TALISMAN));
                    return 1;
                }))
                .then(CommandManager.literal("ritual").executes(ctx -> { CampaignManager.performShamanicRitual(ctx.getSource().getServer(), ctx.getSource().getPlayerOrThrow()); return 1; }))
                .then(CommandManager.literal("deities").executes(ctx -> { CampaignManager.summonBuddhistDeitiesFromHeaven(ctx.getSource().getServer(), ctx.getSource().getPlayerOrThrow().getServerWorld()); return 1; }))
                .then(CommandManager.literal("dogjoke").executes(ctx -> { ctx.getSource().getServer().getPlayerManager().broadcast(Text.literal(DogJokes.randomTuvaJoke()), false); return 1; }))
                .then(CommandManager.literal("reset").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    CampaignState.get(ctx.getSource().getServer()).resetAll(p.getBlockPos());
                    CampaignManager.setupStarterHouse(ctx.getSource().getServer(), p);
                    return 1;
                }))
        );
    }
}

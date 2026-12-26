package com.tuvachronicles.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.tuvachronicles.campaign.CampaignManager;
import com.tuvachronicles.campaign.CampaignState;
import com.tuvachronicles.campaign.DogJokes;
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
                .then(CommandManager.literal("start")
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            CampaignManager.setupStarterHouse(ctx.getSource().getServer(), p);
                            return 1;
                        }))
                .then(CommandManager.literal("era")
                        .then(CommandManager.argument("number", IntegerArgumentType.integer(1, 8))
                                .executes(ctx -> {
                                    int num = IntegerArgumentType.getInteger(ctx, "number");
                                    CampaignManager.jumpAllPlayersToEra(ctx.getSource().getServer(), TuvaEra.byIndex(num));
                                    return 1;
                                })))
                .then(CommandManager.literal("home")
                        .executes(ctx -> {
                            CampaignManager.returnHomeFinale(ctx.getSource().getServer());
                            return 1;
                        }))
                .then(CommandManager.literal("status")
                        .executes(ctx -> {
                            CampaignState s = CampaignState.get(ctx.getSource().getServer());
                            TuvaEra e = TuvaEra.byIndex(s.currentEraIndex);
                            ctx.getSource().sendFeedback(() -> Text.literal(
                                    "§6[" + e.title + "] §fВолна: " + s.currentWave + "/" + e.totalWaves
                                            + " • Доп. квест: " + s.sideQuestProgress[e.index] + "/3"
                                            + " • Завершена: " + (s.eraCompleted ? "§aДА" : "§cНЕТ")
                            ), false);
                            return 1;
                        }))
                .then(CommandManager.literal("armor")
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            p.giveItemStack(new ItemStack(ModItems.TUVA_HAT, 1));
                            p.giveItemStack(new ItemStack(ModItems.TUVA_DEEL, 1));
                            p.giveItemStack(new ItemStack(ModItems.TUVA_TROUSERS, 1));
                            p.giveItemStack(new ItemStack(ModItems.TUVA_BOOTS, 1));
                            p.sendMessage(Text.literal("§6👘 Выдана полная Тувинская Национальная Броня («Бөрт», «Дээл», «Чүвүр», «Кадыг идик»)!"), false);
                            return 1;
                        }))
                .then(CommandManager.literal("food")
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            p.giveItemStack(new ItemStack(ModItems.TUVA_BUUZA, 4));
                            p.giveItemStack(new ItemStack(ModItems.TUVA_KHUSHUUR, 4));
                            p.giveItemStack(new ItemStack(ModItems.TUVA_SOGAJA, 4));
                            p.giveItemStack(new ItemStack(ModItems.TUVA_BOORZAK, 6));
                            p.giveItemStack(new ItemStack(ModItems.TUVA_TEA, 3));
                            p.giveItemStack(new ItemStack(ModItems.TUVA_KHOITPAK, 3));
                            p.sendMessage(Text.literal("§6🥟 Выдан полный стол тувинской кухни!"), false);
                            return 1;
                        }))
                .then(CommandManager.literal("drinks")
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            p.giveItemStack(new ItemStack(ModItems.MINUSINSK_LEMONADE, 2));
                            p.giveItemStack(new ItemStack(ModItems.MINUSINSK_KVASS, 2));
                            p.giveItemStack(new ItemStack(ModItems.MINUSINSK_TARKHUN, 2));
                            p.giveItemStack(new ItemStack(ModItems.MINUSINSK_BAIKAL, 2));
                            p.giveItemStack(new ItemStack(ModItems.SAYANSKY_ENERGY, 2));
                            p.sendMessage(Text.literal("§a🥤 Выдан полный дегустационный набор напитков из Минусинска!"), false);
                            return 1;
                        }))
                .then(CommandManager.literal("player")
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            p.giveItemStack(new ItemStack(ModItems.TUVA_MUSIC_PLAYER, 1));
                            p.sendMessage(Text.literal("§d🎵 Выдан Тувинский Плеер «Кызыл-Бит»! (ПКМ — треки, Shift+ПКМ — стоп)"), false);
                            return 1;
                        }))
                .then(CommandManager.literal("shaman")
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            p.giveItemStack(new ItemStack(ModItems.BEAR_PAW, 1));
                            p.giveItemStack(new ItemStack(ModItems.SHAMAN_DRUM, 1));
                            p.giveItemStack(new ItemStack(ModItems.KHOOMEI_TALISMAN, 1));
                            p.sendMessage(Text.literal("§d🥁 Выдан набор Шамана: Медвежья лапа, Бубен Дүңгүр и Амулет Хөөмей!"), false);
                            return 1;
                        }))
                .then(CommandManager.literal("ritual")
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            CampaignManager.performShamanicRitual(ctx.getSource().getServer(), p);
                            return 1;
                        }))
                .then(CommandManager.literal("deities")
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            CampaignManager.summonBuddhistDeitiesFromHeaven(ctx.getSource().getServer(), p.getServerWorld());
                            return 1;
                        }))
                .then(CommandManager.literal("dogjoke")
                        .executes(ctx -> {
                            ctx.getSource().getServer().getPlayerManager().broadcast(
                                    Text.literal(DogJokes.randomTuvaJoke()), false);
                            return 1;
                        }))
                .then(CommandManager.literal("reset")
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            CampaignState s = CampaignState.get(ctx.getSource().getServer());
                            s.resetAll(p.getBlockPos());
                            CampaignManager.setupStarterHouse(ctx.getSource().getServer(), p);
                            ctx.getSource().sendFeedback(() -> Text.literal("§eКампания «Хроники Времени Тывы» сброшена!"), true);
                            return 1;
                        }))
        );
    }
}

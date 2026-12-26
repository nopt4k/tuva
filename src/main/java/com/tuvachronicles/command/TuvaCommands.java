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

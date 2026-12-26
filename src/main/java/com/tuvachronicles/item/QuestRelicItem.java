package com.tuvachronicles.item;

import com.tuvachronicles.campaign.CampaignManager;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class QuestRelicItem extends Item {
    private final TuvaEra era;
    private final String hint;

    public QuestRelicItem(Settings settings, TuvaEra era, String hint) {
        super(settings);
        this.era = era;
        this.hint = hint;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity sp) {
            if (CampaignManager.submitSideQuestRelic(sp.getServer(), sp, era)) {
                if (!sp.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
                return TypedActionResult.success(stack, false);
            }
        }
        return TypedActionResult.pass(stack);
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return true;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("Предмет доп. квеста (" + era.title + ")").formatted(Formatting.AQUA));
        tooltip.add(Text.literal("ПКМ — зачесть в общий квест команды и получить награду!").formatted(Formatting.GREEN));
        tooltip.add(Text.literal(hint).formatted(Formatting.GRAY));
    }
}

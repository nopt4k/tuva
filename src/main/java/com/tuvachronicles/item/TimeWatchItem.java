package com.tuvachronicles.item;

import com.tuvachronicles.campaign.CampaignManager;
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

public class TimeWatchItem extends Item {
    public TimeWatchItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
            user.getItemCooldownManager().set(this, 40);
            CampaignManager.onTimeWatchActivated(serverPlayer.getServer(), serverPlayer);
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return true;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("Старинные часы, найденные в сундуке дома.").formatted(Formatting.GOLD));
        tooltip.add(Text.literal("ПКМ — перенести всю команду (3 игрока) в следующую эпоху!").formatted(Formatting.AQUA));
        tooltip.add(Text.literal("Если задание эпохи не завершено — покажет прогресс.").formatted(Formatting.GRAY));
    }
}

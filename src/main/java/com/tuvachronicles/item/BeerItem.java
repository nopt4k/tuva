package com.tuvachronicles.item;

import com.tuvachronicles.campaign.DrunkSystem;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BeerItem extends Item {
    private final int strengthAmount;
    private final boolean darkStrong;

    public BeerItem(Settings settings, int strengthAmount, boolean darkStrong) {
        super(settings);
        this.strengthAmount = strengthAmount;
        this.darkStrong = darkStrong;
    }

    @Override public int getMaxUseTime(ItemStack stack) { return 24; }
    @Override public UseAction getUseAction(ItemStack stack) { return UseAction.DRINK; }
    @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        return ItemUsage.consumeHeldItem(world, user, hand);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient && user instanceof ServerPlayerEntity sp) {
            DrunkSystem.addDrunk(sp, strengthAmount, darkStrong);
        }
        if (user instanceof PlayerEntity player && !player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        return stack;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal(darkStrong ? "Крепкий тёмный пивасик (+45% опьянения)" : "Пенный степной пивасик (+28% опьянения)").formatted(Formatting.GOLD));
        tooltip.add(Text.literal("Даёт Силу до III, но качает камеру и вызывает опьянение!").formatted(Formatting.YELLOW));
        tooltip.add(Text.literal("Протрезветь можно Тувинским чаем, Хойтпаком или Байкалом.").formatted(Formatting.GRAY));
    }
}

package com.tuvachronicles.item;

import com.tuvachronicles.campaign.DrunkSystem;
import net.minecraft.server.network.ServerPlayerEntity;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MinusinskDrinkItem extends Item {
    private final float healAmount;
    private final StatusEffect effect1;
    private final int dur1;
    private final int amp1;
    private final StatusEffect effect2;
    private final int dur2;
    private final int amp2;
    private final boolean clearBadEffects;
    private final String flavorLine;
    private final String drinkToast;

    public MinusinskDrinkItem(Settings settings, float healAmount,
                              StatusEffect effect1, int dur1, int amp1,
                              @Nullable StatusEffect effect2, int dur2, int amp2,
                              boolean clearBadEffects, String flavorLine, String drinkToast) {
        super(settings);
        this.healAmount = healAmount;
        this.effect1 = effect1;
        this.dur1 = dur1;
        this.amp1 = amp1;
        this.effect2 = effect2;
        this.dur2 = dur2;
        this.amp2 = amp2;
        this.clearBadEffects = clearBadEffects;
        this.flavorLine = flavorLine;
        this.drinkToast = drinkToast;
    }

    @Override
    public int getMaxUseTime(ItemStack stack) {
        return 22;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.DRINK;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        return ItemUsage.consumeHeldItem(world, user, hand);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient) {
            if (user instanceof ServerPlayerEntity spDrunk) DrunkSystem.soberUp(spDrunk, 45, "Напиток из Минусинска");
            if (clearBadEffects) {
                user.clearStatusEffects();
            }
            user.heal(healAmount);
            if (effect1 != null) {
                user.addStatusEffect(new StatusEffectInstance(effect1, dur1, amp1));
            }
            if (effect2 != null) {
                user.addStatusEffect(new StatusEffectInstance(effect2, dur2, amp2));
            }
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.PLAYERS, 0.7f, 1.15f);
            if (user instanceof PlayerEntity p) {
                p.getHungerManager().add(4, 0.6f);
                p.sendMessage(Text.literal("🥤 " + drinkToast).formatted(Formatting.GREEN), true);
            }
        }
        if (user instanceof PlayerEntity player && !player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        return stack;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("Легендарный напиток из Минусинска").formatted(Formatting.YELLOW));
        tooltip.add(Text.literal(flavorLine).formatted(Formatting.AQUA));
    }
}

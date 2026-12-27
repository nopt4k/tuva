package com.tuvachronicles.item;

import com.tuvachronicles.campaign.DrunkSystem;
import net.minecraft.server.network.ServerPlayerEntity;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TuvaKhoitpakItem extends Item {
    public TuvaKhoitpakItem(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient && user instanceof PlayerEntity p) {
            p.removeStatusEffect(StatusEffects.SLOWNESS);
            p.removeStatusEffect(StatusEffects.WEAKNESS);
            p.removeStatusEffect(StatusEffects.POISON);
            p.heal(4.0f);
            p.getHungerManager().add(5, 0.8f);
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 320, 0));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 0));
            p.sendMessage(Text.literal("§b🥛 Освежающий тувинский Хойтпак придал бодрости и снял усталость!"), true);
            if (!p.getAbilities().creativeMode) {
                stack.decrement(1);
            }
        }
        return stack;
    }

    @Override
    public int getMaxUseTime(ItemStack stack) { return 24; }

    @Override
    public UseAction getUseAction(ItemStack stack) { return UseAction.DRINK; }

    @Override
    public SoundEvent getDrinkSound() { return SoundEvents.ENTITY_GENERIC_DRINK; }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        return ItemUsage.consumeHeldItem(world, user, hand);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("Традиционный кисломолочный напиток Тывы").formatted(Formatting.AQUA));
        tooltip.add(Text.literal("Снимает замедление/слабость + даёт Скорость I и Регенерацию").formatted(Formatting.GREEN));
    }
}

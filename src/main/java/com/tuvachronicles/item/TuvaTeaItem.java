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

public class TuvaTeaItem extends Item {
    public TuvaTeaItem(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient && user instanceof PlayerEntity p) {
            p.heal(6.0f);
            p.getHungerManager().add(6, 0.8f);
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 180, 0));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 240, 0));
            p.sendMessage(Text.literal("§6🍵 Горячий тувинский чай «Сүттүг шай» согрел и восстановил силы!"), true);
            if (!p.getAbilities().creativeMode) {
                stack.decrement(1);
            }
        }
        return stack;
    }

    @Override
    public int getMaxUseTime(ItemStack stack) { return 26; }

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
        tooltip.add(Text.literal("Традиционный тувинский молочный чай с солью").formatted(Formatting.GOLD));
        tooltip.add(Text.literal("Восстанавливает здоровье, голод и даёт Защиту I").formatted(Formatting.GREEN));
    }
}

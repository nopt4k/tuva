package com.tuvachronicles.item;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Fixed Scythian & Hunnu Composite Bow:
 * - Overrides use() so it ALWAYS draws even with 0 arrows in inventory!
 * - Smooth, responsive fast draw + high-velocity accurate arrows!
 */
public class ScythianBowItem extends BowItem {
    public ScythianBowItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        user.setCurrentHand(hand);
        return TypedActionResult.consume(stack);
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof PlayerEntity player)) return;
        boolean infinite = player.getAbilities().creativeMode
                || EnchantmentHelper.getLevel(Enchantments.INFINITY, stack) > 0;
        ItemStack arrowStack = player.getProjectileType(stack);
        if (arrowStack.isEmpty()) {
            arrowStack = new ItemStack(Items.ARROW);
            infinite = true;
        }
        int used = this.getMaxUseTime(stack) - remainingUseTicks;
        float pull = Math.min(1.0f, getPullProgress((int) (used * 1.45f)));
        if (pull < 0.08f) pull = 0.25f; // Even quick taps fire a clean fast steppe shot!

        if (!world.isClient) {
            ArrowItem arrowItem = (ArrowItem) (arrowStack.getItem() instanceof ArrowItem ? arrowStack.getItem() : Items.ARROW);
            PersistentProjectileEntity arrow = arrowItem.createArrow(world, arrowStack, player);
            arrow.setVelocity(player, player.getPitch(), player.getYaw(), 0.0f, Math.max(1.2f, pull * 3.7f), 0.35f);
            arrow.setDamage(arrow.getDamage() + 4.0);
            if (pull >= 0.85f) arrow.setCritical(true);
            arrow.pickupType = PersistentProjectileEntity.PickupPermission.CREATIVE_ONLY;
            world.spawnEntity(arrow);
            stack.damage(1, player, p -> p.sendToolBreakStatus(player.getActiveHand()));
        }
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0f, 1.15f);
        if (!infinite) arrowStack.decrement(1);
        player.incrementStat(Stats.USED.getOrCreateStat(this));
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("Легендарный составной степной лук").formatted(Formatting.GOLD));
        tooltip.add(Text.literal("Стреляет даже без стрел • Быстрое натяжение • Точный выстрел").formatted(Formatting.YELLOW));
    }
}

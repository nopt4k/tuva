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
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ScythianBowItem extends BowItem {
    public ScythianBowItem(Settings settings) {
        super(settings);
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof PlayerEntity player)) return;
        boolean infinite = player.getAbilities().creativeMode
                || EnchantmentHelper.getLevel(Enchantments.INFINITY, stack) > 0;
        ItemStack arrowStack = player.getProjectileType(stack);
        if (arrowStack.isEmpty()) {
            // Built-in steppe quiver: always fires arrows even without ammo so co-op flow never stalls!
            arrowStack = new ItemStack(Items.ARROW);
            infinite = true;
        }
        int used = this.getMaxUseTime(stack) - remainingUseTicks;
        // 1.4x faster draw than vanilla bow
        float pull = Math.min(1.0f, getPullProgress((int) (used * 1.4f)));
        if (pull < 0.1f) return;

        if (!world.isClient) {
            ArrowItem arrowItem = (ArrowItem) (arrowStack.getItem() instanceof ArrowItem ? arrowStack.getItem() : Items.ARROW);
            PersistentProjectileEntity arrow = arrowItem.createArrow(world, arrowStack, player);
            arrow.setVelocity(player, player.getPitch(), player.getYaw(), 0.0f, pull * 3.6f, 0.5f);
            arrow.setDamage(arrow.getDamage() + 3.5);
            if (pull >= 0.95f) arrow.setCritical(true);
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
        tooltip.add(Text.literal("Легендарный составной лук из кургана Аржаан").formatted(Formatting.GOLD));
        tooltip.add(Text.literal("Быстрое натяжение • Бесконечный степной колчан").formatted(Formatting.YELLOW));
    }
}

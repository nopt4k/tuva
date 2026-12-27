package com.tuvachronicles.item;

import com.tuvachronicles.entity.BulletProjectileEntity;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FirearmItem extends Item {
    private final float damage, speed, spread;
    private final int cooldownTicks, pellets;
    private final boolean plasma;
    private final SoundEvent fireSound;
    private final String subtitle;

    public FirearmItem(Settings settings, float damage, float speed, int cooldownTicks,
                       boolean plasma, SoundEvent fireSound, String subtitle) {
        this(settings, damage, speed, cooldownTicks, plasma, fireSound, subtitle, 1, plasma ? 0.25f : 0.7f);
    }

    public FirearmItem(Settings settings, float damage, float speed, int cooldownTicks,
                       boolean plasma, SoundEvent fireSound, String subtitle, int pellets, float spread) {
        super(settings);
        this.damage = damage; this.speed = speed; this.cooldownTicks = cooldownTicks;
        this.plasma = plasma; this.fireSound = fireSound; this.subtitle = subtitle;
        this.pellets = Math.max(1, pellets); this.spread = spread;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            for (int i = 0; i < pellets; i++) {
                BulletProjectileEntity bullet = new BulletProjectileEntity(world, user, damage, plasma);
                bullet.setVelocity(user, user.getPitch(), user.getYaw(), 0.0f, speed, spread);
                world.spawnEntity(bullet);
            }
            world.playSound(null, user.getX(), user.getY(), user.getZ(), fireSound, SoundCategory.PLAYERS, 1.0f, plasma ? 1.35f : 0.95f);
            if (world instanceof ServerWorld sw) {
                Vec3d look = user.getRotationVector();
                Vec3d muzzle = user.getEyePos().add(look.multiply(0.9));
                sw.spawnParticles(plasma ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, pellets > 1 ? 10 : 5, 0.08, 0.08, 0.08, 0.03);
            }
            user.getItemCooldownManager().set(this, cooldownTicks);
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal(subtitle).formatted(plasma ? Formatting.LIGHT_PURPLE : Formatting.GOLD));
        tooltip.add(Text.literal("Урон: " + (pellets > 1 ? (damage + " x" + pellets) : damage) + " • ПКМ — выстрел").formatted(Formatting.GRAY));
    }
}

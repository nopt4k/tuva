package com.tuvachronicles.item;

import com.tuvachronicles.campaign.CampaignManager;
import com.tuvachronicles.sound.ModSounds;
import net.minecraft.block.Blocks;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Шаманский бубен «Дүңгүр»:
 * - ПКМ: удар в бубен, отталкивание врагов и бафф всей команде духов предков.
 * - ПКМ рядом с Алтарём Оваа (костёр / ритуальный столб): запускает Великий Шаманский Ритуал!
 */
public class ShamanDrumItem extends Item {
    public ShamanDrumItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity sp && world instanceof ServerWorld sw) {
            user.getItemCooldownManager().set(this, 60);
            sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    ModSounds.SFX_SHAMAN_DRUM, SoundCategory.PLAYERS, 1.4f, 1.0f);

            // Expanding ring of shamanic golden/spirit particles
            for (int i = 0; i < 24; i++) {
                double ang = (Math.PI * 2.0 * i) / 24.0;
                sw.spawnParticles(ParticleTypes.FLAME,
                        sp.getX() + Math.cos(ang) * 2.5, sp.getY() + 0.8, sp.getZ() + Math.sin(ang) * 2.5,
                        2, 0.1, 0.2, 0.1, 0.04);
                sw.spawnParticles(ParticleTypes.SOUL,
                        sp.getX() + Math.cos(ang) * 3.5, sp.getY() + 1.2, sp.getZ() + Math.sin(ang) * 3.5,
                        1, 0.1, 0.3, 0.1, 0.03);
            }

            // Check if player is standing near a Shamanic Ovaa Altar (Campfire or Soul Campfire within 6 blocks)
            boolean nearAltar = false;
            BlockPos pPos = sp.getBlockPos();
            for (BlockPos check : BlockPos.iterate(pPos.add(-5, -2, -5), pPos.add(5, 3, 5))) {
                var bs = sw.getBlockState(check);
                if (bs.isOf(Blocks.SOUL_CAMPFIRE) || bs.isOf(Blocks.CAMPFIRE) || bs.isOf(Blocks.BEACON) || bs.isOf(Blocks.END_ROD) || bs.isOf(Blocks.CAULDRON)) {
                    nearAltar = true;
                    break;
                }
            }

            MinecraftServer server = sp.getServer();
            if (nearAltar && server != null) {
                CampaignManager.performShamanicRitual(server, sp);
            } else {
                // Normal spirit drum shockwave & co-op team buff!
                Box box = sp.getBoundingBox().expand(7.5, 3.0, 7.5);
                for (LivingEntity e : sw.getEntitiesByClass(HostileEntity.class, box, LivingEntity::isAlive)) {
                    Vec3d push = e.getPos().subtract(sp.getPos()).normalize().multiply(1.1);
                    e.addVelocity(push.x, 0.45, push.z);
                    e.velocityModified = true;
                    e.damage(sw.getDamageSources().magic(), 6.0f);
                }
                if (server != null) {
                    for (ServerPlayerEntity teammate : server.getPlayerManager().getPlayerList()) {
                        teammate.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 300, 1));
                        teammate.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 300, 0));
                    }
                    server.getPlayerManager().broadcast(
                            Text.literal("§6🥁 " + sp.getName().getString() + " ударил в Шаманский Бубен! Духи предков усилили всю команду!"),
                            true
                    );
                }
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("Священный бубен тувинского шамана").formatted(Formatting.GOLD));
        tooltip.add(Text.literal("ПКМ — удар духов (отталкивает врагов + Сила II всей команде)").formatted(Formatting.AQUA));
        tooltip.add(Text.literal("ПКМ у костра/Алтаря Оваа — Великий Шаманский Ритуал!").formatted(Formatting.LIGHT_PURPLE));
    }
}

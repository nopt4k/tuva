package com.tuvachronicles.item;

import com.tuvachronicles.campaign.CampaignManager;
import com.tuvachronicles.sound.ModSounds;
import com.tuvachronicles.world.TuvaEra;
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
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Амулет Горлового Пения «Хөөмей»:
 * ПКМ — исполняет тувинское горловое пение, оглушает врагов звуковой волной и исцеляет команду!
 */
public class KhoomeiTalismanItem extends Item {
    public KhoomeiTalismanItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity sp && world instanceof ServerWorld sw) {
            user.getItemCooldownManager().set(this, 100);
            sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    ModSounds.SFX_KHOOMEI_CHANT, SoundCategory.PLAYERS, 1.5f, 1.0f);

            sw.spawnParticles(ParticleTypes.SONIC_BOOM, sp.getX(), sp.getY() + 1.3, sp.getZ(), 1, 0, 0, 0, 0);
            for (int i = 0; i < 20; i++) {
                double ang = (Math.PI * 2.0 * i) / 20.0;
                sw.spawnParticles(ParticleTypes.NOTE,
                        sp.getX() + Math.cos(ang) * 3.0, sp.getY() + 1.6, sp.getZ() + Math.sin(ang) * 3.0,
                        1, 0.1, 0.2, 0.1, 0.5);
            }

            // Stun & damage enemies via throat-singing resonance
            for (LivingEntity e : sw.getEntitiesByClass(HostileEntity.class, sp.getBoundingBox().expand(10.0, 4.0, 10.0), LivingEntity::isAlive)) {
                e.damage(sw.getDamageSources().sonicBoom(sp), 9.0f);
                e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 90, 2));
                e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 140, 0));
            }

            // Heal & speed up all 3 teammates!
            MinecraftServer server = sp.getServer();
            if (server != null) {
                if (TuvaEra.fromWorld(sw) == TuvaEra.MONGOL) {
                    CampaignManager.unlockCafeForEra(server, sp, TuvaEra.MONGOL, "Исполнил Горловое пение Хөөмей");
                    CampaignManager.completeSideQuestSlot(server, sp, TuvaEra.MONGOL, 2, "Исполнил Горловое пение Хөөмей");
                }
                for (ServerPlayerEntity teammate : server.getPlayerManager().getPlayerList()) {
                    teammate.heal(6.0f);
                    teammate.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 220, 1));
                    teammate.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 260, 1));
                }
                server.getPlayerManager().broadcast(
                        Text.literal("§b🎶 " + sp.getName().getString() + " исполняет Горловое Пение (Хөөмей)! Степь вибрирует, враги оглушены!"),
                        true
                );
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("Сила тувинского горлового пения (Хөөмей / Сыгыт)").formatted(Formatting.AQUA));
        tooltip.add(Text.literal("ПКМ — звуковая волна (урон + оглушение врагов + хил команды)").formatted(Formatting.GREEN));
    }
}

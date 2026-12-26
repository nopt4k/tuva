package com.tuvachronicles.item;

import com.tuvachronicles.entity.BipedalDogEntity;
import com.tuvachronicles.campaign.CampaignManager;
import com.tuvachronicles.sound.ModSounds;
import com.tuvachronicles.world.TuvaEra;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Тувинский шаманский оберег «Медвежья лапа» (Адыг даваны):
 * ПКМ по ЛЮБОЙ собаке — погладить пса! (сердечки, смешная реакция, бафф или успокоение кибер-псов!)
 */
public class BearPawItem extends Item {
    public BearPawItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        World world = user.getWorld();
        if (entity instanceof BipedalDogEntity dog) {
            if (!world.isClient && world instanceof ServerWorld sw) {
                user.getItemCooldownManager().set(this, 30);
                sw.spawnParticles(ParticleTypes.HEART, dog.getX(), dog.getBodyY(0.8), dog.getZ(),
                        10, 0.6, 0.5, 0.6, 0.05);
                sw.playSound(null, dog.getX(), dog.getY(), dog.getZ(),
                        ModSounds.SFX_DOG_PURR_HAPPY, SoundCategory.NEUTRAL, 1.1f, 1.0f);

                MinecraftServer server = user.getServer();
                int v = dog.getVariant();
                TuvaEra curEra = TuvaEra.fromWorld(sw);
                if (user instanceof ServerPlayerEntity sp && (curEra == TuvaEra.MODERN_KYZYL || curEra == TuvaEra.DOG_EMPIRE)) {
                    CampaignManager.unlockCafeForEra(server, sp, curEra, "Погладил пса Медвежьей лапой");
                    CampaignManager.completeSideQuestSlot(server, sp, curEra, 2, "Погладил разумного пса Медвежьей лапой");
                }
                if (v == BipedalDogEntity.VAR_FRIENDLY_TUVA) {
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 240, 1));
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.LUCK, 600, 0));
                    user.sendMessage(Text.literal("§e[Разумный Пёс Тывы] §f«Оооо, медвежьей лапой за ушком... вот это кайф! Держи благословение степи!»"), false);
                } else if (v == BipedalDogEntity.VAR_TITAN_DOG) {
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 200, 2));
                    if (server != null) {
                        server.getPlayerManager().broadcast(
                                Text.literal("§4[МЕГА-СОБАКА-УНИЧТОЖИТЕЛЬ] §c«ЧТО?! ТЫ ГЛАДИШЬ МЕНЯ МЕДВЕЖЬЕЙ ЛАПОЙ?! ...ладно, приятно, но землю я всё равно сломаю!»"),
                                false
                        );
                    }
                } else {
                    // Temporarily calms & pacifies hostile Imperial/Cyber dogs!
                    dog.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 4));
                    dog.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 2));
                    dog.setTarget(null);
                    String msg = (v >= BipedalDogEntity.VAR_CYBER_DOG)
                            ? "§d[Кибер-Пёс Шанхая] §b*СБОЙ СИСТЕМЫ АГРЕССИИ* §f«Ой... чеши ещё за ушком...»"
                            : "§6[Имперский Пёс] §f«Хей! Я вообще-то гвардеец Великой Тывы... *виляет хвостом* ...ну ладно, ещё раз погладь!»";
                    user.sendMessage(Text.literal(msg), false);
                }
            }
            return ActionResult.SUCCESS;
        }
        if (entity instanceof WolfEntity wolf) {
            if (!world.isClient && world instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.HEART, wolf.getX(), wolf.getBodyY(0.9), wolf.getZ(), 8, 0.4, 0.4, 0.4, 0.05);
                wolf.heal(6.0f);
                user.sendMessage(Text.literal("§a🐾 Вы погладили пса медвежьей лапой!"), true);
            }
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity sp) {
            user.getItemCooldownManager().set(this, 80);
            sp.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 180, 0));
            if (world instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, sp.getX(), sp.getY() + 1.0, sp.getZ(), 10, 0.5, 0.5, 0.5, 0.04);
            }
            sp.sendMessage(Text.literal("§6🐾 Сила Медвежьей Лапы защищает вас! (Подойдите к любой собаке и нажмите ПКМ, чтобы погладить!)"), true);
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("Древний тувинский шаманский оберег").formatted(Formatting.GOLD));
        tooltip.add(Text.literal("ПКМ по любой собаке — погладить и успокоить пса!").formatted(Formatting.AQUA));
        tooltip.add(Text.literal("Работает на дружелюбных, имперских и даже кибер-псов!").formatted(Formatting.GRAY));
    }
}

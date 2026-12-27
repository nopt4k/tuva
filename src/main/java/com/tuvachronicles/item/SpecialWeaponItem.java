package com.tuvachronicles.item;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SpecialWeaponItem extends SwordItem {
    private final int abilityType;
    private final String loreLine;

    public SpecialWeaponItem(ToolMaterial toolMaterial, int attackDamage, float attackSpeed,
                             Settings settings, int abilityType, String loreLine) {
        super(toolMaterial, attackDamage, attackSpeed, settings);
        this.abilityType = abilityType;
        this.loreLine = loreLine;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (abilityType == 0) return TypedActionResult.pass(stack);
        if (!world.isClient && world instanceof ServerWorld sw) {
            switch (abilityType) {
                case 1 -> {
                    Vec3d dir = user.getRotationVector();
                    user.addVelocity(dir.x * 1.4, 0.25, dir.z * 1.4); user.velocityModified = true;
                    sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, user.getX(), user.getY() + 1.0, user.getZ(), 20, 1.0, 0.5, 1.0, 0.1);
                    for (LivingEntity e : sw.getEntitiesByClass(HostileEntity.class, user.getBoundingBox().expand(5.0, 2.5, 5.0), LivingEntity::isAlive))
                        e.damage(sw.getDamageSources().playerAttack(user), 13.0f);
                    sw.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.2f, 1.5f);
                    user.getItemCooldownManager().set(this, 45);
                }
                case 2 -> {
                    sw.spawnParticles(ParticleTypes.PORTAL, user.getX(), user.getY() + 0.5, user.getZ(), 35, 3.0, 0.6, 3.0, 0.15);
                    for (LivingEntity e : sw.getEntitiesByClass(HostileEntity.class, user.getBoundingBox().expand(6.5, 3.0, 6.5), LivingEntity::isAlive)) {
                        Vec3d push = e.getPos().subtract(user.getPos()).normalize().multiply(1.3);
                        e.addVelocity(push.x, 0.85, push.z); e.velocityModified = true;
                        e.damage(sw.getDamageSources().playerAttack(user), 15.0f);
                    }
                    sw.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_IRON_GOLEM_ATTACK, SoundCategory.PLAYERS, 1.3f, 0.7f);
                    user.getItemCooldownManager().set(this, 65);
                }
                case 3 -> {
                    Box area = user.getBoundingBox().expand(10.0, 5.0, 10.0);
                    int struck = 0;
                    for (LivingEntity e : sw.getEntitiesByClass(HostileEntity.class, area, LivingEntity::isAlive)) {
                        if (struck >= 5) break;
                        e.damage(sw.getDamageSources().lightningBolt(), 16.0f);
                        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
                        if (bolt != null) { bolt.refreshPositionAfterTeleport(e.getX(), e.getY(), e.getZ()); bolt.setCosmetic(true); sw.spawnEntity(bolt); }
                        struck++;
                    }
                    sw.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 1.4f, 1.2f);
                    user.getItemCooldownManager().set(this, 70);
                }
                case 4 -> {
                    sw.spawnParticles(ParticleTypes.SWEEP_ATTACK, user.getX(), user.getY() + 1.1, user.getZ(), 8, 2.2, 0.4, 2.2, 0.05);
                    for (LivingEntity e : sw.getEntitiesByClass(HostileEntity.class, user.getBoundingBox().expand(4.8, 2.0, 4.8), LivingEntity::isAlive))
                        e.damage(sw.getDamageSources().playerAttack(user), 11.0f);
                    sw.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.1f, 0.9f);
                    user.getItemCooldownManager().set(this, 45);
                }
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal(loreLine).formatted(Formatting.GOLD));
        if (abilityType == 1) tooltip.add(Text.literal("ПКМ — Кибер-рывок с разрезом!").formatted(Formatting.AQUA));
        else if (abilityType == 2) tooltip.add(Text.literal("ПКМ — Гравитационный удар!").formatted(Formatting.LIGHT_PURPLE));
        else if (abilityType == 3) tooltip.add(Text.literal("ПКМ — Удар Небесной Молнией по врагам!").formatted(Formatting.YELLOW));
        else if (abilityType == 4) tooltip.add(Text.literal("ПКМ — Круговой взмах по площади!").formatted(Formatting.YELLOW));
    }
}

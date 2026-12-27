package com.tuvachronicles.entity;

import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import org.joml.Vector3f;

public class BloodFx {
    private static final DustParticleEffect CRIMSON_DUST = new DustParticleEffect(new Vector3f(0.72f, 0.04f, 0.06f), 1.35f);
    private static final DustParticleEffect DARK_BLOOD = new DustParticleEffect(new Vector3f(0.45f, 0.02f, 0.03f), 1.15f);
    private static final BlockStateParticleEffect BLOOD_DROPLETS = new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.getDefaultState());
    private static final BlockStateParticleEffect METAL_CHIPS = new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.IRON_BLOCK.getDefaultState());

    public static void splashBlood(LivingEntity target, int intensity) {
        if (!(target.getWorld() instanceof ServerWorld sw)) return;
        double x = target.getX(), y = target.getBodyY(0.55), z = target.getZ();
        sw.spawnParticles(BLOOD_DROPLETS, x, y, z, 6 + intensity * 4, 0.35, 0.35, 0.35, 0.12);
        sw.spawnParticles(CRIMSON_DUST, x, y, z, 5 + intensity * 3, 0.3, 0.3, 0.3, 0.04);
        sw.spawnParticles(DARK_BLOOD, x, y - 0.25, z, 3 + intensity * 2, 0.25, 0.15, 0.25, 0.02);
    }

    public static void splashRobotSparks(LivingEntity target, int intensity) {
        if (!(target.getWorld() instanceof ServerWorld sw)) return;
        double x = target.getX(), y = target.getBodyY(0.55), z = target.getZ();
        sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 8 + intensity * 5, 0.4, 0.4, 0.4, 0.14);
        sw.spawnParticles(METAL_CHIPS, x, y, z, 5 + intensity * 3, 0.35, 0.3, 0.35, 0.1);
        sw.spawnParticles(ParticleTypes.SMOKE, x, y + 0.2, z, 3 + intensity, 0.25, 0.25, 0.25, 0.04);
    }
}

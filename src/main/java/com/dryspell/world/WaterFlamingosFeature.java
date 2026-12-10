package com.dryspell.world;

import com.dryspell.registry.ModEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Jungle flamingos: a flock only appears where there's shallow water nearby (river banks, ponds, shores). */
public record WaterFlamingosFeature() implements Feature {
	public static final WaterFlamingosFeature INSTANCE = new WaterFlamingosFeature();
	public static final MapCodec<WaterFlamingosFeature> CODEC = MapCodec.unit(INSTANCE);

	@Override
	public MapCodec<WaterFlamingosFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		BlockPos water = AnimalHerds.findShallowWater(level, origin, 7, random);
		if (water == null) {
			return false;
		}
		return AnimalHerds.spawnGroup(level, ModEntities.FLAMINGO, water, 3 + random.nextInt(3), random, true) > 0;
	}
}

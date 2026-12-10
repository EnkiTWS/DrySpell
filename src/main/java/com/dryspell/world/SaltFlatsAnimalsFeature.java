package com.dryspell.world;

import com.dryspell.registry.ModEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/** A flock of flamingos at a brine pool, or a meerkat colony out on the salt. */
public record SaltFlatsAnimalsFeature() implements Feature {
	public static final SaltFlatsAnimalsFeature INSTANCE = new SaltFlatsAnimalsFeature();
	public static final MapCodec<SaltFlatsAnimalsFeature> CODEC = MapCodec.unit(INSTANCE);

	@Override
	public MapCodec<SaltFlatsAnimalsFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		// Flamingos are a treat, not a carpet: about half as many flocks as meerkat colonies' odds would suggest.
		BlockPos water = AnimalHerds.findShallowWater(level, origin, 8, random);
		float roll = random.nextFloat();
		if (water != null && roll < 0.375F) {
			return AnimalHerds.spawnGroup(level, ModEntities.FLAMINGO, water, 3 + random.nextInt(3), random, true) > 0;
		}
		if (roll < 0.625F) {
			return AnimalHerds.spawnGroup(level, ModEntities.MEERKAT, origin, 3 + random.nextInt(3), random, false) > 0;
		}
		if (water == null && roll < 0.75F) {
			return AnimalHerds.spawnGroup(level, ModEntities.FLAMINGO, origin, 3 + random.nextInt(3), random, true) > 0;
		}
		return false;
	}
}

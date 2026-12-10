package com.dryspell.world;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public record PalmTreeFeature() implements Feature {
	public static final PalmTreeFeature INSTANCE = new PalmTreeFeature();
	public static final MapCodec<PalmTreeFeature> CODEC = MapCodec.unit(INSTANCE);

	@Override
	public MapCodec<PalmTreeFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		return PalmTreeGenerator.grow(level, origin, random, true);
	}
}

package com.dryspell.world;

import com.dryspell.registry.ModBlocks;
import com.dryspell.registry.ModTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.FluidState;

/**
 * Palms along the coast: on any beach that isn't snowy, and on islands and shorelines that touch a warm or
 * lukewarm sea. Beaches facing cooler seas get them more sparsely.
 */
public record CoastalPalmFeature() implements Feature {
	public static final MapCodec<CoastalPalmFeature> CODEC = MapCodec.unit(new CoastalPalmFeature());
	private static final int WARM_REACH = 7;
	private static final int BEACH_REACH = 10;
	private static final int SPACING = 5;

	@Override
	public MapCodec<CoastalPalmFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		var ground = level.getBlockState(origin.below());
		if (!(ground.is(BlockTags.SAND) || ground.is(Blocks.GRASS_BLOCK)) || !level.getFluidState(origin).isEmpty()) return false;
		int sea = generator.getSeaLevel();
		if (origin.getY() > sea + 6) return false;  // shoreline, not clifftop
		Holder<Biome> here = level.getBiome(origin);
		boolean warmShore = nearWater(level, generator, origin, sea, WARM_REACH, true);
		if (!warmShore) {
			boolean beach = here.is(BiomeTags.IS_BEACH) && here.value().getBaseTemperature() >= 0.5F;
			if (!beach || random.nextInt(3) != 0 || !nearWater(level, generator, origin, sea, BEACH_REACH, false)) return false;
		}
		if (crowded(level, origin)) return false;
		return PalmTreeGenerator.grow(level, origin, random, true);
	}

	/** Looks around the waterline for open water, optionally only water lying in a warm sea. */
	private static boolean nearWater(WorldGenLevel level, ChunkGenerator generator, BlockPos origin, int sea, int reach, boolean warmOnly) {
		BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
		for (int dx = -reach; dx <= reach; dx += 2) {
			for (int dz = -reach; dz <= reach; dz += 2) {
				if (dx * dx + dz * dz > reach * reach) continue;
				for (int y = origin.getY(); y >= sea - 3; y--) {
					probe.set(origin.getX() + dx, y, origin.getZ() + dz);
					FluidState fluid = level.getFluidState(probe);
					if (!fluid.is(FluidTags.WATER) || !fluid.isSource()) continue;
					if (!warmOnly || warmSeaBeyond(level, generator, origin, dx, dz, sea)) return true;
					break;
				}
			}
		}
		return false;
	}

	/**
	 * Biome borders don't follow the coastline, so the first stretch of water off a desert or jungle shore often
	 * still counts as land biome. Look further out to sea in the same direction for a warm or lukewarm ocean.
	 */
	private static boolean warmSeaBeyond(WorldGenLevel level, ChunkGenerator generator, BlockPos origin, int dx, int dz, int sea) {
		// Read the climate directly: these points can lie outside the chunks this feature may read.
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len < 1) return false;
		for (int step = 0; step <= 32; step += 8) {
			double d = len + step;
			int x = origin.getX() + (int) Math.round(dx / len * d), z = origin.getZ() + (int) Math.round(dz / len * d);
			if (level.getUncachedNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(sea - 1), QuartPos.fromBlock(z))
					.is(ModTags.Biomes.WARM_OCEANS)) return true;
		}
		return false;
	}

	/** Keeps palms a few blocks apart so the crowns don't tangle. */
	private static boolean crowded(WorldGenLevel level, BlockPos origin) {
		for (BlockPos p : BlockPos.betweenClosed(origin.offset(-SPACING, 0, -SPACING), origin.offset(SPACING, 3, SPACING))) {
			if (level.getBlockState(p).is(ModBlocks.PALM_LOG)) return true;
		}
		return false;
	}
}

package com.dryspell.world;

import com.dryspell.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Turns the ground of the Salt Flats into salt: a white Salt Crust on top, Rock Salt beneath.
 * The crust cracks into the polygon pattern real salt pans form, traced in Rock Salt ridges.
 * Runs once per chunk and checks the biome column by column, so biome edges blend naturally.
 */
public record SaltFlatsSurfaceFeature() implements Feature {
	public static final SaltFlatsSurfaceFeature INSTANCE = new SaltFlatsSurfaceFeature();
	public static final MapCodec<SaltFlatsSurfaceFeature> CODEC = MapCodec.unit(INSTANCE);
	private static final int CELL = 7;

	@Override
	public MapCodec<SaltFlatsSurfaceFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		ChunkPos chunk = ChunkPos.containing(origin);
		long seed = level.getSeed();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean placedAny = false;

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = chunk.getMinBlockX() + dx;
				int z = chunk.getMinBlockZ() + dz;
				int top = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
				pos.set(x, top, z);
				if (!level.getBiome(pos).is(ModWorldgen.SALT_FLATS)) {
					continue;
				}
				boolean underwater = !level.getFluidState(pos.above()).isEmpty();
				boolean ridge = !underwater && isCrackEdge(x, z, seed);
				int depth = 3 + Math.floorMod((int) (hash(x, z, seed) >>> 8), 3);

				for (int i = 0; i <= depth + 2; i++) {
					pos.set(x, top - i, z);
					BlockState state = level.getBlockState(pos);
					if (!isSoil(state)) {
						if (i > depth) break;
						continue;
					}
					BlockState replacement;
					if (i == 0 && !underwater) {
						replacement = ridge ? ModBlocks.ROCK_SALT.defaultBlockState() : ModBlocks.SALT_CRUST.defaultBlockState();
					} else if (i <= depth) {
						replacement = ModBlocks.ROCK_SALT.defaultBlockState();
					} else {
						replacement = Blocks.SANDSTONE.defaultBlockState();
					}
					level.setBlock(pos, replacement, 2);
					placedAny = true;
				}

				// Occasional halite crystals growing out of the crust
				if (!underwater && !ridge && random.nextInt(260) == 0) {
					BlockPos above = new BlockPos(x, top + 1, z);
					if (level.isStateAtPosition(above, BlockState::isAir)) {
						level.setBlock(above, ModBlocks.HALITE_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP), 2);
					}
				}
			}
		}
		return placedAny;
	}

	private static boolean isSoil(BlockState state) {
		return state.is(BlockTags.SAND) || state.is(BlockTags.DIRT) || state.is(Blocks.GRAVEL) || state.is(Blocks.SANDSTONE)
				|| state.is(Blocks.RED_SANDSTONE) || state.is(Blocks.CLAY) || state.is(Blocks.STONE) || state.is(Blocks.GRASS_BLOCK);
	}

	/** Jittered Voronoi cells: a column is on a crack if it is almost equally close to two cell centres. */
	private static boolean isCrackEdge(int x, int z, long seed) {
		int cx = Math.floorDiv(x, CELL);
		int cz = Math.floorDiv(z, CELL);
		double best = Double.MAX_VALUE;
		double second = Double.MAX_VALUE;
		for (int ox = -1; ox <= 1; ox++) {
			for (int oz = -1; oz <= 1; oz++) {
				long h = hash(cx + ox, cz + oz, seed);
				double px = (cx + ox) * CELL + 1 + (h & 0xFF) / 255.0 * (CELL - 2);
				double pz = (cz + oz) * CELL + 1 + ((h >>> 16) & 0xFF) / 255.0 * (CELL - 2);
				double d = Mth.length(x + 0.5 - px, z + 0.5 - pz);
				if (d < best) {
					second = best;
					best = d;
				} else if (d < second) {
					second = d;
				}
			}
		}
		return second - best < 0.85;
	}

	private static long hash(int x, int z, long seed) {
		long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL);
		h ^= (h >>> 31);
		h *= 0xBF58476D1CE4E5B9L;
		h ^= (h >>> 29);
		return h;
	}
}

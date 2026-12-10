package com.dryspell.world;

import com.dryspell.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

import java.util.HashSet;
import java.util.Set;

/**
 * Shallow, rose-tinted brine pools ringed with halite crystals. The water colour comes from the biome.
 * Water only goes where the salt is level, and any low edge gets a Rock Salt lip so the pool never spills.
 */
public record BrinePoolFeature() implements Feature {
	public static final BrinePoolFeature INSTANCE = new BrinePoolFeature();
	public static final MapCodec<BrinePoolFeature> CODEC = MapCodec.unit(INSTANCE);

	@Override
	public MapCodec<BrinePoolFeature> codec() {
		return CODEC;
	}

	private static boolean isSalt(BlockState s) {
		return s.is(ModBlocks.SALT_CRUST) || s.is(ModBlocks.ROCK_SALT);
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		int y = origin.getY() - 1;
		if (!isSalt(level.getBlockState(new BlockPos(origin.getX(), y, origin.getZ())))) {
			return false;
		}
		float rx = 2.5F + random.nextFloat() * 3.5F;
		float rz = 2.5F + random.nextFloat() * 3.0F;
		int ix = (int) Math.ceil(rx);
		int iz = (int) Math.ceil(rz);

		Set<BlockPos> pool = new HashSet<>();
		for (int dx = -ix; dx <= ix; dx++) {
			for (int dz = -iz; dz <= iz; dz++) {
				float n = (dx * dx) / (rx * rx) + (dz * dz) / (rz * rz) + random.nextFloat() * 0.2F;
				if (n > 1.0F) continue;
				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				int top = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
				if (top == y && isSalt(level.getBlockState(new BlockPos(x, y, z)))) {
					pool.add(new BlockPos(x, y, z));
				}
			}
		}
		if (pool.size() < 6) {
			return false;
		}

		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (BlockPos cell : pool) {
			boolean centre = Math.abs(cell.getX() - origin.getX()) < rx * 0.5F && Math.abs(cell.getZ() - origin.getZ()) < rz * 0.5F;
			int depth = centre ? 2 : 1;
			for (int d = 0; d < depth; d++) {
				level.setBlock(p.set(cell.getX(), y - d, cell.getZ()), Blocks.WATER.defaultBlockState(), 2);
			}
			level.setBlock(p.set(cell.getX(), y - depth, cell.getZ()), ModBlocks.ROCK_SALT.defaultBlockState(), 2);
			// make sure every side is walled in
			for (Direction dir : Direction.Plane.HORIZONTAL) {
				BlockPos side = cell.relative(dir);
				if (pool.contains(side)) continue;
				for (int d = 0; d < depth; d++) {
					BlockPos s = side.below(d);
					if (!level.getBlockState(s).isSolid()) {
						level.setBlock(s, ModBlocks.ROCK_SALT.defaultBlockState(), 2);
					}
				}
			}
			if (random.nextInt(10) == 0) {
				level.setBlock(p.set(cell.getX(), y - depth + 1, cell.getZ()), ModBlocks.HALITE_CLUSTER.defaultBlockState()
						.setValue(AmethystClusterBlock.FACING, Direction.UP)
						.setValue(BlockStateProperties.WATERLOGGED, true), 2);
			}
		}

		// Crystals crowding the shoreline
		for (int i = 0; i < 6 + random.nextInt(6); i++) {
			double a = random.nextDouble() * Math.PI * 2;
			int dx = (int) Math.round(Math.cos(a) * (rx + 1));
			int dz = (int) Math.round(Math.sin(a) * (rz + 1));
			p.set(origin.getX() + dx, y + 1, origin.getZ() + dz);
			if (level.isStateAtPosition(p, BlockState::isAir) && level.isStateAtPosition(p.below(), BrinePoolFeature::isSalt)) {
				level.setBlock(p, ModBlocks.HALITE_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP), 2);
			}
		}
		return true;
	}
}

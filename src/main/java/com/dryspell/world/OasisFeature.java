package com.dryspell.world;

import com.dryspell.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

/** A rare freshwater pond in the desert, ringed with grass, sugar cane and palm trees. */
public record OasisFeature() implements Feature {
	public static final OasisFeature INSTANCE = new OasisFeature();
	public static final MapCodec<OasisFeature> CODEC = MapCodec.unit(INSTANCE);

	@Override
	public MapCodec<OasisFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		int y = origin.getY() - 1;
		int r = 4 + random.nextInt(3);
		BlockState ground = level.getBlockState(new BlockPos(origin.getX(), y, origin.getZ()));
		if (!ground.is(BlockTags.SAND) && !ground.is(ModBlocks.SALT_CRUST)) {
			return false;
		}
		// Needs fairly level ground so the pond doesn't spill.
		for (int dx = -r - 2; dx <= r + 2; dx += 2) {
			for (int dz = -r - 2; dz <= r + 2; dz += 2) {
				int h = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX() + dx, origin.getZ() + dz) - 1;
				if (h < y || h > y + 2) {
					return false;
				}
			}
		}

		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		// flatten the rim area to y
		for (int dx = -r - 2; dx <= r + 2; dx++) {
			for (int dz = -r - 2; dz <= r + 2; dz++) {
				for (int up = 1; up <= 3; up++) {
					p.set(origin.getX() + dx, y + up, origin.getZ() + dz);
					BlockState s = level.getBlockState(p);
					if (s.is(BlockTags.SAND) || s.is(Blocks.SANDSTONE) || s.is(ModBlocks.SALT_CRUST) || s.is(Blocks.DEAD_BUSH) || s.is(Blocks.CACTUS) || s.canBeReplaced()) {
						level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
					}
				}
			}
		}

		for (int dx = -r - 2; dx <= r + 2; dx++) {
			for (int dz = -r - 2; dz <= r + 2; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz) + random.nextDouble() * 0.8;
				p.set(origin.getX() + dx, y, origin.getZ() + dz);
				if (dist <= r) {
					int depth = dist < r * 0.5 ? 3 : dist < r * 0.8 ? 2 : 1;
					for (int d = 0; d < depth; d++) {
						level.setBlock(p.set(origin.getX() + dx, y - d, origin.getZ() + dz), Blocks.WATER.defaultBlockState(), 2);
					}
					level.setBlock(p.set(origin.getX() + dx, y - depth, origin.getZ() + dz),
							random.nextInt(4) == 0 ? Blocks.CLAY.defaultBlockState() : Blocks.SAND.defaultBlockState(), 2);
				} else if (dist <= r + 2.2) {
					level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
					level.setBlock(p.set(origin.getX() + dx, y - 1, origin.getZ() + dz), Blocks.DIRT.defaultBlockState(), 2);
					p.set(origin.getX() + dx, y + 1, origin.getZ() + dz);
					int roll = random.nextInt(10);
					if (dist <= r + 1.0 && roll < 3) {
						int h = 2 + random.nextInt(2);
						for (int i = 0; i < h; i++) {
							level.setBlock(p.set(origin.getX() + dx, y + 1 + i, origin.getZ() + dz), Blocks.SUGAR_CANE.defaultBlockState(), 2);
						}
					} else if (roll < 6) {
						level.setBlock(p, Blocks.SHORT_GRASS.defaultBlockState(), 2);
					} else if (roll == 6) {
						level.setBlock(p, Blocks.FERN.defaultBlockState(), 2);
					}
				}
			}
		}

		int palms = 2 + random.nextInt(3);
		for (int i = 0; i < palms; i++) {
			double a = random.nextDouble() * Math.PI * 2;
			int dx = (int) Math.round(Math.cos(a) * (r + 1.5));
			int dz = (int) Math.round(Math.sin(a) * (r + 1.5));
			BlockPos base = new BlockPos(origin.getX() + dx, y + 1, origin.getZ() + dz);
			level.setBlock(base, Blocks.AIR.defaultBlockState(), 2);
			PalmTreeGenerator.grow(level, base, random, true);
		}
		return true;
	}
}

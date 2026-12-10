package com.dryspell.world;

import com.dryspell.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Builds a leaning palm tree: a tall curved trunk with a crown of drooping fronds. Used by saplings and worldgen. */
public final class PalmTreeGenerator {
	private PalmTreeGenerator() {
	}

	public static boolean grow(WorldGenLevel level, BlockPos base, RandomSource random, boolean worldgen) {
		BlockState ground = level.getBlockState(base.below());
		// 26.3's dirt tag no longer covers grass blocks, so grass is listed separately.
		if (!(ground.is(BlockTags.SAND) || ground.is(BlockTags.DIRT) || ground.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK) || ground.is(ModBlocks.SALT_CRUST))) {
			return false;
		}

		int height = 6 + random.nextInt(4);
		Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		int maxShifts = 1 + random.nextInt(3);

		// Plan the trunk first so we can check for room.
		Set<BlockPos> trunk = new LinkedHashSet<>();
		BlockPos cursor = base;
		int shifts = 0;
		for (int i = 0; i < height; i++) {
			trunk.add(cursor);
			if (i >= 2 && shifts < maxShifts && random.nextFloat() < 0.4F) {
				cursor = cursor.relative(lean);
				trunk.add(cursor);
				shifts++;
			}
			cursor = cursor.above();
		}
		BlockPos crown = cursor;

		Set<BlockPos> fronds = new LinkedHashSet<>();
		fronds.add(crown);
		fronds.add(crown.above());
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			int length = 3 + random.nextInt(2);
			BlockPos p = crown;
			int dropAt = 2 + random.nextInt(2);
			for (int i = 1; i <= length; i++) {
				p = p.relative(dir);
				fronds.add(p);
				if (i == dropAt) {
					p = p.below();
					fronds.add(p);
				}
			}
			// a short side frond for fullness
			Direction side = dir.getClockWise();
			fronds.add(crown.relative(dir).relative(side));
			fronds.add(crown.relative(dir, 2).relative(side).below());
		}
		// a couple of hanging fronds under the crown
		fronds.add(crown.relative(lean.getOpposite()).below());

		for (BlockPos p : trunk) {
			if (!canReplace(level, p)) {
				return false;
			}
		}
		if (!canReplace(level, crown) || !canReplace(level, crown.above())) {
			return false;
		}

		if (!worldgen && ground.is(BlockTags.DIRT) == false && !ground.is(BlockTags.SAND)) {
			// saplings on salt crust are fine; nothing extra to do
		}

		BlockState log = ModBlocks.PALM_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
		for (BlockPos p : trunk) {
			level.setBlock(p, log, 19);
		}

		// Work out leaf decay distances with a flood fill from the trunk top so fronds behave like real leaves.
		Map<BlockPos, Integer> distance = new HashMap<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		distance.put(crown, 1);
		queue.add(crown);
		while (!queue.isEmpty()) {
			BlockPos p = queue.poll();
			int d = distance.get(p);
			for (Direction dir : Direction.values()) {
				BlockPos n = p.relative(dir);
				if (fronds.contains(n) && !distance.containsKey(n) && d + 1 <= 6) {
					distance.put(n, d + 1);
					queue.add(n);
				}
			}
		}

		for (BlockPos p : fronds) {
			if (trunk.contains(p) || !canReplace(level, p)) {
				continue;
			}
			Integer d = distance.get(p);
			BlockState frond = ModBlocks.PALM_FRONDS.defaultBlockState()
					.setValue(LeavesBlock.DISTANCE, d == null ? 6 : d)
					.setValue(LeavesBlock.PERSISTENT, d == null);
			level.setBlock(p, frond, 19);
		}
		if (ground.is(BlockTags.DIRT) && !ground.is(net.minecraft.world.level.block.Blocks.DIRT)) {
			level.setBlock(base.below(), net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 19);
		}
		return true;
	}

	private static boolean canReplace(WorldGenLevel level, BlockPos pos) {
		return level.isStateAtPosition(pos, s -> s.isAir() || s.canBeReplaced() || s.is(BlockTags.LEAVES) || s.is(ModBlocks.PALM_SAPLING));
	}
}

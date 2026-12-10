package com.dryspell.world;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Places starting flocks/colonies while the world generates. Doing it as a feature (rather than relying on the
 * biome's world-gen spawn list) guarantees animals actually appear on the salt and along jungle rivers.
 */
public final class AnimalHerds {
	private AnimalHerds() {
	}

	/** Spawns up to {@code count} mobs around {@code center}. With {@code wading}, they may stand in water up to one block deep. */
	public static int spawnGroup(WorldGenLevel level, EntityType<? extends Mob> type, BlockPos center, int count, RandomSource random, boolean wading) {
		int spawned = 0;
		for (int attempt = 0; attempt < count * 4 && spawned < count; attempt++) {
			int x = center.getX() + random.nextInt(9) - 4;
			int z = center.getZ() + random.nextInt(9) - 4;
			if (!level.ensureCanWrite(new BlockPos(x, center.getY(), z))) {
				continue;
			}
			int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);   // first non-solid block above the ground
			int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
			BlockPos pos = new BlockPos(x, floor, z);
			int waterDepth = surface - floor;
			if (waterDepth > (wading ? 1 : 0)) {
				continue;
			}
			BlockState ground = level.getBlockState(pos.below());
			if (ground.is(BlockTags.LEAVES) || !ground.isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)) {
				continue;
			}
			if (!level.getBlockState(pos.above()).isAir()) {
				continue;
			}
			Mob mob = type.create(level.getLevel(), EntitySpawnReason.CHUNK_GENERATION);
			if (mob == null) {
				continue;
			}
			mob.snapTo(x + 0.5, pos.getY(), z + 0.5, random.nextFloat() * 360.0F, 0.0F);
			mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.CHUNK_GENERATION, null);
			mob.setPersistenceRequired();
			level.addFreshEntityWithPassengers(mob);
			spawned++;
		}
		return spawned;
	}

	/** Finds shallow water within {@code radius} of {@code origin} at the surface, or null. */
	public static BlockPos findShallowWater(WorldGenLevel level, BlockPos origin, int radius, RandomSource random) {
		for (int i = 0; i < 40; i++) {
			int x = origin.getX() + random.nextInt(radius * 2 + 1) - radius;
			int z = origin.getZ() + random.nextInt(radius * 2 + 1) - radius;
			if (!level.ensureCanWrite(new BlockPos(x, origin.getY(), z))) {
				continue;
			}
			int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
			BlockPos top = new BlockPos(x, surface - 1, z);
			if (level.getFluidState(top).is(FluidTags.WATER)) {
				return top;
			}
		}
		return null;
	}
}

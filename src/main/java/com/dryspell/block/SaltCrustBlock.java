package com.dryspell.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** The crunchy white surface of the Salt Flats. Leaves little salt puffs behind anything that runs across it. */
public class SaltCrustBlock extends Block {
	public SaltCrustBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (level instanceof ServerLevel server && entity.isSprinting() && level.getRandom().nextInt(4) == 0) {
			server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
					entity.getX(), pos.getY() + 1.0, entity.getZ(), 3, 0.2, 0.05, 0.2, 0.05);
		}
		super.stepOn(level, pos, state, entity);
	}
}

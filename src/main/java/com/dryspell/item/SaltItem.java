package com.dryspell.item;

import com.dryspell.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Salt melts ice and snow, just like road salt. Sprinkle it on ice to turn it to water, on snow to clear it away. */
public class SaltItem extends Item {
	public SaltItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = level.getBlockState(pos);
		if (!state.is(ModTags.Blocks.SALT_DISSOLVES)) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel server) {
			BlockState result = state.is(Blocks.ICE) || state.is(Blocks.FROSTED_ICE)
					? Blocks.WATER.defaultBlockState()
					: Blocks.AIR.defaultBlockState();
			level.setBlock(pos, result, Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 1.6F);
			server.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 6, 0.3, 0.1, 0.3, 0.01);
			if (context.getPlayer() != null) {
				context.getItemInHand().consume(1, context.getPlayer());
			}
		}
		return InteractionResult.SUCCESS;
	}
}

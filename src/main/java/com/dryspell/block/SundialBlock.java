package com.dryspell.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A redstone clock you can read at a glance: while the sun is up and it can see the sky,
 * its signal climbs from 1 at sunrise to 15 at sunset. At night (or under a roof) it outputs nothing.
 */
public class SundialBlock extends Block {
	public static final IntegerProperty POWER = BlockStateProperties.POWER;
	private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 6, 16);

	public SundialBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(POWER, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(POWER);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		if (!oldState.is(this)) {
			level.scheduleTick(pos, this, 1);
		}
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int power = computePower(level, pos);
		if (power != state.getValue(POWER)) {
			level.setBlock(pos, state.setValue(POWER, power), Block.UPDATE_ALL);
		}
		level.scheduleTick(pos, this, 20);
	}

	public static int computePower(Level level, BlockPos pos) {
		if (!level.dimensionType().hasSkyLight() || !level.canSeeSky(pos.above())) {
			return 0;
		}
		long time = Math.floorMod(level.getDefaultClockTime(), 24000L);
		if (time >= 12000L) {
			return 0;
		}
		return 1 + (int) (time * 15L / 12000L);
	}

	@Override
	protected boolean isSignalSource(BlockState state) {
		return true;
	}

	@Override
	protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
		return state.getValue(POWER);
	}
}

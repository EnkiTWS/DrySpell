package com.dryspell.block;

import com.dryspell.registry.ModItems;
import com.dryspell.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Hang raw meat on the rack and the desert sun dries it into Jerky.
 * Rub Salt into the meat to cure it: salted meat dries three times faster and doesn't need the sun.
 * Stages: 0 empty, 1 raw meat, 2 salted meat, 3 jerky.
 */
public class DryingRackBlock extends Block {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);

	private static final VoxelShape SHAPE_NS = Shapes.or(
			Block.box(1, 0, 7, 3, 16, 9), Block.box(13, 0, 7, 15, 16, 9), Block.box(1, 13, 6.5, 15, 15, 9.5));
	private static final VoxelShape SHAPE_EW = Shapes.or(
			Block.box(7, 0, 1, 9, 16, 3), Block.box(7, 0, 13, 9, 16, 15), Block.box(6.5, 13, 1, 9.5, 15, 15));

	public DryingRackBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(STAGE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, STAGE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(FACING).getAxis() == Direction.Axis.Z ? SHAPE_NS : SHAPE_EW;
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		int stage = state.getValue(STAGE);
		return stage == 1 || stage == 2;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int stage = state.getValue(STAGE);
		boolean sunny = level.canSeeSky(pos.above()) && level.isBrightOutside() && !level.isRainingAt(pos.above());
		boolean dries = stage == 2 ? random.nextInt(sunny ? 2 : 4) == 0 : sunny && random.nextInt(5) == 0;
		if (dries) {
			level.setBlock(pos, state.setValue(STAGE, 3), Block.UPDATE_ALL);
			level.sendParticles(ParticleTypes.WHITE_ASH, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0.0);
		}
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		int stage = state.getValue(STAGE);
		if (stage == 0 && stack.is(ModTags.Items.DRYABLE_MEATS)) {
			if (!level.isClientSide()) {
				stack.consume(1, player);
				level.setBlock(pos, state.setValue(STAGE, 1), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
			}
			return InteractionResult.SUCCESS;
		}
		if (stage == 1 && stack.is(ModItems.SALT)) {
			if (!level.isClientSide()) {
				stack.consume(1, player);
				level.setBlock(pos, state.setValue(STAGE, 2), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 1.0F, 1.4F);
				((ServerLevel) level).sendParticles(ParticleTypes.WHITE_ASH, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 12, 0.3, 0.1, 0.3, 0.0);
			}
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (state.getValue(STAGE) == 3) {
			if (!level.isClientSide()) {
				ItemStack jerky = new ItemStack(ModItems.JERKY, 2);
				if (!player.getInventory().add(jerky)) {
					Block.popResource(level, pos.above(), jerky);
				}
				level.setBlock(pos, state.setValue(STAGE, 0), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}
}

package com.dryspell.entity;

import com.dryspell.registry.ModBlocks;
import com.dryspell.registry.ModEntities;
import com.dryspell.registry.ModItems;
import com.dryspell.registry.ModSounds;
import com.dryspell.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Flamingos wade through the shallow brine pools of the Salt Flats in flocks, often balancing on one leg.
 * Chicks are fluffy and grey and only turn pink once grown. Adults now and then shed a Pink Feather.
 * Breed them with Kelp or Seagrass.
 */
public class FlamingoEntity extends Animal {
	private static final EntityDataAccessor<Boolean> DATA_ONE_LEG = SynchedEntityData.defineId(FlamingoEntity.class, EntityDataSerializers.BOOLEAN);

	private int poseTicks;
	private int featherTime;

	public FlamingoEntity(EntityType<? extends Animal> type, Level level) {
		super(type, level);
		this.setPathfindingMalus(PathType.WATER, 0.0F);
		this.featherTime = this.random.nextInt(6000) + 6000;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, 10.0)
				.add(Attributes.MOVEMENT_SPEED, 0.22)
				.add(Attributes.TEMPT_RANGE, 10.0);
	}

	public static boolean checkFlamingoSpawnRules(EntityType<FlamingoEntity> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		// Spawning during world generation runs before the salt surface is laid down, so accept any solid ground (or shallow water).
		BlockState below = level.getBlockState(pos.below());
		boolean ground = !below.is(BlockTags.LEAVES) && below.isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP);
		boolean wading = isWater(level, pos) || isWater(level, pos.below());
		if (!(ground || wading) || level.getRawBrightness(pos, 0) <= 8) {
			return false;
		}
		// Outside the Salt Flats (jungles), flamingos only gather along rivers, lakes and shores.
		if (!level.getBiome(pos).is(com.dryspell.world.ModWorldgen.SALT_FLATS)) {
			return wading || isNearWater(level, pos, 6);
		}
		return true;
	}

	private static boolean isWater(ServerLevelAccessor level, BlockPos pos) {
		return level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER);
	}

	private static boolean isNearWater(ServerLevelAccessor level, BlockPos pos, int radius) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				for (int dy = -2; dy <= 0; dy++) {
					if (isWater(level, p.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz))) {
						return true;
					}
				}
			}
		}
		return false;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_ONE_LEG, false);
	}

	public boolean isOnOneLeg() {
		return this.entityData.get(DATA_ONE_LEG);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, stack -> stack.is(ModTags.Items.FLAMINGO_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8, 140) {
			@Override
			public boolean canUse() {
				return !isOnOneLeg() && super.canUse();
			}
		});
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, net.minecraft.world.entity.player.Player.class, 6.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (isOnOneLeg()) {
			getNavigation().stop();
			if (--poseTicks <= 0 || getLastHurtByMob() != null) {
				this.entityData.set(DATA_ONE_LEG, false);
			}
		} else if (!isBaby() && getNavigation().isDone() && random.nextInt(300) == 0) {
			poseTicks = 100 + random.nextInt(200);
			this.entityData.set(DATA_ONE_LEG, true);
		}

		if (!isBaby() && --featherTime <= 0) {
			spawnAtLocation(level, new ItemStack(ModItems.PINK_FEATHER));
			playSound(SoundEvents.CHICKEN_EGG, 0.6F, 1.4F);
			featherTime = this.random.nextInt(6000) + 6000;
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		this.entityData.set(DATA_ONE_LEG, false);
		return super.hurtServer(level, source, amount);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(ModTags.Items.FLAMINGO_FOOD);
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return ModEntities.FLAMINGO.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("FeatherTime", featherTime);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		featherTime = input.getIntOr("FeatherTime", 6000);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.FLAMINGO_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.FLAMINGO_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.FLAMINGO_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		playSound(SoundEvents.CHICKEN_STEP.value(), 0.15F, 0.8F);
	}

	@Override
	public int getAmbientSoundInterval() {
		return 200;
	}
}

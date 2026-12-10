package com.dryspell.entity;

import com.dryspell.registry.ModEntities;
import com.dryspell.registry.ModSounds;
import com.dryspell.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.List;

/**
 * Meerkats live in little groups. One of them always seems to be standing up on lookout.
 * When a monster comes near, the lookout chirps an alarm (sculk sensors hear it) and the whole group dives into the sand.
 * Feed one Dates to win its trust. Tamed meerkats can be posted on watch (right-click), and when they spot a monster
 * they chirp and make it glow, so you can see it coming.
 */
public class MeerkatEntity extends TamableAnimal {
	private static final EntityDataAccessor<Boolean> DATA_LOOKOUT = SynchedEntityData.defineId(MeerkatEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_HIDING = SynchedEntityData.defineId(MeerkatEntity.class, EntityDataSerializers.BOOLEAN);

	private int lookoutTicks;
	private int hideTicks;
	private int alarmCooldown;

	public MeerkatEntity(EntityType<? extends TamableAnimal> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return TamableAnimal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, 8.0)
				.add(Attributes.MOVEMENT_SPEED, 0.32)
				.add(Attributes.FOLLOW_RANGE, 16.0)
				.add(Attributes.TEMPT_RANGE, 10.0);
	}

	public static boolean checkMeerkatSpawnRules(EntityType<MeerkatEntity> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		// Same as flamingos: during world generation the sand/salt surface may not exist yet, so accept any solid ground.
		var below = level.getBlockState(pos.below());
		return !below.is(BlockTags.LEAVES) && below.isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)
				&& level.getRawBrightness(pos, 0) > 8;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_LOOKOUT, false);
		builder.define(DATA_HIDING, false);
	}

	public boolean isOnLookout() {
		return this.entityData.get(DATA_LOOKOUT) || isInSittingPose();
	}

	public boolean isHiding() {
		return this.entityData.get(DATA_HIDING);
	}

	private boolean notHiding() {
		return !isHiding();
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.5) {
			@Override
			public boolean canUse() {
				return !isTame() && notHiding() && super.canUse();
			}
		});
		this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
		this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Monster.class, 10.0F, 1.1, 1.4) {
			@Override
			public boolean canUse() {
				return !isTame() && notHiding() && super.canUse();
			}
		});
		this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(5, new TemptGoal(this, 1.0, stack -> stack.is(ModTags.Items.MEERKAT_FOOD), false));
		this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.1, 8.0F, 2.0F));
		this.goalSelector.addGoal(7, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.9) {
			@Override
			public boolean canUse() {
				return notHiding() && !isOnLookout() && super.canUse();
			}
		});
		this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide() && isHiding() && random.nextInt(20) == 0) {
			level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()),
					getX(), getY() + 0.05, getZ(), 0, 0, 0);
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (alarmCooldown > 0) {
			alarmCooldown--;
		}

		if (hideTicks > 0) {
			getNavigation().stop();
			if (--hideTicks == 0) {
				setHiding(false);
			}
			return;
		}

		// Wild meerkats take turns standing on lookout.
		if (!isTame() && !isBaby()) {
			if (lookoutTicks > 0) {
				if (--lookoutTicks == 0) {
					this.entityData.set(DATA_LOOKOUT, false);
				}
			} else if (getNavigation().isDone() && random.nextInt(400) == 0) {
				lookoutTicks = 80 + random.nextInt(120);
				this.entityData.set(DATA_LOOKOUT, true);
				getNavigation().stop();
			}
		}

		if (alarmCooldown == 0 && tickCount % 10 == 0 && (isOnLookout() || isTame())) {
			scanForDanger(level);
		}
	}

	private void scanForDanger(ServerLevel level) {
		double range = isTame() ? 16.0 : 12.0;
		List<Monster> threats = level.getEntitiesOfClass(Monster.class, getBoundingBox().inflate(range, 6.0, range),
				m -> m.isAlive() && !m.isInvisible());
		boolean playerThreat = false;
		if (threats.isEmpty() && !isTame()) {
			Player p = level.getNearestPlayer(this, 7.0);
			playerThreat = p != null && !p.isCreative() && !p.isSpectator() && !p.isShiftKeyDown()
					&& !p.getMainHandItem().is(ModTags.Items.MEERKAT_FOOD);
		}
		if (threats.isEmpty() && !playerThreat) {
			return;
		}

		alarmCooldown = isTame() ? 160 : 100;
		playSound(ModSounds.MEERKAT_ALARM, 1.5F, 0.9F + random.nextFloat() * 0.2F);
		gameEvent(GameEvent.ENTITY_ACTION);

		if (isTame()) {
			for (Monster m : threats) {
				m.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0), this);
			}
			return;
		}

		// Everyone nearby dives for cover.
		for (MeerkatEntity buddy : level.getEntitiesOfClass(MeerkatEntity.class, getBoundingBox().inflate(16.0, 4.0, 16.0),
				m -> !m.isTame())) {
			buddy.diveForCover(level);
		}
	}

	private void diveForCover(ServerLevel level) {
		if (isHiding() || !onGround() || !getBlockStateOn().is(ModTags.Blocks.SCORPION_BURROWABLE) && !getBlockStateOn().is(BlockTags.DIRT)) {
			return;
		}
		hideTicks = 100 + random.nextInt(80);
		lookoutTicks = 0;
		this.entityData.set(DATA_LOOKOUT, false);
		setHiding(true);
		getNavigation().stop();
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), getX(), getY() + 0.1, getZ(), 12, 0.2, 0.1, 0.2, 0.05);
	}

	private void setHiding(boolean hiding) {
		this.entityData.set(DATA_HIDING, hiding);
		this.goalSelector.setControlFlag(Goal.Flag.MOVE, !hiding);
		this.goalSelector.setControlFlag(Goal.Flag.JUMP, !hiding);
		this.goalSelector.setControlFlag(Goal.Flag.LOOK, !hiding);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (isHiding()) {
			hideTicks = 0;
			setHiding(false);
		}
		return super.hurtServer(level, source, amount);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!isTame() && stack.is(ModTags.Items.MEERKAT_FOOD) && !isHiding()) {
			if (level() instanceof ServerLevel) {
				stack.consume(1, player);
				if (random.nextInt(3) == 0) {
					tame(player);
					getNavigation().stop();
					setTarget(null);
					level().broadcastEntityEvent(this, (byte) 7);
				} else {
					level().broadcastEntityEvent(this, (byte) 6);
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (isTame() && isOwnedBy(player) && stack.isEmpty()) {
			if (level() instanceof ServerLevel) {
				setOrderedToSit(!isOrderedToSit());
				setInSittingPose(isOrderedToSit());
				getNavigation().stop();
				player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable(
						isOrderedToSit() ? "entity.dryspell.meerkat.on_watch" : "entity.dryspell.meerkat.off_watch"));
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(ModTags.Items.MEERKAT_FOOD);
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		MeerkatEntity baby = ModEntities.MEERKAT.create(level, EntitySpawnReason.BREEDING);
		if (baby != null && isTame() && getOwner() instanceof Player owner) {
			baby.tame(owner);
		}
		return baby;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("HideTicks", hideTicks);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		hideTicks = input.getIntOr("HideTicks", 0);
		if (hideTicks > 0) {
			setHiding(true);
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return isHiding() ? null : ModSounds.MEERKAT_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.MEERKAT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.MEERKAT_DEATH;
	}

	@Override
	public boolean isPushable() {
		return !isHiding() && super.isPushable();
	}
}

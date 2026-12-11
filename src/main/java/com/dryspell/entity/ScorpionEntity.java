package com.dryspell.entity;

import com.dryspell.registry.ModEffects;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Scorpions bury themselves in sand and wait. Only the tip of the tail pokes out, so sharp-eyed players can spot them.
 * Step too close and they burst out to ambush you. Their sting leaves you Thirsty. They hate water.
 */
public class ScorpionEntity extends Monster {
	private static final EntityDataAccessor<Boolean> DATA_BURROWED = SynchedEntityData.defineId(ScorpionEntity.class, EntityDataSerializers.BOOLEAN);
	public static final byte EVENT_STING = 61;
	public static final byte EVENT_EMERGE = 62;

	private int idleTicks;
	private int burrowCooldown = 100;
	/** client-side animation timers */
	public int stingAnimTicks;
	public int emergeAnimTicks;

	public ScorpionEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 6;
		this.setPathfindingMalus(PathType.WATER, -1.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 16.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.ATTACK_DAMAGE, 3.0)
				.add(Attributes.ARMOR, 4.0)
				.add(Attributes.FOLLOW_RANGE, 20.0);
	}

	public static boolean checkScorpionSpawnRules(EntityType<ScorpionEntity> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		if (level.getDifficulty() == Difficulty.PEACEFUL) {
			return false;
		}
		// Thunderstorms stir scorpions up: during one they come out even in broad daylight, as long as they're out in the storm.
		// Plain rain (a sandstorm without thunder) doesn't.
		if (level.getLevel().isThundering() && level.canSeeSky(pos) && level.getBiome(pos).is(ModTags.Biomes.HAS_SANDSTORMS)) {
			return Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random);
		}
		// On calm nights they're a bit shyer than other monsters.
		return Monster.checkMonsterSpawnRules(type, level, reason, pos, random)
				&& (reason != EntitySpawnReason.NATURAL || random.nextInt(2) == 0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_BURROWED, false);
	}

	public boolean isBurrowed() {
		return this.entityData.get(DATA_BURROWED);
	}

	public void setBurrowed(boolean burrowed) {
		this.entityData.set(DATA_BURROWED, burrowed);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, false) {
			@Override
			public boolean canUse() {
				return !isBurrowed() && super.canUse();
			}
		});
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8) {
			@Override
			public boolean canUse() {
				return !isBurrowed() && super.canUse();
			}
		});
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F) {
			@Override
			public boolean canUse() {
				return !isBurrowed() && super.canUse();
			}
		});
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				return !isBurrowed() && super.canUse();
			}
		});
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
			@Override
			public boolean canUse() {
				return !isBurrowed() && super.canUse();
			}
		});
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			if (stingAnimTicks > 0) stingAnimTicks--;
			if (emergeAnimTicks > 0) emergeAnimTicks--;
			if (isBurrowed() && random.nextInt(40) == 0) {
				BlockState below = getBlockStateOn();
				level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, below),
						getX() + (random.nextDouble() - 0.5) * 0.6, getY() + 0.05, getZ() + (random.nextDouble() - 0.5) * 0.6, 0, 0, 0);
			}
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (burrowCooldown > 0) {
			burrowCooldown--;
		}
		if (isBurrowed()) {
			getNavigation().stop();
			setDeltaMovement(getDeltaMovement().multiply(0.0, 1.0, 0.0));
			Player victim = level.getNearestPlayer(this, 4.5);
			if (victim != null && !victim.isCreative() && !victim.isSpectator() && !victim.isInWater()) {
				emerge(level);
				setTarget(victim);
				Vec3 leap = victim.position().subtract(position()).normalize().scale(0.45);
				setDeltaMovement(leap.x, 0.35, leap.z);
			} else if (isInWater() || !canBurrowHere()) {
				emerge(level);
			}
			return;
		}

		boolean idle = getTarget() == null && getNavigation().isDone() && onGround();
		if (idle && burrowCooldown == 0 && canBurrowHere()) {
			if (++idleTicks > 80 && random.nextInt(60) == 0) {
				burrow(level);
			}
		} else {
			idleTicks = 0;
		}
	}

	private boolean canBurrowHere() {
		return !isInWater() && getBlockStateOn().is(ModTags.Blocks.SCORPION_BURROWABLE);
	}

	private void burrow(ServerLevel level) {
		setBurrowed(true);
		idleTicks = 0;
		playSound(ModSounds.SCORPION_BURROW, 0.8F, 1.0F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), getX(), getY() + 0.1, getZ(), 20, 0.35, 0.1, 0.35, 0.05);
	}

	private void emerge(ServerLevel level) {
		setBurrowed(false);
		burrowCooldown = 300;
		playSound(ModSounds.SCORPION_EMERGE, 1.0F, 1.0F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), getX(), getY() + 0.2, getZ(), 30, 0.4, 0.2, 0.4, 0.1);
		level.broadcastEntityEvent(this, EVENT_EMERGE);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (isBurrowed()) {
			emerge(level);
		}
		return super.hurtServer(level, source, amount);
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof LivingEntity living && random.nextFloat() < 0.4F) {
			int seconds = level.getDifficulty() == Difficulty.HARD ? 12 : level.getDifficulty() == Difficulty.NORMAL ? 8 : 4;
			living.addEffect(new MobEffectInstance(ModEffects.THIRST, seconds * 20, 0), this);
			playSound(ModSounds.SCORPION_STING, 1.0F, 1.0F);
			level.broadcastEntityEvent(this, EVENT_STING);
		}
		return hit;
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == EVENT_STING) {
			stingAnimTicks = 10;
		} else if (id == EVENT_EMERGE) {
			emergeAnimTicks = 10;
		} else {
			super.handleEntityEvent(id);
		}
	}

	@Override
	public boolean isPushable() {
		return !isBurrowed() && super.isPushable();
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Burrowed", isBurrowed());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		setBurrowed(input.getBooleanOr("Burrowed", false));
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return isBurrowed() ? null : ModSounds.SCORPION_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.SCORPION_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.SCORPION_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		playSound(SoundEvents.SPIDER_STEP, 0.1F, 1.4F);
	}

	@Override
	public int getAmbientSoundInterval() {
		return 160;
	}
}

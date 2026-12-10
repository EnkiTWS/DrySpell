package com.dryspell.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Thirst: your hunger drains while you're parched, much faster when you sprint.
 * Wading into water, or drinking any potion, water bottle or milk, quenches it at once.
 */
public class ThirstEffect extends MobEffect {
	public ThirstEffect() {
		super(MobEffectCategory.HARMFUL, 0xD9A441);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return true;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		if (entity.isInWater()) {
			return false; // quenched: removes the effect
		}
		if (entity instanceof Player player) {
			float drain = 0.012F * (amplifier + 1);
			if (player.isSprinting()) {
				drain *= 3.0F;
			}
			player.causeFoodExhaustion(drain);
		}
		return true;
	}
}

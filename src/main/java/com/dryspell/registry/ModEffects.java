package com.dryspell.registry;

import com.dryspell.DrySpell;
import com.dryspell.effect.ThirstEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
	public static final Holder<MobEffect> THIRST = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, DrySpell.id("thirst"), new ThirstEffect());

	private ModEffects() {
	}

	public static void init() {
	}
}

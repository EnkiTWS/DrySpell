package com.dryspell.registry;

import com.dryspell.DrySpell;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	public static final SoundEvent SCORPION_AMBIENT = register("entity.scorpion.ambient");
	public static final SoundEvent SCORPION_HURT = register("entity.scorpion.hurt");
	public static final SoundEvent SCORPION_DEATH = register("entity.scorpion.death");
	public static final SoundEvent SCORPION_STING = register("entity.scorpion.sting");
	public static final SoundEvent SCORPION_BURROW = register("entity.scorpion.burrow");
	public static final SoundEvent SCORPION_EMERGE = register("entity.scorpion.emerge");
	public static final SoundEvent MEERKAT_AMBIENT = register("entity.meerkat.ambient");
	public static final SoundEvent MEERKAT_ALARM = register("entity.meerkat.alarm");
	public static final SoundEvent MEERKAT_HURT = register("entity.meerkat.hurt");
	public static final SoundEvent MEERKAT_DEATH = register("entity.meerkat.death");
	public static final SoundEvent FLAMINGO_AMBIENT = register("entity.flamingo.ambient");
	public static final SoundEvent FLAMINGO_HURT = register("entity.flamingo.hurt");
	public static final SoundEvent FLAMINGO_DEATH = register("entity.flamingo.death");
	public static final SoundEvent SANDSTORM_WIND = register("weather.sandstorm");

	private ModSounds() {
	}

	private static SoundEvent register(String name) {
		Identifier id = DrySpell.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void init() {
	}
}

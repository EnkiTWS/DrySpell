package com.dryspell.client;

import com.dryspell.registry.ModSounds;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** A looping wind that follows the storm's strength, so it fades out the moment the sandstorm does. */
public class SandstormSound extends AbstractTickableSoundInstance {
	public SandstormSound() {
		super(ModSounds.SANDSTORM_WIND, SoundSource.WEATHER, RandomSource.create());
		this.looping = true;
		this.delay = 0;
		this.relative = true;
		this.attenuation = SoundInstance.Attenuation.NONE;
		this.volume = 0.01F;
	}

	@Override
	public void tick() {
		float strength = SandstormClient.soundStrength();
		if (strength <= 0.01F) {
			stop();
			return;
		}
		this.volume = Math.min(1.0F, strength);
		this.pitch = 0.9F + strength * 0.2F;
	}
}

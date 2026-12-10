package com.dryspell.client;

import com.dryspell.registry.ModItems;
import com.dryspell.registry.ModTags;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Client side of sandstorms: when it "rains" over a desert, sand blows sideways, the wind howls
 * and a thick tan haze closes in. Wearing a Dust Veil keeps most of the haze out of your eyes.
 */
public final class SandstormClient {
	private static final DustParticleOptions SAND = new DustParticleOptions(0xD9B77E, 1.6F);
	private static final DustParticleOptions DARK_SAND = new DustParticleOptions(0xB8925A, 1.2F);

	private static float intensity;
	private static float previousIntensity;
	private static boolean veiled;
	private static SandstormSound windSound;

	private SandstormClient() {
	}

	/** 0..1, how loud the wind should be right now (no veil muffling for sound). */
	public static float soundStrength() {
		return intensity;
	}

	/** 0..1, how thick the sandstorm haze should be right now. */
	public static float fogStrength(float partialTick) {
		float i = Mth.lerp(partialTick, previousIntensity, intensity);
		return veiled ? i * 0.3F : i;
	}

	public static void tick(Minecraft mc) {
		previousIntensity = intensity;
		Level level = mc.level;
		Entity camera = mc.getCameraEntity();
		if (level == null || camera == null) {
			intensity = 0.0F;
			return;
		}
		BlockPos pos = BlockPos.containing(camera.getEyePosition());
		float target = 0.0F;
		if (level.getBiome(pos).is(ModTags.Biomes.HAS_SANDSTORMS)) {
			target = level.getRainLevel(1.0F);
			if (!level.canSeeSky(pos)) {
				target *= 0.35F; // sheltered
			}
		}
		// Builds up gradually, but dies away quickly once you're out of the storm (or it ends).
		intensity += (target - intensity) * (target > intensity ? 0.03F : 0.12F);
		if (intensity < 0.01F) {
			intensity = 0.0F;
		}
		veiled = camera instanceof LivingEntity living && living.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.DUST_VEIL);

		if (intensity <= 0.0F || mc.isPaused()) {
			return;
		}

		RandomSource random = level.getRandom();
		// Wind direction drifts slowly over the day.
		float angle = (level.getGameTime() % 24000L) / 24000.0F * Mth.TWO_PI;
		Vec3 wind = new Vec3(Mth.cos(angle), 0.0, Mth.sin(angle));
		int count = (int) (intensity * 18);
		for (int i = 0; i < count; i++) {
			double x = camera.getX() + (random.nextDouble() - 0.5) * 24 - wind.x * 8;
			double y = camera.getY() + random.nextDouble() * 6 - 1;
			double z = camera.getZ() + (random.nextDouble() - 0.5) * 24 - wind.z * 8;
			if (!level.canSeeSky(BlockPos.containing(x, y, z))) {
				continue;
			}
			double speed = 5.0 + random.nextDouble() * 4.0;
			level.addParticle(random.nextInt(3) == 0 ? DARK_SAND : SAND, x, y, z,
					wind.x * speed, (random.nextDouble() - 0.4) * 0.6, wind.z * speed);
		}

		if (windSound == null || windSound.isStopped()) {
			windSound = new SandstormSound();
			mc.getSoundManager().play(windSound);
		}
	}
}

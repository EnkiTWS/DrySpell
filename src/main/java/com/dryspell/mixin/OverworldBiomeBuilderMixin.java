package com.dryspell.mixin;

import com.dryspell.world.ModWorldgen;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/**
 * Carves the Salt Flats out of the flattest, driest deserts: where the climate says "desert",
 * erosion is high (flat land) and humidity is at its lowest, the Salt Flats generate instead.
 */
@Mixin(OverworldBiomeBuilder.class)
public abstract class OverworldBiomeBuilderMixin {
	private static final long FLAT_EROSION = Climate.quantizeCoord(0.05F);
	private static final long DRIEST_HUMIDITY = Climate.quantizeCoord(0.1F);

	@Inject(method = "addSurfaceBiome", at = @At("HEAD"), cancellable = true)
	private void dryspell$saltFlats(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> output,
			Climate.Parameter temperature, Climate.Parameter humidity, Climate.Parameter continentalness,
			Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome, CallbackInfo ci) {
		if (biome == Biomes.DESERT && erosion.min() >= FLAT_EROSION && humidity.max() <= DRIEST_HUMIDITY) {
			ResourceKey<Biome> saltFlats = ModWorldgen.SALT_FLATS;
			output.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(0.0F), weirdness, offset), saltFlats));
			output.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.0F), weirdness, offset), saltFlats));
			ci.cancel();
		}
	}
}

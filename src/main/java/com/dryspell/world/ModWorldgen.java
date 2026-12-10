package com.dryspell.world;

import com.dryspell.DrySpell;
import com.dryspell.registry.ModTags;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class ModWorldgen {
	public static final ResourceKey<Biome> SALT_FLATS = ResourceKey.create(Registries.BIOME, DrySpell.id("salt_flats"));
	public static final ResourceKey<PlacedFeature> OASIS = ResourceKey.create(Registries.PLACED_FEATURE, DrySpell.id("oasis"));
	public static final ResourceKey<PlacedFeature> JUNGLE_FLAMINGOS = ResourceKey.create(Registries.PLACED_FEATURE, DrySpell.id("jungle_flamingos"));

	private ModWorldgen() {
	}

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, DrySpell.id("salt_flats_surface"), SaltFlatsSurfaceFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, DrySpell.id("brine_pool"), BrinePoolFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, DrySpell.id("palm_tree"), PalmTreeFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, DrySpell.id("coastal_palm"), CoastalPalmFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, DrySpell.id("oasis"), OasisFeature.CODEC);

		Registry.register(BuiltInRegistries.FEATURE_TYPE, DrySpell.id("salt_flats_animals"), SaltFlatsAnimalsFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, DrySpell.id("water_flamingos"), WaterFlamingosFeature.CODEC);

		BiomeModifications.addFeature(BiomeSelectors.tag(ModTags.Biomes.HAS_OASES), GenerationStep.Decoration.LAKES, OASIS);
		BiomeModifications.addFeature(BiomeSelectors.tag(ModTags.Biomes.HAS_COASTAL_PALMS), GenerationStep.Decoration.VEGETAL_DECORATION,
				net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, DrySpell.id("coastal_palms")));
		BiomeModifications.addFeature(BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_JUNGLE), GenerationStep.Decoration.TOP_LAYER_MODIFICATION, JUNGLE_FLAMINGOS);
	}
}

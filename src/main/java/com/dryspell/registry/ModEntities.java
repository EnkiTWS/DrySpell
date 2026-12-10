package com.dryspell.registry;

import com.dryspell.DrySpell;
import com.dryspell.entity.FlamingoEntity;
import com.dryspell.entity.MeerkatEntity;
import com.dryspell.entity.ScorpionEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ModEntities {
	public static final EntityType<ScorpionEntity> SCORPION = register("scorpion",
			FabricEntityType.Builder.createMob(ScorpionEntity::new, MobCategory.MONSTER, mob -> mob
					.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ScorpionEntity::checkScorpionSpawnRules)
					.defaultAttributes(ScorpionEntity::createAttributes))
					.sized(1.1F, 0.55F).eyeHeight(0.4F).clientTrackingRange(8));
	public static final EntityType<MeerkatEntity> MEERKAT = register("meerkat",
			FabricEntityType.Builder.createMob(MeerkatEntity::new, MobCategory.CREATURE, mob -> mob
					.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MeerkatEntity::checkMeerkatSpawnRules)
					.defaultAttributes(MeerkatEntity::createAttributes))
					.sized(0.45F, 0.6F).eyeHeight(0.5F).clientTrackingRange(10));
	public static final EntityType<FlamingoEntity> FLAMINGO = register("flamingo",
			FabricEntityType.Builder.createMob(FlamingoEntity::new, MobCategory.CREATURE, mob -> mob
					.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, FlamingoEntity::checkFlamingoSpawnRules)
					.defaultAttributes(FlamingoEntity::createAttributes))
					.sized(0.6F, 1.8F).eyeHeight(1.65F).clientTrackingRange(10));

	private ModEntities() {
	}

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, DrySpell.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		BiomeModifications.addSpawn(BiomeSelectors.tag(ModTags.Biomes.SPAWNS_SCORPIONS), MobCategory.MONSTER, SCORPION, 80, 1, 3);
		BiomeModifications.addSpawn(BiomeSelectors.tag(ModTags.Biomes.SPAWNS_MEERKATS), MobCategory.CREATURE, MEERKAT, 6, 3, 5);
		// Flamingos also live in jungles, but only near water (see FlamingoEntity's spawn rules).
		BiomeModifications.addSpawn(BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_JUNGLE), MobCategory.CREATURE, FLAMINGO, 5, 3, 4);
	}
}

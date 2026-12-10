package com.dryspell.registry;

import com.dryspell.DrySpell;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public final class ModTags {
	private ModTags() {
	}

	public static final class Items {
		public static final TagKey<Item> DRYABLE_MEATS = TagKey.create(Registries.ITEM, DrySpell.id("dryable_meats"));
		public static final TagKey<Item> MEERKAT_FOOD = TagKey.create(Registries.ITEM, DrySpell.id("meerkat_food"));
		public static final TagKey<Item> FLAMINGO_FOOD = TagKey.create(Registries.ITEM, DrySpell.id("flamingo_food"));
		public static final TagKey<Item> PALM_LOGS = TagKey.create(Registries.ITEM, DrySpell.id("palm_logs"));
	}

	public static final class Blocks {
		public static final TagKey<Block> SCORPION_BURROWABLE = TagKey.create(Registries.BLOCK, DrySpell.id("scorpion_burrowable"));
		public static final TagKey<Block> PALM_LOGS = TagKey.create(Registries.BLOCK, DrySpell.id("palm_logs"));
		public static final TagKey<Block> SALT_DISSOLVES = TagKey.create(Registries.BLOCK, DrySpell.id("salt_dissolves"));
	}

	public static final class Biomes {
		public static final TagKey<Biome> HAS_SANDSTORMS = TagKey.create(Registries.BIOME, DrySpell.id("has_sandstorms"));
		public static final TagKey<Biome> SPAWNS_SCORPIONS = TagKey.create(Registries.BIOME, DrySpell.id("spawns_scorpions"));
		public static final TagKey<Biome> SPAWNS_MEERKATS = TagKey.create(Registries.BIOME, DrySpell.id("spawns_meerkats"));
		public static final TagKey<Biome> HAS_OASES = TagKey.create(Registries.BIOME, DrySpell.id("has_oases"));
		/** Biomes where palms may line the shore (the feature itself checks for water and warmth). */
		public static final TagKey<Biome> HAS_COASTAL_PALMS = TagKey.create(Registries.BIOME, DrySpell.id("has_coastal_palms"));
		/** Seas warm enough for palms on their shores and islands. */
		public static final TagKey<Biome> WARM_OCEANS = TagKey.create(Registries.BIOME, DrySpell.id("warm_oceans"));
	}
}

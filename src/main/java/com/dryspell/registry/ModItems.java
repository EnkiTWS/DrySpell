package com.dryspell.registry;

import com.dryspell.DrySpell;
import com.dryspell.item.SaltItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ModItems {
	public static final List<Item> TAB_ORDER = new ArrayList<>();

	public static final ResourceKey<EquipmentAsset> DUST_VEIL_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, DrySpell.id("dust_veil"));

	public static final Item SALT = register("salt", SaltItem::new, new Item.Properties());
	public static final Item CARAPACE_SHARD = register("carapace_shard", Item::new, new Item.Properties());
	public static final Item SCORPION_STINGER = register("scorpion_stinger", Item::new, new Item.Properties());
	public static final Item PINK_FEATHER = register("pink_feather", Item::new, new Item.Properties());
	public static final Item DATES = register("dates", Item::new, new Item.Properties().compostable(compost("medium"))
			.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).build()));
	public static final Item JERKY = register("jerky", Item::new, new Item.Properties()
			.food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).build(),
					Consumables.defaultFood().consumeSeconds(0.8F)
							.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ModEffects.THIRST, 200, 0), 0.25F))
							.build()));
	public static final Item DUST_VEIL = register("dust_veil", Item::new, new Item.Properties()
			.stacksTo(1).durability(165)
			.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
					.setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER).setAsset(DUST_VEIL_ASSET).setDamageOnHurt(true).build())
			.repairable(CARAPACE_SHARD));
	public static final Item BRINE_POTTERY_SHERD = register("brine_pottery_sherd", Item::new, new Item.Properties()
			.rarity(Rarity.UNCOMMON).potPattern(ResourceKey.create(Registries.DECORATED_POT_PATTERN, DrySpell.id("brine"))));
	public static final Item CARAVAN_POTTERY_SHERD = register("caravan_pottery_sherd", Item::new, new Item.Properties()
			.rarity(Rarity.UNCOMMON).potPattern(ResourceKey.create(Registries.DECORATED_POT_PATTERN, DrySpell.id("caravan"))));

	public static final Item SCORPION_SPAWN_EGG = register("scorpion_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(ModEntities.SCORPION));
	public static final Item MEERKAT_SPAWN_EGG = register("meerkat_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(ModEntities.MEERKAT));
	public static final Item FLAMINGO_SPAWN_EGG = register("flamingo_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(ModEntities.FLAMINGO));

	public static final Item PALM_DOOR = register("palm_door", p -> new DoubleHighBlockItem(ModBlocks.PALM_DOOR, p.useBlockDescriptionPrefix()), new Item.Properties().cookingFuel(fuel("time_wood_blocks")));

	public static final ResourceKey<CreativeModeTab> TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, DrySpell.id("dry_spell"));

	private ModItems() {
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, DrySpell.id(name));
		Item item = factory.apply(properties.setId(key));
		if (item instanceof BlockItem blockItem) {
			blockItem.registerBlocks(Item.BY_BLOCK, item);
		}
		Registry.register(BuiltInRegistries.ITEM, key, item);
		return item;
	}

	private static ResourceKey<ContextIntProvider> fuel(String name) {
		return ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, Identifier.withDefaultNamespace("cooking/" + name));
	}

	private static ResourceKey<ContextIntProvider> compost(String name) {
		return ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, Identifier.withDefaultNamespace("compostable/" + name));
	}

	private static final List<Item> BLOCK_ITEMS = new ArrayList<>();

	public static void init() {
		for (Block block : ModBlocks.WITH_ITEMS) {
			String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
			Item.Properties props = new Item.Properties();
			if (name.startsWith("palm_") || name.contains("_palm_")) {
				if (name.endsWith("_slab")) props.cookingFuel(fuel("time_wood_slabs"));
				else if (name.endsWith("_fronds")) props.compostable(compost("low"));
				else if (name.endsWith("_sapling")) props.compostable(compost("low")).cookingFuel(fuel("time_wood_items_small"));
				else if (name.endsWith("_button")) props.cookingFuel(fuel("time_wood_items_small"));
				else props.cookingFuel(fuel("time_wood_blocks"));
			}
			if (block == ModBlocks.DRYING_RACK) props.cookingFuel(fuel("time_wood_blocks"));
			BLOCK_ITEMS.add(register(name, p -> new BlockItem(block, p.useBlockDescriptionPrefix()), props));
		}

		TAB_ORDER.addAll(BLOCK_ITEMS);
		// keep the door next to the rest of the palm set
		int idx = TAB_ORDER.indexOf(ModBlocks.PALM_FENCE_GATE.asItem());
		TAB_ORDER.add(idx + 1, PALM_DOOR);
		TAB_ORDER.addAll(List.of(SALT, CARAPACE_SHARD, SCORPION_STINGER, PINK_FEATHER, DATES, JERKY, DUST_VEIL,
				BRINE_POTTERY_SHERD, CARAVAN_POTTERY_SHERD, SCORPION_SPAWN_EGG, MEERKAT_SPAWN_EGG, FLAMINGO_SPAWN_EGG));

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB, FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.dryspell.dry_spell"))
				.icon(() -> new ItemStack(ModBlocks.HALITE_CLUSTER))
				.build());
		CreativeModeTabEvents.modifyOutputEvent(TAB).register(output -> TAB_ORDER.forEach(output::accept));
	}
}

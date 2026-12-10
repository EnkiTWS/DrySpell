package com.dryspell;

import com.dryspell.registry.ModBlocks;
import com.dryspell.registry.ModEffects;
import com.dryspell.registry.ModEntities;
import com.dryspell.registry.ModItems;
import com.dryspell.registry.ModSounds;
import com.dryspell.world.ModWorldgen;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DrySpell implements ModInitializer {
	public static final String MOD_ID = "dryspell";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModSounds.init();
		ModEffects.init();
		ModBlocks.init();
		ModEntities.init();
		ModItems.init();
		ModWorldgen.init();
		SandstormEvents.init();

		BlockTransformerHelper.registerStripping(ModBlocks.PALM_LOG, ModBlocks.STRIPPED_PALM_LOG);
		BlockTransformerHelper.registerStripping(ModBlocks.PALM_WOOD, ModBlocks.STRIPPED_PALM_WOOD);

		FlammableBlockRegistry flammable = FlammableBlockRegistry.getDefaultInstance();
		for (Block b : new Block[]{ModBlocks.PALM_LOG, ModBlocks.PALM_WOOD, ModBlocks.STRIPPED_PALM_LOG, ModBlocks.STRIPPED_PALM_WOOD}) {
			flammable.add(b, 5, 5);
		}
		for (Block b : new Block[]{ModBlocks.PALM_PLANKS, ModBlocks.PALM_STAIRS, ModBlocks.PALM_SLAB, ModBlocks.PALM_FENCE, ModBlocks.PALM_FENCE_GATE, ModBlocks.DRYING_RACK}) {
			flammable.add(b, 5, 20);
		}
		flammable.add(ModBlocks.PALM_FRONDS, 30, 60);

		// Any drink (water bottles and potions) quenches Thirst. Milk already clears everything.
		DefaultItemComponentEvents.MODIFY.register(context -> context.modify(Items.POTION, builder ->
				builder.set(DataComponents.CONSUMABLE, Consumables.defaultDrink()
						.onConsume(new RemoveStatusEffectsConsumeEffect(HolderSet.direct(ModEffects.THIRST)))
						.build())));

		LOGGER.info("Dry Spell loaded. Stay hydrated!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}

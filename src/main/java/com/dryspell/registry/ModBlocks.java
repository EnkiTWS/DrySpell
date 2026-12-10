package com.dryspell.registry;

import com.dryspell.DrySpell;
import com.dryspell.block.DryingRackBlock;
import com.dryspell.block.PalmSaplingBlock;
import com.dryspell.block.SaltCrustBlock;
import com.dryspell.block.SundialBlock;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ModBlocks {
	/** Every block that gets a normal BlockItem, in creative-tab order. */
	public static final List<Block> WITH_ITEMS = new ArrayList<>();

	public static final BlockSetType PALM_SET = BlockSetTypeBuilder.copyOf(BlockSetType.OAK).register(DrySpell.id("palm"));
	public static final WoodType PALM_WOOD_TYPE = WoodTypeBuilder.copyOf(WoodType.OAK).register(DrySpell.id("palm"), PALM_SET);

	// ---- Salt ----
	public static final Block SALT_CRUST = register("salt_crust", SaltCrustBlock::new,
			props().mapColor(MapColor.SNOW).strength(0.6F).sound(SoundType.CALCITE));
	public static final Block ROCK_SALT = register("rock_salt", Block::new, rockSalt());
	public static final Block ROCK_SALT_STAIRS = stairs("rock_salt_stairs", ROCK_SALT, rockSalt());
	public static final Block ROCK_SALT_SLAB = register("rock_salt_slab", SlabBlock::new, rockSalt());
	public static final Block ROCK_SALT_WALL = register("rock_salt_wall", WallBlock::new, rockSalt().forceSolidOn());
	public static final Block POLISHED_ROCK_SALT = register("polished_rock_salt", Block::new, rockSalt());
	public static final Block POLISHED_ROCK_SALT_STAIRS = stairs("polished_rock_salt_stairs", POLISHED_ROCK_SALT, rockSalt());
	public static final Block POLISHED_ROCK_SALT_SLAB = register("polished_rock_salt_slab", SlabBlock::new, rockSalt());
	public static final Block POLISHED_ROCK_SALT_WALL = register("polished_rock_salt_wall", WallBlock::new, rockSalt().forceSolidOn());
	public static final Block ROCK_SALT_BRICKS = register("rock_salt_bricks", Block::new, rockSalt());
	public static final Block ROCK_SALT_BRICK_STAIRS = stairs("rock_salt_brick_stairs", ROCK_SALT_BRICKS, rockSalt());
	public static final Block ROCK_SALT_BRICK_SLAB = register("rock_salt_brick_slab", SlabBlock::new, rockSalt());
	public static final Block ROCK_SALT_BRICK_WALL = register("rock_salt_brick_wall", WallBlock::new, rockSalt().forceSolidOn());
	public static final Block CHISELED_ROCK_SALT = register("chiseled_rock_salt", Block::new, rockSalt());
	public static final Block HALITE_CLUSTER = register("halite_cluster", p -> new AmethystClusterBlock(7.0F, 3.0F, p),
			props().mapColor(MapColor.TERRACOTTA_WHITE).forceSolidOn().noOcclusion().sound(SoundType.AMETHYST_CLUSTER)
					.strength(1.5F).lightLevel(s -> 5).pushReaction(PushReaction.POPPED));
	public static final Block SALT_LAMP = register("salt_lamp", Block::new,
			props().mapColor(MapColor.COLOR_ORANGE).strength(1.2F).sound(SoundType.CALCITE).lightLevel(s -> 13)
					.requiresCorrectToolForDrops());

	// ---- Sandstone bricks ----
	public static final Block SANDSTONE_BRICKS = register("sandstone_bricks", Block::new, sandstone(MapColor.SAND));
	public static final Block SANDSTONE_BRICK_STAIRS = stairs("sandstone_brick_stairs", SANDSTONE_BRICKS, sandstone(MapColor.SAND));
	public static final Block SANDSTONE_BRICK_SLAB = register("sandstone_brick_slab", SlabBlock::new, sandstone(MapColor.SAND));
	public static final Block SANDSTONE_BRICK_WALL = register("sandstone_brick_wall", WallBlock::new, sandstone(MapColor.SAND).forceSolidOn());
	public static final Block RED_SANDSTONE_BRICKS = register("red_sandstone_bricks", Block::new, sandstone(MapColor.COLOR_ORANGE));
	public static final Block RED_SANDSTONE_BRICK_STAIRS = stairs("red_sandstone_brick_stairs", RED_SANDSTONE_BRICKS, sandstone(MapColor.COLOR_ORANGE));
	public static final Block RED_SANDSTONE_BRICK_SLAB = register("red_sandstone_brick_slab", SlabBlock::new, sandstone(MapColor.COLOR_ORANGE));
	public static final Block RED_SANDSTONE_BRICK_WALL = register("red_sandstone_brick_wall", WallBlock::new, sandstone(MapColor.COLOR_ORANGE).forceSolidOn());

	// ---- Palm wood ----
	public static final Block PALM_LOG = register("palm_log", RotatedPillarBlock::new, log(MapColor.TERRACOTTA_BROWN));
	public static final Block PALM_WOOD = register("palm_wood", RotatedPillarBlock::new, log(MapColor.TERRACOTTA_BROWN));
	public static final Block STRIPPED_PALM_LOG = register("stripped_palm_log", RotatedPillarBlock::new, log(MapColor.SAND));
	public static final Block STRIPPED_PALM_WOOD = register("stripped_palm_wood", RotatedPillarBlock::new, log(MapColor.SAND));
	public static final Block PALM_PLANKS = register("palm_planks", Block::new, planks());
	public static final Block PALM_STAIRS = stairs("palm_stairs", PALM_PLANKS, planks());
	public static final Block PALM_SLAB = register("palm_slab", SlabBlock::new, planks());
	public static final Block PALM_FENCE = register("palm_fence", FenceBlock::new, planks().forceSolidOn());
	public static final Block PALM_FENCE_GATE = register("palm_fence_gate", p -> new FenceGateBlock(PALM_WOOD_TYPE, p), planks().forceSolidOn());
	public static final Block PALM_DOOR = register("palm_door", p -> new DoorBlock(PALM_SET, p) {},
			props().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
					.ignitedByLava().pushReaction(PushReaction.POPPED), false);
	public static final Block PALM_TRAPDOOR = register("palm_trapdoor", p -> new TrapDoorBlock(PALM_SET, p) {},
			props().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
					.isValidSpawn((s, l, pos, t) -> false).ignitedByLava());
	public static final Block PALM_BUTTON = register("palm_button", p -> new ButtonBlock(PALM_SET, 30, p) {},
			props().noCollision().strength(0.5F).pushReaction(PushReaction.POPPED));
	public static final Block PALM_PRESSURE_PLATE = register("palm_pressure_plate", p -> new PressurePlateBlock(PALM_SET, p) {},
			props().mapColor(MapColor.SAND).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5F)
					.ignitedByLava().pushReaction(PushReaction.POPPED));
	public static final Block PALM_FRONDS = register("palm_fronds",
			p -> new UntintedParticleLeavesBlock(0.02F, ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0x6E9A2E),
					AmbientLeavesBlockSoundPlayer.noAmbientSound(), p),
			props().mapColor(MapColor.PLANT).strength(0.2F).randomTicks().sound(SoundType.GRASS).noOcclusion()
					.isValidSpawn((s, l, pos, t) -> false).isSuffocating((s, l, pos) -> false)
					.isViewBlocking((s, l, pos, b) -> false).ignitedByLava().pushReaction(PushReaction.POPPED)
					.isRedstoneConductor((s, l, pos) -> false));
	public static final Block PALM_SAPLING = register("palm_sapling", PalmSaplingBlock::new,
			props().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
					.pushReaction(PushReaction.POPPED));

	// ---- Utility ----
	public static final Block DRYING_RACK = register("drying_rack", DryingRackBlock::new,
			props().mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD).noOcclusion().ignitedByLava());
	public static final Block SUNDIAL = register("sundial", SundialBlock::new,
			props().mapColor(MapColor.SAND).strength(0.8F).sound(SoundType.STONE).requiresCorrectToolForDrops());

	private ModBlocks() {
	}

	private static BlockBehaviour.Properties props() {
		return BlockBehaviour.Properties.of();
	}

	private static BlockBehaviour.Properties rockSalt() {
		return props().mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASEDRUM)
				.requiresCorrectToolForDrops().strength(1.25F, 4.0F).sound(SoundType.CALCITE);
	}

	private static BlockBehaviour.Properties sandstone(MapColor color) {
		return props().mapColor(color).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8F);
	}

	private static BlockBehaviour.Properties log(MapColor color) {
		return props().mapColor(color).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava();
	}

	private static BlockBehaviour.Properties planks() {
		return props().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava();
	}

	private static Block stairs(String name, Block base, BlockBehaviour.Properties p) {
		return register(name, props -> new StairBlock(base.defaultBlockState(), props) {}, p);
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties p) {
		return register(name, factory, p, true);
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties p, boolean normalItem) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DrySpell.id(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(p.setId(key)));
		if (normalItem) {
			WITH_ITEMS.add(block);
		}
		return block;
	}

	public static void init() {
		// class load registers everything
	}
}

package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;

/** Legno di salice: set completo, foglie, arboscello, tralci. */
public final class Salice {
	public static Block TRALCI;
	private static final List<Item> COSTRUZIONE = new ArrayList<>();
	private static final List<Item> NATURA = new ArrayList<>();

	private Salice() {
	}

	private static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath("riccos", s);
	}

	private static Block blocco(String nome, Function<BlockBehaviour.Properties, Block> f, BlockBehaviour.Properties p, List<Item> tab) {
		Identifier i = id(nome);
		Block b = Registry.register(BuiltInRegistries.BLOCK, i, f.apply(p.setId(ResourceKey.create(Registries.BLOCK, i))));
		if (tab != null) tab.add(Registry.register(BuiltInRegistries.ITEM, i,
			new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).useBlockDescriptionPrefix())));
		return b;
	}

	private static BlockBehaviour.Properties come(Block b) {
		return BlockBehaviour.Properties.ofFullCopy(b);
	}

	public static void registra() {
		WoodType legno = new WoodType("willow", BlockSetType.DEFAULT_WOOD);
		BlockSetType set = BlockSetType.DEFAULT_WOOD;
		Block log = blocco("willow_log", RotatedPillarBlock::new, come(Blocks.OAK_LOG), COSTRUZIONE);
		Block wood = blocco("willow_wood", RotatedPillarBlock::new, come(Blocks.OAK_WOOD), COSTRUZIONE);
		Block slog = blocco("stripped_willow_log", RotatedPillarBlock::new, come(Blocks.STRIPPED_OAK_LOG), COSTRUZIONE);
		Block swood = blocco("stripped_willow_wood", RotatedPillarBlock::new, come(Blocks.STRIPPED_OAK_WOOD), COSTRUZIONE);
		Block planks = blocco("willow_planks", Block::new, come(Blocks.OAK_PLANKS), COSTRUZIONE);
		blocco("willow_stairs", p -> new StairBlock(planks.defaultBlockState(), p) {}, come(Blocks.OAK_STAIRS), COSTRUZIONE);
		blocco("willow_slab", SlabBlock::new, come(Blocks.OAK_SLAB), COSTRUZIONE);
		blocco("willow_fence", FenceBlock::new, come(Blocks.OAK_FENCE), COSTRUZIONE);
		blocco("willow_fence_gate", p -> new FenceGateBlock(legno, p), come(Blocks.OAK_FENCE_GATE), COSTRUZIONE);
		Block door = blocco("willow_door", p -> new DoorBlock(set, p) {}, come(Blocks.OAK_DOOR), null);
		COSTRUZIONE.add(Registry.register(BuiltInRegistries.ITEM, id("willow_door"), new net.minecraft.world.item.DoubleHighBlockItem(door,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("willow_door"))).useBlockDescriptionPrefix())));
		blocco("willow_trapdoor", p -> new TrapDoorBlock(set, p) {}, come(Blocks.OAK_TRAPDOOR), COSTRUZIONE);
		blocco("willow_button", p -> new ButtonBlock(set, 30, p) {}, come(Blocks.OAK_BUTTON), COSTRUZIONE);
		blocco("willow_pressure_plate", p -> new PressurePlateBlock(set, p) {}, come(Blocks.OAK_PRESSURE_PLATE), COSTRUZIONE);
		Block sign = blocco("willow_sign", p -> new StandingSignBlock(legno, p), come(Blocks.OAK_SIGN), null);
		Block wsign = blocco("willow_wall_sign", p -> new WallSignBlock(legno, p), come(Blocks.OAK_WALL_SIGN).overrideLootTable(sign.getLootTable()), null);
		COSTRUZIONE.add(Registry.register(BuiltInRegistries.ITEM, id("willow_sign"), new StandingAndWallBlockItem(sign, wsign, Direction.DOWN,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("willow_sign"))).stacksTo(16).useBlockDescriptionPrefix())));
		Block hsign = blocco("willow_hanging_sign", p -> new CeilingHangingSignBlock(legno, p), come(Blocks.OAK_HANGING_SIGN), null);
		Block whsign = blocco("willow_wall_hanging_sign", p -> new WallHangingSignBlock(legno, p), come(Blocks.OAK_WALL_HANGING_SIGN).overrideLootTable(hsign.getLootTable()), null);
		COSTRUZIONE.add(Registry.register(BuiltInRegistries.ITEM, id("willow_hanging_sign"), new HangingSignItem(hsign, whsign,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("willow_hanging_sign"))).stacksTo(16).useBlockDescriptionPrefix())));
		Block shelf = blocco("willow_shelf", ShelfBlock::new, come(Blocks.OAK_SHELF), COSTRUZIONE);
		Block leaves = blocco("willow_leaves", p -> new UntintedParticleLeavesBlock(0.01F, net.minecraft.core.particles.ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFF4E6E22), java.util.Optional.empty(), p), come(Blocks.OAK_LEAVES), NATURA);
		ResourceKey<net.minecraft.world.level.levelgen.feature.Feature> albero = ResourceKey.create(Registries.FEATURE, id("willow"));
		TreeGrower grower = new TreeGrower(WeightedList.of(albero), WeightedList.of(), WeightedList.of(albero), albero);
		blocco("willow_sapling", p -> new SaplingBlock(grower, p) {}, come(Blocks.OAK_SAPLING), NATURA);
		TRALCI = blocco("willow_fronds", TralciBlock::new, come(Blocks.VINE), NATURA);

		((FabricBlockEntityType) BlockEntityTypes.SIGN).addValidBlock(sign);
		((FabricBlockEntityType) BlockEntityTypes.SIGN).addValidBlock(wsign);
		((FabricBlockEntityType) BlockEntityTypes.HANGING_SIGN).addValidBlock(hsign);
		((FabricBlockEntityType) BlockEntityTypes.HANGING_SIGN).addValidBlock(whsign);
		((FabricBlockEntityType) BlockEntityTypes.SHELF).addValidBlock(shelf);

		FireBlock fuoco = (FireBlock) Blocks.FIRE;
		for (Block b : List.of(log, wood, slog, swood)) fuoco.setFlammable(b, 5, 5);
		fuoco.setFlammable(planks, 5, 20);
		fuoco.setFlammable(leaves, 30, 60);
		fuoco.setFlammable(TRALCI, 15, 100);

		TralciDecorator.TIPO = Registry.register(BuiltInRegistries.TREE_DECORATOR_TYPE, id("tralci"),
			new net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<>(TralciDecorator.CODEC));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(out -> COSTRUZIONE.forEach(out::accept));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(out -> NATURA.forEach(out::accept));
	}
}

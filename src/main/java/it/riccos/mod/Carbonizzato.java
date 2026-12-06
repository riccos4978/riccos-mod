package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

/** Legno carbonizzato: si ottiene cuocendo qualsiasi tronco nel forno da vasaio. Non brucia. */
public final class Carbonizzato {
	private static final List<Item> TAB = new ArrayList<>();

	private Carbonizzato() {
	}

	private static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath("riccos", s);
	}

	private static Block blocco(String nome, Function<BlockBehaviour.Properties, Block> f, Block base, boolean item) {
		Identifier i = id(nome);
		Block b = Registry.register(BuiltInRegistries.BLOCK, i, f.apply(BlockBehaviour.Properties.ofFullCopy(base)
			.mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).ignitedByLava().setId(ResourceKey.create(Registries.BLOCK, i))));
		if (item) TAB.add(Registry.register(BuiltInRegistries.ITEM, i,
			new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).useBlockDescriptionPrefix())));
		return b;
	}

	public static void registra() {
		WoodType legno = new WoodType("charcoal", BlockSetType.DEFAULT_WOOD);
		BlockSetType set = BlockSetType.DEFAULT_WOOD;
		blocco("charcoal_log", RotatedPillarBlock::new, Blocks.OAK_LOG, true);
		blocco("charcoal_wood", RotatedPillarBlock::new, Blocks.OAK_WOOD, true);
		Block planks = blocco("charcoal_planks", Block::new, Blocks.OAK_PLANKS, true);
		blocco("charcoal_stairs", p -> new StairBlock(planks.defaultBlockState(), p) {}, Blocks.OAK_STAIRS, true);
		blocco("charcoal_slab", SlabBlock::new, Blocks.OAK_SLAB, true);
		blocco("charcoal_fence", FenceBlock::new, Blocks.OAK_FENCE, true);
		blocco("charcoal_fence_gate", p -> new FenceGateBlock(legno, p), Blocks.OAK_FENCE_GATE, true);
		Block door = blocco("charcoal_door", p -> new DoorBlock(set, p) {}, Blocks.OAK_DOOR, false);
		TAB.add(Registry.register(BuiltInRegistries.ITEM, id("charcoal_door"), new DoubleHighBlockItem(door,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("charcoal_door"))).useBlockDescriptionPrefix())));
		blocco("charcoal_trapdoor", p -> new TrapDoorBlock(set, p) {}, Blocks.OAK_TRAPDOOR, true);
		blocco("charcoal_button", p -> new ButtonBlock(set, 30, p) {}, Blocks.OAK_BUTTON, true);
		blocco("charcoal_pressure_plate", p -> new PressurePlateBlock(set, p) {}, Blocks.OAK_PRESSURE_PLATE, true);
		Block sign = blocco("charcoal_sign", p -> new StandingSignBlock(legno, p), Blocks.OAK_SIGN, false);
		Block wsign = Registry.register(BuiltInRegistries.BLOCK, id("charcoal_wall_sign"), new WallSignBlock(legno, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_SIGN)
			.mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).overrideLootTable(sign.getLootTable()).setId(ResourceKey.create(Registries.BLOCK, id("charcoal_wall_sign")))));
		TAB.add(Registry.register(BuiltInRegistries.ITEM, id("charcoal_sign"), new StandingAndWallBlockItem(sign, wsign, Direction.DOWN,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("charcoal_sign"))).stacksTo(16).useBlockDescriptionPrefix())));
		Block hsign = blocco("charcoal_hanging_sign", p -> new CeilingHangingSignBlock(legno, p), Blocks.OAK_HANGING_SIGN, false);
		Block whsign = Registry.register(BuiltInRegistries.BLOCK, id("charcoal_wall_hanging_sign"), new WallHangingSignBlock(legno, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_HANGING_SIGN)
			.mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).overrideLootTable(hsign.getLootTable()).setId(ResourceKey.create(Registries.BLOCK, id("charcoal_wall_hanging_sign")))));
		TAB.add(Registry.register(BuiltInRegistries.ITEM, id("charcoal_hanging_sign"), new HangingSignItem(hsign, whsign,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("charcoal_hanging_sign"))).stacksTo(16).useBlockDescriptionPrefix())));
		Block shelf = blocco("charcoal_shelf", ShelfBlock::new, Blocks.OAK_SHELF, true);
		((FabricBlockEntityType) BlockEntityTypes.SIGN).addValidBlock(sign);
		((FabricBlockEntityType) BlockEntityTypes.SIGN).addValidBlock(wsign);
		((FabricBlockEntityType) BlockEntityTypes.HANGING_SIGN).addValidBlock(hsign);
		((FabricBlockEntityType) BlockEntityTypes.HANGING_SIGN).addValidBlock(whsign);
		((FabricBlockEntityType) BlockEntityTypes.SHELF).addValidBlock(shelf);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(out -> TAB.forEach(out::accept));
	}
}

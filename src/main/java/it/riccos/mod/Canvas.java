package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

/** Cartelli di tela di Farmer's Delight (MIT): naturale e 16 colori, a terra, a parete, appesi. */
public final class Canvas {
	private static final List<Item> TAB = new ArrayList<>();

	private Canvas() {
	}

	private static Identifier id(String s) {
		return Names.id(s);
	}

	private static BlockBehaviour.Properties props(String nome, Block base) {
		return BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, id(nome)));
	}

	private static Item.Properties iprops(String nome) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(nome))).stacksTo(16).useBlockDescriptionPrefix();
	}

	/** Quattro blocchi per un tipo di legno di tela: a terra, a parete, appeso, appeso a parete. */
	private static void segno(String pre, String tex) {
		WoodType woodSet = new WoodType(tex, BlockSetType.DEFAULT_WOOD);
		Block sign = Registry.register(BuiltInRegistries.BLOCK, id(pre + "canvas_sign"), new StandingSignBlock(woodSet, props(pre + "canvas_sign", Blocks.OAK_SIGN)));
		Block wsign = Registry.register(BuiltInRegistries.BLOCK, id(pre + "canvas_wall_sign"),
			new WallSignBlock(woodSet, props(pre + "canvas_wall_sign", Blocks.OAK_WALL_SIGN).overrideLootTable(sign.getLootTable())));
		TAB.add(Registry.register(BuiltInRegistries.ITEM, id(pre + "canvas_sign"), new StandingAndWallBlockItem(sign, wsign, Direction.DOWN, iprops(pre + "canvas_sign"))));
		Block hsign = Registry.register(BuiltInRegistries.BLOCK, id(pre + "hanging_canvas_sign"), new CeilingHangingSignBlock(woodSet, props(pre + "hanging_canvas_sign", Blocks.OAK_HANGING_SIGN)));
		Block whsign = Registry.register(BuiltInRegistries.BLOCK, id(pre + "wall_hanging_canvas_sign"),
			new WallHangingSignBlock(woodSet, props(pre + "wall_hanging_canvas_sign", Blocks.OAK_WALL_HANGING_SIGN).overrideLootTable(hsign.getLootTable())));
		TAB.add(Registry.register(BuiltInRegistries.ITEM, id(pre + "hanging_canvas_sign"), new HangingSignItem(hsign, whsign, iprops(pre + "hanging_canvas_sign"))));
		((FabricBlockEntityType) BlockEntityTypes.SIGN).addValidBlock(sign);
		((FabricBlockEntityType) BlockEntityTypes.SIGN).addValidBlock(wsign);
		((FabricBlockEntityType) BlockEntityTypes.HANGING_SIGN).addValidBlock(hsign);
		((FabricBlockEntityType) BlockEntityTypes.HANGING_SIGN).addValidBlock(whsign);
	}

	public static void register() {
		segno("", "canvas");
		segno("white_", "canvas_white");
		segno("orange_", "canvas_orange");
		segno("magenta_", "canvas_magenta");
		segno("light_blue_", "canvas_light_blue");
		segno("yellow_", "canvas_yellow");
		segno("lime_", "canvas_lime");
		segno("pink_", "canvas_pink");
		segno("gray_", "canvas_gray");
		segno("light_gray_", "canvas_light_gray");
		segno("cyan_", "canvas_cyan");
		segno("purple_", "canvas_purple");
		segno("blue_", "canvas_blue");
		segno("brown_", "canvas_brown");
		segno("green_", "canvas_green");
		segno("red_", "canvas_red");
		segno("black_", "canvas_black");
		for (String c : Colori.NUOVI) segno(c + "_", "canvas_" + c);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(out -> TAB.forEach(out::accept));
	}
}

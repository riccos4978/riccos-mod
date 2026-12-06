package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Scale, lastre e muretti di terracotta; muretti di cemento. */
public final class Varianti {
	private static final String[] COLORI = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
		"light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
	private static final List<Item> TAB = new ArrayList<>(), MANC = new ArrayList<>();
	/** blocco vanilla, nome base, t=scale s=lastra w=muretto */
	private static final String[][] MANCANTI = {
		{"stone", "stone", "w"},
		{"smooth_stone", "smooth_stone", "tw"},
		{"cracked_stone_bricks", "cracked_stone_brick", "tsw"},
		{"chiseled_stone_bricks", "chiseled_stone_brick", "tsw"},
		{"polished_granite", "polished_granite", "w"},
		{"polished_diorite", "polished_diorite", "w"},
		{"polished_andesite", "polished_andesite", "w"},
		{"deepslate", "deepslate", "tsw"},
		{"cracked_deepslate_bricks", "cracked_deepslate_brick", "tsw"},
		{"cracked_deepslate_tiles", "cracked_deepslate_tile", "tsw"},
		{"smooth_sandstone", "smooth_sandstone", "w"},
		{"smooth_red_sandstone", "smooth_red_sandstone", "w"},
		{"cut_sandstone", "cut_sandstone", "tw"},
		{"cut_red_sandstone", "cut_red_sandstone", "tw"},
		{"prismarine_bricks", "prismarine_brick", "w"},
		{"dark_prismarine", "dark_prismarine", "w"},
		{"netherrack", "netherrack", "tsw"},
		{"cracked_nether_bricks", "cracked_nether_brick", "tsw"},
		{"basalt", "basalt", "tsw"},
		{"smooth_basalt", "smooth_basalt", "tsw"},
		{"polished_basalt", "polished_basalt", "tsw"},
		{"end_stone", "end_stone", "tsw"},
		{"purpur_block", "purpur", "w"},
		{"quartz_block", "quartz", "w"},
		{"smooth_quartz", "smooth_quartz", "w"},
		{"quartz_bricks", "quartz_brick", "tsw"},
		{"packed_mud", "packed_mud", "tsw"}};
	private static List<Item> dest = TAB;

	private Varianti() {
	}

	private static void blocco(String nome, java.util.function.Function<BlockBehaviour.Properties, Block> f, Block base) {
		Identifier i = Identifier.fromNamespaceAndPath("riccos", nome);
		Block b = Registry.register(BuiltInRegistries.BLOCK, i, f.apply(BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, i))));
		dest.add(Registry.register(BuiltInRegistries.ITEM, i,
			new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).useBlockDescriptionPrefix())));
	}

	private static Block vanilla(String nome) {
		return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(nome));
	}

	public static void registra() {
		List<String> terr = new ArrayList<>(List.of("terracotta"));
		for (String c : COLORI) terr.add(c + "_terracotta");
		for (String t : terr) {
			Block base = vanilla(t);
			blocco(t + "_stairs", p -> new StairBlock(base.defaultBlockState(), p) {}, base);
			blocco(t + "_slab", SlabBlock::new, base);
			blocco(t + "_wall", WallBlock::new, base);
		}
		for (String c : COLORI) blocco(c + "_concrete_wall", WallBlock::new, vanilla(c + "_concrete"));
		dest = MANC;
		for (String[] v : MANCANTI) {
			Block base = vanilla(v[0]);
			if (v[2].contains("t")) blocco(v[1] + "_stairs", p -> new StairBlock(base.defaultBlockState(), p) {}, base);
			if (v[2].contains("s")) blocco(v[1] + "_slab", SlabBlock::new, base);
			if (v[2].contains("w")) blocco(v[1] + "_wall", WallBlock::new, base);
		}
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(out -> MANC.forEach(out::accept));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COLORED_BLOCKS).register(out -> TAB.forEach(out::accept));
	}
}

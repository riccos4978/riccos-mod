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
	private static final List<Item> TAB = new ArrayList<>();

	private Varianti() {
	}

	private static void blocco(String nome, java.util.function.Function<BlockBehaviour.Properties, Block> f, Block base) {
		Identifier i = Identifier.fromNamespaceAndPath("riccos", nome);
		Block b = Registry.register(BuiltInRegistries.BLOCK, i, f.apply(BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, i))));
		TAB.add(Registry.register(BuiltInRegistries.ITEM, i,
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
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COLORED_BLOCKS).register(out -> TAB.forEach(out::accept));
	}
}

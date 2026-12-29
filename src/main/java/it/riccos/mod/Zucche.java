package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Zucche di Halloween accese con le altre torce: la luce prende il colore e la forza della torcia. */
public final class Zucche {
	private Zucche() {
	}

	/** nome della torcia (senza _torch) e luce che fa, come la torcia */
	static final String[][] TORCE = {{"soul", "10"}, {"copper", "14"}, {"redstone", "7"}, {"amber", "14"}, {"sulfur", "14"}};
	static final List<Item> TAB = new ArrayList<>();

	public static void register() {
		for (String[] t : TORCE) {
			String n = t[0] + "_jack_o_lantern";
			int luce = Integer.parseInt(t[1]);
			ResourceKey<Block> k = ResourceKey.create(Registries.BLOCK, Names.id(n));
			Block b = Registry.register(BuiltInRegistries.BLOCK, k,
				new CarvedPumpkinBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.JACK_O_LANTERN).lightLevel(s -> luce).setId(k)) {});
			TAB.add(Registry.register(BuiltInRegistries.ITEM, Names.id(n),
				new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Names.id(n))).useBlockDescriptionPrefix())));
		}
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.BUILDING_BLOCKS)
			.register(out -> TAB.forEach(out::accept));
	}
}

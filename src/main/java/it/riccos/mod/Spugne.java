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
import net.minecraft.world.level.block.SpongeBlock;
import net.minecraft.world.level.block.WetSpongeBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Spugne colorate: funzionano come la spugna vanilla (assorbono l'acqua, si asciugano nel Nether o nella fornace)
 * e si fanno con 9 spugne di mare dello stesso colore. Quella gialla è la spugna vanilla.
 */
public final class Spugne {
	private Spugne() {
	}

	public static final String[] COLORI = {"orange", "red", "pink", "purple", "light_blue", "lime"};
	static final List<Item> TAB = new ArrayList<>();

	public static class Asciutta extends SpongeBlock {
		public Block bagnata = Blocks.WET_SPONGE;

		public Asciutta(BlockBehaviour.Properties p) {
			super(p);
		}
	}

	public static class Bagnata extends WetSpongeBlock {
		public Block asciutta = Blocks.SPONGE;

		public Bagnata(BlockBehaviour.Properties p) {
			super(p);
		}
	}

	static Block reg(String n, java.util.function.Function<BlockBehaviour.Properties, Block> f, Block da) {
		ResourceKey<Block> k = ResourceKey.create(Registries.BLOCK, Names.id(n));
		Block b = Registry.register(BuiltInRegistries.BLOCK, k, f.apply(BlockBehaviour.Properties.ofFullCopy(da).setId(k)));
		TAB.add(Registry.register(BuiltInRegistries.ITEM, Names.id(n),
			new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Names.id(n))).useBlockDescriptionPrefix())));
		return b;
	}

	/** Il blocco bagnato per una spugna asciutta (anche vanilla). */
	public static Block bagnata(Object spugna) {
		return spugna instanceof Asciutta a ? a.bagnata : Blocks.WET_SPONGE;
	}

	/** Il blocco asciutto per una spugna bagnata (anche vanilla). */
	public static Block asciutta(Object spugna) {
		return spugna instanceof Bagnata b ? b.asciutta : Blocks.SPONGE;
	}

	public static void register() {
		for (String c : COLORI) {
			Asciutta a = (Asciutta) reg(c + "_sponge", Asciutta::new, Blocks.SPONGE);
			Bagnata b = (Bagnata) reg("wet_" + c + "_sponge", Bagnata::new, Blocks.WET_SPONGE);
			a.bagnata = b;
			b.asciutta = a;
		}
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.BUILDING_BLOCKS)
			.register(out -> TAB.forEach(out::accept));
	}
}

package it.riccos.mod;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Librerie cesellate in tutti i legni: quelli vanilla (texture di More Chiseled Bookshelf Variants di pnku, CC BY-NC-SA 4.0)
 * e quelli della mod (fatte dalla libreria vanilla con i colori delle nostre assi). Funzionano come quella vanilla,
 * anche con i libri colorati della mod.
 */
public final class Librerie {
	private Librerie() {
	}

	static final String[] VANILLA = {"spruce", "birch", "jungle", "acacia", "dark_oak", "pale_oak", "mangrove", "cherry", "bamboo", "crimson", "warped"};
	static final String[] MOD = {"baobab", "beech", "charcoal", "greenbark", "jacaranda", "olive", "palm", "spirit", "void", "willow"};
	static final java.util.List<Block> TUTTE = new java.util.ArrayList<>();

	public static void register() {
		for (String[] gruppo : new String[][] {VANILLA, MOD})
			for (String w : gruppo) {
				String n = w + "_chiseled_bookshelf";
				Block b = Flowers.registerBlock(n, new ChiseledBookShelfBlock(Flowers.pr(n, Blocks.CHISELED_BOOKSHELF)));
				Vegetation.registerWithItem(n, b);
				TUTTE.add(b);
				((net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType) BlockEntityType.CHISELED_BOOKSHELF).addSupportedBlock(b);
			}
	}
}

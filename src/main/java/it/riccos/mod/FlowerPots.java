package it.riccos.mod;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Vases da fiori colorati: il colore è una proprietà di tutti i vasi da fiori vanilla (0 = normale, 1-16 = colore+1). */
public final class FlowerPots {
	public static final IntegerProperty COLORE = IntegerProperty.create("colore", 0, ColoriDati.VANILLA + ColoriDati.NOMI.length);
	/** Item del vaso da fiori per ogni colore, indice = DyeColor.getId(). */
	public static final Item[] ITEM = new Item[ColoriDati.MAX];

	private FlowerPots() {
	}

	/** Porta il colore del vecchio vaso sul nuovo (quando pianti, togli o la pianta cambia). */
	public static BlockState copia(BlockState vecchio, BlockState nuovo) {
		if (vecchio.hasProperty(COLORE) && nuovo.hasProperty(COLORE)) return nuovo.setValue(COLORE, vecchio.getValue(COLORE));
		return nuovo;
	}

	public static String nome(int colore) {
		return Colori.ORDINE[colore - 1];
	}
}

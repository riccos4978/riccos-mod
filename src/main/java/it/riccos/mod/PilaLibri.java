package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;

/** Colori dei libri e come si scrivono sulla pila. */
public final class PilaLibri {
	public static final int MARRONE_LIBRO = 0x7A4A2A;
	public static final int VIOLA_INCANTATO = 0x7B3FC4;
	/** Stessi colori dei coloranti di Minecraft; le chiavi sono quelle dei libri colorati. */
	public static final Map<String, Integer> COLORI = Map.ofEntries(
		Map.entry("bianco", 0xF9FFFE), Map.entry("grigio_chiaro", 0x9D9D97), Map.entry("grigio", 0x474F52),
		Map.entry("nero", 0x1D1D21), Map.entry("marrone", 0x835432), Map.entry("rosso", 0xB02E26),
		Map.entry("arancione", 0xF9801D), Map.entry("giallo", 0xFED83D), Map.entry("lime", 0x80C71F),
		Map.entry("verde", 0x5E7C16), Map.entry("ciano", 0x169C9C), Map.entry("azzurro", 0x3AB3DA),
		Map.entry("blu", 0x3C44AA), Map.entry("viola", 0x8932B8), Map.entry("magenta", 0xC74EBD),
		Map.entry("rosa", 0xF38BAA), Map.entry("deathnote", 0x141417));

	private PilaLibri() {}

	public static boolean eLibro(ItemStack s) {
		return s.is(Items.BOOK) || s.is(Items.WRITABLE_BOOK) || s.is(Items.WRITTEN_BOOK) || s.is(Items.ENCHANTED_BOOK);
	}

	public static int colore(ItemStack s) {
		CustomModelData cmd = s.get(DataComponents.CUSTOM_MODEL_DATA);
		if (cmd != null && !cmd.strings().isEmpty()) {
			Integer c = COLORI.get(cmd.strings().get(0));
			if (c != null) return c;
		}
		return s.is(Items.ENCHANTED_BOOK) ? VIOLA_INCANTATO : MARRONE_LIBRO;
	}

	/** Un libro normale col colore dato (per convertire le pile vecchie). */
	public static ItemStack libroDiColore(int colore) {
		ItemStack s = new ItemStack(Items.BOOK);
		for (Map.Entry<String, Integer> e : COLORI.entrySet()) {
			if (e.getValue() == colore) {
				s.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(e.getKey()), List.of()));
				break;
			}
		}
		return s;
	}

	public static CustomModelData dati(int[] colori) {
		List<Integer> l = new ArrayList<>();
		for (int c : colori) l.add(c);
		return new CustomModelData(List.of(), List.of(), List.of(String.valueOf(colori.length)), l);
	}
}

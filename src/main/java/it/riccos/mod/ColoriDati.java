package it.riccos.mod;

/**
 * I colori aggiunti dalla mod, senza dipendenze da Minecraft: li legge anche DyeColorMixin mentre Minecraft crea DyeColor.
 * Per aggiungere un colore: nome qui (con colore vanilla di riferimento e RGB), poi risorse con tools/colori/genera.py.
 * Il sistema regge fino a {@link #MAX} colori in tutto (16 vanilla + 16 della mod).
 */
public final class ColoriDati {
	public static final int MAX = 32;
	public static final int VANILLA = 16;
	public static final String[] NOMI = {"bordeaux", "coral", "sage", "ochre", "lilac", "aquamarine", "forest", "cream", "teal", "mauve"};
	/** Colore vanilla usato quando un pezzo di Minecraft non ha una versione nel colore nuovo (letti, shulker...). */
	public static final String[] BASE = {"red", "red", "green", "yellow", "purple", "cyan", "green", "yellow", "cyan", "pink"};
	/** Colore di tinta (stendardi, armature di pelle, fuochi d'artificio, scritte dei cartelli, collari, raggio del faro). */
	public static final int[] RGB = {0x7A1E30, 0xE8705A, 0x7E946C, 0xC48A2C, 0xB696D4, 0x5CC8B4, 0x1E462E, 0xECE2C4, 0x10A6A8, 0xAA6E84};

	private ColoriDati() {
	}

	/** Indice tra i colori nuovi (0..), -1 se non è un colore nuovo. */
	public static int indice(String nome) {
		for (int i = 0; i < NOMI.length; i++) if (NOMI[i].equals(nome)) return i;
		return -1;
	}
}

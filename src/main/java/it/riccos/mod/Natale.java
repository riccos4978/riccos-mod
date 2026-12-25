package it.riccos.mod;

/** Dal 24 al 26 dicembre chest di rame, ender chest e scatole di shulker diventano pacchetti regalo (solo l'aspetto). */
public final class Natale {
	private static long controllato;
	private static boolean oggi;

	private Natale() {
	}

	/** È Natale? Controllato al massimo una volta al minuto. */
	public static boolean oggi() {
		long t = System.currentTimeMillis();
		if (t - controllato > 60_000) {
			oggi = net.minecraft.util.SpecialDates.isExtendedChristmas();
			controllato = t;
		}
		return oggi;
	}

	/** Nome della texture regalo al posto di quella normale (copper_left -> christmas_copper_left, shulker_red -> shulker_gift_red), o null. */
	public static String regalo(String path) {
		if (!oggi()) return null;
		if (path.startsWith("copper") || path.equals("ender")) return "christmas_" + path;
		if (path.equals("shulker")) return "shulker_gift";
		if (path.startsWith("shulker_") && !path.startsWith("shulker_gift")) return "shulker_gift_" + path.substring(8);
		return null;
	}

	public static net.minecraft.resources.Identifier regalo(net.minecraft.resources.Identifier id) {
		String r = regalo(id.getPath());
		return r == null ? id : net.minecraft.resources.Identifier.fromNamespaceAndPath(id.getNamespace(), r);
	}
}

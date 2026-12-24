package it.riccos.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** config/riccos.json: si crea da solo con i valori di default; cambia true/false e riavvia il gioco. */
public final class Config {
	public static boolean lanterneAMuro = true;
	public static boolean mieleNelBarattolo = true;
	public static boolean libriPiazzabili = true;
	public static boolean crostataZuccaPiazzabile = true;
	public static boolean vasiA64 = true;
	public static boolean mirtilliNelMondo = true;
	public static boolean camomillaNelMondo = true, saleNelMondo = true, trifogliNelMondo = true, rampicantiNelMondo = true;

	private Config() {
	}

	private static boolean readJson(JsonObject o, String sez, String k, boolean def, JsonObject out) {
		boolean v = def;
		if (o != null && o.has(sez) && o.getAsJsonObject(sez).has(k)) v = o.getAsJsonObject(sez).get(k).getAsBoolean();
		if (!out.has(sez)) out.add(sez, new JsonObject());
		out.getAsJsonObject(sez).addProperty(k, v);
		return v;
	}

	private static int leggiN(JsonObject o, String sez, String k, int def, JsonObject out) {
		int v = def;
		if (o != null && o.has(sez) && o.getAsJsonObject(sez).has(k)) v = o.getAsJsonObject(sez).get(k).getAsInt();
		if (!out.has(sez)) out.add(sez, new JsonObject());
		out.getAsJsonObject(sez).addProperty(k, v);
		return v;
	}

	public static boolean zuppe16 = true, cuoco = true;
	public static int pausaMorsi = 20;
	public static float raggioChorus = 8;

	public static void carica() {
		Path p = FabricLoader.getInstance().getConfigDir().resolve("riccos.json");
		Gson g = new GsonBuilder().setPrettyPrinting().create();
		JsonObject letto = null;
		try {
			if (Files.exists(p)) letto = g.fromJson(Files.readString(p), JsonObject.class);
		} catch (Exception e) {
			org.slf4j.LoggerFactory.getLogger("riccos").warn("riccos.json non leggibile, uso i valori di default", e);
		}
		JsonObject out = new JsonObject();
		lanterneAMuro = readJson(letto, "vanilla_changes", "wall_lanterns", true, out);
		zuppe16 = readJson(letto, "vanilla_changes", "stew_stack_16", true, out);
		pausaMorsi = leggiN(letto, "jam", "bite_cooldown_ticks", 20, out);
		raggioChorus = leggiN(letto, "jam", "chorus_radius", 8, out);
		cuoco = readJson(letto, "villagers", "cook", true, out);
		libriPiazzabili = readJson(letto, "vanilla_changes", "placeable_books", true, out);
		crostataZuccaPiazzabile = readJson(letto, "vanilla_changes", "placeable_pumpkin_pie", true, out);
		vasiA64 = readJson(letto, "vanilla_changes", "decorated_pot_stack_64", true, out);
		mirtilliNelMondo = readJson(letto, "worldgen", "blueberries", true, out);
		camomillaNelMondo = readJson(letto, "worldgen", "chamomile", true, out);
		saleNelMondo = readJson(letto, "worldgen", "salt", true, out);
		trifogliNelMondo = readJson(letto, "worldgen", "clovers", true, out);
		rampicantiNelMondo = readJson(letto, "worldgen", "flowering_vines", true, out);
		try {
			Files.writeString(p, g.toJson(out));
		} catch (Exception e) {
			org.slf4j.LoggerFactory.getLogger("riccos").warn("impossibile scrivere riccos.json", e);
		}
	}
}

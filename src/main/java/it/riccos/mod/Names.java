package it.riccos.mod;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;

/**
 * Names della mod: un tempo erano in italiano (riccos:vaso_red), ora sono in inglese (riccos:red_vase).
 * La tabella data/riccos/nomi_vecchi.json dice, per ogni nome vecchio, quello nuovo. Serve a tre cose:
 * <ul>
 *   <li>{@link #id}: il codice che compone i nomi a pezzi ("vaso_" + colore) ottiene comunque il nome inglese;</li>
 *   <li>{@link #vecchio}: il codice che legge un nome per decidere qualcosa (la scheda creativa, il tornio) ragiona come prima;</li>
 *   <li>{@link #nuovo}: i mondi salvati con i nomi italiani trovano i blocchi e gli oggetti con il nome nuovo (vedi RegistryMixin).</li>
 * </ul>
 */
public final class Names {
	private Names() {
	}

	private static final Map<String, String> NUOVI = new HashMap<>();
	private static final Map<String, String> VECCHI = new HashMap<>();
	/** oggetti tolti perché doppioni: diventano quello che è rimasto (data/riccos/oggetti_uniti.json) */
	private static final Map<String, String> UNITI = new HashMap<>();

	static {
		// percorsi dei file rinominati in inglese (modelli, texture, ricette, worldgen...): solo vecchio -> nuovo
		try (var in = Names.class.getResourceAsStream("/data/riccos/percorsi_vecchi.json")) {
			if (in != null)
				for (var e : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().entrySet())
					NUOVI.put(e.getKey(), e.getValue().getAsString());
		} catch (java.io.IOException e) {
			throw new RuntimeException("Tabella dei percorsi illeggibile", e);
		}
		try (var in = Names.class.getResourceAsStream("/data/riccos/nomi_vecchi.json")) {
			if (in != null)
				for (var e : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().entrySet()) {
					NUOVI.put(e.getKey(), e.getValue().getAsString());
					VECCHI.put(e.getValue().getAsString(), e.getKey());
				}
		} catch (java.io.IOException e) {
			throw new RuntimeException("Tabella dei nomi illeggibile", e);
		}
		try (var in = Names.class.getResourceAsStream("/data/riccos/oggetti_uniti.json")) {
			if (in != null)
				for (var e : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().entrySet())
					UNITI.put(e.getKey(), e.getValue().getAsString());
		} catch (java.io.IOException e) {
			throw new RuntimeException("Tabella degli oggetti uniti illeggibile", e);
		}
	}

	/** Il nome inglese di un nome italiano; gli altri nomi restano come sono. */
	public static String nuovo(String nome) {
		String n = NUOVI.getOrDefault(nome, nome);
		return UNITI.getOrDefault(n, n);
	}

	/** Il nome italiano di prima, per il codice che riconosce gli oggetti dal nome. */
	public static String vecchio(String nome) {
		return VECCHI.getOrDefault(nome, nome);
	}

	/** Il percorso di un identificatore come lo conosce il codice: per i nomi della mod, quello di prima. */
	public static String percorso(Identifier id) {
		return id != null && id.getNamespace().equals("riccos") ? vecchio(id.getPath()) : id == null ? "" : id.getPath();
	}

	/** "riccos:nome" come lo conosce il codice (con il nome di prima), per i confronti con gli elenchi scritti nel codice. */
	public static String testo(Identifier id) {
		return id.getNamespace() + ":" + percorso(id);
	}

	/** Come Identifier.parse, ma "riccos:nome" con il nome di prima diventa quello nuovo. */
	public static Identifier parse(String testo) {
		Identifier id = Identifier.parse(testo);
		return id.getNamespace().equals("riccos") ? id(id.getPath()) : id;
	}

	/** Identificatore riccos:..., sempre con il nome inglese. */
	public static Identifier id(String nome) {
		return Identifier.fromNamespaceAndPath("riccos", nuovo(nome));
	}
}

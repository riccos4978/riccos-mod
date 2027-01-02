package it.riccos.mod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import terrablender.api.Region;
import terrablender.api.RegionType;
import terrablender.api.Regions;
import terrablender.api.TerraBlenderApi;

/**
 * Biomi nuovi con TerraBlender (LGPL-3.0). Questa classe la carica solo TerraBlender:
 * se TerraBlender non c'è, la mod funziona lo stesso, senza i biomi nuovi.
 */
public class TerraBlenderBiomes implements TerraBlenderApi {
	public static final ResourceKey<Biome> CAMPI_LAVANDA = ResourceKey.create(Registries.BIOME, Names.id("lavender_fields"));

	public static final ResourceKey<Biome> PRATERIA_TRIFOGLI = ResourceKey.create(Registries.BIOME, Names.id("clover_meadow"));

	public static final ResourceKey<Biome> JACARANDA = ResourceKey.create(Registries.BIOME, Names.id("jacaranda_grove"));

	public static final ResourceKey<Biome> FAGGETA = ResourceKey.create(Registries.BIOME, Names.id("beech_forest"));

	public static final ResourceKey<Biome> MACCHIA = ResourceKey.create(Registries.BIOME, Names.id("palo_verde_scrub"));


	public static final ResourceKey<Biome> ULIVETO = ResourceKey.create(Registries.BIOME, Names.id("olive_grove"));

	@Override
	public void onTerraBlenderInitialized() {
		if (Boolean.getBoolean("riccos.puro")) return;   // confronto con vanilla: nessun bioma della mod
		// il mondo vanilla di TerraBlender lo sostituisco con lo stesso mondo ma con le foreste più larghe (vedi allarga),
		// con lo stesso peso, così i biomi della mod restano comuni come prima
		int peso = 10;
		for (Region r : new java.util.ArrayList<>(Regions.get(RegionType.OVERWORLD)))
			if (r.getName().getNamespace().equals("minecraft")) { peso = r.getWeight(); Regions.remove(RegionType.OVERWORLD, r.getName()); org.slf4j.LoggerFactory.getLogger("riccos").info("[riccos] regione {} sostituita dalle foreste grandi (peso {})", r.getName(), peso); }
		Regions.register(new RegioneForesteGrandi(Identifier.fromNamespaceAndPath("riccos", "foreste_grandi"), peso));
		Regions.register(new RegioneUliveto(Names.id("uliveto"), 2));
		// due regioni del mondo vanilla: in una le pianure diventano campi di lavanda, nell'altra prateria di trifogli
		// (le pianure sono grandi e comuni, quindi lo diventano anche questi due biomi)
		// le pianure di lavanda diventano foreste di jacaranda con la lavanda a chiazze
		// metà del jacarandeto lascia il posto a betulle (clima temperato) e taiga (clima più fresco)
		Regions.register(new Regione(Names.id("campi"), 2, JACARANDA, false).intero().metaBoschi());
		// nella sua regione tutta la foresta diventa faggeta: grande come una foresta vera
		// faggeta: non più una regione (veniva a chiazze), la mette FiumiMod.avvolgi sulle foreste intere di grandi zone
		// nella sua regione tutto il deserto diventa macchia di palo verde
		// la macchia prende solo metà del deserto della sua regione (a chiazze): più piccola di prima
		Regions.register(new Regione(Names.id("macchia"), 2, MACCHIA, java.util.Set.of(Biomes.DESERT)).intero().metaBoschi());
		Regions.register(new Regione(Names.id("prateria"), 2, PRATERIA_TRIFOGLI, true));
		// sotto terra: in una regione metà delle caverne di gocciolatoi diventa caverne di cristallo
		// niente più caverne di cristallo: le grotte vanilla restano tutte com'erano
		// End: TerraBlender si prende la scelta dei biomi dell'End, quindi il bosco del vuoto va registrato qui
		// (con l'API di Fabric non compariva). peso 10 come gli altopiani vanilla: circa metà degli altopiani esterni; la grandezza la decide highlands_biome_size nel config di TerraBlender
		terrablender.api.EndBiomeRegistry.registerHighlandsBiome(ResourceKey.create(Registries.BIOME, Names.id("void_forest")), 10);
	}

	/** Una regione uguale al mondo vanilla, dove al posto delle pianure c'è il nostro bioma. */
	static class Regione extends Region {
		final ResourceKey<Biome> bioma;
		final java.util.Set<ResourceKey<Biome>> sorgenti;
		/** true = il bioma prende tutta la zona (grande come il bioma vanilla), false = metà, a chiazze. */
		boolean intero;

		Regione intero() { intero = true; return this; }
		/** true = prima allarga le foreste come nel mondo vanilla della mod, poi mette il bioma */
		boolean allargata;
		Regione allargata() { allargata = true; return this; }
		/** true = metà del bioma (a chiazze, tagliando l'umidità) diventa betulle o taiga secondo la temperatura; dove fa più caldo resta il bioma vanilla */
		boolean metaBoschi;
		Regione metaBoschi() { metaBoschi = true; return this; }

		Regione(Identifier id, int peso, ResourceKey<Biome> bioma, boolean ancheIPrati) {
			this(id, peso, bioma, ancheIPrati ? java.util.Set.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW) : java.util.Set.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS));
		}

		Regione(Identifier id, int peso, ResourceKey<Biome> bioma, java.util.Set<ResourceKey<Biome>> sorgenti) {
			super(id, RegionType.OVERWORLD, peso);
			this.bioma = bioma;
			this.sorgenti = sorgenti;
		}

		@Override
		public void addBiomes(net.minecraft.core.Registry<Biome> registro,
				java.util.function.Consumer<com.mojang.datafixers.util.Pair<net.minecraft.world.level.biome.Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
			// come il mondo vanilla, ma solo metà di ogni zona di pianura diventa il nostro bioma:
			// divido l'intervallo di umidità in due: cambia piano, quindi le due metà vengono zone grandi e non puntini
			var vanilla = new terrablender.api.ModifiedVanillaOverworldBuilder().build();
			if (allargata) vanilla = allarga(vanilla);
			for (var coppia : vanilla) {
				var p = coppia.getFirst();
				var b = coppia.getSecond();
				boolean pianura = sorgenti.contains(b);
				if (!pianura) { mapper.accept(coppia); continue; }
				if (intero && metaBoschi) {
					long t = p.temperature().min();
					ResourceKey<Biome> bosco = t == q(-0.15F) ? Biomes.BIRCH_FOREST : t == q(-0.45F) ? Biomes.TAIGA : b;
					long mn = p.humidity().min(), mx = p.humidity().max(), mm = (mn + mx) / 2;
					mapper.accept(com.mojang.datafixers.util.Pair.of(new net.minecraft.world.level.biome.Climate.ParameterPoint(p.temperature(), new net.minecraft.world.level.biome.Climate.Parameter(mn, mm),
						p.continentalness(), p.erosion(), p.depth(), p.weirdness(), p.offset()), bioma));
					mapper.accept(com.mojang.datafixers.util.Pair.of(new net.minecraft.world.level.biome.Climate.ParameterPoint(p.temperature(), new net.minecraft.world.level.biome.Climate.Parameter(mm, mx),
						p.continentalness(), p.erosion(), p.depth(), p.weirdness(), p.offset()), bosco));
					continue;
				}
				if (intero) { mapper.accept(com.mojang.datafixers.util.Pair.of(p, bioma)); continue; }
				long min = p.humidity().min(), max = p.humidity().max(), meta = (min + max) / 2;
				mapper.accept(com.mojang.datafixers.util.Pair.of(new net.minecraft.world.level.biome.Climate.ParameterPoint(p.temperature(), new net.minecraft.world.level.biome.Climate.Parameter(min, meta),
					p.continentalness(), p.erosion(), p.depth(), p.weirdness(), p.offset()), bioma));
				mapper.accept(com.mojang.datafixers.util.Pair.of(new net.minecraft.world.level.biome.Climate.ParameterPoint(p.temperature(), new net.minecraft.world.level.biome.Climate.Parameter(meta, max),
					p.continentalness(), p.erosion(), p.depth(), p.weirdness(), p.offset()), b));
			}
		}
	}

	/** Uliveto: prende il posto della savana solo dove l'erosione è bassa, cioè dove il terreno viene a colline
	 *  (la forma del terreno la decidono i parametri del clima, non il bioma). */
	static class RegioneUliveto extends Region {
		RegioneUliveto(Identifier id, int peso) { super(id, RegionType.OVERWORLD, peso); }

		@Override
		public void addBiomes(net.minecraft.core.Registry<Biome> registro,
				java.util.function.Consumer<com.mojang.datafixers.util.Pair<net.minecraft.world.level.biome.Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
			long collina = net.minecraft.world.level.biome.Climate.quantizeCoord(0.05F);
			for (var coppia : new terrablender.api.ModifiedVanillaOverworldBuilder().build()) {
				var p = coppia.getFirst(); var b = coppia.getSecond();
				boolean savana = b.equals(Biomes.SAVANNA) || b.equals(Biomes.SAVANNA_PLATEAU) || b.equals(Biomes.PLAINS) && p.temperature().min() >= net.minecraft.world.level.biome.Climate.quantizeCoord(0.2F);
				if (savana && p.erosion().max() <= collina && p.continentalness().min() >= net.minecraft.world.level.biome.Climate.quantizeCoord(-0.11F))
					mapper.accept(com.mojang.datafixers.util.Pair.of(p, ULIVETO));
				else mapper.accept(coppia);
			}
		}
	}

	static long q(float f) { return net.minecraft.world.level.biome.Climate.quantizeCoord(f); }

	/**
	 * Foreste più larghe (Riccardo: ci si deve perdere dentro). Nel mondo vanilla l'umidità è divisa in 5 fasce
	 * (-1, -0.35, -0.1, 0.1, 0.3, 1) e la temperatura anche (-1, -0.45, -0.15, 0.2, 0.55, 1):
	 * - la foresta (temperatura 1-2, umidità 2) si prende le pianure della fascia di umidità accanto (1);
	 * - la foresta di quercia scura (temperatura 2, umidità 4) si prende metà delle betulle accanto (umidità 3);
	 * - la taiga antica (temperatura 1, umidità 4) si prende metà della taiga accanto (umidità 3).
	 * Betulle, taiga e jacarande restano grandi come prima o quasi. La forma del terreno non cambia: dipende dal rumore, non dal bioma.
	 */
	static java.util.List<com.mojang.datafixers.util.Pair<net.minecraft.world.level.biome.Climate.ParameterPoint, ResourceKey<Biome>>> allarga(
			java.util.List<com.mojang.datafixers.util.Pair<net.minecraft.world.level.biome.Climate.ParameterPoint, ResourceKey<Biome>>> vanilla) {
		var out = new java.util.ArrayList<com.mojang.datafixers.util.Pair<net.minecraft.world.level.biome.Climate.ParameterPoint, ResourceKey<Biome>>>();
		for (var c : vanilla) {
			var p = c.getFirst(); var b = c.getSecond();
			long t = p.temperature().min(), u = p.humidity().min();
			boolean temperato = t == q(-0.45F) || t == q(-0.15F);
			if ((b.equals(Biomes.PLAINS) || b.equals(Biomes.SUNFLOWER_PLAINS)) && temperato && u == q(-0.35F)) { out.add(com.mojang.datafixers.util.Pair.of(p, Biomes.FOREST)); continue; }
			ResourceKey<Biome> meta = null;
			if (b.equals(Biomes.BIRCH_FOREST) && t == q(-0.15F) && u == q(0.1F)) meta = Biomes.DARK_FOREST;
			if (b.equals(Biomes.TAIGA) && t == q(-0.45F) && u == q(0.1F)) meta = p.humidity().max() > q(0.2F) ? Biomes.OLD_GROWTH_PINE_TAIGA : Biomes.OLD_GROWTH_SPRUCE_TAIGA;
			if (meta == null) { out.add(c); continue; }
			// metà sì e metà no, tagliando l'umidità (cambia piano): due zone grandi una accanto all'altra
			long min = p.humidity().min(), max = p.humidity().max(), m = (min + max) / 2;
			out.add(com.mojang.datafixers.util.Pair.of(new net.minecraft.world.level.biome.Climate.ParameterPoint(p.temperature(), new net.minecraft.world.level.biome.Climate.Parameter(min, m),
				p.continentalness(), p.erosion(), p.depth(), p.weirdness(), p.offset()), meta));
			out.add(com.mojang.datafixers.util.Pair.of(new net.minecraft.world.level.biome.Climate.ParameterPoint(p.temperature(), new net.minecraft.world.level.biome.Climate.Parameter(m, max),
				p.continentalness(), p.erosion(), p.depth(), p.weirdness(), p.offset()), b));
		}
		return out;
	}

	/** Il mondo vanilla con le foreste allargate: prende il posto della regione vanilla di TerraBlender. */
	static class RegioneForesteGrandi extends Region {
		RegioneForesteGrandi(Identifier id, int peso) { super(id, RegionType.OVERWORLD, peso); }

		@Override
		public void addBiomes(net.minecraft.core.Registry<Biome> registro,
				java.util.function.Consumer<com.mojang.datafixers.util.Pair<net.minecraft.world.level.biome.Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
			allarga(new terrablender.api.ModifiedVanillaOverworldBuilder().build()).forEach(mapper);
			// il lago: non lo sceglie il clima (punto irraggiungibile, serve solo perché il bioma esista nel mondo),
			// lo mette FiumiMod.avvolgi dove il fiume vanilla è largo più di 20 blocchi
			mapper.accept(com.mojang.datafixers.util.Pair.of(net.minecraft.world.level.biome.Climate.parameters(10F, 10F, 10F, 10F, 10F, 10F, 0F),
				ResourceKey.create(Registries.BIOME, Names.id("lake"))));
			mapper.accept(com.mojang.datafixers.util.Pair.of(net.minecraft.world.level.biome.Climate.parameters(10F, -10F, 10F, 10F, 10F, 10F, 0F), FAGGETA));
			// la laguna: la mette FiumiMod.avvolgi dietro la barriera dei mari caldi
			mapper.accept(com.mojang.datafixers.util.Pair.of(net.minecraft.world.level.biome.Climate.parameters(-10F, 10F, 10F, 10F, 10F, 10F, 0F), Laguna.CHIAVE));
		}
	}
}

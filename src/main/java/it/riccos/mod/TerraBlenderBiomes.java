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

	public static final ResourceKey<Biome> CAVERNE_CRISTALLI = ResourceKey.create(Registries.BIOME, Names.id("crystal_caves"));

	public static final ResourceKey<Biome> ULIVETO = ResourceKey.create(Registries.BIOME, Names.id("olive_grove"));

	@Override
	public void onTerraBlenderInitialized() {
		Regions.register(new RegioneUliveto(Names.id("uliveto"), 2));
		// due regioni del mondo vanilla: in una le pianure diventano campi di lavanda, nell'altra prateria di trifogli
		// (le pianure sono grandi e comuni, quindi lo diventano anche questi due biomi)
		// le pianure di lavanda diventano foreste di jacaranda con la lavanda a chiazze
		Regions.register(new Regione(Names.id("campi"), 2, JACARANDA, false).intero());
		// nella sua regione tutta la foresta diventa faggeta: grande come una foresta vera
		Regions.register(new Regione(Names.id("faggeta"), 2, FAGGETA, java.util.Set.of(Biomes.FOREST)).intero());
		// nella sua regione tutto il deserto diventa macchia di palo verde
		Regions.register(new Regione(Names.id("macchia"), 2, MACCHIA, java.util.Set.of(Biomes.DESERT)).intero());
		Regions.register(new Regione(Names.id("prateria"), 2, PRATERIA_TRIFOGLI, true));
		// sotto terra: in una regione metà delle caverne di gocciolatoi diventa caverne di cristallo
		Regions.register(new Regione(Names.id("cristalli"), 2, CAVERNE_CRISTALLI, java.util.Set.of(Biomes.DRIPSTONE_CAVES)));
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
			// divido l'intervallo di "weirdness" (che cambia in fretta) in due, così le chiazze vengono più piccole
			var vanilla = new terrablender.api.ModifiedVanillaOverworldBuilder().build();
			for (var coppia : vanilla) {
				var p = coppia.getFirst();
				var b = coppia.getSecond();
				boolean pianura = sorgenti.contains(b);
				if (!pianura) { mapper.accept(coppia); continue; }
				if (intero) { mapper.accept(com.mojang.datafixers.util.Pair.of(p, bioma)); continue; }
				long min = p.weirdness().min(), max = p.weirdness().max(), meta = (min + max) / 2;
				mapper.accept(com.mojang.datafixers.util.Pair.of(new net.minecraft.world.level.biome.Climate.ParameterPoint(p.temperature(), p.humidity(),
					p.continentalness(), p.erosion(), p.depth(), new net.minecraft.world.level.biome.Climate.Parameter(min, meta), p.offset()), bioma));
				mapper.accept(com.mojang.datafixers.util.Pair.of(new net.minecraft.world.level.biome.Climate.ParameterPoint(p.temperature(), p.humidity(),
					p.continentalness(), p.erosion(), p.depth(), new net.minecraft.world.level.biome.Climate.Parameter(meta, max), p.offset()), b));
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
}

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
public class BiomiTB implements TerraBlenderApi {
	public static final ResourceKey<Biome> CAMPI_LAVANDA = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("riccos", "lavender_fields"));

	public static final ResourceKey<Biome> PRATERIA_TRIFOGLI = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("riccos", "clover_meadow"));

	@Override
	public void onTerraBlenderInitialized() {
		// due regioni del mondo vanilla: in una le pianure diventano campi di lavanda, nell'altra prateria di trifogli
		// (le pianure sono grandi e comuni, quindi lo diventano anche questi due biomi)
		Regions.register(new Regione(Identifier.fromNamespaceAndPath("riccos", "campi"), 2, CAMPI_LAVANDA, false));
		Regions.register(new Regione(Identifier.fromNamespaceAndPath("riccos", "prateria"), 2, PRATERIA_TRIFOGLI, true));
	}

	/** Una regione uguale al mondo vanilla, dove al posto delle pianure c'è il nostro bioma. */
	static class Regione extends Region {
		final ResourceKey<Biome> bioma;
		final boolean ancheIPrati;

		Regione(Identifier id, int peso, ResourceKey<Biome> bioma, boolean ancheIPrati) {
			super(id, RegionType.OVERWORLD, peso);
			this.bioma = bioma;
			this.ancheIPrati = ancheIPrati;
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
				boolean pianura = b.equals(Biomes.PLAINS) || b.equals(Biomes.SUNFLOWER_PLAINS) || (ancheIPrati && b.equals(Biomes.MEADOW));
				if (!pianura) { mapper.accept(coppia); continue; }
				long min = p.weirdness().min(), max = p.weirdness().max(), meta = (min + max) / 2;
				mapper.accept(com.mojang.datafixers.util.Pair.of(new net.minecraft.world.level.biome.Climate.ParameterPoint(p.temperature(), p.humidity(),
					p.continentalness(), p.erosion(), p.depth(), new net.minecraft.world.level.biome.Climate.Parameter(min, meta), p.offset()), bioma));
				mapper.accept(com.mojang.datafixers.util.Pair.of(new net.minecraft.world.level.biome.Climate.ParameterPoint(p.temperature(), p.humidity(),
					p.continentalness(), p.erosion(), p.depth(), new net.minecraft.world.level.biome.Climate.Parameter(meta, max), p.offset()), b));
			}
		}
	}
}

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
		Regions.register(new Regione(Identifier.fromNamespaceAndPath("riccos", "campi"), 4, CAMPI_LAVANDA, false));
		Regions.register(new Regione(Identifier.fromNamespaceAndPath("riccos", "prateria"), 4, PRATERIA_TRIFOGLI, true));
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
			addModifiedVanillaOverworldBiomes(mapper, b -> {
				b.replaceBiome(Biomes.PLAINS, bioma);
				b.replaceBiome(Biomes.SUNFLOWER_PLAINS, bioma);
				if (ancheIPrati) b.replaceBiome(Biomes.MEADOW, bioma);
			});
		}
	}
}

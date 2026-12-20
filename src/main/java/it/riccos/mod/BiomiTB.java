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

	@Override
	public void onTerraBlenderInitialized() {
		Regions.register(new Regione(Identifier.fromNamespaceAndPath("riccos", "campi"), 2));
	}

	/** Una regione uguale al mondo vanilla, dove al posto delle pianure di girasoli ci sono i campi di lavanda. */
	static class Regione extends Region {
		Regione(Identifier id, int peso) {
			super(id, RegionType.OVERWORLD, peso);
		}

		@Override
		public void addBiomes(net.minecraft.core.Registry<Biome> registro,
				java.util.function.Consumer<com.mojang.datafixers.util.Pair<net.minecraft.world.level.biome.Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
			addModifiedVanillaOverworldBiomes(mapper, b -> b.replaceBiome(Biomes.SUNFLOWER_PLAINS, CAMPI_LAVANDA));
		}
	}
}

package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * Lagune dei mari caldi: acqua bassa e calma dietro una barriera di sabbia con isolotti e passaggi
 * (la forma è nelle density function lagoon_mask e lagoon_barrier). Qui il bioma e la vita sul fondo:
 * sabbia, coralli solo a ventaglio e piante di corallo (niente blocchi), a macchie.
 */
public final class Laguna {
	public static final ResourceKey<Biome> CHIAVE = ResourceKey.create(Registries.BIOME, Names.id("lagoon"));
	/** lagoon_mask e lagoon_barrier_f, presi all'avvio del server */
	static volatile net.minecraft.world.level.levelgen.densityfunction.DensityFunction MASCHERA, BARRIERA;

	private Laguna() {
	}

	/** la laguna è dove lagoon_mask è alta (acqua bassa) o sulla barriera (così gli isolotti hanno le palme) */
	static boolean dentro(RandomState rs, int qx, int qz) {
		var m = MASCHERA;
		var b = BARRIERA;
		if (m == null || b == null) return false;
		int x = qx * 4 + 2, z = qz * 4 + 2;
		return rs.sampleBlockValueUncached(m, x, 0, z) >= 0.16 || rs.sampleBlockValueUncached(b, x, 0, z) >= 0.5;
	}

	static final Block[] PIANTE = {Blocks.TUBE_CORAL, Blocks.BRAIN_CORAL, Blocks.BUBBLE_CORAL, Blocks.FIRE_CORAL, Blocks.HORN_CORAL};
	static final Block[] VENTAGLI = {Blocks.TUBE_CORAL_FAN, Blocks.BRAIN_CORAL_FAN, Blocks.BUBBLE_CORAL_FAN, Blocks.FIRE_CORAL_FAN, Blocks.HORN_CORAL_FAN};

	/** una volta per chunk: fondo di sabbia e macchie di coralli a ventaglio */
	static boolean vita(WorldGenLevel l, RandomSource r, BlockPos o) {
		long seme = l.getSeed() + 7311;
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4, mare = l.getSeaLevel();
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		boolean fatto = false;
		for (int x = x0; x < x0 + 16; x++)
			for (int z = z0; z < z0 + 16; z++) {
				int fondo = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
				if (fondo < mare - 14) continue;
				Holder<Biome> b = l.getBiome(p.set(x, Math.max(fondo, mare - 2), z));
				if (!b.is(CHIAVE)) continue;
				// sabbia bianca: i primi 3 blocchi, sopra la pietra
				for (int k = 0; k < 3; k++) {
					BlockState s = l.getBlockState(p.set(x, fondo - k, z));
					if (s.isSolid() && !s.is(Blocks.SAND)) l.setBlock(p, (k == 2 ? Blocks.SANDSTONE : Blocks.SAND).defaultBlockState(), 2);
				}
				fatto = true;
				if (fondo >= mare - 2) continue;   // sulla barriera e sugli isolotti niente coralli
				if (!l.getBlockState(p.set(x, fondo + 1, z)).is(Blocks.WATER) || !l.getBlockState(p.set(x, fondo + 2, z)).is(Blocks.WATER)) continue;
				// macchie di coralli sparse, dentro una pianta ogni 4-8 blocchi
				double v = Fiumi.tratto(seme, x, z, 7);
				if (v < 0.76 || r.nextInt(v > 0.86 ? 4 : 8) != 0) continue;
				int tipo = (int) (Fiumi.val(seme + 1, x >> 3, z >> 3) * 5) % 5;   // ogni macchia ha 1-2 colori
				if (r.nextInt(4) == 0) tipo = r.nextInt(5);
				Block c = (r.nextInt(3) == 0 ? PIANTE : VENTAGLI)[tipo];
				l.setBlock(p.set(x, fondo + 1, z), c.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true), 2);
			}
		return fatto;
	}

	static net.minecraft.world.level.levelgen.densityfunction.DensityFunction df(net.minecraft.server.MinecraftServer sv, String n) {
		return sv.registryAccess().lookupOrThrow(Registries.DENSITY_FUNCTION)
			.get(ResourceKey.create(Registries.DENSITY_FUNCTION, Names.id(n))).map(h -> (net.minecraft.world.level.levelgen.densityfunction.DensityFunction) h.value()).orElse(null);
	}

	public static void register() {
		Nature2.feature("lagoon_life", Laguna::vita);
		// palme sugli isolotti (solo dove c'è sabbia asciutta)
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(CHIAVE),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION,
			ResourceKey.create(Registries.PLACED_FEATURE, Names.id("lagoon_palms")));
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTING.register(sv -> {
			MASCHERA = df(sv, "lagoon_mask");
			BARRIERA = df(sv, "lagoon_barrier_f");
		});
	}
}

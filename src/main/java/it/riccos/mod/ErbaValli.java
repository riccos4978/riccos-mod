package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Le valli scavate dalla mod restano sotto la "superficie stimata" del gioco, che lì mette pietra nuda.
 * Qui rimetto erba e terra sul fondo delle valli, ma solo dove il terreno è quasi piano (le pareti restano di roccia)
 * e nei biomi che hanno l'erba.
 */
public final class ErbaValli {
	private ErbaValli() {
	}

	public static void register() {
		Nature2.feature("swamp_pools", ErbaValli::paludi);
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.LAKES,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Names.id("swamp_pools")));
		Nature2.feature("valley_grass", ErbaValli::piazza);
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.LAKES,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Names.id("valley_grass")));
	}

	/**
	 * Paludi: il riempimento delle pozze le aveva rese un prato piatto a filo dell'acqua. Qui rimetto l'acqua bassa
	 * a chiazze (un blocco d'acqua sopra fango o argilla), come nelle paludi vanilla.
	 */
	static boolean paludi(WorldGenLevel l, RandomSource r, BlockPos o) {
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4;
		int acqua = l.getSeaLevel() - 1;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		boolean fatto = false;
		for (int x = x0; x < x0 + 16; x++)
			for (int z = z0; z < z0 + 16; z++) {
				int y = alt(l, x, z);
				var b = l.getBiome(p.set(x, acqua, z));
				if (!b.is(Biomes.SWAMP) && !b.is(Biomes.MANGROVE_SWAMP)) continue;
				// acqua più alta del mare (pozze delle falde a 61-63): la porto al livello del mare, come i fiumi
				int sup = l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
				if (sup > acqua && sup <= acqua + 3 && !l.getFluidState(p.set(x, sup, z)).isEmpty()) {
					for (int k = acqua + 1; k <= sup; k++) l.setBlock(p.set(x, k, z), Blocks.AIR.defaultBlockState(), 2);
					l.setBlock(p.set(x, acqua, z), Blocks.WATER.defaultBlockState(), 2);
					l.setBlock(p.set(x, acqua - 1, z), Blocks.MUD.defaultBlockState(), 2);
					fatto = true;
					continue;
				}
				if (y != acqua && y != acqua - 1) continue;
				if (!l.getBlockState(p.set(x, y + 1, z)).isAir()) continue;
				if (Fiumi.tratto(l.getSeed() + 21, x, z, 7) < 0.42) continue;   // chiazze, non tutto allagato
				l.setBlock(p.set(x, acqua, z), Blocks.WATER.defaultBlockState(), 2);
				BlockState fondo = Fiumi.tratto(l.getSeed() + 22, x, z, 5) > 0.7 ? Blocks.CLAY.defaultBlockState() : Blocks.MUD.defaultBlockState();
				l.setBlock(p.set(x, acqua - 1, z), fondo, 2);
				fatto = true;
			}
		return fatto;
	}

	static int alt(WorldGenLevel l, int x, int z) {
		return l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
	}

	static boolean piazza(WorldGenLevel l, RandomSource r, BlockPos o) {
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4;
		int mare = l.getSeaLevel();
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		boolean fatto = false;
		for (int x = x0; x < x0 + 16; x++)
			for (int z = z0; z < z0 + 16; z++) {
				int y = alt(l, x, z);
				if (y < mare || y > 140) continue;
				if (!l.getBlockState(p.set(x, y, z)).is(Blocks.STONE)) continue;
				if (!l.getBlockState(p.set(x, y + 1, z)).isAir()) continue;   // sott'acqua o coperto: lascio stare
				// quasi piano: nessun vicino più alto o più basso di 2 (le pareti restano di pietra)
				boolean piano = true;
				for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
					int v = alt(l, x + d[0], z + d[1]);
					if (Math.abs(v - y) > 2) { piano = false; break; }
				}
				if (!piano) continue;
				var b = l.getBiome(p.set(x, y, z));
				if (b.is(BiomeTags.IS_MOUNTAIN) || b.is(BiomeTags.IS_BADLANDS) || b.is(BiomeTags.IS_BEACH) || b.is(BiomeTags.IS_OCEAN)
					|| b.is(BiomeTags.IS_RIVER) || b.is(Biomes.DESERT) || b.is(Biomes.STONY_SHORE) || b.is(Biomes.WINDSWEPT_GRAVELLY_HILLS)) continue;
				var cima = b.is(Biomes.MUSHROOM_FIELDS) ? Blocks.MYCELIUM : Blocks.GRASS_BLOCK;
				l.setBlock(p.set(x, y, z), cima.defaultBlockState(), 2);
				for (int k = 1; k <= 3; k++)
					if (l.getBlockState(p.set(x, y - k, z)).is(Blocks.STONE)) l.setBlock(p, Blocks.DIRT.defaultBlockState(), 2);
				fatto = true;
			}
		return fatto;
	}
}

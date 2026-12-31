package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Rive dei fiumi: il fiume resta al livello del mare, ma il terreno ai lati sale a gradini (il fiume sembra incassato),
 * con una riva di ghiaia, sabbia o fango secondo il bioma, ciottoli e massi sul fondo, canne ed erba sulle sponde.
 * Gira una volta per chunk e scrive solo nel suo chunk; legge l'acqua dei vicini fino a M blocchi.
 */
public final class Fiumi {
	private Fiumi() {
	}

	static final int M = 7;
	static final net.minecraft.resources.ResourceKey<Biome> PALO = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Names.id("palo_verde_scrub"));

	public static void register() {
		Nature2.feature("rive_fiumi", Fiumi::rive);
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.LOCAL_MODIFICATIONS,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Names.id("rive_fiumi")));
	}

	static boolean fiume(WorldGenLevel l, BlockPos.MutableBlockPos p, int x, int z, int liv) {
		BlockState s = l.getBlockState(p.set(x, liv, z));
		if (!(s.is(Blocks.WATER) || s.is(Blocks.ICE))) return false;
		var bi = l.getBiome(p);
		return bi.is(BiomeTags.IS_RIVER) || bi.is(FiumiMod.CHIAVE_LAGO);
	}

	public static boolean rive(WorldGenLevel l, RandomSource r, BlockPos o) {
		int liv = l.getSeaLevel() - 1;
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4;
		int n = 16 + 2 * M;
		int[][] dist = new int[n][n];
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		java.util.ArrayDeque<int[]> q = new java.util.ArrayDeque<>();
		boolean qualcuno = false;
		for (int i = 0; i < n; i++)
			for (int j = 0; j < n; j++) {
				if (fiume(l, p, x0 - M + i, z0 - M + j, liv)) {
					dist[i][j] = 0;
					q.add(new int[] {i, j});
					qualcuno = true;
				} else dist[i][j] = 99;
			}
		if (!qualcuno) return false;
		// distanza dall'acqua del fiume (a passi di 8 direzioni)
		while (!q.isEmpty()) {
			int[] c = q.poll();
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++) {
					int a = c[0] + dx, b = c[1] + dz;
					if (a < 0 || b < 0 || a >= n || b >= n) continue;
					int nd = dist[c[0]][c[1]] + 1;
					if (nd < dist[a][b] && nd <= M) {
						dist[a][b] = nd;
						q.add(new int[] {a, b});
					}
				}
		}
		for (int i = M; i < M + 16; i++)
			for (int j = M; j < M + 16; j++) {
				int x = x0 - M + i, z = z0 - M + j, d = dist[i][j];
				if (d > M) continue;
				RandomSource rr = RandomSource.create(l.getSeed() ^ (x * 341873128712L) ^ (z * 132897987541L));
				Holder<Biome> b = l.getBiome(p.set(x, liv, z));
				if (d == 0) letto(l, p, x, z, liv, b, rr);
				else sponda(l, p, x, z, liv, d, b, rr);
			}
		return true;
	}

	/** rumore morbido (0..1) a celle di 24 blocchi: decide il materiale di un intero tratto di riva, non blocco per blocco */
	static double tratto(long seme, int x, int z) {
		return tratto(seme, x, z, 24);
	}

	static double tratto(long seme, int x, int z, int c) {
		int cx = Math.floorDiv(x, c), cz = Math.floorDiv(z, c);
		double fx = (x - cx * c) / (double) c, fz = (z - cz * c) / (double) c;
		fx = fx * fx * (3 - 2 * fx);
		fz = fz * fz * (3 - 2 * fz);
		double a = val(seme, cx, cz), b = val(seme, cx + 1, cz), d = val(seme, cx, cz + 1), e = val(seme, cx + 1, cz + 1);
		return (a * (1 - fx) + b * fx) * (1 - fz) + (d * (1 - fx) + e * fx) * fz;
	}

	static double val(long seme, int x, int z) {
		long h = seme ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL);
		h ^= h >>> 31;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 29;
		return (h >>> 11) / (double) (1L << 53);
	}

	static boolean palude(Holder<Biome> b) {
		return b.is(Biomes.SWAMP) || b.is(Biomes.MANGROVE_SWAMP);
	}

	static boolean sabbioso(Holder<Biome> b) {
		return b.is(Biomes.DESERT) || b.is(BiomeTags.IS_BADLANDS) || b.is(BiomeTags.IS_SAVANNA) || b.is(PALO);
	}

	static boolean freddo(Holder<Biome> b) {
		return b.is(BiomeTags.IS_TAIGA) || b.is(Biomes.SNOWY_PLAINS) || b.is(Biomes.GROVE) || b.is(Biomes.FROZEN_RIVER) || b.is(BiomeTags.IS_MOUNTAIN);
	}

	/** il fondo del fiume */
	static void letto(WorldGenLevel l, BlockPos.MutableBlockPos p, int x, int z, int liv, Holder<Biome> b, RandomSource r) {
		int y = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
		if (y >= liv) return;
		BlockState f;
		double t = tratto(l.getSeed() + 7, x, z);
		if (palude(b) || b.is(BiomeTags.IS_JUNGLE)) f = (t > 0.8 ? Blocks.CLAY : Blocks.MUD).defaultBlockState();
		else if (b.is(Biomes.DESERT) || b.is(PALO)) f = Blocks.SAND.defaultBlockState();
		else if (b.is(BiomeTags.IS_BADLANDS)) f = Blocks.RED_SAND.defaultBlockState();
		else f = (t < 0.6 ? Blocks.GRAVEL : Blocks.SAND).defaultBlockState();   // a tratti: ghiaia o sabbia, mai mischiate
		// sassi a chiazze, a filo del fondo (niente blocchi buttati sopra): un tratto di letto sassoso ogni tanto
		if (!palude(b) && !b.is(BiomeTags.IS_JUNGLE) && tratto(l.getSeed() + 3, x, z, 6) > 0.72) {
			int k = r.nextInt(10);
			f = (k < 4 ? Blocks.COBBLESTONE : k < 7 ? Blocks.MOSSY_COBBLESTONE : k < 9 ? Blocks.ANDESITE : Blocks.GRAVEL).defaultBlockState();
		}
		l.setBlock(p.set(x, y, z), f, 2);
		// la tifa nell'acqua bassa
		if (liv - y == 1 && r.nextInt(5) == 0) tifa(l, p.set(x, y + 1, z));
	}

	/** quanto deve essere alto il terreno a d blocchi dall'acqua: un argine basso che sale a 2 e poi torna giù piano */
	static int altezza(int liv, int d) {
		return liv + new int[] {0, 0, 1, 1, 2, 2, 1, 1}[Math.min(d, 7)];
	}

	/** quanto può essere alto al massimo il terreno a d blocchi dall'acqua: la riva si sale camminando */
	static int massimo(int liv, int d, double t) {
		return liv + new int[] {0, 0, 1, 1, 2, 3, 4, 5}[Math.min(d, 7)] + (t > 0.78 ? 1 : 0);   // ogni tanto un tratto più alto
	}

	static void sponda(WorldGenLevel l, BlockPos.MutableBlockPos p, int x, int z, int liv, int d, Holder<Biome> b, RandomSource r) {
		int suolo = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
		int top = l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
		if (top - suolo > 2 || suolo < liv - 1 || suolo > liv + 12) return; // sott'acqua (laghi, mare), sotto un albero o in montagna: lascio stare
		// col mare più basso il terreno resta alto: vicino all'acqua lo abbasso, così dalla riva si esce senza scavare
		int mx = massimo(liv, d, tratto(l.getSeed() + 11, x, z));
		if (suolo > mx && d <= 6) {
			BlockState prima = l.getBlockState(p.set(x, suolo, z));
			for (int y = top; y > mx; y--) l.setBlock(p.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
			l.setBlock(p.set(x, mx, z), prima.is(Blocks.SAND) || prima.is(Blocks.RED_SAND) || prima.is(Blocks.SNOW_BLOCK) ? prima : Blocks.GRASS_BLOCK.defaultBlockState(), 2);
			suolo = mx;
		} else if (top != suolo) return;
		BlockState cima = l.getBlockState(p.set(x, suolo, z));
		if (!(cima.is(Blocks.GRASS_BLOCK) || cima.is(Blocks.DIRT) || cima.is(Blocks.SAND) || cima.is(Blocks.RED_SAND) || cima.is(Blocks.MUD)
			|| cima.is(Blocks.PODZOL) || cima.is(Blocks.COARSE_DIRT) || cima.is(Blocks.GRAVEL) || cima.is(Blocks.SNOW_BLOCK) || cima.is(Blocks.MYCELIUM)))
			return;
		// argine: il terreno sale a gradini (per i deserti e le paludi poco)
		int alto = altezza(liv, palude(b) ? Math.min(d, 2) : d);
		if (suolo < alto) {
			BlockState riemp = sabbioso(b) ? (b.is(BiomeTags.IS_BADLANDS) ? Blocks.RED_SAND : Blocks.SAND).defaultBlockState() : Blocks.DIRT.defaultBlockState();
			for (int y = suolo; y < alto; y++) l.setBlock(p.set(x, y, z), riemp, 2);
			l.setBlock(p.set(x, alto, z), cima.is(Blocks.SAND) || cima.is(Blocks.RED_SAND) ? cima : Blocks.GRASS_BLOCK.defaultBlockState(), 2);
			suolo = alto;
			cima = l.getBlockState(p);
		}
		// la riva vera: i primi 1-2 blocchi
		if (d <= 2 && suolo <= liv + 2) {
			// un materiale per tratto di riva: la striscia lungo l'acqua è tutta uguale per decine di blocchi
			BlockState rv;
			double t = tratto(l.getSeed() + 7, x, z);
			if (palude(b) || b.is(BiomeTags.IS_JUNGLE)) rv = Blocks.MUD.defaultBlockState();
			else if (b.is(BiomeTags.IS_BADLANDS)) rv = Blocks.RED_SAND.defaultBlockState();
			else if (sabbioso(b)) rv = Blocks.SAND.defaultBlockState();
			else if (freddo(b)) rv = Blocks.GRAVEL.defaultBlockState();
			else if (d == 2) rv = cima;   // la striscia è larga un blocco, poi c'è subito l'erba
			else rv = (t < 0.6 ? Blocks.GRAVEL : Blocks.SAND).defaultBlockState();
			l.setBlock(p.set(x, suolo, z), rv, 2);
			cima = rv;
		}
		// piante: canne accanto all'acqua, erba alta e felci sulle sponde (niente ninfee)
		BlockPos su = p.set(x, suolo + 1, z).immutable();
		if (!l.getBlockState(su).isAir()) return;
		if (d == 1 && r.nextInt(4) == 0 && Blocks.SUGAR_CANE.defaultBlockState().canSurvive(l, su)) {
			int h = 1 + r.nextInt(3);
			for (int k = 0; k < h; k++) l.setBlock(su.above(k), Blocks.SUGAR_CANE.defaultBlockState(), 2);
		} else if (cima.is(Blocks.GRASS_BLOCK) && d <= 4 && r.nextInt(3) == 0) {
			if (r.nextInt(4) == 0 && l.getBlockState(su.above()).isAir()) {
				BlockState t = (freddo(b) ? Blocks.LARGE_FERN : Blocks.TALL_GRASS).defaultBlockState();
				l.setBlock(su, t.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER), 2);
				l.setBlock(su.above(), t.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), 2);
			} else l.setBlock(su, (freddo(b) ? Blocks.FERN : Blocks.SHORT_GRASS).defaultBlockState(), 2);
		}
	}

	static void tifa(WorldGenLevel l, BlockPos p) {
		var t = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(Names.id("tifa"));
		BlockState s = t.defaultBlockState();
		if (!s.hasProperty(DoublePlantBlock.HALF) || !l.getBlockState(p.above()).isAir()) return;
		BlockState giu = s.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
		if (giu.hasProperty(BlockStateProperties.WATERLOGGED)) giu = giu.setValue(BlockStateProperties.WATERLOGGED, true);
		l.setBlock(p, giu, 2);
		l.setBlock(p.above(), s.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), 2);
	}
}

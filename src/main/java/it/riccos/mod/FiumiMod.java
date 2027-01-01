package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * Fiumi della mod: lunghi e stretti (5-9 blocchi), seguono le linee dove un rumore morbido passa per lo zero,
 * quindi fanno lunghi giri senza interrompersi. Scorrono al livello del mare e scavano una valle dolce ai lati.
 * Dove il terreno sale troppo (colline, montagne) il fiume si stringe fino a sparire: lì nasce.
 * Gira una volta per chunk, scrive solo nel suo chunk; tutto dipende dal seme, quindi i chunk vicini combaciano.
 */
public final class FiumiMod {
	private FiumiMod() {
	}

	/** quanto lontano dal centro del fiume posso scavare la valle */
	static final int VALLE = 16;   // così il centro del fiume cade sempre nei chunk vicini, che si possono leggere
	/** sopra questa altezza (rispetto all'acqua) il fiume non c'è più */
	static final int MAX_SOPRA = 24;

	private static long semeNoto = Long.MIN_VALUE;
	private static SimplexNoise a, b;

	static synchronized void prepara(long seme) {
		if (seme == semeNoto) return;
		a = new SimplexNoise(RandomSource.create(seme ^ 0x5F1E3A7L));
		b = new SimplexNoise(RandomSource.create(seme ^ 0x2B9D11L));
		semeNoto = seme;
	}

	/** il rumore che decide dove passano i fiumi: il fiume sta dove vale 0 */
	static double n(double x, double z) {
		return a.get(x / 900.0, z / 900.0) + 0.22 * b.get(x / 230.0, z / 230.0);
	}

	/** il bioma lago, preso all'avvio del server */
	static volatile Holder<Biome> LAGO;
	static volatile Holder<Biome> FAGGETA;
	static final net.minecraft.resources.ResourceKey<Biome> CHIAVE_LAGO = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Names.id("lake"));
	static final int[][] INTORNO = {{3, 0}, {-3, 0}, {0, 3}, {0, -3}, {2, 2}, {2, -2}, {-2, 2}, {-2, -2}};

	/**
	 * Il fiume vanilla largo più di 20 blocchi diventa lago: un punto di fiume è lago se a 12 blocchi in tutte le direzioni
	 * (11 in diagonale) c'è ancora fiume. Le coordinate sono a quarti di chunk (4 blocchi).
	 */
	public static final ThreadLocal<net.minecraft.world.level.levelgen.RandomState> STATO = new ThreadLocal<>();
	/** per thread: lo stato e il suo risolutore senza cache (si può chiedere il bioma ovunque, anche fuori dal chunk) */
	private static final ThreadLocal<Object[]> GLOBALE = new ThreadLocal<>();

	public static net.minecraft.world.level.biome.NoiseBiomeResolver avvolgi(net.minecraft.world.level.biome.NoiseBiomeResolver r, net.minecraft.world.level.biome.BiomeSource src) {
		if (Boolean.getBoolean("riccos.puro")) return r;   // per i confronti con vanilla
		Holder<Biome> lago = LAGO;
		var rs = STATO.get();
		if (lago == null || rs == null) return r;
		Object[] g = GLOBALE.get();
		if (g == null || g[0] != rs) {
			g = new Object[] {rs, src.createUncachedResolver(rs)};
			GLOBALE.set(g);
		}
		var fuori = (net.minecraft.world.level.biome.NoiseBiomeResolver) g[1];
		java.util.Map<Long, Object[]> colonne = new java.util.HashMap<>();
		return (qx, qy, qz) -> {
			Holder<Biome> h = r.getNoiseBiome(qx, qy, qz);
			if (qy < 10 || qy > 40) return h;   // solo vicino alla superficie (y 40-163)
			if (!h.is(Biomes.RIVER)) {
				if (sottile(h)) return h;
				// via le macchie piccole (meno di circa 200-400 blocchi): si decide una volta ogni 8x8 blocchi, all'altezza del mare
				long k = ((long) (qx >> 1) << 32) ^ ((qz >> 1) & 0xffffffffL);
				Object[] c;
				synchronized (colonne) {
					c = colonne.get(k);
				}
				if (c == null) {
					int cx = (qx & ~1) + 1, cz = (qz & ~1) + 1;
					Holder<Biome> base = fuori.getNoiseBiome(cx, 16, cz);
					Holder<Biome> sos = sostituto(base, fuori, cx, 16, cz);
					c = new Object[] {base, sos};
					synchronized (colonne) {
						colonne.put(k, c);
					}
				}
				Holder<Biome> esito;
				if (h == c[0]) esito = c[1] != null ? (Holder<Biome>) c[1] : h;
				else {
					// qui il bioma è diverso da quello all'altezza del mare (puntini sparsi): lo controllo a parte
					long k2 = k * 31 + System.identityHashCode(h);
					Object[] d;
					synchronized (colonne) {
						d = colonne.get(k2);
					}
					if (d == null) {
						Holder<Biome> sos = sostituto(h, fuori, (qx & ~1) + 1, qy, (qz & ~1) + 1);
						d = new Object[] {sos};
						synchronized (colonne) {
							colonne.put(k2, d);
						}
					}
					esito = d[0] != null ? (Holder<Biome>) d[0] : h;
				}
				// faggete: in certe grandi zone (circa 1500 blocchi) tutte le foreste diventano faggete, intere
				Holder<Biome> fag = FAGGETA;
				if (fag != null && esito.is(Biomes.FOREST) && faggeta(fuori, rs, qx, qz)) return fag;
				return esito;
			}
			for (int[] o : INTORNO) {
				Holder<Biome> v = fuori.getNoiseBiome(qx + o[0], qy, qz + o[1]);
				if (!v.is(Biomes.RIVER)) return h;
			}
			return lago;
		};
	}

	/**
	 * Faggete: ogni foresta diventa faggeta tutta intera oppure per niente, così non ci sono tagli dritti a metà bosco.
	 * Guardo la foresta su una griglia larga (64 blocchi) e la seguo finché continua (un fiume la divide in due foreste):
	 * il punto più a nord-ovest della foresta decide per tutta la foresta. Il risultato resta in memoria.
	 */
	static final int PASSO_F = 16;   // quarti di chunk: 64 blocchi
	static final int MAX_F = 20000;   // oltre questo numero di punti la foresta è enorme: decide il primo pezzo
	private static final java.util.concurrent.ConcurrentHashMap<Long, Boolean> FORESTE = new java.util.concurrent.ConcurrentHashMap<>();
	private static volatile Object statoForeste;

	static boolean faggeta(net.minecraft.world.level.biome.NoiseBiomeResolver fuori, Object rs, int qx, int qz) {
		if (statoForeste != rs) {
			synchronized (FORESTE) {
				if (statoForeste != rs) { FORESTE.clear(); statoForeste = rs; }
			}
		}
		// il punto della griglia più vicino che è foresta
		int gx = Math.floorDiv(qx, PASSO_F), gz = Math.floorDiv(qz, PASSO_F);
		long scelto = Long.MIN_VALUE;
		double best = Double.MAX_VALUE;
		for (int i = -1; i <= 2; i++)
			for (int j = -1; j <= 2; j++) {
				int ax = gx + i, az = gz + j;
				double dx = ax * PASSO_F - qx, dz = az * PASSO_F - qz, d = dx * dx + dz * dz;
				if (d < best && forestaLarga(fuori, ax, az)) { best = d; scelto = chiave(ax, az); }
			}
		if (scelto == Long.MIN_VALUE) return false;   // pezzetto di bosco staccato: resta foresta
		Boolean r = FORESTE.get(scelto);
		if (r != null) return r;
		synchronized (FORESTE) {
			r = FORESTE.get(scelto);
			if (r != null) return r;
			// seguo tutta la foresta
			java.util.ArrayDeque<Long> coda = new java.util.ArrayDeque<>();
			java.util.HashSet<Long> visti = new java.util.HashSet<>();
			coda.add(scelto); visti.add(scelto);
			int mx = Integer.MAX_VALUE, mz = Integer.MAX_VALUE;
			while (!coda.isEmpty() && visti.size() < MAX_F) {
				long k = coda.poll();
				int x = (int) (k >> 32), z = (int) k;
				if (z < mz || z == mz && x < mx) { mx = x; mz = z; }
				int[][] v = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
				for (int[] o : v) {
					long kk = chiave(x + o[0], z + o[1]);
					if (visti.contains(kk) || FORESTE.containsKey(kk)) continue;
					if (forestaLarga(fuori, x + o[0], z + o[1])) { visti.add(kk); coda.add(kk); }
				}
			}
			boolean si = Fiumi.val(SEME_CELLE + 7, mx, mz) < QUOTA_F;
			for (long k : visti) FORESTE.put(k, si);
			return si;
		}
	}
	/** quante foreste diventano faggete */
	static final double QUOTA_F = 0.35;
	static long chiave(int x, int z) { return ((long) x << 32) ^ (z & 0xffffffffL); }
	static boolean forestaLarga(net.minecraft.world.level.biome.NoiseBiomeResolver fuori, int gx, int gz) {
		Holder<Biome> b = fuori.getNoiseBiome(gx * PASSO_F, 16, gz * PASSO_F);
		return b.is(Biomes.FOREST);
	}

	/** 24 punti attorno: 8 a 64 blocchi, 8 a 128 e 8 a 192 (in quarti di chunk) */
	static final int[][] ANELLO;
	static {
		ANELLO = new int[24][];
		int i = 0;
		for (int r : new int[] {16, 32, 48})
			for (int k = 0; k < 8; k++) {
				double a = k * Math.PI / 4 + r * 0.01;
				ANELLO[i++] = new int[] {(int) Math.round(Math.cos(a) * r), (int) Math.round(Math.sin(a) * r)};
			}
	}

	static final int CELLA = 48;   // quarti di chunk: 192 blocchi
	static final long SEME_CELLE = 918273645L;

	/** biomi che restano sottili per natura: non li tocco e non li uso per riempire */
	static boolean sottile(Holder<Biome> b) {
		return b.is(BiomeTags.IS_RIVER) || b.is(BiomeTags.IS_OCEAN) || b.is(BiomeTags.IS_BEACH) || b.is(CHIAVE_LAGO)
			|| b.is(Biomes.STONY_SHORE) || b.is(Biomes.DRIPSTONE_CAVES) || b.is(Biomes.LUSH_CAVES) || b.is(Biomes.DEEP_DARK)
			|| b.is(BiomeTags.IS_MOUNTAIN);
	}

	/**
	 * Via i micro biomi: guardo 24 punti attorno (a 64, 128 e 192 blocchi). Se meno di 6 hanno lo stesso bioma,
	 * è una macchia piccola (meno di circa 200-400 blocchi): prendo il bioma più comune attorno.
	 * Si decide una volta per pezzo di 16x16 blocchi, all'altezza del mare, così costa poco.
	 */
	static Holder<Biome> sostituto(Holder<Biome> h, net.minecraft.world.level.biome.NoiseBiomeResolver fuori, int qx, int qy, int qz) {
		if (sottile(h)) return null;
		java.util.Map<Holder<Biome>, Integer> conta = new java.util.HashMap<>();
		int uguali = 0;
		for (int[] o : ANELLO) {
			Holder<Biome> v = fuori.getNoiseBiome(qx + o[0], qy, qz + o[1]);
			if (v == h) uguali++;
			else if (!sottile(v)) conta.merge(v, 1, Integer::sum);
		}
		if (uguali >= 6) return null;
		Holder<Biome> meglio = null;
		int max = 0;
		for (var e : conta.entrySet()) if (e.getValue() > max) { max = e.getValue(); meglio = e.getKey(); }
		return max >= 8 ? meglio : null;
	}

	public static void register() {
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTING.register(sv ->
			LAGO = sv.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)
				.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Names.id("lake"))).orElse(null));
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTING.register(sv ->
			FAGGETA = sv.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)
				.get(TerraBlenderBiomes.FAGGETA).orElse(null));
		Nature2.feature("mod_rivers", FiumiMod::scava);
		// i fiumi scavati a mano escono a pezzi (laghetti in fila): spenti. I fiumi veri si faranno cambiando la forma del terreno.
		if (Boolean.getBoolean("riccos.fiumiMod")) net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.LAKES,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Names.id("mod_rivers")));
	}

	static boolean vietato(Holder<Biome> bi) {
		return bi.is(BiomeTags.IS_OCEAN) || bi.is(BiomeTags.IS_RIVER) || bi.is(CHIAVE_LAGO) || bi.is(BiomeTags.IS_BEACH) || bi.is(BiomeTags.IS_MOUNTAIN)
			|| bi.is(Biomes.DESERT) || bi.is(BiomeTags.IS_BADLANDS) || bi.is(Biomes.STONY_SHORE) || bi.is(Biomes.MUSHROOM_FIELDS);
	}

	static final java.util.concurrent.atomic.AtomicLong[] CONTA = {new java.util.concurrent.atomic.AtomicLong(), new java.util.concurrent.atomic.AtomicLong(), new java.util.concurrent.atomic.AtomicLong(), new java.util.concurrent.atomic.AtomicLong()};

	static void conta(int i) {
		long n = CONTA[i].incrementAndGet();
		if (i == 0 && n % 1000 == 0 && Boolean.getBoolean("riccos.debug"))
			ColoriEstesi.LOG.info("[riccos] fiumi: chunk {} vicini {} colonne {} acqua {}", n, CONTA[1].get(), CONTA[2].get(), CONTA[3].get());
	}

	public static boolean scava(WorldGenLevel l, RandomSource r, BlockPos o) {
		conta(0);
		long seme = l.getSeed();
		prepara(seme);
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4;
		int liv = l.getSeaLevel() - 1;
		// prima un controllo veloce: il chunk è vicino a un fiume?
		double c = n(x0 + 8, z0 + 8);
		double gx0 = (n(x0 + 10, z0 + 8) - n(x0 + 6, z0 + 8)) / 4, gz0 = (n(x0 + 8, z0 + 10) - n(x0 + 8, z0 + 6)) / 4;
		double g0 = Math.sqrt(gx0 * gx0 + gz0 * gz0);
		if (g0 > 1e-9 && Math.abs(c) / g0 > VALLE + 30) return false;
		conta(1);

		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		boolean fatto = false;
		for (int x = x0; x < x0 + 16; x++)
			for (int z = z0; z < z0 + 16; z++) {
				double v = n(x, z);
				double gx = (n(x + 1, z) - n(x - 1, z)) / 2, gz = (n(x, z + 1) - n(x, z - 1)) / 2;
				double g2 = gx * gx + gz * gz;
				if (g2 < 1e-14) continue;
				double d = Math.abs(v) / Math.sqrt(g2);
				if (d > VALLE) continue;
				// il punto del centro del fiume più vicino: la sua altezza decide se il fiume qui c'è
				int cx = (int) Math.round(x - v * gx / g2), cz = (int) Math.round(z - v * gz / g2);
				cx = Math.max(x0 - 16, Math.min(x0 + 31, cx));
				cz = Math.max(z0 - 16, Math.min(z0 + 31, cz));
				int hc = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, cx, cz) - 1;
				if (hc < liv - 3) continue;   // mare o fiume vanilla: lì c'è già l'acqua
				// mezza larghezza: 2,5-4,5 blocchi (fiume largo 5-9), si stringe dove sale verso la sorgente
				double w = 2.5 + 2.0 * Fiumi.tratto(seme + 5, x, z, 200);
				double sale = (liv + MAX_SOPRA - hc) / 8.0;
				if (sale <= 0) continue;
				if (sale < 1) w *= sale;
				if (w < 0.6) continue;
				Holder<Biome> bi = l.getBiome(p.set(x, liv, z));
				if (vietato(bi)) continue;
				conta(2);
				fatto |= colonna(l, p, x, z, d, w, liv, bi, seme);
			}
		return fatto;
	}

	static boolean colonna(WorldGenLevel l, BlockPos.MutableBlockPos p, int x, int z, double d, double w, int liv, Holder<Biome> bi, long seme) {
		int s = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
		int acqua = l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
		if (acqua > s && !l.getBlockState(p.set(x, acqua, z)).getFluidState().isEmpty()) return false;   // c'è già acqua: lascio stare
		BlockState cima = l.getBlockState(p.set(x, s, z));
		boolean erba = cima.is(Blocks.GRASS_BLOCK) || cima.is(Blocks.PODZOL) || cima.is(Blocks.MYCELIUM) || cima.is(Blocks.DIRT) || cima.is(Blocks.COARSE_DIRT);
		BlockState superficie = erba ? (cima.is(Blocks.DIRT) ? Blocks.GRASS_BLOCK.defaultBlockState() : cima) : cima.isAir() ? Blocks.GRASS_BLOCK.defaultBlockState() : cima;
		double t = Fiumi.tratto(seme + 7, x, z);
		if (d <= w) {
			// alveo: profondo 1-3 blocchi, più profondo in mezzo
			int fondo = liv - 1 - (int) Math.round(2.0 * (1 - d / w));
			for (int y = Math.max(s, liv) + 2; y > liv; y--) svuota(l, p.set(x, y, z));
			for (int y = liv; y > fondo; y--) l.setBlock(p.set(x, y, z), Blocks.WATER.defaultBlockState(), 2);
			conta(3);
			BlockState f;
			if (Fiumi.palude(bi) || bi.is(BiomeTags.IS_JUNGLE)) f = (t > 0.8 ? Blocks.CLAY : Blocks.MUD).defaultBlockState();
			else f = (t < 0.6 ? Blocks.GRAVEL : Blocks.SAND).defaultBlockState();
			if (Fiumi.tratto(seme + 3, x, z, 6) > 0.74) {
				double k = Fiumi.tratto(seme + 9, x, z, 2);
				f = (k < 0.4 ? Blocks.COBBLESTONE : k < 0.7 ? Blocks.MOSSY_COBBLESTONE : Blocks.ANDESITE).defaultBlockState();
			}
			l.setBlock(p.set(x, fondo, z), f, 2);
			for (int y = fondo - 1; y > fondo - 4; y--)
				if (!l.getBlockState(p.set(x, y, z)).isSolid()) l.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
			// erba sul fondo dove l'acqua è alta 2-3
			if (liv - fondo >= 2 && Fiumi.val(seme + 13, x, z) < 0.25)
				l.setBlock(p.set(x, fondo + 1, z), Blocks.SEAGRASS.defaultBlockState(), 2);
			return true;
		}
		// riva e valle: il terreno sale piano dall'acqua, così si esce camminando
		double fuori = d - w;
		int max = liv + (int) Math.floor(fuori * 1.15);
		if (fuori < 2.2) {
			// argine: mai più basso dell'acqua, sennò scappa
			if (s < liv) {
				for (int y = s + 1; y <= liv; y++) l.setBlock(p.set(x, y, z), Blocks.DIRT.defaultBlockState(), 2);
				l.setBlock(p.set(x, liv, z), superficie, 2);
				return true;
			}
		}
		if (s <= max) return false;
		if (s - max > 20) return false;   // parete troppo alta: la lascio (il fiume è stretto in una gola)
		for (int y = s + 2; y > max; y--) svuota(l, p.set(x, y, z));
		BlockState top = superficie;
		// striscia di ghiaia o sabbia lungo l'acqua, a tratti
		if (fuori < 1.3 && erba) top = t < 0.5 ? Blocks.GRAVEL.defaultBlockState() : t < 0.8 ? Blocks.SAND.defaultBlockState() : superficie;
		if (top.is(Blocks.GRASS_BLOCK) || top.is(Blocks.PODZOL) || top.is(Blocks.MYCELIUM)) {
			for (int y = max - 1; y > max - 3; y--) {
				BlockState sotto = l.getBlockState(p.set(x, y, z));
				if (sotto.is(Blocks.STONE) || sotto.isAir()) l.setBlock(p, Blocks.DIRT.defaultBlockState(), 2);
			}
		}
		l.setBlock(p.set(x, max, z), top, 2);
		return true;
	}

	/** toglie un blocco (anche piante e neve), ma non i liquidi */
	static void svuota(WorldGenLevel l, BlockPos p) {
		BlockState s = l.getBlockState(p);
		if (!s.isAir() && s.getFluidState().isEmpty()) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
	}
}

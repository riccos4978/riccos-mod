package it.riccos.mod;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Alberi dei legni nuovi: forme disegnate a mano (anteprime approvate), con un po' di caso ogni volta. Solo tronchi, niente blocchi di legno. */
public final class AlberiNuovi {
	private AlberiNuovi() {
	}

	/** Forma dell'albero: 'L' tronco (con il suo asse), 'F' foglie. */
	static final class Forma {
		final Map<BlockPos, Character> v = new HashMap<>();
		final Map<BlockPos, Direction.Axis> asse = new HashMap<>();
		final Random r;

		Forma(long seme) {
			r = new Random(seme);
		}

		void log(int x, int y, int z, Direction.Axis a) {
			BlockPos p = new BlockPos(x, y, z);
			v.put(p, 'L');
			asse.putIfAbsent(p, a);
		}

		void foglia(int x, int y, int z) {
			v.putIfAbsent(new BlockPos(x, y, z), 'F');
		}

		/** Linea di tronchi: i blocchi si toccano sempre di faccia; l'asse segue la direzione del tratto. */
		void linea(int[] a, int[] b) {
			int n = Math.max(Math.max(Math.abs(b[0] - a[0]), Math.abs(b[1] - a[1])), Math.max(Math.abs(b[2] - a[2]), 1));
			int[] prev = null;
			for (int i = 0; i <= n; i++) {
				int[] p = {(int) Math.round(a[0] + (b[0] - a[0]) * (double) i / n), (int) Math.round(a[1] + (b[1] - a[1]) * (double) i / n), (int) Math.round(a[2] + (b[2] - a[2]) * (double) i / n)};
				if (prev != null) {
					int[] q = prev.clone();
					for (int ax : new int[] {1, 0, 2}) {
						if (q[ax] != p[ax]) {
							q[ax] = p[ax];
							log(q[0], q[1], q[2], ax == 1 ? Direction.Axis.Y : ax == 0 ? Direction.Axis.X : Direction.Axis.Z);
						}
					}
				}
				Direction.Axis ax = Direction.Axis.Y;
				if (prev != null && p[1] == prev[1]) ax = p[0] != prev[0] ? Direction.Axis.X : Direction.Axis.Z;
				log(p[0], p[1], p[2], ax);
				prev = p;
			}
		}

		void curva(int[]... pts) {
			for (int i = 0; i + 1 < pts.length; i++) linea(pts[i], pts[i + 1]);
		}

		double u(double a, double b) {
			return a + r.nextDouble() * (b - a);
		}

		int[] tronco(int x, int z, int h, double piega) {
			int[] p = {x, 0, z};
			for (int i = 0; i < h; i++) {
				int[] q = p.clone();
				if (piega > 0 && r.nextDouble() < piega) q[0] += r.nextBoolean() ? 1 : -1;
				q[1]++;
				linea(p, q);
				p = q;
			}
			return p;
		}

		int[] ramo(int[] s, double dx, double dz, int lung, double salita, double curva) {
			double x = s[0], y = s[1], z = s[2];
			int[] prev = s;
			for (int i = 0; i < lung; i++) {
				x += dx + u(-curva, curva);
				z += dz + u(-curva, curva);
				y += salita * (1 - i / (double) (lung + 1)) + 0.3;
				int[] p = {(int) Math.round(x), (int) Math.round(y), (int) Math.round(z)};
				linea(prev, p);
				prev = p;
			}
			return prev;
		}

		void ciuffo(int[] c, int rx, int ry, double pendenti, double buchi, boolean piatto) {
			for (int x = -rx - 1; x <= rx + 1; x++)
				for (int z = -rx - 1; z <= rx + 1; z++) {
					double rr = Math.sqrt(x * x + z * z) / (rx + u(-0.6, 0.6));
					if (rr > 1) continue;
					int alto = Math.max(1, (int) Math.round(ry * Math.sqrt(1 - rr * rr) + u(-0.4, 0.4)));
					int basso = piatto ? 0 : -alto / 2;
					for (int y = basso; y < alto; y++) if (r.nextDouble() > buchi || rr < 0.5) foglia(c[0] + x, c[1] + y, c[2] + z);
					if (rr > 0.6 && r.nextDouble() < pendenti) {
						int k = 2 + r.nextInt(2);
						for (int i = 1; i <= k; i++) foglia(c[0] + x, c[1] + basso - i, c[2] + z);
					}
				}
		}

		void disco(int cx, int cy, int cz, int rag) {
			for (int x = -rag; x <= rag; x++)
				for (int z = -rag; z <= rag; z++)
					if (x * x + z * z <= rag * rag + 0.5) foglia(cx + x, cy, cz + z);
			for (int[] d : new int[][] {{rag, 0}, {-rag, 0}, {0, rag}, {0, -rag}}) foglia(cx + d[0], cy - 1, cz + d[1]);
		}
	}

	// ---------------- forme disegnate e approvate: lette da data/riccos/alberi/<legno>_<n>.json ----------------
	static final Map<String, java.util.List<Map<BlockPos, String>>> FORME = new HashMap<>();

	static java.util.List<Map<BlockPos, String>> forme(String legno) {
		return FORME.computeIfAbsent(legno, k -> {
			java.util.List<Map<BlockPos, String>> l = new java.util.ArrayList<>();
			for (int i = 0; ; i++) {
				var in = AlberiNuovi.class.getResourceAsStream("/data/riccos/alberi/" + k + "_" + i + ".json");
				if (in == null) break;
				Map<BlockPos, String> m = new HashMap<>();
				try (var rd = new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)) {
					for (var el : com.google.gson.JsonParser.parseReader(rd).getAsJsonArray()) {
						var a = el.getAsJsonArray();
						m.put(new BlockPos(a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt()), a.get(3).getAsString());
					}
				} catch (java.io.IOException e) { throw new RuntimeException(e); }
				l.add(m);
			}
			return l;
		});
	}

	/** Una delle forme approvate, a caso: tronchi col loro asse, foglie ('F') e foglie fiorite ('G'). */
	static Forma disegnata(String legno, long s) {
		Forma f = new Forma(s);
		var l = forme(legno);
		for (var e : l.get(f.r.nextInt(l.size())).entrySet()) {
			BlockPos p = e.getKey(); String t = e.getValue();
			if (t.startsWith("L")) f.log(p.getX(), p.getY(), p.getZ(), t.equals("Lx") ? Direction.Axis.X : t.equals("Lz") ? Direction.Axis.Z : Direction.Axis.Y);
			else f.v.putIfAbsent(p, t.charAt(0));
		}
		return f;
	}

	// ---------------- forme ----------------
	static Forma jacaranda(long s) {
		Forma f = new Forma(s);
		int[][] P = {{4, 3, 3, 35, 0, 5}, {3, 4, 3, 50, 25, 4}, {5, 2, 3, 25, 0, 6}, {2, 4, 4, 60, 30, 4}};
		int[] p = P[f.r.nextInt(4)];
		int[] t = f.tronco(0, 0, p[5], p[4] / 100.0);
		for (int k = 0; k < p[0]; k++) {
			double a = k / (double) p[0] * 6.28 + f.u(-0.4, 0.4);
			int[] e = f.ramo(t, Math.cos(a) * 0.9, Math.sin(a) * 0.9, p[1] + f.r.nextInt(3) - 1, 0.9, 0.35);
			f.ciuffo(e, p[2] - f.r.nextInt(2), 2, p[3] / 100.0, 0.08, true);
		}
		return f;
	}

	static Forma faggio(long s) {
		Forma f = new Forma(s);
		int[][] P = {{7, 3, 4, 3, 0}, {9, 2, 3, 4, 0}, {6, 5, 3, 2, 0}, {8, 4, 5, 3, 1}};
		int[] p = P[f.r.nextInt(4)];
		int[] t = f.tronco(0, 0, p[0], 0);
		if (p[4] == 1) for (int[] d : new int[][] {{1, 0}, {0, 1}, {1, 1}}) f.tronco(d[0], d[1], p[0] - 2, 0);
		int[][] rad = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
		for (int i = 0; i < 3; i++) f.log(rad[i][0], 0, rad[i][1], Direction.Axis.Y);
		f.ciuffo(new int[] {t[0], t[1] - 1, t[2]}, p[2], p[3], 0, 0.05, false);
		for (int k = 0; k < p[1]; k++) {
			double a = f.u(0, 6.28);
			int y0 = p[0] / 2 + f.r.nextInt(Math.max(1, p[0] - p[0] / 2));
			int[] e = f.ramo(new int[] {0, y0, 0}, Math.cos(a), Math.sin(a), 3, 0.6, 0.2);
			f.ciuffo(new int[] {e[0], e[1] + 1, e[2]}, p[2] - 1, p[3], 0, 0.06, false);
		}
		return f;
	}

	static Forma paloVerde(long s) {
		Forma f = new Forma(s);
		int[][] P = {{4, 5, 2, 0}, {3, 6, 2, 0}, {5, 4, 2, 1}, {2, 6, 2, 0}};
		int[] p = P[f.r.nextInt(4)];
		for (int k = 0; k < p[0]; k++) {
			double a = k / (double) p[0] * 6.28 + f.u(-0.5, 0.5);
			int[] e = f.ramo(new int[] {0, 0, 0}, Math.cos(a) * 0.55, Math.sin(a) * 0.55, p[1] + f.r.nextInt(3) - 1, p[3] == 1 ? 0.5 : 0.9, 0.45);
			f.ciuffo(e, p[2], p[3] == 1 ? 1 : 2, 0, 0.55, true);
		}
		return f;
	}

	static void cappello(Forma f, int[] t, int r, int pendenti) {
		cappello(f, t, r, pendenti, 2, 4);
	}

	static void cappello(Forma f, int[] t, int r, int pendenti, int lmin, int lmax) {
		for (int x = -r; x <= r; x++)
			for (int z = -r; z <= r; z++) {
				double d = Math.sqrt(x * x + z * z);
				if (d > r + 0.4) continue;
				boolean bordo = d > r - 1;
				for (int y = 0; y < (bordo ? 1 : 2); y++) f.foglia(t[0] + x, t[1] + 1 + y - (bordo ? 1 : 0), t[2] + z);
			}
		for (int k = 0; k < pendenti; k++) {
			double a = f.u(0, 6.28);
			int x = t[0] + (int) Math.round(Math.cos(a) * r), z = t[2] + (int) Math.round(Math.sin(a) * r);
			int l = lmin + f.r.nextInt(lmax - lmin + 1);
			for (int y = 0; y < l; y++) f.foglia(x, t[1] - 1 - y, z);
		}
	}

	static Forma anime(long s) {
		Forma f = new Forma(s);
		switch (f.r.nextInt(4)) {
			case 0 -> { // fungo delle anime: gambo curvo e cappello a cupola, con i filamenti che pendono
				int[] t = {1, 8, 1};
				f.curva(new int[] {0, 0, 0}, new int[] {0, 3, 0}, new int[] {1, 5, 0}, t);
				cappello(f, t, 3, 6);
			}
			case 1 -> { // fungo doppio: due gambi dalla stessa base, due cappelli
				int[] a = {-2, 7, -1}, b = {2, 9, 1};
				f.curva(new int[] {0, 0, 0}, new int[] {0, 2, 0}, new int[] {-1, 4, 0}, a);
				f.curva(new int[] {0, 0, 0}, new int[] {1, 3, 0}, new int[] {2, 5, 1}, b);
				cappello(f, a, 3, 4);
				cappello(f, b, 2, 4);
			}
			case 2 -> { // fungo a due piani: cappellino a metà del gambo e cappello grande in cima
				int[] t = {1, 11, 1};
				f.curva(new int[] {0, 0, 0}, new int[] {0, 4, 0}, new int[] {1, 7, 0}, t);
				cappello(f, new int[] {0, 5, 0}, 2, 3, 1, 2);
				cappello(f, t, 3, 6, 2, 4);
			}
			default -> { // fungo piangente: dal cappello ricadono ciocche lunghe e rade
				int[] t = {-1, 9, -1};
				f.curva(new int[] {0, 0, 0}, new int[] {0, 3, 0}, new int[] {-1, 6, 0}, t);
				cappello(f, t, 3, 0);
				for (int a = 0; a < 9; a++) {
					double ang = a / 9.0 * 6.28;
					int x = t[0] + (int) Math.round(Math.cos(ang) * 3.3), z = t[2] + (int) Math.round(Math.sin(ang) * 3.3);
					int l = 3 + f.r.nextInt(5);
					for (int y = 0; y < l; y++) f.foglia(x, t[1] - y, z);
				}
			}
		}
		return f;
	}

	static Forma pagoda(long s) {
		Forma f = new Forma(s);
		switch (f.r.nextInt(4)) {
			case 0 -> {
				f.tronco(0, 0, 13, 0);
				f.disco(0, 5, 0, 4); f.disco(0, 9, 0, 3); f.disco(0, 13, 0, 2); f.foglia(0, 14, 0);
			}
			case 1 -> {
				f.tronco(0, 0, 9, 0);
				f.disco(0, 5, 0, 4); f.disco(0, 9, 0, 3); f.foglia(0, 10, 0);
			}
			case 2 -> {
				f.tronco(0, 0, 16, 0);
				f.disco(0, 5, 0, 4); f.disco(0, 9, 0, 3); f.disco(0, 12, 0, 3); f.disco(0, 16, 0, 2); f.foglia(0, 17, 0);
			}
			default -> {
				f.curva(new int[] {0, 0, 0}, new int[] {0, 4, 0}, new int[] {1, 7, 0}, new int[] {2, 10, 1}, new int[] {2, 13, 1});
				f.disco(0, 5, 0, 4); f.disco(1, 9, 0, 3); f.disco(2, 13, 1, 2); f.foglia(2, 14, 1);
			}
		}
		return f;
	}

	// ---------------- piazzamento ----------------
	static boolean libero(WorldGenLevel l, BlockPos p) {
		BlockState s = l.getBlockState(p);
		return s.isAir() || s.canBeReplaced() || s.getBlock() instanceof LeavesBlock || s.getBlock() instanceof net.minecraft.world.level.block.SaplingBlock;
	}

	static boolean piazza(WorldGenLevel l, BlockPos o, Forma f, String legno) {
		Block log = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("riccos", legno + "_log"));
		Block foglie = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("riccos", legno + "_leaves"));
		Block fiorite = BuiltInRegistries.BLOCK.getOptional(Identifier.fromNamespaceAndPath("riccos", legno + "_flowering_leaves")).orElse(foglie);
		int giro = f.r.nextInt(4);
		Map<BlockPos, Character> m = new HashMap<>();
		Map<BlockPos, Direction.Axis> ax = new HashMap<>();
		for (var e : f.v.entrySet()) {
			BlockPos p = e.getKey();
			int x = p.getX(), z = p.getZ();
			for (int i = 0; i < giro; i++) { int t = x; x = -z; z = t; }
			BlockPos q = o.offset(x, p.getY(), z);
			m.put(q, e.getValue());
			Direction.Axis a = f.asse.getOrDefault(p, Direction.Axis.Y);
			if (giro % 2 == 1 && a != Direction.Axis.Y) a = a == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
			ax.put(q, a);
		}
		boolean largo = legno.equals("baobab");
		for (var e : m.entrySet()) {
			if (e.getValue() != 'L' || e.getKey().equals(o) || libero(l, e.getKey())) continue;
			BlockState c = l.getBlockState(e.getKey());
			if (largo && e.getKey().getY() <= o.getY() + 2 && (c.is(net.minecraft.tags.BlockTags.DIRT) || c.is(net.minecraft.tags.BlockTags.SAND) || c.is(net.minecraft.tags.BlockTags.TERRACOTTA))) continue;
			return false;
		}
		// distanza delle foglie dal tronco, come le foglie vanilla: oltre 6 non le metto (cadrebbero)
		Map<BlockPos, Integer> dist = new HashMap<>();
		ArrayDeque<BlockPos> coda = new ArrayDeque<>();
		for (var e : m.entrySet()) if (e.getValue() == 'L') { dist.put(e.getKey(), 0); coda.add(e.getKey()); }
		while (!coda.isEmpty()) {
			BlockPos p = coda.poll();
			int d = dist.get(p);
			if (d >= 6) continue;
			for (Direction dir : Direction.values()) {
				BlockPos q = p.relative(dir);
				if (m.get(q) != null && m.get(q) != 'L' && !dist.containsKey(q)) { dist.put(q, d + 1); coda.add(q); }
			}
		}
		for (var e : m.entrySet()) {
			BlockPos p = e.getKey();
			if (e.getValue() == 'L') {
				l.setBlock(p, log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, ax.get(p)), 3);
				// radici: sotto la base del baobab il tronco scende finché trova terra (niente tronco sospeso sui pendii)
				if (largo && p.getY() == o.getY())
					for (int k = 1; k <= 5 && libero(l, p.below(k)); k++) l.setBlock(p.below(k), log.defaultBlockState(), 3);
			}
			else if (dist.containsKey(p) && libero(l, p) && !(l.getBlockState(p).getBlock() instanceof LeavesBlock && l.getBlockState(p).getBlock() != foglie && l.getBlockState(p).getBlock() != fiorite))
				l.setBlock(p, (e.getValue() == 'G' ? fiorite : foglie).defaultBlockState().setValue(LeavesBlock.DISTANCE, dist.get(p)).setValue(LeavesBlock.PERSISTENT, false), 3);
		}
		if (largo) {   // qualche frutto appeso sotto la cupola
			Block frutto = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("riccos", "frutto_baobab"));
			for (var e : m.entrySet())
				if (e.getValue() == 'F' && f.r.nextInt(12) == 0 && l.getBlockState(e.getKey()).is(foglie) && l.isEmptyBlock(e.getKey().below()))
					l.setBlock(e.getKey().below(), frutto.defaultBlockState(), 3);
		}
		return true;
	}

	public static void registra() {
		// terreno dell'End: pietra dell'End coperta da uno strato blu notte e viola, come il nylium del Nether
		Fango.blocco("void_nylium", net.minecraft.world.level.block.Block::new, net.minecraft.world.level.block.Blocks.END_STONE);
		// foglie fiorite del palo verde: in mezzo a quelle verdi, a macchie
		Block pvFoglie = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("riccos", "palo_verde_leaves"));
		Block fiorite = Fiori.blocco("palo_verde_flowering_leaves", new net.minecraft.world.level.block.UntintedParticleLeavesBlock(0.01F,
			net.minecraft.core.particles.ColorParticleOption.create(net.minecraft.core.particles.ParticleTypes.TINTED_LEAVES, 0xFFE8C640), java.util.Optional.empty(),
			Fiori.pr("palo_verde_flowering_leaves", pvFoglie)));
		Fiori.oggetto("palo_verde_flowering_leaves", new net.minecraft.world.item.BlockItem(fiorite, Fiori.ip("palo_verde_flowering_leaves").useBlockDescriptionPrefix()));
		((net.minecraft.world.level.block.FireBlock) net.minecraft.world.level.block.Blocks.FIRE).setFlammable(fiorite, 30, 60);
		// le forme sono quelle disegnate e approvate (anteprime in tools/alberi)
		Natura2.feature("albero_baobab", (l, r, o) -> piazza(l, o, disegnata("baobab", r.nextLong()), "baobab"));
		Natura2.feature("albero_jacaranda", (l, r, o) -> piazza(l, o, disegnata("jacaranda", r.nextLong()), "jacaranda"));
		Natura2.feature("albero_beech", (l, r, o) -> piazza(l, o, disegnata("beech", r.nextLong()), "beech"));
		Natura2.feature("albero_palo_verde", (l, r, o) -> piazza(l, o, disegnata("palo_verde", r.nextLong()), "palo_verde"));
		Natura2.feature("albero_spirit", (l, r, o) -> piazza(l, o, anime(r.nextLong()), "spirit"));
		Natura2.feature("albero_void", (l, r, o) -> piazza(l, o, pagoda(r.nextLong()), "void"));
		// strato di nylium dell'End: una chiazza irregolare sulla pietra dell'End scoperta
		Natura2.feature("nylium_end", (l, r, o) -> {
			Block ny = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("riccos", "void_nylium"));
			int rag = 4 + r.nextInt(4);
			boolean fatto = false;
			for (int x = -rag; x <= rag; x++)
				for (int z = -rag; z <= rag; z++) {
					if (x * x + z * z > rag * rag + r.nextInt(rag + 1)) continue;
					for (int y = 5; y >= -6; y--) {
						BlockPos p = o.offset(x, y, z);
						if (l.getBlockState(p).is(net.minecraft.world.level.block.Blocks.END_STONE) && l.getBlockState(p.above()).isAir()) {
							l.setBlock(p, ny.defaultBlockState(), 2);
							fatto = true;
							break;
						}
					}
				}
			return fatto;
		});
		// petali caduti: tappeti di fiori viola sotto le chiome delle jacarande
		Natura2.feature("petali_jacaranda", (l, r, o) -> {
			Block fiori = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("riccos", "fiori_viola"));
			Block foglie = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("riccos", "jacaranda_leaves"));
			boolean fatto = false;
			for (int i = 0; i < 64; i++) {
				BlockPos p = o.offset(r.nextInt(15) - 7, r.nextInt(7) - 3, r.nextInt(15) - 7);
				if (!l.isEmptyBlock(p) || !l.getBlockState(p.below()).is(net.minecraft.tags.BlockTags.DIRT)) continue;
				boolean sotto = false;
				for (int y = 1; y < 10 && !sotto; y++) sotto = l.getBlockState(p.above(y)).is(foglie);
				if (!sotto) continue;
				l.setBlock(p, fiori.defaultBlockState().setValue(net.minecraft.world.level.block.FlowerBedBlock.AMOUNT, 1 + r.nextInt(4))
					.setValue(net.minecraft.world.level.block.FlowerBedBlock.FACING, net.minecraft.core.Direction.Plane.HORIZONTAL.getRandomDirection(r))
					.setValue(Natura2.Sassi.VARIANTE, Gruppetti.varianteDi(p)), 2);
				fatto = true;
			}
			return fatto;
		});
		// dove nascono
		aggiungi("patch_lavanda", net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.PLAINS,
			net.minecraft.world.level.biome.Biomes.SUNFLOWER_PLAINS, net.minecraft.world.level.biome.Biomes.MEADOW, net.minecraft.world.level.biome.Biomes.FLOWER_FOREST));
		aggiungi("faggi_sparsi", net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.FOREST,
			net.minecraft.world.level.biome.Biomes.BIRCH_FOREST, net.minecraft.world.level.biome.Biomes.OLD_GROWTH_BIRCH_FOREST));
		aggiungi("palo_verde_sparsi", net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.DESERT)
			.or(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_BADLANDS)));
		aggiungi("alberi_anime", net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.SOUL_SAND_VALLEY));
		// bosco delle anime nel Nether: il terreno diventa suolo e sabbia delle anime, poi crescono gli alberi
		var boscoAnime = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Identifier.fromNamespaceAndPath("riccos", "spirit_forest"));
		Natura2.feature("suolo_anime", (l, r, o) -> {
			int x0 = o.getX() & ~15, z0 = o.getZ() & ~15;
			boolean fatto = false;
			for (int dx = 0; dx < 16; dx++)
				for (int dz = 0; dz < 16; dz++)
					for (int y = 120; y > 8; y--) {
						BlockPos p = new BlockPos(x0 + dx, y, z0 + dz);
						if (!l.getBlockState(p).is(net.minecraft.world.level.block.Blocks.NETHERRACK) || !l.getBlockState(p.above()).isAir()) continue;
						if (!l.getBiome(p.above()).is(boscoAnime)) continue;
						l.setBlock(p, (r.nextInt(10) < 7 ? net.minecraft.world.level.block.Blocks.SOUL_SOIL : net.minecraft.world.level.block.Blocks.SOUL_SAND).defaultBlockState(), 2);
						if (r.nextBoolean()) l.setBlock(p.below(), net.minecraft.world.level.block.Blocks.SOUL_SOIL.defaultBlockState(), 2);
						fatto = true;
					}
			return fatto;
		});
		net.fabricmc.fabric.api.biome.v1.NetherBiomes.addNetherBiome(boscoAnime,
			net.minecraft.world.level.biome.Climate.parameters(-0.35F, -0.35F, 0F, 0F, 0F, 0F, 0.05F));
		// bosco dell'End sulle isole esterne
		net.fabricmc.fabric.api.biome.v1.TheEndBiomes.addHighlandsBiome(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME,
			Identifier.fromNamespaceAndPath("riccos", "void_forest")), 1.0);
	}

	static void aggiungi(String n, java.util.function.Predicate<net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext> sel) {
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(sel, net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath("riccos", n)));
	}
}

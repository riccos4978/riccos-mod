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
public final class NewTrees {
	private NewTrees() {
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

		void leaf(int x, int y, int z) {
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

		void curvePath(int[]... pts) {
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



		void disc(int cx, int cy, int cz, int rag) {
			for (int x = -rag; x <= rag; x++)
				for (int z = -rag; z <= rag; z++)
					if (x * x + z * z <= rag * rag + 0.5) leaf(cx + x, cy, cz + z);
			for (int[] d : new int[][] {{rag, 0}, {-rag, 0}, {0, rag}, {0, -rag}}) leaf(cx + d[0], cy - 1, cz + d[1]);
		}
	}

	// ---------------- forme disegnate e approvate: lette da data/riccos/alberi/<legno>_<n>.json ----------------
	static final Map<String, java.util.List<Map<BlockPos, String>>> FORME = new HashMap<>();

	static java.util.List<Map<BlockPos, String>> forme(String woodSet) {
		return FORME.computeIfAbsent(woodSet, k -> {
			java.util.List<Map<BlockPos, String>> l = new java.util.ArrayList<>();
			for (int i = 0; ; i++) {
				var in = NewTrees.class.getResourceAsStream("/data/riccos/alberi/" + k + "_" + i + ".json");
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
	static Forma drawnShape(String woodSet, long s) {
		Forma f = new Forma(s);
		var l = forme(woodSet);
		Map<BlockPos, String> scelta = l.get(f.r.nextInt(l.size()));
		if (woodSet.equals("beech")) {
			// altezze diverse, così la chioma non fa un soffitto piatto: tronco più corto, normale o più lungo
			float h = f.r.nextFloat();
			scelta = faggioGrande(scelta, f.r, h < 0.2F ? -2 : h < 0.4F ? -1 : h < 0.6F ? 0 : h < 0.75F ? 1 : h < 0.9F ? 2 : 4);
		}
		for (var e : scelta.entrySet()) {
			BlockPos p = e.getKey(); String t = e.getValue();
			if (t.startsWith("L")) f.log(p.getX(), p.getY(), p.getZ(), t.equals("Lx") ? Direction.Axis.X : t.equals("Lz") ? Direction.Axis.Z : Direction.Axis.Y);
			else f.v.putIfAbsent(p, t.charAt(0));
		}
		return f;
	}

	/**
	 * Faggio più imponente: il tronco si allunga di 2 blocchi (tutto quello dal terzo strato in su sale di 2)
	 * e la chioma si infittisce, con foglie in più attaccate di lato e sotto a quelle disegnate.
	 */
	static Map<BlockPos, String> faggioGrande(Map<BlockPos, String> forma, Random r) {
		return faggioGrande(forma, r, 2);
	}

	/** alzata: di quanti blocchi sale tutto quello dal terzo strato in su (il tronco in mezzo si allunga di tanto) */
	static Map<BlockPos, String> faggioGrande(Map<BlockPos, String> forma, Random r, int alzata) {
		Map<BlockPos, String> m = new HashMap<>();
		for (var e : forma.entrySet()) {
			BlockPos p = e.getKey();
			if (alzata < 0) {
				// più basso del disegno: tolgo gli strati 2..(1-alzata) e abbasso quello che sta sopra
				if (p.getY() < 2) m.put(p, e.getValue());
				else if (p.getY() >= 2 - alzata) m.put(p.above(alzata), e.getValue());
				continue;
			}
			if (p.getY() >= 2) m.put(p.above(alzata), e.getValue()); else m.put(p, e.getValue());
			if (p.getY() == 2 && e.getValue().equals("Ly")) for (int k = 0; k < alzata; k++) m.put(p.above(k), "Ly");
		}
		java.util.List<BlockPos> foglie = new java.util.ArrayList<>();
		for (var e : m.entrySet()) if (e.getValue().equals("F")) foglie.add(e.getKey());
		int minimo = Integer.MAX_VALUE;
		for (BlockPos q : foglie) minimo = Math.min(minimo, q.getY());
		for (BlockPos q : foglie)
			for (Direction d : new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN}) {
				BlockPos v = q.relative(d);
				if (m.containsKey(v) || v.getY() < minimo || r.nextFloat() >= 0.35F) continue;
				m.put(v, "F");
			}
		return m;
	}

	/**
	 * Faggio gigante: uno dei faggi disegnati (già allungato e infittito) ingrandito di una volta e mezza attorno al tronco.
	 * Il tronco 2x2 diventa 3x3, la chioma più larga e più alta; ogni blocco nuovo copia quello del disegno più vicino.
	 */
	static Forma faggioGigante(long s) {
		Forma f = new Forma(s);
		var l = forme("beech");
		Map<BlockPos, String> base = faggioGrande(l.get(f.r.nextInt(l.size())), f.r);
		int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE, minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
		for (BlockPos p : base.keySet()) {
			minX = Math.min(minX, p.getX()); maxX = Math.max(maxX, p.getX()); minY = Math.min(minY, p.getY()); maxY = Math.max(maxY, p.getY());
			minZ = Math.min(minZ, p.getZ()); maxZ = Math.max(maxZ, p.getZ());
		}
		// centro del tronco: la media dei tronchi in piedi del primo strato
		double cx = 0, cz = 0; int n = 0;
		for (var e : base.entrySet()) if (e.getKey().getY() == 1 && e.getValue().equals("Ly")) { cx += e.getKey().getX(); cz += e.getKey().getZ(); n++; }
		if (n > 0) { cx /= n; cz /= n; }
		double k = 1.5;
		final double fcx = cx, fcz = cz;
		java.util.function.DoubleUnaryOperator sx = v -> Math.round((v - fcx) * k + fcx), sz = v -> Math.round((v - fcz) * k + fcz);
		for (int x = (int) Math.floor((minX - cx) * k + cx) - 1; x <= (int) Math.ceil((maxX - cx) * k + cx) + 1; x++)
			for (int z = (int) Math.floor((minZ - cz) * k + cz) - 1; z <= (int) Math.ceil((maxZ - cz) * k + cz) + 1; z++)
				for (int y = minY; y <= (int) Math.ceil(maxY * k) + 1; y++) {
					BlockPos src = new BlockPos((int) Math.floor((x - cx) / k + cx + 0.5), y <= 0 ? y : (int) Math.floor(y / k + 0.5), (int) Math.floor((z - cz) / k + cz + 0.5));
					String t = base.get(src);
					if (t == null) continue;
					if (t.startsWith("L")) {
						// il tronco 2x2 diventa 3x3; i rami no: restano larghi un blocco (solo nella loro direzione si allungano)
						boolean tronco = t.equals("Ly") && Math.abs(src.getX() - cx) <= 0.6 && Math.abs(src.getZ() - cz) <= 0.6;
						if (!tronco) {
							boolean okx = t.equals("Lx") || x == sx.applyAsDouble(src.getX());
							boolean okz = t.equals("Lz") || z == sz.applyAsDouble(src.getZ());
							boolean oky = t.equals("Ly") || y == Math.round(src.getY() * k);
							if (!(okx && okz && oky)) continue;
						}
						f.log(x, y, z, t.equals("Lx") ? Direction.Axis.X : t.equals("Lz") ? Direction.Axis.Z : Direction.Axis.Y);
					}
					else f.v.putIfAbsent(new BlockPos(x, y, z), t.charAt(0));
				}
		// rami sparsi in più: corti, larghi un blocco, dal tronco verso fuori, ognuno con un ciuffo di foglie in punta
		int cima = 0;
		for (var e : f.v.entrySet()) if (e.getValue() == 'L' && Math.abs(e.getKey().getX() - cx) <= 1.5 && Math.abs(e.getKey().getZ() - cz) <= 1.5) cima = Math.max(cima, e.getKey().getY());
		Direction[] lati = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
		for (int n2 = 3 + f.r.nextInt(4); n2 > 0 && cima > 6; n2--) {
			Direction d = lati[f.r.nextInt(4)];
			int y = 4 + f.r.nextInt(Math.max(1, cima - 6));
			int x = (int) Math.round(cx) + d.getStepX(), z = (int) Math.round(cz) + d.getStepZ();
			int lung = 2 + f.r.nextInt(3);
			for (int i = 0; i < lung; i++) {
				x += d.getStepX(); z += d.getStepZ();
				if (i == lung - 1 && f.r.nextBoolean()) y++;   // la punta sale un po'
				f.log(x, y, z, d.getAxis());
			}
			for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = 0; dy <= 1; dy++)
				if (Math.abs(dx) + Math.abs(dz) + dy <= 2 && f.r.nextFloat() < 0.85F) f.leaf(x + dx, y + dy, z + dz);
		}
		return f;
	}

	// ---------------- forme ----------------



	static void mushroomCap(Forma f, int[] t, int r, int pendenti) {
		mushroomCap(f, t, r, pendenti, 2, 4);
	}

	static void mushroomCap(Forma f, int[] t, int r, int pendenti, int lmin, int lmax) {
		for (int x = -r; x <= r; x++)
			for (int z = -r; z <= r; z++) {
				double d = Math.sqrt(x * x + z * z);
				if (d > r + 0.4) continue;
				boolean bordo = d > r - 1;
				for (int y = 0; y < (bordo ? 1 : 2); y++) f.leaf(t[0] + x, t[1] + 1 + y - (bordo ? 1 : 0), t[2] + z);
			}
		for (int k = 0; k < pendenti; k++) {
			double a = f.u(0, 6.28);
			int x = t[0] + (int) Math.round(Math.cos(a) * r), z = t[2] + (int) Math.round(Math.sin(a) * r);
			int l = lmin + f.r.nextInt(lmax - lmin + 1);
			for (int y = 0; y < l; y++) f.leaf(x, t[1] - 1 - y, z);
		}
	}

	static Forma anime(long s) {
		Forma f = new Forma(s);
		switch (f.r.nextInt(4)) {
			case 0 -> { // fungo delle anime: gambo curvo e cappello a cupola, con i filamenti che pendono
				int[] t = {1, 8, 1};
				f.curvePath(new int[] {0, 0, 0}, new int[] {0, 3, 0}, new int[] {1, 5, 0}, t);
				mushroomCap(f, t, 3, 6);
			}
			case 1 -> { // fungo doppio: due gambi dalla stessa base, due cappelli
				int[] a = {-2, 7, -1}, b = {2, 9, 1};
				f.curvePath(new int[] {0, 0, 0}, new int[] {0, 2, 0}, new int[] {-1, 4, 0}, a);
				f.curvePath(new int[] {0, 0, 0}, new int[] {1, 3, 0}, new int[] {2, 5, 1}, b);
				mushroomCap(f, a, 3, 4);
				mushroomCap(f, b, 2, 4);
			}
			case 2 -> { // fungo a due piani: cappellino a metà del gambo e cappello grande in cima
				int[] t = {1, 11, 1};
				f.curvePath(new int[] {0, 0, 0}, new int[] {0, 4, 0}, new int[] {1, 7, 0}, t);
				mushroomCap(f, new int[] {0, 5, 0}, 2, 3, 1, 2);
				mushroomCap(f, t, 3, 6, 2, 4);
			}
			default -> { // fungo piangente: dal cappello ricadono ciocche lunghe e rade
				int[] t = {-1, 9, -1};
				f.curvePath(new int[] {0, 0, 0}, new int[] {0, 3, 0}, new int[] {-1, 6, 0}, t);
				mushroomCap(f, t, 3, 0);
				for (int a = 0; a < 9; a++) {
					double ang = a / 9.0 * 6.28;
					int x = t[0] + (int) Math.round(Math.cos(ang) * 3.3), z = t[2] + (int) Math.round(Math.sin(ang) * 3.3);
					int l = 3 + f.r.nextInt(5);
					for (int y = 0; y < l; y++) f.leaf(x, t[1] - y, z);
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
				f.disc(0, 5, 0, 4); f.disc(0, 9, 0, 3); f.disc(0, 13, 0, 2); f.leaf(0, 14, 0);
			}
			case 1 -> {
				f.tronco(0, 0, 9, 0);
				f.disc(0, 5, 0, 4); f.disc(0, 9, 0, 3); f.leaf(0, 10, 0);
			}
			case 2 -> {
				f.tronco(0, 0, 16, 0);
				f.disc(0, 5, 0, 4); f.disc(0, 9, 0, 3); f.disc(0, 12, 0, 3); f.disc(0, 16, 0, 2); f.leaf(0, 17, 0);
			}
			default -> {
				f.curvePath(new int[] {0, 0, 0}, new int[] {0, 4, 0}, new int[] {1, 7, 0}, new int[] {2, 10, 1}, new int[] {2, 13, 1});
				f.disc(0, 5, 0, 4); f.disc(1, 9, 0, 3); f.disc(2, 13, 1, 2); f.leaf(2, 14, 1);
			}
		}
		return f;
	}

	// ---------------- piazzamento ----------------
	static boolean isFree(WorldGenLevel l, BlockPos p) {
		BlockState s = l.getBlockState(p);
		return s.isAir() || s.canBeReplaced() || s.getBlock() instanceof LeavesBlock || s.getBlock() instanceof net.minecraft.world.level.block.SaplingBlock;
	}

	static boolean placeShape(WorldGenLevel l, BlockPos o, Forma f, String woodSet) {
		Block log = BuiltInRegistries.BLOCK.getValue(Names.id(woodSet + "_log"));
		Block foglie = BuiltInRegistries.BLOCK.getValue(Names.id(woodSet + "_leaves"));
		Block fiorite = BuiltInRegistries.BLOCK.getOptional(Names.id(woodSet + "_flowering_leaves")).orElse(foglie);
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
		boolean largo = woodSet.equals("baobab");
		// faggio: sotto ogni pezzo di tronco della base (anche le radici storte di lato) ci vuole terra vera,
		// così non nasce sul bordo di un dirupo con il tronco sospeso o i monconi nel vuoto
		if (woodSet.equals("beech"))
			for (var e : m.entrySet())
				if (e.getValue() == 'L' && e.getKey().getY() <= o.getY() && !l.getBlockState(e.getKey().below()).is(net.minecraft.tags.BlockTags.SUBSTRATE_OVERWORLD)) return false;
		for (var e : m.entrySet()) {
			if (e.getValue() != 'L' || e.getKey().equals(o) || isFree(l, e.getKey())) continue;
			BlockState c = l.getBlockState(e.getKey());
			if (largo && e.getKey().getY() <= o.getY() + 2 && (c.is(net.minecraft.tags.BlockTags.SUBSTRATE_OVERWORLD) || c.is(net.minecraft.tags.BlockTags.SAND) || c.is(net.minecraft.tags.BlockTags.TERRACOTTA))) continue;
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
				// radici: sotto la base il tronco scende finché trova terra (niente tronco sospeso sui pendii, vale per tutti gli alberi)
				if (p.getY() == o.getY() && ax.get(p) == Direction.Axis.Y)
					for (int k = 1; k <= 5 && isFree(l, p.below(k)); k++) l.setBlock(p.below(k), log.defaultBlockState(), 3);
			}
			else if (dist.containsKey(p) && isFree(l, p) && !(l.getBlockState(p).getBlock() instanceof LeavesBlock && l.getBlockState(p).getBlock() != foglie && l.getBlockState(p).getBlock() != fiorite))
				l.setBlock(p, (e.getValue() == 'G' ? fiorite : foglie).defaultBlockState().setValue(LeavesBlock.DISTANCE, dist.get(p)).setValue(LeavesBlock.PERSISTENT, false), 3);
		}
		if (largo) {   // qualche frutto appeso sotto la cupola
			Block frutto = BuiltInRegistries.BLOCK.getValue(Names.id("frutto_baobab"));
			for (var e : m.entrySet())
				if (e.getValue() == 'F' && f.r.nextInt(12) == 0 && l.getBlockState(e.getKey()).is(foglie) && l.isEmptyBlock(e.getKey().below()))
					l.setBlock(e.getKey().below(), frutto.defaultBlockState(), 3);
		}
		return true;
	}

	public static void register() {
		// terreno dell'End: pietra dell'End coperta da uno strato blu notte e viola, come il nylium del Nether
		Mud.registerBlock("void_nylium", net.minecraft.world.level.block.Block::new, net.minecraft.world.level.block.Blocks.END_STONE);
		// foglie fiorite del palo verde: in mezzo a quelle verdi, a macchie
		Block pvFoglie = BuiltInRegistries.BLOCK.getValue(Names.id("palo_verde_leaves"));
		Block fiorite = Flowers.registerBlock("palo_verde_flowering_leaves", new net.minecraft.world.level.block.UntintedParticleLeavesBlock(0.01F,
			net.minecraft.core.particles.ColorParticleOption.create(net.minecraft.core.particles.ParticleTypes.TINTED_LEAVES, 0xFFE8C640), java.util.Optional.empty(),
			Flowers.pr("palo_verde_flowering_leaves", pvFoglie)));
		Flowers.registerItem("palo_verde_flowering_leaves", new net.minecraft.world.item.BlockItem(fiorite, Flowers.ip("palo_verde_flowering_leaves").useBlockDescriptionPrefix()));
		((net.minecraft.world.level.block.FireBlock) net.minecraft.world.level.block.Blocks.FIRE).setFlammable(fiorite, 30, 60);
		// le forme sono quelle disegnate e approvate (anteprime in tools/alberi)
		Nature2.feature("albero_baobab", (l, r, o) -> placeShape(l, o, drawnShape("baobab", r.nextLong()), "baobab"));
		Nature2.feature("albero_jacaranda", (l, r, o) -> placeShape(l, o, drawnShape("jacaranda", r.nextLong()), "jacaranda"));
		// faggio gigante col tronco 3x3: uno su 8 nella faggeta, molto raro dagli arboscelli (uno su 40)
		Nature2.feature("albero_beech", (l, r, o) -> placeShape(l, o, r.nextInt(40) == 0 ? faggioGigante(r.nextLong()) : drawnShape("beech", r.nextLong()), "beech"));
		Nature2.feature("faggio_bosco", (l, r, o) -> placeShape(l, o, r.nextInt(8) == 0 ? faggioGigante(r.nextLong()) : drawnShape("beech", r.nextLong()), "beech"));
		Nature2.feature("albero_palo_verde", (l, r, o) -> placeShape(l, o, drawnShape("palo_verde", r.nextLong()), "palo_verde"));
		Nature2.feature("albero_spirit", (l, r, o) -> placeShape(l, o, anime(r.nextLong()), "spirit"));
		Nature2.feature("albero_void", (l, r, o) -> placeShape(l, o, pagoda(r.nextLong()), "void"));
		// strato di nylium dell'End: una chiazza irregolare sulla pietra dell'End scoperta
		Nature2.feature("nylium_end", (l, r, o) -> {
			Block ny = BuiltInRegistries.BLOCK.getValue(Names.id("void_nylium"));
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
		Nature2.feature("petali_jacaranda", (l, r, o) -> {
			Block fiori = BuiltInRegistries.BLOCK.getValue(Names.id("fiori_viola"));
			Block foglie = BuiltInRegistries.BLOCK.getValue(Names.id("jacaranda_leaves"));
			boolean fatto = false;
			for (int i = 0; i < 64; i++) {
				BlockPos p = o.offset(r.nextInt(15) - 7, r.nextInt(7) - 3, r.nextInt(15) - 7);
				if (!l.isEmptyBlock(p) || !l.getBlockState(p.below()).is(net.minecraft.tags.BlockTags.SUBSTRATE_OVERWORLD)) continue;
				boolean sotto = false;
				for (int y = 1; y < 10 && !sotto; y++) sotto = l.getBlockState(p.above(y)).is(foglie);
				if (!sotto) continue;
				l.setBlock(p, fiori.defaultBlockState().setValue(net.minecraft.world.level.block.FlowerBedBlock.AMOUNT, 1 + r.nextInt(4))
					.setValue(net.minecraft.world.level.block.FlowerBedBlock.FACING, net.minecraft.core.Direction.Plane.HORIZONTAL.getRandomDirection(r))
					.setValue(Nature2.Sassi.VARIANTE, SmallPiles.variantOf(p)), 2);
				fatto = true;
			}
			return fatto;
		});
		// dove nascono
		addTo("patch_lavanda", net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.PLAINS,
			net.minecraft.world.level.biome.Biomes.SUNFLOWER_PLAINS, net.minecraft.world.level.biome.Biomes.MEADOW, net.minecraft.world.level.biome.Biomes.FLOWER_FOREST));
		// gli alberi nuovi stanno solo nei loro biomi (faggeta, macchia di palo verde, bosco delle anime): niente nei biomi vanilla,
		// tranne palme e baobab che sono altrove
		// bosco delle anime nel Nether: il terreno diventa suolo e sabbia delle anime, poi crescono gli alberi
		var boscoAnime = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Names.id("spirit_forest"));
		Nature2.feature("suolo_anime", (l, r, o) -> {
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
			// clima caldo e secco, attaccato alla valle delle anime (0, -0.5): i due biomi si toccano come deserto e savana,
			// e lontano dagli altri punti del Nether il bosco viene grande
			net.minecraft.world.level.biome.Climate.parameters(0.35F, -0.65F, 0F, 0F, 0F, 0F, 0F));
		// bosco dell'End sulle isole esterne
		net.fabricmc.fabric.api.biome.v1.TheEndBiomes.addHighlandsBiome(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME,
			Names.id("void_forest")), 1.0);
	}

	static void addTo(String n, java.util.function.Predicate<net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext> sel) {
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(sel, net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Names.id(n)));
	}
}

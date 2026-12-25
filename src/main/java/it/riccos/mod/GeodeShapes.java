package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Geodes con forme nuove: uovo bitorzoluto, due lobi, bolle, camino rettangolare, vena verticale, vena ramificata.
 *  Ogni forma è una "distanza" approssimata dal vuoto: <0 vuoto, 0..1 gemma, 1..2 calcite, 2..3 basalto liscio. */
public class GeodeShapes {
	interface Forma { double d(double x, double y, double z); }

	/** Rumore morbido: somma di onde con fasi casuali, per pareti bitorzolute. */
	static final class Rumore {
		final double[][] o = new double[7][5];
		Rumore(RandomSource r) {
			for (double[] w : o) { w[0] = 0.25 + r.nextDouble() * 0.35; w[1] = 0.25 + r.nextDouble() * 0.35; w[2] = 0.25 + r.nextDouble() * 0.35; w[3] = r.nextDouble() * 6.3; w[4] = 0.6 + r.nextDouble() * 0.8; }
		}
		double v(double x, double y, double z) {
			double s = 0; for (double[] w : o) s += w[4] * Math.sin(w[0] * x + w[1] * y + w[2] * z + w[3]); return s / 3.2;
		}
	}

	static Forma blob(double cx, double cy, double cz, double rx, double ry, double rz, Rumore n, double amp) {
		double m = Math.min(rx, Math.min(ry, rz));
		return (x, y, z) -> {
			double dx = (x - cx) / rx, dy = (y - cy) / ry, dz = (z - cz) / rz;
			return Math.sqrt(dx * dx + dy * dy + dz * dz) * m - m + amp * n.v(x, y, z);
		};
	}

	static Forma tubeShape(double[][] p, double[] rag, Rumore n, double amp) {
		return (x, y, z) -> {
			double best = 99;
			for (int i = 0; i < p.length - 1; i++) {
				double[] a = p[i], b = p[i + 1];
				double abx = b[0] - a[0], aby = b[1] - a[1], abz = b[2] - a[2];
				double l2 = abx * abx + aby * aby + abz * abz; if (l2 == 0) l2 = 1;
				double t = Math.max(0, Math.min(1, ((x - a[0]) * abx + (y - a[1]) * aby + (z - a[2]) * abz) / l2));
				double qx = a[0] + t * abx - x, qy = a[1] + t * aby - y, qz = a[2] + t * abz - z;
				best = Math.min(best, Math.sqrt(qx * qx + qy * qy + qz * qz) - (rag[i] + (rag[i + 1] - rag[i]) * t));
			}
			return best + amp * n.v(x, y, z);
		};
	}

	static Forma union(Forma... f) {
		return (x, y, z) -> { double m = 99; for (Forma g : f) m = Math.min(m, g.d(x, y, z)); return m; };
	}

	/** Sceglie una delle 6 forme. Coordinate relative all'origine (y verso l'alto). */
	static Forma scegli(RandomSource r, Rumore n, int[] alto) {
		double k = 0.85 + r.nextDouble() * 0.3;   // dimensione che cambia da geode a geode
		switch (r.nextInt(6)) {
			case 0: alto[0] = 9; return blob(0, 0, 0, 6 * k, 8 * k, 6 * k, n, 1.6);
			case 1: alto[0] = 7; return union(blob(-4 * k, 0, -1, 5.5 * k, 6 * k, 5.5 * k, n, 1.3), blob(4 * k, -1, 2, 5 * k, 5.5 * k, 5 * k, n, 1.3));
			case 2: {
				alto[0] = 7;
				double[][] b = {{-4, -2, -3, 4.5}, {4, -2, -4, 4}, {0, 4, 1, 5}, {5, 3, 5, 3.5}, {-5, 3, 4, 3.2}};
				Forma[] f = new Forma[b.length * 2 - 1];
				for (int i = 0; i < b.length; i++) f[i] = blob(b[i][0] * k, b[i][1] * k, b[i][2] * k, b[i][3] * k, b[i][3] * k * 0.95, b[i][3] * k, n, 1.1);
				for (int i = 0; i < b.length - 1; i++)
					f[b.length + i] = tubeShape(new double[][]{{b[i][0] * k, b[i][1] * k, b[i][2] * k}, {b[i + 1][0] * k, b[i + 1][1] * k, b[i + 1][2] * k}}, new double[]{1.4, 1.4}, n, 0.3);
				return union(f);
			}
			case 3: {   // camino rettangolare
				double h = 26 * k; alto[0] = (int) (h / 2) + 2;
				return (x, y, z) -> {
					double t = (y + h / 2) / h;
					if (t < 0 || t > 1) return 3 + Math.abs(t - 0.5) * 10;
					double cx = 1.2 * Math.sin(t * 3.2), cz = 0.8 * Math.sin(t * 2.1 + 1);
					double rr = 5.6 + 1.2 * Math.pow(Math.max(0, Math.sin(t * Math.PI * 2.6)), 1.5) - 0.8 * t;
					if (t < 0.08) rr *= t / 0.08 * 0.7 + 0.3;
					if (t > 0.9) rr *= Math.max(0.2, (1 - t) / 0.1);
					double a = rr * 1.25 * k, b = rr * 0.8 * k;
					double dd = Math.pow(Math.pow(Math.abs(x - cx) / a, 4) + Math.pow(Math.abs(z - cz) / b, 4), 0.25);
					return (dd - 1) * Math.min(a, b) + 0.7 * n.v(x, y, z);
				};
			}
			case 4: {   // vena verticale: fessura alta e sottile, chiusa in cima e in fondo
				double h = 26 * k; alto[0] = (int) (h / 2) + 2;
				return (x, y, z) -> {
					double cx = 1.5 * Math.sin(y / 4), w = 1.6 + 0.5 * Math.sin(y / 3);
					double prof = 7 - Math.abs(y) * 0.3;
					double fessura = Math.max(Math.abs(x - cx) - w, Math.abs(z) - prof);
					return Math.max(fessura, Math.abs(y) - h / 2) + 0.6 * n.v(x, y, z);
				};
			}
			default: {  // vena ramificata
				alto[0] = 5;
				double[][] tr = new double[6][]; double[][] r1 = new double[6][], r2 = new double[6][], r3 = new double[6][];
				for (int i = 0; i < 6; i++) {
					double t = i / 5.0;
					tr[i] = new double[]{-13 + 12 * t, 0, Math.sin(t * 3)};
					r1[i] = new double[]{-1 + 14 * t, 4 * t, -7 * t};
					r2[i] = new double[]{-1 + 14 * t, -3 * t, t};
					r3[i] = new double[]{-1 + 12 * t, 2 * t, 8 * t};
				}
				double[] rg = {2.2, 2.0, 1.8, 1.7, 1.6, 1.4};
				return union(tubeShape(tr, new double[]{2.6, 2.6, 2.6, 2.6, 2.6, 2.6}, n, 0.8), tubeShape(r1, rg, n, 0.8), tubeShape(r2, rg, n, 0.8), tubeShape(r3, rg, n, 0.8));
			}
		}
	}

	static Block b(String n) { return BuiltInRegistries.BLOCK.getValue(Flowers.id(n)); }

	static boolean generateGeode(String gemma, WorldGenLevel l, RandomSource r, BlockPos o) {
		// il geode (fino a 18 blocchi dal centro con il guscio) deve stare nei chunk vicini: si parte dal centro del chunk,
		// altrimenti il gioco rifiuta i blocchi messi troppo lontano e il guscio resta bucato
		o = new BlockPos((o.getX() & ~15) + 8, o.getY(), (o.getZ() & ~15) + 8);
		Rumore n = new Rumore(r);
		int[] alto = {8};
		Forma f = scegli(r, n, alto);
		boolean ame = gemma.equals("amethyst");
		Block gem = ame ? Blocks.AMETHYST_BLOCK : b(gemma + "_block"), bud = ame ? Blocks.BUDDING_AMETHYST : b("budding_" + gemma);
		Block[] fasi = ame ? new Block[]{Blocks.SMALL_AMETHYST_BUD, Blocks.MEDIUM_AMETHYST_BUD, Blocks.LARGE_AMETHYST_BUD, Blocks.AMETHYST_CLUSTER}
			: new Block[]{b("small_" + gemma + "_bud"), b("medium_" + gemma + "_bud"), b("large_" + gemma + "_bud"), b(gemma + "_cluster")};
		int R = 15, H = Math.min(18, alto[0] + 5);
		// i geodi sono alti fino a 18 blocchi: se toccherebbero la bedrock non si fanno
		if (o.getY() - H <= l.getMinY() + 5) return false;
		// nelle grotte allagate niente geode: l'acqua entrerebbe nel guscio e lo riempirebbe a metà
		for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) for (int y = -H; y <= H; y++)
			if (f.d(x, y, z) < 3 && !l.getFluidState(o.offset(x, y, z)).isEmpty()) return false;
		// prima si guarda quanta parte del geode cade dentro una grotta
		int celle = 0, inGrotta = 0;
		for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) for (int y = -H; y <= H; y++)
			if (f.d(x, y, z) < 3) { celle++; if (l.getBlockState(o.offset(x, y, z)).isAir()) inGrotta++; }
		// se è quasi tutto nel vuoto verrebbe una palla appesa nella grotta: meglio non farlo
		if (celle == 0 || inGrotta > celle * 0.55) return false;
		// il guscio si costruisce a strati attorno al vuoto interno, così è sempre chiuso da ogni lato:
		// gemma (e gemma germogliante) attaccata al vuoto, poi calcite, poi basalto levigato, anche dove passa una grotta
		java.util.Set<BlockPos> dentro = new java.util.HashSet<>();
		for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) for (int y = -H; y <= H; y++)
			if (f.d(x, y, z) < 0) dentro.add(new BlockPos(x, y, z));
		java.util.Set<BlockPos> usati = new java.util.HashSet<>(dentro);
		java.util.List<java.util.Set<BlockPos>> strati = new java.util.ArrayList<>();
		java.util.Set<BlockPos> bordo = dentro;
		for (int k = 0; k < 3; k++) {
			java.util.Set<BlockPos> nuovo = new java.util.HashSet<>();
			for (BlockPos q : bordo) for (Direction dd : Direction.values()) { BlockPos v = q.relative(dd); if (!usati.contains(v)) nuovo.add(v); }
			usati.addAll(nuovo); strati.add(nuovo); bordo = nuovo;
		}
		java.util.Map<BlockPos, BlockState> messi = new java.util.HashMap<>();
		java.util.List<BlockPos> pareti = new java.util.ArrayList<>();
		for (BlockPos q : dentro) {
			BlockPos p = o.offset(q);
			BlockState c = l.getBlockState(p);
			if (!c.isAir() && !c.is(BlockTags.FEATURES_CANNOT_REPLACE)) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
		}
		Block[] materiali = {null, Blocks.CALCITE, Blocks.SMOOTH_BASALT};
		for (int k = 0; k < 3; k++)
			for (BlockPos q : strati.get(k)) {
				BlockPos p = o.offset(q);
				BlockState c = l.getBlockState(p);
				if (c.is(BlockTags.FEATURES_CANNOT_REPLACE)) continue;
				Block m = k == 0 ? (r.nextFloat() < 0.083F ? bud : gem) : materiali[k];
				l.setBlock(p, m.defaultBlockState(), 2); messi.put(p.immutable(), c);
				if (k == 0) pareti.add(p.immutable());
			}
		// pezzetti staccati (pilastri di basalto, blocchi di gemma appesi): si tiene solo il pezzo più grande del guscio
		java.util.Set<BlockPos> visti = new java.util.HashSet<>();
		java.util.List<java.util.List<BlockPos>> pezzi = new java.util.ArrayList<>();
		for (BlockPos s0 : messi.keySet()) {
			if (!visti.add(s0)) continue;
			java.util.List<BlockPos> pezzo = new java.util.ArrayList<>();
			java.util.ArrayDeque<BlockPos> coda = new java.util.ArrayDeque<>(java.util.List.of(s0));
			while (!coda.isEmpty()) {
				BlockPos q = coda.poll(); pezzo.add(q);
				for (Direction dd : Direction.values()) { BlockPos v = q.relative(dd); if (messi.containsKey(v) && visti.add(v)) coda.add(v); }
			}
			pezzi.add(pezzo);
		}
		pezzi.sort((x1, x2) -> x2.size() - x1.size());
		for (int i = 1; i < pezzi.size(); i++)
			for (BlockPos q : pezzi.get(i)) { l.setBlock(q, messi.get(q), 2); pareti.remove(q); }
		// cristalli solo verso l'interno del geode, non sulle pareti della grotta
		for (BlockPos p : pareti)
			for (Direction d : Direction.values()) {
				BlockPos q = p.relative(d);
				int qx = q.getX() - o.getX(), qy = q.getY() - o.getY(), qz = q.getZ() - o.getZ();
				if (l.getBlockState(q).isAir() && f.d(qx, qy, qz) < 0 && r.nextFloat() < 0.18F) {
					Block fase = fasi[r.nextInt(4)];
					l.setBlock(q, fase.defaultBlockState().setValue(AmethystClusterBlock.FACING, d), 2);
				}
			}
		return true;
	}


	/** Il cristallo del geode è a caso, una possibilità su quattro per ogni gemma, in tutti i biomi. */
	static final String[] TUTTE = {"amethyst", "rose_quartz", "citrine", "sapphire"};

	public static void register() {
		// il geode d'ametista vanilla viene sostituito da quello con le forme nuove, con la stessa frequenza
		Nature2.feature("geode_amethyst", (l, r, o) -> generateGeode(TUTTE[r.nextInt(TUTTE.length)], l, r, o));
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.create(Flowers.id("via_geode_vanilla")).add(net.fabricmc.fabric.api.biome.v1.ModificationPhase.REMOVALS,
			net.fabricmc.fabric.api.biome.v1.BiomeSelectors.all(), ctx -> ctx.getGenerationSettings().removeFeature(
				net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, net.minecraft.resources.Identifier.withDefaultNamespace("amethyst_geode"))));
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
			// dopo minerali, miniere e decorazioni di grotta: prima il guscio veniva bucato sopra e sotto da quello che si generava dopo
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.UNDERGROUND_DECORATION,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Flowers.id("geode_amethyst")));
	}
}

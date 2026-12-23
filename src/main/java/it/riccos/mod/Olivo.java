package it.riccos.mod;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Ulivo: tronco basso, grosso e storto (negli alberi vecchi largo 2x2 alla base, con le radici che escono dal terreno),
 * che si apre in 3-5 rami storti; su ogni ramo una chioma tonda e irregolare, così le chiome insieme fanno una cupola larga.
 */
public final class Olivo {
	private Olivo() {
	}

	static Identifier id(String n) {
		return Identifier.fromNamespaceAndPath("riccos", n);
	}

	public static void registra() {
		Tronco.TIPO = Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE, id("olive_trunk_placer"), new TrunkPlacerType<>(Tronco.CODEC));
		Chioma.TIPO = Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE, id("olive_foliage_placer"), new FoliagePlacerType<>(Chioma.CODEC));
	}

	static BlockState legno() {
		return BuiltInRegistries.BLOCK.getValue(id("olive_log")).defaultBlockState();   // solo tronchi, niente blocchi di legno
	}

	public static class Tronco extends TrunkPlacer {
		public static final MapCodec<Tronco> CODEC = RecordCodecBuilder.mapCodec(i -> trunkPlacerParts(i).apply(i, Tronco::new));
		public static TrunkPlacerType<Tronco> TIPO;

		public Tronco(int a, int b, int c) {
			super(a, b, c);
		}

		@Override
		protected TrunkPlacerType<?> type() {
			return TIPO;
		}

		/** Legno con la corteccia su tutti i lati: per i nodi, le curve e le radici. */
		void nodo(WorldGenLevel l, BiConsumer<BlockPos, BlockState> s, RandomSource r, BlockPos p, TreeFeature cfg) {
			placeLog(l, s, r, p, cfg, x -> legno());
		}

		@Override
		public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel l, BiConsumer<BlockPos, BlockState> s, RandomSource r, int h, BlockPos pos, TreeFeature cfg) {
			List<FoliagePlacer.FoliageAttachment> chiome = new ArrayList<>();
			boolean vecchio = r.nextInt(5) < 2;
			// radici che escono dal terreno attorno alla base
			for (Direction d : Direction.Plane.HORIZONTAL) {
				if (r.nextInt(3) == 0) continue;
				BlockPos q = pos.relative(d);
				if (vecchio && (d == Direction.EAST || d == Direction.SOUTH)) q = q.relative(d);
				if (l.isStateAtPosition(q.below(), st -> !st.isAir())) nodo(l, s, r, q, cfg);
			}
			// tronco: largo 2x2 negli ulivi vecchi per i primi due blocchi, poi si torce
			BlockPos.MutableBlockPos m = pos.mutable();
			Direction torsione = Direction.Plane.HORIZONTAL.getRandomDirection(r);
			for (int i = 0; i < h; i++) {
				if (vecchio && i < 2) {
					for (BlockPos q : new BlockPos[] {m, m.east(), m.south(), m.east().south()}) nodo(l, s, r, q, cfg);
				} else if (i == h / 2 && r.nextBoolean()) {
					nodo(l, s, r, m, cfg);
					m.move(torsione);
					nodo(l, s, r, m, cfg);
				} else {
					placeLog(l, s, r, m, cfg);
				}
				m.move(Direction.UP);
			}
			BlockPos cima = m.below().immutable();
			nodo(l, s, r, cima, cfg);
			chiome.add(new FoliagePlacer.FoliageAttachment(cima.above(), 0, false));
			// rami: 3-5, sparsi attorno, che salgono storti verso l'esterno
			int n = 3 + r.nextInt(3);
			double partenza = r.nextDouble() * Math.PI * 2;
			for (int k = 0; k < n; k++) {
				double ang = partenza + k * Math.PI * 2 / n + (r.nextDouble() - 0.5) * 0.6;
				double dx = Math.cos(ang), dz = Math.sin(ang);
				int lung = 3 + r.nextInt(3);
				BlockPos.MutableBlockPos b = cima.mutable();
				if (r.nextBoolean()) b.move(Direction.DOWN); // alcuni rami partono un po' più in basso
				double fx = b.getX() + 0.5, fz = b.getZ() + 0.5;
				for (int i = 0; i < lung; i++) {
					fx += dx;
					fz += dz;
					int ny = b.getY() + (r.nextFloat() < 0.55F ? 1 : 0);
					b.set((int) Math.floor(fx), ny, (int) Math.floor(fz));
					Direction.Axis asse = Math.abs(dx) > Math.abs(dz) ? Direction.Axis.X : Direction.Axis.Z;
					if (i % 2 == 1) nodo(l, s, r, b, cfg);
					else placeLog(l, s, r, b, cfg, x -> x.setValue(RotatedPillarBlock.AXIS, asse));
				}
				chiome.add(new FoliagePlacer.FoliageAttachment(b.above().immutable(), 0, false));
			}
			return chiome;
		}
	}

	public static class Chioma extends FoliagePlacer {
		public static final MapCodec<Chioma> CODEC = RecordCodecBuilder.mapCodec(i -> foliagePlacerParts(i).apply(i, Chioma::new));
		public static FoliagePlacerType<Chioma> TIPO;

		public Chioma(IntProvider a, IntProvider b) {
			super(a, b);
		}

		@Override
		protected FoliagePlacerType<?> type() {
			return TIPO;
		}

		@Override
		protected void createFoliage(WorldGenLevel l, FoliageSetter s, RandomSource r, TreeFeature cfg, int maxH, FoliageAttachment att, int fh, int rad, int off) {
			BlockPos p = att.pos();
			// cupola schiacciata e irregolare: sotto stretta, in mezzo larga, sopra di nuovo più stretta
			int[] raggi = {2, 3, 3, 2};
			for (int i = 0; i < raggi.length; i++) {
				int dy = i - 1, rr = raggi[i];
				for (int dx = -rr; dx <= rr; dx++)
					for (int dz = -rr; dz <= rr; dz++) {
						double d = dx * dx + dz * dz;
						if (d > rr * rr + 0.6) continue;
						// bordo sfrangiato: verso l'esterno saltano più foglie
						if (d > (rr - 1) * (rr - 1) + 0.5 && r.nextFloat() < 0.35F) continue;
						BlockPos q = p.offset(dx, dy, dz);
						// una foglia su quattro ha le olive, come l'azalea fiorita
						if (tryPlaceLeaf(l, s, r, cfg, q) && r.nextInt(4) == 0) s.set(q, BuiltInRegistries.BLOCK.getValue(id("fruiting_olive_leaves")).defaultBlockState());
					}
			}
		}

		@Override
		public int foliageHeight(RandomSource r, int h, TreeFeature cfg) {
			return 4;
		}

		@Override
		protected boolean shouldSkipLocation(RandomSource r, int dx, int y, int dz, int rad, boolean big) {
			return false;
		}
	}
}

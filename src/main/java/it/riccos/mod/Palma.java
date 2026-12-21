package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.*;
import java.util.function.BiConsumer;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

/** Palme (texture da Ecologics, MIT): albero col tronco storto, cocchi appesi e oasi nel deserto. */
public final class Palma {
	public static Block COCCO_APPESO, COCCO_BLOCCO;
	public static Item COCCO, FETTA;

	private Palma() {
	}

	private static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath("riccos", s);
	}

	private static Block b(String n) {
		return BuiltInRegistries.BLOCK.getValue(id(n));
	}

	/** Cocco appeso sotto le foglie: cresce in tre stadi, quando è maturo ogni tanto cade da solo. */
	public static class Cocco extends Block {
		public static final IntegerProperty AGE = BlockStateProperties.AGE_2;
		private static final VoxelShape[] FORME = {Block.box(5, 9, 5, 11, 16, 11), Block.box(4, 6, 4, 12, 16, 12), Block.box(3, 3, 3, 13, 16, 13)};

		public Cocco(BlockBehaviour.Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(AGE, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(AGE);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORME[s.getValue(AGE)];
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
			BlockState su = l.getBlockState(p.above());
			return su.is(BlockTags.LEAVES) || su.is(BlockTags.LOGS);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState n, RandomSource r) {
			if (d == Direction.UP && !s.canSurvive(l, p)) return Blocks.AIR.defaultBlockState();
			return super.updateShape(s, l, t, p, d, np, n, r);
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return true;
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
			int a = s.getValue(AGE);
			if (a < 2) {
				if (r.nextInt(5) == 0) l.setBlock(p, s.setValue(AGE, a + 1), 2);
			} else if (r.nextInt(30) == 0) {
				// maturo: si stacca e cade a terra, dove resta come blocco
				net.minecraft.world.entity.item.FallingBlockEntity.fall(l, p, COCCO_BLOCCO.defaultBlockState());
			}
		}
	}

	/** Il cocco appoggiato per terra: si piazza, e se sotto non c'è niente cade come la sabbia. */
	public static class CoccoATerra extends net.minecraft.world.level.block.FallingBlock {
		private static final VoxelShape FORMA = Block.box(4, 0, 4, 12, 8, 12);
		public static final IntegerProperty ROT = BlockStateProperties.ROTATION_16;

		public CoccoATerra(BlockBehaviour.Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(ROT, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(ROT);
		}

		/** Girato verso chi lo mette, in 16 direzioni come le teste. */
		@Override
		public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c) {
			return defaultBlockState().setValue(ROT, net.minecraft.world.level.block.state.properties.RotationSegment.convertToSegment(c.getRotation() + 180.0F));
		}

		@Override
		protected BlockState rotate(BlockState s, net.minecraft.world.level.block.Rotation r) {
			return s.setValue(ROT, r.rotate(s.getValue(ROT), 16));
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		public int getDustColor(BlockState s, BlockGetter l, BlockPos p) {
			return 0xFF6B4A2B;
		}

		@Override
		public void animateTick(BlockState s, net.minecraft.world.level.Level l, BlockPos p, RandomSource r) {
		}
	}

	public static void registra() {
		Identifier ic = id("hanging_coconut");
		COCCO_APPESO = Registry.register(BuiltInRegistries.BLOCK, ic, new Cocco(BlockBehaviour.Properties.ofFullCopy(Blocks.COCOA)
			.noOcclusion().setId(ResourceKey.create(Registries.BLOCK, ic))));
		Identifier ico = id("coconut"), ifo = id("coconut_slice");
		COCCO_BLOCCO = Registry.register(BuiltInRegistries.BLOCK, ico, new CoccoATerra(BlockBehaviour.Properties.ofFullCopy(Blocks.COCOA)
			.noOcclusion().setId(ResourceKey.create(Registries.BLOCK, ico))));
		COCCO = Registry.register(BuiltInRegistries.ITEM, ico, new BlockItem(COCCO_BLOCCO, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ico)).useBlockDescriptionPrefix()));
		FETTA = Registry.register(BuiltInRegistries.ITEM, ifo, new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ifo))
			.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).build(), Consumables.DEFAULT_FOOD)));
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.FOOD_AND_DRINKS).register(out -> {
			out.accept(COCCO);
			out.accept(FETTA);
		});
		TroncoStorto.TIPO = Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE, id("slanted_trunk_placer"), new TrunkPlacerType<>(TroncoStorto.CODEC));
		Chioma.TIPO = Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE, id("palm_foliage_placer"), new FoliagePlacerType<>(Chioma.CODEC));
		Baobab.registra();
		// froglight colorate (texture di Nekomas Fixed, MIT): come quelle vanilla, una per colore
		// giallo, verde e viola sono quelle vanilla (ocra, verdastra, perlacea), che qui prendono il nome del colore
		for (String c : Costruzione.COLORI)
			if (!c.equals("yellow") && !c.equals("green") && !c.equals("purple")) Fango.blocco(c + "_froglight", RotatedPillarBlock::new, Blocks.OCHRE_FROGLIGHT);
		Natura2.feature("palme_acqua", Palma::vicinoAcqua);
		Natura2.feature("oasi", Palma::oasi);
	}

	static boolean suolo(BlockState s) {
		return s.is(BlockTags.SAND) || s.is(BlockTags.DIRT) || s.is(Blocks.GRASS_BLOCK);
	}

	/** Piazza l'albero della palma (riccos:palm, lo stesso del germoglio). */
	static boolean albero(WorldGenLevel l, RandomSource r, BlockPos o) {
		var f = l.registryAccess().lookupOrThrow(Registries.FEATURE).getValue(id("palm"));
		if (f == null) return false;
		return f.place(l, l.getLevel().getChunkSource().getGenerator(), r, o);
	}

	/** Tronco storto della palma, come in Ecologics (SameButDifferent, MIT). */
	public static class TroncoStorto extends TrunkPlacer {
		public static final MapCodec<TroncoStorto> CODEC = RecordCodecBuilder.mapCodec(i -> trunkPlacerParts(i).apply(i, TroncoStorto::new));
		public static TrunkPlacerType<TroncoStorto> TIPO;

		public TroncoStorto(int a, int b, int c) {
			super(a, b, c);
		}

		@Override
		protected TrunkPlacerType<?> type() {
			return TIPO;
		}

		@Override
		public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> setter, RandomSource r, int h, BlockPos pos, TreeFeature cfg) {
			Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(r);
			BlockPos.MutableBlockPos m = pos.mutable();
			placeLog(level, setter, r, m.relative(dir.getOpposite()), cfg, s -> s.setValue(RotatedPillarBlock.AXIS, dir.getAxis()));
			placeLog(level, setter, r, m.relative(r.nextInt(2) == 0 ? dir.getClockWise() : dir.getCounterClockWise()), cfg);
			for (int i = 0; i < h; i++) {
				if (r.nextFloat() < 0.4F && i > 2) m.move(dir);
				placeLog(level, setter, r, m, cfg);
				m.move(Direction.UP);
			}
			return List.of(new FoliagePlacer.FoliageAttachment(m, 0, false));
		}
	}

	/** Chioma della palma con i cocchi appesi, come in Ecologics. */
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
			tryPlaceLeaf(l, s, r, cfg, p);
			for (Direction d : new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) quadrante(d, p, l, s, r, cfg);
		}

		private static void quadrante(Direction d, BlockPos p, WorldGenLevel l, FoliageSetter s, RandomSource r, TreeFeature cfg) {
			BlockPos.MutableBlockPos m = p.mutable();
			m.move(d);
			tryPlaceLeaf(l, s, r, cfg, m);
			if (r.nextInt(2) == 0 && l.isStateAtPosition(m.below(), BlockState::isAir)) s.set(m.below(), COCCO_APPESO.defaultBlockState());
			if (r.nextInt(2) == 0 && l.isStateAtPosition(m.below().relative(d.getCounterClockWise()), BlockState::isAir))
				s.set(m.below().relative(d.getCounterClockWise()), COCCO_APPESO.defaultBlockState());
			for (int i = 0; i < 2; i++) {
				m.move(d);
				tryPlaceLeaf(l, s, r, cfg, m);
				m.move(Direction.DOWN);
				tryPlaceLeaf(l, s, r, cfg, m);
			}
			m.set(p);
			m.move(d).move(d.getCounterClockWise());
			tryPlaceLeaf(l, s, r, cfg, m);
			m.move(Direction.DOWN).move(d.getCounterClockWise());
			tryPlaceLeaf(l, s, r, cfg, m);
			m.move(d);
			tryPlaceLeaf(l, s, r, cfg, m.relative(d.getClockWise()));
			for (int i = 0; i < 3; i++) {
				tryPlaceLeaf(l, s, r, cfg, m);
				m.move(Direction.DOWN);
			}
		}

		@Override
		public int foliageHeight(RandomSource r, int h, TreeFeature cfg) {
			return 0;
		}

		@Override
		protected boolean shouldSkipLocation(RandomSource r, int dx, int y, int dz, int rad, boolean big) {
			return dx + dz > 9;
		}
	}

	/** Foglie di palma: le fronde arrivano lontano dal tronco, quindi tengono la distanza fino a 9 (come in Ecologics). */
	public static class Foglie extends UntintedParticleLeavesBlock {
		public static final IntegerProperty DISTANCE_9 = IntegerProperty.create("distance_9", 1, 9);

		public Foglie(float p, ParticleOptions part, BlockBehaviour.Properties props) {
			super(p, part, Optional.empty(), props);
			registerDefaultState(stateDefinition.any().setValue(DISTANCE_9, 9).setValue(PERSISTENT, false).setValue(DISTANCE, 7).setValue(WATERLOGGED, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b);
			b.add(DISTANCE_9);
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return s.getValue(DISTANCE) == 7 && s.getValue(DISTANCE_9) == 9 && !s.getValue(PERSISTENT);
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
			// prima ricontrollo la distanza: le fronde lontane appena generate potrebbero non averla ancora giusta
			BlockState n = distanza(s, l, p);
			if (n != s) {
				l.setBlock(p, n, 3);
				s = n;
			}
			if (decaying(s)) {
				dropResources(s, l, p);
				l.removeBlock(p, false);
			}
		}

		@Override
		protected boolean decaying(BlockState s) {
			return !s.getValue(PERSISTENT) && s.getValue(DISTANCE) == 7 && s.getValue(DISTANCE_9) == 9;
		}

		@Override
		protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
			l.setBlock(p, distanza(s, l, p), 3);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState n, RandomSource r) {
			if (s.getValue(WATERLOGGED)) t.scheduleTick(p, Fluids.WATER, Fluids.WATER.getTickDelay(l));
			int k = dist(n) + 1;
			if (k != 1 || s.getValue(DISTANCE_9) != k) t.scheduleTick(p, this, 1);
			return s;
		}

		private static BlockState distanza(BlockState s, net.minecraft.world.level.LevelAccessor l, BlockPos p) {
			int k = 9;
			BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
			for (Direction d : Direction.values()) {
				m.setWithOffset(p, d);
				k = Math.min(k, dist(l.getBlockState(m)) + 1);
				if (k == 1) break;
			}
			return s.setValue(DISTANCE_9, k).setValue(DISTANCE, Math.min(k, 7));
		}

		private static int dist(BlockState s) {
			if (s.is(BlockTags.LOGS)) return 0;
			if (s.getBlock() instanceof Foglie) return s.getValue(DISTANCE) < 7 ? s.getValue(DISTANCE) : s.getValue(DISTANCE_9);
			if (s.hasProperty(DISTANCE)) return s.getValue(DISTANCE);
			return 9;
		}
	}

	/** C'è acqua vicina (entro 6 blocchi, sullo stesso livello o poco sotto)? */
	static boolean acquaVicina(WorldGenLevel l, BlockPos o) {
		for (int dx = -6; dx <= 6; dx += 2)
			for (int dz = -6; dz <= 6; dz += 2)
				for (int dy = -2; dy <= 0; dy++)
					if (l.getFluidState(o.offset(dx, dy, dz)).is(Fluids.WATER)) return true;
		return false;
	}

	/** Nel deserto le palme crescono solo vicino all'acqua. */
	static boolean vicinoAcqua(WorldGenLevel l, RandomSource r, BlockPos o) {
		if (!acquaVicina(l, o)) return false;
		return albero(l, r, o);
	}

	/** Oasi: una pozza d'acqua nel deserto con l'erba intorno, canne da zucchero e qualche palma. */
	static boolean oasi(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos c = l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, o).below();
		if (!l.getBlockState(c).is(BlockTags.SAND)) return false;
		int rx = 3 + r.nextInt(3), rz = 3 + r.nextInt(3), erba = 3;
		// terreno abbastanza piatto
		for (int dx = -rx - erba; dx <= rx + erba; dx += 2)
			for (int dz = -rz - erba; dz <= rz + erba; dz += 2) {
				int y = l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, c.offset(dx, 0, dz)).getY() - 1;
				if (Math.abs(y - c.getY()) > 2) return false;
			}
		List<BlockPos> riva = new ArrayList<>();
		for (int dx = -rx - erba; dx <= rx + erba; dx++)
			for (int dz = -rz - erba; dz <= rz + erba; dz++) {
				double e = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
				double ee = (dx * dx) / (double) ((rx + erba) * (rx + erba)) + (dz * dz) / (double) ((rz + erba) * (rz + erba));
				BlockPos q = c.offset(dx, 0, dz);
				if (e <= 1) {
					// la pozza: profonda 2 al centro, 1 sul bordo
					int prof = e < 0.45 ? 2 : 1;
					for (int k = 1; k <= 4; k++) l.setBlock(q.above(k), Blocks.AIR.defaultBlockState(), 2);
					for (int k = 0; k < prof; k++) l.setBlock(q.below(k), Blocks.WATER.defaultBlockState(), 2);
					l.setBlock(q.below(prof), r.nextInt(3) == 0 ? Blocks.CLAY.defaultBlockState() : Blocks.SAND.defaultBlockState(), 2);
				} else if (ee <= 1 && r.nextFloat() < 1.2 - ee) {
					// l'erba intorno: piena vicino all'acqua, si dirada verso il deserto
					BlockPos t = l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, q).below();
					if (!l.getBlockState(t).is(BlockTags.SAND)) continue;
					l.setBlock(t, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
					l.setBlock(t.below(), Blocks.DIRT.defaultBlockState(), 2);
					if (e < 1.6) riva.add(t);
					else if (r.nextInt(3) == 0 && l.getBlockState(t.above()).isAir())
						l.setBlock(t.above(), (r.nextInt(4) == 0 ? Blocks.FERN : Blocks.SHORT_GRASS).defaultBlockState(), 2);
				}
			}
		// canne da zucchero sul bordo dell'acqua
		for (BlockPos t : riva) {
			if (r.nextInt(4) != 0 || !l.getBlockState(t.above()).isAir()) continue;
			boolean acqua = false;
			for (Direction d : Direction.Plane.HORIZONTAL) if (l.getFluidState(t.relative(d)).is(Fluids.WATER)) acqua = true;
			if (!acqua) continue;
			int hh = 1 + r.nextInt(3);
			for (int k = 1; k <= hh; k++) l.setBlock(t.above(k), Blocks.SUGAR_CANE.defaultBlockState(), 2);
		}
		// palme intorno alla pozza
		int palme = 2 + r.nextInt(3), messe = 0;
		for (int prova = 0; prova < 20 && messe < palme; prova++) {
			double a = r.nextDouble() * Math.PI * 2;
			int dx = (int) Math.round(Math.cos(a) * (rx + 1 + r.nextInt(2))), dz = (int) Math.round(Math.sin(a) * (rz + 1 + r.nextInt(2)));
			BlockPos t = l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, c.offset(dx, 0, dz));
			if (albero(l, r, t)) messe++;
		}
		return true;
	}
}

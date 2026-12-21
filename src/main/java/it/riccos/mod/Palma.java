package it.riccos.mod;

import com.mojang.serialization.MapCodec;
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

/** Palme (texture da Ecologics, MIT): albero col tronco storto, cocchi appesi e oasi nel deserto. */
public final class Palma {
	public static Block COCCO_APPESO;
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
		public static final MapCodec<Cocco> CODEC = simpleCodec(Cocco::new);
		private static final VoxelShape[] FORME = {Block.box(5, 9, 5, 11, 16, 11), Block.box(4, 6, 4, 12, 16, 12), Block.box(3, 3, 3, 13, 16, 13)};

		public Cocco(BlockBehaviour.Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(AGE, 0));
		}

		@Override
		protected MapCodec<? extends Block> codec() {
			return CODEC;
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
				l.destroyBlock(p, true); // maturo: si stacca e cade
			}
		}
	}

	public static void registra() {
		Identifier ic = id("hanging_coconut");
		COCCO_APPESO = Registry.register(BuiltInRegistries.BLOCK, ic, new Cocco(BlockBehaviour.Properties.ofFullCopy(Blocks.COCOA)
			.noOcclusion().setId(ResourceKey.create(Registries.BLOCK, ic))));
		Identifier ico = id("coconut"), ifo = id("coconut_slice");
		COCCO = Registry.register(BuiltInRegistries.ITEM, ico, new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ico))));
		FETTA = Registry.register(BuiltInRegistries.ITEM, ifo, new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ifo))
			.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).build(), Consumables.DEFAULT_FOOD)));
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.FOOD_AND_DRINKS).register(out -> {
			out.accept(COCCO);
			out.accept(FETTA);
		});
		Natura2.feature("palm", Palma::albero);
		Natura2.feature("palme_spiaggia", Palma::albero);
		Natura2.feature("palme_acqua", Palma::vicinoAcqua);
		Natura2.feature("oasi", Palma::oasi);
	}

	static boolean suolo(BlockState s) {
		return s.is(BlockTags.SAND) || s.is(BlockTags.DIRT) || s.is(Blocks.GRASS_BLOCK);
	}

	/** La palma: tronco che si piega da una parte, chioma a ombrello con le fronde che ricadono, qualche cocco. */
	static boolean albero(WorldGenLevel l, RandomSource r, BlockPos o) {
		if (!suolo(l.getBlockState(o.below()))) return false;
		Block log = b("palm_log"), foglie = b("palm_leaves");
		int h = 6 + r.nextInt(4);
		Direction pieg = Direction.Plane.HORIZONTAL.getRandomDirection(r);
		Set<BlockPos> legni = new HashSet<>();
		BlockPos p = o;
		// tronco storto: ogni tanto si sposta di un blocco verso la piega, sempre di più verso la cima
		List<BlockPos> tronco = new ArrayList<>();
		for (int y = 0; y < h; y++) {
			if (y > 1 && r.nextInt(y > h / 2 ? 2 : 4) == 0) {
				BlockPos q = p.relative(pieg);
				tronco.add(p); // il gradino: tiene unito il tronco quando si sposta
				p = q;
			}
			tronco.add(p);
			p = p.above();
		}
		for (BlockPos q : tronco) if (!Baobab.liberoPub(l, q) && !q.equals(o)) return false;
		for (BlockPos q : tronco) {
			l.setBlock(q, log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), 3);
			legni.add(q);
		}
		BlockPos cima = tronco.get(tronco.size() - 1);
		// chioma: un ciuffo in cima e 8 fronde che escono e poi ricadono
		Set<BlockPos> messe = new HashSet<>();
		messe.add(cima.above());
		for (Direction d : Direction.Plane.HORIZONTAL) messe.add(cima.above().relative(d));
		int[][] dir = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, 1}, {1, -1}, {-1, -1}};
		for (int[] d : dir) {
			boolean diag = d[0] != 0 && d[1] != 0;
			int lung = (diag ? 2 : 3) + r.nextInt(2);
			BlockPos f = cima.above();
			for (int k = 1; k <= lung; k++) {
				f = f.offset(d[0], 0, d[1]);
				if (k >= lung - (diag ? 0 : 1)) f = f.below(); // la punta ricade
				messe.add(f);
			}
			if (r.nextBoolean()) messe.add(f.below()); // punta che pende ancora un po'
		}
		messe.removeIf(q -> legni.contains(q) || !Baobab.liberoPub(l, q));
		Baobab.metteFoglie(l, legni, messe, foglie);
		// cocchi appesi sotto la chioma, attaccati al tronco
		int cocchi = r.nextInt(4);
		List<Direction> lati = new ArrayList<>(Direction.Plane.HORIZONTAL.stream().toList());
		Collections.shuffle(lati, new Random(r.nextLong()));
		for (int i = 0; i < cocchi && i < lati.size(); i++) {
			BlockPos c = cima.relative(lati.get(i));
			if (l.getBlockState(c).isAir() && l.getBlockState(c.above()).is(BlockTags.LEAVES))
				l.setBlock(c, COCCO_APPESO.defaultBlockState().setValue(Cocco.AGE, r.nextInt(3)), 3);
		}
		return true;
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

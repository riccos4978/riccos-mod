package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Funghi nuovi: normali, a tappeto, a mensola e i blocchi per i funghi giganti (gambo = quello vanilla). */
public final class Funghi {
	private Funghi() {
	}

	/** Fungo piccolo da piantare: sta su terra, muschio, podzol, micelio e blocchi pieni. Col bone meal può diventare gigante. */
	public static class Piccolo extends VegetationBlock implements net.minecraft.world.level.block.BonemealableBlock {
		private static final VoxelShape FORMA = Block.box(4, 0, 4, 12, 9, 12);

		public Piccolo(Properties p) {
			super(p);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected boolean mayPlaceOn(BlockState s, BlockGetter g, BlockPos p) {
			return s.is(BlockTags.DIRT) || s.is(Blocks.MYCELIUM) || s.is(Blocks.PODZOL) || s.is(Blocks.MOSS_BLOCK) || s.isFaceSturdy(g, p, net.minecraft.core.Direction.UP);
		}

		@Override
		public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader l, BlockPos p, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return true;
		}

		@Override
		public boolean isBonemealSuccess(net.minecraft.world.level.Level l, net.minecraft.util.RandomSource r, BlockPos p, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return r.nextFloat() < 0.4F; // come i funghi vanilla
		}

		@Override
		public void performBonemeal(net.minecraft.server.level.ServerLevel l, net.minecraft.util.RandomSource r, BlockPos p, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			String tipo = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
			l.removeBlock(p, false);
			if (!gigante(l, p, tipo, r)) l.setBlock(p, s, 3);
		}
	}

	/** Forme dei funghi giganti, colonna per colonna intorno al gambo. Gambo = quello vanilla. */
	private static java.util.List<int[]> disco(int r, boolean angoli) {
		var out = new java.util.ArrayList<int[]>();
		for (int x = -r; x <= r; x++)
			for (int z = -r; z <= r; z++) {
				if (!angoli && Math.abs(x) == r && Math.abs(z) == r) continue;
				if (x * x + z * z <= r * r + r) out.add(new int[]{x, z});
			}
		return out;
	}

	private static java.util.List<int[]> anello(int r, int ri) {
		var out = new java.util.ArrayList<int[]>();
		for (int[] c : disco(r, true)) if (c[0] * c[0] + c[1] * c[1] > ri * ri + ri) out.add(c);
		return out;
	}

	/** Prova a far crescere il fungo gigante di quel tipo; se non c'è spazio non fa niente e restituisce false. */
	public static boolean gigante(net.minecraft.world.level.LevelAccessor l, BlockPos base, String tipo, net.minecraft.util.RandomSource r) {
		Block cap = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("riccos", tipo + "_block"));
		if (cap == Blocks.AIR) return false;
		var gambo = new java.util.ArrayList<BlockPos>();
		var cappello = new java.util.ArrayList<BlockPos>();
		int h;
		switch (tipo) {
			case "porcini" -> {
				h = 3 + r.nextInt(2);
				for (int y = 0; y < h; y++)
					for (int[] c : y < h - 1 ? disco(1, true) : java.util.List.of(new int[]{0, 0}, new int[]{1, 0}, new int[]{-1, 0}, new int[]{0, 1}, new int[]{0, -1}))
						gambo.add(base.offset(c[0], y, c[1]));
				for (int[] c : disco(3, false)) cappello.add(base.offset(c[0], h, c[1]));
				for (int[] c : disco(2, true)) cappello.add(base.offset(c[0], h + 1, c[1]));
				for (int[] c : disco(1, false)) cappello.add(base.offset(c[0], h + 2, c[1]));
			}
			case "green_russula" -> {
				h = 4 + r.nextInt(2);
				for (int y = 0; y < h; y++) gambo.add(base.above(y));
				for (int[] c : disco(3, false)) cappello.add(base.offset(c[0], h, c[1]));
				for (int[] c : disco(2, false)) cappello.add(base.offset(c[0], h + 1, c[1]));
			}
			case "saffron_milk_cap" -> {
				h = 3 + r.nextInt(2);
				for (int y = 0; y < h; y++) gambo.add(base.above(y));
				for (int[] c : disco(1, true)) cappello.add(base.offset(c[0], h, c[1]));
				for (int[] c : anello(3, 1)) cappello.add(base.offset(c[0], h + 1, c[1]));
			}
			case "chanterelle" -> {
				h = 3 + r.nextInt(2);
				for (int y = 0; y < h; y++) gambo.add(base.above(y));
				for (int[] c : disco(1, true)) cappello.add(base.offset(c[0], h, c[1]));
				for (int[] c : anello(2, 1)) cappello.add(base.offset(c[0], h + 1, c[1]));
				for (int[] c : anello(3, 2)) {
					cappello.add(base.offset(c[0], h + 2, c[1]));
					if (r.nextFloat() < 0.25F) cappello.add(base.offset(c[0], h + 3, c[1])); // bordo ondulato
				}
			}
			default -> {
				return false;
			}
		}
		// c'è spazio?
		for (BlockPos q : gambo) if (!q.equals(base) && !libero(l, q)) return false;
		for (BlockPos q : cappello) if (!libero(l, q)) return false;
		var tutti = new java.util.HashSet<BlockPos>(gambo);
		tutti.addAll(cappello);
		var cappSet = new java.util.HashSet<BlockPos>(cappello);
		for (BlockPos q : gambo)
			l.setBlock(q, Blocks.MUSHROOM_STEM.defaultBlockState().setValue(HugeMushroomBlock.UP, false).setValue(HugeMushroomBlock.DOWN, false)
				.setValue(HugeMushroomBlock.NORTH, !tutti.contains(q.north())).setValue(HugeMushroomBlock.SOUTH, !tutti.contains(q.south()))
				.setValue(HugeMushroomBlock.EAST, !tutti.contains(q.east())).setValue(HugeMushroomBlock.WEST, !tutti.contains(q.west())), 2);
		for (BlockPos q : cappello)
			// sotto si vede la parte interna (lamelle o tubuli), sopra e ai lati il cappello
			l.setBlock(q, cap.defaultBlockState().setValue(HugeMushroomBlock.DOWN, false).setValue(HugeMushroomBlock.UP, !cappSet.contains(q.above()))
				.setValue(HugeMushroomBlock.NORTH, !cappSet.contains(q.north())).setValue(HugeMushroomBlock.SOUTH, !cappSet.contains(q.south()))
				.setValue(HugeMushroomBlock.EAST, !cappSet.contains(q.east())).setValue(HugeMushroomBlock.WEST, !cappSet.contains(q.west())), 2);
		return true;
	}

	private static boolean libero(net.minecraft.world.level.LevelAccessor l, BlockPos q) {
		BlockState s = l.getBlockState(q);
		return s.isAir() || s.canBeReplaced() || s.is(BlockTags.LEAVES);
	}

	/** Tappeto di funghetti: da 1 a 4 quarti nello stesso blocco, come i petali rosa. */
	public static class Tappeto extends FlowerBedBlock {
		public Tappeto(Properties p) {
			super(p, 4);
		}
	}

	public static void registra() {
		for (String n : new String[]{"porcini", "green_russula", "saffron_milk_cap", "chanterelle"}) {
			Block f = Fango.blocco(n, Piccolo::new, Blocks.BROWN_MUSHROOM);
			// anche nei vasi (pure in quelli colorati, come i fiori)
			Fiori.blocco("potted_" + n, new net.minecraft.world.level.block.FlowerPotBlock(f, Fiori.pr("potted_" + n, Blocks.POTTED_BROWN_MUSHROOM)));
		}
		for (String n : new String[]{"red_mushroom_carpet", "brown_mushroom_carpet", "porcini_carpet", "chanterelle_carpet", "cremino_carpet", "prugnolo_carpet"})
			Fango.blocco(n, Tappeto::new, Blocks.PINK_PETALS);
		for (String n : new String[]{"banded_shelf_fungus", "golden_shelf_fungus", "pale_shelf_mushroom"})
			Fango.blocco(n, p -> new FungoMensola(p.noOcclusion().instabreak()), Blocks.BROWN_MUSHROOM_BLOCK);
		for (String n : new String[]{"porcini_block", "green_russula_block", "saffron_milk_cap_block"})
			Fango.blocco(n, HugeMushroomBlock::new, Blocks.BROWN_MUSHROOM_BLOCK);
	}
}

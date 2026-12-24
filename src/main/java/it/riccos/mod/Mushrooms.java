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

/** Mushrooms nuovi: normali, a tappeto, a mensola e i blocchi per i funghi giganti (gambo = quello vanilla). */
public final class Mushrooms {
	private Mushrooms() {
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
			return s.is(BlockTags.SUBSTRATE_OVERWORLD) || s.is(Blocks.MYCELIUM) || s.is(Blocks.PODZOL) || s.is(Blocks.MOSS_BLOCK) || s.isFaceSturdy(g, p, net.minecraft.core.Direction.UP);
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
			String tipo = Names.percorso(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()));
			l.removeBlock(p, false);
			if (!gigante(l, p, tipo, r)) l.setBlock(p, s, 3);
		}
	}

	/** Forme dei funghi giganti, colonna per colonna intorno al gambo. Gambo = quello vanilla. */
	private static java.util.List<int[]> disc(int r, boolean angoli) {
		var out = new java.util.ArrayList<int[]>();
		for (int x = -r; x <= r; x++)
			for (int z = -r; z <= r; z++) {
				if (!angoli && Math.abs(x) == r && Math.abs(z) == r) continue;
				if (x * x + z * z <= r * r + r) out.add(new int[]{x, z});
			}
		return out;
	}

	private static java.util.List<int[]> ring(int r, int ri) {
		var out = new java.util.ArrayList<int[]>();
		for (int[] c : disc(r, true)) if (c[0] * c[0] + c[1] * c[1] > ri * ri + ri) out.add(c);
		return out;
	}

	private static void layer(java.util.List<BlockPos> out, BlockPos base, int y, java.util.List<int[]> forma) {
		for (int[] c : forma) out.add(base.offset(c[0], y, c[1]));
	}

	private static void gamboSottile(java.util.List<BlockPos> out, BlockPos base, int h) {
		for (int y = 0; y < h; y++) out.add(base.above(y));
	}

	/** Gambo grosso del porcino: 3x3 (o a croce) che si stringe a croce sotto il cappello. */
	private static void gamboGrosso(java.util.List<BlockPos> out, BlockPos base, int h, boolean pieno) {
		var croce = java.util.List.of(new int[]{0, 0}, new int[]{1, 0}, new int[]{-1, 0}, new int[]{0, 1}, new int[]{0, -1});
		for (int y = 0; y < h; y++) layer(out, base, y, pieno && y < h - 1 ? disc(1, true) : croce);
	}

	/** Prova a far crescere il fungo gigante di quel tipo; se non c'è spazio non fa niente e restituisce false. */
	public static boolean gigante(net.minecraft.world.level.LevelAccessor l, BlockPos base, String tipo, net.minecraft.util.RandomSource r) {
		Block cap = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(Names.id(tipo + "_block"));
		if (cap == Blocks.AIR) return false;
		var gambo = new java.util.ArrayList<BlockPos>();
		var mushroomCap = new java.util.ArrayList<BlockPos>();
		int h, v = r.nextInt(3); // 3 varianti per tipo: cambiano altezza e forma del cappello
		switch (tipo) {
			case "porcini" -> {
				if (v == 0) { // classico: gambo tozzo, cappello a pagnotta
					h = 3 + r.nextInt(2);
					gamboGrosso(gambo, base, h, true);
					layer(mushroomCap, base, h, disc(3, false));
					layer(mushroomCap, base, h + 1, disc(2, true));
					layer(mushroomCap, base, h + 2, disc(1, false));
				} else if (v == 1) { // alto: gambo a croce, cappello stretto e bombato
					h = 5 + r.nextInt(2);
					gamboGrosso(gambo, base, h, false);
					layer(mushroomCap, base, h, disc(2, false));
					layer(mushroomCap, base, h + 1, disc(2, true));
					layer(mushroomCap, base, h + 2, disc(1, true));
					layer(mushroomCap, base, h + 3, disc(0, true));
				} else { // basso e largo: cappello schiacciato enorme
					h = 2 + r.nextInt(2);
					gamboGrosso(gambo, base, h, true);
					layer(mushroomCap, base, h, disc(4, false));
					layer(mushroomCap, base, h + 1, disc(3, false));
					layer(mushroomCap, base, h + 2, disc(1, true));
				}
			}
			case "green_russula" -> {
				if (v == 0) { // piatto
					h = 4 + r.nextInt(2);
					gamboSottile(gambo, base, h);
					layer(mushroomCap, base, h, disc(3, false));
					layer(mushroomCap, base, h + 1, disc(2, false));
				} else if (v == 1) { // alto e piccolo
					h = 6 + r.nextInt(2);
					gamboSottile(gambo, base, h);
					layer(mushroomCap, base, h, disc(2, false));
					layer(mushroomCap, base, h + 1, disc(1, true));
				} else { // largo a scodella: il bordo si alza e il centro resta incavato
					h = 3 + r.nextInt(2);
					gamboSottile(gambo, base, h);
					layer(mushroomCap, base, h, disc(4, false));
					layer(mushroomCap, base, h + 1, ring(4, 2));
				}
			}
			case "saffron_milk_cap" -> {
				if (v == 0) { // imbuto basso
					h = 3 + r.nextInt(2);
					gamboSottile(gambo, base, h);
					layer(mushroomCap, base, h, disc(1, true));
					layer(mushroomCap, base, h + 1, ring(3, 1));
				} else if (v == 1) { // imbuto profondo a tre gradini
					h = 3 + r.nextInt(2);
					gamboSottile(gambo, base, h);
					layer(mushroomCap, base, h, disc(1, true));
					layer(mushroomCap, base, h + 1, ring(2, 1));
					layer(mushroomCap, base, h + 2, ring(3, 2));
				} else { // alto con il cappello piccolo
					h = 5 + r.nextInt(2);
					gamboSottile(gambo, base, h);
					layer(mushroomCap, base, h, disc(1, true));
					layer(mushroomCap, base, h + 1, ring(2, 1));
				}
			}
			case "chanterelle" -> {
				int largo = v == 0 ? 3 : v == 1 ? 2 : 4;
				h = v == 0 ? 3 + r.nextInt(2) : v == 1 ? 2 + r.nextInt(2) : 4 + r.nextInt(2);
				gamboSottile(gambo, base, h);
				// trombetta che si apre salendo, col bordo ondulato
				layer(mushroomCap, base, h, disc(1, true));
				for (int k = 2; k <= largo; k++) {
					for (int[] c : ring(k, k - 1)) {
						mushroomCap.add(base.offset(c[0], h + k - 1, c[1]));
						if (k == largo && r.nextFloat() < 0.3F) mushroomCap.add(base.offset(c[0], h + k, c[1]));
					}
				}
			}
			default -> {
				return false;
			}
		}
		// c'è spazio?
		for (BlockPos q : gambo) if (!q.equals(base) && !isFree(l, q)) return false;
		for (BlockPos q : mushroomCap) if (!isFree(l, q)) return false;
		var cappSet = new java.util.HashSet<BlockPos>(mushroomCap);
		for (BlockPos q : gambo)
			l.setBlock(q, Blocks.MUSHROOM_STEM.defaultBlockState(), 2); // gambo: texture esterna su tutte le facce
		for (BlockPos q : mushroomCap)
			// sotto si vede la parte interna (lamelle o tubuli), sopra e ai lati il cappello
			l.setBlock(q, cap.defaultBlockState().setValue(HugeMushroomBlock.DOWN, false).setValue(HugeMushroomBlock.UP, !cappSet.contains(q.above()))
				.setValue(HugeMushroomBlock.NORTH, !cappSet.contains(q.north())).setValue(HugeMushroomBlock.SOUTH, !cappSet.contains(q.south()))
				.setValue(HugeMushroomBlock.EAST, !cappSet.contains(q.east())).setValue(HugeMushroomBlock.WEST, !cappSet.contains(q.west())), 2);
		return true;
	}

	private static boolean isFree(net.minecraft.world.level.LevelAccessor l, BlockPos q) {
		BlockState s = l.getBlockState(q);
		return s.isAir() || s.canBeReplaced() || s.is(BlockTags.LEAVES);
	}

	/** Tappeto di funghetti: da 1 a 4 quarti nello stesso blocco, come i petali rosa. */
	public static class Tappeto extends FlowerBedBlock {
		public Tappeto(Properties p) {
			super(p, 4);
		}
	}

	public static void register() {
		for (String n : new String[]{"porcini", "green_russula", "saffron_milk_cap", "chanterelle"}) {
			Block f = Mud.registerBlock(n, Piccolo::new, Blocks.BROWN_MUSHROOM);
			// anche nei vasi (pure in quelli colorati, come i fiori)
			Flowers.registerBlock("potted_" + n, new net.minecraft.world.level.block.FlowerPotBlock(f, Flowers.pr("potted_" + n, Blocks.POTTED_BROWN_MUSHROOM)));
		}
		for (String n : new String[]{"red_mushroom_carpet", "brown_mushroom_carpet", "porcini_carpet", "chanterelle_carpet", "cremino_carpet", "prugnolo_carpet"})
			Mud.registerBlock(n, Tappeto::new, Blocks.PINK_PETALS);
		for (String n : new String[]{"banded_shelf_fungus", "golden_shelf_fungus", "pale_shelf_mushroom"})
			Mud.registerBlock(n, p -> new ShelfFungus(p.noOcclusion().instabreak()), Blocks.BROWN_MUSHROOM_BLOCK);
		for (String n : new String[]{"porcini_block", "green_russula_block", "saffron_milk_cap_block"})
			Mud.registerBlock(n, HugeMushroomBlock::new, Blocks.BROWN_MUSHROOM_BLOCK);
	}
}

package it.riccos.mod;

import com.mojang.serialization.MapCodec;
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

	/** Fungo piccolo da piantare: sta su terra, muschio, podzol, micelio e blocchi pieni. */
	public static class Piccolo extends VegetationBlock {
		public static final MapCodec<Piccolo> CODEC = simpleCodec(Piccolo::new);
		private static final VoxelShape FORMA = Block.box(4, 0, 4, 12, 9, 12);

		public Piccolo(Properties p) {
			super(p);
		}

		@Override
		protected MapCodec<? extends VegetationBlock> codec() {
			return CODEC;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected boolean mayPlaceOn(BlockState s, BlockGetter g, BlockPos p) {
			return s.is(BlockTags.DIRT) || s.is(Blocks.MYCELIUM) || s.is(Blocks.PODZOL) || s.is(Blocks.MOSS_BLOCK) || s.isFaceSturdy(g, p, net.minecraft.core.Direction.UP);
		}
	}

	/** Tappeto di funghetti: da 1 a 4 quarti nello stesso blocco, come i petali rosa. */
	public static class Tappeto extends FlowerBedBlock {
		public Tappeto(Properties p) {
			super(p, 4);
		}
	}

	public static void registra() {
		for (String n : new String[]{"porcini", "green_russula", "saffron_milk_cap", "chanterelle"})
			Fango.blocco(n, Piccolo::new, Blocks.BROWN_MUSHROOM);
		for (String n : new String[]{"red_mushroom_carpet", "brown_mushroom_carpet", "porcini_carpet", "chanterelle_carpet", "cremino_carpet", "prugnolo_carpet"})
			Fango.blocco(n, Tappeto::new, Blocks.PINK_PETALS);
		for (String n : new String[]{"banded_shelf_fungus", "golden_shelf_fungus", "pale_shelf_mushroom"})
			Fango.blocco(n, p -> new FungoMensola(p.noOcclusion().instabreak()), Blocks.BROWN_MUSHROOM_BLOCK);
		for (String n : new String[]{"porcini_block", "green_russula_block", "saffron_milk_cap_block"})
			Fango.blocco(n, HugeMushroomBlock::new, Blocks.BROWN_MUSHROOM_BLOCK);
	}
}

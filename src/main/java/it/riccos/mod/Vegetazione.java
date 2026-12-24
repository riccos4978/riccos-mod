package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Vegetazione dei biomi della mod: ocotillo e agave nella macchia di palo verde, ciclamino nella faggeta, cisto nell'uliveto, iris tra le jacarande. */
public final class Vegetazione {
	private Vegetazione() {
	}

	static boolean deserto(BlockState s) {
		return s.is(BlockTags.SAND) || s.is(BlockTags.TERRACOTTA) || s.is(Blocks.COARSE_DIRT) || s.is(BlockTags.DIRT);
	}

	/** Ocotillo: alto due blocchi, sulla sabbia e sulla terra della macchia. */
	public static class Ocotillo extends DoublePlantBlock {
		public Ocotillo(Properties p) {
			super(p);
		}

		@Override
		protected boolean mayPlaceOn(BlockState s, BlockGetter g, BlockPos p) {
			return deserto(s);
		}
	}

	static Block AGAVE, AGAVE_FIORITA;

	/** Agave: con la farina d'ossa fiorisce; quella fiorita ne fa cadere una piccola. */
	public static class Agave extends VegetationBlock implements BonemealableBlock {
		static final VoxelShape FORMA = Block.box(1, 0, 1, 15, 12, 15);
		final boolean fiorita;

		public Agave(boolean fiorita, Properties p) {
			super(p);
			this.fiorita = fiorita;
		}

		@Override
		protected boolean mayPlaceOn(BlockState s, BlockGetter g, BlockPos p) {
			return deserto(s);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		public boolean isValidBonemealTarget(LevelReader l, BlockPos p, BlockState s, BonemealSource src) {
			return true;
		}

		@Override
		public boolean isBonemealSuccess(net.minecraft.world.level.Level l, RandomSource r, BlockPos p, BlockState s, BonemealSource src) {
			return true;
		}

		@Override
		public void performBonemeal(ServerLevel l, RandomSource r, BlockPos p, BlockState s, BonemealSource src) {
			if (!fiorita) l.setBlock(p, AGAVE_FIORITA.defaultBlockState(), 3);
			else Block.popResource(l, p, new net.minecraft.world.item.ItemStack(AGAVE));
		}
	}

	static void conOggetto(String n, Block b) {
		Fiori.oggetto(n, new BlockItem(b, Fiori.ip(n).useBlockDescriptionPrefix()));
	}

	static Block vaso(String n, Block f) {
		return Fiori.blocco("potted_" + n, new net.minecraft.world.level.block.FlowerPotBlock(f, Fiori.pr("potted_" + n, Blocks.POTTED_POPPY)));
	}

	/** Sparge piante su un terreno adatto intorno all'origine. */
	static boolean sparsi(net.minecraft.world.level.WorldGenLevel l, RandomSource r, BlockPos o, int prove, java.util.function.Predicate<BlockState> suolo, java.util.function.Supplier<Block> cosa) {
		boolean fatto = false;
		for (int i = 0; i < prove; i++) {
			BlockPos p = o.offset(r.nextInt(11) - 5, r.nextInt(5) - 2, r.nextInt(11) - 5);
			if (!l.isEmptyBlock(p) || !suolo.test(l.getBlockState(p.below()))) continue;
			Block b = cosa.get();
			if (b instanceof DoublePlantBlock) {
				if (!l.isEmptyBlock(p.above())) continue;
				DoublePlantBlock.placeAt(l, b.defaultBlockState(), p, 2);
			} else l.setBlock(p, b.defaultBlockState(), 2);
			fatto = true;
		}
		return fatto;
	}

	public static void registra() {
		Block ocotillo = Fiori.blocco("ocotillo", new Ocotillo(Fiori.pr("ocotillo", Blocks.LILAC)));
		Fiori.oggetto("ocotillo", new DoubleHighBlockItem(ocotillo, Fiori.ip("ocotillo").useBlockDescriptionPrefix()));
		AGAVE = Fiori.blocco("agave", new Agave(false, Fiori.pr("agave", Blocks.SHORT_DRY_GRASS)));
		AGAVE_FIORITA = Fiori.blocco("flowering_agave", new Agave(true, Fiori.pr("flowering_agave", Blocks.SHORT_DRY_GRASS)));
		conOggetto("agave", AGAVE);
		conOggetto("flowering_agave", AGAVE_FIORITA);
		Block ciclamino = Fiori.blocco("ciclamino", new Fiori.FioreBonemeal(MobEffects.REGENERATION, 5, Fiori.pr("ciclamino", Blocks.ALLIUM)));
		conOggetto("ciclamino", ciclamino);
		Block cisto = Fiori.blocco("cisto", new Fiori.FioreBonemeal(MobEffects.SATURATION, 0.35F, Fiori.pr("cisto", Blocks.ALLIUM)));
		conOggetto("cisto", cisto);
		Block iris = Fiori.blocco("iris", new Fiori.FioreBonemeal(MobEffects.NIGHT_VISION, 5, Fiori.pr("iris", Blocks.CORNFLOWER)));
		conOggetto("iris", iris);
		vaso("ciclamino", ciclamino);
		vaso("iris", iris);
		vaso("agave", AGAVE);

		Natura2.feature("macchia_palo_verde", (l, r, o) -> sparsi(l, r, o, 10, Vegetazione::deserto, () -> r.nextInt(3) == 0 ? ocotillo : r.nextInt(6) == 0 ? AGAVE_FIORITA : AGAVE));
		Natura2.feature("ciclamini_faggeta", (l, r, o) -> sparsi(l, r, o, 14, s -> s.is(BlockTags.DIRT), () -> ciclamino));
		Natura2.feature("cisti_uliveto", (l, r, o) -> sparsi(l, r, o, 8, s -> s.is(BlockTags.DIRT), () -> cisto));
		Natura2.feature("iris_jacarande", (l, r, o) -> sparsi(l, r, o, 10, s -> s.is(BlockTags.DIRT), () -> iris));
	}
}

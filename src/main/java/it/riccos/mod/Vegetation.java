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

/** Vegetation dei biomi della mod: ocotillo e agave nella macchia di palo verde, ciclamino nella faggeta, cisto nell'uliveto, iris tra le jacarande, rododendro in montagna. */
public final class Vegetation {
	private Vegetation() {
	}

	static boolean deserto(BlockState s) {
		return s.is(BlockTags.SAND) || s.is(BlockTags.TERRACOTTA) || s.is(Blocks.COARSE_DIRT) || s.is(BlockTags.SUBSTRATE_OVERWORLD);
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

	static void registerWithItem(String n, Block b) {
		Flowers.registerItem(n, new BlockItem(b, Flowers.ip(n).useBlockDescriptionPrefix()));
	}

	static Block vaso(String n, Block f) {
		return Flowers.registerBlock("potted_" + n, new net.minecraft.world.level.block.FlowerPotBlock(f, Flowers.pr("potted_" + n, Blocks.POTTED_POPPY)));
	}

	/** Sparge piante su un terreno adatto intorno all'origine. */
	static boolean scatter(net.minecraft.world.level.WorldGenLevel l, RandomSource r, BlockPos o, int prove, java.util.function.Predicate<BlockState> suolo, java.util.function.Supplier<Block> cosa) {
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

	public static void register() {
		Block ocotillo = Flowers.registerBlock("ocotillo", new Ocotillo(Flowers.pr("ocotillo", Blocks.LILAC)));
		Flowers.registerItem("ocotillo", new DoubleHighBlockItem(ocotillo, Flowers.ip("ocotillo").useBlockDescriptionPrefix()));
		AGAVE = Flowers.registerBlock("agave", new Agave(false, Flowers.pr("agave", Blocks.SHORT_DRY_GRASS)));
		AGAVE_FIORITA = Flowers.registerBlock("flowering_agave", new Agave(true, Flowers.pr("flowering_agave", Blocks.SHORT_DRY_GRASS)));
		registerWithItem("agave", AGAVE);
		registerWithItem("flowering_agave", AGAVE_FIORITA);
		Block ciclamino = Flowers.registerBlock("ciclamino", new Flowers.FioreBonemeal(MobEffects.REGENERATION, 5, Flowers.pr("ciclamino", Blocks.ALLIUM)));
		registerWithItem("ciclamino", ciclamino);
		Block cisto = Flowers.registerBlock("cisto", new Flowers.FioreBonemeal(MobEffects.SATURATION, 0.35F, Flowers.pr("cisto", Blocks.ALLIUM)));
		registerWithItem("cisto", cisto);
		Block iris = Flowers.registerBlock("iris", new Flowers.FioreBonemeal(MobEffects.NIGHT_VISION, 5, Flowers.pr("iris", Blocks.CORNFLOWER)));
		registerWithItem("iris", iris);
		vaso("ciclamino", ciclamino);
		vaso("iris", iris);
		vaso("agave", AGAVE);
		// rododendro: cespuglio fiorito di montagna, velenoso come quello vero
		Block rododendro = Flowers.registerBlock("rhododendron", new Flowers.FioreBonemeal(MobEffects.POISON, 8, Flowers.pr("rhododendron", Blocks.ALLIUM)));
		registerWithItem("rhododendron", rododendro);
		vaso("rhododendron", rododendro);

		Nature2.feature("scrub_greenbark", (l, r, o) -> scatter(l, r, o, 10, Vegetation::deserto, () -> r.nextInt(3) == 0 ? ocotillo : r.nextInt(3) == 0 ? AGAVE_FIORITA : AGAVE));
		Nature2.feature("beech_forest_cyclamens", (l, r, o) -> scatter(l, r, o, 14, s -> s.is(BlockTags.SUBSTRATE_OVERWORLD), () -> ciclamino));
		Nature2.feature("olive_grove_rockroses", (l, r, o) -> scatter(l, r, o, 8, s -> s.is(BlockTags.SUBSTRATE_OVERWORLD), () -> cisto));
		Nature2.feature("iris_jacarandas", (l, r, o) -> scatter(l, r, o, 10, s -> s.is(BlockTags.SUBSTRATE_OVERWORLD), () -> iris));
		Nature2.feature("mountains_rhododendrons", (l, r, o) -> scatter(l, r, o, 12, s -> s.is(BlockTags.SUBSTRATE_OVERWORLD), () -> rododendro));
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
			net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.MEADOW,
				net.minecraft.world.level.biome.Biomes.WINDSWEPT_HILLS, net.minecraft.world.level.biome.Biomes.WINDSWEPT_FOREST),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Flowers.id("mountains_rhododendrons")));
	}
}

package it.riccos.mod;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PlaceOnFluidBlockItem;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.LilyPadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** Flowers nuovi: lavanda, stella alpina, tifa, tappeti colorati; ninfea fiorita e glicine (Riverbank Wisteria, MIT) dallo sniffer. */
public final class Flowers {
	private Flowers() {
	}

	/** Glicine: pende da foglie, tronchi o dal lato sotto di un blocco pieno. */
	public static class Glicine extends FrondsBlock implements net.minecraft.world.level.block.BonemealableBlock {
		public Glicine(Properties p) {
			super(p);
		}

		BlockPos fondo(LevelReader l, BlockPos pos) {
			BlockPos p = pos;
			while (l.getBlockState(p.below()).is(this)) p = p.below();
			return p.below();
		}

		@Override
		public boolean isValidBonemealTarget(LevelReader l, BlockPos pos, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return l.getBlockState(fondo(l, pos)).isAir();
		}

		@Override
		public boolean isBonemealSuccess(net.minecraft.world.level.Level l, net.minecraft.util.RandomSource r, BlockPos pos, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return true;
		}

		@Override
		public void performBonemeal(net.minecraft.server.level.ServerLevel l, net.minecraft.util.RandomSource r, BlockPos pos, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			BlockPos f = fondo(l, pos);
			l.setBlock(f, defaultBlockState().setValue(PUNTA, true), 3);
			l.setBlock(f.above(), l.getBlockState(f.above()).setValue(PUNTA, false), 3);
		}

		@Override
		protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
			BlockState s = level.getBlockState(pos.above());
			return s.is(this) || s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS) || s.isFaceSturdy(level, pos.above(), net.minecraft.core.Direction.DOWN);
		}
	}

	/** Tifa: la parte bassa sta solo in acqua (waterloggata), radicata su terra, fango, sabbia, argilla o ghiaia. */
	public static class Tifa extends DoublePlantBlock implements net.minecraft.world.level.block.SimpleWaterloggedBlock, net.minecraft.world.level.block.BonemealableBlock {
		public static final net.minecraft.world.level.block.state.properties.BooleanProperty WATERLOGGED = net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;

		public Tifa(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(WATERLOGGED, false));
		}

		@Override
		protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b);
			b.add(WATERLOGGED);
		}

		@Override
		protected boolean mayPlaceOn(BlockState s, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
			return s.is(BlockTags.SUBSTRATE_OVERWORLD) || s.is(BlockTags.SAND) || s.is(Blocks.CLAY) || s.is(Blocks.GRAVEL) || s.is(Blocks.MUD);
		}

		@Override
		public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext ctx) {
			var fl = ctx.getLevel().getFluidState(ctx.getClickedPos());
			if (!fl.is(net.minecraft.world.level.material.Fluids.WATER) || !fl.isSource()) return null;
			if (!ctx.getLevel().getFluidState(ctx.getClickedPos().above()).isEmpty()) return null;
			BlockState s = super.getStateForPlacement(ctx);
			return s == null ? null : s.setValue(WATERLOGGED, true);
		}

		@Override
		protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
			if (state.getValue(HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER && !state.getValue(WATERLOGGED)) return false;
			return super.canSurvive(state, level, pos);
		}

		@Override
		protected net.minecraft.world.level.material.FluidState getFluidState(BlockState s) {
			return s.getValue(WATERLOGGED) ? net.minecraft.world.level.material.Fluids.WATER.getSource() : super.getFluidState(s);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader level, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, net.minecraft.core.Direction d, BlockPos nPos, BlockState nState, net.minecraft.util.RandomSource r) {
			if (s.getValue(WATERLOGGED)) ticks.scheduleTick(pos, net.minecraft.world.level.material.Fluids.WATER, net.minecraft.world.level.material.Fluids.WATER.getTickDelay(level));
			return super.updateShape(s, level, ticks, pos, d, nPos, nState, r);
		}

	@Override
	public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader l, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.BonemealSource src) {
		return true;
	}

	@Override
	public boolean isBonemealSuccess(net.minecraft.world.level.Level l, net.minecraft.util.RandomSource r, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.BonemealSource src) {
		return true;
	}

		@Override
		public void performBonemeal(net.minecraft.server.level.ServerLevel l, net.minecraft.util.RandomSource r, BlockPos pos, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			Block.popResource(l, pos, new net.minecraft.world.item.ItemStack(this));
		}
	}

	/** Tappeto di fiori nostro: la disposizione dei fiori (5 varianti) è fissata quando lo piazzi, così non cambia nei gruppetti. */
	public static class TappetoFiori extends FlowerBedBlock {
		public TappetoFiori(Properties p) {
			super(p, 3);
			registerDefaultState(defaultBlockState().setValue(Nature2.Sassi.VARIANTE, 0));
		}

		@Override
		protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b);
			b.add(Nature2.Sassi.VARIANTE);
		}

		@Override
		public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c) {
			BlockState s = super.getStateForPlacement(c);
			BlockState prima = c.getLevel().getBlockState(c.getClickedPos());
			if (s == null || prima.is(this)) return s;
			return s.setValue(Nature2.Sassi.VARIANTE, SmallPiles.variantOf(c.getClickedPos()));
		}
	}

	/** Ninfea fiorita: con la farina d'ossa ne fa cadere un'altra. */
	public static class NinfeaFiorita extends LilyPadBlock implements net.minecraft.world.level.block.BonemealableBlock {
		public NinfeaFiorita(Properties p) {
			super(p);
		}

		@Override
		public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader l, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return true;
		}

		@Override
		public boolean isBonemealSuccess(net.minecraft.world.level.Level l, net.minecraft.util.RandomSource r, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return true;
		}

		@Override
		public void performBonemeal(net.minecraft.server.level.ServerLevel l, net.minecraft.util.RandomSource r, BlockPos pos, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			Block.popResource(l, pos, new net.minecraft.world.item.ItemStack(this));
		}
	}

	/** Fiore piccolo che con la farina d'ossa ne fa cadere un altro. */
	public static class FioreBonemeal extends FlowerBlock implements net.minecraft.world.level.block.BonemealableBlock {
		public FioreBonemeal(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> eff, float sec, Properties p) {
			super(eff, sec, p);
		}

		@Override
		public boolean isValidBonemealTarget(LevelReader l, BlockPos pos, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return true;
		}

		@Override
		public boolean isBonemealSuccess(net.minecraft.world.level.Level l, net.minecraft.util.RandomSource r, BlockPos pos, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return true;
		}

		@Override
		public void performBonemeal(net.minecraft.server.level.ServerLevel l, net.minecraft.util.RandomSource r, BlockPos pos, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			Block.popResource(l, pos, new net.minecraft.world.item.ItemStack(this));
		}
	}

	/** Fiore del deserto: sta anche sulla sabbia. */
	public static class FioreDeserto extends FioreBonemeal {
		public FioreDeserto(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> eff, float sec, Properties p) {
			super(eff, sec, p);
		}

		@Override
		protected boolean mayPlaceOn(BlockState s, net.minecraft.world.level.BlockGetter g, BlockPos p) {
			return s.is(net.minecraft.tags.BlockTags.SAND) || super.mayPlaceOn(s, g, p);
		}
	}

	static Identifier id(String n) {
		return Names.id(n);
	}

	static BlockBehaviour.Properties pr(String n, Block base) {
		return BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, id(n)));
	}

	static Item.Properties ip(String n) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n)));
	}

	static Block registerBlock(String n, Block b) {
		return Registry.register(BuiltInRegistries.BLOCK, id(n), b);
	}

	static Item registerItem(String n, Item i) {
		return Registry.register(BuiltInRegistries.ITEM, id(n), i);
	}

	private static ResourceKey<PlacedFeature> pf(String n) {
		return ResourceKey.create(Registries.PLACED_FEATURE, id(n));
	}

	@SafeVarargs
	private static void generateGeode(String n, ResourceKey<Biome>... biomi) {
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(biomi), GenerationStep.Decoration.VEGETAL_DECORATION, pf(n));
	}

	public static final String[] TAPPETI = {"fiori_azzurri", "fiori_viola", "fiori_arancioni", "fiori_magenta", "fiori_rossi"};

	public static void register() {
		// farina d'ossa sui fiori piccoli vanilla: ne fanno cadere uno uguale, come i fiori della mod
		net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((pl, l, h, hit) -> {
			var st = pl.getItemInHand(h);
			if (!st.is(net.minecraft.world.item.Items.BONE_MEAL)) return net.minecraft.world.InteractionResult.PASS;
			BlockState s = l.getBlockState(hit.getBlockPos());
			// la rosa avvizzita no: moltiplicarla con la farina d'ossa sarebbe troppo facile
			if (!(s.getBlock() instanceof FlowerBlock) || s.getBlock() instanceof net.minecraft.world.level.block.BonemealableBlock
				|| s.is(Blocks.WITHER_ROSE)) return net.minecraft.world.InteractionResult.PASS;
			if (!l.isClientSide()) {
				Block.popResource(l, hit.getBlockPos(), new net.minecraft.world.item.ItemStack(s.getBlock()));
				l.levelEvent(1505, hit.getBlockPos(), 15);
				if (!pl.isCreative()) st.shrink(1);
			}
			return net.minecraft.world.InteractionResult.SUCCESS;
		});
		Block lav = registerBlock("lavanda", new FioreBonemeal(MobEffects.SPEED, 5, pr("lavanda", Blocks.ALLIUM)));
		registerItem("lavanda", new BlockItem(lav, ip("lavanda").useBlockDescriptionPrefix()));
		// lavanda alta: fiore di due blocchi, col farina d'ossa ne fa cadere un'altra (come i fiori alti vanilla)
		Block lavAlta = registerBlock("lavanda_alta", new net.minecraft.world.level.block.TallFlowerBlock(pr("lavanda_alta", Blocks.LILAC)));
		registerItem("lavanda_alta", new DoubleHighBlockItem(lavAlta, ip("lavanda_alta").useBlockDescriptionPrefix()));
		Block ste = registerBlock("stella_alpina", new FioreBonemeal(MobEffects.RESISTANCE, 5, pr("stella_alpina", Blocks.OXEYE_DAISY)));
		registerItem("stella_alpina", new BlockItem(ste, ip("stella_alpina").useBlockDescriptionPrefix()));
		Block tifa = registerBlock("tifa", new Tifa(pr("tifa", Blocks.PEONY)));
		registerItem("tifa", new DoubleHighBlockItem(tifa, ip("tifa").useBlockDescriptionPrefix()));
		Block nin = registerBlock("ninfea_fiorita", new NinfeaFiorita(pr("ninfea_fiorita", Blocks.LILY_PAD)));
		registerItem("ninfea_fiorita", new PlaceOnFluidBlockItem(nin, ip("ninfea_fiorita").useBlockDescriptionPrefix()));
		Block gli = registerBlock("glicine", new Glicine(pr("glicine", Blocks.VINE)));
		registerItem("baccello_glicine", new BlockItem(gli, ip("baccello_glicine").useItemDescriptionPrefix()));
		// fiori del deserto (crescono sulla sabbia) e orchidee colorate
		// fiore di cipolla: l'allium vanilla di una volta, si ottiene rompendo la cipolla selvatica
		Block cip = registerBlock("onion_flower", new FioreBonemeal(MobEffects.FIRE_RESISTANCE, 4, pr("onion_flower", Blocks.ALLIUM)));
		registerItem("onion_flower", new BlockItem(cip, ip("onion_flower").useBlockDescriptionPrefix()));
		java.util.List<Block> vasabili = new java.util.ArrayList<>(java.util.List.of(lav, ste, cip));
		for (String n : new String[] {"fiore_deserto_rosa", "fiore_deserto_arancio", "fiore_deserto_bianco"}) {
			Block b = registerBlock(n, new FioreDeserto(MobEffects.FIRE_RESISTANCE, 4, pr(n, Blocks.AZURE_BLUET)));
			registerItem(n, new BlockItem(b, ip(n).useBlockDescriptionPrefix()));
			vasabili.add(b);
		}
		for (String n : new String[] {"yellow_orchid", "pink_orchid", "white_orchid"}) {
			Block b = registerBlock(n, new FioreBonemeal(MobEffects.SATURATION, 0.35F, pr(n, Blocks.BLUE_ORCHID)));
			registerItem(n, new BlockItem(b, ip(n).useBlockDescriptionPrefix()));
			vasabili.add(b);
		}
		Block cactusGiallo = registerBlock("yellow_cactus_flower", new net.minecraft.world.level.block.CactusFlowerBlock(pr("yellow_cactus_flower", Blocks.CACTUS_FLOWER)));
		registerItem("yellow_cactus_flower", new BlockItem(cactusGiallo, ip("yellow_cactus_flower").useBlockDescriptionPrefix()));
		for (Block f : vasabili) {
			String n = "potted_" + Names.percorso(BuiltInRegistries.BLOCK.getKey(f));
			registerBlock(n, new net.minecraft.world.level.block.FlowerPotBlock(f, pr(n, Blocks.POTTED_POPPY)));
		}
		for (String t : TAPPETI) {
			Block b = registerBlock(t, new TappetoFiori(pr(t, Blocks.WILDFLOWERS)));
			registerItem(t, new BlockItem(b, ip(t).useBlockDescriptionPrefix()));
		}

		// la lavanda adesso nasce solo nei campi di lavanda (bioma con TerraBlender)
		generateGeode("patch_star_alpine", Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_FOREST);
		generateGeode("patch_cattail", Biomes.SWAMP, Biomes.MANGROVE_SWAMP, Biomes.RIVER, Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST, Biomes.TAIGA, Biomes.MEADOW);
		for (String n : new String[] {"fiore_deserto_rosa", "fiore_deserto_arancio", "fiore_deserto_bianco", "yellow_cactus_flower"})
			generateGeode("patch_" + n, Biomes.DESERT);
		generateGeode("patch_yellow_orchid", Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE);
		generateGeode("patch_pink_orchid", Biomes.JUNGLE, Biomes.BAMBOO_JUNGLE, Biomes.MANGROVE_SWAMP);
		generateGeode("patch_white_orchid", Biomes.SWAMP, Biomes.SPARSE_JUNGLE, Biomes.MANGROVE_SWAMP);
		generateGeode("patch_flowers_light_blue", Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA);
		generateGeode("patch_flowers_magenta", Biomes.MEADOW);
		ResourceKey<Biome> uliveto = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Names.id("olive_grove"));
		generateGeode("patch_flowers_red", Biomes.FOREST, uliveto);
		// più argilla: dischi più grandi sotto l'acqua di fiumi, laghi e paludi (non negli oceani)
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld().and(BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_OCEAN).negate()),
			GenerationStep.Decoration.UNDERGROUND_ORES, pf("clay_extra"));
		// Colture selvatiche di Farmer's Delight (MIT): barbabietola, carota, patata, cipolla, pomodoro (cavolo tolto).
		for (String c : new String[] {"wild_beetroots", "wild_carrots", "wild_potatoes", "wild_onions", "wild_tomatoes", "wild_cabbages"}) {
			Block b = registerBlock(c, new FioreBonemeal(MobEffects.SATURATION, 0, pr(c, Blocks.POPPY)));
			registerItem(c, new BlockItem(b, ip(c).useBlockDescriptionPrefix()));
		}
		generateGeode("patch_wild_beetroots", Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.SAVANNA);
		generateGeode("patch_wild_carrots", Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.PLAINS);
		generateGeode("patch_wild_potatoes", Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.FOREST);
		generateGeode("patch_wild_onions", Biomes.PLAINS, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, uliveto);
		generateGeode("patch_wild_tomatoes", Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, uliveto);
		generateGeode("patch_wild_cabbages", Biomes.TAIGA, Biomes.MEADOW, Biomes.FOREST);
		// Riso selvatico di Farmer's Delight: come la tifa, cresce in acqua.
		Block riso = registerBlock("wild_rice", new Tifa(pr("wild_rice", Blocks.PEONY)));
		registerItem("wild_rice", new DoubleHighBlockItem(riso, ip("wild_rice").useBlockDescriptionPrefix()));
		generateGeode("patch_wild_rice", Biomes.RIVER, Biomes.SWAMP, Biomes.MANGROVE_SWAMP);
	}
}

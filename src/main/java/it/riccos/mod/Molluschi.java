package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Cozze (1-3 per blocco, attaccate ai lati delle rocce), ostriche (sul fondo: col tasto destro si aprono,
 * danno un'ostrica da mangiare e ogni tanto una perla), perla e blocco di madreperla.
 * La generazione e i piatti si decidono dopo.
 */
public final class Molluschi {
	private Molluschi() {
	}

	static Block COZZE, OSTRICA, MADREPERLA;
	static Item PERLA, OSTRICA_CRUDA;

	/** cozze sul lato di un blocco: la direzione è quella verso cui guardano (il muro sta dietro) */
	public static class CozzeBlock extends Block implements SimpleWaterloggedBlock {
		public static final IntegerProperty COZZE_N = IntegerProperty.create("mussels", 1, 3);
		public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
		public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
		static final VoxelShape[] FORME = {
			Block.box(0, 0, 0, 16, 16, 2), Block.box(14, 0, 0, 16, 16, 16), Block.box(0, 0, 14, 16, 16, 16), Block.box(0, 0, 0, 2, 16, 16)};

		public CozzeBlock(Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(COZZE_N, 1).setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(COZZE_N, FACING, WATERLOGGED);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext ctx) {
			BlockState c = ctx.getLevel().getBlockState(ctx.getClickedPos());
			if (c.is(this)) return c.setValue(COZZE_N, Math.min(3, c.getValue(COZZE_N) + 1));
			Direction d = ctx.getClickedFace();
			if (d.getAxis().isVertical()) d = ctx.getHorizontalDirection().getOpposite();
			BlockState s = defaultBlockState().setValue(FACING, d).setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).is(Fluids.WATER));
			return canSurvive(s, ctx.getLevel(), ctx.getClickedPos()) ? s : null;
		}

		@Override
		protected boolean canBeReplaced(BlockState s, BlockPlaceContext ctx) {
			if (!ctx.isSecondaryUseActive() && ctx.getItemInHand().is(asItem()) && s.getValue(COZZE_N) < 3) return true;
			return super.canBeReplaced(s, ctx);
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
			Direction d = s.getValue(FACING);
			BlockPos muro = p.relative(d.getOpposite());
			return l.getBlockState(muro).isFaceSturdy(l, muro, d);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORME[s.getValue(FACING).get2DDataValue()];
		}

		@Override
		protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return Shapes.empty();
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState ns, RandomSource r) {
			if (s.getValue(WATERLOGGED)) t.scheduleTick(p, Fluids.WATER, Fluids.WATER.getTickDelay(l));
			if (!canSurvive(s, l, p)) return Blocks.AIR.defaultBlockState();
			return super.updateShape(s, l, t, p, d, np, ns, r);
		}

		@Override
		protected FluidState getFluidState(BlockState s) {
			return s.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(s);
		}
	}

	/** ostrica sul fondo: col tasto destro si apre */
	public static class OstricaBlock extends Block implements SimpleWaterloggedBlock {
		public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
		static final VoxelShape FORMA = Block.box(2, 0, 2, 14, 3, 14);

		public OstricaBlock(Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(WATERLOGGED, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(WATERLOGGED);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext ctx) {
			return defaultBlockState().setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).is(Fluids.WATER));
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
			if (l instanceof ServerLevel sl) {
				Block.popResource(sl, p, new ItemStack(OSTRICA_CRUDA));
				if (sl.getRandom().nextInt(20) == 0) Block.popResource(sl, p, new ItemStack(PERLA));
				sl.playSound(null, p, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 0.7F, 1.3F);
				sl.setBlock(p, s.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
			return l.getBlockState(p.below()).isFaceSturdy(l, p.below(), Direction.UP);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState ns, RandomSource r) {
			if (s.getValue(WATERLOGGED)) t.scheduleTick(p, Fluids.WATER, Fluids.WATER.getTickDelay(l));
			if (d == Direction.DOWN && !canSurvive(s, l, p)) return Blocks.AIR.defaultBlockState();
			return super.updateShape(s, l, t, p, d, np, ns, r);
		}

		@Override
		protected FluidState getFluidState(BlockState s) {
			return s.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(s);
		}
	}

	/** cozze sui lati delle rocce, dalla superficie fino a 6 blocchi sotto, in acqua (anche sui faraglioni) */
	static boolean cozze(net.minecraft.world.level.WorldGenLevel l, RandomSource r, BlockPos o) {
		int mare = l.getSeaLevel() - 1;
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4;
		boolean fatto = false;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int i = 0; i < 40; i++) {
			p.set(x0 + r.nextInt(16), mare - r.nextInt(7), z0 + r.nextInt(16));
			if (!l.getBlockState(p).is(Blocks.WATER) || !l.getFluidState(p).isSource()) continue;
			for (Direction d : Direction.Plane.HORIZONTAL) {
				BlockPos muro = p.relative(d.getOpposite());
				BlockState m = l.getBlockState(muro);
				if (!(m.is(Blocks.STONE) || m.is(Blocks.ANDESITE) || m.is(Blocks.COBBLESTONE) || m.is(Blocks.MOSSY_COBBLESTONE) || m.is(Blocks.GRANITE)
					|| m.is(Blocks.DIORITE) || m.is(Blocks.DEEPSLATE) || m.is(Blocks.TUFF))) continue;
				if (!m.isFaceSturdy(l, muro, d)) continue;
				// a grappoli: anche i punti sopra e sotto sulla stessa parete
				for (int dy = -1; dy <= 1; dy++) {
					BlockPos q = p.above(dy), mq = q.relative(d.getOpposite());
					if (!l.getBlockState(q).is(Blocks.WATER) || !l.getBlockState(mq).isFaceSturdy(l, mq, d) || r.nextInt(3) == 0) continue;
					l.setBlock(q, COZZE.defaultBlockState().setValue(CozzeBlock.FACING, d).setValue(CozzeBlock.WATERLOGGED, true)
						.setValue(CozzeBlock.COZZE_N, 1 + r.nextInt(3)), 2);
					fatto = true;
				}
				break;
			}
		}
		return fatto;
	}

	/** ostriche sul fondo, a gruppetti, su ghiaia e roccia a 3-15 blocchi di profondità */
	static boolean ostriche(net.minecraft.world.level.WorldGenLevel l, RandomSource r, BlockPos o) {
		int mare = l.getSeaLevel() - 1;
		int cx = (o.getX() & ~15) + 3 + r.nextInt(10), cz = (o.getZ() & ~15) + 3 + r.nextInt(10);
		boolean fatto = false;
		for (int i = 0; i < 2 + r.nextInt(4); i++) {
			int x = cx + r.nextInt(5) - 2, z = cz + r.nextInt(5) - 2;
			int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, x, z);
			int prof = mare - y + 1;
			if (prof < 3 || prof > 15) continue;
			BlockPos p = new BlockPos(x, y, z);
			if (!l.getBlockState(p).is(Blocks.WATER) || !l.getFluidState(p).isSource()) continue;
			BlockState sotto = l.getBlockState(p.below());
			if (!(sotto.is(Blocks.GRAVEL) || sotto.is(Blocks.STONE) || sotto.is(Blocks.ANDESITE) || sotto.is(Blocks.COBBLESTONE) || sotto.is(Blocks.CLAY) || sotto.is(Blocks.SAND))) continue;
			l.setBlock(p, OSTRICA.defaultBlockState().setValue(OstricaBlock.WATERLOGGED, true), 2);
			fatto = true;
		}
		return fatto;
	}

	public static void register() {
		COZZE = Flowers.registerBlock("mussels", new CozzeBlock(Flowers.pr("mussels", Blocks.PINK_PETALS)));
		Vegetation.registerWithItem("mussels", COZZE);
		OSTRICA = Flowers.registerBlock("oyster", new OstricaBlock(Flowers.pr("oyster", Blocks.TUBE_CORAL_BLOCK).noOcclusion().strength(0.5F)));
		Vegetation.registerWithItem("oyster", OSTRICA);
		MADREPERLA = Flowers.registerBlock("nacre_block", new Block(Flowers.pr("nacre_block", Blocks.QUARTZ_BLOCK)));
		Vegetation.registerWithItem("nacre_block", MADREPERLA);
		PERLA = Flowers.registerItem("pearl", new Item(Flowers.ip("pearl")));
		Nature2.feature("mussels", Molluschi::cozze);
		Nature2.feature("oysters", Molluschi::ostriche);
		var mari = net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_OCEAN)
			.or(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.STONY_SHORE));
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(mari, net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION, Mari.chiave("mussels"));
		var ostriche = net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.OCEAN, net.minecraft.world.level.biome.Biomes.LUKEWARM_OCEAN,
			net.minecraft.world.level.biome.Biomes.WARM_OCEAN, net.minecraft.world.level.biome.Biomes.COLD_OCEAN, Laguna.CHIAVE);
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(ostriche, net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION, Mari.chiave("oysters"));
		OSTRICA_CRUDA = Flowers.registerItem("raw_oyster", new Item(Flowers.ip("raw_oyster").food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build())));
	}
}

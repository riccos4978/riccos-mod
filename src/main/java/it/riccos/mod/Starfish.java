package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Stelle marine: piatte sul fondo, fino a 3 nello stesso blocco (come i petali rosa, ogni clic ne aggiunge una).
 * Stanno in acqua e fuori. Decorazione, e il pescatore le compra.
 */
public final class Starfish {
	private Starfish() {
	}

	static final String[] COLORI = {"orange", "purple", "red"};
	static final Block[] BLOCCHI = new Block[COLORI.length];

	public static class StarfishBlock extends Block implements SimpleWaterloggedBlock {
		public static final IntegerProperty STELLE = IntegerProperty.create("starfish", 1, 3);
		public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
		public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
		static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 1, 16);

		public StarfishBlock(Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(STELLE, 1).setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(STELLE, FACING, WATERLOGGED);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext ctx) {
			BlockState c = ctx.getLevel().getBlockState(ctx.getClickedPos());
			if (c.is(this)) return c.setValue(STELLE, Math.min(3, c.getValue(STELLE) + 1));
			boolean acqua = ctx.getLevel().getFluidState(ctx.getClickedPos()).is(Fluids.WATER);
			return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()).setValue(WATERLOGGED, acqua);
		}

		@Override
		protected boolean canBeReplaced(BlockState s, BlockPlaceContext ctx) {
			if (!ctx.isSecondaryUseActive() && ctx.getItemInHand().is(asItem()) && s.getValue(STELLE) < 3) return true;
			return super.canBeReplaced(s, ctx);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return net.minecraft.world.phys.shapes.Shapes.empty();
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
			return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess t, BlockPos pos, Direction d, BlockPos np, BlockState ns, RandomSource r) {
			if (s.getValue(WATERLOGGED)) t.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
			if (d == Direction.DOWN && !canSurvive(s, level, pos)) return Blocks.AIR.defaultBlockState();
			return super.updateShape(s, level, t, pos, d, np, ns, r);
		}

		@Override
		protected FluidState getFluidState(BlockState s) {
			return s.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(s);
		}
	}

	/** Sul fondo basso e medio (3-20 blocchi), su sabbia, ghiaia e roccia: gruppetti di 1-3 stelle. Arancione e rossa solo nei mari caldi. */
	static boolean fondale(WorldGenLevel l, RandomSource r, BlockPos o) {
		boolean fatto = false;
		int mare = l.getSeaLevel() - 1;
		for (int i = 0; i < 4; i++) {
			int x = (o.getX() & ~15) + r.nextInt(16), z = (o.getZ() & ~15) + r.nextInt(16);
			int y = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
			int prof = mare - y + 1;
			if (prof < 3 || prof > 20) continue;
			BlockPos p = new BlockPos(x, y, z);
			if (!l.getBlockState(p).is(Blocks.WATER) || !l.getFluidState(p).isSource()) continue;
			BlockState sotto = l.getBlockState(p.below());
			if (!(Seabed.fondale(sotto) || sotto.is(Blocks.STONE) || sotto.is(Blocks.ANDESITE) || sotto.is(Blocks.COBBLESTONE) || sotto.is(Blocks.MOSSY_COBBLESTONE))) continue;
			var b = l.getBiome(p);
			boolean caldo = Mari.caldo(b);
			Block s = caldo ? BLOCCHI[r.nextInt(3)] : BLOCCHI[1];
			l.setBlock(p, s.defaultBlockState().setValue(StarfishBlock.STELLE, 1 + r.nextInt(3))
				.setValue(StarfishBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r)).setValue(StarfishBlock.WATERLOGGED, true), 2);
			fatto = true;
		}
		return fatto;
	}

	/** Ogni tanto sulla spiaggia, vicino all'acqua, come portate dalla marea. */
	static boolean spiaggia(WorldGenLevel l, RandomSource r, BlockPos o) {
		int mare = l.getSeaLevel();
		int x = (o.getX() & ~15) + r.nextInt(16), z = (o.getZ() & ~15) + r.nextInt(16);
		int y = l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
		if (y < mare || y > mare + 1) return false;
		BlockPos p = new BlockPos(x, y, z);
		if (!l.getBlockState(p).isAir() || !l.getBlockState(p.below()).is(net.minecraft.tags.BlockTags.SAND)) return false;
		boolean vicino = false;
		for (Direction d : Direction.Plane.HORIZONTAL)
			for (int k = 1; k <= 3 && !vicino; k++) vicino = l.getFluidState(p.below().relative(d, k)).is(Fluids.WATER);
		if (!vicino) return false;
		if (l.getBiome(p).is(net.minecraft.world.level.biome.Biomes.SNOWY_BEACH)) return false;
		Block s = BLOCCHI[r.nextInt(3)];
		l.setBlock(p, s.defaultBlockState().setValue(StarfishBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r)), 2);
		return true;
	}

	public static void register() {
		for (int i = 0; i < COLORI.length; i++) {
			String n = COLORI[i] + "_starfish";
			BLOCCHI[i] = Flowers.registerBlock(n, new StarfishBlock(Flowers.pr(n, Blocks.PINK_PETALS)));
			Vegetation.registerWithItem(n, BLOCCHI[i]);
		}
		Nature2.feature("seabed_starfish", Starfish::fondale);
		Nature2.feature("beach_starfish", Starfish::spiaggia);
		var mari = net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.WARM_OCEAN,
			net.minecraft.world.level.biome.Biomes.LUKEWARM_OCEAN, net.minecraft.world.level.biome.Biomes.DEEP_LUKEWARM_OCEAN,
			net.minecraft.world.level.biome.Biomes.OCEAN, net.minecraft.world.level.biome.Biomes.DEEP_OCEAN, Laguna.CHIAVE);
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(mari, net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION, Mari.chiave("seabed_starfish"));
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_BEACH),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION, Mari.chiave("beach_starfish"));
	}
}

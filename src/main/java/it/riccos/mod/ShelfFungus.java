package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mushrooms a mensola della betulla: da 1 a 3 mensole piatte attaccate al fianco di un tronco.
 * FACING è la direzione verso cui sporgono (opposta al tronco). Cliccando con un altro fungo se ne aggiunge una.
 */
public class ShelfFungus extends HorizontalDirectionalBlock implements net.minecraft.world.level.block.BonemealableBlock {
	public static final IntegerProperty MENSOLE = IntegerProperty.create("mensole", 1, 3);
	/** mensole verso nord (tronco a sud): x0, x1, y0, sporgenza */
	static final int[][] M = {{1, 8, 10, 5}, {8, 15, 5, 5}, {2, 9, 1, 5}};

	public ShelfFungus(Properties p) {
		super(p);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(MENSOLE, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		b.add(FACING, MENSOLE);
	}

	private static VoxelShape forma(Direction d, int n) {
		VoxelShape s = Shapes.empty();
		for (int i = 0; i < n; i++) {
			int x0 = M[i][0], x1 = M[i][1], y0 = M[i][2], dz = M[i][3];
			VoxelShape b = switch (d) {
				case SOUTH -> Block.box(16 - x1, y0, 0, 16 - x0, y0 + 3, dz);
				case EAST -> Block.box(0, y0, x0, dz, y0 + 3, x1);
				case WEST -> Block.box(16 - dz, y0, 16 - x1, 16, y0 + 3, 16 - x0);
				default -> Block.box(x0, y0, 16 - dz, x1, y0 + 3, 16);
			};
			s = Shapes.or(s, b);
		}
		return s;
	}

	@Override
	protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return forma(s.getValue(FACING), s.getValue(MENSOLE));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockState c = ctx.getLevel().getBlockState(ctx.getClickedPos());
		if (c.is(this)) return c.setValue(MENSOLE, Math.min(3, c.getValue(MENSOLE) + 1));
		Direction d = ctx.getClickedFace();
		if (!d.getAxis().isHorizontal()) return null;
		BlockState s = defaultBlockState().setValue(FACING, d);
		return s.canSurvive(ctx.getLevel(), ctx.getClickedPos()) ? s : null;
	}

	@Override
	protected boolean canBeReplaced(BlockState s, BlockPlaceContext ctx) {
		if (!ctx.isSecondaryUseActive() && ctx.getItemInHand().is(asItem()) && s.getValue(MENSOLE) < 3) return true;
		return super.canBeReplaced(s, ctx);
	}

	@Override
	protected boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
		// si attacca al lato di qualsiasi blocco pieno (nel mondo nascono comunque solo sui tronchi)
		Direction f = s.getValue(FACING);
		BlockPos dietro = pos.relative(f.getOpposite());
		return level.getBlockState(dietro).isFaceSturdy(level, dietro, f) || level.getBlockState(dietro).is(BlockTags.LOGS);
	}

	@Override
	protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess t, BlockPos pos, Direction dir, BlockPos nPos, BlockState n, RandomSource r) {
		if (dir == s.getValue(FACING).getOpposite() && !s.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
		return super.updateShape(s, level, t, pos, dir, nPos, n, r);
	}

	@Override
	public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader l, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.BonemealSource src) {
		return true;
	}

	@Override
	public boolean isBonemealSuccess(net.minecraft.world.level.Level l, net.minecraft.util.RandomSource r, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.BonemealSource src) {
		return true;
	}

	/** Farina d'ossa: aggiunge una mensola; con 3 mensole ne fa cadere una da raccogliere. */
	@Override
	public void performBonemeal(net.minecraft.server.level.ServerLevel l, RandomSource r, BlockPos pos, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
		if (s.getValue(MENSOLE) < 3) l.setBlock(pos, s.setValue(MENSOLE, s.getValue(MENSOLE) + 1), 2);
		else Block.popResource(l, pos, new net.minecraft.world.item.ItemStack(this));
	}
}

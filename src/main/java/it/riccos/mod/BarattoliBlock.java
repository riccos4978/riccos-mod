package it.riccos.mod;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Da 1 a 3 barattoli di vetro sullo stesso blocco: cliccando con un altro barattolo se ne aggiunge uno. */
public class BarattoliBlock extends Block {
	public static final IntegerProperty BARATTOLI = IntegerProperty.create("barattoli", 1, 3);
	private static final VoxelShape[] SHAPES = {
		Block.box(4, 0, 4, 12, 10, 12),
		Block.box(1, 0, 1, 15, 10, 15),
		Block.box(1, 0, 1, 15, 10, 15)
	};
	private final Supplier<Item> item;

	public BarattoliBlock(Properties props, Supplier<Item> item) {
		super(props);
		this.item = item;
		registerDefaultState(stateDefinition.any().setValue(BARATTOLI, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(BARATTOLI); }

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockState c = ctx.getLevel().getBlockState(ctx.getClickedPos());
		if (c.is(this)) return c.setValue(BARATTOLI, Math.min(3, c.getValue(BARATTOLI) + 1));
		return defaultBlockState();
	}

	@Override
	protected boolean canBeReplaced(BlockState state, BlockPlaceContext ctx) {
		if (!ctx.isSecondaryUseActive() && ctx.getItemInHand().is(item.get()) && state.getValue(BARATTOLI) < 3) return true;
		return super.canBeReplaced(state, ctx);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPES[state.getValue(BARATTOLI) - 1];
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return Block.canSupportCenter(level, pos.below(), Direction.UP);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction dir, BlockPos nPos, BlockState nState, RandomSource random) {
		if (dir == Direction.DOWN && !state.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
		return super.updateShape(state, level, ticks, pos, dir, nPos, nState, random);
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(item.get());
	}
}

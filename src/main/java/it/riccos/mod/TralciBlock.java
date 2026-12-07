package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Tralci del salice: pendono dalle foglie (o da altri tralci), senza collisione. */
public class TralciBlock extends Block {
	private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);

	/** Ultimo pezzo in basso: fili tagliati ad altezze diverse, come le liane delle bacche luminose. */
	public static final net.minecraft.world.level.block.state.properties.BooleanProperty PUNTA =
		net.minecraft.world.level.block.state.properties.BooleanProperty.create("punta");

	public TralciBlock(Properties props) {
		super(props);
		registerDefaultState(defaultBlockState().setValue(PUNTA, true));
	}

	@Override
	protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> b) {
		b.add(PUNTA);
	}

	@Override
	public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext ctx) {
		return defaultBlockState().setValue(PUNTA, !ctx.getLevel().getBlockState(ctx.getClickedPos().below()).is(this));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPE;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockState sopra = level.getBlockState(pos.above());
		return sopra.is(this) || sopra.is(BlockTags.LEAVES);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir, BlockPos nPos, BlockState nState, RandomSource random) {
		if (dir == Direction.UP && !canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
		if (dir == Direction.DOWN) return state.setValue(PUNTA, !nState.is(this));
		return super.updateShape(state, level, ticks, pos, dir, nPos, nState, random);
	}
}

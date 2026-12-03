package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Pila di 1-5 libri: i colori dei singoli libri stanno nel block entity. */
public class PilaLibriBlock extends HorizontalDirectionalBlock implements EntityBlock {
	public static final int MAX = 5;
	public static final IntegerProperty LIBRI = IntegerProperty.create("libri", 1, MAX);

	public PilaLibriBlock(Properties props) {
		super(props);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIBRI, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIBRI); }

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		CustomModelData cmd = ctx.getItemInHand().get(DataComponents.CUSTOM_MODEL_DATA);
		int n = cmd == null || cmd.colors().isEmpty() ? 1 : Math.min(MAX, cmd.colors().size());
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()).setValue(LIBRI, n);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return Block.box(2, 0, 2, 14, 2 * state.getValue(LIBRI), 14);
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
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PilaLibriBlockEntity(pos, state);
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		if (level.getBlockEntity(pos) instanceof PilaLibriBlockEntity be) return be.comeOggetto();
		return new ItemStack(RiccosMod.PILA_LIBRI_ITEM);
	}
}

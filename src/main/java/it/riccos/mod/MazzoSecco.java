package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mazzo di fiori secchi: il fiore secco si piazza sotto un blocco (pende dal soffitto, come una lanterna appesa)
 * o su un muro (appeso a un chiodo). Sul pavimento no. Se il blocco che lo regge sparisce, cade.
 */
public class MazzoSecco extends Block {
	public static final BooleanProperty APPESO = BlockStateProperties.HANGING;
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	private static final VoxelShape SOFFITTO = Block.box(4, 3, 4, 12, 16, 12);
	private static final VoxelShape NORD = Block.box(3, 2, 13, 13, 15, 16), SUD = Block.box(3, 2, 0, 13, 15, 3),
		OVEST = Block.box(13, 2, 3, 16, 15, 13), EST = Block.box(0, 2, 3, 3, 15, 13);

	public MazzoSecco(Properties p) {
		super(p);
		registerDefaultState(stateDefinition.any().setValue(APPESO, true).setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		b.add(APPESO, FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext c) {
		Direction d = c.getClickedFace();
		BlockState s;
		if (d == Direction.DOWN) s = defaultBlockState().setValue(APPESO, true);
		else if (d.getAxis().isHorizontal()) s = defaultBlockState().setValue(APPESO, false).setValue(FACING, d);
		else return null;
		return s.canSurvive(c.getLevel(), c.getClickedPos()) ? s : null;
	}

	@Override
	protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
		if (s.getValue(APPESO)) return Block.canSupportCenter(l, p.above(), Direction.DOWN);
		Direction f = s.getValue(FACING);
		BlockPos muro = p.relative(f.getOpposite());
		return l.getBlockState(muro).isFaceSturdy(l, muro, f);
	}

	@Override
	protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState n, RandomSource r) {
		return s.canSurvive(l, p) ? s : Blocks.AIR.defaultBlockState();
	}

	@Override
	protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
		if (s.getValue(APPESO)) return SOFFITTO;
		Direction f = s.getValue(FACING);
		return f == Direction.NORTH ? NORD : f == Direction.SOUTH ? SUD : f == Direction.WEST ? OVEST : EST;
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
		return net.minecraft.world.phys.shapes.Shapes.empty();
	}
}

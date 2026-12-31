package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Candelabro a 3 candele: in piedi sul pavimento o appeso al muro (stesso blocco, modello diverso). */
public class CandelabraBlock extends CandleHolderBlock {
	public static final BooleanProperty MURO = BooleanProperty.create("muro");
	/** Rotazione fine in piedi: 0-3 passi da 22,5° in senso orario oltre a FACING (16 direzioni come le teste). */
	public static final net.minecraft.world.level.block.state.properties.IntegerProperty ANGOLO = net.minecraft.world.level.block.state.properties.IntegerProperty.create("angolo", 0, 3);
	private static final VoxelShape SHAPE_NS = Block.box(1, 0, 6, 15, 14, 10);
	private static final VoxelShape SHAPE_EW = Block.box(6, 0, 1, 10, 14, 15);

	public CandelabraBlock(Properties props) {
		super(props);
		registerDefaultState(defaultBlockState().setValue(MURO, false).setValue(ANGOLO, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		super.createBlockStateDefinition(b);
		b.add(MURO, ANGOLO);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		Direction face = ctx.getClickedFace();
		if (face.getAxis().isHorizontal() && wallHolds(ctx.getLevel(), ctx.getClickedPos(), face)) {
			return defaultBlockState().setValue(FACING, face).setValue(MURO, true);
		}
		int seg = net.minecraft.world.level.block.state.properties.RotationSegment.convertToSegment(ctx.getRotation() + 180.0F);
		Direction f = net.minecraft.world.level.block.state.properties.RotationSegment.convertToDirection(seg / 4 * 4).orElse(Direction.SOUTH);
		return defaultBlockState().setValue(FACING, f).setValue(ANGOLO, seg % 4);
	}

	@Override
	protected BlockState rotate(BlockState s, net.minecraft.world.level.block.Rotation r) {
		return s.setValue(FACING, r.rotate(s.getValue(FACING)));
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return !state.getValue(MURO) || wallHolds(level, pos, state.getValue(FACING));
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction dir, BlockPos nPos, BlockState nState, RandomSource random) {
		if (state.getValue(MURO) && dir == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, level, ticks, pos, dir, nPos, nState, random);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		Direction f = state.getValue(FACING);
		if (state.getValue(MURO)) return Forme.di(state, st -> Shapes.or(box(f, 1, 7, 6, 15, 16, 10), box(f, 6, 4, 10, 10, 11, 16)));
		return f.getAxis() == Direction.Axis.Z ? SHAPE_NS : SHAPE_EW;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) return;
		Direction f = state.getValue(FACING);
		double alza = state.getValue(MURO) ? 3 : 0;
		double[][] wicks = {{8, 14.3, 8}, {3, 13.3, 8}, {13, 13.3, 8}};
		for (double[] w : wicks) {
			double[] xz = punto(f, w[0], w[2]);
			if (!state.getValue(MURO) && state.getValue(ANGOLO) > 0) {
				// girato di qualche passo da 22,5° in senso orario attorno al centro, come il modello
				double a = Math.toRadians(22.5 * state.getValue(ANGOLO)), dx = xz[0] - 8, dz = xz[1] - 8;
				xz = new double[]{8 + dx * Math.cos(a) - dz * Math.sin(a), 8 + dx * Math.sin(a) + dz * Math.cos(a)};
			}
			double px = pos.getX() + xz[0] / 16.0, py = pos.getY() + (w[1] + alza) / 16.0, pz = pos.getZ() + xz[1] / 16.0;
			if (random.nextFloat() < 0.3f) level.addParticle(ParticleTypes.SMOKE, px, py, pz, 0, 0, 0);
			level.addParticle(ParticleTypes.SMALL_FLAME, px, py, pz, 0, 0, 0);
				CandleHolderBlock.scintilla(state, level, px, py, pz, random);
		}
	}
}

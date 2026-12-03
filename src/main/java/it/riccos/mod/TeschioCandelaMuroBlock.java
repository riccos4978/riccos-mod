package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Teschio con candela appeso al muro (FACING = dove guarda, la nuca tocca il muro). */
public class TeschioCandelaMuroBlock extends LumeBlock {
	public TeschioCandelaMuroBlock(Properties props) {
		super(props);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		Direction face = ctx.getClickedFace();
		if (!face.getAxis().isHorizontal()) return null;
		return defaultBlockState().setValue(FACING, face);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		Direction f = state.getValue(FACING);
		return Shapes.or(box(f, 4, 4, 8, 12, 12, 16), box(f, 7, 12, 11, 9, 16, 13));
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) return;
		Direction f = state.getValue(FACING);
		// stoppino a (8, 16.4, 12) per FACING=north: 4 pixel verso il muro
		double px = pos.getX() + 0.5 - f.getStepX() * 0.25;
		double pz = pos.getZ() + 0.5 - f.getStepZ() * 0.25;
		double py = pos.getY() + 16.4 / 16.0;
		if (random.nextFloat() < 0.3f) level.addParticle(ParticleTypes.SMOKE, px, py, pz, 0, 0, 0);
		level.addParticle(ParticleTypes.SMALL_FLAME, px, py, pz, 0, 0, 0);
	}
}

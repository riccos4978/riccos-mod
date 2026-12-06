package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Vaso crudo d'argilla: solo decorativo, si cuoce per avere il vaso decorato. */
public class VasoBlockCrudo extends Block {
	private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);

	public VasoBlockCrudo(Properties props) {
		super(props);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPE;
	}
}

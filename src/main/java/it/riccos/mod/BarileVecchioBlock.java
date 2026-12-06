package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** I vecchi barili decorativi: alla prima occasione diventano barili da dispensa, contenuto compreso. */
public class BarileVecchioBlock extends BarrelBlock {
	public BarileVecchioBlock(Properties p) {
		super(p);
	}

	static BlockState converti(Level level, BlockPos pos, BlockState s) {
		ItemStack[] dentro = new ItemStack[0];
		if (level.getBlockEntity(pos) instanceof BarrelBlockEntity be) {
			dentro = new ItemStack[be.getContainerSize()];
			for (int i = 0; i < dentro.length; i++) dentro[i] = be.removeItemNoUpdate(i);
		}
		BlockState n = RiccosMod.BARILE_DISPENSA.defaultBlockState().setValue(FACING, s.getValue(FACING));
		level.setBlock(pos, n, 3);
		if (level.getBlockEntity(pos) instanceof BarrelBlockEntity be) {
			for (int i = 0; i < dentro.length && i < be.getContainerSize(); i++) be.setItem(i, dentro[i]);
			n = n.setValue(BarileDispensaBlock.CONTENUTO, BarileDispensaBlock.calcola(be));
			level.setBlock(pos, n, 3);
		}
		return n;
	}

	@Override
	protected void randomTick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
		converti(level, pos, s);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level.isClientSide()) return InteractionResult.SUCCESS;
		return converti(level, pos, s).useWithoutItem(level, player, hit);
	}
}

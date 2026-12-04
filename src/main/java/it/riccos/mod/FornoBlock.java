package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Forno da vasaio (texture della Kiln di Nekoma). */
public class FornoBlock extends AbstractFurnaceBlock {
	public FornoBlock(Properties props) {
		super(props);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FornoBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return createFurnaceTicker(level, type, RiccosMod.FORNO_BE);
	}

	@Override
	protected void openContainer(Level level, BlockPos pos, Player player) {
		if (level.getBlockEntity(pos) instanceof FornoBlockEntity forno) {
			player.openMenu(forno);
		}
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) return;
		double x = pos.getX() + 0.5, y = pos.getY(), z = pos.getZ() + 0.5;
		if (random.nextDouble() < 0.1) {
			level.playLocalSound(x, y, z, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
		}
		// fumo dal camino in cima
		level.addParticle(ParticleTypes.SMOKE, x + (random.nextDouble() - 0.5) * 0.2, y + 1.05, z + (random.nextDouble() - 0.5) * 0.2, 0, 0.03, 0);
		// fiamme alla bocca davanti
		Direction d = state.getValue(FACING);
		double off = random.nextDouble() * 0.4 - 0.2;
		double fx = x + d.getStepX() * 0.52 + (d.getAxis() == Direction.Axis.Z ? off : 0);
		double fz = z + d.getStepZ() * 0.52 + (d.getAxis() == Direction.Axis.X ? off : 0);
		level.addParticle(ParticleTypes.FLAME, fx, y + 0.3 + random.nextDouble() * 0.2, fz, 0, 0, 0);
	}
}

package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/** Cespuglio di bacche dolci, ma blu: si raccolgono mirtilli. */
public class CespuglioMirtilliBlock extends SweetBerryBushBlock {
	public CespuglioMirtilliBlock(Properties props) {
		super(props);
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(RiccosMod.MIRTILLI);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		int age = state.getValue(AGE);
		if (age > 1) {
			if (level instanceof ServerLevel sl) {
				int n = 1 + sl.getRandom().nextInt(2) + (age == 3 ? 1 : 0);
				popResource(sl, pos, new ItemStack(RiccosMod.MIRTILLI, n));
				sl.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS,
					1.0F, 0.8F + sl.getRandom().nextFloat() * 0.4F);
				BlockState nuovo = state.setValue(AGE, 1);
				sl.setBlock(pos, nuovo, 2);
				sl.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, nuovo));
			}
			return InteractionResult.SUCCESS;
		}
		return super.useWithoutItem(state, level, pos, player, hit);
	}
}

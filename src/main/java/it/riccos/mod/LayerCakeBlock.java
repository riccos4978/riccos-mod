package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Torta a fette come quella vanilla, ma senza la candela (altrimenti diventerebbe la torta normale). */
public class LayerCakeBlock extends CakeBlock {
	public LayerCakeBlock(Properties props) {
		super(props);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}
}

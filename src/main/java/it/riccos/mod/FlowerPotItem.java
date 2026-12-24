package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** Vaso da fiori colorato: piazza il vaso da fiori vanilla col suo colore. */
public class FlowerPotItem extends Item {
	private final int colore;

	public FlowerPotItem(Properties props, int colore) {
		super(props);
		this.colore = colore;
	}

	public int colore() {
		return colore;
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		BlockPlaceContext pc = new BlockPlaceContext(ctx);
		if (!pc.canPlace()) return InteractionResult.FAIL;
		Level level = pc.getLevel();
		BlockPos pos = pc.getClickedPos();
		BlockState state = Blocks.FLOWER_POT.defaultBlockState().setValue(FlowerPots.COLORE, colore);
		if (!state.canSurvive(level, pos)) return InteractionResult.FAIL;
		if (!level.isClientSide()) {
			if (!level.setBlock(pos, state, 11)) return InteractionResult.FAIL;
			Player player = pc.getPlayer();
			SoundEvents.STONE.placeSound().ifPresent(s ->
				level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, s, SoundSource.BLOCKS, 1.0F, 0.8F));
			level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
			pc.getItemInHand().consume(1, player);
		}
		return InteractionResult.SUCCESS;
	}
}

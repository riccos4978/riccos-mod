package it.riccos.mod;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/** Piazza una cornice spettrale come si piazza una cornice normale. */
public class CorniceItem extends Item {
	private final Supplier<EntityType<CorniceSpettrale>> tipo;

	public CorniceItem(Properties props, Supplier<EntityType<CorniceSpettrale>> tipo) {
		super(props);
		this.tipo = tipo;
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		BlockPos pos = ctx.getClickedPos();
		Direction dir = ctx.getClickedFace();
		BlockPos at = pos.relative(dir);
		Player player = ctx.getPlayer();
		ItemStack stack = ctx.getItemInHand();
		if (player != null && !player.mayUseItemAt(at, dir, stack)) return InteractionResult.FAIL;
		Level level = ctx.getLevel();
		CorniceSpettrale cornice = new CorniceSpettrale(tipo.get(), level, at, dir);
		if (!cornice.canBePlaced()) return InteractionResult.CONSUME;
		if (!level.isClientSide()) {
			cornice.playPlacementSound();
			level.gameEvent(player, GameEvent.ENTITY_PLACE, cornice.position());
			level.addFreshEntity(cornice);
		}
		stack.shrink(1);
		return InteractionResult.SUCCESS;
	}
}

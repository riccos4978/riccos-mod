package it.riccos.mod.mixin;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** La torta di zucca e la bottiglia di miele vanilla si possono piazzare (crostata di zucca, barattolo di miele). */
@Mixin(Item.class)
public abstract class ItemMixin {
	@Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
	private void riccos$piazzaCrostataZucca(UseOnContext ctx, CallbackInfoReturnable<InteractionResult> cir) {
		// libri: si piazzano per terra / sulla pila (libro e penna e libro scritto solo da accovacciati)
		if (it.riccos.mod.Config.libriPiazzabili && ((Object) this == Items.BOOK || (Object) this == Items.ENCHANTED_BOOK
				|| (((Object) this == Items.WRITABLE_BOOK || (Object) this == Items.WRITTEN_BOOK)
					&& ctx.getPlayer() != null && ctx.getPlayer().isShiftKeyDown()))) {
			InteractionResult r = it.riccos.mod.PilaLibriBlock.piazza(ctx);
			if (r != null) cir.setReturnValue(r);
			return;
		}
		Block blocco;
		if ((Object) this == Items.PUMPKIN_PIE && it.riccos.mod.Config.crostataZuccaPiazzabile) blocco = RiccosMod.CROSTATA_ZUCCA;
		else return;
		BlockPlaceContext pc = new BlockPlaceContext(ctx);
		if (!pc.canPlace()) return;
		Level level = pc.getLevel();
		BlockPos pos = pc.getClickedPos();
		BlockState state = blocco.getStateForPlacement(pc);
		if (state == null || !state.canSurvive(level, pos)) return;
		if (!level.setBlock(pos, state, 11)) return;
		Player player = pc.getPlayer();
		(blocco == RiccosMod.CROSTATA_ZUCCA ? SoundEvents.WOOL : SoundEvents.GLASS).placeSound().ifPresent(suono ->
			level.playSound(player, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, suono, SoundSource.BLOCKS, 1.0F, 0.8F));
		level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
		pc.getItemInHand().consume(1, player);
		cir.setReturnValue(InteractionResult.SUCCESS);
	}
}

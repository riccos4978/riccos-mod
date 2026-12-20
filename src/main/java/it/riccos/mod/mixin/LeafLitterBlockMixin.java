package it.riccos.mod.mixin;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Occupano il blocco: un altro blocco non li sostituisce, si aggiungono solo pezzi uguali. */
@Mixin(LeafLitterBlock.class)
public abstract class LeafLitterBlockMixin {
	@Inject(method = "canBeReplaced", at = @At("HEAD"), cancellable = true)
	private void riccos$occupato(BlockState s, BlockPlaceContext c, CallbackInfoReturnable<Boolean> cir) {
		if (!c.getItemInHand().is(((LeafLitterBlock) (Object) this).asItem())) cir.setReturnValue(false);
	}
}

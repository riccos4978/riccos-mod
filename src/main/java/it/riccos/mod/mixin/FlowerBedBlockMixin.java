package it.riccos.mod.mixin;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fiori a tappeto (petali, fiori di campo e i nostri): un altro blocco piazzato lì li sostituisce, come l'erba. */
@Mixin(FlowerBedBlock.class)
public abstract class FlowerBedBlockMixin {
	@Inject(method = "canBeReplaced", at = @At("HEAD"), cancellable = true)
	private void riccos$sostituibile(BlockState s, BlockPlaceContext c, CallbackInfoReturnable<Boolean> cir) {
		if (!c.getItemInHand().is(((FlowerBedBlock) (Object) this).asItem())) cir.setReturnValue(true);
	}
}

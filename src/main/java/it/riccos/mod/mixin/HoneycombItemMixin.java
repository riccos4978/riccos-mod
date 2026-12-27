package it.riccos.mod.mixin;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Il favo non incera più niente (né rame né cartelli): adesso lo fa la cera. */
@Mixin(HoneycombItem.class)
public abstract class HoneycombItemMixin {
	@Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
	private void riccos$favoNonIncera(UseOnContext ctx, CallbackInfoReturnable<InteractionResult> cir) {
		if (ctx.getItemInHand().is(Items.HONEYCOMB)) cir.setReturnValue(InteractionResult.PASS);
	}

	@Inject(method = "canApplyToSign", at = @At("HEAD"), cancellable = true)
	private void riccos$favoNoCartelli(net.minecraft.world.level.block.entity.SignText t, ItemStack st, net.minecraft.world.entity.player.Player p,
			CallbackInfoReturnable<Boolean> cir) {
		if (st.is(Items.HONEYCOMB)) cir.setReturnValue(false);
	}
}

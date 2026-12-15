package it.riccos.mod.mixin;

import it.riccos.mod.CorniciColorate;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Una cornice colorata, rotta, ridà la cornice dello stesso colore. */
@Mixin({ItemFrame.class, GlowItemFrame.class})
public abstract class ItemFrameDropMixin {
	@Inject(method = "getFrameItemStack", at = @At("HEAD"), cancellable = true)
	private void riccos$colorata(CallbackInfoReturnable<ItemStack> cir) {
		ItemFrame f = (ItemFrame) (Object) this;
		if (f instanceof it.riccos.mod.CorniceSpettrale) return;
		Integer c = f.getAttached(CorniciColorate.COLORE);
		if (c != null && c >= 1 && c <= 16) cir.setReturnValue(CorniciColorate.oggetto(c, f instanceof GlowItemFrame));
	}
}

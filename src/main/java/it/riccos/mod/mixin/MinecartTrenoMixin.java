package it.riccos.mod.mixin;

import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Il carrello agganciato si regola su quello davanti prima di muoversi. */
@Mixin(AbstractMinecart.class)
public abstract class MinecartTrenoMixin {
	@Inject(method = "tick", at = @At("HEAD"))
	private void riccos$treno(CallbackInfo ci) {
		it.riccos.mod.Treni.tira((AbstractMinecart) (Object) this);
		it.riccos.mod.Binari.binario((AbstractMinecart) (Object) this);
	}
}

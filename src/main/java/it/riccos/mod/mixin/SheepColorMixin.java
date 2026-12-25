package it.riccos.mod.mixin;

import it.riccos.mod.ColoriDati;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Le pecore salvano il colore in 4 bit: solo i 16 colori vanilla. Con i colori nuovi restano come sono. */
@Mixin(Sheep.class)
public class SheepColorMixin {
	@Inject(method = "setColor", at = @At("HEAD"), cancellable = true)
	private void riccos$soloVanilla(DyeColor colore, CallbackInfo ci) {
		if (colore.ordinal() >= ColoriDati.VANILLA) ci.cancel();
	}
}

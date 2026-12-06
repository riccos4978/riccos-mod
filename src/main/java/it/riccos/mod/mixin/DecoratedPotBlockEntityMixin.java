package it.riccos.mod.mixin;

import it.riccos.mod.Vasi;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Un vaso piazzato con facce di soli mattoni torna liscio, così rompendolo si impila con gli altri. */
@Mixin(DecoratedPotBlockEntity.class)
public abstract class DecoratedPotBlockEntityMixin {
	@Shadow
	private PotDecorations decorations;

	@Inject(method = "applyImplicitComponents", at = @At("TAIL"))
	private void riccos$pulisci(DataComponentGetter getter, CallbackInfo ci) {
		decorations = Vasi.pulisci(decorations);
	}
}

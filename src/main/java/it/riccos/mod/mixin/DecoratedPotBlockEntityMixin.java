package it.riccos.mod.mixin;

import it.riccos.mod.Vases;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
import it.riccos.mod.Nature3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Un vaso piazzato con facce di soli mattoni torna liscio, così rompendolo si impila con gli altri. */
@Mixin(DecoratedPotBlockEntity.class)
public abstract class DecoratedPotBlockEntityMixin implements Nature3.FioreVaso {
	@Unique
	private BlockState riccos$fiore;

	@Override
	public BlockState riccos$fiore() {
		return riccos$fiore;
	}

	@Override
	public void riccos$setFiore(BlockState s) {
		riccos$fiore = s;
	}

	@Inject(method = "saveAdditional", at = @At("TAIL"))
	private void riccos$salvaFiore(ValueOutput out, CallbackInfo ci) {
		if (riccos$fiore != null) out.store("riccos_fiore", BlockState.CODEC, riccos$fiore);
	}

	@Inject(method = "loadAdditional", at = @At("TAIL"))
	private void riccos$leggiFiore(ValueInput in, CallbackInfo ci) {
		riccos$fiore = in.read("riccos_fiore", BlockState.CODEC).orElse(null);
	}

	@Shadow
	private PotDecorations decorations;

	@Inject(method = "applyImplicitComponents", at = @At("TAIL"))
	private void riccos$pulisci(DataComponentGetter getter, CallbackInfo ci) {
		decorations = Vases.pulisci(decorations);
	}
}

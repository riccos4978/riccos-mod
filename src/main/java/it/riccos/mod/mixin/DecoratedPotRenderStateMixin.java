package it.riccos.mod.mixin;

import it.riccos.mod.ColoreVaso;
import net.minecraft.client.renderer.blockentity.state.DecoratedPotRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(DecoratedPotRenderState.class)
public class DecoratedPotRenderStateMixin implements ColoreVaso {
	@Unique
	private String riccos$col;

	@Override
	public String riccos$colore() {
		return riccos$col;
	}

	@Override
	public void riccos$setColore(String c) {
		riccos$col = c;
	}
}

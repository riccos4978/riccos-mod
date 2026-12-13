package it.riccos.mod.mixin;

import it.riccos.mod.ColoreVaso;
import it.riccos.mod.FioreRenderState;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.blockentity.state.DecoratedPotRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(DecoratedPotRenderState.class)
public class DecoratedPotRenderStateMixin implements ColoreVaso, FioreRenderState {
	@Unique
	private final BlockModelRenderState riccos$basso = new BlockModelRenderState();
	@Unique
	private final BlockModelRenderState riccos$alto = new BlockModelRenderState();
	@Unique
	private boolean riccos$fiore;

	@Override
	public BlockModelRenderState riccos$basso() {
		return riccos$basso;
	}

	@Override
	public BlockModelRenderState riccos$alto() {
		return riccos$alto;
	}

	@Override
	public boolean riccos$haFiore() {
		return riccos$fiore;
	}

	@Override
	public void riccos$setHaFiore(boolean b) {
		riccos$fiore = b;
	}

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

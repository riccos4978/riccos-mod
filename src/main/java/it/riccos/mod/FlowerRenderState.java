package it.riccos.mod;

import net.minecraft.client.renderer.block.BlockModelRenderState;

/** Il fiore alto dentro al vaso decorato, salvato nello stato di render (solo client). */
public interface FlowerRenderState {
	BlockModelRenderState riccos$basso();

	BlockModelRenderState riccos$alto();

	boolean riccos$haFiore();

	void riccos$setHaFiore(boolean b);
}

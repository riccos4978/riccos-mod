package it.riccos.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;

/** Lato client: colora ogni libro della pila col suo colore. */
public class RiccosModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// fiamma blu-violacea di torce, lanterne e falò allo zolfo
		net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.getInstance().register(Ambra.FIAMMA_ZOLFO, net.minecraft.client.particle.FlameParticle.Provider::new);
		BlockColorRegistry.register((state, level, pos, out) -> {
			int[] c = null;
			if (level != null && pos != null && level.getBlockEntity(pos) instanceof PilaLibriBlockEntity be) c = be.colori();
			for (int i = 0; i < PilaLibriBlock.MAX; i++) {
				int col = c != null && i < c.length ? c[i] : PilaLibri.MARRONE_LIBRO;
				out.add(0xFF000000 | col);
			}
		}, RiccosMod.PILA_LIBRI);
	}
}

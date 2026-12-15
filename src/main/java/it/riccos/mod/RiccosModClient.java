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
		// libreria cesellata: i libri colorati si vedono del loro colore (gli altri restano quelli vanilla)
		BlockColorRegistry.register((state, level, pos, out) -> {
			net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity be = level != null && pos != null
				&& level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity b ? b : null;
			boolean[] col = new boolean[6];
			for (int i = 0; i < 6; i++) {
				net.minecraft.world.item.ItemStack s = be != null ? be.getItem(i) : net.minecraft.world.item.ItemStack.EMPTY;
				boolean colorato = !s.isEmpty() && s.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA) != null
					&& PilaLibri.COLORI.containsKey(s.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA).strings().isEmpty() ? "" : s.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA).strings().get(0));
				// alfa 0: lo strato colorato sparisce e si vede il libro vanilla
				out.add(colorato ? 0xFF000000 | PilaLibri.colore(s) : 0x00FFFFFF);
				col[i] = colorato;
			}
			// dettagli dorati e fessure: senza tinta, visibili solo sui libri colorati
			for (int i = 0; i < 6; i++) out.add(col[i] ? 0xFFFFFFFF : 0x00FFFFFF);
		}, net.minecraft.world.level.block.Blocks.CHISELED_BOOKSHELF);
		// pezzi dei gruppetti: gli steli di wildflowers (e degli altri fiori a tappeto) prendono il colore dell'erba
		BlockColorRegistry.register((state, level, pos, out) -> out.add(0xFF000000 | (level != null && pos != null
			? net.minecraft.client.renderer.BiomeColors.getAverageGrassColor(level, pos)
			: net.minecraft.world.level.GrassColor.getDefaultColor())), Gruppetti.SPICCHIO);
	}
}

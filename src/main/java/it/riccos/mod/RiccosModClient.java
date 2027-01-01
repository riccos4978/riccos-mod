package it.riccos.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;

/** Lato client: colora ogni libro della pila col suo colore. */
public class RiccosModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		SmallPileModel.register();
		// tinte dei colori nuovi (stendardi, scritte, collari...): a gioco avviato, quando le classi di rendering ci sono tutte
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(mc -> ColoriEstesi.collegaClient());
		// riquadro della cazzuola quando ci passi sopra col mouse
		net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback.EVENT.register(c -> c instanceof Trowel.Contenuto t ? new TrowelTooltip(t) : c instanceof BuildersBag.Contenuto b ? new BagTooltip(b) : c instanceof ToolBelt.Contenuto t2 ? new BeltTooltip(t2) : null);
		// tasto per ordinare bauli, barili e shulker
		net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((mc, schermo, w, h) -> {
			if (!(schermo instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> cs) || !ChestSorting.ordinabile(cs.getMenu())) return;
			var a = (it.riccos.mod.mixin.ContainerScreenAccessor) cs;
			net.fabricmc.fabric.api.client.screen.v1.Screens.getWidgets(schermo).add(net.minecraft.client.gui.components.Button
				.builder(net.minecraft.network.chat.Component.literal("A-Z"), b -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new ChestSorting.Richiesta()))
				.bounds(a.riccos$sinistra() + a.riccos$larghezza() - 30, a.riccos$alto() + 3, 24, 12)
				.tooltip(net.minecraft.client.gui.components.Tooltip.create(net.minecraft.network.chat.Component.literal("Sort A-Z")))
				.build());
		});
		// foglie del baobab: grigie nella texture, prendono il verde delle foglie del bioma come le querce
		BlockColorRegistry.register((state, level, pos, out) -> out.add(0xFF000000 | (level != null && pos != null
			? net.minecraft.client.renderer.BiomeColors.getAverageFoliageColor(level, pos) : net.minecraft.world.level.FoliageColor.FOLIAGE_DEFAULT)),
			net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(Names.id("baobab_leaves")));
		// fiamma blu-violacea di torce, lanterne e falò allo zolfo
		net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.getInstance().register(Amber.FIAMMA_ZOLFO, net.minecraft.client.particle.FlameParticle.Provider::new);
		BlockColorRegistry.register((state, level, pos, out) -> {
			int[] c = null;
			if (level != null && pos != null && level.getBlockEntity(pos) instanceof BookPileBlockEntity be) c = be.colori();
			for (int i = 0; i < BookPileBlock.MAX; i++) {
				int col = c != null && i < c.length ? c[i] : BookPiles.MARRONE_LIBRO;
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
					&& BookPiles.COLORI.containsKey(s.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA).strings().isEmpty() ? "" : s.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA).strings().get(0));
				// alfa 0: lo strato colorato sparisce e si vede il libro vanilla
				out.add(colorato ? 0xFF000000 | BookPiles.colore(s) : 0x00FFFFFF);
				col[i] = colorato;
			}
			// dettagli dorati e fessure: senza tinta, visibili solo sui libri colorati
			for (int i = 0; i < 6; i++) out.add(col[i] ? 0xFFFFFFFF : 0x00FFFFFF);
		}, java.util.stream.Stream.concat(java.util.stream.Stream.of(net.minecraft.world.level.block.Blocks.CHISELED_BOOKSHELF), Librerie.TUTTE.stream()).toArray(net.minecraft.world.level.block.Block[]::new));
		// pezzi dei gruppetti: gli steli di wildflowers (e degli altri fiori a tappeto) prendono il colore dell'erba
		// calderoni: acqua del colore mescolato o della pozione
		BlockColorRegistry.register((state, level, pos, out) -> {
			out.add(0xFF000000 | Cauldrons.espandi(state.getValue(Cauldrons.TINTA)));
		}, Cauldrons.COLORATO, Cauldrons.POZIONE);
		// neve con dentro erba, felce o cespuglio: la pianta (tinta 0) prende il colore dell'erba
		BlockColorRegistry.register((state, level, pos, out) -> {
			int k = state.getValue(Nature3.Neve.PIANTA);
			out.add(k >= 1 && k <= 3 ? 0xFF000000 | (level != null && pos != null
				? net.minecraft.client.renderer.BiomeColors.getAverageGrassColor(level, pos)
				: net.minecraft.world.level.GrassColor.getDefaultColor()) : 0xFFFFFFFF);
		}, Nature3.NEVE);
		BlockColorRegistry.register((state, level, pos, out) -> {
			int k = state.getValue(Nature3.NevePianta.PIANTA);
			out.add(k <= 3 ? 0xFF000000 | (level != null && pos != null
				? net.minecraft.client.renderer.BiomeColors.getAverageGrassColor(level, pos)
				: net.minecraft.world.level.GrassColor.getDefaultColor()) : 0xFFFFFFFF);
		}, Nature3.NEVE_PIANTA);
		// pezzi del gruppetto: come i blocchi veri, solo gli steli di petali e fiori di campo (tinta 1) prendono il colore dell'erba
		BlockColorRegistry.register((state, level, pos, out) -> {
			int tipo = state.getValue(SmallPiles.TIPO);
			int erba = 0xFF000000 | (level != null && pos != null
				? net.minecraft.client.renderer.BiomeColors.getAverageGrassColor(level, pos)
				: net.minecraft.world.level.GrassColor.getDefaultColor());
			out.add(0xFFFFFFFF);
			out.add(tipo <= 1 ? erba : 0xFFFFFFFF);
		}, SmallPiles.SPICCHIO);
	}
}

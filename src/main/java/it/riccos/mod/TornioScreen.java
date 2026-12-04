package it.riccos.mod;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** Schermata del tornio: vaso e colore a sinistra, 4 facce a croce, risultato a destra. */
public class TornioScreen extends AbstractContainerScreen<TornioMenu> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("riccos", "textures/gui/container/tornio.png");

	public TornioScreen(TornioMenu menu, Inventory inv, Component title) {
		super(menu, inv, title);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g) {
		super.extractBackground(g);
		g.blit(GuiPipeline.TEXTURED, TEXTURE, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
	}
}

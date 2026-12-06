package it.riccos.mod;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** Schermate di pentola (grafica di Farmer's Delight, MIT) e tagliere (griglia 3x3). */
public final class CucinaScreens {
	private CucinaScreens() {
	}

	public static class Pentola extends AbstractContainerScreen<Cucina.PentolaMenu> {
		private static final Identifier TEX = Identifier.fromNamespaceAndPath("riccos", "textures/gui/container/pentola.png");

		public Pentola(Cucina.PentolaMenu m, Inventory inv, Component t) {
			super(m, inv, t);
		}

		@Override
		public void extractBackground(GuiGraphicsExtractor g) {
			super.extractBackground(g);
			g.blit(GuiPipeline.TEXTURED, TEX, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
			if (menu.caldo()) g.blit(GuiPipeline.TEXTURED, TEX, leftPos + 47, topPos + 55, 176.0F, 0.0F, 17, 15, 256, 256);
			int f = menu.freccia();
			if (f > 0) g.blit(GuiPipeline.TEXTURED, TEX, leftPos + 89, topPos + 25, 176.0F, 15.0F, f + 1, 17, 256, 256);
		}
	}

	public static class Tagliere extends AbstractContainerScreen<Cucina.TagliereMenu> {
		private static final Identifier TEX = Identifier.fromNamespaceAndPath("riccos", "textures/gui/container/tagliere.png");

		public Tagliere(Cucina.TagliereMenu m, Inventory inv, Component t) {
			super(m, inv, t);
		}

		@Override
		public void extractBackground(GuiGraphicsExtractor g) {
			super.extractBackground(g);
			g.blit(GuiPipeline.TEXTURED, TEX, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
		}
	}
}

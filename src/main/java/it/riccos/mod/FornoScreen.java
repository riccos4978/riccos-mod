package it.riccos.mod;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/** Schermata del forno da vasaio (sfondo preso dalla Kiln di Nekoma). */
public class FornoScreen extends AbstractContainerScreen<FornoMenu> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("riccos", "textures/gui/container/forno_vasaio.png");
	private static final Identifier FIAMMA = Identifier.withDefaultNamespace("container/blast_furnace/lit_progress");
	private static final Identifier FRECCIA = Identifier.withDefaultNamespace("container/blast_furnace/burn_progress");

	public FornoScreen(FornoMenu menu, Inventory inv, Component title) {
		super(menu, inv, title);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g) {
		super.extractBackground(g);
		int x = leftPos, y = topPos;
		g.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
		if (menu.isLit()) {
			int h = Mth.ceil(menu.getLitProgress() * 13.0F) + 1;
			g.blitSprite(GuiPipeline.TEXTURED, FIAMMA, 14, 14, 0, 14 - h, x + 56, y + 36 + 14 - h, 14, h);
		}
		int w = Mth.ceil(menu.getBurnProgress() * 24.0F);
		g.blitSprite(GuiPipeline.TEXTURED, FRECCIA, 24, 16, 0, 0, x + 79, y + 34, w, 16);
	}
}

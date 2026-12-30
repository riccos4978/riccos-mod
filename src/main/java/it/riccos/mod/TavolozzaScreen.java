package it.riccos.mod;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Schermata della tavolozza: 26 caselle per le tinture, ognuna con sopra il suo colore.
 * Cliccando la striscia di colore il pennello nell'altra mano prende quel colore.
 */
public class TavolozzaScreen extends AbstractContainerScreen<Tavolozza.Menu> {
	static final int FONDO = 0xFFC6C6C6, CHIARO = 0xFFFFFFFF, SCURO = 0xFF555555, CASELLA = 0xFF8B8B8B;

	public TavolozzaScreen(Tavolozza.Menu m, Inventory inv, Component t) {
		super(m, inv, t, 250, 166);
		inventoryLabelX = 44;
		inventoryLabelY = 72;
	}

	/** dove sta la striscia di colore della casella i */
	int sx(int i) {
		return leftPos + 8 + (i % 13) * 18;
	}

	int sy(int i) {
		return topPos + 18 + (i / 13) * 28;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g) {
		super.extractBackground(g);
		int x = leftPos, y = topPos;
		// pannello in stile vanilla: fondo grigio, bordo chiaro in alto a sinistra e scuro in basso a destra
		g.fill(x, y, x + imageWidth, y + imageHeight, FONDO);
		g.fill(x, y, x + imageWidth - 1, y + 1, CHIARO);
		g.fill(x, y, x + 1, y + imageHeight - 1, CHIARO);
		g.fill(x + 1, y + imageHeight - 1, x + imageWidth, y + imageHeight, SCURO);
		g.fill(x + imageWidth - 1, y + 1, x + imageWidth, y + imageHeight, SCURO);
		for (int i = 0; i < Tavolozza.COLORI.length; i++) {
			int cx = sx(i), cy = sy(i);
			g.fill(cx, cy, cx + 16, cy + 6, 0xFF000000 | Tavolozza.rgb(Tavolozza.COLORI[i]));
			if (menu.scelto() == i) g.outline(cx - 1, cy - 1, 18, 26, 0xFFFFFFFF);
			// la casella della tintura
			int px = cx - 1, py = cy + 7;
			g.fill(px, py, px + 18, py + 18, CASELLA);
			g.fill(px, py, px + 17, py + 1, SCURO);
			g.fill(px, py, px + 1, py + 17, SCURO);
			g.fill(px + 1, py + 17, px + 18, py + 18, CHIARO);
			g.fill(px + 17, py + 1, px + 18, py + 18, CHIARO);
		}
		// caselle dell'inventario del giocatore
		for (int r = 0; r < 4; r++)
			for (int k = 0; k < 9; k++) {
				int px = x + 43 + k * 18, py = y + (r < 3 ? 83 + r * 18 : 141);
				g.fill(px, py, px + 18, py + 18, CASELLA);
				g.fill(px, py, px + 17, py + 1, SCURO);
				g.fill(px, py, px + 1, py + 17, SCURO);
				g.fill(px + 1, py + 17, px + 18, py + 18, CHIARO);
				g.fill(px + 17, py + 1, px + 18, py + 18, CHIARO);
			}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean doppio) {
		for (int i = 0; i < Tavolozza.COLORI.length; i++) {
			int cx = sx(i), cy = sy(i);
			if (e.x() >= cx && e.x() < cx + 16 && e.y() >= cy && e.y() < cy + 6) {
				minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i);
				return true;
			}
		}
		return super.mouseClicked(e, doppio);
	}
}

package it.riccos.mod;

import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Riquadro della borsa da cantiere, coi pezzi del bundle: 18 posti in 2 righe da 9, e se la raccolta è accesa. */
public class BagTooltip implements ClientTooltipComponent {
	static final Identifier POSTO = Identifier.withDefaultNamespace("container/bundle/slot_background");
	static final int LATO = 18, COLONNE = 9;
	final List<ItemStack> posti;
	final boolean raccolta;

	public BagTooltip(BuildersBag.Contenuto c) {
		this.posti = c.posti();
		this.raccolta = c.raccolta();
	}

	int righe() {
		return (BuildersBag.POSTI + COLONNE - 1) / COLONNE;
	}

	Component riga() {
		return Component.translatable(raccolta ? "item.riccos.builders_bag.pickup_on" : "item.riccos.builders_bag.pickup_off");
	}

	@Override
	public int getHeight(Font f) {
		return righe() * LATO + 4 + f.lineHeight + 1;
	}

	@Override
	public int getWidth(Font f) {
		return Math.max(COLONNE * LATO, f.width(riga()));
	}

	@Override
	public void extractImage(Font f, int x, int y, int w, int h, GuiGraphicsExtractor g) {
		for (int i = 0; i < BuildersBag.POSTI; i++) {
			int px = x + (i % COLONNE) * LATO, py = y + (i / COLONNE) * LATO;
			g.blitSprite(GuiPipeline.TEXTURED, POSTO, px, py, LATO, LATO);
			if (i >= posti.size() || posti.get(i).isEmpty()) continue;
			ItemStack s = posti.get(i);
			g.item(s, px + 1, py + 1);
			g.itemDecorations(f, s, px + 1, py + 1);
		}
		g.text(f, riga(), x, y + righe() * LATO + 4, raccolta ? 0xFF78C8FF : 0xFFAAAAAA, true);
	}
}

package it.riccos.mod;

import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Riquadro della cintura degli attrezzi: i 5 posti in fila. */
public class BeltTooltip implements ClientTooltipComponent {
	static final int LATO = 18;
	final List<ItemStack> posti;

	public BeltTooltip(ToolBelt.Contenuto c) {
		this.posti = c.posti();
	}

	Component riga() {
		return Component.translatable("item.riccos.tool_belt.how");
	}

	@Override
	public int getHeight(Font f) {
		return LATO + 4 + f.lineHeight + 1;
	}

	@Override
	public int getWidth(Font f) {
		return Math.max(ToolBelt.POSTI * LATO, f.width(riga()));
	}

	@Override
	public void extractImage(Font f, int x, int y, int w, int h, GuiGraphicsExtractor g) {
		for (int i = 0; i < ToolBelt.POSTI; i++) {
			int px = x + i * LATO;
			g.blitSprite(GuiPipeline.TEXTURED, BagTooltip.POSTO, px, y, LATO, LATO);
			if (i < posti.size() && !posti.get(i).isEmpty()) {
				g.item(posti.get(i), px + 1, y + 1);
				g.itemDecorations(f, posti.get(i), px + 1, y + 1);
			}
		}
		g.text(f, riga(), x, y + LATO + 4, 0xFFAAAAAA, true);
	}
}

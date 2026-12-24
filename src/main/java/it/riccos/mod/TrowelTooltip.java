package it.riccos.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Riquadro della cazzuola, fatto coi pezzi del bundle: 9 posti con i campioni, e su ognuno quanti blocchi
 * di quel tipo hai nell'inventario. I campioni finiti si scuriscono.
 */
public class TrowelTooltip implements ClientTooltipComponent {
	static final Identifier POSTO = Identifier.withDefaultNamespace("container/bundle/slot_background");
	static final int LATO = 24, RIGHE = 3;
	final List<ItemStack> campioni;

	public TrowelTooltip(Trowel.Contenuto c) {
		this.campioni = c.campioni();
	}

	@Override
	public int getHeight(Font f) {
		return RIGHE * LATO + 4 + 2 * (f.lineHeight + 1);
	}

	@Override
	public int getWidth(Font f) {
		return Math.max(3 * LATO, Math.max(f.width(riga1()), f.width(riga2())));
	}

	int pronti() {
		var p = Minecraft.getInstance().player;
		if (p == null) return campioni.size();
		int n = 0;
		for (ItemStack s : campioni) if (p.hasInfiniteMaterials() || Trowel.quanti(p.getInventory(), s) > 0) n++;
		return n;
	}

	Component riga1() {
		if (campioni.isEmpty()) return Component.translatable("item.riccos.trowel.empty");
		return Component.translatable("item.riccos.trowel.ready", pronti(), campioni.size());
	}

	Component riga2() {
		return Component.translatable(campioni.isEmpty() ? "item.riccos.trowel.how" : "item.riccos.trowel.odds");
	}

	@Override
	public void extractImage(Font f, int x, int y, int w, int h, GuiGraphicsExtractor g) {
		var p = Minecraft.getInstance().player;
		for (int i = 0; i < Trowel.POSTI; i++) {
			int px = x + (i % 3) * LATO, py = y + (i / 3) * LATO;
			g.blitSprite(GuiPipeline.TEXTURED, POSTO, px, py, LATO, LATO);
			if (i >= campioni.size()) continue;
			ItemStack s = campioni.get(i);
			g.item(s, px + 4, py + 4);
			int n = p == null ? 0 : Trowel.quanti(p.getInventory(), s);
			if (p != null && !p.hasInfiniteMaterials() && n == 0) g.fill(px + 4, py + 4, px + 20, py + 20, 0xB0101010);
			else if (p != null && !p.hasInfiniteMaterials()) g.itemDecorations(f, s, px + 4, py + 4, String.valueOf(n));
		}
		int ty = y + RIGHE * LATO + 4;
		g.text(f, riga1(), x, ty, 0xFFAAAAAA, true);
		g.text(f, riga2(), x, ty + f.lineHeight + 1, 0xFF78C8FF, true);
	}
}

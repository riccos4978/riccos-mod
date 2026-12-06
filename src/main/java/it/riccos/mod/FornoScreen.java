package it.riccos.mod;

import java.util.List;

import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;

/** Schermata del forno da vasaio, col ricettario (tutto / blocchi / varie). */
public class FornoScreen extends AbstractFurnaceScreen<FornoMenu> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("riccos", "textures/gui/container/forno_vasaio.png");
	private static final Identifier FIAMMA = Identifier.withDefaultNamespace("container/blast_furnace/lit_progress");
	private static final Identifier FRECCIA = Identifier.withDefaultNamespace("container/blast_furnace/burn_progress");
	private static final Component SOLO_CUOCIBILI = Component.translatable("gui.riccos.recipebook.cottura");
	private static final List<RecipeBookComponent.TabInfo> SCHEDE = List.of(
		new RecipeBookComponent.TabInfo(Items.COMPASS, RiccosMod.COTTURA_TUTTO),
		new RecipeBookComponent.TabInfo(Items.SAND, RiccosMod.COTTURA_BLOCCHI),
		new RecipeBookComponent.TabInfo(Items.CLAY_BALL, RiccosMod.COTTURA_VARIE));

	public FornoScreen(FornoMenu menu, Inventory inv, Component title) {
		super(menu, inv, title, SOLO_CUOCIBILI, TEXTURE, FIAMMA, FRECCIA, SCHEDE);
	}
}

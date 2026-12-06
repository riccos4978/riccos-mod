package it.riccos.mod;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeBookType;

/** Menu del forno da vasaio: quello della fornace vanilla (col ricettario), con le ricette di cottura. */
public class FornoMenu extends AbstractFurnaceMenu {
	public FornoMenu(int id, Inventory inv) {
		super(RiccosMod.FORNO_MENU, RiccosMod.COTTURA_INPUT, RecipeBookType.FURNACE, id, inv);
	}

	public FornoMenu(int id, Inventory inv, Container container, ContainerData data) {
		super(RiccosMod.FORNO_MENU, RiccosMod.COTTURA_INPUT, RecipeBookType.FURNACE, id, inv, container, data);
	}
}

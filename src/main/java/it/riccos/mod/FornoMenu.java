package it.riccos.mod;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Schermata del forno: ingrediente, carburante, risultato (niente ricettario per ora). */
public class FornoMenu extends AbstractContainerMenu {
	private final Container container;
	private final ContainerData data;

	public FornoMenu(int id, Inventory inv) {
		this(id, inv, new SimpleContainer(3), new SimpleContainerData(4));
	}

	public FornoMenu(int id, Inventory inv, Container container, ContainerData data) {
		super(RiccosMod.FORNO_MENU, id);
		checkContainerSize(container, 3);
		this.container = container;
		this.data = data;
		addSlot(new Slot(container, 0, 56, 17, Slot.Section.INPUT));
		addSlot(new Slot(container, 1, 56, 53, Slot.Section.FUEL) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return isFuel(stack) || stack.is(Items.BUCKET);
			}
		});
		addSlot(new FurnaceResultSlot(inv.player, container, 2, 116, 35));
		addStandardInventorySlots(inv, 8, 84);
		addDataSlots(data);
	}

	static boolean isFuel(ItemStack stack) {
		return stack.has(DataComponents.COOKING_FUEL);
	}

	@Override
	public boolean stillValid(Player player) {
		return container.stillValid(player);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack out = ItemStack.EMPTY;
		Slot slot = slots.get(index);
		if (slot != null && slot.hasItem()) {
			ItemStack stack = slot.getItem();
			out = stack.copy();
			if (index == 2) {
				if (!moveItemStackTo(stack, 3, 39, true)) return ItemStack.EMPTY;
				slot.onQuickCraft(stack, out);
			} else if (index == 0 || index == 1) {
				if (!moveItemStackTo(stack, 3, 39, false)) return ItemStack.EMPTY;
			} else if (isFuel(stack)) {
				if (!moveItemStackTo(stack, 1, 2, false) && !moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
			} else if (!moveItemStackTo(stack, 0, 1, false)) {
				// non va nel forno: sposta tra inventario e barra
				if (index < 30) {
					if (!moveItemStackTo(stack, 30, 39, false)) return ItemStack.EMPTY;
				} else if (!moveItemStackTo(stack, 3, 30, false)) return ItemStack.EMPTY;
			}
			if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
			else slot.setChanged();
			if (stack.getCount() == out.getCount()) return ItemStack.EMPTY;
			slot.onTake(player, stack);
		}
		return out;
	}

	public boolean isLit() {
		return data.get(0) > 0;
	}

	/** Quanto resta della fiamma, da 0 a 1. */
	public float getLitProgress() {
		int durata = data.get(1);
		if (durata == 0) durata = 200;
		return Math.clamp(data.get(0) / (float) durata, 0.0F, 1.0F);
	}

	/** Avanzamento della cottura, da 0 a 1. */
	public float getBurnProgress() {
		int fatto = data.get(2), totale = data.get(3);
		return totale != 0 && fatto != 0 ? Math.clamp(fatto / (float) totale, 0.0F, 1.0F) : 0.0F;
	}
}

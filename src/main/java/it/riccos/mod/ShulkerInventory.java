package it.riccos.mod;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;

/**
 * Scatole di shulker apribili dall'inventario: tasto destro a mano vuota sulla shulker nell'inventario la apre,
 * senza piazzarla. Il contenuto si salva nella shulker a ogni modifica; mentre è aperta non si può spostare.
 */
public final class ShulkerInventory {
	private ShulkerInventory() {
	}

	public static boolean eShulker(ItemStack s) {
		return s.getItem() instanceof BlockItem bi && bi.getBlock() instanceof ShulkerBoxBlock && s.getCount() == 1;
	}

	/** Da chiamare al tasto destro sulla shulker in uno slot dell'inventario del giocatore. */
	public static void apri(Player p, Slot slot) {
		if (p.level().isClientSide()) return;
		ItemStack shulker = slot.getItem();
		int indice = slot.getContainerSlot();
		p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new Menu(id, inv, shulker, indice), shulker.getHoverName()));
		p.playSound(SoundEvents.SHULKER_BOX_OPEN, 0.5F, 1.0F);
	}

	static class Contenitore extends SimpleContainer {
		final ItemStack shulker;
		boolean caricando;

		Contenitore(ItemStack shulker) {
			super(27);
			this.shulker = shulker;
			caricando = true;
			NonNullList<ItemStack> l = NonNullList.withSize(27, ItemStack.EMPTY);
			shulker.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(l);
			for (int i = 0; i < 27; i++) setItem(i, l.get(i));
			caricando = false;
		}

		@Override
		public void setChanged() {
			super.setChanged();
			if (!caricando) shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItems()));
		}
	}

	static class Menu extends ShulkerBoxMenu {
		final ItemStack shulker;
		final int indice;

		Menu(int id, Inventory inv, ItemStack shulker, int indice) {
			super(id, inv, new Contenitore(shulker));
			this.shulker = shulker;
			this.indice = indice;
			for (int i = 0; i < slots.size(); i++) {
				Slot v = slots.get(i);
				if (v.container != inv || v.getContainerSlot() != indice) continue;
				Slot n = new Slot(inv, v.getContainerSlot(), v.x, v.y, v.getSection()) {
					@Override
					public boolean mayPickup(Player p) {
						return false;
					}

					@Override
					public boolean mayPlace(ItemStack s) {
						return false;
					}
				};
				n.index = v.index;
				slots.set(i, n);
			}
		}

		@Override
		public void clicked(int slot, int tasto, ContainerInput tipo, Player p) {
			if (tipo == ContainerInput.SWAP && tasto == indice) return;
			super.clicked(slot, tasto, tipo, p);
		}

		@Override
		public boolean stillValid(Player p) {
			return p.getInventory().getItem(indice) == shulker;
		}

		@Override
		public void removed(Player p) {
			super.removed(p);
			p.playSound(SoundEvents.SHULKER_BOX_CLOSE, 0.5F, 1.0F);
		}
	}
}

package it.riccos.mod;

import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/**
 * Tavolozza: tiene le tinture di tutti i 26 colori. Shift + tasto destro apre il menu; cliccando un colore,
 * il pennello nell'altra mano diventa il pennello di quel colore (costa una tintura). Quando un pennello colorato
 * sta per finire, se nell'inventario c'è una tavolozza con quella tintura, ne prende una e si ricarica.
 */
public final class Tavolozza {
	private Tavolozza() {
	}

	public static final String[] COLORI = Colori.SCHEDA;
	public static MenuType<Menu> MENU;
	public static Item TAVOLOZZA;

	public static void register() {
		Identifier i = Names.id("palette");
		TAVOLOZZA = Registry.register(BuiltInRegistries.ITEM, i, new Oggetto(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).stacksTo(1)
			.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)));
		MENU = Registry.register(BuiltInRegistries.MENU, Names.id("palette"), new MenuType<>(Menu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES)
			.register(out -> out.accept(TAVOLOZZA));
	}

	static Item tintura(String c) {
		return BuiltInRegistries.ITEM.getValue(Colori.vanilla(c) ? Identifier.withDefaultNamespace(c + "_dye") : Names.id(c + "_dye"));
	}

	static Item pennello(String c) {
		return BuiltInRegistries.ITEM.getValue(Names.id("pennello_" + c));
	}

	/** i colori delle tinture vanilla, nello stesso ordine di Colori.VANILLA */
	static final int[] RGB_VANILLA = {0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
		0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21};

	public static int rgb(String c) {
		for (int i = 0; i < Colori.VANILLA.length; i++) if (Colori.VANILLA[i].equals(c)) return RGB_VANILLA[i];
		for (int i = 0; i < ColoriDati.NOMI.length; i++) if (ColoriDati.NOMI[i].equals(c)) return ColoriDati.RGB[i];
		return 0xFFFFFF;
	}

	static NonNullList<ItemStack> leggi(ItemStack tav) {
		NonNullList<ItemStack> l = NonNullList.withSize(COLORI.length, ItemStack.EMPTY);
		tav.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(l);
		return l;
	}

	static void scrivi(ItemStack tav, java.util.List<ItemStack> l) {
		tav.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(l));
	}

	public static class Oggetto extends Item {
		public Oggetto(Properties p) {
			super(p);
		}

		@Override
		public InteractionResult use(Level l, Player p, InteractionHand h) {
			if (!p.isShiftKeyDown()) return InteractionResult.PASS;
			if (!l.isClientSide()) {
				ItemStack tav = p.getItemInHand(h);
				p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new Menu(id, inv, tav, h), Component.translatable("item.riccos.palette")));
			}
			return InteractionResult.SUCCESS;
		}
	}

	/**
	 * Chiamato al posto di hurtAndBreak quando un pennello colorato dipinge: se sta per finire e c'è una tavolozza
	 * con la tintura del suo colore, consuma la tintura e lo ricarica.
	 */
	public static void usa(Player p, ItemStack pennello, InteractionHand h, String colore) {
		if (p.isCreative()) return;
		if (pennello.isDamageableItem() && pennello.getDamageValue() + 1 >= pennello.getMaxDamage() && ricarica(p, colore)) {
			pennello.setDamageValue(0);
			p.level().playSound(null, p.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.5F, 1.4F);
			return;
		}
		pennello.hurtAndBreak(1, p, h == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
	}

	static boolean ricarica(Player p, String colore) {
		int k = java.util.Arrays.asList(COLORI).indexOf(colore);
		if (k < 0) return false;
		Inventory inv = p.getInventory();
		for (int s = 0; s < inv.getContainerSize(); s++) {
			ItemStack t = inv.getItem(s);
			if (!t.is(TAVOLOZZA)) continue;
			NonNullList<ItemStack> l = leggi(t);
			if (l.get(k).isEmpty()) continue;
			l.get(k).shrink(1);
			scrivi(t, l);
			return true;
		}
		return false;
	}

	public static class Menu extends AbstractContainerMenu {
		final SimpleContainer c;
		final ItemStack tav;
		final InteractionHand mano;
		final int slotTav;
		/** il colore del pennello nell'altra mano, per evidenziarlo nel menu (-1 = nessuno) */
		final DataSlot scelto = DataSlot.standalone();

		public Menu(int id, Inventory inv) {
			this(id, inv, ItemStack.EMPTY, InteractionHand.MAIN_HAND);
		}

		public Menu(int id, Inventory inv, ItemStack tav, InteractionHand mano) {
			super(MENU, id);
			this.tav = tav;
			this.mano = mano;
			this.slotTav = mano == InteractionHand.MAIN_HAND ? inv.getSelectedSlot() : -1;
			c = new SimpleContainer(COLORI.length) {
				@Override
				public void setChanged() {
					super.setChanged();
					if (!Menu.this.tav.isEmpty()) scrivi(Menu.this.tav, getItems());
				}
			};
			if (!tav.isEmpty()) {
				NonNullList<ItemStack> l = leggi(tav);
				for (int i = 0; i < l.size(); i++) c.setItem(i, l.get(i));
			}
			for (int i = 0; i < COLORI.length; i++) {
				final Item t = tintura(COLORI[i]);
				int r = i / 13, k = i % 13;
				addSlot(new Slot(c, i, 8 + k * 18, 26 + r * 28, Slot.Section.CONTAINER) {
					@Override
					public boolean mayPlace(ItemStack s) {
						return s.is(t);
					}
				});
			}
			addStandardInventorySlots(inv, 44, 84);
			addDataSlot(scelto);
			Player p = inv.player;
			String col = Mud.colorePennello(p.getItemInHand(altra()).getItem());
			scelto.set(col == null ? -1 : java.util.Arrays.asList(COLORI).indexOf(col));
		}

		InteractionHand altra() {
			return mano == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		}

		public int scelto() {
			return scelto.get();
		}

		/** Cliccato un colore: il pennello nell'altra mano diventa di quel colore, per una tintura. */
		@Override
		public boolean clickMenuButton(Player p, int id) {
			if (id < 0 || id >= COLORI.length) return false;
			ItemStack pen = p.getItemInHand(altra());
			if (!pen.is(Items.BRUSH) && Mud.colorePennello(pen.getItem()) == null) {
				p.sendOverlayMessage(Component.translatable("message.riccos.palette_brush"));
				return false;
			}
			if (scelto.get() == id) return true;
			if (c.getItem(id).isEmpty()) {
				p.sendOverlayMessage(Component.translatable("message.riccos.palette_empty", Component.translatable(tintura(COLORI[id]).getDescriptionId())));
				return false;
			}
			if (!p.isCreative()) c.removeItem(id, 1);
			// il pennello cambia colore ma tiene la sua usura: cambiare colore non lo ricarica
			ItemStack nuovo = new ItemStack(pennello(COLORI[id]));
			if (pen.isDamageableItem() && nuovo.isDamageableItem())
				nuovo.setDamageValue(Math.min(pen.getDamageValue(), nuovo.getMaxDamage() - 1));
			p.setItemInHand(altra(), nuovo);
			scelto.set(id);
			p.level().playSound(null, p.blockPosition(), SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 0.8F, 1.2F);
			return true;
		}

		@Override
		public void clicked(int slot, int bottone, ContainerInput tipo, Player p) {
			// la tavolozza aperta non si può spostare mentre il menu è aperto
			if (slotTav >= 0) {
				int indice = slots.size() - 9 + slotTav;
				if (slot == indice || tipo == ContainerInput.SWAP && bottone == slotTav) return;
			}
			if (tipo == ContainerInput.SWAP && bottone == 40 && mano == InteractionHand.OFF_HAND) return;
			super.clicked(slot, bottone, tipo, p);
		}

		@Override
		public boolean stillValid(Player p) {
			return tav.isEmpty() || p.getItemInHand(mano) == tav;
		}

		@Override
		public ItemStack quickMoveStack(Player p, int i) {
			Slot s = slots.get(i);
			if (!s.hasItem()) return ItemStack.EMPTY;
			ItemStack st = s.getItem(), copia = st.copy();
			int n = COLORI.length;
			if (i < n) {
				if (!moveItemStackTo(st, n, slots.size(), true)) return ItemStack.EMPTY;
			} else {
				boolean mosso = false;
				for (int k = 0; k < n; k++)
					if (slots.get(k).mayPlace(st) && moveItemStackTo(st, k, k + 1, false)) {
						mosso = true;
						break;
					}
				if (!mosso) return ItemStack.EMPTY;
			}
			if (st.isEmpty()) s.setByPlayer(ItemStack.EMPTY);
			else s.setChanged();
			return copia;
		}
	}
}

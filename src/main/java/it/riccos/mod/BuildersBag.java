package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ShulkerBoxBlock;

/**
 * Borsa da cantiere: 18 posti da una pila ciascuno, solo blocchi (niente scatole di shulker né altre borse).
 * Tasto destro in aria apre la griglia; nell'inventario ci butti sopra i blocchi come in un bundle.
 * Da sola: ricarica la pila in mano quando finisce, dà i blocchi al pick block e alla cazzuola,
 * e se la raccolta è accesa (shift + tasto destro) ci finiscono i blocchi raccolti che ha già dentro.
 * Le tre texture (normale, piena, aperta) si scelgono con i flag di custom_model_data: 0 = piena, 1 = aperta.
 */
public class BuildersBag extends Item {
	public static final int POSTI = 18;

	public BuildersBag(Properties p) {
		super(p.stacksTo(1).component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
			.component(DataComponents.TOOLTIP_DISPLAY, net.minecraft.world.item.component.TooltipDisplay.DEFAULT.withHidden(DataComponents.CONTAINER, true)));
	}

	// ---------- contenuto ----------

	/** I 18 posti della borsa, vuoti compresi, nell'ordine della griglia. */
	public static NonNullList<ItemStack> posti(ItemStack borsa) {
		NonNullList<ItemStack> l = NonNullList.withSize(POSTI, ItemStack.EMPTY);
		borsa.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(l);
		return l;
	}

	public static void salva(ItemStack borsa, List<ItemStack> l) {
		borsa.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(l));
		aggiornaAspetto(borsa, aperta(borsa));
	}

	/** Si può mettere nella borsa: blocchi sì, scatole di shulker e borse no. */
	public static boolean ammesso(ItemStack s) {
		return !s.isEmpty() && s.getItem() instanceof BlockItem bi && !(bi.getBlock() instanceof ShulkerBoxBlock) && !(s.getItem() instanceof BuildersBag);
	}

	static boolean flag(ItemStack borsa, int i) {
		CustomModelData d = borsa.get(DataComponents.CUSTOM_MODEL_DATA);
		return d != null && d.flags().size() > i && d.flags().get(i);
	}

	public static boolean aperta(ItemStack borsa) {
		return flag(borsa, 1);
	}

	public static boolean raccolta(ItemStack borsa) {
		return flag(borsa, 2);
	}

	static void flags(ItemStack borsa, boolean piena, boolean aperta, boolean raccolta) {
		borsa.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(piena, aperta, raccolta), List.of(), List.of()));
	}

	static boolean piena(ItemStack borsa) {
		for (ItemStack s : posti(borsa)) if (s.isEmpty() || s.getCount() < s.getMaxStackSize()) return false;
		return true;
	}

	static void aggiornaAspetto(ItemStack borsa, boolean aperta) {
		flags(borsa, piena(borsa), aperta, raccolta(borsa));
	}

	/** Mette quanto può della pila nella borsa: prima sulle pile uguali, poi nei posti vuoti. Toglie dalla pila quello che entra. */
	public static int metti(ItemStack borsa, ItemStack pila, boolean ancheVuoti) {
		if (!ammesso(pila)) return 0;
		NonNullList<ItemStack> l = posti(borsa);
		int messi = 0;
		for (int giro = 0; giro < 2 && !pila.isEmpty(); giro++) {
			if (giro == 1 && !ancheVuoti) break;
			for (int i = 0; i < POSTI && !pila.isEmpty(); i++) {
				ItemStack s = l.get(i);
				if (giro == 0 && !s.isEmpty() && ItemStack.isSameItemSameComponents(s, pila)) {
					int n = Math.min(pila.getCount(), s.getMaxStackSize() - s.getCount());
					if (n > 0) {
						s.grow(n);
						pila.shrink(n);
						messi += n;
					}
				} else if (giro == 1 && s.isEmpty()) {
					int n = Math.min(pila.getCount(), pila.getMaxStackSize());
					l.set(i, pila.split(n));
					messi += n;
				}
			}
		}
		if (messi > 0) salva(borsa, l);
		return messi;
	}

	/** Toglie dalla borsa fino a "quanti" pezzi uguali al campione. */
	public static ItemStack togli(ItemStack borsa, ItemStack campione, int quanti) {
		NonNullList<ItemStack> l = posti(borsa);
		ItemStack fuori = ItemStack.EMPTY;
		for (int i = POSTI - 1; i >= 0 && quanti > 0; i--) {
			ItemStack s = l.get(i);
			if (s.isEmpty() || !ItemStack.isSameItemSameComponents(s, campione)) continue;
			int n = Math.min(quanti, s.getCount());
			if (fuori.isEmpty()) fuori = s.copyWithCount(n);
			else fuori.grow(n);
			s.shrink(n);
			quanti -= n;
		}
		if (!fuori.isEmpty()) salva(borsa, l);
		return fuori;
	}

	public static int conta(ItemStack borsa, ItemStack campione) {
		int n = 0;
		for (ItemStack s : posti(borsa)) if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, campione)) n += s.getCount();
		return n;
	}

	/** Le borse che il giocatore ha nell'inventario. */
	public static List<ItemStack> borse(Inventory inv) {
		List<ItemStack> l = new ArrayList<>();
		for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).getItem() instanceof BuildersBag) l.add(inv.getItem(i));
		return l;
	}

	/** Quanti blocchi uguali al campione ci sono in tutte le borse del giocatore. */
	public static int contaNelleBorse(Inventory inv, ItemStack campione) {
		int n = 0;
		for (ItemStack b : borse(inv)) n += conta(b, campione);
		return n;
	}

	/** Prende dalle borse una pila (fino a una pila intera) uguale al campione. */
	public static ItemStack prendiDalleBorse(Inventory inv, ItemStack campione, int quanti) {
		ItemStack fuori = ItemStack.EMPTY;
		for (ItemStack b : borse(inv)) {
			if (quanti <= 0) break;
			ItemStack t = togli(b, campione, quanti);
			if (t.isEmpty()) continue;
			quanti -= t.getCount();
			if (fuori.isEmpty()) fuori = t;
			else fuori.grow(t.getCount());
		}
		return fuori;
	}

	// ---------- uso ----------

	@Override
	public InteractionResult use(Level level, Player p, InteractionHand mano) {
		ItemStack borsa = p.getItemInHand(mano);
		if (p.isSecondaryUseActive()) {
			boolean nuova = !raccolta(borsa);
			if (!level.isClientSide()) {
				flags(borsa, piena(borsa), false, nuova);
				p.sendOverlayMessage(Component.translatable(nuova ? "item.riccos.builders_bag.pickup_on" : "item.riccos.builders_bag.pickup_off"));
			}
			p.playSound(nuova ? SoundEvents.BUNDLE_INSERT : SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 1.0F);
			return InteractionResult.SUCCESS;
		}
		if (!level.isClientSide()) {
			int slotBorsa = mano == InteractionHand.MAIN_HAND ? p.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;
			p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new Menu(id, inv, borsa, slotBorsa), borsa.getHoverName()));
		}
		p.playSound(SoundEvents.BUNDLE_DROP_CONTENTS, 0.6F, 1.1F);
		return InteractionResult.SUCCESS;
	}

	/** Nell'inventario: tasto destro con dei blocchi sulla borsa li mette dentro; a mano vuota tira fuori l'ultima pila. */
	@Override
	public boolean overrideOtherStackedOnMe(ItemStack borsa, ItemStack preso, Slot slot, ClickAction azione, Player p, SlotAccess cursore) {
		if (azione != ClickAction.SECONDARY || !slot.allowModification(p)) return false;
		if (preso.isEmpty()) {
			NonNullList<ItemStack> l = posti(borsa);
			for (int i = POSTI - 1; i >= 0; i--) {
				if (l.get(i).isEmpty()) continue;
				cursore.set(l.get(i));
				l.set(i, ItemStack.EMPTY);
				salva(borsa, l);
				p.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + p.level().getRandom().nextFloat() * 0.4F);
				return true;
			}
			return false;
		}
		if (!ammesso(preso)) return false;
		if (metti(borsa, preso, true) > 0) p.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + p.level().getRandom().nextFloat() * 0.4F);
		else p.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
		return true;
	}

	/** Con la borsa sul cursore: tasto destro su una pila di blocchi la mette dentro. */
	@Override
	public boolean overrideStackedOnOther(ItemStack borsa, Slot slot, ClickAction azione, Player p) {
		if (azione != ClickAction.SECONDARY || !slot.allowModification(p)) return false;
		ItemStack s = slot.getItem();
		if (!ammesso(s)) return false;
		ItemStack copia = s.copy();
		int messi = metti(borsa, copia, true);
		if (messi > 0) {
			slot.set(copia);
			p.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + p.level().getRandom().nextFloat() * 0.4F);
		} else p.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
		return true;
	}

	@Override
	public boolean isBarVisible(ItemStack borsa) {
		for (ItemStack s : posti(borsa)) if (!s.isEmpty()) return true;
		return false;
	}

	@Override
	public int getBarWidth(ItemStack borsa) {
		int pieni = 0;
		for (ItemStack s : posti(borsa)) if (!s.isEmpty()) pieni++;
		return Math.round(13.0F * pieni / POSTI);
	}

	@Override
	public int getBarColor(ItemStack borsa) {
		return piena(borsa) ? 0xFF5555 : 0x7086FF;
	}

	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack st) {
		List<ItemStack> l = new ArrayList<>(posti(st));
		if (l.stream().allMatch(ItemStack::isEmpty)) return Optional.empty();   // vuota: niente riquadro
		return Optional.of(new Contenuto(l, raccolta(st)));
	}

	/** Cosa mostra il riquadro quando passi il mouse sulla borsa. */
	public record Contenuto(List<ItemStack> posti, boolean raccolta) implements TooltipComponent {
	}

	// ---------- griglia ----------

	/** I posti della griglia: a ogni modifica riscrive il contenuto nella borsa. */
	static class Contenitore extends SimpleContainer {
		final ItemStack borsa;
		boolean caricando;

		Contenitore(ItemStack borsa) {
			super(POSTI);
			this.borsa = borsa;
		}

		@Override
		public void setChanged() {
			super.setChanged();
			if (!caricando) salva(borsa, getItems());
		}
	}

	/** Griglia 9x2 della borsa: si salva nella borsa a ogni modifica; la borsa stessa non si può spostare mentre è aperta. */
	static class Menu extends ChestMenu {
		final ItemStack borsa;
		final int slotBorsa;
		final Inventory inv;

		Menu(int id, Inventory inv, ItemStack borsa, int slotBorsa) {
			this(id, inv, borsa, slotBorsa, new Contenitore(borsa));
		}

		private Menu(int id, Inventory inv, ItemStack borsa, int slotBorsa, Contenitore c) {
			super(MenuType.GENERIC_9x2, id, inv, carica(c, borsa), 2);
			this.borsa = borsa;
			this.slotBorsa = slotBorsa;
			this.inv = inv;
			for (int i = 0; i < slots.size(); i++) {
				Slot vecchio = slots.get(i);
				Slot nuovo;
				if (vecchio.container == c) nuovo = new Slot(c, vecchio.getContainerSlot(), vecchio.x, vecchio.y, vecchio.getSection()) {
					@Override
					public boolean mayPlace(ItemStack s) {
						return ammesso(s);
					}
				};
				else if (vecchio.container == inv && vecchio.getContainerSlot() == slotBorsa) nuovo = new Slot(inv, vecchio.getContainerSlot(), vecchio.x, vecchio.y, vecchio.getSection()) {
					@Override
					public boolean mayPickup(Player p) {
						return false;
					}

					@Override
					public boolean mayPlace(ItemStack s) {
						return false;
					}
				};
				else continue;
				nuovo.index = vecchio.index;
				slots.set(i, nuovo);
			}
			aggiornaAspetto(borsa, true);
		}

		static SimpleContainer carica(Contenitore c, ItemStack borsa) {
			NonNullList<ItemStack> l = posti(borsa);
			c.caricando = true;
			for (int i = 0; i < POSTI; i++) c.setItem(i, l.get(i));
			c.caricando = false;
			return c;
		}

		@Override
		public void clicked(int slot, int tasto, ContainerInput tipo, Player p) {
			// niente scambio col tasto numerico con lo slot della borsa
			if (tipo == ContainerInput.SWAP && tasto == slotBorsa) return;
			super.clicked(slot, tasto, tipo, p);
		}

		@Override
		public boolean stillValid(Player p) {
			return p.getInventory().getItem(slotBorsa) == borsa;
		}

		@Override
		public void removed(Player p) {
			super.removed(p);
			aggiornaAspetto(borsa, false);
		}
	}

	// ---------- ricarica della mano ----------

	/** Per ogni giocatore: cosa aveva in mano al tick prima (pila e slot), per accorgersi quando la pila finisce. */
	static final java.util.Map<java.util.UUID, ItemStack> PRIMA = new java.util.HashMap<>();
	static final java.util.Map<java.util.UUID, Integer> SLOT_PRIMA = new java.util.HashMap<>();

	static void ricarica(ServerPlayer p) {
		if (p.hasInfiniteMaterials()) return;
		Inventory inv = p.getInventory();
		int sel = inv.getSelectedSlot();
		ItemStack ora = inv.getItem(sel);
		ItemStack prima = PRIMA.get(p.getUUID());
		Integer slotPrima = SLOT_PRIMA.get(p.getUUID());
		// solo se la pila è finita piazzando (ne restavano 1 o 2), non se l'hai spostata o buttata
		if (ora.isEmpty() && prima != null && slotPrima != null && slotPrima == sel && prima.getItem() instanceof BlockItem && prima.getCount() <= 2
			&& p.containerMenu == p.inventoryMenu) {
			ItemStack dalla = prendiDalleBorse(inv, prima, prima.getMaxStackSize());
			if (!dalla.isEmpty()) {
				inv.setItem(sel, dalla);
				p.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.5F, 1.2F);
				ora = dalla;
			}
		}
		PRIMA.put(p.getUUID(), ora.copy());
		SLOT_PRIMA.put(p.getUUID(), sel);
	}

	public static void register() {
		Flowers.registerItem("builders_bag", new BuildersBag(Flowers.ip("builders_bag")));
		ServerTickEvents.END_SERVER_TICK.register(s -> {
			for (ServerPlayer p : s.getPlayerList().getPlayers()) ricarica(p);
		});
	}
}

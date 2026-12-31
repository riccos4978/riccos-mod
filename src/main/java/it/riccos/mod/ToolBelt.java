package it.riccos.mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cintura degli attrezzi: 5 posti per gli attrezzi (tag riccos:tool_belt_tools).
 * Quando cominci a rompere un blocco, se nella cintura c'è un attrezzo migliore di quello in mano, lo scambia:
 * l'attrezzo va in mano e quello che avevi in mano va nel suo posto della cintura. Mentre scavi non cambia più,
 * a meno che l'attrezzo in mano non vada proprio bene per il blocco nuovo. Quando smetti (un secondo senza scavare),
 * o cambi slot, o apri un inventario, li rimette com'erano. Da accovacciato non scambia.
 */
public class ToolBelt extends Item {
	public static final int POSTI = 5;
	public static final TagKey<Item> ATTREZZI = TagKey.create(Registries.ITEM, Names.id("tool_belt_tools"));
	/** Tick senza scavare dopo cui l'attrezzo torna nella cintura. */
	static final int ATTESA = 20;

	public ToolBelt(Properties p) {
		super(p.stacksTo(1).component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
	}

	static NonNullList<ItemStack> posti(ItemStack cintura) {
		NonNullList<ItemStack> l = NonNullList.withSize(POSTI, ItemStack.EMPTY);
		cintura.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(l);
		return l;
	}

	static void salva(ItemStack cintura, java.util.List<ItemStack> l) {
		cintura.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(l));
	}

	public static boolean ammesso(ItemStack s) {
		return !s.isEmpty() && s.is(ATTREZZI);
	}

	// ---------- uso ----------

	@Override
	public InteractionResult use(Level level, Player p, InteractionHand mano) {
		ItemStack cintura = p.getItemInHand(mano);
		if (!level.isClientSide()) {
			int slot = mano == InteractionHand.MAIN_HAND ? p.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;
			p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new Menu(id, inv, cintura, slot), cintura.getHoverName()));
		}
		p.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.6F, 1.1F);
		return InteractionResult.SUCCESS;
	}

	/** Nell'inventario: tasto destro con un attrezzo sulla cintura lo infila; a mano vuota tira fuori l'ultimo. */
	@Override
	public boolean overrideOtherStackedOnMe(ItemStack cintura, ItemStack preso, Slot slot, ClickAction azione, Player p, SlotAccess cursore) {
		if (azione != ClickAction.SECONDARY || !slot.allowModification(p)) return false;
		NonNullList<ItemStack> l = posti(cintura);
		if (preso.isEmpty()) {
			for (int i = POSTI - 1; i >= 0; i--) {
				if (l.get(i).isEmpty()) continue;
				cursore.set(l.get(i));
				l.set(i, ItemStack.EMPTY);
				salva(cintura, l);
				p.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 1.0F);
				return true;
			}
			return false;
		}
		if (!ammesso(preso)) return false;
		for (int i = 0; i < POSTI; i++) {
			if (!l.get(i).isEmpty()) continue;
			l.set(i, preso.split(1));
			salva(cintura, l);
			p.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 1.0F);
			return true;
		}
		p.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
		return true;
	}

	@Override
	public boolean isBarVisible(ItemStack c) {
		return false;
	}

	@Override
	public java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> getTooltipImage(ItemStack st) {
		java.util.List<ItemStack> l = new java.util.ArrayList<>(posti(st));
		// vuota: niente riquadro, si vede solo il nome
		if (l.stream().allMatch(ItemStack::isEmpty)) return java.util.Optional.empty();
		return java.util.Optional.of(new Contenuto(l));
	}

	public record Contenuto(java.util.List<ItemStack> posti) implements net.minecraft.world.inventory.tooltip.TooltipComponent {
	}

	// ---------- griglia (quella della tramoggia, 5 posti) ----------

	static class Contenitore extends SimpleContainer {
		final ItemStack cintura;
		boolean caricando;

		Contenitore(ItemStack cintura) {
			super(POSTI);
			this.cintura = cintura;
		}

		@Override
		public void setChanged() {
			super.setChanged();
			if (!caricando) salva(cintura, getItems());
		}
	}

	static class Menu extends HopperMenu {
		final ItemStack cintura;
		final int slotCintura;

		Menu(int id, Inventory inv, ItemStack cintura, int slotCintura) {
			this(id, inv, cintura, slotCintura, new Contenitore(cintura));
		}

		private Menu(int id, Inventory inv, ItemStack cintura, int slotCintura, Contenitore c) {
			super(id, inv, carica(c, cintura));
			this.cintura = cintura;
			this.slotCintura = slotCintura;
			for (int i = 0; i < slots.size(); i++) {
				Slot v = slots.get(i);
				Slot n;
				if (v.container == c) n = new Slot(c, v.getContainerSlot(), v.x, v.y, v.getSection()) {
					@Override
					public boolean mayPlace(ItemStack s) {
						return ammesso(s);
					}

					@Override
					public int getMaxStackSize() {
						return 1;
					}
				};
				else if (v.container == inv && v.getContainerSlot() == slotCintura) n = new Slot(inv, v.getContainerSlot(), v.x, v.y, v.getSection()) {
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
				n.index = v.index;
				slots.set(i, n);
			}
		}

		static Contenitore carica(Contenitore c, ItemStack cintura) {
			NonNullList<ItemStack> l = posti(cintura);
			c.caricando = true;
			for (int i = 0; i < POSTI; i++) c.setItem(i, l.get(i));
			c.caricando = false;
			return c;
		}

		@Override
		public void clicked(int slot, int tasto, ContainerInput tipo, Player p) {
			if (tipo == ContainerInput.SWAP && tasto == slotCintura) return;
			super.clicked(slot, tasto, tipo, p);
		}

		@Override
		public boolean stillValid(Player p) {
			return p.getInventory().getItem(slotCintura) == cintura;
		}
	}

	// ---------- scambio automatico ----------

	/** Un attrezzo preso in prestito dalla cintura: da quale slot della mano, da quale cintura e da quale posto. */
	record Prestito(int mano, int slotCintura, int posto, Item attrezzo) {
	}

	static final Map<UUID, Prestito> PRESTITI = new HashMap<>();
	static final Map<UUID, Integer> ULTIMO_COLPO = new HashMap<>();

	static void scava(ServerPlayer p, BlockState s, net.minecraft.core.BlockPos pos) {
		ULTIMO_COLPO.put(p.getUUID(), p.tickCount);
		if (p.isCreative() || p.isSpectator() || p.isShiftKeyDown()) return;
		if (s.isAir() || s.getDestroySpeed(p.level(), pos) <= 0) return; // si rompe subito o non si rompe
		Inventory inv = p.getInventory();
		Prestito pr = PRESTITI.get(p.getUUID());
		ItemStack mano = inv.getItem(inv.getSelectedSlot());
		// mentre scavi tieni l'attrezzo che hai, finché va bene per il blocco
		if (pr != null && mano.is(pr.attrezzo()) && ToolHelpers.valore(mano, s) > 1.01F) return;
		if (pr != null) restituisci(p);
		mano = inv.getItem(inv.getSelectedSlot());
		float meglio = ToolHelpers.valore(mano, s);
		int slotC = -1, posto = -1;
		for (int i = 0; i < inv.getContainerSize(); i++) {
			if (!(inv.getItem(i).getItem() instanceof ToolBelt)) continue;
			NonNullList<ItemStack> l = posti(inv.getItem(i));
			for (int j = 0; j < POSTI; j++) {
				float v = ToolHelpers.valore(l.get(j), s);
				if (!l.get(j).isEmpty() && v > meglio + 0.01F && v > 1.01F) {
					meglio = v;
					slotC = i;
					posto = j;
				}
			}
		}
		if (slotC < 0 || inv.getItem(inv.getSelectedSlot()).getItem() instanceof ToolBelt) return;
		ItemStack cintura = inv.getItem(slotC);
		NonNullList<ItemStack> l = posti(cintura);
		ItemStack attrezzo = l.get(posto);
		l.set(posto, mano);
		salva(cintura, l);
		inv.setItem(inv.getSelectedSlot(), attrezzo);
		PRESTITI.put(p.getUUID(), new Prestito(inv.getSelectedSlot(), slotC, posto, attrezzo.getItem()));
	}

	/** Rimette l'attrezzo nella cintura e ridà in mano quello che avevi. */
	static void restituisci(ServerPlayer p) {
		Prestito pr = PRESTITI.remove(p.getUUID());
		if (pr == null) return;
		Inventory inv = p.getInventory();
		ItemStack cintura = inv.getItem(pr.slotCintura());
		if (!(cintura.getItem() instanceof ToolBelt)) {
			// la cintura non è più lì: cerco quella che ha ancora il mio oggetto nel posto
			cintura = ItemStack.EMPTY;
			for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).getItem() instanceof ToolBelt) {
				cintura = inv.getItem(i);
				break;
			}
			if (cintura.isEmpty()) return;
		}
		NonNullList<ItemStack> l = posti(cintura);
		ItemStack originale = l.get(pr.posto());
		ItemStack inMano = inv.getItem(pr.mano());
		if (inMano.is(pr.attrezzo()) || inMano.isEmpty()) {
			// l'attrezzo è ancora in mano (o si è rotto): torna al suo posto
			l.set(pr.posto(), inMano);
			inv.setItem(pr.mano(), originale);
		} else {
			// in mano c'è altro: l'oggetto di prima torna nell'inventario, il posto resta vuoto
			l.set(pr.posto(), ItemStack.EMPTY);
			if (!originale.isEmpty()) inv.placeItemBackInInventory(originale, net.minecraft.util.Prediction.SERVER_ONLY);
		}
		salva(cintura, l);
	}

	static void controlla(ServerPlayer p) {
		Prestito pr = PRESTITI.get(p.getUUID());
		if (pr == null) return;
		boolean scava = ((it.riccos.mod.mixin.ServerPlayerGameModeAccessor) p.gameMode).riccos$staRompendo();
		int ultimo = ULTIMO_COLPO.getOrDefault(p.getUUID(), 0);
		boolean finito = !scava && p.tickCount - ultimo > ATTESA;
		if (finito || p.getInventory().getSelectedSlot() != pr.mano() || p.containerMenu != p.inventoryMenu || !p.isAlive()) restituisci(p);
	}

	public static void register() {
		Flowers.registerItem("tool_belt", new ToolBelt(Flowers.ip("tool_belt")));
		AttackBlockCallback.EVENT.register((pl, l, h, pos, dir) -> {
			if (!l.isClientSide() && pl instanceof ServerPlayer sp && h == InteractionHand.MAIN_HAND) scava(sp, l.getBlockState(pos), pos);
			return InteractionResult.PASS;
		});
		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.register((l, pl, pos, s, be) -> {
			if (pl instanceof ServerPlayer sp) ULTIMO_COLPO.put(sp.getUUID(), sp.tickCount);
		});
		ServerTickEvents.END_SERVER_TICK.register(srv -> {
			for (ServerPlayer p : srv.getPlayerList().getPlayers()) controlla(p);
		});
		ServerPlayConnectionEvents.DISCONNECT.register((h, srv) -> {
			restituisci(h.player);
			ULTIMO_COLPO.remove(h.player.getUUID());
		});
	}
}

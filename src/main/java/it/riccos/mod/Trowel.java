package it.riccos.mod;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Cazzuola: ha 9 posti per i campioni, un blocco per posto. Quando costruisci sceglie a caso uno dei campioni
 * e piazza quel blocco prendendolo dall'inventario. Mettere lo stesso blocco in due posti lo fa uscire il doppio.
 */
public class Trowel extends Item {
	public static final int POSTI = 9;

	public Trowel(Properties p) {
		super(p.stacksTo(1).component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
			.component(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.CONTAINER, true)));
	}

	/** I campioni nella cazzuola, nell'ordine in cui li hai messi. */
	public static List<ItemStack> campioni(ItemStack cazzuola) {
		List<ItemStack> l = new ArrayList<>();
		cazzuola.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItemCopyStream().forEach(l::add);
		return l;
	}

	static void salva(ItemStack cazzuola, List<ItemStack> l) {
		cazzuola.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(l));
	}

	/** Quanti blocchi di quel tipo ha il giocatore nell'inventario (la cazzuola esclusa). */
	public static int quanti(Inventory inv, ItemStack campione) {
		int n = 0;
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack s = inv.getItem(i);
			if (ItemStack.isSameItemSameComponents(s, campione)) n += s.getCount();
		}
		// anche i blocchi nelle borse da cantiere
		return n + BuildersBag.contaNelleBorse(inv, campione);
	}

	/** Tasto destro con un blocco sopra la cazzuola: lo mette come campione. A mano vuota: riprendi l'ultimo. */
	@Override
	public boolean overrideOtherStackedOnMe(ItemStack cazzuola, ItemStack preso, Slot slot, ClickAction azione, Player p, SlotAccess cursore) {
		if (azione != ClickAction.SECONDARY || !slot.allowModification(p)) return false;
		List<ItemStack> l = campioni(cazzuola);
		if (preso.isEmpty()) {
			if (l.isEmpty()) return false;
			cursore.set(l.remove(l.size() - 1));
			salva(cazzuola, l);
			p.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + p.level().getRandom().nextFloat() * 0.4F);
			return true;
		}
		if (!(preso.getItem() instanceof BlockItem) || preso.getItem() instanceof Trowel || l.size() >= POSTI) return false;
		l.add(preso.split(1));
		salva(cazzuola, l);
		p.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + p.level().getRandom().nextFloat() * 0.4F);
		return true;
	}

	@Override
	public InteractionResult useOn(UseOnContext c) {
		Player p = c.getPlayer();
		if (p == null) return InteractionResult.PASS;
		List<ItemStack> pronti = new ArrayList<>();
		for (ItemStack s : campioni(c.getItemInHand()))
			if (p.hasInfiniteMaterials() || quanti(p.getInventory(), s) > 0) pronti.add(s);
		if (pronti.isEmpty()) return InteractionResult.PASS;
		// la scelta la fa solo il server, così il blocco piazzato è lo stesso per tutti
		if (c.getLevel().isClientSide()) return InteractionResult.SUCCESS;
		ItemStack scelto = pronti.get(c.getLevel().getRandom().nextInt(pronti.size()));
		ItemStack daUsare = scelto.copy();
		boolean dallaBorsa = false;
		if (!p.hasInfiniteMaterials()) {
			Inventory inv = p.getInventory();
			boolean trovato = false;
			for (int i = 0; i < inv.getContainerSize(); i++)
				if (ItemStack.isSameItemSameComponents(inv.getItem(i), scelto)) {
					daUsare = inv.getItem(i);
					trovato = true;
					break;
				}
			// non è nell'inventario: lo prendo da una borsa da cantiere
			if (!trovato) {
				daUsare = BuildersBag.prendiDalleBorse(inv, scelto, 1);
				dallaBorsa = true;
				if (daUsare.isEmpty()) return InteractionResult.PASS;
			}
		}
		BlockHitResult colpo = new BlockHitResult(c.getClickLocation(), c.getClickedFace(), c.getClickedPos(), c.isInside());
		// BlockItem.place toglie da solo il blocco dalla pila che gli passo
		InteractionResult r = ((BlockItem) daUsare.getItem()).place(new BlockPlaceContext(p, c.getHand(), daUsare, colpo));
		// se non l'ha piazzato, il blocco preso dalla borsa torna nella borsa
		if (dallaBorsa && !daUsare.isEmpty()) for (ItemStack b : BuildersBag.borse(p.getInventory())) if (BuildersBag.metti(b, daUsare, true) > 0 && daUsare.isEmpty()) break;
		if (dallaBorsa && !daUsare.isEmpty()) p.getInventory().placeItemBackInInventory(daUsare, net.minecraft.util.Prediction.SERVER_ONLY);
		return r;
	}

	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack st) {
		List<ItemStack> c = campioni(st);
		if (c.stream().allMatch(ItemStack::isEmpty)) return Optional.empty();   // vuota: niente riquadro
		return Optional.of(new Contenuto(c));
	}

	/** Cosa mostra il riquadro quando passi il mouse sulla cazzuola. */
	public record Contenuto(List<ItemStack> campioni) implements TooltipComponent {
	}

	public static void register() {
		Flowers.registerItem("trowel", new Trowel(Flowers.ip("trowel")));
	}
}

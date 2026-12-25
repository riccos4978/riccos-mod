package it.riccos.mod;

import java.util.Optional;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tornio del vasaio.
 * Slot: 0 vaso, 1 colore, 2 N (retro), 3 O (sinistra), 4 E (destra), 5 S (fronte), 6 risultato.
 * Coccio o mattone su una faccia = cambia solo quella (il coccio vecchio si rompe).
 * Colorante = vaso colorato, palla d'argilla = vaso normale. Il contenuto del vaso resta.
 */
public class PotteryWheelMenu extends ItemCombinerMenu {
	public static final int VASO = 0, COLORE = 1, N = 2, O = 3, E = 4, S = 5;

	public PotteryWheelMenu(int id, Inventory inv) {
		this(id, inv, ContainerLevelAccess.NULL);
	}

	public PotteryWheelMenu(int id, Inventory inv, ContainerLevelAccess access) {
		super(RiccosMod.TORNIO_MENU, id, inv, access, ItemCombinerMenuSlotDefinition.create()
			.withSlot(VASO, 15, 25, PotteryWheelMenu::eVaso)
			.withSlot(COLORE, 15, 50, PotteryWheelMenu::eColore)
			.withSlot(N, 67, 16, PotteryWheelMenu::eFaccia)
			.withSlot(O, 45, 38, PotteryWheelMenu::eFaccia)
			.withSlot(E, 89, 38, PotteryWheelMenu::eFaccia)
			.withSlot(S, 67, 60, PotteryWheelMenu::eFaccia)
			.withResultSlot(6, 143, 38)
			.build());
	}

	static boolean eVaso(ItemStack s) {
		return s.is(Items.DECORATED_POT) || coloreDelVaso(s.getItem()) != null || eVasoFiori(s.getItem());
	}

	/** Vaso da fiori, normale o colorato: al tornio cambia solo il colore. */
	static boolean eVasoFiori(Item item) {
		return item == Items.FLOWER_POT || item instanceof FlowerPotItem;
	}

	static boolean eColore(ItemStack s) {
		return s.is(Items.CLAY_BALL) || coloreDelColorante(s.getItem()) != null;
	}

	static boolean eFaccia(ItemStack s) {
		return s.is(ItemTags.DECORATED_POT_INGREDIENTS);
	}

	/** "red" per riccos:vaso_red, null se non è un vaso colorato. */
	static String coloreDelVaso(Item item) {
		var id = BuiltInRegistries.ITEM.getKey(item);
		String p = Names.percorso(id);
		return id.getNamespace().equals("riccos") && p.startsWith("vaso_") && !p.startsWith("vaso_fiori_") ? p.substring(5) : null;
	}

	/** "red" per minecraft:red_dye, null se non è un colorante. */
	static String coloreDelColorante(Item item) {
		var id = BuiltInRegistries.ITEM.getKey(item);
		return (id.getNamespace().equals("minecraft") || id.getNamespace().equals("riccos") && java.util.Arrays.asList(Colori.NUOVI).contains(id.getPath().replace("_dye", ""))) && id.getPath().endsWith("_dye") ? id.getPath().substring(0, id.getPath().length() - 4) : null;
	}

	private static Optional<ItemStackTemplate> faccia(ItemStack nuovo, Optional<ItemStackTemplate> vecchio) {
		return nuovo.isEmpty() ? vecchio : Optional.of(new ItemStackTemplate(nuovo.getItem()));
	}

	@Override
	public void createResult() {
		resultSlots.setItem(0, compute());
	}

	private ItemStack compute() {
		ItemStack vaso = inputSlots.getItem(VASO);
		if (vaso.isEmpty()) return ItemStack.EMPTY;
		ItemStack col = inputSlots.getItem(COLORE);
		boolean facce = false;
		for (int i = N; i <= S; i++) facce |= !inputSlots.getItem(i).isEmpty();

		// vasi da fiori: solo colore, niente cocci
		if (eVasoFiori(vaso.getItem())) {
			if (facce || col.isEmpty()) return ItemStack.EMPTY;
			Item fiori = col.is(Items.CLAY_BALL) ? Items.FLOWER_POT
				: BuiltInRegistries.ITEM.getValue(Names.id("vaso_fiori_" + coloreDelColorante(col.getItem())));
			if (fiori == null || fiori == Items.AIR || fiori == vaso.getItem()) return ItemStack.EMPTY;
			return new ItemStack(fiori);
		}

		// che vaso esce
		Item dest = vaso.getItem();
		if (col.is(Items.CLAY_BALL)) {
			dest = Items.DECORATED_POT;
		} else if (!col.isEmpty()) {
			Item colorato = BuiltInRegistries.ITEM.getValue(Names.id("vaso_" + coloreDelColorante(col.getItem())));
			if (colorato == null || colorato == Items.AIR) return ItemStack.EMPTY;
			dest = colorato;
		}
		boolean cambiaColore = dest != vaso.getItem();
		if (!cambiaColore && !facce) return ItemStack.EMPTY;

		PotDecorations vecchie = vaso.getOrDefault(DataComponents.POT_DECORATIONS, PotDecorations.EMPTY);
		PotDecorations nuove = new PotDecorations(
			faccia(inputSlots.getItem(N), vecchie.back()),
			faccia(inputSlots.getItem(O), vecchie.left()),
			faccia(inputSlots.getItem(E), vecchie.right()),
			faccia(inputSlots.getItem(S), vecchie.front()));

		ItemStack out = vaso.transmuteCopy(dest, 1);
		out.set(DataComponents.POT_DECORATIONS, Vases.clean(nuove));
		return out;
	}

	@Override
	protected void onTake(Player player, ItemStack stack) {
		stack.onCraftedBy(player, stack.getCount());
		ItemStack vaso = inputSlots.getItem(VASO);
		ItemStack col = inputSlots.getItem(COLORE);
		// il colore si consuma solo se ha cambiato davvero il vaso
		boolean usaColore = !col.isEmpty() && stack.getItem() != vaso.getItem();
		inputSlots.removeItem(VASO, 1);
		if (usaColore) inputSlots.removeItem(COLORE, 1);
		for (int i = N; i <= S; i++) {
			if (!inputSlots.getItem(i).isEmpty()) inputSlots.removeItem(i, 1);
		}
		access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 0.8F));
		// progresso "Quattro facce": quattro cocci tutti diversi sul vaso
		if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
			PotDecorations d = stack.getOrDefault(DataComponents.POT_DECORATIONS, PotDecorations.EMPTY);
			java.util.Set<Item> diversi = new java.util.HashSet<>();
			int cocci = 0;
			for (Optional<ItemStackTemplate> f : java.util.List.of(d.back(), d.left(), d.right(), d.front())) {
				if (f.isPresent() && f.get().typeHolder().value() != Items.BRICK) {
					cocci++;
					diversi.add(f.get().typeHolder().value());
				}
			}
			if (cocci == 4 && diversi.size() == 4) {
				var adv = sp.level().getServer().getAdvancements().get(Names.id("vasaio/quattro_facce"));
				if (adv != null) sp.getAdvancements().award(adv, "fatto");
			}
		}
	}

	@Override
	protected boolean isValidBlock(BlockState state) {
		return state.is(RiccosMod.TORNIO);
	}
}

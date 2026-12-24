package it.riccos.mod;

import java.util.List;
import java.util.Optional;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.PotDecorations;

/** Regole comuni dei vasi decorati: un vaso "liscio" (solo mattoni) è sempre uguale e si impila a 64. */
public final class Vases {
	private Vases() {
	}

	/** true se almeno una faccia ha un coccio vero (non un mattone). */
	public static boolean haCocci(PotDecorations d) {
		for (Optional<ItemStackTemplate> f : List.of(d.back(), d.left(), d.right(), d.front())) {
			if (f.isPresent() && f.get().typeHolder().value() != Items.BRICK) return true;
		}
		return false;
	}

	/** Facce fatte solo di mattoni = nessuna decorazione. */
	public static PotDecorations pulisci(PotDecorations d) {
		return haCocci(d) ? d : PotDecorations.EMPTY;
	}

	/** Normalizza le decorazioni dell'item, così i vasi lisci si impilano tutti insieme. */
	public static void pulisci(ItemStack stack) {
		PotDecorations d = stack.get(DataComponents.POT_DECORATIONS);
		if (d != null && !haCocci(d)) stack.set(DataComponents.POT_DECORATIONS, PotDecorations.EMPTY);
	}

	public static boolean eVaso(ItemStack s) {
		return s.is(Items.DECORATED_POT) || s.getItem() instanceof net.minecraft.world.item.BlockItem bi && bi.getBlock() instanceof VaseBlock;
	}
}

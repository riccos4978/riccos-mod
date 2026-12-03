package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Da 1 a 5 libri qualsiasi nel banco = una pila con quei colori, nell'ordine della griglia (il primo va in basso). */
public class PilaLibriRecipe extends CustomRecipe {
	public static final PilaLibriRecipe INSTANCE = new PilaLibriRecipe();
	public static final RecipeSerializer<PilaLibriRecipe> SERIALIZER =
		new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));

	@Override
	public boolean matches(CraftingInput input, Level level) {
		int n = 0;
		for (int i = 0; i < input.size(); i++) {
			ItemStack s = input.getItem(i);
			if (s.isEmpty()) continue;
			if (!PilaLibri.eLibro(s)) return false;
			n++;
		}
		return n >= 1 && n <= PilaLibriBlock.MAX;
	}

	@Override
	public ItemStack assemble(CraftingInput input) {
		List<Integer> colori = new ArrayList<>();
		for (int i = 0; i < input.size(); i++) {
			ItemStack s = input.getItem(i);
			if (!s.isEmpty()) colori.add(PilaLibri.colore(s));
		}
		ItemStack out = new ItemStack(RiccosMod.PILA_LIBRI_ITEM);
		out.set(DataComponents.CUSTOM_MODEL_DATA, PilaLibri.dati(colori.stream().mapToInt(Integer::intValue).toArray()));
		return out;
	}

	@Override
	public RecipeSerializer<PilaLibriRecipe> getSerializer() {
		return SERIALIZER;
	}
}

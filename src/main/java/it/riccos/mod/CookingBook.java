package it.riccos.mod;

import java.util.List;

import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategory;

/** Scheda "tutto" del ricettario del forno: raccoglie le altre categorie. */
public class CookingBook extends RecipeBookCategory implements ExtendedRecipeBookCategory {
	private final List<RecipeBookCategory> categorie;

	public CookingBook(RecipeBookCategory... categorie) {
		this.categorie = List.of(categorie);
	}

	public List<RecipeBookCategory> categorie() {
		return categorie;
	}
}

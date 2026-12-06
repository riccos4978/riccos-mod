package it.riccos.mod.mixin;

import java.util.List;
import java.util.Map;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.sugar.Local;
import it.riccos.mod.RiccosMod;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Scheda "tutto" del forno da vasaio nel ricettario: unisce blocchi e varie. */
@Mixin(ClientRecipeBook.class)
public abstract class ClientRecipeBookMixin {
	@Inject(method = "rebuildCollections", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/SearchRecipeBookCategory;values()[Lnet/minecraft/client/gui/screens/recipebook/SearchRecipeBookCategory;"))
	private void riccos$tutto(CallbackInfo ci, @Local(ordinal = 1) Map<ExtendedRecipeBookCategory, List<RecipeCollection>> mappa) {
		mappa.put(RiccosMod.COTTURA_TUTTO, RiccosMod.COTTURA_TUTTO.categorie().stream()
			.flatMap(c -> mappa.getOrDefault(c, List.of()).stream())
			.collect(ImmutableList.toImmutableList()));
	}
}

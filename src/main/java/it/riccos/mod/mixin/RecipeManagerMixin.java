package it.riccos.mod.mixin;

import java.util.HashMap;
import java.util.Map;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import it.riccos.mod.RiccosMod;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Dice al gioco quali oggetti entrano nel forno da vasaio (serve al ricettario e al click col tasto maiusc). */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
	@Shadow
	private static RecipeManager.IngredientExtractor forSingleInput(RecipeType<? extends SingleItemRecipe> type) {
		throw new UnsupportedOperationException();
	}

	@ModifyExpressionValue(method = "finalizeRecipeLoading", at = @At(value = "FIELD", target = "Lnet/minecraft/world/item/crafting/RecipeManager;RECIPE_PROPERTY_SETS:Ljava/util/Map;"))
	private Map<Object, Object> riccos$cottura(Map<Object, Object> originale) {
		Map<Object, Object> m = new HashMap<>(originale);
		m.put(RiccosMod.COTTURA_INPUT, forSingleInput(RiccosMod.COTTURA));
		return m;
	}
}

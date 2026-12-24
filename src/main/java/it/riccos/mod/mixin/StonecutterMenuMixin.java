package it.riccos.mod.mixin;

import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Le ricette del legno si vedono solo nella segheria; nella segheria si vede solo il legno. */
@Mixin(StonecutterMenu.class)
public abstract class StonecutterMenuMixin {
	@Shadow
	private SelectableRecipe.SingleInputSet<StonecutterRecipe> recipesForInput;

	@Inject(method = "setupRecipeList", at = @At("TAIL"))
	private void riccos$filtra(ItemStack st, CallbackInfo ci) {
		boolean segheria = (Object) this instanceof it.riccos.mod.Lumber.SegheriaMenu;
		if (it.riccos.mod.Lumber.woodSet(st) != segheria) recipesForInput = SelectableRecipe.SingleInputSet.empty();
	}
}

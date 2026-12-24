package it.riccos.mod.mixin;

import it.riccos.mod.Vases;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.DecoratedPotRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vaso fatto con 4 mattoni = vaso liscio, uguale a tutti gli altri. */
@Mixin(DecoratedPotRecipe.class)
public abstract class DecoratedPotRecipeMixin {
	@Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
	private void riccos$pulisci(CraftingInput input, CallbackInfoReturnable<ItemStack> cir) {
		Vases.pulisci(cir.getReturnValue());
	}
}

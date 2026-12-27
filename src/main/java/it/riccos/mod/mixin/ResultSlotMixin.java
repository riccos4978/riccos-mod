package it.riccos.mod.mixin;

import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Quando fai il miele (3 favi + barattolo) le 3 cere restano nella griglia. */
@Mixin(ResultSlot.class)
public abstract class ResultSlotMixin {
	@Inject(method = "getRemainingItems", at = @At("RETURN"))
	private void riccos$cere(CraftingInput in, Level l, CallbackInfoReturnable<NonNullList<ItemStack>> cir) {
		it.riccos.mod.Api.cereDelMiele(in, cir.getReturnValue());
	}
}

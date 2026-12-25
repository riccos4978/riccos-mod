package it.riccos.mod.mixin;

import it.riccos.mod.ShulkerInventory;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tasto destro a mano vuota su una scatola di shulker nel proprio inventario: la apre (solo dall'inventario del giocatore). */
@Mixin(Item.class)
public class ShulkerOpenMixin {
	@Inject(method = "overrideOtherStackedOnMe", at = @At("HEAD"), cancellable = true)
	private void riccos$apriShulker(ItemStack io, ItemStack preso, Slot slot, ClickAction azione, Player p, SlotAccess cursore, CallbackInfoReturnable<Boolean> cir) {
		if (azione != ClickAction.SECONDARY || !preso.isEmpty() || !ShulkerInventory.eShulker(io)) return;
		if (slot.container != p.getInventory() || p.containerMenu != p.inventoryMenu || p.isSpectator() || p.isCreative()) return;
		ShulkerInventory.apri(p, slot);
		cir.setReturnValue(true);
	}
}

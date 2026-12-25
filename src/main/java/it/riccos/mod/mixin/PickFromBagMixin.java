package it.riccos.mod.mixin;

import it.riccos.mod.BuildersBag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pick block (clic centrale): se il blocco non è nell'inventario ma è in una borsa da cantiere, ne tira fuori una pila. */
@Mixin(ServerGamePacketListenerImpl.class)
public class PickFromBagMixin {
	@Shadow public ServerPlayer player;

	@Inject(method = "tryPickItem", at = @At("HEAD"))
	private void riccos$dallaBorsa(ItemStack voluto, CallbackInfo ci) {
		if (player.hasInfiniteMaterials() || !(voluto.getItem() instanceof BlockItem)) return;
		var inv = player.getInventory();
		if (inv.findSlotMatchingItem(voluto) != -1) return;
		ItemStack preso = BuildersBag.prendiDalleBorse(inv, voluto, voluto.getMaxStackSize());
		if (preso.isEmpty()) return;
		if (!inv.add(preso)) BuildersBag.borse(inv).forEach(b -> BuildersBag.metti(b, preso, true));
		if (!preso.isEmpty()) player.drop(preso, false, net.minecraft.util.Prediction.SERVER_ONLY);
	}
}

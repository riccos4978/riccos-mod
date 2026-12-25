package it.riccos.mod.mixin;

import it.riccos.mod.BuildersBag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Raccolta automatica: se una borsa ha la raccolta accesa e ha già un posto con quel blocco non pieno,
 * il blocco raccolto va lì. Non occupa posti vuoti, così la borsa non si riempie di terra.
 */
@Mixin(ItemEntity.class)
public abstract class BagPickupMixin {
	@Inject(method = "playerTouch", at = @At("HEAD"))
	private void riccos$nellaBorsa(Player p, CallbackInfo ci) {
		ItemEntity e = (ItemEntity) (Object) this;
		if (p.level().isClientSide() || e.hasPickUpDelay()) return;
		ItemStack s = e.getItem();
		if (!BuildersBag.ammesso(s)) return;
		int prima = s.getCount();
		for (ItemStack b : BuildersBag.borse(p.getInventory())) {
			if (s.isEmpty()) break;
			if (BuildersBag.raccolta(b)) BuildersBag.metti(b, s, false);
		}
		int messi = prima - s.getCount();
		if (messi > 0) {
			p.take(e, messi);
			if (s.isEmpty()) e.discard();
			else e.setItem(s);
		}
	}
}

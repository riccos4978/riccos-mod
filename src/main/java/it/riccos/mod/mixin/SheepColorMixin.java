package it.riccos.mod.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Le pecore tengono colore e "tosata" in un byte: vanilla usa 4 bit per il colore (16 colori) e il bit 16 per la tosatura.
 * Qui il colore usa 5 bit (fino a 32 colori) e la tosatura passa al bit 64. Il byte vive solo mentre si gioca:
 * nel salvataggio colore e tosatura sono campi separati, quindi i mondi vecchi restano uguali.
 */
@Mixin(Sheep.class)
public class SheepColorMixin {
	@Shadow @Final private static EntityDataAccessor<Byte> DATA_WOOL_ID;

	@Unique private static final int COLORE = 31, TOSATA = 64;

	@Unique
	private byte riccos$byte() {
		return ((Entity) (Object) this).getEntityData().get(DATA_WOOL_ID);
	}

	@Unique
	private void riccos$byte(int b) {
		((Entity) (Object) this).getEntityData().set(DATA_WOOL_ID, (byte) b);
	}

	@Inject(method = "getColor", at = @At("HEAD"), cancellable = true)
	private void riccos$getColor(CallbackInfoReturnable<DyeColor> cir) {
		cir.setReturnValue(DyeColor.byId(riccos$byte() & COLORE));
	}

	@Inject(method = "setColor", at = @At("HEAD"), cancellable = true)
	private void riccos$setColor(DyeColor colore, CallbackInfo ci) {
		riccos$byte(riccos$byte() & ~COLORE | colore.getId() & COLORE);
		ci.cancel();
	}

	@Inject(method = "isSheared", at = @At("HEAD"), cancellable = true)
	private void riccos$isSheared(CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue((riccos$byte() & TOSATA) != 0);
	}

	@Inject(method = "setSheared", at = @At("HEAD"), cancellable = true)
	private void riccos$setSheared(boolean tosata, CallbackInfo ci) {
		riccos$byte(tosata ? riccos$byte() | TOSATA : riccos$byte() & ~TOSATA);
		ci.cancel();
	}
}

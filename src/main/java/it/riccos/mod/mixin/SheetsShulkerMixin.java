package it.riccos.mod.mixin;

import it.riccos.mod.ColoriDati;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Texture delle scatole di shulker nei colori nuovi: entity/shulker/shulker_<colore>.png, come le vanilla. */
@Mixin(Sheets.class)
public class SheetsShulkerMixin {
	@Inject(method = "getShulkerBoxSprite", at = @At("HEAD"), cancellable = true)
	private static void riccos$shulker(DyeColor colore, CallbackInfoReturnable<SpriteId> cir) {
		if (it.riccos.mod.Natale.oggi()) cir.setReturnValue(Sheets.SHULKER_MAPPER.defaultNamespaceApply("shulker_gift_" + colore.getName()));
		else if (colore.ordinal() >= ColoriDati.VANILLA) cir.setReturnValue(Sheets.createShulkerSprite(colore));
	}
}

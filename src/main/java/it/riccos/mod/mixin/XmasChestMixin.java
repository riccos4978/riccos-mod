package it.riccos.mod.mixin;

import it.riccos.mod.Natale;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A Natale le chest di rame (tutti gli stadi) e l'ender chest piazzate diventano regali. */
@Mixin(Sheets.class)
public class XmasChestMixin {
	@Inject(method = "chooseSprite", at = @At("HEAD"), cancellable = true)
	private static void riccos$regalo(ChestRenderState.ChestMaterialType tipo, ChestType lato, CallbackInfoReturnable<SpriteId> cir) {
		if (!Natale.oggi()) return;
		String nome = switch (tipo) {
			case COPPER_UNAFFECTED -> "copper";
			case COPPER_EXPOSED -> "copper_exposed";
			case COPPER_WEATHERED -> "copper_weathered";
			case COPPER_OXIDIZED -> "copper_oxidized";
			case ENDER_CHEST -> "ender";
			default -> null;
		};
		if (nome == null) return;
		String suf = tipo == ChestRenderState.ChestMaterialType.ENDER_CHEST ? "" : lato == ChestType.LEFT ? "_left" : lato == ChestType.RIGHT ? "_right" : "";
		cir.setReturnValue(Sheets.CHEST_MAPPER.defaultNamespaceApply("christmas_" + nome + suf));
	}
}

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
		// niente switch sull'enum: nei mixin creerebbe una classe interna
		String t = tipo.name(), nome = null;
		if (t.equals("COPPER_UNAFFECTED")) nome = "copper";
		else if (t.equals("COPPER_EXPOSED")) nome = "copper_exposed";
		else if (t.equals("COPPER_WEATHERED")) nome = "copper_weathered";
		else if (t.equals("COPPER_OXIDIZED")) nome = "copper_oxidized";
		else if (t.equals("ENDER_CHEST")) nome = "ender";
		if (nome == null) return;
		String suf = tipo == ChestRenderState.ChestMaterialType.ENDER_CHEST ? "" : lato == ChestType.LEFT ? "_left" : lato == ChestType.RIGHT ? "_right" : "";
		cir.setReturnValue(Sheets.CHEST_MAPPER.defaultNamespaceApply("christmas_" + nome + suf));
	}
}

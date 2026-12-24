package it.riccos.mod.mixin;

import it.riccos.mod.Names;
import com.mojang.serialization.MapCodec;
import it.riccos.mod.VaseItemRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Registra il tipo di modello speciale "riccos:vaso" per gli item dei vasi colorati. */
@Mixin(SpecialModelRenderers.class)
public abstract class SpecialModelRenderersMixin {
	@Inject(method = "bootstrap", at = @At("TAIL"))
	private static void riccos$vaso(WritableRegistry<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> reg, CallbackInfo ci) {
		Registry.register(reg, Names.id("vaso"), VaseItemRenderer.Unbaked.MAP_CODEC);
	}
}

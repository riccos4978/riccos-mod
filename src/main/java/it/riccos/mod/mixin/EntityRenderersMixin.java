package it.riccos.mod.mixin;

import it.riccos.mod.CorniceSpettrale;
import it.riccos.mod.CorniceSpettraleRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Registra il renderer delle cornici spettrali insieme a quelli vanilla. */
@Mixin(EntityRenderers.class)
public abstract class EntityRenderersMixin {
	@Inject(method = "bootstrap", at = @At("TAIL"))
	private static void riccos$cornici(WritableRegistry<EntityRendererProvider<?>> reg, CallbackInfo ci) {
		EntityRendererProvider<CorniceSpettrale> p = CorniceSpettraleRenderer::new;
		Registry.register(reg, Identifier.fromNamespaceAndPath("riccos", "cornice_spettrale"), p);
		Registry.register(reg, Identifier.fromNamespaceAndPath("riccos", "cornice_spettrale_luminosa"), p);
	}
}

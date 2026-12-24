package it.riccos.mod.mixin;

import it.riccos.mod.Names;
import it.riccos.mod.SpectralFrame;
import it.riccos.mod.SpectralFrameRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.BoatRenderer;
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
		// due oggetti diversi: il registro non accetta lo stesso valore due volte
		EntityRendererProvider<SpectralFrame> normale = ctx -> new SpectralFrameRenderer(ctx);
		EntityRendererProvider<SpectralFrame> luminosa = ctx -> new SpectralFrameRenderer(ctx);
		Registry.register(reg, Names.id("cornice_spettrale"), normale);
		Registry.register(reg, Names.id("cornice_spettrale_luminosa"), luminosa);
		for (String w : it.riccos.mod.Boats.LEGNI) {
			ModelLayerLocation b = new ModelLayerLocation(Names.id("boat/" + w), "main");
			ModelLayerLocation c = new ModelLayerLocation(Names.id("chest_boat/" + w), "main");
			EntityRendererProvider<net.minecraft.world.entity.vehicle.boat.AbstractBoat> barca = ctx -> new BoatRenderer(ctx, b);
			EntityRendererProvider<net.minecraft.world.entity.vehicle.boat.AbstractBoat> barcaBaule = ctx -> new BoatRenderer(ctx, c);
			Registry.register(reg, Names.id(w + "_boat"), barca);
			Registry.register(reg, Names.id(w + "_chest_boat"), barcaBaule);
		}
		EntityRendererProvider<net.minecraft.world.entity.decoration.ArmorStand> manichino = it.riccos.mod.RiccosMannequinRenderer::new;
		Registry.register(reg, Names.id("manichino"), manichino);
		EntityRendererProvider<it.riccos.mod.Lumber.Sedile> sedile = net.minecraft.client.renderer.entity.NoopRenderer::new;
		Registry.register(reg, Names.id("sedile"), sedile);
	}
}

package it.riccos.mod.mixin;

import it.riccos.mod.Names;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Modelli delle barche di salice. */
@Mixin(LayerDefinitions.class)
public abstract class LayerDefinitionsMixin {
	@Inject(method = "createRoots", at = @At("RETURN"), cancellable = true)
	private static void riccos$barche(CallbackInfoReturnable<Map<ModelLayerLocation, LayerDefinition>> cir) {
		Map<ModelLayerLocation, LayerDefinition> m = new HashMap<>(cir.getReturnValue());
		for (String w : it.riccos.mod.Boats.LEGNI) {
			m.put(new ModelLayerLocation(Names.id("boat/" + w), "main"), BoatModel.createBoatModel());
			m.put(new ModelLayerLocation(Names.id("chest_boat/" + w), "main"), BoatModel.createChestBoatModel());
		}
		m.put(it.riccos.mod.RiccosMannequinRenderer.LAYER, LayerDefinition.create(net.minecraft.client.model.player.PlayerModel.createMesh(net.minecraft.client.model.geom.builders.CubeDeformation.NONE, false), 64, 64));
		cir.setReturnValue(Map.copyOf(m));
	}
}

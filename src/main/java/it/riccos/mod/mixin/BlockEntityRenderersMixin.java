package it.riccos.mod.mixin;

import it.riccos.mod.TroncoCavoRenderer;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Registra il renderer del tronco cavo. */
@Mixin(BlockEntityRenderers.class)
public abstract class BlockEntityRenderersMixin {
	@Inject(method = "bootstrap", at = @At("TAIL"))
	private static void riccos$troncoCavo(WritableRegistry<BlockEntityRendererProvider<?, ?>> reg, CallbackInfo ci) {
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.fromNamespaceAndPath("riccos", "tronco_cavo")),
			(BlockEntityRendererProvider<it.riccos.mod.TroncoCavoBlockEntity, TroncoCavoRenderer.Stato>) TroncoCavoRenderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.fromNamespaceAndPath("riccos", "cutting_board")),
			(BlockEntityRendererProvider<it.riccos.mod.FD.TagliereBE, it.riccos.mod.FDRenderer.Stato>) it.riccos.mod.FDRenderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.fromNamespaceAndPath("riccos", "vaso_piante")),
			(BlockEntityRendererProvider<it.riccos.mod.Vasi2.BE, it.riccos.mod.Vasi2Renderer.Stato>) it.riccos.mod.Vasi2Renderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.fromNamespaceAndPath("riccos", "bottiglie")),
			(BlockEntityRendererProvider<it.riccos.mod.Bottiglie.BE, it.riccos.mod.BottiglieRenderer.Stato>) it.riccos.mod.BottiglieRenderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.fromNamespaceAndPath("riccos", "fornello")),
			(BlockEntityRendererProvider<it.riccos.mod.FD2.FornelloBE, it.riccos.mod.PianoRenderer.Stato>) it.riccos.mod.PianoRenderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.fromNamespaceAndPath("riccos", "skillet")),
			(BlockEntityRendererProvider<it.riccos.mod.FD2.PadellaBE, it.riccos.mod.PianoRenderer.Stato>) it.riccos.mod.PianoRenderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.fromNamespaceAndPath("riccos", "gruppetto")),
			(BlockEntityRendererProvider<it.riccos.mod.Gruppetti.BE, it.riccos.mod.GruppettoRenderer.Stato>) it.riccos.mod.GruppettoRenderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.fromNamespaceAndPath("riccos", "neve_dentro")),
			(BlockEntityRendererProvider<it.riccos.mod.Natura3.NeveBE, it.riccos.mod.NeveRenderer.Stato>) it.riccos.mod.NeveRenderer::new);
	}
}

package it.riccos.mod.mixin;

import it.riccos.mod.Names;
import it.riccos.mod.HollowLogRenderer;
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
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Names.id("tronco_cavo")),
			(BlockEntityRendererProvider<it.riccos.mod.HollowLogBlockEntity, HollowLogRenderer.Stato>) HollowLogRenderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Names.id("cutting_board")),
			(BlockEntityRendererProvider<it.riccos.mod.FD.TagliereBE, it.riccos.mod.FDRenderer.Stato>) it.riccos.mod.FDRenderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Names.id("vaso_piante")),
			(BlockEntityRendererProvider<it.riccos.mod.Vases2.BE, it.riccos.mod.Vases2Renderer.Stato>) it.riccos.mod.Vases2Renderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Names.id("bottiglie")),
			(BlockEntityRendererProvider<it.riccos.mod.Bottles.BE, it.riccos.mod.BottlesRenderer.Stato>) it.riccos.mod.BottlesRenderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Names.id("fornello")),
			(BlockEntityRendererProvider<it.riccos.mod.FD2.FornelloBE, it.riccos.mod.StoveRenderer.Stato>) it.riccos.mod.StoveRenderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Names.id("skillet")),
			(BlockEntityRendererProvider<it.riccos.mod.FD2.PadellaBE, it.riccos.mod.StoveRenderer.Stato>) it.riccos.mod.StoveRenderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Names.id("gruppetto")),
			(BlockEntityRendererProvider<it.riccos.mod.SmallPiles.BE, it.riccos.mod.SmallPileRenderer.Stato>) it.riccos.mod.SmallPileRenderer::new);
		Registry.register(reg, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Names.id("neve_dentro")),
			(BlockEntityRendererProvider<it.riccos.mod.Nature3.NeveBE, it.riccos.mod.SnowRenderer.Stato>) it.riccos.mod.SnowRenderer::new);
	}
}

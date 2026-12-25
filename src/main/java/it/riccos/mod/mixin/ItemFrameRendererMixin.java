package it.riccos.mod.mixin;

import it.riccos.mod.ColoredFrames;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.world.entity.decoration.ItemFrame;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cornici colorate: al posto del modello vanilla usa quello del colore scelto (non con le mappe). */
@Mixin(ItemFrameRenderer.class)
public abstract class ItemFrameRendererMixin {
	@Shadow @Final private BlockModelResolver blockModelResolver;

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/decoration/ItemFrame;Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;F)V", at = @At("TAIL"))
	private void riccos$colore(ItemFrame f, ItemFrameRenderState s, float pt, CallbackInfo ci) {
		if (s.isInvisible || s.mapId != null) return;
		Integer c = f.getAttached(ColoredFrames.COLORE);
		if (c == null || c < 1 || c > it.riccos.mod.ColoriDati.VANILLA + it.riccos.mod.ColoriDati.NOMI.length) return;
		blockModelResolver.update(s.frameModel, ColoredFrames.stato(c, s.isGlowFrame), ItemFrameRenderer.BLOCK_DISPLAY_CONTEXT);
	}
}

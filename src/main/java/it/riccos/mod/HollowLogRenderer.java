package it.riccos.mod;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

/** Disegna il blocco infilato nel tronco cavo, rimpicciolito al centro. */
public class HollowLogRenderer implements BlockEntityRenderer<HollowLogBlockEntity, HollowLogRenderer.Stato> {
	public static class Stato extends BlockEntityRenderState {
		public final BlockModelRenderState modello = new BlockModelRenderState();
	}

	private final BlockModelResolver resolver;

	public HollowLogRenderer(BlockEntityRendererProvider.Context ctx) {
		this.resolver = ctx.blockModelResolver();
	}

	@Override
	public Stato createRenderState() {
		return new Stato();
	}

	@Override
	public void extractRenderState(HollowLogBlockEntity be, Stato s, float pt, Vec3 cam, ModelFeatureRenderer.CrumblingOverlay crumb) {
		BlockEntityRenderState.extractBase(be, s, crumb);
		if (be.registerBlock().isAir()) s.modello.clear();
		else resolver.update(s.modello, be.registerBlock(), DisplayRenderer.BLOCK_DISPLAY_CONTEXT);
	}

	@Override
	public void submit(Stato s, PoseStack pose, SubmitNodeCollector out, CameraRenderState cam) {
		if (s.modello.isEmpty()) return;
		pose.pushPose();
		pose.translate(0.125, 0.125, 0.125);
		pose.scale(0.75F, 0.75F, 0.75F);
		s.modello.submit(pose, out, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		pose.popPose();
	}
}

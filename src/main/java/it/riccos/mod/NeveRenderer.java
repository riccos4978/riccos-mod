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

/** Disegna la pianta (o la staccionata) che sta dentro la neve. */
public class NeveRenderer implements BlockEntityRenderer<Natura3.NeveBE, NeveRenderer.Stato> {
	public static class Stato extends BlockEntityRenderState {
		public final BlockModelRenderState modello = new BlockModelRenderState();
		public boolean vuoto = true;
		public Vec3 spostamento = Vec3.ZERO;
	}

	private final BlockModelResolver resolver;

	public NeveRenderer(BlockEntityRendererProvider.Context ctx) {
		this.resolver = ctx.blockModelResolver();
	}

	/** Meno lontano dei 64 blocchi vanilla: sono tanti e da lontano non si vedono. */
	@Override
	public int getViewDistance() {
		return 40;
	}

	@Override
	public Stato createRenderState() {
		return new Stato();
	}

	@Override
	public void extractRenderState(Natura3.NeveBE be, Stato s, float pt, Vec3 cam, ModelFeatureRenderer.CrumblingOverlay crumb) {
		BlockEntityRenderState.extractBase(be, s, crumb);
		s.vuoto = be.dentro.isAir() || be.getBlockState().getValue(Natura3.Neve.PIANTA) > 0;
		if (s.vuoto) return;
		resolver.update(s.modello, be.dentro, DisplayRenderer.BLOCK_DISPLAY_CONTEXT);
		// come in Bedrock: la pianta resta dov'era, con lo stesso spostamento casuale di quando è fuori dalla neve
		s.spostamento = be.dentro.getOffset(be.getBlockPos());
	}

	@Override
	public void submit(Stato s, PoseStack pose, SubmitNodeCollector out, CameraRenderState cam) {
		if (s.vuoto) return;
		pose.pushPose();
		pose.translate(s.spostamento.x, s.spostamento.y, s.spostamento.z);
		s.modello.submit(pose, out, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		pose.popPose();
	}
}

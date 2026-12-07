package it.riccos.mod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

/** Mostra l'oggetto appoggiato sul tagliere da taglio. */
public class FDRenderer implements BlockEntityRenderer<FD.TagliereBE, FDRenderer.Stato> {
	public static class Stato extends BlockEntityRenderState {
		public final ItemStackRenderState item = new ItemStackRenderState();
		public float angolo;
	}

	private final ItemModelResolver resolver;

	public FDRenderer(BlockEntityRendererProvider.Context ctx) {
		this.resolver = ctx.itemModelResolver();
	}

	@Override
	public Stato createRenderState() {
		return new Stato();
	}

	@Override
	public void extractRenderState(FD.TagliereBE be, Stato s, float pt, Vec3 cam, ModelFeatureRenderer.CrumblingOverlay crumb) {
		BlockEntityRenderState.extractBase(be, s, crumb);
		s.angolo = -be.getBlockState().getValue(FD.TagliereBlock.FACING).toYRot();
		resolver.updateForTopItem(s.item, be.sopra, ItemDisplayContext.FIXED, be.getLevel(), null, 0);
	}

	@Override
	public void submit(Stato s, PoseStack pose, SubmitNodeCollector out, CameraRenderState cam) {
		if (s.item.isEmpty()) return;
		pose.pushPose();
		pose.translate(0.5, 0.08, 0.5);
		pose.mulPose(Axis.YP.rotationDegrees(s.angolo));
		pose.mulPose(Axis.XP.rotationDegrees(90));
		pose.scale(0.6F, 0.6F, 0.6F);
		s.item.submit(pose, out, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		pose.popPose();
	}
}

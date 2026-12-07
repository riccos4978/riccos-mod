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


/** Disegna le bottiglie appoggiate usando i modelli del blocco "bottiglia_modello". */
public class BottiglieRenderer implements BlockEntityRenderer<Bottiglie.BE, BottiglieRenderer.Stato> {
	public static class Stato extends BlockEntityRenderState {
		public final BlockModelRenderState[] modelli = new BlockModelRenderState[6];
		public int n;

		public Stato() {
			for (int i = 0; i < 6; i++) modelli[i] = new BlockModelRenderState();
		}
	}

	private static final float[][] POS = {{-5, -3.5F}, {0, -3.5F}, {5, -3.5F}, {-5, 3.5F}, {0, 3.5F}, {5, 3.5F}};
	private final BlockModelResolver resolver;

	public BottiglieRenderer(BlockEntityRendererProvider.Context ctx) {
		this.resolver = ctx.blockModelResolver();
	}

	@Override
	public Stato createRenderState() {
		return new Stato();
	}

	@Override
	public void extractRenderState(Bottiglie.BE be, Stato s, float pt, Vec3 cam, ModelFeatureRenderer.CrumblingOverlay crumb) {
		BlockEntityRenderState.extractBase(be, s, crumb);
		s.n = Math.min(6, be.bottiglie.size());
		for (int i = 0; i < s.n; i++)
			resolver.update(s.modelli[i], Bottiglie.MODELLO.defaultBlockState().setValue(Bottiglie.Modello.TIPO, Bottiglie.tipo(be.bottiglie.get(i))),
				DisplayRenderer.BLOCK_DISPLAY_CONTEXT);
	}

	@Override
	public void submit(Stato s, PoseStack pose, SubmitNodeCollector out, CameraRenderState cam) {
		for (int i = 0; i < s.n; i++) {
			pose.pushPose();
			pose.translate(POS[i][0] / 16F, 0, POS[i][1] / 16F);
			s.modelli[i].submit(pose, out, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			pose.popPose();
		}
	}
}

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
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Disegna le piante dentro al vaso da agricoltura e alla fioriera. */
public class Vasi2Renderer implements BlockEntityRenderer<Vasi2.BE, Vasi2Renderer.Stato> {
	public static class Stato extends BlockEntityRenderState {
		public final BlockModelRenderState[] modelli = {new BlockModelRenderState(), new BlockModelRenderState(), new BlockModelRenderState()};
		public int n;
		public boolean agricolo, lungoX;
		public float mx, mz;
		public final boolean[] tappeto = new boolean[3];
	}

	private final BlockModelResolver resolver;

	public Vasi2Renderer(BlockEntityRendererProvider.Context ctx) {
		this.resolver = ctx.blockModelResolver();
	}

	@Override
	public Stato createRenderState() {
		return new Stato();
	}

	@Override
	public void extractRenderState(Vasi2.BE be, Stato s, float pt, Vec3 cam, ModelFeatureRenderer.CrumblingOverlay crumb) {
		BlockEntityRenderState.extractBase(be, s, crumb);
		BlockState b = be.getBlockState();
		s.agricolo = b.getBlock() instanceof Vasi2.Vaso v && v.agricolo;
		s.lungoX = b.hasProperty(Vasi2.Vaso.FACING) && b.getValue(Vasi2.Vaso.FACING).getAxis() == Direction.Axis.Z;
		if (b.hasProperty(Vasi2.Vaso.FACING)) {
			Direction d = b.getValue(Vasi2.Vaso.FACING);
			s.mx = -d.getStepX() * 5F / 16F;
			s.mz = -d.getStepZ() * 5F / 16F;
		}
		s.n = 0;
		for (int i = 0; i < Math.min(3, be.piante.size()); i++) {
			BlockState st = be.stato(i);
			if (st == null) continue;
			s.tappeto[s.n] = st.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.FLOWER_AMOUNT);
			resolver.update(s.modelli[s.n++], st, DisplayRenderer.BLOCK_DISPLAY_CONTEXT);
		}
	}

	@Override
	public void submit(Stato s, PoseStack pose, SubmitNodeCollector out, CameraRenderState cam) {
		for (int i = 0; i < s.n; i++) {
			pose.pushPose();
			if (s.agricolo) {
				pose.translate(0.5F, 7F / 16F, 0.5F);
				pose.scale(0.85F, 0.85F, 0.85F);
			} else {
				// con tre fiori stanno più stretti e un po' più piccoli
				float o = (s.n == 3 ? (i - 1) * 5F : (i == 0 ? -4F : 4F)) / 16F;
				pose.translate(0.5F + s.mx + (s.lungoX ? o : 0), 5F / 16F, 0.5F + s.mz + (s.lungoX ? 0 : o));
				float k = s.n == 3 ? (s.tappeto[i] ? 0.36F : 0.5F) : (s.tappeto[i] ? 0.45F : 0.6F);
				pose.scale(k, s.tappeto[i] ? 1F : k, k);
			}
			pose.translate(-0.5F, 0, -0.5F);
			s.modelli[i].submit(pose, out, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			pose.popPose();
		}
	}
}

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
public class Vases2Renderer implements BlockEntityRenderer<Vases2.BE, Vases2Renderer.Stato> {
	public static class Stato extends BlockEntityRenderState {
		public final BlockModelRenderState[] modelli = {new BlockModelRenderState(), new BlockModelRenderState(), new BlockModelRenderState(), new BlockModelRenderState()};
		public int n;
		public boolean agricolo, lungoX, alta, piantine, ninfea;
		public final BlockModelRenderState sopra = new BlockModelRenderState();
		public float mx, mz;
		public final boolean[] tappeto = new boolean[4];
	}

	private final BlockModelResolver resolver;

	public Vases2Renderer(BlockEntityRendererProvider.Context ctx) {
		this.resolver = ctx.blockModelResolver();
	}

	@Override
	public Stato createRenderState() {
		return new Stato();
	}

	@Override
	public void extractRenderState(Vases2.BE be, Stato s, float pt, Vec3 cam, ModelFeatureRenderer.CrumblingOverlay crumb) {
		BlockEntityRenderState.extractBase(be, s, crumb);
		BlockState b = be.getBlockState();
		s.agricolo = b.getBlock() instanceof Vases2.Vaso v && v.agricolo;
		s.lungoX = b.hasProperty(Vases2.Vaso.FACING) && b.getValue(Vases2.Vaso.FACING).getAxis() == Direction.Axis.Z;
		if (b.hasProperty(Vases2.Vaso.FACING)) {
			Direction d = b.getValue(Vases2.Vaso.FACING);
			s.mx = -d.getStepX() * 5F / 16F;
			s.mz = -d.getStepZ() * 5F / 16F;
		}
		s.n = 0;
		s.alta = s.agricolo && be.alta();
		s.ninfea = s.agricolo && be.ninfea();
		s.piantine = s.agricolo && be.coltura() == null && !s.ninfea;
		if (s.alta) resolver.update(s.sopra, be.stato(0).setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), DisplayRenderer.BLOCK_DISPLAY_CONTEXT);
		for (int i = 0; i < Math.min(4, be.piante.size()); i++) {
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
			if (s.ninfea) {
				// ninfea a galla sull'acqua del vaso
				pose.translate(0.5F, 6F / 16F, 0.5F);
				pose.scale(0.75F, 1F, 0.75F);
			} else if (s.alta) {
				pose.translate(0.5F, 7F / 16F, 0.5F);
				pose.scale(0.8F, 0.8F, 0.8F);
				pose.translate(-0.5F, 0, -0.5F);
				s.modelli[0].submit(pose, out, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				pose.translate(0, 1, 0);
				s.sopra.submit(pose, out, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				pose.popPose();
				break;
			} else if (s.piantine) {
				// fino a 4 piantine, una per angolo (una sola sta al centro)
				float ox = s.n == 1 ? 0 : ((i & 1) == 0 ? -3.5F : 3.5F) / 16F, oz = s.n == 1 ? 0 : (s.n == 2 ? 0 : (i < 2 ? -3.5F : 3.5F) / 16F);
				if (s.n == 3 && i == 2) ox = 0;
				pose.translate(0.5F + ox, 7F / 16F, 0.5F + oz);
				float k = s.n == 1 ? 0.75F : 0.5F;
				pose.scale(k, k, k);
			} else if (s.agricolo) {
				pose.translate(0.5F, 7F / 16F, 0.5F);
				pose.scale(0.85F, 0.85F, 0.85F);
			} else {
				// con tre fiori stanno più stretti e un po' più piccoli
				float o = (s.n == 3 ? (i - 1) * 5F : (i == 0 ? -4F : 4F)) / 16F;
				pose.translate(0.5F + s.mx + (s.lungoX ? o : 0), 5F / 16F, 0.5F + s.mz + (s.lungoX ? 0 : o));
				float k = s.n == 3 ? 0.5F : 0.6F;
				pose.scale(k, k, k);
			}
			pose.translate(-0.5F, 0, -0.5F);
			s.modelli[i].submit(pose, out, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			pose.popPose();
		}
	}
}

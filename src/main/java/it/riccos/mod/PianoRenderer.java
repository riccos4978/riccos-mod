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
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** Cibo che cuoce sul fornello (6 posti) o nella padella (1 pila). */
public class PianoRenderer<T extends FD2.Piano> implements BlockEntityRenderer<T, PianoRenderer.Stato> {
	public static class Stato extends BlockEntityRenderState {
		public final ItemStackRenderState[] item = new ItemStackRenderState[6];
		public int n;
		public float angolo;
		public boolean padella;

		public Stato() {
			for (int i = 0; i < 6; i++) item[i] = new ItemStackRenderState();
		}
	}

	private final ItemModelResolver resolver;

	public PianoRenderer(BlockEntityRendererProvider.Context ctx) {
		this.resolver = ctx.itemModelResolver();
	}

	@Override
	public Stato createRenderState() {
		return new Stato();
	}

	@Override
	public void extractRenderState(T be, Stato s, float pt, Vec3 cam, ModelFeatureRenderer.CrumblingOverlay crumb) {
		BlockEntityRenderState.extractBase(be, s, crumb);
		var bs = be.getBlockState();
		Direction f = bs.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? bs.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH;
		s.angolo = -f.toYRot();
		s.padella = be instanceof FD2.PadellaBE;
		s.n = be.oggetti.size();
		for (int i = 0; i < s.n; i++) resolver.updateForTopItem(s.item[i], be.oggetti.get(i), ItemDisplayContext.FIXED, be.getLevel(), null, i);
	}

	@Override
	public void submit(Stato s, PoseStack pose, SubmitNodeCollector out, CameraRenderState cam) {
		for (int i = 0; i < s.n; i++) {
			if (s.item[i].isEmpty()) continue;
			pose.pushPose();
			pose.translate(0.5, 0, 0.5);
			pose.rotateDegrees(Axis.YP, s.angolo);
			if (s.padella) {
				pose.translate(0, 0.08, 0);
				pose.rotateDegrees(Axis.XP, 90);
				pose.scale(0.5F, 0.5F, 0.5F);
			} else {
				float x = (i % 3 - 1) * 0.3F, z = (i / 3 - 0.5F) * 0.4F;
				pose.translate(x, 1.02, z);
				pose.rotateDegrees(Axis.XP, 90);
				pose.scale(0.3F, 0.3F, 0.3F);
			}
			s.item[i].submit(pose, out, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			pose.popPose();
		}
	}
}

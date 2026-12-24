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

/** Disegna i pezzi del gruppetto: il pavimento intero e gli oggetti spostati nel loro quarto di blocco. */
public class SmallPileRenderer implements BlockEntityRenderer<SmallPiles.BE, SmallPileRenderer.Stato> {
	public static class Stato extends BlockEntityRenderState {
		public final BlockModelRenderState[] modelli = new BlockModelRenderState[5];
		public final boolean[] pieno = new boolean[5];
		public final boolean[] sposta = new boolean[5];

		public Stato() {
			for (int i = 0; i < 5; i++) modelli[i] = new BlockModelRenderState();
		}
	}

	private final BlockModelResolver resolver;

	public SmallPileRenderer(BlockEntityRendererProvider.Context ctx) {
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
	public void extractRenderState(SmallPiles.BE be, Stato s, float pt, Vec3 cam, ModelFeatureRenderer.CrumblingOverlay crumb) {
		BlockEntityRenderState.extractBase(be, s, crumb);
		for (int i = 0; i < 5; i++) {
			var st = i == 4 ? be.pavimento : be.oggetti[i];
			s.pieno[i] = !st.isAir();
			s.sposta[i] = SmallPiles.daSpostare(st);
			if (s.pieno[i]) resolver.update(s.modelli[i], SmallPiles.daDisegnare(st), DisplayRenderer.BLOCK_DISPLAY_CONTEXT);
		}
	}

	@Override
	public void submit(Stato s, PoseStack pose, SubmitNodeCollector out, CameraRenderState cam) {
		for (int i = 0; i < 5; i++) {
			if (!s.pieno[i]) continue;
			pose.pushPose();
			if (i < 4 && s.sposta[i]) pose.translate(SmallPiles.dx(i), 0, SmallPiles.dz(i));
			s.modelli[i].submit(pose, out, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			pose.popPose();
		}
	}
}

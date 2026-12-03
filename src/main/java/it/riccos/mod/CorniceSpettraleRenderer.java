package it.riccos.mod;

import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.core.BlockPos;

/** Disegna la cornice spettrale col suo modello violaceo (solo quando è vuota). */
public class CorniceSpettraleRenderer extends ItemFrameRenderer<CorniceSpettrale> {
	private final BlockModelResolver modelli;

	public CorniceSpettraleRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
		this.modelli = ctx.getBlockModelResolver();
	}

	@Override
	public void extractRenderState(CorniceSpettrale cornice, ItemFrameRenderState state, float partialTick) {
		super.extractRenderState(cornice, state, partialTick);
		state.isGlowFrame = cornice.luminosa();
		if (!state.isInvisible) {
			modelli.update(state.frameModel,
				RiccosMod.MODELLO_CORNICE.defaultBlockState().setValue(ModelloCorniceBlock.LUMINOSA, cornice.luminosa()),
				BlockDisplayContext.create());
		}
	}

	@Override
	protected int getBlockLightLevel(CorniceSpettrale cornice, BlockPos pos) {
		int base = super.getBlockLightLevel(cornice, pos);
		return cornice.luminosa() ? Math.max(5, base) : base;
	}
}

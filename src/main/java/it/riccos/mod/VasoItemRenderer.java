package it.riccos.mod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.DecoratedPotRenderer;
import net.minecraft.client.renderer.special.DecoratedPotSpecialRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.level.block.entity.PotDecorations;

/** Item dei vasi colorati: disegnato come il blocco (colore + cocci). Tipo "riccos:vaso". */
public class VasoItemRenderer extends DecoratedPotSpecialRenderer {
	private final String colore;

	public VasoItemRenderer(DecoratedPotRenderer pot, String colore) {
		super(pot);
		this.colore = colore;
	}

	@Override
	public void submit(PotDecorations dec, PoseStack ps, SubmitNodeCollector c, int light, int overlay, boolean glint, int outline) {
		VasoRender.colore = colore;
		try {
			super.submit(dec, ps, c, light, overlay, glint, outline);
		} finally {
			VasoRender.colore = null;
		}
	}

	public record Unbaked(String colore) implements SpecialModelRenderer.Unbaked<PotDecorations> {
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Codec.STRING.fieldOf("colore").forGetter(Unbaked::colore)).apply(i, Unbaked::new));

		@Override
		public SpecialModelRenderer<PotDecorations> bake(SpecialModelRenderer.BakingContext ctx) {
			return new VasoItemRenderer(new DecoratedPotRenderer(ctx), colore);
		}

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}
	}
}

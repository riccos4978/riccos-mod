package it.riccos.mod;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.ArmorStand;

/** Manichino con il modello a giocatore e la texture del Target Dummy di Nekoma's Fixed Minecraft (MIT).
 * Usa uno stato "umanoide" e non quello del giocatore, altrimenti il gioco lo disegna con la skin di Steve. */
public class ManichinoRenderer extends LivingEntityRenderer<ArmorStand, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("riccos", "manichino"), "main");
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("riccos", "textures/entity/manichino.png");

	public ManichinoRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new HumanoidModel<>(ctx.bakeLayer(LAYER)), 0.0F);
	}

	@Override
	public HumanoidRenderState createRenderState() {
		return new HumanoidRenderState();
	}

	@Override
	public Identifier getTextureLocation(HumanoidRenderState s) {
		return TEXTURE;
	}

	@Override
	protected boolean shouldShowName(ArmorStand e, double d) {
		return e.isCustomNameVisible() && e.hasCustomName();
	}
}

package it.riccos.mod;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.ArmorStand;

/** Manichino con il modello e la texture del Target Dummy di Nekoma's Fixed Minecraft (MIT). */
public class ManichinoRenderer extends LivingEntityRenderer<ArmorStand, AvatarRenderState, PlayerModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("riccos", "manichino"), "main");
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("riccos", "textures/entity/manichino.png");

	public ManichinoRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new PlayerModel(ctx.bakeLayer(LAYER), false), 0.0F);
	}

	@Override
	public AvatarRenderState createRenderState() {
		return new AvatarRenderState();
	}

	@Override
	public Identifier getTextureLocation(AvatarRenderState s) {
		return TEXTURE;
	}
}

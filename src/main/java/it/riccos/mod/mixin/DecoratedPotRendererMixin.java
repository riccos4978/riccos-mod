package it.riccos.mod.mixin;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.mojang.blaze3d.vertex.PoseStack;
import it.riccos.mod.ColoreVaso;
import it.riccos.mod.VasoBlock;
import it.riccos.mod.VasoRender;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.DecoratedPotRenderer;
import net.minecraft.client.renderer.blockentity.state.DecoratedPotRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** I vasi colorati usano le texture riccos:entity/decorated_pot/<colore>/..., cocci compresi. */
@Mixin(DecoratedPotRenderer.class)
public abstract class DecoratedPotRendererMixin {
	@Shadow
	@Final
	private SpriteGetter sprites;

	@Unique
	private final Map<Identifier, DecoratedPotRenderer.SideSprite> riccos$cache = new HashMap<>();

	@Unique
	private static Identifier riccos$tex(String nome) {
		return Identifier.fromNamespaceAndPath("riccos", "entity/decorated_pot/" + VasoRender.colore + "/" + nome);
	}

	@Unique
	private static net.minecraft.client.renderer.block.BlockModelResolver riccos$resolver;

	@Inject(method = "extractRenderState(Lnet/minecraft/world/level/block/entity/DecoratedPotBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/DecoratedPotRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V", at = @At("TAIL"))
	private void riccos$leggiColore(DecoratedPotBlockEntity be, DecoratedPotRenderState st, float pt, Vec3 cam, ModelFeatureRenderer.CrumblingOverlay o, CallbackInfo ci) {
		((ColoreVaso) st).riccos$setColore(VasoBlock.colore(be.getBlockState()));
		it.riccos.mod.FioreRenderState fr = (it.riccos.mod.FioreRenderState) st;
		net.minecraft.world.level.block.state.BlockState fiore = ((it.riccos.mod.Natura3.FioreVaso) be).riccos$fiore();
		fr.riccos$setHaFiore(fiore != null);
		if (fiore == null) return;
		if (riccos$resolver == null) riccos$resolver = new net.minecraft.client.renderer.block.BlockModelResolver(net.minecraft.client.Minecraft.getInstance().getModelManager());
		riccos$resolver.update(fr.riccos$basso(), fiore, net.minecraft.client.renderer.entity.DisplayRenderer.BLOCK_DISPLAY_CONTEXT);
		riccos$resolver.update(fr.riccos$alto(), fiore.setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER),
			net.minecraft.client.renderer.entity.DisplayRenderer.BLOCK_DISPLAY_CONTEXT);
	}

	/** Il fiore alto esce centrato dal collo del vaso: la metà di sotto resta nascosta dentro. */
	@Inject(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/DecoratedPotRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("TAIL"))
	private void riccos$fiore(DecoratedPotRenderState st, PoseStack ps, SubmitNodeCollector c, CameraRenderState cam, CallbackInfo ci) {
		it.riccos.mod.FioreRenderState fr = (it.riccos.mod.FioreRenderState) st;
		if (!fr.riccos$haFiore()) return;
		// metà di sotto stretta, dentro il collo del vaso; metà di sopra più larga, fuori dal vaso
		ps.pushPose();
		ps.translate(0.5F, 0.32F, 0.5F);
		ps.scale(0.5F, 0.93F, 0.5F);
		ps.translate(-0.5F, 0F, -0.5F);
		fr.riccos$basso().submit(ps, c, st.lightCoords, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
		ps.popPose();
		ps.pushPose();
		ps.translate(0.5F, 0.32F + 0.93F, 0.5F);
		ps.scale(0.85F, 0.93F, 0.85F);
		ps.translate(-0.5F, 0F, -0.5F);
		fr.riccos$alto().submit(ps, c, st.lightCoords, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
		ps.popPose();
	}

	@Inject(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/DecoratedPotRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"))
	private void riccos$inizio(DecoratedPotRenderState st, PoseStack ps, SubmitNodeCollector c, CameraRenderState cam, CallbackInfo ci) {
		VasoRender.colore = ((ColoreVaso) st).riccos$colore();
	}

	@Inject(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/DecoratedPotRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("RETURN"))
	private void riccos$fine(DecoratedPotRenderState st, PoseStack ps, SubmitNodeCollector c, CameraRenderState cam, CallbackInfo ci) {
		VasoRender.colore = null;
	}

	@Redirect(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IILnet/minecraft/world/level/block/entity/PotDecorations;I)V",
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/Sheets;DECORATED_POT_BASE:Lnet/minecraft/client/resources/model/sprite/SpriteId;", opcode = Opcodes.GETSTATIC))
	private SpriteId riccos$base() {
		if (VasoRender.colore == null) return Sheets.DECORATED_POT_BASE;
		return new SpriteId(Sheets.DECORATED_POT_SHEET, riccos$tex("decorated_pot_base"));
	}

	@Inject(method = "getSideSprite", at = @At("HEAD"), cancellable = true)
	private void riccos$lato(Optional<? extends ItemInstance> item, CallbackInfoReturnable<DecoratedPotRenderer.SideSprite> cir) {
		if (VasoRender.colore == null) return;
		String nome = "decorated_pot_side";
		if (item.isPresent()) {
			Holder<DecoratedPotPattern> p = item.get().get(DataComponents.PROVIDES_POTTERY_PATTERN);
			if (p != null) nome = p.value().assetId().getPath();
		}
		Identifier id = riccos$tex(nome);
		cir.setReturnValue(riccos$cache.computeIfAbsent(id, i -> DecoratedPotRenderer.SideSprite.create(sprites, new SpriteId(Sheets.DECORATED_POT_SHEET, i))));
	}
}

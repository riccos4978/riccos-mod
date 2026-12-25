package it.riccos.mod.mixin;

import it.riccos.mod.Natale;
import net.minecraft.client.renderer.SpriteMapper;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** A Natale anche gli oggetti chest di rame, ender chest e shulker (e le shulker piazzate) usano le texture regalo. */
@Mixin(targets = {"net.minecraft.client.renderer.special.ChestSpecialRenderer$Unbaked", "net.minecraft.client.renderer.special.ShulkerBoxSpecialRenderer$Unbaked"})
public class XmasItemMixin {
	@ModifyArg(method = "bake", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SpriteMapper;apply(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/resources/model/sprite/SpriteId;"))
	private Identifier riccos$regalo(Identifier texture) {
		return Natale.regalo(texture);
	}
}

package it.riccos.mod.mixin;

import net.minecraft.world.item.crafting.BannerDuplicateRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Copia degli stendardi: accetta anche quelli con 7 e 8 motivi. */
@Mixin(BannerDuplicateRecipe.class)
public class BannerDuplicateLimitMixin {
	@ModifyConstant(method = {"matches", "assemble"}, constant = @Constant(intValue = 6))
	private int riccos$limite(int vecchio) {
		return 8;
	}
}

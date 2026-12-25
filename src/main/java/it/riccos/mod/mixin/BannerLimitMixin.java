package it.riccos.mod.mixin;

import net.minecraft.world.inventory.LoomMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Telaio: si possono mettere 8 motivi su uno stendardo invece di 6. */
@Mixin(LoomMenu.class)
public class BannerLimitMixin {
	@ModifyConstant(method = "slotsChanged", constant = @Constant(intValue = 6))
	private int riccos$limite(int vecchio) {
		return 8;
	}
}

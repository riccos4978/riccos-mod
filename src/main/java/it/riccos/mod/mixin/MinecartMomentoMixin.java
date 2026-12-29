package it.riccos.mod.mixin;

import net.minecraft.world.entity.vehicle.minecart.OldMinecartBehavior;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Sui binari anche il carrello vuoto tiene lo slancio (il vanilla gli toglie il 4% a ogni tick, a quello con qualcuno sopra lo 0,3%). */
@Mixin(OldMinecartBehavior.class)
public abstract class MinecartMomentoMixin {
	@ModifyConstant(method = "getSlowdownFactor", constant = @Constant(doubleValue = 0.96))
	private double riccos$vuoto(double v) {
		return 0.99;
	}
}

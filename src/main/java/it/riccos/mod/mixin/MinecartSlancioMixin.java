package it.riccos.mod.mixin;

import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Fuori dai binari il carrello scivola e rallenta piano, invece di inchiodare (il vanilla dimezza la velocità a ogni tick). */
@Mixin(AbstractMinecart.class)
public abstract class MinecartSlancioMixin {
	@ModifyConstant(method = "comeOffTrack", constant = @Constant(doubleValue = 0.5))
	private double riccos$scivola(double v) {
		return 0.9;
	}
}

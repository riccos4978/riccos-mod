package it.riccos.mod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Il sale vicino impedisce a neve e ghiaccio di formarsi. */
@Mixin(Biome.class)
public abstract class BiomeMixin {
	@Inject(method = "shouldSnow", at = @At("RETURN"), cancellable = true)
	private void riccos$neve(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && level instanceof ServerLevel s && it.riccos.mod.Sale.vicino(s, pos)) cir.setReturnValue(false);
	}

	@Inject(method = "shouldFreeze(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Z)Z", at = @At("RETURN"), cancellable = true)
	private void riccos$ghiaccio(LevelReader level, BlockPos pos, boolean bordi, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && level instanceof ServerLevel s && it.riccos.mod.Sale.vicino(s, pos)) cir.setReturnValue(false);
	}
}

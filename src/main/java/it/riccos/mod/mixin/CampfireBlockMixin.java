package it.riccos.mod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Con la pentola sopra, il fumo del falò lo fa uscire la pentola dalla sua cima. */
@Mixin(CampfireBlock.class)
public abstract class CampfireBlockMixin {
	@Inject(method = "makeParticles", at = @At("HEAD"), cancellable = true)
	private static void riccos$sottoPentola(Level level, BlockPos pos, boolean segnale, boolean extra, CallbackInfo ci) {
		if (level.getBlockState(pos.above()).getBlock() instanceof it.riccos.mod.Kitchen.PentolaBlock) ci.cancel();
	}
}

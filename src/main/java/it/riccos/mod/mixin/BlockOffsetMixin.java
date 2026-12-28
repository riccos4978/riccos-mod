package it.riccos.mod.mixin;

import it.riccos.mod.FioriCentrati;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Un fiore piazzato col tasto shift non si sposta a caso nel blocco. */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockOffsetMixin {
	@Inject(method = "getOffset", at = @At("HEAD"), cancellable = true)
	private void riccos$centrato(BlockPos pos, CallbackInfoReturnable<Vec3> cir) {
		BlockState s = (BlockState) (Object) this;
		if (s.hasProperty(FioriCentrati.CENTRATO) && s.getValue(FioriCentrati.CENTRATO)) cir.setReturnValue(Vec3.ZERO);
	}
}

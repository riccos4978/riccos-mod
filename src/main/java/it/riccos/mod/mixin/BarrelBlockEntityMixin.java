package it.riccos.mod.mixin;

import it.riccos.mod.BarileDispensaBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Alla chiusura del barile da dispensa aggiorna la texture in base al contenuto. */
@Mixin(BarrelBlockEntity.class)
public abstract class BarrelBlockEntityMixin {
	@Inject(method = "updateBlockState", at = @At("TAIL"))
	private void riccos$contenuto(BlockState state, boolean open, CallbackInfo ci) {
		BarrelBlockEntity be = (BarrelBlockEntity) (Object) this;
		if (open || be.getLevel() == null) return;
		BlockState s = be.getLevel().getBlockState(be.getBlockPos());
		if (!(s.getBlock() instanceof BarileDispensaBlock)) return;
		int c = BarileDispensaBlock.calcola(be);
		if (s.getValue(BarileDispensaBlock.CONTENUTO) != c) be.getLevel().setBlock(be.getBlockPos(), s.setValue(BarileDispensaBlock.CONTENUTO, c), 3);
	}
}

package it.riccos.mod.mixin;

import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Le librerie cesellate nei legni della mod usano il blocco-entità della libreria vanilla. */
@Mixin(BlockEntityType.class)
public abstract class BlockEntityTypeMixin {
	@Inject(method = "isValid", at = @At("HEAD"), cancellable = true)
	private void riccos$librerie(BlockState s, CallbackInfoReturnable<Boolean> cir) {
		if (s.getBlock() instanceof ChiseledBookShelfBlock && "chiseled_bookshelf".equals(net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey((BlockEntityType<?>) (Object) this).getPath())) cir.setReturnValue(true);
	}
}

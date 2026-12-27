package it.riccos.mod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Dall'alveare il miele non si prende più (né bottiglia né barattolo): solo i favi con le cesoie. */
@Mixin(BeehiveBlock.class)
public abstract class BeehiveBlockMixin {
	@Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
	private void riccos$soloCesoie(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit,
			CallbackInfoReturnable<InteractionResult> cir) {
		if (st.is(Items.GLASS_BOTTLE) || st.is(it.riccos.mod.Honey.vuoto())) cir.setReturnValue(InteractionResult.TRY_WITH_EMPTY_HAND);
	}
}

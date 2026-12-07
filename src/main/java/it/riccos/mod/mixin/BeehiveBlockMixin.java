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

/** Il miele si raccoglie solo col barattolo vuoto (niente più bottiglie di miele). */
@Mixin(BeehiveBlock.class)
public abstract class BeehiveBlockMixin {
	@Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
	private void riccos$barattolo(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit,
			CallbackInfoReturnable<InteractionResult> cir) {
		if (st.is(Items.GLASS_BOTTLE)) {
			cir.setReturnValue(InteractionResult.TRY_WITH_EMPTY_HAND);
			return;
		}
		if (!st.is(it.riccos.mod.Miele.vuoto()) || s.getValue(BeehiveBlock.HONEY_LEVEL) < 5) return;
		if (!level.isClientSide()) {
			it.riccos.mod.Miele.raccogli(level, s, pos, player);
			ItemStack pieno = new ItemStack(it.riccos.mod.RiccosMod.BARATTOLO_MIELE_ITEM);
			if (!player.isCreative()) st.shrink(1);
			if (!player.getInventory().add(pieno)) net.minecraft.world.level.block.Block.popResource(level, pos, pieno);
		}
		cir.setReturnValue(InteractionResult.SUCCESS);
	}
}

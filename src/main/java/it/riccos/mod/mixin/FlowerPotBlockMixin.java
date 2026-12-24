package it.riccos.mod.mixin;

import it.riccos.mod.FlowerPots;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tutti i vasi da fiori hanno un colore (0 = normale) che resta quando pianti, togli o la pianta cambia. */
@Mixin(FlowerPotBlock.class)
public abstract class FlowerPotBlockMixin extends Block {
	private FlowerPotBlockMixin(Properties props) {
		super(props);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FlowerPots.COLORE);
	}

	@Redirect(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
	private boolean riccos$pianta(Level level, BlockPos pos, BlockState nuovo, ItemStack stack, BlockState vecchio, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
		return level.setBlockAndUpdate(pos, FlowerPots.copia(vecchio, nuovo));
	}

	@Redirect(method = "useWithoutItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
	private boolean riccos$togli(Level level, BlockPos pos, BlockState nuovo, BlockState vecchio, Level l, BlockPos p, Player pl, BlockHitResult hit) {
		return level.setBlockAndUpdate(pos, FlowerPots.copia(vecchio, nuovo));
	}

	@Redirect(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
	private boolean riccos$cambia(ServerLevel level, BlockPos pos, BlockState nuovo, BlockState vecchio, ServerLevel l, BlockPos p, RandomSource r) {
		return level.setBlockAndUpdate(pos, FlowerPots.copia(vecchio, nuovo));
	}

	@Inject(method = "opposite", at = @At("RETURN"), cancellable = true)
	private void riccos$opposto(BlockState vecchio, CallbackInfoReturnable<BlockState> cir) {
		cir.setReturnValue(FlowerPots.copia(vecchio, cir.getReturnValue()));
	}

	/** Pick block su un vaso colorato vuoto: dà il vaso colorato. */
	@Inject(method = "getCloneItemStack", at = @At("HEAD"), cancellable = true)
	private void riccos$clona(LevelReader level, BlockPos pos, BlockState state, boolean data, CallbackInfoReturnable<ItemStack> cir) {
		int c = state.getValue(FlowerPots.COLORE);
		if (c > 0 && ((FlowerPotBlock) (Object) this).getPotted() == Blocks.AIR) cir.setReturnValue(new ItemStack(FlowerPots.ITEM[c - 1]));
	}
}

package it.riccos.mod.mixin;

import it.riccos.mod.CandleHolderBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static it.riccos.mod.Lanterns.MURO;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Le lanterne vanilla si possono appendere al muro: stesso blocco, modello col braccetto. */
@Mixin(LanternBlock.class)
public abstract class LanternBlockMixin extends Block {
	protected LanternBlockMixin(Properties props) {
		super(props);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void riccos$statoBase(Properties props, CallbackInfo ci) {
		registerDefaultState(defaultBlockState().setValue(MURO, false).setValue(HORIZONTAL_FACING, Direction.NORTH));
	}

	@Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
	private void riccos$proprieta(StateDefinition.Builder<Block, BlockState> b, CallbackInfo ci) {
		b.add(MURO, HORIZONTAL_FACING);
	}

	@Inject(method = "getStateForPlacement", at = @At("HEAD"), cancellable = true)
	private void riccos$piazzaAMuro(BlockPlaceContext ctx, CallbackInfoReturnable<BlockState> cir) {
		if (!it.riccos.mod.Config.lanterneAMuro) return;
		Direction face = ctx.getClickedFace();
		if (face.getAxis().isHorizontal() && CandleHolderBlock.wallHolds(ctx.getLevel(), ctx.getClickedPos(), face)) {
			boolean acqua = ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER;
			cir.setReturnValue(defaultBlockState().setValue(MURO, true).setValue(HORIZONTAL_FACING, face)
				.setValue(LanternBlock.HANGING, false).setValue(BlockStateProperties.WATERLOGGED, acqua));
		}
	}

	@Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
	private void riccos$reggeMuro(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (state.getValue(MURO)) cir.setReturnValue(CandleHolderBlock.wallHolds(level, pos, state.getValue(HORIZONTAL_FACING)));
	}

	@Inject(method = "updateShape", at = @At("HEAD"), cancellable = true)
	private void riccos$cadeSenzaMuro(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir,
			BlockPos nPos, BlockState nState, RandomSource random, CallbackInfoReturnable<BlockState> cir) {
		if (state.getValue(MURO) && dir == state.getValue(HORIZONTAL_FACING).getOpposite()
				&& !CandleHolderBlock.wallHolds(level, pos, state.getValue(HORIZONTAL_FACING))) {
			cir.setReturnValue(Blocks.AIR.defaultBlockState());
		}
	}

	@Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
	private void riccos$formaMuro(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx, CallbackInfoReturnable<VoxelShape> cir) {
		if (state.getValue(MURO)) {
			Direction f = state.getValue(HORIZONTAL_FACING);
			cir.setReturnValue(it.riccos.mod.Forme.di(state, st -> Shapes.or(CandleHolderBlock.box(f, 5, 2, 5, 11, 11, 11), CandleHolderBlock.box(f, 7, 11, 7, 9, 15, 16))));
		}
	}
}

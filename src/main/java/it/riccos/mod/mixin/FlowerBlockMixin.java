package it.riccos.mod.mixin;

import it.riccos.mod.FioriCentrati;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tutti i fiori (vanilla e della mod) hanno "centered": col tasto shift si piazzano al centro del blocco. */
@Mixin(FlowerBlock.class)
public abstract class FlowerBlockMixin extends VegetationBlock {
	protected FlowerBlockMixin(Properties p) {
		super(p);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		super.createBlockStateDefinition(b);
		b.add(FioriCentrati.CENTRATO);
	}

	@Inject(method = "<init>*", at = @At("TAIL"))
	private void riccos$nonCentrato(CallbackInfo ci) {
		// qualche sottoclasse rifà gli stati senza chiamare super: lì il fiore resta come prima
		if (defaultBlockState().hasProperty(FioriCentrati.CENTRATO)) registerDefaultState(defaultBlockState().setValue(FioriCentrati.CENTRATO, false));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockState s = super.getStateForPlacement(ctx);
		if (s != null && s.hasProperty(FioriCentrati.CENTRATO) && ctx.getPlayer() != null && ctx.getPlayer().isShiftKeyDown()) s = s.setValue(FioriCentrati.CENTRATO, true);
		return s;
	}
}

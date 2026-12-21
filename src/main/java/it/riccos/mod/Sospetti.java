package it.riccos.mod;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** End stone sospetta e terra sospetta: come la sabbia sospetta, ma non cadono. */
public final class Sospetti {
	private Sospetti() {
	}

	/** Blocco sospetto senza gravità: si spazzola come la sabbia sospetta. */
	public static class Fermo extends BrushableBlock {
		public Fermo(Block diventa, SoundEvent suono, SoundEvent fine, Properties p) {
			super(diventa, suono, fine, p);
		}

		@Override
		public void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
			// solo il "reset" della spazzolata, niente caduta
			if (l.getBlockEntity(p) instanceof BrushableBlockEntity be) be.checkReset(l);
		}

		@Override
		public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
		}
	}

	public static void registra() {
		Block end = Fango.blocco("suspicious_end_stone", p -> new Fermo(Blocks.END_STONE, SoundEvents.BRUSH_GRAVEL, SoundEvents.BRUSH_GRAVEL_COMPLETED, p), Blocks.SUSPICIOUS_GRAVEL);
		Block terra = Fango.blocco("suspicious_dirt", p -> new Fermo(Blocks.DIRT, SoundEvents.BRUSH_GRAVEL, SoundEvents.BRUSH_GRAVEL_COMPLETED, p), Blocks.SUSPICIOUS_GRAVEL);
		// blocchi del gallinaccio gigante (per ora solo da costruire)
		Fango.blocco("chanterelle_block", net.minecraft.world.level.block.HugeMushroomBlock::new, Blocks.BROWN_MUSHROOM_BLOCK);
		Fango.blocco("chanterelle_stem", net.minecraft.world.level.block.HugeMushroomBlock::new, Blocks.MUSHROOM_STEM);
		((FabricBlockEntityType) BlockEntityTypes.BRUSHABLE_BLOCK).addValidBlock(end);
		((FabricBlockEntityType) BlockEntityTypes.BRUSHABLE_BLOCK).addValidBlock(terra);
	}
}

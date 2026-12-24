package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Vaso decorato colorato: è un vaso decorato vero (tiene roba e cocci),
 * il renderer usa le texture colorate al posto di quelle normali.
 */
public class VasoBlock extends DecoratedPotBlock {
	public VasoBlock(Properties props) {
		super(props);
	}

	/** "red" per riccos:vaso_red, null per tutto il resto. */
	public static String colore(BlockState state) {
		Block b = state.getBlock();
		if (!(b instanceof VasoBlock)) return null;
		return it.riccos.mod.Nomi.percorso(BuiltInRegistries.BLOCK.getKey(b)).substring(5);
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean data) {
		ItemStack s = new ItemStack(this);
		if (level.getBlockEntity(pos) instanceof DecoratedPotBlockEntity be) s.set(DataComponents.POT_DECORATIONS, be.getDecorations());
		return s;
	}
}

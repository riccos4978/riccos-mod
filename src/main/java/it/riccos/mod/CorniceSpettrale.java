package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Cornice spettrale: violacea e semitrasparente da vuota, sparisce appena ci metti dentro qualcosa. */
public class CorniceSpettrale extends ItemFrame {
	public CorniceSpettrale(EntityType<? extends ItemFrame> type, Level level) {
		super(type, level);
	}

	public CorniceSpettrale(EntityType<? extends ItemFrame> type, Level level, BlockPos pos, Direction dir) {
		super(type, level, pos, dir);
	}

	public boolean luminosa() {
		return getType() == RiccosMod.CORNICE_LUMINOSA;
	}

	@Override
	protected ItemStack getFrameItemStack() {
		return new ItemStack(luminosa() ? RiccosMod.CORNICE_LUMINOSA_ITEM : RiccosMod.CORNICE_ITEM);
	}

	@Override
	public void setItem(ItemStack stack, boolean update) {
		super.setItem(stack, update);
		if (!level().isClientSide()) setInvisible(!stack.isEmpty());
	}
}

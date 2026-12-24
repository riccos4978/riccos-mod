package it.riccos.mod.mixin;

import it.riccos.mod.Vases;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.PotDecorations;
import org.spongepowered.asm.mixin.Mixin;

/** I vasi con almeno un coccio non si impilano; tutti gli altri seguono il loro limite (64). */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
	public int getMaxStackSize() {
		ItemStack self = (ItemStack) (Object) this;
		PotDecorations d = self.get(DataComponents.POT_DECORATIONS);
		if (d != null && Vases.haCocci(d)) return 1;
		return self.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
	}
}

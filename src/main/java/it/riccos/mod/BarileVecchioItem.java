package it.riccos.mod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Vecchio barile in inventario: si trasforma da solo in barile da dispensa. */
public class BarileVecchioItem extends BlockItem {
	public BarileVecchioItem(Block b, Properties p) {
		super(b, p);
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity e, EquipmentSlot slot) {
		if (!(e instanceof Player p)) return;
		Inventory inv = p.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++)
			if (inv.getItem(i) == stack) {
				inv.setItem(i, stack.transmuteCopy(RiccosMod.BARILE_DISPENSA));
				return;
			}
	}
}

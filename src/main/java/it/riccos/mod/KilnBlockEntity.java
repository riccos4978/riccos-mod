package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Il forno da vasaio: una fornace vera, ma con le ricette di cottura (100 tick l'una). */
public class KilnBlockEntity extends AbstractFurnaceBlockEntity {
	public KilnBlockEntity(BlockPos pos, BlockState state) {
		super(RiccosMod.FORNO_BE, pos, state, RiccosMod.COTTURA);
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.riccos.forno_vasaio");
	}

	@Override
	protected AbstractContainerMenu createMenu(int id, Inventory inv) {
		return new KilnMenu(id, inv, this, this.dataAccess);
	}
}

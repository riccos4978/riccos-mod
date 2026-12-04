package it.riccos.mod;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Piastrella: si chiama "Piastrella: <nome del coccio>". */
public class PiastrellaItem extends BlockItem {
	private final Item coccio;

	public PiastrellaItem(Block block, Properties props, Item coccio) {
		super(block, props);
		this.coccio = coccio;
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.translatable("block.riccos.piastrella", Component.translatable(coccio.getDescriptionId()));
	}
}

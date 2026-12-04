package it.riccos.mod;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Coccio crudo: si chiama "Coccio crudo: <nome del coccio vero>", così vale anche per quelli vanilla. */
public class CoccioCrudo extends Item {
	private final Item coccio;

	public CoccioCrudo(Properties props, Item coccio) {
		super(props);
		this.coccio = coccio;
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.translatable("item.riccos.coccio_crudo", Component.translatable(coccio.getDescriptionId()));
	}
}

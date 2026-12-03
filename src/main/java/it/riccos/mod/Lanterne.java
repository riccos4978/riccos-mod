package it.riccos.mod;

import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Proprietà aggiunta alle lanterne vanilla: appesa al muro sì/no. */
public final class Lanterne {
	public static final BooleanProperty MURO = BooleanProperty.create("muro");

	private Lanterne() {}
}

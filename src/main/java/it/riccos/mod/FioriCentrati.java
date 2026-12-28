package it.riccos.mod;

import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Shift + piazzare un fiore: resta al centro del blocco invece che spostato a caso. */
public final class FioriCentrati {
	private FioriCentrati() {
	}

	public static final BooleanProperty CENTRATO = BooleanProperty.create("centered");
}

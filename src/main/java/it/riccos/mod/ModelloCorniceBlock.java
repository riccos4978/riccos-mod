package it.riccos.mod;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Blocco "finto", non ottenibile: serve solo a tenere il modello della cornice spettrale. */
public class ModelloCorniceBlock extends Block {
	public static final BooleanProperty LUMINOSA = BooleanProperty.create("luminosa");

	public ModelloCorniceBlock(Properties props) {
		super(props);
		registerDefaultState(stateDefinition.any().setValue(LUMINOSA, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(LUMINOSA); }
}

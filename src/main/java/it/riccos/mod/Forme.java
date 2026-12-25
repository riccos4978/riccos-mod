package it.riccos.mod;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Forme dei blocchi calcolate una volta sola per stato: il gioco chiede la forma di continuo (collisioni, contorno, luce). */
public final class Forme {
	private static final Map<BlockState, VoxelShape> CACHE = new ConcurrentHashMap<>();

	private Forme() {
	}

	public static VoxelShape di(BlockState s, Function<BlockState, VoxelShape> calcola) {
		VoxelShape v = CACHE.get(s);
		if (v == null) {
			v = calcola.apply(s);
			CACHE.put(s, v);
		}
		return v;
	}
}

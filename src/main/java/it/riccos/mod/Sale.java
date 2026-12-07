package it.riccos.mod;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Effetto antineve: niente neve né ghiaccio entro 4 blocchi dal sale sparso e 8 dal sacco di sale. */
public final class Sale {
	private Sale() {
	}

	static ResourceKey<PoiType> SPARSO, SACCO;

	static ResourceKey<PoiType> poi(String n, String blocco) {
		ResourceKey<PoiType> k = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Identifier.fromNamespaceAndPath("riccos", n));
		Block b = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("riccos", blocco));
		Set<BlockState> stati = Set.copyOf(b.getStateDefinition().getPossibleStates());
		Holder<PoiType> h = Registry.registerForHolder(BuiltInRegistries.POINT_OF_INTEREST_TYPE, k, new PoiType(stati, 0, 1));
		PoiTypes.registerBlockStates(h, stati);
		return k;
	}

	public static void registra() {
		SPARSO = poi("sale_sparso", "sale_sparso");
		SACCO = poi("sacco_sale", "salt_sack");
	}

	public static boolean vicino(ServerLevel level, BlockPos pos) {
		if (SPARSO == null) return false;
		PoiManager pm = level.getPoiManager();
		return pm.findClosest(h -> h.is(SACCO), pos, 8, PoiManager.Occupancy.ANY).isPresent()
			|| pm.findClosest(h -> h.is(SPARSO), pos, 4, PoiManager.Occupancy.ANY).isPresent();
	}
}

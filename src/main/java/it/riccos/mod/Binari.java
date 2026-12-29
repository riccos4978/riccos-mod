package it.riccos.mod;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

/**
 * Binario alimentato di rame: si ossida come il rame, spinge meno di quello d'oro e sempre meno man mano che
 * si ossida. Con la cera resta com'è.
 */
public final class Binari {
	private Binari() {
	}

	static final String[] STADI = {"", "exposed_", "weathered_", "oxidized_"};
	/** spinta del binario alimentato, per stadio (l'oro vanilla dà 0.06) */
	static final double[] SPINTA = {0.05, 0.04, 0.03, 0.02};

	public static class AlimentatoRame extends PoweredRailBlock implements WeatheringCopper {
		final WeatherState stato;
		final boolean cerato;

		public AlimentatoRame(WeatherState s, boolean cerato, BlockBehaviour.Properties p) {
			super(p);
			this.stato = s;
			this.cerato = cerato;
		}

		@Override
		public MapCodec<PoweredRailBlock> codec() {
			return simpleCodec(p -> new AlimentatoRame(WeatherState.UNAFFECTED, false, p));
		}

		@Override
		public WeatherState getAge() {
			return stato;
		}

		/** come il vanilla, ma la corrente passa fra binari di rame di stadi diversi (anche cerati) */
		@Override
		protected boolean isSameRailWithPower(net.minecraft.world.level.Level l, BlockPos p, boolean avanti, int prof, RailShape dir) {
			BlockState s = l.getBlockState(p);
			if (!(s.getBlock() instanceof AlimentatoRame)) return false;
			RailShape f = s.getValue(SHAPE);
			if (dir == RailShape.EAST_WEST && (f == RailShape.NORTH_SOUTH || f == RailShape.ASCENDING_NORTH || f == RailShape.ASCENDING_SOUTH)) return false;
			if (dir == RailShape.NORTH_SOUTH && (f == RailShape.EAST_WEST || f == RailShape.ASCENDING_EAST || f == RailShape.ASCENDING_WEST)) return false;
			if (!s.getValue(POWERED)) return false;
			return l.hasNeighborSignal(p) || findPoweredRailSignal(l, p, s, avanti, prof + 1);
		}

		public int stadio() {
			return stato.ordinal();
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return !cerato && WeatheringCopper.getNext(s.getBlock()).isPresent();
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
			if (!cerato) changeOverTime(s, l, p, r);
		}
	}

	static Block reg(String n, java.util.function.Function<BlockBehaviour.Properties, Block> f, Block da) {
		ResourceKey<Block> k = ResourceKey.create(Registries.BLOCK, Names.id(n));
		Block b = Registry.register(BuiltInRegistries.BLOCK, k, f.apply(BlockBehaviour.Properties.ofFullCopy(da).setId(k)));
		Registry.register(BuiltInRegistries.ITEM, Names.id(n),
			new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Names.id(n))).useBlockDescriptionPrefix()));
		return b;
	}

	public static void register() {
		WeatheringCopper.WeatherState[] st = WeatheringCopper.WeatherState.values();
		Block[] ali = new Block[4], aliC = new Block[4];
		for (int i = 0; i < 4; i++) {
			final int k = i;
			ali[i] = reg(STADI[i] + "powered_copper_rail", p -> new AlimentatoRame(st[k], false, p), Blocks.POWERED_RAIL);
			aliC[i] = reg("waxed_" + STADI[i] + "powered_copper_rail", p -> new AlimentatoRame(st[k], true, p), Blocks.POWERED_RAIL);
		}
		for (int i = 0; i < 4; i++) {
			if (i < 3) OxidizableBlocksRegistry.registerOxidizableBlockPair(ali[i], ali[i + 1]);
			OxidizableBlocksRegistry.registerWaxableBlockPair(ali[i], aliC[i]);
		}
		for (int i = 0; i < 4; i++) {
			TAB.add(ali[i].asItem());
			TAB.add(aliC[i].asItem());
		}
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.REDSTONE_BLOCKS)
			.register(out -> TAB.forEach(out::accept));
	}

	static final java.util.List<Item> TAB = new java.util.ArrayList<>();

	/** Chiamato a ogni tick del carrello: spinta e freno del binario alimentato di rame. */
	public static void binario(AbstractMinecart m) {
		BlockPos p = m.blockPosition();
		BlockState s = m.level().getBlockState(p);
		if (!(s.getBlock() instanceof AlimentatoRame)) {
			s = m.level().getBlockState(p.below());
			if (!(s.getBlock() instanceof AlimentatoRame)) return;
		}
		int k = ((AlimentatoRame) s.getBlock()).stadio();
		Vec3 v = m.getDeltaMovement();
		double vel = Math.sqrt(v.x * v.x + v.z * v.z);
		if (s.getValue(PoweredRailBlock.POWERED)) {
			if (vel > 0.01) m.setDeltaMovement(v.add(v.x / vel * SPINTA[k], 0, v.z / vel * SPINTA[k]));
		} else {
			// spento frena, come quello d'oro
			m.setDeltaMovement(vel < 0.03 ? Vec3.ZERO : v.multiply(0.5, 1, 0.5));
		}
	}
}

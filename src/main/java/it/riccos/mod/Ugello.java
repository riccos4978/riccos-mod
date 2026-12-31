package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Ugello di rame da fontana: con un blocco d'acqua sorgente sotto fa un getto d'acqua (solo particelle, non allaga).
 * La redstone decide l'altezza (senza segnale un getto basso da fontana, col segnale pieno 6 blocchi);
 * più il rame è ossidato più il getto è basso. Il getto alto spinge in su chi ci sta dentro, come una colonna di bolle.
 */
public final class Ugello {
	private Ugello() {
	}

	static final String[] STADI = {"", "exposed_", "weathered_", "oxidized_"};
	/** quanto del getto resta a ogni stadio di ossidazione */
	static final double[] FORZA = {1.0, 0.8, 0.6, 0.4};
	public static final IntegerProperty POWER = BlockStateProperties.POWER;
	static final VoxelShape FORMA = Shapes.or(Block.box(2, 0, 2, 14, 3, 14), Block.box(4, 3, 4, 12, 9, 12), Block.box(3, 9, 3, 13, 11, 13));
	static final List<Item> TAB = new ArrayList<>();

	public static class Blocco extends Block implements WeatheringCopper {
		final WeatherState stato;
		final boolean cerato;

		public Blocco(WeatherState s, boolean cerato, BlockBehaviour.Properties p) {
			super(p);
			this.stato = s;
			this.cerato = cerato;
			registerDefaultState(defaultBlockState().setValue(POWER, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(POWER);
		}

		@Override
		public WeatherState getAge() {
			return stato;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		static boolean acqua(Level l, BlockPos p) {
			return l.getFluidState(p.below()).isSourceOfType(Fluids.WATER);
		}

		/** Altezza del getto in blocchi (0 = spento). */
		double altezza(BlockState s, Level l, BlockPos p) {
			if (!acqua(l, p)) return 0;
			int pw = s.getValue(POWER);
			double h = pw == 0 ? 1.2 : 1 + 5.0 * pw / 15.0;
			return Math.max(0.6, h * FORZA[stato.ordinal()]);
		}

		@Override
		protected void onPlace(BlockState s, Level l, BlockPos p, BlockState prima, boolean mosso) {
			aggiorna(s, l, p);
		}

		@Override
		protected void neighborChanged(BlockState s, Level l, BlockPos p, Block da, Orientation o, boolean mosso) {
			aggiorna(s, l, p);
		}

		void aggiorna(BlockState s, Level l, BlockPos p) {
			if (l.isClientSide()) return;
			int pw = l.getBestNeighborSignal(p);
			if (pw != s.getValue(POWER)) l.setBlock(p, s = s.setValue(POWER, pw), 2);
			if (acqua(l, p) && !l.getBlockTicks().hasScheduledTick(p, this)) l.scheduleTick(p, this, 1);
		}

		@Override
		protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
			double h = altezza(s, l, p);
			if (h <= 0) return;
			// il getto basso (sotto i 2 blocchi) è solo da guardare, quello alto spinge
			if (h >= 2) {
				AABB col = new AABB(p.getX() + 0.2, p.getY() + 0.6, p.getZ() + 0.2, p.getX() + 0.8, p.getY() + 0.7 + h, p.getZ() + 0.8);
				for (Entity e : l.getEntities((Entity) null, col, e -> !e.isSpectator())) {
					Vec3 v = e.getDeltaMovement();
					double alto = p.getY() + 0.7 + h - e.getY();
					double spinta = alto > 1 ? 0.14 : 0.06;
					e.setDeltaMovement(v.x, Math.min(0.2 + 0.12 * h, v.y + spinta), v.z);
					e.resetFallDistance();
					e.needsSync = true;
				}
			}
			if (r.nextInt(60) == 0) l.playSound(null, p, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.3F, 1.2F + r.nextFloat() * 0.3F);
			l.scheduleTick(p, this, 1);
		}

		@Override
		public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
			double h = altezza(s, l, p);
			if (h <= 0) return;
			double x = p.getX() + 0.5, y = p.getY() + 0.72, z = p.getZ() + 0.5;
			// le gocce partono tutte dalla bocca dell'ugello e salgono: con la gravità delle particelle (0,04 a tick)
			// per arrivare a h blocchi serve una spinta di circa radice(0,08 h)
			double v = Math.sqrt(0.08 * h);
			var goccia = new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.WATER.defaultBlockState());
			for (int i = 0; i < 4 + (int) (h * 2); i++) {
				double k = 0.8 + r.nextDouble() * 0.25;
				l.addParticle(goccia, x + (r.nextDouble() - 0.5) * 0.12, y, z + (r.nextDouble() - 0.5) * 0.12,
					(r.nextDouble() - 0.5) * 0.06, v * k, (r.nextDouble() - 0.5) * 0.06);
			}
			// un po' di schizzi sulla bocca
			if (r.nextInt(2) == 0) l.addParticle(ParticleTypes.SPLASH, x, y + 0.05, z, 0, 0, 0);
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

	static Block reg(String n, java.util.function.Function<BlockBehaviour.Properties, Block> f) {
		ResourceKey<Block> k = ResourceKey.create(Registries.BLOCK, Names.id(n));
		Block b = Registry.register(BuiltInRegistries.BLOCK, k, f.apply(BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).noOcclusion().setId(k)));
		TAB.add(Registry.register(BuiltInRegistries.ITEM, Names.id(n),
			new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Names.id(n))).useBlockDescriptionPrefix())));
		return b;
	}

	public static void register() {
		WeatheringCopper.WeatherState[] st = WeatheringCopper.WeatherState.values();
		Block[] u = new Block[4], c = new Block[4];
		for (int i = 0; i < 4; i++) {
			final int k = i;
			u[i] = reg(STADI[i] + "copper_nozzle", p -> new Blocco(st[k], false, p));
			c[i] = reg("waxed_" + STADI[i] + "copper_nozzle", p -> new Blocco(st[k], true, p));
		}
		for (int i = 0; i < 4; i++) {
			if (i < 3) OxidizableBlocksRegistry.registerNextStage(u[i], u[i + 1]);
			OxidizableBlocksRegistry.registerWaxable(u[i], c[i]);
		}
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.REDSTONE_BLOCKS)
			.register(out -> TAB.forEach(out::accept));
	}
}

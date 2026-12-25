package it.riccos.mod;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Shutters (modelli e texture dalla mod "Shutter" di nudelauflauch, MIT). */
public final class Shutters {
	private Shutters() {
	}

	public enum Pos implements StringRepresentable {
		NORMAL, LOWER, MIDDLE, UPPER;

		@Override
		public String getSerializedName() {
			return name().toLowerCase();
		}
	}

	public enum Doppia implements StringRepresentable {
		NONE, LEFT, RIGHT;

		@Override
		public String getSerializedName() {
			return name().toLowerCase();
		}
	}

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final IntegerProperty OPEN = IntegerProperty.create("open", 0, 2);
	public static final EnumProperty<Pos> HALF = EnumProperty.create("half", Pos.class);
	public static final EnumProperty<Doppia> DOPPIA = EnumProperty.create("double_door", Doppia.class);
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	/** rame: stadio successivo, cerata, ecc. */
	static final Map<Block, Block> OSSIDA = new HashMap<>();
	static final Map<Block, Block> RASCHIA = new HashMap<>();
	static final Map<Block, Block> CERA = new HashMap<>();
	static final Map<Block, Block> TOGLI_CERA = new HashMap<>();

	static VoxelShape ruota(Direction f, double x0, double z0, double x1, double z1) {
		return switch (f) {
			case SOUTH -> Block.box(16 - x1, 0, 16 - z1, 16 - x0, 16, 16 - z0);
			case EAST -> Block.box(16 - z1, 0, x0, 16 - z0, 16, x1);
			case WEST -> Block.box(z0, 0, 16 - x1, z1, 16, 16 - x0);
			default -> Block.box(x0, 0, z0, x1, 16, z1);
		};
	}

	public static class Persiana extends Block implements SimpleWaterloggedBlock {
		final boolean rame;

		public Persiana(Properties p, boolean rame) {
			super(p);
			this.rame = rame;
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(OPEN, 0).setValue(HALF, Pos.NORMAL)
				.setValue(DOPPIA, Doppia.NONE).setValue(POWERED, false).setValue(WATERLOGGED, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, OPEN, HALF, DOPPIA, POWERED, WATERLOGGED);
		}

		boolean uguale(BlockState a, BlockState b) {
			return b.getBlock() instanceof Persiana && b.getValue(FACING) == a.getValue(FACING);
		}

		BlockState forma(LevelReader l, BlockPos pos, BlockState s) {
			boolean su = uguale(s, l.getBlockState(pos.above())), giu = uguale(s, l.getBlockState(pos.below()));
			Pos h = su && giu ? Pos.MIDDLE : su ? Pos.LOWER : giu ? Pos.UPPER : Pos.NORMAL;
			Direction f = s.getValue(FACING);
			Doppia d = Doppia.NONE;
			if (uguale(s, l.getBlockState(pos.relative(f.getCounterClockWise())))) d = Doppia.LEFT;
			else if (uguale(s, l.getBlockState(pos.relative(f.getClockWise())))) d = Doppia.RIGHT;
			return s.setValue(HALF, h).setValue(DOPPIA, d);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			BlockState s = defaultBlockState().setValue(FACING, c.getHorizontalDirection())
				.setValue(WATERLOGGED, c.getLevel().getFluidState(c.getClickedPos()).is(Fluids.WATER));
			return forma(c.getLevel(), c.getClickedPos(), s);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir, BlockPos nPos, BlockState nState, RandomSource r) {
			if (s.getValue(WATERLOGGED)) ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
			return forma(level, pos, s);
		}

		@Override
		protected FluidState getFluidState(BlockState s) {
			return s.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(s);
		}

		@Override
		protected VoxelShape getShape(BlockState s0, BlockGetter l, BlockPos p, CollisionContext c) {
			return Forme.di(s0, Persiana::forma);
		}

		static VoxelShape forma(BlockState s) {
			Direction f = s.getValue(FACING);
			Doppia d = s.getValue(DOPPIA);
			return switch (s.getValue(OPEN)) {
				case 1 -> d == Doppia.LEFT ? ruota(f, 14, 0, 16, 16) : d == Doppia.RIGHT ? ruota(f, 0, 0, 2, 16)
					: Shapes.or(ruota(f, 0, 0, 2, 8), ruota(f, 14, 0, 16, 8));
				case 2 -> d == Doppia.LEFT ? ruota(f, 13, 0, 16, 2) : d == Doppia.RIGHT ? ruota(f, 0, 0, 3, 2)
					: Shapes.or(ruota(f, 0, 0, 2, 2), ruota(f, 14, 0, 16, 2));
				default -> ruota(f, 0, 0, 16, 2);
			};
		}

		/** Tutte le persiane collegate: la colonna e la persiana gemella accanto. */
		List<BlockPos> groupIndex(Level level, BlockPos start, BlockState s0) {
			List<BlockPos> out = new ArrayList<>();
			Set<BlockPos> visti = new HashSet<>();
			ArrayDeque<BlockPos> coda = new ArrayDeque<>();
			coda.add(start);
			Direction f = s0.getValue(FACING);
			while (!coda.isEmpty() && out.size() < 64) {
				BlockPos p = coda.poll();
				if (!visti.add(p)) continue;
				BlockState s = level.getBlockState(p);
				if (!uguale(s0, s)) continue;
				out.add(p);
				coda.add(p.above());
				coda.add(p.below());
				if (s.getValue(DOPPIA) == Doppia.LEFT) coda.add(p.relative(f.getCounterClockWise()));
				if (s.getValue(DOPPIA) == Doppia.RIGHT) coda.add(p.relative(f.getClockWise()));
			}
			return out;
		}

		boolean isFree(Level level, BlockPos p) {
			BlockState s = level.getBlockState(p);
			return s.canBeReplaced() || s.getBlock() instanceof Persiana;
		}

		/** A 180° il pannello finisce nella cella accanto: deve essere libera. */
		boolean puoAprireTutto(Level level, List<BlockPos> g) {
			for (BlockPos p : g) {
				BlockState s = level.getBlockState(p);
				Direction f = s.getValue(FACING);
				Doppia d = s.getValue(DOPPIA);
				if (d != Doppia.RIGHT && !isFree(level, p.relative(f.getClockWise()))) return false;
				if (d != Doppia.LEFT && !isFree(level, p.relative(f.getCounterClockWise()))) return false;
			}
			return true;
		}

		void imposta(Level level, List<BlockPos> g, int open, Player pl, BlockPos dove) {
			for (BlockPos p : g) {
				BlockState s = level.getBlockState(p);
				if (s.getBlock() instanceof Persiana) level.setBlock(p, s.setValue(OPEN, open), 10);
			}
			SoundEvent snd = rame ? (open == 0 ? SoundEvents.COPPER_TRAPDOOR_CLOSE : SoundEvents.COPPER_TRAPDOOR_OPEN)
				: (open == 0 ? SoundEvents.WOODEN_DOOR_CLOSE : SoundEvents.WOODEN_DOOR_OPEN);
			level.playSound(pl, dove, snd, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!level.isClientSide()) {
				List<BlockPos> g = groupIndex(level, pos, s);
				int n = (s.getValue(OPEN) + 1) % 3;
				if (n == 2 && !puoAprireTutto(level, g)) n = 0;
				imposta(level, g, n, null, pos);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
			Block nuovo = null;
			SoundEvent snd = null;
			if (st.is(Items.HONEYCOMB) && CERA.containsKey(this)) {
				nuovo = CERA.get(this);
				snd = SoundEvents.HONEYCOMB_WAX_ON.value();
				if (!player.isCreative()) st.shrink(1);
			} else if (st.is(ItemTags.AXES) && (TOGLI_CERA.containsKey(this) || RASCHIA.containsKey(this))) {
				nuovo = TOGLI_CERA.containsKey(this) ? TOGLI_CERA.get(this) : RASCHIA.get(this);
				snd = TOGLI_CERA.containsKey(this) ? SoundEvents.AXE_WAX_OFF.value() : SoundEvents.AXE_SCRAPE.value();
				st.hurtAndBreak(1, player, hand);
			}
			if (nuovo == null) return super.useItemOn(st, s, level, pos, player, hand, hit);
			if (!level.isClientSide()) {
				level.setBlock(pos, nuovo.withPropertiesOf(s), 11);
				level.playSound(null, pos, snd, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected void neighborChanged(BlockState s, Level level, BlockPos pos, Block b, Orientation o, boolean moving) {
			if (level.isClientSide()) return;
			boolean on = level.hasNeighborSignal(pos);
			if (on == s.getValue(POWERED)) return;
			level.setBlock(pos, s.setValue(POWERED, on), 2);
			List<BlockPos> g = groupIndex(level, pos, s);
			int want = on ? 1 : 0;
			if (level.getBlockState(pos).getValue(OPEN) != want) imposta(level, g, want, null, pos);
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return OSSIDA.containsKey(this);
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
			if (r.nextFloat() < 0.0569F && OSSIDA.containsKey(this)) level.setBlockAndUpdate(pos, OSSIDA.get(this).withPropertiesOf(s));
		}
	}

	static Identifier id(String s) {
		return Names.id(s);
	}

	public static final List<Item> TAB = new ArrayList<>();

	static Block reg(String n, Block base, boolean rame) {
		Identifier i = id(n);
		Block b = Registry.register(BuiltInRegistries.BLOCK, i, new Persiana(BlockBehaviour.Properties.ofFullCopy(base).noOcclusion()
			.setId(ResourceKey.create(Registries.BLOCK, i)), rame));
		TAB.add(Registry.register(BuiltInRegistries.ITEM, i, new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).useBlockDescriptionPrefix())));
		return b;
	}

	public static final String[] LEGNI = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "poplar", "bamboo", "crimson", "warped", "willow", "baobab", "palm", "olive", "jacaranda", "beech", "palo_verde", "spirit", "void", "charcoal"};

	public static void register() {
		for (String l : LEGNI) {
			Block base = switch (l) {
				case "crimson", "warped" -> Blocks.CRIMSON_DOOR;
				case "bamboo" -> Blocks.BAMBOO_DOOR;
				case "cherry" -> Blocks.CHERRY_DOOR;
				default -> Blocks.OAK_DOOR;
			};
			reg(l + "_shutter", base, false);
		}
		String[] st = {"copper", "exposed_copper", "weathered_copper", "oxidized_copper"};
		Block[] norm = new Block[4], cer = new Block[4];
		for (int k = 0; k < 4; k++) {
			norm[k] = reg(st[k] + "_shutter", Blocks.IRON_DOOR, true);
			cer[k] = reg("waxed_" + st[k] + "_shutter", Blocks.IRON_DOOR, true);
			CERA.put(norm[k], cer[k]);
			TOGLI_CERA.put(cer[k], norm[k]);
		}
		for (int k = 0; k < 3; k++) {
			OSSIDA.put(norm[k], norm[k + 1]);
			RASCHIA.put(norm[k + 1], norm[k]);
		}
		// muretti di rame tagliato: 4 stati di ossidazione e 4 cerati, come le scale di rame vanilla
		Block[] mn = new Block[4], mc = new Block[4];
		Block[] basi = new Block[4];
		for (int k = 0; k < 4; k++) basi[k] = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(st[k].replace("copper", "cut_copper")));
		for (int k = 0; k < 4; k++) {
			mn[k] = Mud.registerBlock(st[k].replace("copper", "cut_copper") + "_wall", MurettoRame::new, basi[k]);
			mc[k] = Mud.registerBlock("waxed_" + st[k].replace("copper", "cut_copper") + "_wall", MurettoRame::new, basi[k]);
			CERA.put(mn[k], mc[k]);
			TOGLI_CERA.put(mc[k], mn[k]);
		}
		for (int k = 0; k < 3; k++) {
			OSSIDA.put(mn[k], mn[k + 1]);
			RASCHIA.put(mn[k + 1], mn[k]);
		}
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.BUILDING_BLOCKS)
			.register(out -> TAB.forEach(out::accept));
	}

	/** Muretto di rame: si ossida col tempo, la cera d'api lo blocca, l'ascia raschia ossido e cera. */
	public static class MurettoRame extends net.minecraft.world.level.block.WallBlock {
		public MurettoRame(Properties p) {
			super(p);
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return OSSIDA.containsKey(this);
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
			if (r.nextFloat() < 0.0569F && OSSIDA.containsKey(this)) level.setBlockAndUpdate(pos, OSSIDA.get(this).withPropertiesOf(s));
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
			Block nuovo = null;
			SoundEvent snd = null;
			if (st.is(Items.HONEYCOMB) && CERA.containsKey(this)) {
				nuovo = CERA.get(this);
				snd = SoundEvents.HONEYCOMB_WAX_ON.value();
				if (!player.isCreative()) st.shrink(1);
			} else if (st.is(ItemTags.AXES) && (TOGLI_CERA.containsKey(this) || RASCHIA.containsKey(this))) {
				nuovo = TOGLI_CERA.containsKey(this) ? TOGLI_CERA.get(this) : RASCHIA.get(this);
				snd = TOGLI_CERA.containsKey(this) ? SoundEvents.AXE_WAX_OFF.value() : SoundEvents.AXE_SCRAPE.value();
				st.hurtAndBreak(1, player, hand);
			}
			if (nuovo == null) return super.useItemOn(st, s, level, pos, player, hand, hit);
			if (!level.isClientSide()) {
				level.setBlock(pos, nuovo.withPropertiesOf(s), 11);
				level.playSound(null, pos, snd, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}
	}
}

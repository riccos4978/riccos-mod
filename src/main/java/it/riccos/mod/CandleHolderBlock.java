package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Base per i blocchi con candele: direzione, acceso/spento, acciarino e mano vuota. */
public class CandleHolderBlock extends HorizontalDirectionalBlock {
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	private static final VoxelShape SHAPE_NS = Block.box(1, 0, 6, 15, 14, 10);
	private static final VoxelShape SHAPE_EW = Block.box(6, 0, 1, 10, 14, 15);

	public CandleHolderBlock(Properties props) {
		super(props);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIT); }

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	/** Ruota un box pensato per FACING=north attorno al centro del blocco. */
	public static VoxelShape box(Direction f, double x1, double y1, double z1, double x2, double y2, double z2) {
		return switch (f) {
			case EAST -> Block.box(16 - z2, y1, x1, 16 - z1, y2, x2);
			case SOUTH -> Block.box(16 - x2, y1, 16 - z2, 16 - x1, y2, 16 - z1);
			case WEST -> Block.box(z1, y1, 16 - x2, z2, y2, 16 - x1);
			default -> Block.box(x1, y1, z1, x2, y2, z2);
		};
	}

	/** Ruota un punto (in pixel) pensato per FACING=north. */
	public static double[] punto(Direction f, double x, double z) {
		return switch (f) {
			case EAST -> new double[]{16 - z, x};
			case SOUTH -> new double[]{16 - x, 16 - z};
			case WEST -> new double[]{z, 16 - x};
			default -> new double[]{x, z};
		};
	}

	/** Il blocco dietro (verso il muro) regge? */
	public static boolean wallHolds(LevelReader level, BlockPos pos, Direction facing) {
		BlockPos dietro = pos.relative(facing.getOpposite());
		return level.getBlockState(dietro).isFaceSturdy(level, dietro, facing);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		Direction f = state.getValue(FACING);
		return (f == Direction.NORTH || f == Direction.SOUTH) ? SHAPE_NS : SHAPE_EW;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!state.getValue(LIT) && (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE))) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (state.getValue(LIT)) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0f, 1.0f);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) return;
		boolean ns = state.getValue(FACING).getAxis() == Direction.Axis.Z;
		double[][] wicks = {{8, 14.3, 8}, {3, 13.3, 8}, {13, 13.3, 8}};
		for (double[] w : wicks) {
			double x = ns ? w[0] : w[2];
			double z = ns ? w[2] : w[0];
			double px = pos.getX() + x / 16.0, py = pos.getY() + w[1] / 16.0, pz = pos.getZ() + z / 16.0;
			if (random.nextFloat() < 0.3f) level.addParticle(ParticleTypes.SMOKE, px, py, pz, 0, 0, 0);
			level.addParticle(ParticleTypes.SMALL_FLAME, px, py, pz, 0, 0, 0);
				CandleHolderBlock.scintilla(state, level, px, py, pz, random);
		}
	}

	/** colore della candela (dal nome del blocco: "coral_candelabra" -> corallo), -1 se senza colore */
	static final java.util.Map<Block, Integer> COLORE = new java.util.concurrent.ConcurrentHashMap<>();

	static int colore(Block b) {
		return COLORE.computeIfAbsent(b, k -> {
			String n = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(k).getPath();
			String meglio = null;
			for (String c : Colori.SCHEDA) if (n.startsWith(c + "_") && (meglio == null || c.length() > meglio.length())) meglio = c;
			return meglio == null ? -1 : Tavolozza.rgb(meglio);
		});
	}

	/** qualche scintilla del colore della candela sopra la fiamma (la luce di Minecraft non può essere colorata) */
	public static void scintilla(BlockState s, Level l, double x, double y, double z, RandomSource r) {
		int c = colore(s.getBlock());
		if (c >= 0 && r.nextFloat() < 0.35f)
			l.addParticle(new net.minecraft.core.particles.DustParticleOptions(c, 0.55f), x, y + 0.07, z, 0, 0.01, 0);
	}
}

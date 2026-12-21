package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Teschio con candela: 16 angolazioni come i teschi vanilla, si accende e si spegne. */
public class TeschioCandelaBlock extends Block {
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	/** 0 = guarda a nord, poi in senso orario a passi di 22,5 gradi. */
	public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
	private static final VoxelShape SHAPE = Shapes.or(Block.box(4, 0, 4, 12, 8, 12), Block.box(7, 8, 7, 9, 12, 9));

	public TeschioCandelaBlock(Properties props) {
		super(props);
		registerDefaultState(stateDefinition.any().setValue(ROTATION, 0).setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(ROTATION, LIT); }

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		Player p = ctx.getPlayer();
		float yaw = p != null ? p.getYRot() : 0f;
		// il teschio guarda verso chi lo piazza
		int r = Mth.floor(Mth.wrapDegrees(yaw) / 22.5f + 0.5f) & 15;
		return defaultBlockState().setValue(ROTATION, r);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPE;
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
		double px = pos.getX() + 0.5, py = pos.getY() + 12.4 / 16.0, pz = pos.getZ() + 0.5;
		if (random.nextFloat() < 0.3f) level.addParticle(ParticleTypes.SMOKE, px, py, pz, 0, 0, 0);
		level.addParticle(ParticleTypes.SMALL_FLAME, px, py, pz, 0, 0, 0);
	}
}

package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Crostata quadrata in 4 spicchi: ogni click ne mangi uno. */
public class CrostataBlock extends Block {
	public static final IntegerProperty PEZZI = IntegerProperty.create("pezzi", 1, 4);

	private static final VoxelShape NO = Block.box(2, 0, 2, 8, 4, 8);
	private static final VoxelShape NE = Block.box(8, 0, 2, 14, 4, 8);
	private static final VoxelShape SE = Block.box(8, 0, 8, 14, 4, 14);
	private static final VoxelShape SO = Block.box(2, 0, 8, 8, 4, 14);
	private static final VoxelShape[] SHAPES = {
		NO,
		Shapes.or(NO, NE),
		Shapes.or(NO, NE, SE),
		Shapes.or(NO, NE, SE, SO)
	};

	public CrostataBlock(Properties props) {
		super(props);
		registerDefaultState(stateDefinition.any().setValue(PEZZI, 4));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(PEZZI);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPES[state.getValue(PEZZI) - 1];
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!player.canEat(false)) return InteractionResult.PASS;
		if (!level.isClientSide()) {
			player.awardStat(Stats.EAT_CAKE_SLICE);
			player.getFoodData().eat(3, 0.3F);
			if (it.riccos.mod.Nomi.percorso(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this)).contains("chorus"))
				new net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect(Config.raggioChorus, true).apply(level, net.minecraft.world.item.ItemStack.EMPTY, player);
			level.gameEvent(player, GameEvent.EAT, pos);
			int pezzi = state.getValue(PEZZI);
			if (pezzi > 1) {
				level.setBlockAndUpdate(pos, state.setValue(PEZZI, pezzi - 1));
			} else {
				level.removeBlock(pos, false);
				level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		if (this == RiccosMod.CROSTATA_ZUCCA) return new ItemStack(Items.PUMPKIN_PIE);
		return super.getCloneItemStack(level, pos, state, includeData);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.below()).isSolid();
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction dir, BlockPos nPos, BlockState nState, RandomSource random) {
		if (dir == Direction.DOWN && !state.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
		return super.updateShape(state, level, ticks, pos, dir, nPos, nState, random);
	}
}

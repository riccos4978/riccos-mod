package it.riccos.mod;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Piantina di fragole: 4 stadi (piccola, cresciuta, in fiore, con le fragole). Non punge. */
public class CespuglioFragoleBlock extends VegetationBlock implements BonemealableBlock {
	public static final MapCodec<CespuglioFragoleBlock> CODEC = simpleCodec(CespuglioFragoleBlock::new);
	public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
	private static final VoxelShape PICCOLA = Block.box(4, 0, 4, 12, 6, 12), GRANDE = Block.box(1, 0, 1, 15, 10, 15);

	public CespuglioFragoleBlock(Properties p) {
		super(p);
		registerDefaultState(stateDefinition.any().setValue(AGE, 0));
	}

	@Override
	public MapCodec<CespuglioFragoleBlock> codec() { return CODEC; }

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(AGE); }

	@Override
	protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return s.getValue(AGE) == 0 ? PICCOLA : GRANDE; }

	@Override
	protected boolean mayPlaceOn(BlockState s, BlockGetter g, BlockPos p) { return s.is(BlockTags.DIRT) || s.is(net.minecraft.world.level.block.Blocks.FARMLAND); }

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) { return new ItemStack(RiccosMod.FRAGOLE); }

	@Override
	protected boolean isRandomlyTicking(BlockState s) { return s.getValue(AGE) < 3; }

	@Override
	protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
		if (s.getValue(AGE) < 3 && r.nextInt(5) == 0 && l.getRawBrightness(p.above(), 0) >= 9) {
			BlockState n = s.setValue(AGE, s.getValue(AGE) + 1);
			l.setBlock(p, n, 2);
			l.gameEvent(GameEvent.BLOCK_CHANGE, p, GameEvent.Context.of(n));
		}
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (s.getValue(AGE) == 3) {
			if (level instanceof ServerLevel sl) {
				popResource(sl, pos, new ItemStack(RiccosMod.FRAGOLE, 1 + sl.getRandom().nextInt(3)));
				sl.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.9F + sl.getRandom().nextFloat() * 0.4F);
				BlockState n = s.setValue(AGE, 1);
				sl.setBlock(pos, n, 2);
				sl.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, n));
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader l, BlockPos p, BlockState s, BonemealSource src) { return s.getValue(AGE) < 3; }

	@Override
	public boolean isBonemealSuccess(Level l, RandomSource r, BlockPos p, BlockState s, BonemealSource src) { return true; }

	@Override
	public void performBonemeal(ServerLevel l, RandomSource r, BlockPos p, BlockState s, BonemealSource src) {
		l.setBlock(p, s.setValue(AGE, Math.min(3, s.getValue(AGE) + 1)), 2);
	}
}

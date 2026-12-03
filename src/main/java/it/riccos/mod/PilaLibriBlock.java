package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Pila di 1-4 libri veri: si fa cliccando per terra con un libro, se ne aggiungono altri cliccando sulla pila,
 * a mano vuota si riprende quello in cima. Rompendola tornano i libri.
 */
public class PilaLibriBlock extends HorizontalDirectionalBlock implements EntityBlock {
	public static final int MAX = 4;
	public static final IntegerProperty LIBRI = IntegerProperty.create("libri", 1, MAX);
	private static final double[] ALTEZZE = {3.4, 6.6, 9.6, 12.6};

	public PilaLibriBlock(Properties props) {
		super(props);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIBRI, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIBRI); }

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return Block.box(1.5, 0, 1.5, 14.5, ALTEZZE[state.getValue(LIBRI) - 1], 14.5);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return Block.canSupportCenter(level, pos.below(), Direction.UP);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction dir, BlockPos nPos, BlockState nState, RandomSource random) {
		if (dir == Direction.DOWN && !state.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
		return super.updateShape(state, level, ticks, pos, dir, nPos, nState, random);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PilaLibriBlockEntity(pos, state);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state,
			net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
		if (!level.isClientSide() || type != RiccosMod.PILA_LIBRI_BE) return null;
		return (l, p, s, be) -> PilaLibriBlockEntity.tickClient(l, p, s, (PilaLibriBlockEntity) be);
	}

	/** I libri incantati della pila mandano le particelle del tavolo per incantesimi. */
	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!(level.getBlockEntity(pos) instanceof PilaLibriBlockEntity be)) return;
		List<ItemStack> libri = be.libri();
		for (int i = 0; i < libri.size(); i++) {
			ItemStack s = libri.get(i);
			if (!(s.is(Items.ENCHANTED_BOOK) || s.hasFoil())) continue;
			double y = pos.getY() + (ALTEZZE[i] - 1.5) / 16.0;
			for (int k = 0; k < 2; k++) {
				double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.9;
				double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.9;
				level.addParticle(ParticleTypes.ENCHANT, x, y + 0.6, z, (random.nextDouble() - 0.5) * 0.5, -0.6, (random.nextDouble() - 0.5) * 0.5);
			}
			if (random.nextInt(4) == 0) {
				level.addParticle(ParticleTypes.GLOW, pos.getX() + 0.2 + random.nextDouble() * 0.6, y, pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0, 0.01, 0);
			}
		}
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		if (level.getBlockEntity(pos) instanceof PilaLibriBlockEntity be && !be.libri().isEmpty()) return be.libri().get(be.libri().size() - 1).copyWithCount(1);
		return new ItemStack(Items.BOOK);
	}

	/** A mano vuota: riprendi il libro in cima. */
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof PilaLibriBlockEntity be) || be.libri().isEmpty()) return InteractionResult.PASS;
		if (!level.isClientSide()) {
			ItemStack preso = be.togliInCima();
			if (!player.getInventory().add(preso)) Block.popResource(level, pos, preso);
			int n = be.libri().size();
			if (n == 0) level.removeBlock(pos, false);
			else level.setBlock(pos, state.setValue(LIBRI, n), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0f, 1.0f);
		}
		return InteractionResult.SUCCESS;
	}

	/** Chiamato quando usi un libro su un blocco. Ritorna null se non c'entra niente (il libro fa la sua cosa normale). */
	public static InteractionResult piazza(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		BlockState st = level.getBlockState(pos);
		ItemStack stack = ctx.getItemInHand();
		Player player = ctx.getPlayer();
		Block pila = RiccosMod.PILA_LIBRI;
		if (st.is(pila)) {
			if (st.getValue(LIBRI) >= MAX) return null;
			if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PilaLibriBlockEntity be) {
				be.aggiungi(stack.copyWithCount(1));
				level.setBlock(pos, st.setValue(LIBRI, be.libri().size()), Block.UPDATE_ALL);
				stack.consume(1, player);
				level.playSound(null, pos, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 1.0f, 1.0f);
			}
			return InteractionResult.SUCCESS;
		}
		if (ctx.getClickedFace() != Direction.UP) return null;
		BlockPlaceContext pc = new BlockPlaceContext(ctx);
		if (!pc.canPlace()) return null;
		BlockPos at = pc.getClickedPos();
		BlockState nuovo = pila.defaultBlockState().setValue(FACING, pc.getHorizontalDirection().getOpposite());
		if (!nuovo.canSurvive(level, at)) return null;
		if (!level.isClientSide()) {
			level.setBlock(at, nuovo, Block.UPDATE_ALL);
			if (level.getBlockEntity(at) instanceof PilaLibriBlockEntity be) be.aggiungi(stack.copyWithCount(1));
			stack.consume(1, player);
			level.playSound(null, at, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 1.0f, 1.0f);
		}
		return InteractionResult.SUCCESS;
	}
}

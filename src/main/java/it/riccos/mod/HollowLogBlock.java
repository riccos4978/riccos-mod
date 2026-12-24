package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Tronco cavo (come Nekoma): ci passi dentro, lo riempi d'acqua, e puoi infilarci un blocco che si vede dentro. */
public class HollowLogBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
	public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final BooleanProperty SOLID_INSIDE = BooleanProperty.create("solid_inside");
	public static final IntegerProperty LIGHT_LEVEL = IntegerProperty.create("light_level", 0, 15);

	private static final VoxelShape CAVO_Y = Shapes.or(box(0, 0, 0, 16, 16, 2), box(0, 0, 14, 16, 16, 16), box(0, 0, 2, 2, 16, 14), box(14, 0, 2, 16, 16, 14));
	private static final VoxelShape CAVO_X = Shapes.or(box(0, 0, 0, 16, 2, 16), box(0, 14, 0, 16, 16, 16), box(0, 2, 0, 16, 14, 2), box(0, 2, 14, 16, 14, 16));
	private static final VoxelShape CAVO_Z = Shapes.or(box(0, 0, 0, 16, 2, 16), box(0, 14, 0, 16, 16, 16), box(0, 2, 0, 2, 14, 16), box(14, 2, 0, 16, 14, 16));

	public HollowLogBlock(Properties p) {
		super(p);
		registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.Y).setValue(WATERLOGGED, false)
			.setValue(SOLID_INSIDE, false).setValue(LIGHT_LEVEL, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		b.add(AXIS, WATERLOGGED, SOLID_INSIDE, LIGHT_LEVEL);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(AXIS, ctx.getClickedFace().getAxis())
			.setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER);
	}

	@Override
	protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		if (s.getValue(SOLID_INSIDE)) return Shapes.block();
		return switch (s.getValue(AXIS)) {
			case X -> CAVO_X;
			case Z -> CAVO_Z;
			default -> CAVO_Y;
		};
	}

	@Override
	protected FluidState getFluidState(BlockState s) {
		return s.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(s);
	}

	@Override
	protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir, BlockPos nPos, BlockState nState, RandomSource r) {
		if (s.getValue(WATERLOGGED)) ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		return super.updateShape(s, level, ticks, pos, dir, nPos, nState, r);
	}

	@Override
	protected BlockState rotate(BlockState s, net.minecraft.world.level.block.Rotation rot) {
		if (rot == net.minecraft.world.level.block.Rotation.CLOCKWISE_90 || rot == net.minecraft.world.level.block.Rotation.COUNTERCLOCKWISE_90) {
			Direction.Axis a = s.getValue(AXIS);
			if (a == Direction.Axis.X) return s.setValue(AXIS, Direction.Axis.Z);
			if (a == Direction.Axis.Z) return s.setValue(AXIS, Direction.Axis.X);
		}
		return s;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new HollowLogBlockEntity(pos, state);
	}

	/** Cosa si può mettere dentro: blocchi pieni, fiori piccoli, vaso, torce e lanterne. */
	static boolean puoContenere(BlockState b) {
		if (b.isAir() || b.is(BlockTags.SHULKER_BOXES) || b.hasBlockEntity()) return false;
		if (b.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) == Shapes.block()) return true;
		return b.is(BlockTags.SMALL_FLOWERS) || b.is(Blocks.FLOWER_POT) || b.is(Blocks.TORCH) || b.is(Blocks.SOUL_TORCH) || b.is(BlockTags.LANTERNS);
	}

	private static Block vasoCon(Block fiore) {
		for (Block b : BuiltInRegistries.BLOCK) if (b instanceof FlowerPotBlock v && v.getPotted() == fiore && b != Blocks.FLOWER_POT) return b;
		return null;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!(stack.getItem() instanceof BlockItem bi) || !(level.getBlockEntity(pos) instanceof HollowLogBlockEntity be))
			return super.useItemOn(stack, state, level, pos, player, hand, hit);
		BlockState nuovo = bi.getBlock().defaultBlockState();
		BlockState dentro = be.registerBlock();
		if (dentro.is(Blocks.FLOWER_POT)) {
			Block v = vasoCon(bi.getBlock());
			if (v == null) return super.useItemOn(stack, state, level, pos, player, hand, hit);
			if (!level.isClientSide()) {
				be.placeIfFree(new ItemStack(net.minecraft.world.item.Items.FLOWER_POT), v.defaultBlockState(), stack.copyWithCount(1));
				stack.consume(1, player);
			}
			return InteractionResult.SUCCESS;
		}
		if (!dentro.isAir() || !puoContenere(nuovo)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
		if (!level.isClientSide()) {
			be.placeIfFree(stack.copyWithCount(1), nuovo, ItemStack.EMPTY);
			stack.consume(1, player);
			boolean pieno = nuovo.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) == Shapes.block();
			BlockState ns = state.setValue(LIGHT_LEVEL, nuovo.getLightEmission());
			if (pieno && !stack.getItemName().getString().toLowerCase().contains("glass") && !stack.getItemName().getString().toLowerCase().contains("vetro"))
				ns = ns.setValue(SOLID_INSIDE, true);
			if (pieno) ns = ns.setValue(WATERLOGGED, false);
			level.setBlockAndUpdate(pos, ns);
		}
		return InteractionResult.SUCCESS;
	}
}

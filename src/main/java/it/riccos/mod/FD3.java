package it.riccos.mod;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.BeetrootBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Farmer's Delight (MIT), terza parte: balla di riso, cesti, recinzione e cancello di corda, pomodori sulla corda. */
public final class FD3 {
	public static BlockEntityType<CestoBE> CESTO_BE;
	public static Block POMODORI_CORDA;

	private FD3() {
	}

	static Identifier id(String n) {
		return Identifier.fromNamespaceAndPath("riccos", n);
	}

	static BlockBehaviour.Properties bp(String n, Block base) {
		return BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, id(n)));
	}

	static Item.Properties ip(String n) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n)));
	}

	static Block blocco(String n, Block b) {
		Registry.register(BuiltInRegistries.BLOCK, id(n), b);
		Registry.register(BuiltInRegistries.ITEM, id(n), new BlockItem(b, ip(n).useBlockDescriptionPrefix()));
		return b;
	}

	/** Balla di riso: orientabile in 6 direzioni, attutisce le cadute come il fieno. */
	public static class BallaRiso extends Block {
		public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

		public BallaRiso(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return defaultBlockState().setValue(FACING, c.getClickedFace());
		}

		@Override
		public void fallOn(Level level, BlockState s, BlockPos pos, Entity e, double dist) {
			e.causeFallDamage(dist, 0.2F, level.damageSources().fall());
		}
	}

	/** Cesto: contenitore da 27 posti che raccoglie gli oggetti che cadono nella sua apertura. */
	public static class CestoBlock extends BaseEntityBlock {
		public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
		private static final VoxelShape FORMA = box(1, 0, 1, 15, 15, 15);

		public CestoBlock(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP));
		}

		@Override
		protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
			return simpleCodec(CestoBlock::new);
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return defaultBlockState().setValue(FACING, c.getClickedFace());
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected RenderShape getRenderShape(BlockState s) {
			return RenderShape.MODEL;
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
			return new CestoBE(pos, s);
		}

		@Override
		public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> t) {
			return level.isClientSide() ? null : createTickerHelper(t, CESTO_BE, CestoBE::tick);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CestoBE be) player.openMenu(be);
			return InteractionResult.SUCCESS;
		}
	}

	public static class CestoBE extends BaseContainerBlockEntity {
		NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
		int attesa;

		public CestoBE(BlockPos pos, BlockState s) {
			super(CESTO_BE, pos, s);
		}

		public static void tick(Level level, BlockPos pos, BlockState s, CestoBE be) {
			if (++be.attesa < 8) return;
			be.attesa = 0;
			Direction d = s.getValue(CestoBlock.FACING);
			AABB area = new AABB(pos.relative(d));
			for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, area, ItemEntity::isAlive))
				if (HopperBlockEntity.addItem(be, e)) be.setChanged();
		}

		@Override
		protected Component getDefaultName() {
			return Component.translatable("container.riccos.basket");
		}

		@Override
		protected NonNullList<ItemStack> getItems() {
			return items;
		}

		@Override
		protected void setItems(NonNullList<ItemStack> l) {
			items = l;
		}

		@Override
		public int getContainerSize() {
			return 27;
		}

		@Override
		protected AbstractContainerMenu createMenu(int id, Inventory inv) {
			return ChestMenu.threeRows(id, inv, this);
		}

		@Override
		protected void loadAdditional(ValueInput in) {
			super.loadAdditional(in);
			items = NonNullList.withSize(27, ItemStack.EMPTY);
			ContainerHelper.loadAllItems(in, items);
		}

		@Override
		protected void saveAdditional(ValueOutput out) {
			super.saveAdditional(out);
			ContainerHelper.saveAllItems(out, items);
		}

		@Override
		public void preRemoveSideEffects(BlockPos pos, BlockState state) {
			if (level != null) Containers.dropContents(level, pos, this);
			super.preRemoveSideEffects(pos, state);
		}
	}

	/** Pomodori sulla corda: crescono sulla corda sopra una pianta di pomodori matura e salgono ancora. */
	public static class PomodoriCorda extends BeetrootBlock {
		public PomodoriCorda(Properties p) {
			super(p);
		}

		@Override
		protected ItemLike getBaseSeedId() {
			return BuiltInRegistries.ITEM.getValue(id("pomodoro"));
		}

		static boolean pianta(BlockState s) {
			return s.is(POMODORI_CORDA) || s.is(BuiltInRegistries.BLOCK.getValue(id("pomodori")));
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
			return pianta(level.getBlockState(pos.below()));
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
			super.randomTick(s, level, pos, r);
			sali(level.getBlockState(pos), level, pos);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!isMaxAge(s)) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				Block.popResource(level, pos, new ItemStack(getBaseSeedId(), 1 + level.getRandom().nextInt(2)));
				level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 1.0F);
				level.setBlock(pos, getStateForAge(1), 2);
			}
			return InteractionResult.SUCCESS;
		}
	}

	/** Se la pianta è matura e sopra c'è la corda, i pomodori si arrampicano. */
	public static void sali(BlockState s, ServerLevel level, BlockPos pos) {
		if (POMODORI_CORDA == null || !(s.getBlock() instanceof BeetrootBlock b) || !b.isMaxAge(s)) return;
		BlockPos su = pos.above();
		if (level.getBlockState(su).is(BuiltInRegistries.BLOCK.getValue(id("rope"))) && level.getRandom().nextInt(3) == 0)
			level.setBlock(su, POMODORI_CORDA.defaultBlockState(), 3);
	}

	public static void registra() {
		blocco("rice_bale", new BallaRiso(bp("rice_bale", Blocks.HAY_BLOCK)));
		Block legno = blocco("wooden_basket", new CestoBlock(bp("wooden_basket", Blocks.BARREL).strength(1.5F).noOcclusion()));
		Block bambu = blocco("bamboo_basket", new CestoBlock(bp("bamboo_basket", Blocks.BARREL).strength(1.5F).noOcclusion()));
		CESTO_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("basket"), new BlockEntityType<>(CestoBE::new, Set.of(legno, bambu)));
		blocco("rope_fence", new FenceBlock(bp("rope_fence", Blocks.OAK_FENCE).strength(0.5F)));
		blocco("rope_fence_gate", new FenceGateBlock(WoodType.OAK, bp("rope_fence_gate", Blocks.OAK_FENCE_GATE).strength(0.5F)));
		POMODORI_CORDA = Registry.register(BuiltInRegistries.BLOCK, id("tomatoes_on_rope"),
			new PomodoriCorda(bp("tomatoes_on_rope", Blocks.BEETROOTS)));
	}
}

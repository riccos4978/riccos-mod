package it.riccos.mod;

import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Farmer's Delight (MIT), seconda parte: cottura sul fornello, padella, terra ricca, compost, colonie di funghi, corda, rete, paglia, tela, tatami. */
public final class FD2 {
	private FD2() {
	}

	public static BlockEntityType<FornelloBE> FORNELLO_BE;
	public static BlockEntityType<PadellaBE> PADELLA_BE;
	public static Block RICH_SOIL, RICH_FARMLAND;

	static Identifier id(String n) {
		return Names.id(n);
	}

	static BlockBehaviour.Properties bp(String n, Block base) {
		return BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, id(n)));
	}

	static Item.Properties ip(String n) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n)));
	}

	static Block registerBlock(String n, Block b) {
		Registry.register(BuiltInRegistries.BLOCK, id(n), b);
		Registry.register(BuiltInRegistries.ITEM, id(n), new BlockItem(b, ip(n).useBlockDescriptionPrefix()));
		return b;
	}

	/** Fonti di calore sotto la padella. */
	static boolean caldo(BlockState s) {
		if (s.getBlock() instanceof Kitchen3.Fornello) return s.getValue(Kitchen3.Fornello.LIT);
		if (s.getBlock() instanceof CampfireBlock) return s.getValue(CampfireBlock.LIT);
		return s.is(Blocks.FIRE) || s.is(Blocks.SOUL_FIRE) || s.is(Blocks.LAVA) || s.is(Blocks.MAGMA_BLOCK);
	}

	static Optional<RecipeHolder<CampfireCookingRecipe>> ricetta(Level level, ItemStack st) {
		if (!(level instanceof ServerLevel sl) || st.isEmpty()) return Optional.empty();
		return sl.recipeAccess().getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SingleRecipeInput(st), sl);
	}

	/** Base comune: oggetti appoggiati sopra, sincronizzati col client. */
	public abstract static class Piano extends BlockEntity {
		public final NonNullList<ItemStack> oggetti;
		public final int[] tempo, totale;

		Piano(BlockEntityType<?> t, BlockPos pos, BlockState s, int n) {
			super(t, pos, s);
			oggetti = NonNullList.withSize(n, ItemStack.EMPTY);
			tempo = new int[n];
			totale = new int[n];
		}

		void refresh() {
			setChanged();
			if (level != null) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
		}

		@Override
		protected void loadAdditional(ValueInput in) {
			super.loadAdditional(in);
			for (int i = 0; i < oggetti.size(); i++) {
				oggetti.set(i, in.read("o" + i, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
				tempo[i] = in.getIntOr("t" + i, 0);
				totale[i] = in.getIntOr("T" + i, 0);
			}
		}

		@Override
		protected void saveAdditional(ValueOutput out) {
			super.saveAdditional(out);
			for (int i = 0; i < oggetti.size(); i++) {
				out.store("o" + i, ItemStack.OPTIONAL_CODEC, oggetti.get(i));
				out.putInt("t" + i, tempo[i]);
				out.putInt("T" + i, totale[i]);
			}
		}

		@Override
		public Packet<ClientGamePacketListener> getUpdatePacket() {
			return ClientboundBlockEntityDataPacket.create(this);
		}

		@Override
		public CompoundTag getUpdateTag(HolderGetter.Provider r) {
			return saveWithoutMetadata(r);
		}

		@Override
		public void preRemoveSideEffects(BlockPos pos, BlockState state) {
			super.preRemoveSideEffects(pos, state);
			if (level != null && !level.isClientSide()) for (ItemStack st : oggetti) if (!st.isEmpty()) Block.popResource(level, pos, st);
		}

		/** Cuoce lo slot i; restituisce true se è cambiato qualcosa. */
		boolean cuoci(ServerLevel level, int i, BlockPos esce) {
			ItemStack st = oggetti.get(i);
			if (st.isEmpty()) return false;
			Optional<RecipeHolder<CampfireCookingRecipe>> r = ricetta(level, st);
			if (r.isEmpty()) {
				Block.popResource(level, esce, st.copy());
				oggetti.set(i, ItemStack.EMPTY);
				return true;
			}
			totale[i] = r.get().value().cookingTime();
			if (++tempo[i] < totale[i]) return false;
			ItemStack cotto = r.get().value().assemble(new SingleRecipeInput(st.copyWithCount(1)));
			Block.popResource(level, esce, cotto);
			st.shrink(1);
			tempo[i] = 0;
			level.playSound(null, getBlockPos(), SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.6F, 1.2F);
			return true;
		}
	}

	/** Fornello: fino a 6 cibi a cuocere sopra, come il fornello della Farmer's Delight. */
	public static class FornelloBE extends Piano {
		public FornelloBE(BlockPos pos, BlockState s) {
			super(FORNELLO_BE, pos, s, 6);
		}

		boolean isFree() {
			return level != null && level.getBlockState(getBlockPos().above()).isAir();
		}

		public boolean placeIfFree(ItemStack st) {
			if (!isFree() || ricetta(level, st).isEmpty()) return false;
			for (int i = 0; i < 6; i++) if (oggetti.get(i).isEmpty()) {
				oggetti.set(i, st.split(1));
				tempo[i] = 0;
				refresh();
				return true;
			}
			return false;
		}

		public static void tick(Level level, BlockPos pos, BlockState s, FornelloBE be) {
			if (!(level instanceof ServerLevel sl)) return;
			boolean cambiato = false;
			if (!s.getValue(Kitchen3.Fornello.LIT)) return;
			for (int i = 0; i < 6; i++) cambiato |= be.cuoci(sl, i, pos.above());
			if (cambiato) be.refresh();
		}
	}

	/** Padella: si appoggia su una fonte di calore e cuoce una pila di cibo, un pezzo alla volta. */
	public static class PadellaBE extends Piano {
		public PadellaBE(BlockPos pos, BlockState s) {
			super(PADELLA_BE, pos, s, 1);
		}

		public static void tick(Level level, BlockPos pos, BlockState s, PadellaBE be) {
			if (!(level instanceof ServerLevel sl) || !caldo(level.getBlockState(pos.below()))) return;
			if (be.cuoci(sl, 0, pos)) be.refresh();
			if (!be.oggetti.get(0).isEmpty() && level.getRandom().nextInt(8) == 0)
				sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, 1, 0.15, 0, 0.15, 0);
		}
	}

	public static class PadellaBlock extends BaseEntityBlock {
		public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
		public static final BooleanProperty SUPPORT = BooleanProperty.create("support");
		private static final VoxelShape FORMA = box(1, 0, 1, 15, 4, 15);

		public PadellaBlock(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(SUPPORT, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, SUPPORT);
		}

		static boolean appoggio(BlockState sotto) {
			return caldo(sotto) && !(sotto.getBlock() instanceof Kitchen3.Fornello);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return defaultBlockState().setValue(FACING, c.getHorizontalDirection()).setValue(SUPPORT, appoggio(c.getLevel().getBlockState(c.getClickedPos().below())));
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess t, BlockPos pos, Direction d, BlockPos np, BlockState ns, RandomSource r) {
			return d == Direction.DOWN ? s.setValue(SUPPORT, appoggio(ns)) : s;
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
			return new PadellaBE(pos, s);
		}

		@Override
		public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> t) {
			return level.isClientSide() ? null : createTickerHelper(t, PADELLA_BE, PadellaBE::tick);
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
			if (!(level.getBlockEntity(pos) instanceof PadellaBE be) || st.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
			ItemStack dentro = be.oggetti.get(0);
			if (!level.isClientSide()) {
				if (ricetta(level, st).isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
				if (dentro.isEmpty()) {
					be.oggetti.set(0, player.isCreative() ? st.copy() : st.split(st.getCount()));
					be.tempo[0] = 0;
				} else if (ItemStack.isSameItemSameComponents(dentro, st) && dentro.getCount() < dentro.getMaxStackSize()) {
					int n = Math.min(st.getCount(), dentro.getMaxStackSize() - dentro.getCount());
					dentro.grow(n);
					if (!player.isCreative()) st.shrink(n);
				} else return InteractionResult.TRY_WITH_EMPTY_HAND;
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 0.8F);
				be.refresh();
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!(level.getBlockEntity(pos) instanceof PadellaBE be) || be.oggetti.get(0).isEmpty()) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				ItemStack c = be.oggetti.get(0).copy();
				if (!player.getInventory().add(c)) Block.popResource(level, pos.above(), c);
				be.oggetti.set(0, ItemStack.EMPTY);
				be.refresh();
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		public void animateTick(BlockState s, Level level, BlockPos pos, RandomSource r) {
			if (caldo(level.getBlockState(pos.below())) && r.nextInt(6) == 0)
				level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.2F, 1.6F, false);
		}
	}

	/** Terra ricca: fa crescere più in fretta le colture e trasforma i funghi in colonie. */
	public static class TerraRicca extends Block {
		public TerraRicca(Properties p) {
			super(p);
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return true;
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
			BlockPos su = pos.above();
			BlockState sopra = level.getBlockState(su);
			if (sopra.is(Blocks.BROWN_MUSHROOM)) level.setBlock(su, colonia("brown").defaultBlockState(), 3);
			else if (sopra.is(Blocks.RED_MUSHROOM)) level.setBlock(su, colonia("red").defaultBlockState(), 3);
			else if ((sopra.is(BlockTags.CROPS) || sopra.is(BlockTags.SAPLINGS)) && sopra.getBlock() instanceof BonemealableBlock b
				&& r.nextFloat() < 0.2F && b.isValidBonemealTarget(level, su, sopra, net.minecraft.world.level.block.BonemealSource.MOB)) b.performBonemeal(level, r, su, sopra, net.minecraft.world.level.block.BonemealSource.MOB);
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
			if (this == RICH_SOIL && st.is(ItemTags.HOES) && level.getBlockState(pos.above()).isAir()) {
				if (!level.isClientSide()) {
					level.setBlock(pos, RICH_FARMLAND.defaultBlockState(), 11);
					level.playSound(null, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1F, 1F);
					st.hurtAndBreak(1, player, hand);
				}
				return InteractionResult.SUCCESS;
			}
			return super.useItemOn(st, s, level, pos, player, hand, hit);
		}
	}

	/** Terra ricca arata: sempre umida; calpestata torna terra ricca. */
	public static class TerraRiccaArata extends TerraRicca {
		public static final IntegerProperty MOISTURE = BlockStateProperties.MOISTURE;
		private static final VoxelShape FORMA = box(0, 0, 0, 16, 15, 16);

		public TerraRiccaArata(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(MOISTURE, 7));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(MOISTURE);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected boolean useShapeForLightOcclusion(BlockState s) {
			return true;
		}

		@Override
		public void fallOn(Level level, BlockState s, BlockPos pos, Entity e, double dist) {
			if (!level.isClientSide() && level.getRandom().nextFloat() < dist - 0.5 && e instanceof LivingEntity)
				level.setBlock(pos, RICH_SOIL.defaultBlockState(), 3);
			super.fallOn(level, s, pos, e, dist);
		}
	}

	/** Compost organico: col tempo diventa terra ricca. */
	public static class Compost extends Block {
		public static final IntegerProperty COMPOSTING = IntegerProperty.create("composting", 0, 7);

		public Compost(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(COMPOSTING, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(COMPOSTING);
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return true;
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
			float p = 0.2F;
			if (level.isRainingAt(pos.above())) p += 0.1F;
			for (BlockPos q : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1)))
				if (level.getFluidState(q).is(net.minecraft.tags.FluidTags.WATER) || level.getBlockState(q).is(Blocks.BROWN_MUSHROOM) || level.getBlockState(q).is(Blocks.RED_MUSHROOM)) p += 0.05F;
			if (r.nextFloat() > p) return;
			int c = s.getValue(COMPOSTING);
			level.setBlock(pos, c >= 7 ? RICH_SOIL.defaultBlockState() : s.setValue(COMPOSTING, c + 1), 3);
		}
	}

	/** Colonia di funghi: cresce sulla terra ricca al buio; con le cesoie dà funghi. */
	public static class Colonia extends Block {
		public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
		private static final VoxelShape FORMA = box(2, 0, 2, 14, 10, 14);
		final Item fungo;

		public Colonia(Properties p, Item fungo) {
			super(p);
			this.fungo = fungo;
			registerDefaultState(defaultBlockState().setValue(AGE, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(AGE);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
			BlockState sotto = level.getBlockState(pos.below());
			return sotto.getBlock() instanceof TerraRicca || sotto.is(Blocks.MYCELIUM) || sotto.is(Blocks.PODZOL);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess t, BlockPos pos, Direction d, BlockPos np, BlockState ns, RandomSource r) {
			return d == Direction.DOWN && !canSurvive(s, level, pos) ? Blocks.AIR.defaultBlockState() : s;
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return s.getValue(AGE) < 3;
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
			if (level.getBlockState(pos.below()).getBlock() instanceof TerraRicca && level.getRawBrightness(pos, 0) <= 12 && r.nextInt(5) == 0)
				level.setBlock(pos, s.setValue(AGE, s.getValue(AGE) + 1), 2);
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
			if (st.is(Items.SHEARS) && s.getValue(AGE) > 0) {
				if (!level.isClientSide()) {
					Block.popResource(level, pos, new ItemStack(fungo));
					level.setBlock(pos, s.setValue(AGE, s.getValue(AGE) - 1), 3);
					level.playSound(null, pos, SoundEvents.MOOSHROOM_SHEAR, SoundSource.BLOCKS, 1F, 1F);
					st.hurtAndBreak(1, player, hand);
				}
				return InteractionResult.SUCCESS;
			}
			return super.useItemOn(st, s, level, pos, player, hand, hit);
		}
	}

	static Block colonia(String c) {
		return BuiltInRegistries.BLOCK.getValue(id(c + "_mushroom_colony"));
	}

	/** Corda: si arrampica, pende verso il basso; cliccando la corda con altra corda si allunga in fondo. */
	public static class Corda extends Block {
		public static final BooleanProperty NORTH = BlockStateProperties.NORTH, SOUTH = BlockStateProperties.SOUTH, EAST = BlockStateProperties.EAST,
			WEST = BlockStateProperties.WEST, TIED = BooleanProperty.create("tied_to_bell");
		private static final VoxelShape FORMA = box(6, 0, 6, 10, 16, 10);

		public Corda(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(NORTH, false).setValue(SOUTH, false).setValue(EAST, false).setValue(WEST, false).setValue(TIED, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(NORTH, SOUTH, EAST, WEST, TIED);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess t, BlockPos pos, Direction d, BlockPos np, BlockState ns, RandomSource r) {
			return d == Direction.DOWN ? s.setValue(TIED, ns.is(Blocks.BELL)) : s;
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
			if (st.is(asItem())) {
				BlockPos p = pos.below();
				while (level.getBlockState(p).is(this)) p = p.below();
				if (p.getY() > level.getMinY() && level.getBlockState(p).canBeReplaced()) {
					if (!level.isClientSide()) {
						level.setBlock(p, defaultBlockState(), 3);
						level.playSound(null, p, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1F, 1F);
						if (!player.isCreative()) st.shrink(1);
					}
					return InteractionResult.SUCCESS;
				}
			}
			return super.useItemOn(st, s, level, pos, player, hand, hit);
		}
	}

	/** Rete di sicurezza: niente danni da caduta, e rimbalzo. */
	public static class Rete extends Block {
		private static final VoxelShape FORMA = box(0, 8, 0, 16, 9, 16);

		public Rete(Properties p) {
			super(p);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		public void fallOn(Level level, BlockState s, BlockPos pos, Entity e, double dist) {
			e.causeFallDamage(dist, 0F, level.damageSources().fall());
			if (!e.isSuppressingBounce() && dist > 1) {
				var v = e.getDeltaMovement();
				e.setDeltaMovement(v.x, Math.min(0.8, 0.12 * dist), v.z);
				e.needsSync = true;
			}
		}
	}

	/** Tatami: blocco orientabile in tutte le direzioni. */
	public static class Tatami extends Block {
		public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
		public static final BooleanProperty PAIRED = BooleanProperty.create("paired");

		public Tatami(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP).setValue(PAIRED, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, PAIRED);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return defaultBlockState().setValue(FACING, c.getClickedFace());
		}
	}

	/** Mezzo tatami: tappeto orientato. */
	public static class MezzoTatami extends CarpetBlock {
		public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

		public MezzoTatami(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			BlockState s = super.getStateForPlacement(c);
			return s == null ? null : s.setValue(FACING, c.getHorizontalDirection());
		}
	}

	/** Tatami intero: tappeto lungo due blocchi, come un letto. */
	public static class TatamiIntero extends CarpetBlock {
		public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
		public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;

		public TatamiIntero(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(PART, BedPart.FOOT));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, PART);
		}

		static Direction altro(BlockState s) {
			return s.getValue(PART) == BedPart.FOOT ? s.getValue(FACING) : s.getValue(FACING).getOpposite();
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			Direction d = c.getHorizontalDirection();
			BlockPos testa = c.getClickedPos().relative(d);
			if (!c.getLevel().getBlockState(testa).canBeReplaced(c) || !c.getLevel().getBlockState(testa.below()).isFaceSturdy(c.getLevel(), testa.below(), Direction.UP)) return null;
			return defaultBlockState().setValue(FACING, d);
		}

		@Override
		public void setPlacedBy(Level level, BlockPos pos, BlockState s, LivingEntity by, ItemStack st) {
			super.setPlacedBy(level, pos, s, by, st);
			if (!level.isClientSide()) level.setBlock(pos.relative(s.getValue(FACING)), s.setValue(PART, BedPart.HEAD), 3);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess t, BlockPos pos, Direction d, BlockPos np, BlockState ns, RandomSource r) {
			if (d == altro(s) && !(ns.is(this) && ns.getValue(PART) != s.getValue(PART))) return Blocks.AIR.defaultBlockState();
			return super.updateShape(s, level, t, pos, d, np, ns, r);
		}
	}

	public static void register() {
		RICH_SOIL = registerBlock("rich_soil", new TerraRicca(bp("rich_soil", Blocks.DIRT)));
		RICH_FARMLAND = registerBlock("rich_soil_farmland", new TerraRiccaArata(bp("rich_soil_farmland", Blocks.FARMLAND)));
		registerBlock("organic_compost", new Compost(bp("organic_compost", Blocks.DIRT)));
		registerBlock("brown_mushroom_colony", new Colonia(bp("brown_mushroom_colony", Blocks.BROWN_MUSHROOM), Items.BROWN_MUSHROOM));
		registerBlock("red_mushroom_colony", new Colonia(bp("red_mushroom_colony", Blocks.RED_MUSHROOM), Items.RED_MUSHROOM));
		registerBlock("rope", new Corda(bp("rope", Blocks.HAY_BLOCK).noCollision().strength(0.2F)));
		registerBlock("safety_net", new Rete(bp("safety_net", Blocks.HAY_BLOCK).strength(0.2F).noOcclusion()));
		registerBlock("straw_bale", new RotatedPillarBlock(bp("straw_bale", Blocks.HAY_BLOCK)));
		registerBlock("canvas_rug", new CarpetBlock(bp("canvas_rug", Blocks.MOSS_CARPET)));
		registerBlock("tatami", new Tatami(bp("tatami", Blocks.HAY_BLOCK)));
		registerBlock("half_tatami_mat", new MezzoTatami(bp("half_tatami_mat", Blocks.MOSS_CARPET)));
		registerBlock("full_tatami_mat", new TatamiIntero(bp("full_tatami_mat", Blocks.MOSS_CARPET)));
		Registry.register(BuiltInRegistries.ITEM, id("canvas"), new Item(ip("canvas")));

		Block padella = Registry.register(BuiltInRegistries.BLOCK, id("skillet"), new PadellaBlock(bp("skillet", Blocks.IRON_BLOCK).strength(0.5F, 6F).noOcclusion()));
		Registry.register(BuiltInRegistries.ITEM, id("skillet"), new BlockItem(padella, ip("skillet").sword(ToolMaterial.IRON, 4F, -3.1F).useBlockDescriptionPrefix()) {
			@Override
			public InteractionResult useOn(UseOnContext ctx) {
				// la padella si piazza solo accovacciandosi, come nell'originale
				if (ctx.getPlayer() == null || !ctx.getPlayer().isShiftKeyDown()) return InteractionResult.PASS;
				return super.useOn(ctx);
			}
		});
		PADELLA_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("skillet"), new BlockEntityType<>(PadellaBE::new, Set.of(padella)));
		Block fornello = BuiltInRegistries.BLOCK.getValue(id("fornello"));
		FORNELLO_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("fornello"), new BlockEntityType<>(FornelloBE::new, Set.of(fornello)));
	}
}

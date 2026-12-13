package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Vaso da agricoltura (ci crescono le colture) e fioriera (due fiori), in terracotta naturale e 16 colori, più i crudi da cuocere. */
public final class Vasi2 {
	public static BlockEntityType<BE> TIPO;
	static final List<Block> BLOCCHI = new ArrayList<>();

	private Vasi2() {
	}

	static Identifier id(String n) {
		return Identifier.fromNamespaceAndPath("riccos", n);
	}

	/** Un vaso che contiene piante: agricolo (1 coltura) o fioriera (3 fiori). */
	public static class Vaso extends BaseEntityBlock {
		public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
		/** vaso da agricoltura: 0 vuoto, 1 terra, 2 terra arata (zappa), 3 acqua (ninfea) */
		public static final net.minecraft.world.level.block.state.properties.IntegerProperty TERRA = net.minecraft.world.level.block.state.properties.IntegerProperty.create("terra", 0, 3);
		final boolean agricolo;
		private static final VoxelShape AGR = box(1, 0, 1, 15, 8, 15);
		private static final VoxelShape FIO_N = box(0, 0, 10, 16, 6, 16), FIO_S = box(0, 0, 0, 16, 6, 6), FIO_E = box(0, 0, 0, 6, 6, 16), FIO_O = box(10, 0, 0, 16, 6, 16);

		public Vaso(Properties p, boolean agricolo) {
			super(p);
			this.agricolo = agricolo;
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(TERRA, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, TERRA);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			// la fioriera si attacca al lato del blocco cliccato, come una mensola
			if (!agricolo && c.getClickedFace().getAxis().isHorizontal()) return defaultBlockState().setValue(FACING, c.getClickedFace());
			return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			if (agricolo) return AGR;
			return switch (s.getValue(FACING)) {
				case SOUTH -> FIO_S;
				case EAST -> FIO_E;
				case WEST -> FIO_O;
				default -> FIO_N;
			};
		}

		@Override
		protected RenderShape getRenderShape(BlockState s) {
			return RenderShape.MODEL;
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
			return new BE(pos, s);
		}

		@Override
		public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> t) {
			return level.isClientSide() || !agricolo ? null : createTickerHelper(t, TIPO, BE::tick);
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
			if (!(level.getBlockEntity(pos) instanceof BE be)) return InteractionResult.TRY_WITH_EMPTY_HAND;
			if (agricolo) {
				int terra = s.getValue(TERRA);
				// acqua col secchio: ci va una ninfea
				if (terra == 0 && st.is(Items.WATER_BUCKET)) {
					if (!level.isClientSide()) {
						level.setBlockAndUpdate(pos, s.setValue(TERRA, 3));
						if (!player.isCreative()) player.setItemInHand(hand, new ItemStack(Items.BUCKET));
						level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
					}
					return InteractionResult.SUCCESS;
				}
				if (terra == 3) {
					if (st.is(Items.BUCKET) && be.piante.isEmpty()) {
						if (!level.isClientSide()) {
							level.setBlockAndUpdate(pos, s.setValue(TERRA, 0));
							if (!player.isCreative()) {
								st.shrink(1);
								if (!player.getInventory().add(new ItemStack(Items.WATER_BUCKET))) Block.popResource(level, pos, new ItemStack(Items.WATER_BUCKET));
							}
							level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
						}
						return InteractionResult.SUCCESS;
					}
					if (!be.piante.isEmpty() || !(st.getItem() instanceof BlockItem nb) || !(nb.getBlock() instanceof net.minecraft.world.level.block.LilyPadBlock)) return InteractionResult.TRY_WITH_EMPTY_HAND;
					if (!level.isClientSide()) {
						be.piante.add(st.copyWithCount(1));
						if (!player.isCreative()) st.shrink(1);
						level.playSound(null, pos, SoundEvents.LILY_PAD_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
						be.aggiorna();
					}
					return InteractionResult.SUCCESS;
				}
				// riempi di terra, poi zappa
				if (terra == 0 && st.is(Items.DIRT)) {
					if (!level.isClientSide()) {
						level.setBlockAndUpdate(pos, s.setValue(TERRA, 1));
						if (!player.isCreative()) st.shrink(1);
						level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
					}
					return InteractionResult.SUCCESS;
				}
				if (terra == 1 && be.piante.isEmpty() && st.is(net.minecraft.tags.ItemTags.HOES)) {
					if (!level.isClientSide()) {
						level.setBlockAndUpdate(pos, s.setValue(TERRA, 2));
						level.playSound(null, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F);
						st.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? net.minecraft.world.entity.EquipmentSlot.MAINHAND : net.minecraft.world.entity.EquipmentSlot.OFFHAND);
					}
					return InteractionResult.SUCCESS;
				}
				// terra non zappata: fino a 4 piantine (fiori, felci, erba, alberelli) oppure una sola pianta alta 2
				if (terra == 1) {
					if (!(st.getItem() instanceof BlockItem pb)) return InteractionResult.TRY_WITH_EMPTY_HAND;
					Block pianta = pb.getBlock();
					boolean alta = pianta instanceof net.minecraft.world.level.block.DoublePlantBlock;
					if (!alta && !piantina(pianta)) return InteractionResult.TRY_WITH_EMPTY_HAND;
					if (be.alta() || be.piante.size() >= 4 || (alta && !be.piante.isEmpty())) return InteractionResult.FAIL;
					if (!level.isClientSide()) {
						be.piante.add(st.copyWithCount(1));
						if (!player.isCreative()) st.shrink(1);
						level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
						be.aggiorna();
					}
					return InteractionResult.SUCCESS;
				}
				if (terra < 2) return InteractionResult.TRY_WITH_EMPTY_HAND;
				if (st.is(Items.BONE_MEAL) && be.coltura() != null && !be.maturo()) {
					if (!level.isClientSide()) {
						be.eta = Math.min(be.coltura().getMaxAge(), be.eta + 2 + level.getRandom().nextInt(2));
						if (!player.isCreative()) st.shrink(1);
						level.levelEvent(1505, pos, 15);
						be.aggiorna();
					}
					return InteractionResult.SUCCESS;
				}
				if (!be.piante.isEmpty() || !(st.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof CropBlock)) return InteractionResult.TRY_WITH_EMPTY_HAND;
				if (!level.isClientSide()) {
					be.piante.add(st.copyWithCount(1));
					be.eta = 0;
					if (!player.isCreative()) st.shrink(1);
					level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
					be.aggiorna();
				}
				return InteractionResult.SUCCESS;
			}
			if (be.piante.size() >= 3 || !(st.getItem() instanceof BlockItem fb) || !(fb.getBlock().defaultBlockState().is(net.minecraft.tags.BlockTags.SMALL_FLOWERS) || fb.getBlock() instanceof net.minecraft.world.level.block.FlowerBedBlock)) return InteractionResult.TRY_WITH_EMPTY_HAND;
			if (!level.isClientSide()) {
				be.piante.add(st.copyWithCount(1));
				if (!player.isCreative()) st.shrink(1);
				level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
				be.aggiorna();
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!(level.getBlockEntity(pos) instanceof BE be) || be.piante.isEmpty()) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				if (agricolo && be.coltura() == null) {
					ItemStack f = be.piante.remove(be.piante.size() - 1);
					if (!player.getInventory().add(f)) Block.popResource(level, pos, f);
				} else if (agricolo) {
					if (!be.maturo()) return InteractionResult.PASS;
					// raccolto: quello che darebbe la coltura matura, poi ricresce dall'inizio
					for (ItemStack d : Block.getDrops(be.stato(), (ServerLevel) level, pos, null, player, ItemStack.EMPTY)) Block.popResource(level, pos.above(), d);
					be.eta = 0;
					level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
				} else {
					ItemStack f = be.piante.remove(be.piante.size() - 1);
					if (!player.getInventory().add(f)) Block.popResource(level, pos, f);
				}
				be.aggiorna();
			}
			return InteractionResult.SUCCESS;
		}
	}

	/** Piantine che stanno nel vaso da giardino non zappato (4 per vaso). */
	static boolean piantina(Block b) {
		BlockState d = b.defaultBlockState();
		if (b instanceof CropBlock || b instanceof net.minecraft.world.level.block.DoublePlantBlock || b instanceof net.minecraft.world.level.block.StemBlock) return false;
		return d.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS) || d.is(net.minecraft.tags.BlockTags.SAPLINGS)
			|| b instanceof net.minecraft.world.level.block.TallGrassBlock || b instanceof net.minecraft.world.level.block.BushBlock || b instanceof net.minecraft.world.level.block.MushroomBlock
			|| b instanceof net.minecraft.world.level.block.DryVegetationBlock;
	}

	public static class BE extends BlockEntity {
		public final List<ItemStack> piante = new ArrayList<>();
		public int eta;

		public BE(BlockPos pos, BlockState s) {
			super(TIPO, pos, s);
		}

		public CropBlock coltura() {
			return !piante.isEmpty() && piante.get(0).getItem() instanceof BlockItem bi && bi.getBlock() instanceof CropBlock c ? c : null;
		}

		public boolean maturo() {
			CropBlock c = coltura();
			return c != null && eta >= c.getMaxAge();
		}

		/** Lo stato del blocco da disegnare per la pianta i. */
		public BlockState stato(int i) {
			if (i >= piante.size() || !(piante.get(i).getItem() instanceof BlockItem bi)) return null;
			if (bi.getBlock() instanceof CropBlock c) return c.getStateForAge(Math.min(eta, c.getMaxAge()));
			BlockState d = bi.getBlock().defaultBlockState();
			// fiori a tappeto: pieni (4 fiori) dentro la fioriera
			if (d.hasProperty(BlockStateProperties.FLOWER_AMOUNT)) d = d.setValue(BlockStateProperties.FLOWER_AMOUNT, 4);
			if (d.hasProperty(net.minecraft.world.level.block.DoublePlantBlock.HALF)) d = d.setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER);
			return d;
		}

		public boolean ninfea() {
			return !piante.isEmpty() && piante.get(0).getItem() instanceof BlockItem bi && bi.getBlock() instanceof net.minecraft.world.level.block.LilyPadBlock;
		}

		public boolean alta() {
			return !piante.isEmpty() && piante.get(0).getItem() instanceof BlockItem bi && bi.getBlock() instanceof net.minecraft.world.level.block.DoublePlantBlock;
		}

		BlockState stato() {
			return stato(0);
		}

		public static void tick(Level level, BlockPos pos, BlockState s, BE be) {
			CropBlock c = be.coltura();
			if (c == null || be.maturo()) return;
			// circa come una coltura su terra arata bagnata
			if (level.getRandom().nextInt(1200) == 0) {
				be.eta++;
				be.aggiorna();
			}
		}

		void aggiorna() {
			setChanged();
			if (level != null) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
		}

		@Override
		protected void loadAdditional(ValueInput in) {
			super.loadAdditional(in);
			piante.clear();
			for (int i = 0; i < 4; i++) in.read("p" + i, ItemStack.OPTIONAL_CODEC).filter(st -> !st.isEmpty()).ifPresent(piante::add);
			eta = in.getIntOr("eta", 0);
		}

		@Override
		protected void saveAdditional(ValueOutput out) {
			super.saveAdditional(out);
			for (int i = 0; i < piante.size(); i++) out.store("p" + i, ItemStack.OPTIONAL_CODEC, piante.get(i));
			out.putInt("eta", eta);
		}

		@Override
		public Packet<ClientGamePacketListener> getUpdatePacket() {
			return ClientboundBlockEntityDataPacket.create(this);
		}

		@Override
		public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
			return saveWithoutMetadata(registries);
		}

		@Override
		public void preRemoveSideEffects(BlockPos pos, BlockState state) {
			super.preRemoveSideEffects(pos, state);
			if (level != null && !level.isClientSide()) {
				for (ItemStack st : piante) Block.popResource(level, pos, st);
				piante.clear();
			}
		}
	}

	static Block blocco(String n, Block b) {
		Registry.register(BuiltInRegistries.BLOCK, id(n), b);
		Registry.register(BuiltInRegistries.ITEM, id(n), new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n))).useBlockDescriptionPrefix()));
		return b;
	}

	static BlockBehaviour.Properties pr(String n, Block base) {
		return BlockBehaviour.Properties.ofFullCopy(base).noOcclusion().strength(0.6F).setId(ResourceKey.create(Registries.BLOCK, id(n)));
	}

	public static void registra() {
		for (String tipo : new String[] {"vaso_agricolo", "fioriera"}) {
			boolean agr = tipo.equals("vaso_agricolo");
			BLOCCHI.add(blocco(tipo, new Vaso(pr(tipo, Blocks.TERRACOTTA), agr)));
			for (DyeColor dc : DyeColor.values()) {
				String n = tipo + "_" + dc.getSerializedName();
				BLOCCHI.add(blocco(n, new Vaso(pr(n, BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(dc.getSerializedName() + "_terracotta"))), agr)));
			}
			// crudo: argilla da cuocere nel forno da vasaio
			blocco(tipo + "_crudo", new Vaso(pr(tipo + "_crudo", Blocks.CLAY), agr) {
				@Override
				public BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
					return null;
				}

				@Override
				protected InteractionResult useItemOn(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
					return InteractionResult.TRY_WITH_EMPTY_HAND;
				}

				@Override
				protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
					return InteractionResult.PASS;
				}
			});
		}
		blocco("vaso_fiori_crudo", new Block(pr("vaso_fiori_crudo", Blocks.CLAY).instabreak()) {
			private static final VoxelShape FORMA = box(5, 0, 5, 11, 6, 11);

			@Override
			protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
				return FORMA;
			}
		});
		TIPO = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("vaso_piante"), new BlockEntityType<>(BE::new, java.util.Set.copyOf(BLOCCHI)));
	}
}

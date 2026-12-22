package it.riccos.mod;

import java.util.List;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Muschio colorato che si allarga col farina d'ossa, nido di gallina, neve dentro piante e recinzioni, fiori alti nei vasi decorati. */
public final class Natura3 {
	public static Block NEVE, NEVE_PIANTA;
	public static BlockEntityType<NeveBE> NEVE_BE;

	private Natura3() {
	}

	static Identifier id(String n) {
		return Identifier.fromNamespaceAndPath("riccos", n);
	}

	// ======================= muschio colorato =======================

	/** Come il muschio vanilla: col farina d'ossa si allarga sui blocchi vicini e ci mette sopra il tappeto del suo colore (niente azalee). */
	public static class Muschio extends Block implements BonemealableBlock {
		private final String colore;

		public Muschio(Properties p, String colore) {
			super(p);
			this.colore = colore;
		}

		@Override
		public boolean isValidBonemealTarget(LevelReader l, BlockPos p, BlockState s, BonemealSource src) {
			return l.getBlockState(p.above()).isAir();
		}

		@Override
		public boolean isBonemealSuccess(Level l, RandomSource r, BlockPos p, BlockState s, BonemealSource src) {
			return true;
		}

		@Override
		public void performBonemeal(ServerLevel l, RandomSource r, BlockPos p, BlockState s, BonemealSource src) {
			Block tappeto = BuiltInRegistries.BLOCK.getValue(id(colore + "_moss_carpet"));
			int raggio = 1 + r.nextInt(2) + 1;
			for (int dx = -raggio; dx <= raggio; dx++)
				for (int dz = -raggio; dz <= raggio; dz++) {
					if (Math.abs(dx) == raggio && Math.abs(dz) == raggio && r.nextBoolean()) continue; // angoli un po' tondi
					for (int dy = 2; dy >= -2; dy--) {
						BlockPos q = p.offset(dx, dy, dz);
						BlockState b = l.getBlockState(q);
						if (!(b.is(BlockTags.MOSS_REPLACEABLE) || b.is(this)) || !l.getBlockState(q.above()).isAir()) continue;
						if (!b.is(this)) l.setBlock(q, defaultBlockState(), 2);
						if (r.nextFloat() < 0.35F && tappeto.defaultBlockState().canSurvive(l, q.above())) l.setBlock(q.above(), tappeto.defaultBlockState(), 2);
						break;
					}
				}
		}
	}

	// ======================= nido di gallina =======================

	public enum TipoUovo implements StringRepresentable {
		NESSUNO, BIANCO, MARRONE, BLU;

		@Override
		public String getSerializedName() {
			return name().toLowerCase();
		}

		Item item() {
			return switch (this) {
				case MARRONE -> Items.BROWN_EGG;
				case BLU -> Items.BLUE_EGG;
				default -> Items.EGG;
			};
		}

		static TipoUovo di(ItemStack s) {
			if (s.is(Items.EGG)) return BIANCO;
			if (s.is(Items.BROWN_EGG)) return MARRONE;
			if (s.is(Items.BLUE_EGG)) return BLU;
			return null;
		}
	}

	/**
	 * Nido di paglia: 4 posti per le uova (anche di tipi diversi insieme) e 3 per le piume.
	 * Le galline che stanno per fare l'uovo ci vanno da sole e lo depongono dentro (dove non sparisce), ci perdono piume
	 * e, se una gallina ci sta seduta, ogni tanto un uovo si schiude.
	 */
	public static class Nido extends Block {
		@SuppressWarnings("unchecked")
		public static final EnumProperty<TipoUovo>[] UOVO = new EnumProperty[] {
			EnumProperty.create("uovo_1", TipoUovo.class), EnumProperty.create("uovo_2", TipoUovo.class),
			EnumProperty.create("uovo_3", TipoUovo.class), EnumProperty.create("uovo_4", TipoUovo.class)};
		public static final IntegerProperty PIUME = IntegerProperty.create("piume", 0, 3);
		private static final VoxelShape FORMA = Block.box(1, 0, 1, 15, 4, 15);

		public Nido(Properties p) {
			super(p);
			BlockState d = stateDefinition.any().setValue(PIUME, 0);
			for (EnumProperty<TipoUovo> u : UOVO) d = d.setValue(u, TipoUovo.NESSUNO);
			registerDefaultState(d);
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(UOVO);
			b.add(PIUME);
		}

		/** Mette un uovo nel primo posto libero (null se è pieno). */
		static BlockState aggiungi(BlockState s, TipoUovo t) {
			for (EnumProperty<TipoUovo> u : UOVO) if (s.getValue(u) == TipoUovo.NESSUNO) return s.setValue(u, t);
			return null;
		}

		/** L'ultimo uovo messo. */
		static EnumProperty<TipoUovo> ultimo(BlockState s) {
			for (int i = UOVO.length - 1; i >= 0; i--) if (s.getValue(UOVO[i]) != TipoUovo.NESSUNO) return UOVO[i];
			return null;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
			return l.getBlockState(p.below()).isFaceSturdy(l, p.below(), Direction.UP);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState n, RandomSource r) {
			if (d == Direction.DOWN && !s.canSurvive(l, p)) return Blocks.AIR.defaultBlockState();
			return super.updateShape(s, l, t, p, d, np, n, r);
		}

		@Override
		protected void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moved) {
			if (!l.isClientSide() && !old.is(this)) l.scheduleTick(p, this, 40);
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
			TipoUovo t = TipoUovo.di(st);
			if (t == null && st.is(Items.FEATHER)) {
				if (s.getValue(PIUME) >= 3) return InteractionResult.FAIL;
				if (!l.isClientSide()) {
					l.setBlockAndUpdate(p, s.setValue(PIUME, s.getValue(PIUME) + 1));
					if (!pl.isCreative()) st.shrink(1);
					l.playSound(null, p, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 1.4F);
				}
				return InteractionResult.SUCCESS;
			}
			if (t == null) return InteractionResult.TRY_WITH_EMPTY_HAND;
			BlockState nuovo = aggiungi(s, t);
			if (nuovo == null) return InteractionResult.FAIL;
			if (!l.isClientSide()) {
				l.setBlockAndUpdate(p, nuovo);
				if (!pl.isCreative()) st.shrink(1);
				l.playSound(null, p, SoundEvents.CHICKEN_EGG, SoundSource.BLOCKS, 0.7F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}

		/** A mano vuota prendi l'ultimo uovo; accovacciato (o se non ci sono uova) prendi una piuma. */
		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
			EnumProperty<TipoUovo> u = ultimo(s);
			boolean piuma = s.getValue(PIUME) > 0 && (u == null || pl.isShiftKeyDown());
			if (u == null && !piuma) return InteractionResult.PASS;
			if (!l.isClientSide()) {
				ItemStack preso;
				if (piuma) {
					l.setBlockAndUpdate(p, s.setValue(PIUME, s.getValue(PIUME) - 1));
					preso = new ItemStack(Items.FEATHER);
				} else {
					preso = new ItemStack(s.getValue(u).item());
					l.setBlockAndUpdate(p, s.setValue(u, TipoUovo.NESSUNO));
				}
				if (!pl.getInventory().add(preso)) Block.popResource(l, p, preso);
				l.playSound(null, p, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
			l.scheduleTick(p, this, 40);
			BlockState prima = s;
			// raccoglie uova e piume cadute lì vicino (le uova rotolano nel nido)
			for (ItemEntity it : l.getEntitiesOfClass(ItemEntity.class, new AABB(p).inflate(3.0, 1.0, 3.0))) {
				ItemStack st = it.getItem();
				TipoUovo t = TipoUovo.di(st);
				while (!st.isEmpty()) {
					BlockState dopo = t != null ? aggiungi(s, t) : st.is(Items.FEATHER) && s.getValue(PIUME) < 3 ? s.setValue(PIUME, s.getValue(PIUME) + 1) : null;
					if (dopo == null) break;
					s = dopo;
					st.shrink(1);
				}
				if (st.isEmpty()) it.discard();
			}
			double cx = p.getX() + 0.5, cy = p.getY() + 0.1, cz = p.getZ() + 0.5;
			// le galline che stanno per fare l'uovo vengono al nido (se c'è posto) e lo fanno qui dentro
			boolean posto = aggiungi(s, TipoUovo.BIANCO) != null;
			boolean seduta = false;
			for (Chicken c : l.getEntitiesOfClass(Chicken.class, new AABB(p).inflate(8, 3, 8), c -> !c.isBaby() && c.isAlive())) {
				double dx = c.getX() - cx, dz = c.getZ() - cz;
				double d = dx * dx + dz * dz;
				if (d < 6.25 && Math.abs(c.getY() - p.getY()) < 1.5) {
					seduta = true;
					if (posto && c.eggTime < 1200 && c.eggTime > 1) {
						c.eggTime = 1; // depone al prossimo tick: l'uovo cade nel nido e lo raccolgo al giro dopo
						// mentre si sistema perde spesso una piuma
						if (s.getValue(PIUME) < 3 && r.nextInt(3) == 0) s = s.setValue(PIUME, s.getValue(PIUME) + 1);
					}
				} else if (posto && c.eggTime < 1200 && !c.isPassenger() && !c.isLeashed()) {
					c.getNavigation().moveTo(cx, cy, cz, 1.0);
				}
			}
			List<Chicken> galline = l.getEntitiesOfClass(Chicken.class, new AABB(p).inflate(2.0), c -> !c.isBaby());
			// una gallina vicina ogni tanto perde una piuma nel nido (circa una ogni 5 minuti)
			if (!galline.isEmpty() && s.getValue(PIUME) < 3 && r.nextInt(150) == 0) {
				s = s.setValue(PIUME, s.getValue(PIUME) + 1);
			}
			// cova: solo con una gallina seduta sul nido, e di rado (così le uova si possono raccogliere)
			EnumProperty<TipoUovo> u = ultimo(s);
			if (u != null && seduta && r.nextInt(200) == 0) {
				Chicken pulcino = (Chicken) BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("chicken")).create(l, EntitySpawnReason.BREEDING);
				if (pulcino != null) {
					pulcino.setAge(-24000);
					pulcino.snapTo(p.getX() + 0.5, p.getY() + 0.2, p.getZ() + 0.5, r.nextFloat() * 360F, 0);
					l.addFreshEntity(pulcino);
					l.playSound(null, p, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 0.7F, 1.4F);
					s = s.setValue(u, TipoUovo.NESSUNO);
				}
			}
			if (s != prima) l.setBlockAndUpdate(p, s);
		}
	}

	// ======================= neve dentro piante e recinzioni (come in Bedrock) =======================

	/** Blocchi che possono stare dentro la neve: piante basse, staccionate, cancelli, pannelli e sbarre. */
	public static boolean accettaNeve(BlockState s) {
		Block b = s.getBlock();
		if (b instanceof DoublePlantBlock || b instanceof CropBlock || b instanceof StemBlock) return false;
		if (b instanceof VegetationBlock && !(b instanceof LilyPadBlock)) return !s.hasProperty(BlockStateProperties.WATERLOGGED) || !s.getValue(BlockStateProperties.WATERLOGGED);
		if (b instanceof FenceBlock || b instanceof FenceGateBlock || b instanceof IronBarsBlock) return !s.hasProperty(BlockStateProperties.WATERLOGGED) || !s.getValue(BlockStateProperties.WATERLOGGED);
		return false;
	}

	public static class NeveBE extends BlockEntity {
		public BlockState dentro = Blocks.AIR.defaultBlockState();

		public NeveBE(BlockPos p, BlockState s) {
			super(NEVE_BE, p, s);
		}

		void aggiorna() {
			setChanged();
			if (level != null) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
		}

		@Override
		protected void loadAdditional(ValueInput in) {
			super.loadAdditional(in);
			dentro = in.read("dentro", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
		}

		@Override
		protected void saveAdditional(ValueOutput out) {
			super.saveAdditional(out);
			out.store("dentro", BlockState.CODEC, dentro);
		}

		@Override
		public Packet<ClientGamePacketListener> getUpdatePacket() {
			return ClientboundBlockEntityDataPacket.create(this);
		}

		@Override
		public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
			return saveWithoutMetadata(registries);
		}
	}

	public static class Neve extends BaseEntityBlock {
		public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
		/** Le piante più comuni stanno nello stato (modello fisso, niente blocco-entità da disegnare ogni frame); 0 = altro, nel blocco-entità. */
		public static final IntegerProperty PIANTA = IntegerProperty.create("pianta", 0, 6);
		static final Block[] PIANTE = {null, Blocks.SHORT_GRASS, Blocks.FERN, Blocks.BUSH, Blocks.DEAD_BUSH, Blocks.SHORT_DRY_GRASS, Blocks.TALL_DRY_GRASS};

		static int indice(BlockState s) {
			for (int i = 1; i < PIANTE.length; i++) if (s == PIANTE[i].defaultBlockState()) return i;
			return 0;
		}
		static final VoxelShape[] STRATI = new VoxelShape[9];

		static {
			for (int i = 0; i <= 8; i++) STRATI[i] = Block.box(0, 0, 0, 16, i * 2, 16);
		}

		public Neve(Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(LAYERS, 1).setValue(PIANTA, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(LAYERS, PIANTA);
		}

		@Override
		protected RenderShape getRenderShape(BlockState s) {
			return RenderShape.MODEL;
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
			return s.getValue(PIANTA) == 0 ? new NeveBE(p, s) : null;
		}

		static BlockState dentro(BlockGetter l, BlockPos p) {
			return dentro(l.getBlockState(p), l.getBlockEntity(p));
		}

		static BlockState dentro(BlockState s, BlockEntity be) {
			if (s.hasProperty(PIANTA) && s.getValue(PIANTA) > 0) return PIANTE[s.getValue(PIANTA)].defaultBlockState();
			return be instanceof NeveBE n ? n.dentro : Blocks.AIR.defaultBlockState();
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			if (s.getValue(PIANTA) > 0) return STRATI[s.getValue(LAYERS)];
			return Shapes.or(STRATI[s.getValue(LAYERS)], dentro(l, p).getShape(l, p, c));
		}

		@Override
		protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			if (s.getValue(PIANTA) > 0) return STRATI[s.getValue(LAYERS) - 1];
			return Shapes.or(STRATI[s.getValue(LAYERS) - 1], dentro(l, p).getCollisionShape(l, p, c));
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
			BlockState sotto = l.getBlockState(p.below());
			return Block.isFaceFull(sotto.getCollisionShape(l, p.below()), Direction.UP) || sotto.is(BlockTags.LEAVES);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState n, RandomSource r) {
			if (s.getValue(PIANTA) > 0) {
				BlockState pianta = PIANTE[s.getValue(PIANTA)].defaultBlockState();
				if (pianta.updateShape(l, t, p, d, np, n, r).isAir()) return Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, s.getValue(LAYERS));
				if (d == Direction.DOWN && !s.canSurvive(l, p)) return pianta;
				return s;
			}
			if (!(l.getBlockEntity(p) instanceof NeveBE be)) return s;
			// appena piazzata la pianta dentro non è ancora salvata: non toccare niente
			if (be.dentro.isAir()) return s;
			BlockState nuovo = be.dentro.updateShape(l, t, p, d, np, n, r);
			if (nuovo.isAir()) return Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, s.getValue(LAYERS));
			if (nuovo != be.dentro) {
				be.dentro = nuovo;
				be.setChanged();
				if (l instanceof Level lv) lv.sendBlockUpdated(p, s, s, 3);
			}
			if (d == Direction.DOWN && !s.canSurvive(l, p)) return nuovo;
			return s;
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return true;
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
			// si scioglie con la luce, come la neve vanilla
			if (l.getBrightness(LightLayer.BLOCK, p) > 11) {
				l.setBlockAndUpdate(p, dentro(l, p));
				return;
			}
			// neve dei mondi vecchi: se dentro c'è una pianta comune, passa alla neve senza blocco-entità
			int k = s.getValue(PIANTA) > 0 ? s.getValue(PIANTA) : l.getBlockEntity(p) instanceof NeveBE be ? indice(be.dentro) : 0;
			if (k > 0) {
				l.removeBlockEntity(p);
				l.setBlock(p, NEVE_PIANTA.defaultBlockState().setValue(NevePianta.LAYERS, s.getValue(LAYERS)).setValue(NevePianta.PIANTA, k), 3);
			}
		}
	}

	/**
	 * Neve con dentro una pianta comune (erba, felce, cespugli): la pianta sta nello stato del blocco,
	 * quindi niente blocco-entità e il modello è fisso (costa come un blocco normale).
	 */
	public static class NevePianta extends Block {
		public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
		public static final IntegerProperty PIANTA = IntegerProperty.create("pianta", 1, 6);

		public NevePianta(Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(LAYERS, 1).setValue(PIANTA, 1));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(LAYERS, PIANTA);
		}

		static BlockState pianta(BlockState s) {
			return Neve.PIANTE[s.getValue(PIANTA)].defaultBlockState();
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return Neve.STRATI[s.getValue(LAYERS)];
		}

		@Override
		protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return Neve.STRATI[s.getValue(LAYERS) - 1];
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
			BlockState sotto = l.getBlockState(p.below());
			return Block.isFaceFull(sotto.getCollisionShape(l, p.below()), Direction.UP) || sotto.is(BlockTags.LEAVES);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState n, RandomSource r) {
			BlockState pianta = pianta(s);
			if (pianta.updateShape(l, t, p, d, np, n, r).isAir()) return Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, s.getValue(LAYERS));
			if (d == Direction.DOWN && !s.canSurvive(l, p)) return pianta;
			return s;
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return true;
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
			if (l.getBrightness(LightLayer.BLOCK, p) > 11) l.setBlockAndUpdate(p, pianta(s));
		}
	}

	/** Mette la neve dentro un blocco che la accetta. */
	public static boolean innevaBlocco(net.minecraft.world.level.LevelAccessor l, BlockPos p, int strati) {
		BlockState s = l.getBlockState(p);
		if (!accettaNeve(s)) return false;
		int k = Neve.indice(s);
		if (k > 0) return l.setBlock(p, NEVE_PIANTA.defaultBlockState().setValue(NevePianta.LAYERS, strati).setValue(NevePianta.PIANTA, k), 3);
		l.setBlock(p, NEVE.defaultBlockState().setValue(Neve.LAYERS, strati), 3);
		if (l.getBlockEntity(p) instanceof NeveBE be) {
			be.dentro = s;
			be.aggiorna();
			return true;
		}
		l.setBlock(p, s, 3);
		return false;
	}

	// ======================= fiori alti nei vasi decorati =======================

	/** Interfaccia aggiunta al vaso decorato vanilla (mixin): il fiore alto piantato dentro. */
	public interface FioreVaso {
		BlockState riccos$fiore();

		void riccos$setFiore(BlockState s);
	}

	public static void registra() {
		Fango.blocco("nido_gallina", Nido::new, Blocks.HAY_BLOCK);

		Identifier in = id("neve_dentro");
		NEVE = Registry.register(BuiltInRegistries.BLOCK, in, new Neve(BlockBehaviour.Properties.ofFullCopy(Blocks.SNOW).noOcclusion().setId(ResourceKey.create(Registries.BLOCK, in))));
		NEVE_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, in, new BlockEntityType<>(NeveBE::new, java.util.Set.of(NEVE)));
		Identifier ip = id("neve_pianta");
		NEVE_PIANTA = Registry.register(BuiltInRegistries.BLOCK, ip, new NevePianta(BlockBehaviour.Properties.ofFullCopy(Blocks.SNOW).noOcclusion().setId(ResourceKey.create(Registries.BLOCK, ip))));

		UseBlockCallback.EVENT.register((pl, l, h, hit) -> {
			ItemStack st = pl.getItemInHand(h);
			BlockPos p = hit.getBlockPos();
			BlockState s = l.getBlockState(p);
			// neve: sul blocco stesso, o sul terreno sotto una pianta
			if (st.is(Items.SNOW)) {
				if (s.is(NEVE) || s.is(NEVE_PIANTA)) {
					int n = s.getValue(Neve.LAYERS);
					if (n >= 8) return InteractionResult.PASS;
					if (!l.isClientSide()) {
						l.setBlockAndUpdate(p, s.setValue(Neve.LAYERS, n + 1));
						if (!pl.isCreative()) st.shrink(1);
						l.playSound(null, p, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1F, 0.8F);
					}
					return InteractionResult.SUCCESS;
				}
				BlockPos q = accettaNeve(s) ? p : (hit.getDirection() == Direction.UP && accettaNeve(l.getBlockState(p.above())) ? p.above() : null);
				if (q == null || !NEVE.defaultBlockState().canSurvive(l, q)) return InteractionResult.PASS;
				if (!l.isClientSide()) {
					if (innevaBlocco(l, q, 1)) {
						if (!pl.isCreative()) st.shrink(1);
						l.playSound(null, q, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1F, 0.8F);
					}
				}
				return InteractionResult.SUCCESS;
			}
			// vasi decorati che hanno ancora un fiore alto (funzione tolta): accovacciati a mano vuota per riprenderlo
			if (s.getBlock() instanceof DecoratedPotBlock && pl.isShiftKeyDown() && l.getBlockEntity(p) instanceof DecoratedPotBlockEntity be && be instanceof FioreVaso fv) {
				if (fv.riccos$fiore() != null && st.isEmpty()) {
					if (!l.isClientSide()) {
						ItemStack fiore = new ItemStack(fv.riccos$fiore().getBlock());
						fv.riccos$setFiore(null);
						if (!pl.getInventory().add(fiore)) Block.popResource(l, p, fiore);
						be.setChanged();
						l.sendBlockUpdated(p, s, s, 3);
						l.playSound(null, p, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1F, 1F);
					}
					return InteractionResult.SUCCESS;
				}
			}
			return InteractionResult.PASS;
		});

		// rompendo la neve resta la pianta (come in Bedrock); rompendo il vaso esce anche il fiore
		PlayerBlockBreakEvents.BEFORE.register((l, pl, p, s, be) -> {
			BlockState dentro = s.is(NEVE_PIANTA) ? NevePianta.pianta(s) : s.is(NEVE) ? Neve.dentro(s, be) : null;
			if (dentro != null && !dentro.isAir()) {
				l.levelEvent(2001, p, Block.getId(s));
				if (!pl.isCreative()) Block.popResource(l, p, new ItemStack(Items.SNOWBALL, s.getValue(Neve.LAYERS)));
				l.setBlock(p, dentro, 3);
				return false;
			}
			return true;
		});
		PlayerBlockBreakEvents.AFTER.register((l, pl, p, s, be) -> {
			if (be instanceof FioreVaso fv && fv.riccos$fiore() != null && !pl.isCreative())
				Block.popResource(l, p, new ItemStack(fv.riccos$fiore().getBlock()));
		});
	}
}

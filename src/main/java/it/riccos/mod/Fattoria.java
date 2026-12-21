package it.riccos.mod;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Fattoria: falci, abbeveratoio, mangiatoia, paglia sciolta e cancello largo. */
public class Fattoria {
	static Identifier id(String n) {
		return Identifier.fromNamespaceAndPath("riccos", n);
	}

	// ======================= falce =======================

	/** Falce: col tasto destro raccoglie le colture mature in 3x3 e le ripianta, senza toccare la terra. */
	public static class Falce extends Item {
		public Falce(Properties p) {
			super(p);
		}

		@Override
		public InteractionResult useOn(UseOnContext c) {
			Level l = c.getLevel();
			BlockPos centro = c.getClickedPos();
			if (!(l.getBlockState(centro).getBlock() instanceof CropBlock)) centro = centro.above();
			if (!(l.getBlockState(centro).getBlock() instanceof CropBlock)) return InteractionResult.PASS;
			if (l.isClientSide()) return InteractionResult.SUCCESS;
			ServerLevel sl = (ServerLevel) l;
			Player pl = c.getPlayer();
			ItemStack falce = c.getItemInHand();
			int raccolte = 0;
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++) {
					BlockPos p = centro.offset(dx, 0, dz);
					BlockState s = l.getBlockState(p);
					if (!(s.getBlock() instanceof CropBlock coltura) || !coltura.isMaxAge(s)) continue;
					List<ItemStack> drops = Block.getDrops(s, sl, p, null, pl, falce);
					// un seme torna nella terra: la coltura riparte da capo
					Item seme = s.getBlock().asItem();
					for (ItemStack d : drops) if (d.is(seme)) {
						d.shrink(1);
						break;
					}
					l.setBlock(p, coltura.getStateForAge(0), Block.UPDATE_ALL);
					l.gameEvent(pl, GameEvent.BLOCK_CHANGE, p);
					for (ItemStack d : drops) if (!d.isEmpty()) Block.popResource(l, p, d);
					raccolte++;
					if (pl != null) falce.hurtAndBreak(1, pl, c.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
					if (falce.isEmpty()) break;
				}
			if (raccolte == 0) return InteractionResult.PASS;
			l.playSound(null, centro, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1F, 0.9F);
			return InteractionResult.SUCCESS;
		}
	}

	// ======================= abbeveratoio e mangiatoia =======================

	public enum Cibo implements StringRepresentable {
		GRANO, SEMI, ORTAGGI;

		@Override
		public String getSerializedName() {
			return name().toLowerCase();
		}

		/** Un oggetto di esempio per chiedere agli animali se lo mangiano. */
		ItemStack esempio() {
			return new ItemStack(switch (this) {
				case GRANO -> Items.WHEAT;
				case SEMI -> Items.WHEAT_SEEDS;
				default -> Items.CARROT;
			});
		}

		static Cibo di(ItemStack s) {
			if (s.is(Items.WHEAT)) return GRANO;
			if (s.is(Items.WHEAT_SEEDS) || s.is(Items.BEETROOT_SEEDS) || s.is(Items.MELON_SEEDS) || s.is(Items.PUMPKIN_SEEDS) || s.is(Items.TORCHFLOWER_SEEDS)) return SEMI;
			if (s.is(Items.CARROT) || s.is(Items.POTATO) || s.is(Items.BEETROOT)) return ORTAGGI;
			return null;
		}
	}

	/** Vasca lunga: si collega ai pezzi uguali messi in fila. */
	public static class Vasca extends Block {
		public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
		public static final BooleanProperty INIZIO = BooleanProperty.create("collegato_inizio");
		public static final BooleanProperty FINE = BooleanProperty.create("collegato_fine");
		private static final VoxelShape X = Shapes.or(Block.box(0, 0, 2, 16, 2, 14), Block.box(0, 0, 2, 16, 10, 4), Block.box(0, 0, 12, 16, 10, 14));
		private static final VoxelShape Z = Shapes.or(Block.box(2, 0, 0, 14, 2, 16), Block.box(2, 0, 0, 4, 10, 16), Block.box(12, 0, 0, 14, 10, 16));

		public Vasca(Properties p) {
			super(p);
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(AXIS, INIZIO, FINE);
		}

		BlockState collega(BlockState s, LevelReader l, BlockPos p) {
			Direction.Axis a = s.getValue(AXIS);
			Direction neg = Direction.fromAxisAndDirection(a, Direction.AxisDirection.NEGATIVE);
			BlockState n = l.getBlockState(p.relative(neg)), q = l.getBlockState(p.relative(neg.getOpposite()));
			return s.setValue(INIZIO, n.is(this) && n.getValue(AXIS) == a).setValue(FINE, q.is(this) && q.getValue(AXIS) == a);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			// la vasca si mette di traverso davanti a chi la piazza
			BlockState s = defaultBlockState().setValue(AXIS, c.getHorizontalDirection().getClockWise().getAxis());
			BlockState n = c.getLevel().getBlockState(c.getClickedPos().relative(c.getClickedFace().getOpposite()));
			if (n.is(this) && c.getClickedFace().getAxis().isHorizontal() && c.getClickedFace().getAxis() == n.getValue(AXIS)) s = s.setValue(AXIS, n.getValue(AXIS));
			return collega(s, c.getLevel(), c.getClickedPos());
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState n, RandomSource r) {
			return d.getAxis() == s.getValue(AXIS) ? collega(s, l, p) : s;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return s.getValue(AXIS) == Direction.Axis.X ? X : Z;
		}
	}

	public enum Contenuto implements StringRepresentable {
		VUOTO, ACQUA, GRANO, SEMI, ORTAGGI;

		@Override
		public String getSerializedName() {
			return name().toLowerCase();
		}

		Cibo cibo() {
			return switch (this) {
				case GRANO -> Cibo.GRANO;
				case SEMI -> Cibo.SEMI;
				case ORTAGGI -> Cibo.ORTAGGI;
				default -> null;
			};
		}

		static Contenuto di(Cibo c) {
			return switch (c) {
				case GRANO -> GRANO;
				case SEMI -> SEMI;
				default -> ORTAGGI;
			};
		}
	}

	/**
	 * Abbeveratoio di pietra con rinforzi di ferro: col secchio d'acqua fa da abbeveratoio,
	 * con grano, semi o ortaggi (fino a 4) fa da mangiatoia. I pezzi messi in fila sono una vasca sola:
	 * acqua e cibo si vedono e si consumano in tutta la fila.
	 * Con il cibo giusto, le galline vicine fanno uova più spesso, gli adulti ogni tanto vanno in amore e i piccoli crescono prima.
	 */
	public static class Abbeveratoio extends Vasca {
		public static final EnumProperty<Contenuto> CONTENUTO = EnumProperty.create("contenuto", Contenuto.class);
		public static final IntegerProperty QUANTITA = IntegerProperty.create("quantita", 1, 4);

		public Abbeveratoio(Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X).setValue(INIZIO, false).setValue(FINE, false)
				.setValue(CONTENUTO, Contenuto.VUOTO).setValue(QUANTITA, 1));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b);
			b.add(CONTENUTO, QUANTITA);
		}

		/** Tutti i pezzi della stessa vasca (in fila e collegati). */
		List<BlockPos> fila(Level l, BlockPos p, BlockState s) {
			List<BlockPos> tutti = new java.util.ArrayList<>();
			tutti.add(p);
			Direction.Axis a = s.getValue(AXIS);
			for (Direction d : new Direction[] {Direction.fromAxisAndDirection(a, Direction.AxisDirection.NEGATIVE), Direction.fromAxisAndDirection(a, Direction.AxisDirection.POSITIVE)}) {
				BlockPos q = p.relative(d);
				for (int i = 0; i < 64; i++, q = q.relative(d)) {
					BlockState n = l.getBlockState(q);
					if (!n.is(this) || n.getValue(AXIS) != a) break;
					tutti.add(q);
				}
			}
			return tutti;
		}

		/** Mette lo stesso contenuto in tutta la vasca. */
		void riempi(Level l, BlockPos p, BlockState s, Contenuto c, int q) {
			for (BlockPos x : fila(l, p, s)) {
				BlockState n = l.getBlockState(x);
				l.setBlock(x, n.setValue(CONTENUTO, c).setValue(QUANTITA, Math.max(1, Math.min(4, q))), Block.UPDATE_ALL);
			}
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			BlockState s = super.getStateForPlacement(c);
			if (s == null) return null;
			// un pezzo nuovo prende il contenuto della vasca a cui si attacca
			Direction.Axis a = s.getValue(AXIS);
			for (Direction d : new Direction[] {Direction.fromAxisAndDirection(a, Direction.AxisDirection.NEGATIVE), Direction.fromAxisAndDirection(a, Direction.AxisDirection.POSITIVE)}) {
				BlockState n = c.getLevel().getBlockState(c.getClickedPos().relative(d));
				if (n.is(this) && n.getValue(AXIS) == a) return s.setValue(CONTENUTO, n.getValue(CONTENUTO)).setValue(QUANTITA, n.getValue(QUANTITA));
			}
			return s;
		}

		@Override
		protected void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moved) {
			if (!l.isClientSide() && !old.is(this)) l.scheduleTick(p, this, 100);
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
			Contenuto ora = s.getValue(CONTENUTO);
			if (ora == Contenuto.VUOTO && st.is(Items.WATER_BUCKET)) {
				if (!l.isClientSide()) {
					riempi(l, p, s, Contenuto.ACQUA, 4);
					if (!pl.isCreative()) pl.setItemInHand(h, new ItemStack(Items.BUCKET));
					l.playSound(null, p, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1F, 1F);
				}
				return InteractionResult.SUCCESS;
			}
			if (ora == Contenuto.ACQUA && st.is(Items.BUCKET)) {
				if (!l.isClientSide()) {
					riempi(l, p, s, Contenuto.VUOTO, 1);
					if (!pl.isCreative()) {
						st.shrink(1);
						if (!pl.getInventory().add(new ItemStack(Items.WATER_BUCKET))) Block.popResource(l, p, new ItemStack(Items.WATER_BUCKET));
					}
					l.playSound(null, p, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1F, 1F);
				}
				return InteractionResult.SUCCESS;
			}
			Cibo c = Cibo.di(st);
			if (c == null) return InteractionResult.TRY_WITH_EMPTY_HAND;
			int q = s.getValue(QUANTITA);
			boolean vuota = ora == Contenuto.VUOTO;
			if (!vuota && (ora.cibo() != c || q >= 4)) return InteractionResult.FAIL;
			if (!l.isClientSide()) {
				riempi(l, p, s, Contenuto.di(c), vuota ? 1 : q + 1);
				if (!pl.isCreative()) st.shrink(1);
				l.playSound(null, p, SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 0.8F, 1F);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
			l.scheduleTick(p, this, 100);
			Cibo c = s.getValue(CONTENUTO).cibo();
			if (c == null) return;
			ItemStack cibo = c.esempio();
			List<Animal> vicini = l.getEntitiesOfClass(Animal.class, new AABB(p).inflate(5, 2, 5), a -> a.isFood(cibo));
			if (vicini.isEmpty()) return;
			int consumo = 0;
			for (Animal a : vicini) {
				// galline: le uova arrivano circa al doppio della velocità
				if (a instanceof Chicken g && !g.isBaby()) g.eggTime = Math.max(1, g.eggTime - 100);
				// piccoli: ogni tanto mangiano e crescono
				if (a.isBaby() && r.nextInt(4) == 0) {
					a.ageUp(AgeableMobHelper.secondi(a), true);
					if (r.nextInt(3) == 0) consumo++;
				}
			}
			// adulti: ogni tanto due della stessa specie vanno in amore
			if (r.nextInt(30) == 0) {
				for (Animal a : vicini) {
					if (a.isBaby() || !a.canFallInLove() || a.getAge() != 0) continue;
					Animal b = vicini.stream().filter(x -> x != a && x.getType() == a.getType() && !x.isBaby() && x.canFallInLove() && x.getAge() == 0).findFirst().orElse(null);
					if (b == null) continue;
					a.setInLove(null);
					b.setInLove(null);
					consumo++;
					break;
				}
			}
			if (consumo > 0) {
				int q = s.getValue(QUANTITA) - consumo;
				riempi(l, p, s, q <= 0 ? Contenuto.VUOTO : s.getValue(CONTENUTO), Math.max(1, q));
				l.playSound(null, p, SoundEvents.GENERIC_EAT.value(), SoundSource.NEUTRAL, 0.5F, 1F);
			}
		}
	}

	static class AgeableMobHelper {
		/** Quanto fa crescere un pasto, come quando lo dai in mano (10% del tempo che manca). */
		static int secondi(Animal a) {
			return Math.max(1, (int) (-a.getAge() / 20 * 0.1F));
		}
	}

	// ======================= cancello largo =======================

	public enum Lato implements StringRepresentable {
		SINISTRA, DESTRA;

		@Override
		public String getSerializedName() {
			return name().toLowerCase();
		}
	}

	/** Cancello largo 2 blocchi: si apre tutto insieme, dalla parte opposta a chi lo apre. */
	public static class CancelloLargo extends Block {
		public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
		public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
		public static final EnumProperty<Lato> LATO = EnumProperty.create("lato", Lato.class);
		/** true: le ante girano verso il davanti (FACING), false: verso il dietro. */
		public static final BooleanProperty AVANTI = BooleanProperty.create("avanti");
		private static final VoxelShape CHIUSO_X = Block.box(0, 0, 6, 16, 24, 10), CHIUSO_Z = Block.box(6, 0, 0, 10, 24, 16);
		private static final VoxelShape FORMA_X = Block.box(0, 0, 6, 16, 16, 10), FORMA_Z = Block.box(6, 0, 0, 10, 16, 16);

		public CancelloLargo(Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(OPEN, false).setValue(LATO, Lato.SINISTRA).setValue(AVANTI, true));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, OPEN, LATO, AVANTI);
		}

		/** Dove sta l'altra metà. */
		static BlockPos altra(BlockState s, BlockPos p) {
			Direction verso = s.getValue(FACING).getClockWise();
			return s.getValue(LATO) == Lato.SINISTRA ? p.relative(verso) : p.relative(verso.getOpposite());
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			Direction f = c.getHorizontalDirection();
			BlockPos destra = c.getClickedPos().relative(f.getClockWise());
			if (!c.getLevel().getBlockState(destra).canBeReplaced(c)) return null;
			return defaultBlockState().setValue(FACING, f);
		}

		@Override
		public void setPlacedBy(Level l, BlockPos p, BlockState s, net.minecraft.world.entity.LivingEntity e, ItemStack st) {
			l.setBlock(altra(s, p), s.setValue(LATO, Lato.DESTRA), Block.UPDATE_ALL);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState n, RandomSource r) {
			// se l'altra metà sparisce, sparisce anche questa
			if (np.equals(altra(s, p)) && !(n.is(this) && n.getValue(LATO) != s.getValue(LATO))) return Blocks.AIR.defaultBlockState();
			return s;
		}

		@Override
		public BlockState playerWillDestroy(Level l, BlockPos p, BlockState s, Player pl) {
			// in creativa la seconda metà non deve lasciare l'oggetto
			if (!l.isClientSide() && pl.isCreative()) {
				BlockPos o = altra(s, p);
				if (l.getBlockState(o).is(this)) l.setBlock(o, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
			}
			return super.playerWillDestroy(l, p, s, pl);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
			boolean apri = !s.getValue(OPEN);
			Direction f = s.getValue(FACING);
			// si apre dalla parte opposta a chi lo apre
			double dx = pl.getX() - (p.getX() + 0.5), dz = pl.getZ() - (p.getZ() + 0.5);
			boolean avanti = dx * f.getStepX() + dz * f.getStepZ() < 0;
			BlockState n = s.setValue(OPEN, apri);
			if (apri) n = n.setValue(AVANTI, avanti);
			l.setBlock(p, n, Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
			BlockPos o = altra(s, p);
			BlockState so = l.getBlockState(o);
			if (so.is(this)) l.setBlock(o, so.setValue(OPEN, apri).setValue(AVANTI, n.getValue(AVANTI)), Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
			l.playSound(pl, p, apri ? SoundEvents.FENCE_GATE_OPEN : SoundEvents.FENCE_GATE_CLOSE, SoundSource.BLOCKS, 1F, l.getRandom().nextFloat() * 0.1F + 0.9F);
			l.gameEvent(pl, apri ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, p);
			return InteractionResult.SUCCESS;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return s.getValue(FACING).getAxis() == Direction.Axis.Z ? FORMA_X : FORMA_Z;
		}

		@Override
		protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			if (s.getValue(OPEN)) return Shapes.empty();
			return s.getValue(FACING).getAxis() == Direction.Axis.Z ? CHIUSO_X : CHIUSO_Z;
		}

		@Override
		protected boolean isPathfindable(BlockState s, net.minecraft.world.level.pathfinder.PathComputationType t) {
			return s.getValue(OPEN);
		}
	}

	// ======================= registrazione =======================

	static Block blocco(String n, java.util.function.Function<BlockBehaviour.Properties, Block> f, Block base) {
		return Fango.blocco(n, f, base);
	}

	public static void registra() {
		ToolMaterial[] mat = {ToolMaterial.COPPER, ToolMaterial.IRON, ToolMaterial.GOLD, ToolMaterial.DIAMOND, ToolMaterial.NETHERITE};
		String[] nomi = {"falce_rame", "falce_ferro", "falce_oro", "falce_diamante", "falce_netherite"};
		for (int i = 0; i < mat.length; i++) {
			ToolMaterial m = mat[i];
			Item.Properties p = new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(nomi[i])))
				.durability(m.durability()).repairable(m.repairItems()).enchantable(m.enchantmentValue());
			if (m == ToolMaterial.NETHERITE) p = p.fireResistant();
			Registry.register(BuiltInRegistries.ITEM, id(nomi[i]), new Falce(p));
		}
		blocco("abbeveratoio", p -> new Abbeveratoio(p.noOcclusion()), Blocks.STONE);
		// cancelli larghi in tutti i legni
		for (String w : new String[] {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "bamboo", "crimson", "warped", "poplar", "willow", "baobab", "palm", "charcoal"}) {
			Block base = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(w + "_fence_gate"));
			if (base == null || base == Blocks.AIR) base = BuiltInRegistries.BLOCK.getValue(id(w + "_fence_gate"));
			if (base == null || base == Blocks.AIR) base = Blocks.OAK_FENCE_GATE;
			blocco("cancello_largo_" + w, p -> new CancelloLargo(p.noOcclusion()), base);
		}
	}
}

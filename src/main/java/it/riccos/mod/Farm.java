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
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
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

/** Farm: falci, abbeveratoio, mangiatoia, paglia sciolta e cancello largo. */
public class Farm {
	static Identifier id(String n) {
		return Names.id(n);
	}

	// ======================= falce =======================

	/** Falce: col tasto destro raccoglie le colture mature in 3x3 (5x5 con Mietitura) e le ripianta, senza toccare la terra. */
	public static class Falce extends Item {
		static final net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> MIETITURA =
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT, Names.id("reaping"));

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
			int rag = l.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).get(MIETITURA)
				.map(h -> net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(h, falce)).orElse(0) > 0 ? 2 : 1;
			for (int dx = -rag; dx <= rag; dx++)
				for (int dz = -rag; dz <= rag; dz++) {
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

		static Cibo ingredient(ItemStack s) {
			if (s.is(Items.WHEAT)) return GRANO;
			if (s.is(Items.WHEAT_SEEDS) || s.is(Items.BEETROOT_SEEDS) || s.is(Items.MELON_SEEDS) || s.is(Items.PUMPKIN_SEEDS) || s.is(Items.TORCHFLOWER_SEEDS)) return SEMI;
			if (s.is(Items.CARROT) || s.is(Items.POTATO) || s.is(Items.BEETROOT)) return ORTAGGI;
			return null;
		}
	}

	/** Vasca lunga: si collega ai pezzi uguali messi in fila. */
	/**
	 * Vasca che si collega ai pezzi uguali nelle quattro direzioni (dritta, a L, a T, a croce): ogni lato è aperto
	 * se c'è un pezzo accanto, chiuso da una parete se no. Le sottoclassi danno la forma di centro, braccio e parete.
	 */
	public static class Vasca extends Block {
		public static final BooleanProperty NORD = BlockStateProperties.NORTH, EST = BlockStateProperties.EAST, SUD = BlockStateProperties.SOUTH, OVEST = BlockStateProperties.WEST;
		private final VoxelShape[] forme = new VoxelShape[16];

		public Vasca(Properties p) {
			super(p);
		}

		static BooleanProperty lato(Direction d) {
			return switch (d) {
				case NORTH -> NORD;
				case EAST -> EST;
				case SOUTH -> SUD;
				default -> OVEST;
			};
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(NORD, EST, SUD, OVEST);
		}

		boolean simile(BlockState n) {
			return n.getBlock().getClass() == getClass();
		}

		BlockState collega(BlockState s, LevelReader l, BlockPos p) {
			for (Direction d : Direction.Plane.HORIZONTAL) s = s.setValue(lato(d), simile(l.getBlockState(p.relative(d))));
			return s;
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return collega(defaultBlockState(), c.getLevel(), c.getClickedPos());
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState n, RandomSource r) {
			return d.getAxis().isHorizontal() ? s.setValue(lato(d), simile(n)) : s;
		}

		/** Forma vista da nord: il centro, il braccio verso nord (se collegato) o la parete nord (se chiuso), in sedicesimi. */
		double[][] centro() {
			return new double[][] {{2, 0, 2, 14, 2, 14}};
		}

		double[][] braccio() {
			return new double[][] {{2, 0, 0, 14, 2, 2}, {2, 0, 0, 4, 10, 2}, {12, 0, 0, 14, 10, 2}};
		}

		double[][] parete() {
			return new double[][] {{2, 0, 2, 14, 10, 4}};
		}

		static VoxelShape box(double[] b, int giri) {
			double x0 = b[0], z0 = b[2], x1 = b[3], z1 = b[5];
			for (int k = 0; k < giri; k++) { // un quarto di giro in senso orario visto dall'alto: nord -> est
				double nx0 = 16 - z1, nx1 = 16 - z0, nz0 = x0, nz1 = x1;
				x0 = nx0; x1 = nx1; z0 = nz0; z1 = nz1;
			}
			return Block.box(x0, b[1], z0, x1, b[4], z1);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			int m = (s.getValue(NORD) ? 1 : 0) | (s.getValue(EST) ? 2 : 0) | (s.getValue(SUD) ? 4 : 0) | (s.getValue(OVEST) ? 8 : 0);
			VoxelShape v = forme[m];
			if (v == null) {
				v = Shapes.empty();
				for (double[] b : centro()) v = Shapes.or(v, box(b, 0));
				int k = 0;
				for (Direction d : new Direction[] {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
					for (double[] b : ((m >> k & 1) == 1 ? braccio() : parete())) v = Shapes.or(v, box(b, k));
					k++;
				}
				forme[m] = v;
			}
			return v;
		}

		/** Tutti i pezzi collegati (fino a 128). */
		static List<BlockPos> groupIndex(LevelReader l, BlockPos p) {
			List<BlockPos> tutti = new java.util.ArrayList<>();
			java.util.Set<BlockPos> visti = new java.util.HashSet<>();
			java.util.ArrayDeque<BlockPos> coda = new java.util.ArrayDeque<>();
			coda.add(p);
			visti.add(p);
			while (!coda.isEmpty() && tutti.size() < 128) {
				BlockPos q = coda.poll();
				BlockState s = l.getBlockState(q);
				if (!(s.getBlock() instanceof Vasca)) continue;
				tutti.add(q);
				for (Direction d : Direction.Plane.HORIZONTAL) {
					BlockPos n = q.relative(d);
					if (s.getValue(lato(d)) && visti.add(n)) coda.add(n);
				}
			}
			return tutti;
		}
	}

	public enum Contenuto implements StringRepresentable {
		VUOTO, ACQUA, GRANO, SEMI, ORTAGGI;

		@Override
		public String getSerializedName() {
			return name().toLowerCase();
		}

		Cibo food() {
			return switch (this) {
				case GRANO -> Cibo.GRANO;
				case SEMI -> Cibo.SEMI;
				case ORTAGGI -> Cibo.ORTAGGI;
				default -> null;
			};
		}

		static Contenuto ingredient(Cibo c) {
			return switch (c) {
				case GRANO -> GRANO;
				case SEMI -> SEMI;
				default -> ORTAGGI;
			};
		}
	}

	/**
	 * Abbeveratoio di mattoni di pietra: col secchio d'acqua si riempie, col secchio vuoto si svuota.
	 * I pezzi messi in fila sono una vasca sola: l'acqua si vede in tutta la fila. Il cibo va nella mangiatoia.
	 */
	public static class Abbeveratoio extends Vasca {
		public static final EnumProperty<Contenuto> CONTENUTO = EnumProperty.create("contenuto", Contenuto.class);
		public static final IntegerProperty QUANTITA = IntegerProperty.create("quantita", 1, 4);

		public Abbeveratoio(Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(NORD, false).setValue(EST, false).setValue(SUD, false).setValue(OVEST, false)
				.setValue(CONTENUTO, Contenuto.VUOTO).setValue(QUANTITA, 1));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b);
			b.add(CONTENUTO, QUANTITA);
		}

		/** Tutti i pezzi della stessa vasca (collegati in qualsiasi direzione). */
		List<BlockPos> fila(Level l, BlockPos p, BlockState s) {
			return groupIndex(l, p);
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
			for (Direction d : Direction.Plane.HORIZONTAL) {
				BlockState n = c.getLevel().getBlockState(c.getClickedPos().relative(d));
				if (s.getValue(lato(d)) && n.hasProperty(CONTENUTO)) return s.setValue(CONTENUTO, n.getValue(CONTENUTO)).setValue(QUANTITA, n.getValue(QUANTITA));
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
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}

		/** Abbeveratoi vecchi col cibo dentro (ora il cibo va nella mangiatoia): restituisce il cibo e si svuota. */
		@Override
		protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
			Cibo c = s.getValue(CONTENUTO).food();
			if (c == null) return;
			ItemStack st = c.esempio();
			st.setCount(s.getValue(QUANTITA));
			Block.popResource(l, p.above(), st);
			l.setBlock(p, s.setValue(CONTENUTO, Contenuto.VUOTO).setValue(QUANTITA, 1), Block.UPDATE_ALL);
		}
	}

	static class AgeableMobHelper {
		/** Quanto fa crescere un pasto, come quando lo dai in mano (10% del tempo che manca). */
		static int secondi(Animal a) {
			return Math.max(1, (int) (-a.getAge() / 20 * 0.1F));
		}
	}

	// ======================= mangiatoia di legno =======================

	public enum CiboM implements StringRepresentable {
		VUOTO, GRANO, SEMI, CAROTE, PATATE, BARBABIETOLE, MELE;

		@Override
		public String getSerializedName() {
			return name().toLowerCase();
		}

		static CiboM ingredient(ItemStack s) {
			if (s.is(Items.WHEAT)) return GRANO;
			if (s.is(Items.WHEAT_SEEDS) || s.is(Items.BEETROOT_SEEDS) || s.is(Items.MELON_SEEDS) || s.is(Items.PUMPKIN_SEEDS)
				|| s.is(Items.TORCHFLOWER_SEEDS) || s.is(Items.PITCHER_POD)) return SEMI;
			if (s.is(Items.CARROT)) return CAROTE;
			if (s.is(Items.POTATO)) return PATATE;
			if (s.is(Items.BEETROOT)) return BARBABIETOLE;
			if (s.is(Items.APPLE)) return MELE;
			return null;
		}
	}

	public static net.minecraft.world.level.block.entity.BlockEntityType<MangiatoiaBE> MANGIATOIA_BE;

	/**
	 * Mangiatoia di legno: tiene fino a 9 pile di un solo tipo di cibo (anche dalla tramoggia) e si vede cosa c'è dentro.
	 * Gli animali vicini che mangiano quel cibo ci vanno da soli: i piccoli crescono, gli adulti vanno in amore.
	 */
	public static class Mangiatoia extends Vasca implements net.minecraft.world.level.block.EntityBlock {
		public static final EnumProperty<CiboM> CIBO = EnumProperty.create("cibo", CiboM.class);
		public static final IntegerProperty LIVELLO = IntegerProperty.create("livello", 1, 4);

		public Mangiatoia(Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(NORD, false).setValue(EST, false).setValue(SUD, false).setValue(OVEST, false)
				.setValue(CIBO, CiboM.VUOTO).setValue(LIVELLO, 1));
		}

		@Override
		boolean simile(BlockState n) {
			return n.getBlock() instanceof Mangiatoia; // anche fra legni diversi
		}

		@Override
		double[][] centro() {
			return new double[][] {{3, 0, 3, 13, 6, 13}};
		}

		@Override
		double[][] braccio() {
			return new double[][] {{3, 5, 0, 13, 6, 3}, {2, 5, 0, 5, 12, 3}, {11, 5, 0, 14, 12, 3}};
		}

		@Override
		double[][] parete() {
			return new double[][] {{2, 5, 2, 14, 12, 5}};
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b);
			b.add(CIBO, LIVELLO);
		}

		@Override
		public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos p, BlockState s) {
			return new MangiatoiaBE(p, s);
		}

		@Override
		@SuppressWarnings("unchecked")
		public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level l, BlockState s, net.minecraft.world.level.block.entity.BlockEntityType<T> t) {
			if (l.isClientSide() || t != MANGIATOIA_BE) return null;
			return (lv, p, st, be) -> MangiatoiaBE.tick((ServerLevel) lv, p, (MangiatoiaBE) be);
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
			if (CiboM.ingredient(st) == null || !(l.getBlockEntity(p) instanceof MangiatoiaBE be)) return InteractionResult.TRY_WITH_EMPTY_HAND;
			if (!be.accetta(st)) return InteractionResult.FAIL;
			if (!l.isClientSide()) {
				// il cibo si sparge in tutta la mangiatoia collegata, così sale tutta insieme
				ItemStack resto = MangiatoiaBE.spargi(l, p, pl.isCreative() ? st.copy() : st);
				if (!pl.isCreative()) pl.setItemInHand(h, resto);
				l.playSound(null, p, SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 0.8F, 1F);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
			if (!l.isClientSide() && l.getBlockEntity(p) instanceof MangiatoiaBE be) pl.openMenu(be);
			return InteractionResult.SUCCESS;
		}

	}

	public static class MangiatoiaBE extends net.minecraft.world.level.block.entity.BaseContainerBlockEntity {
		net.minecraft.core.NonNullList<ItemStack> items = net.minecraft.core.NonNullList.withSize(9, ItemStack.EMPTY);
		int attesa;

		public MangiatoiaBE(BlockPos p, BlockState s) {
			super(MANGIATOIA_BE, p, s);
			attesa = Math.floorMod(p.hashCode(), 80); // le mangiatoie non lavorano tutte nello stesso tick
		}

		CiboM tipo() {
			for (ItemStack i : items) if (!i.isEmpty()) return CiboM.ingredient(i);
			return CiboM.VUOTO;
		}

		int totale() {
			int n = 0;
			for (ItemStack i : items) n += i.getCount();
			return n;
		}

		boolean accetta(ItemStack st) {
			CiboM c = CiboM.ingredient(st), t = level == null ? tipo() : tipoGruppo(level, worldPosition);
			return c != null && (t == CiboM.VUOTO || t == c);
		}

		static List<MangiatoiaBE> tutte(Level l, BlockPos p) {
			List<MangiatoiaBE> out = new java.util.ArrayList<>();
			for (BlockPos q : Vasca.groupIndex(l, p)) if (l.getBlockEntity(q) instanceof MangiatoiaBE be) out.add(be);
			return out;
		}

		static CiboM tipoGruppo(Level l, BlockPos p) {
			for (MangiatoiaBE be : tutte(l, p)) if (be.tipo() != CiboM.VUOTO) return be.tipo();
			return CiboM.VUOTO;
		}

		/** Mette il cibo un pezzo alla volta nella mangiatoia più vuota del gruppo; restituisce quello che avanza. */
		static ItemStack spargi(Level l, BlockPos p, ItemStack st) {
			List<MangiatoiaBE> g = tutte(l, p);
			boolean[] piena = new boolean[g.size()];
			muto = true;
			try {
				while (!st.isEmpty()) {
					int scelta = -1;
					for (int i = 0; i < g.size(); i++) if (!piena[i] && (scelta < 0 || g.get(i).totale() < g.get(scelta).totale())) scelta = i;
					if (scelta < 0) break;
					ItemStack uno = st.split(1);
					ItemStack r = g.get(scelta).placeIfFree(uno);
					if (!r.isEmpty()) {
						piena[scelta] = true;
						st.grow(1);
					}
				}
			} finally {
				muto = false;
			}
			refresh(l, p);
			return st;
		}

		/** Toglie un pezzo dalla mangiatoia più piena del gruppo. */
		static ItemStack prendi(Level l, BlockPos p) {
			MangiatoiaBE piu = null;
			for (MangiatoiaBE be : tutte(l, p)) if (piu == null || be.totale() > piu.totale()) piu = be;
			return piu == null ? ItemStack.EMPTY : piu.togli();
		}

		static boolean muto;

		/** Tutto il gruppo mostra lo stesso cibo e lo stesso livello (la media dei pezzi). */
		static void refresh(Level l, BlockPos p) {
			List<MangiatoiaBE> g = tutte(l, p);
			if (g.isEmpty()) return;
			int somma = 0;
			CiboM t = CiboM.VUOTO;
			for (MangiatoiaBE be : g) {
				somma += be.totale();
				if (t == CiboM.VUOTO) t = be.tipo();
			}
			int media = (somma + g.size() - 1) / g.size();
			int liv = media <= 4 ? 1 : media <= 16 ? 2 : media <= 64 ? 3 : 4;
			for (MangiatoiaBE be : g) {
				BlockState s = be.getBlockState();
				if (!s.hasProperty(Mangiatoia.CIBO)) continue;
				BlockState nuovo = s.setValue(Mangiatoia.CIBO, t).setValue(Mangiatoia.LIVELLO, liv);
				if (nuovo != s) l.setBlock(be.worldPosition, nuovo, Block.UPDATE_CLIENTS);
			}
		}

		/** Mette quanto ci sta e restituisce quello che avanza. */
		ItemStack placeIfFree(ItemStack st) {
			for (int i = 0; i < items.size() && !st.isEmpty(); i++) {
				ItemStack x = items.get(i);
				if (x.isEmpty()) {
					items.set(i, st.split(Math.min(st.getCount(), st.getMaxStackSize())));
				} else if (ItemStack.isSameItemSameComponents(x, st) && x.getCount() < x.getMaxStackSize()) {
					int n = Math.min(st.getCount(), x.getMaxStackSize() - x.getCount());
					x.grow(n);
					st.shrink(n);
				}
			}
			setChanged();
			return st;
		}

		/** Toglie un pezzo di cibo (quello che mangia l'animale). */
		ItemStack togli() {
			for (int i = items.size() - 1; i >= 0; i--) {
				ItemStack x = items.get(i);
				if (!x.isEmpty()) {
					ItemStack un = x.split(1);
					setChanged();
					return un;
				}
			}
			return ItemStack.EMPTY;
		}

		@Override
		public boolean canPlaceItem(int slot, ItemStack st) {
			if (!accetta(st)) return false;
			// tipi di semi diversi vanno bene insieme, ma non nella stessa pila
			return true;
		}

		@Override
		public void setChanged() {
			super.setChanged();
			if (level == null || level.isClientSide() || muto) return;
			refresh(level, worldPosition);
		}

		static void tick(ServerLevel l, BlockPos p, MangiatoiaBE be) {
			if (++be.attesa < 80) return;
			be.attesa = 0;
			CiboM t = tipoGruppo(l, p);
			if (t == CiboM.VUOTO) return;
			ItemStack food = ItemStack.EMPTY;
			for (MangiatoiaBE x : tutte(l, p)) {
				for (ItemStack i : x.items) if (!i.isEmpty()) { food = i.copy(); break; }
				if (!food.isEmpty()) break;
			}
			final ItemStack esempio = food;
			double cx = p.getX() + 0.5, cy = p.getY(), cz = p.getZ() + 0.5;
			List<Animal> vicini = l.getEntitiesOfClass(Animal.class, new AABB(p).inflate(7, 2, 7), a -> a.isAlive() && a.isFood(esempio));
			if (vicini.isEmpty()) return;
			int mosse = 0;
			for (Animal a : vicini) {
				boolean cavallo = CAVALLI.contains(Names.percorso(BuiltInRegistries.ENTITY_TYPE.getKey(a.getType())));
				// galline: con i semi le uova arrivano circa al doppio della velocità
				if (a instanceof Chicken g && !g.isBaby() && t == CiboM.SEMI) g.eggTime = Math.max(1, g.eggTime - 80);
				// i piccoli mangiano ogni tanto, non a ogni giro (se no svuotano la mangiatoia)
				boolean piccolo = a.isBaby() && l.getRandom().nextInt(4) == 0;
				// gli adulti vanno in amore solo se pronti, non a cavallo, e se non ce ne sono già troppi (niente allevamenti infiniti)
				boolean amore = !a.isBaby() && !cavallo && a.getAge() == 0 && a.canFallInLove()
					&& l.getEntitiesOfClass(Animal.class, new AABB(p).inflate(10, 4, 10), x -> x.getType() == a.getType()).size() < 24;
				if (!piccolo && !amore) continue;
				double d = a.distanceToSqr(cx, cy, cz);
				if (d > 2.6 * 2.6) {
					if (mosse++ < 3) a.getNavigation().moveTo(cx, cy, cz, 1.0);
					continue;
				}
				// è arrivato: mangia un pezzo
				ItemStack preso = prendi(l, p);
				if (preso.isEmpty()) return;
				a.getLookControl().setLookAt(cx, cy + 0.6, cz);
				if (piccolo) {
					a.ageUp(AgeableMobHelper.secondi(a), true);
					l.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, a.getX(), a.getY() + 0.6, a.getZ(), 4, 0.3, 0.3, 0.3, 0);
				} else {
					a.setInLove(null);
				}
				l.playSound(null, p, SoundEvents.GENERIC_EAT.value(), SoundSource.NEUTRAL, 0.6F, 0.9F + l.getRandom().nextFloat() * 0.2F);
				if (tipoGruppo(l, p) == CiboM.VUOTO) return;
			}
		}

		@Override
		protected net.minecraft.network.chat.Component getDefaultName() {
			return net.minecraft.network.chat.Component.translatable("container.riccos.mangiatoia");
		}

		@Override
		protected net.minecraft.core.NonNullList<ItemStack> getItems() {
			return items;
		}

		@Override
		protected void setItems(net.minecraft.core.NonNullList<ItemStack> l) {
			items = l;
		}

		@Override
		public int getContainerSize() {
			return 9;
		}

		@Override
		protected net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv) {
			return new net.minecraft.world.inventory.DispenserMenu(id, inv, this);
		}

		@Override
		protected void loadAdditional(net.minecraft.world.level.storage.ValueInput in) {
			super.loadAdditional(in);
			items = net.minecraft.core.NonNullList.withSize(9, ItemStack.EMPTY);
			net.minecraft.world.ContainerHelper.loadAllItems(in, items);
		}

		@Override
		protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput out) {
			super.saveAdditional(out);
			net.minecraft.world.ContainerHelper.saveAllItems(out, items);
		}

		@Override
		public void preRemoveSideEffects(BlockPos pos, BlockState state) {
			if (level != null) net.minecraft.world.Containers.dropContents(level, pos, this);
			super.preRemoveSideEffects(pos, state);
		}
	}

	/** Cavalli & co. si riproducono solo con mele e carote d'oro date a mano: dalla mangiatoia crescono soltanto. */
	static final java.util.Set<String> CAVALLI = java.util.Set.of("horse", "donkey", "mule", "llama", "trader_llama", "camel", "skeleton_horse", "zombie_horse");

	public static final String[] LEGNI_MANGIATOIA = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "bamboo", "crimson", "warped", "poplar", "willow", "baobab", "palm", "olive", "jacaranda", "beech", "palo_verde", "spirit", "void"};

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

	static Block registerBlock(String n, java.util.function.Function<BlockBehaviour.Properties, Block> f, Block base) {
		return Mud.registerBlock(n, f, base);
	}

	public static void register() {
		ToolMaterial[] mat = {ToolMaterial.COPPER, ToolMaterial.IRON, ToolMaterial.GOLD, ToolMaterial.DIAMOND, ToolMaterial.NETHERITE};
		String[] nomi = {"falce_rame", "falce_ferro", "falce_oro", "falce_diamante", "falce_netherite"};
		for (int i = 0; i < mat.length; i++) {
			ToolMaterial m = mat[i];
			Item.Properties p = new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(nomi[i])))
				.durability(m.durability()).repairable(m.repairItems()).enchantable(m.enchantmentValue());
			if (m == ToolMaterial.NETHERITE) p = p.fireResistant();
			Registry.register(BuiltInRegistries.ITEM, id(nomi[i]), new Falce(p));
		}
		registerBlock("abbeveratoio", p -> new Abbeveratoio(p.noOcclusion()), Blocks.STONE_BRICKS);
		// mangiatoie di legno
		java.util.Set<Block> mangiatoie = new java.util.HashSet<>();
		for (String w : LEGNI_MANGIATOIA) {
			Block base = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(w + "_planks"));
			if (base == null || base == Blocks.AIR) base = BuiltInRegistries.BLOCK.getValue(id(w + "_planks"));
			if (base == null || base == Blocks.AIR) base = Blocks.OAK_PLANKS;
			mangiatoie.add(registerBlock("mangiatoia_" + w, p -> new Mangiatoia(p.noOcclusion().strength(2.0F)), base));
		}
		MANGIATOIA_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("mangiatoia"), new net.minecraft.world.level.block.entity.BlockEntityType<>(MangiatoiaBE::new, mangiatoie));
		// cancelli larghi in tutti i legni
		for (String w : new String[] {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "bamboo", "crimson", "warped", "poplar", "willow", "baobab", "palm", "olive", "jacaranda", "beech", "palo_verde", "spirit", "void", "charcoal"}) {
			Block base = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(w + "_fence_gate"));
			if (base == null || base == Blocks.AIR) base = BuiltInRegistries.BLOCK.getValue(id(w + "_fence_gate"));
			if (base == null || base == Blocks.AIR) base = Blocks.OAK_FENCE_GATE;
			registerBlock("cancello_largo_" + w, p -> new CancelloLargo(p.noOcclusion()), base);
		}
	}
}

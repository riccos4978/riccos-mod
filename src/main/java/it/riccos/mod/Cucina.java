package it.riccos.mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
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
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Cucina, parte 1: pentola (sul falò), tagliere, zuppe, farina, impasto, formaggio. */
public final class Cucina {
	private Cucina() {
	}

	static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath("riccos", s);
	}

	static Item item(String s) {
		return BuiltInRegistries.ITEM.getValue(id(s));
	}

	/** Ingrediente: uno qualsiasi di questi oggetti (tiene la lista per il ricettario). */
	public record Ingr(Item[] it) implements Predicate<ItemStack> {
		@Override
		public boolean test(ItemStack st) {
			for (Item i : it) if (st.is(i)) return true;
			return false;
		}
	}

	static Predicate<ItemStack> di(Item... it) {
		return new Ingr(it);
	}

	// ---------- ricette (scritte nel codice: semplici e senza registri) ----------
	/** ingredienti senza ordine; contenitore (ciotola) o null; tempo in tick. */
	public record RicettaPentola(List<Predicate<ItemStack>> ingr, Item contenitore, Item risultato, int quanti, int tempo) {
	}

	/** ingredienti senza ordine (6 slot); risultato e quantità. */
	public record RicettaTagliere(List<Predicate<ItemStack>> ingr, Item risultato, int quanti) {
	}

	public static final List<RicettaPentola> PENTOLA = new ArrayList<>();
	public static final List<RicettaTagliere> TAGLIERE = new ArrayList<>();
	static final Map<Item, Item> CONTENITORE = new HashMap<>();
	/** Ritocchi al risultato di una ricetta (es. effetti del tè misto). */
	public static final Map<RicettaPentola, java.util.function.UnaryOperator<ItemStack>> RIFINITURA = new java.util.IdentityHashMap<>();

	/** Trova quale slot usa ogni ingrediente (ogni slot una volta sola); null se non combacia. */
	static int[] abbina(List<Predicate<ItemStack>> ingr, List<ItemStack> slot) {
		int pieni = 0;
		for (ItemStack s : slot) if (!s.isEmpty()) pieni++;
		if (pieni != ingr.size()) return null;
		int[] uso = new int[ingr.size()];
		boolean[] preso = new boolean[slot.size()];
		return abbina(ingr, slot, 0, uso, preso) ? uso : null;
	}

	private static boolean abbina(List<Predicate<ItemStack>> ingr, List<ItemStack> slot, int k, int[] uso, boolean[] preso) {
		if (k == ingr.size()) return true;
		for (int i = 0; i < slot.size(); i++)
			if (!preso[i] && !slot.get(i).isEmpty() && ingr.get(k).test(slot.get(i))) {
				preso[i] = true;
				uso[k] = i;
				if (abbina(ingr, slot, k + 1, uso, preso)) return true;
				preso[i] = false;
			}
		return false;
	}

	// ---------- pentola ----------
	public static Block PENTOLA_BLOCCO;
	public static BlockEntityType<PentolaBE> PENTOLA_BE;
	public static MenuType<PentolaMenu> PENTOLA_MENU;

	public static class PentolaBlock extends BaseEntityBlock {
		private static final VoxelShape FORMA = Shapes.or(box(2, 0, 2, 14, 10, 14), box(0, 7, 5, 16, 9, 11));
		public static final net.minecraft.world.level.block.state.properties.BooleanProperty SUPPORTO =
			net.minecraft.world.level.block.state.properties.BooleanProperty.create("supporto");

		public PentolaBlock(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH).setValue(SUPPORTO, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(HorizontalDirectionalBlock.FACING, SUPPORTO);
		}

		static boolean fuocoSotto(net.minecraft.world.level.BlockGetter l, BlockPos pos) {
			BlockState sotto = l.getBlockState(pos.below());
			return sotto.getBlock() instanceof CampfireBlock || sotto.getBlock() instanceof Cucina3.Fornello;
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext ctx) {
			return defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, ctx.getHorizontalDirection().getOpposite())
				.setValue(SUPPORTO, fuocoSotto(ctx.getLevel(), ctx.getClickedPos()));
		}

		@Override
		protected BlockState updateShape(BlockState s, net.minecraft.world.level.LevelReader level, net.minecraft.world.level.ScheduledTickAccess t, BlockPos pos,
				Direction d, BlockPos np, BlockState ns, net.minecraft.util.RandomSource r) {
			return d == Direction.DOWN ? s.setValue(SUPPORTO, fuocoSotto(level, pos)) : s;
		}

		/** Il fumo del fuoco esce dalla cima della pentola. */
		@Override
		public void animateTick(BlockState s, Level level, BlockPos pos, net.minecraft.util.RandomSource r) {
			BlockState sotto = level.getBlockState(pos.below());
			boolean acceso = (sotto.getBlock() instanceof CampfireBlock && sotto.getValue(CampfireBlock.LIT))
				|| (sotto.getBlock() instanceof Cucina3.Fornello && sotto.getValue(Cucina3.Fornello.LIT));
			if (acceso && r.nextFloat() < 0.11F)
				for (int i = 0; i < r.nextInt(2) + 2; i++)
					level.addAlwaysVisibleParticle(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
						pos.getX() + 0.5 + r.nextDouble() / 4 * (r.nextBoolean() ? 1 : -1), pos.getY() + 0.7,
						pos.getZ() + 0.5 + r.nextDouble() / 4 * (r.nextBoolean() ? 1 : -1), 0.0, 0.07, 0.0);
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
		public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
			return new PentolaBE(pos, state);
		}

		@Override
		public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> t) {
			return level.isClientSide() ? null : createTickerHelper(t, PENTOLA_BE, PentolaBE::tick);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PentolaBE be) player.openMenu(be);
			return InteractionResult.SUCCESS;
		}
	}

	/** Slot: 0-5 ingredienti, 6 piatto pronto, 7 contenitore (ciotola), 8 risultato. */
	public static class PentolaBE extends BaseContainerBlockEntity {
		private NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
		int progresso, totale, caldo;
		final ContainerData dati = new ContainerData() {
			@Override
			public int get(int i) {
				return i == 0 ? progresso : i == 1 ? totale : caldo;
			}

			@Override
			public void set(int i, int v) {
				if (i == 0) progresso = v;
				else if (i == 1) totale = v;
				else caldo = v;
			}

			@Override
			public int getCount() {
				return 3;
			}
		};

		public PentolaBE(BlockPos pos, BlockState state) {
			super(PENTOLA_BE, pos, state);
		}

		static boolean scaldata(Level level, BlockPos pos) {
			BlockState sotto = level.getBlockState(pos.below());
			return (sotto.getBlock() instanceof CampfireBlock && sotto.getValue(CampfireBlock.LIT))
				|| (sotto.getBlock() instanceof Cucina3.Fornello && sotto.getValue(Cucina3.Fornello.LIT));
		}

		static boolean sta(ItemStack in, ItemStack dentro) {
			return in.isEmpty() || (ItemStack.isSameItemSameComponents(in, dentro) && in.getCount() + dentro.getCount() <= in.getMaxStackSize());
		}

		public static void tick(Level level, BlockPos pos, BlockState s, PentolaBE be) {
			boolean prima = be.caldo == 1;
			be.caldo = scaldata(level, pos) ? 1 : 0;
			List<ItemStack> ing = be.items.subList(0, 6);
			RicettaPentola r = null;
			int[] uso = null;
			for (RicettaPentola rp : PENTOLA) {
				uso = abbina(rp.ingr(), ing);
				if (uso != null) { r = rp; break; }
			}
			boolean cambiato = prima != (be.caldo == 1);
			if (r != null && be.caldo == 1) {
				ItemStack out = new ItemStack(r.risultato(), r.quanti());
				var fin = RIFINITURA.get(r);
				if (fin != null) out = fin.apply(out);
				int dest = r.contenitore() == null ? 8 : 6;
				if (sta(be.items.get(dest), out)) {
					be.totale = r.tempo();
					if (++be.progresso >= r.tempo()) {
						be.progresso = 0;
						for (int u : uso) {
							ItemStack st = be.items.get(u);
							net.minecraft.world.item.ItemStackTemplate rt = st.getItem().getCraftingRemainder();
							ItemStack resto = rt == null ? ItemStack.EMPTY : rt.create();
							st.shrink(1);
							if (resto != null && !resto.isEmpty()) {
								if (st.isEmpty()) be.items.set(u, resto.copy());
								else Containers.dropContents(level, pos, NonNullList.of(ItemStack.EMPTY, resto.copy()));
							}
						}
						if (be.items.get(dest).isEmpty()) be.items.set(dest, out);
						else be.items.get(dest).grow(out.getCount());
						level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.6F, 1.0F);
					}
					cambiato = true;
				}
			} else if (be.progresso > 0) {
				be.progresso = 0;
				cambiato = true;
			}
			// il piatto pronto va nel risultato quando c'è il suo contenitore
			ItemStack piatto = be.items.get(6);
			if (!piatto.isEmpty()) {
				Item cont = CONTENITORE.get(piatto.getItem());
				ItemStack c = be.items.get(7);
				ItemStack uno = piatto.copyWithCount(1);
				if ((cont == null || c.is(cont)) && sta(be.items.get(8), uno)) {
					if (cont != null) c.shrink(1);
					piatto.shrink(1);
					if (be.items.get(8).isEmpty()) be.items.set(8, uno);
					else be.items.get(8).grow(1);
					cambiato = true;
				}
			}
			if (cambiato) be.setChanged();
		}

		@Override
		protected Component getDefaultName() {
			return Component.translatable("container.riccos.pentola");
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
			return 9;
		}

		@Override
		protected AbstractContainerMenu createMenu(int id, Inventory inv) {
			return new PentolaMenu(id, inv, this, dati);
		}

		@Override
		protected void loadAdditional(ValueInput in) {
			super.loadAdditional(in);
			items = NonNullList.withSize(9, ItemStack.EMPTY);
			ContainerHelper.loadAllItems(in, items);
			progresso = in.getIntOr("progresso", 0);
		}

		@Override
		protected void saveAdditional(ValueOutput out) {
			super.saveAdditional(out);
			ContainerHelper.saveAllItems(out, items);
			out.putInt("progresso", progresso);
		}

		@Override
		public void preRemoveSideEffects(BlockPos pos, BlockState state) {
			if (level != null) Containers.dropContents(level, pos, this);
			super.preRemoveSideEffects(pos, state);
		}
	}

	public static class PentolaMenu extends AbstractContainerMenu {
		final net.minecraft.world.Container c;
		final ContainerData dati;

		public PentolaMenu(int id, Inventory inv) {
			this(id, inv, new SimpleContainer(9), new SimpleContainerData(3));
		}

		public PentolaMenu(int id, Inventory inv, net.minecraft.world.Container c, ContainerData dati) {
			super(PENTOLA_MENU, id);
			this.c = c;
			this.dati = dati;
			for (int r = 0; r < 2; r++)
				for (int k = 0; k < 3; k++) addSlot(new Slot(c, r * 3 + k, 30 + k * 18, 17 + r * 18, Slot.Section.INPUT));
			addSlot(new Slot(c, 6, 124, 26, Slot.Section.CONTAINER) {
				@Override
				public boolean mayPlace(ItemStack s) {
					return false;
				}
			});
			addSlot(new Slot(c, 7, 92, 55, Slot.Section.SECOND_INPUT));
			addSlot(new Slot(c, 8, 124, 55, Slot.Section.RESULT) {
				@Override
				public boolean mayPlace(ItemStack s) {
					return false;
				}
			});
			addStandardInventorySlots(inv, 8, 84);
			addDataSlots(dati);
		}

		public boolean caldo() {
			return dati.get(2) == 1;
		}

		public int freccia() {
			int p = dati.get(0), t = dati.get(1);
			return t == 0 || p == 0 ? 0 : p * 24 / t;
		}

		@Override
		public boolean stillValid(Player p) {
			return c.stillValid(p);
		}

		@Override
		public ItemStack quickMoveStack(Player p, int i) {
			Slot s = slots.get(i);
			if (!s.hasItem()) return ItemStack.EMPTY;
			ItemStack st = s.getItem(), copia = st.copy();
			if (i < 9) {
				if (!moveItemStackTo(st, 9, 45, true)) return ItemStack.EMPTY;
			} else if (st.is(Items.BOWL)) {
				if (!moveItemStackTo(st, 7, 8, false)) return ItemStack.EMPTY;
			} else if (!moveItemStackTo(st, 0, 6, false)) return ItemStack.EMPTY;
			if (st.isEmpty()) s.setByPlayer(ItemStack.EMPTY);
			else s.setChanged();
			return copia;
		}
	}

	// ---------- tagliere ----------
	public static MenuType<TagliereMenu> TAGLIERE_MENU;

	public static class TagliereBlock extends HorizontalDirectionalBlock {
		private static final VoxelShape FORMA = box(1, 0, 1, 15, 1.75, 15);

		public TagliereBlock(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext ctx) {
			return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!level.isClientSide())
				player.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, pl) -> new TagliereMenu(id, inv, ContainerLevelAccess.create(level, pos)),
					Component.translatable("container.riccos.tagliere")));
			return InteractionResult.SUCCESS;
		}
	}

	public static class TagliereMenu extends AbstractContainerMenu {
		final SimpleContainer griglia = new SimpleContainer(6) {
			@Override
			public void setChanged() {
				super.setChanged();
				slotsChanged(this);
			}
		};
		final SimpleContainer risultato = new SimpleContainer(1);
		final ContainerLevelAccess access;
		final Player giocatore;

		public TagliereMenu(int id, Inventory inv) {
			this(id, inv, ContainerLevelAccess.NULL);
		}

		public TagliereMenu(int id, Inventory inv, ContainerLevelAccess access) {
			super(TAGLIERE_MENU, id);
			this.access = access;
			this.giocatore = inv.player;
			addSlot(new Slot(risultato, 0, 124, 35, Slot.Section.RESULT) {
				@Override
				public boolean mayPlace(ItemStack s) {
					return false;
				}

				@Override
				public void onTake(Player p, ItemStack st) {
					consuma();
					super.onTake(p, st);
				}
			});
			for (int r = 0; r < 2; r++)
				for (int k = 0; k < 3; k++) addSlot(new Slot(griglia, r * 3 + k, 30 + k * 18, 17 + r * 18, Slot.Section.INPUT));
			addStandardInventorySlots(inv, 8, 84);
		}

		RicettaTagliere trova() {
			List<ItemStack> l = new ArrayList<>();
			for (int i = 0; i < 6; i++) l.add(griglia.getItem(i));
			for (RicettaTagliere r : TAGLIERE) if (abbina(r.ingr(), l) != null) return r;
			return null;
		}

		@Override
		public void slotsChanged(net.minecraft.world.Container c) {
			if (c != griglia) return;
			RicettaTagliere r = trova();
			risultato.setItem(0, r == null ? ItemStack.EMPTY : new ItemStack(r.risultato(), r.quanti()));
		}

		void consuma() {
			RicettaTagliere r = trova();
			if (r == null) return;
			List<ItemStack> l = new ArrayList<>();
			for (int i = 0; i < 6; i++) l.add(griglia.getItem(i));
			int[] uso = abbina(r.ingr(), l);
			for (int u : uso) {
				ItemStack st = griglia.getItem(u);
				net.minecraft.world.item.ItemStackTemplate rt = st.getItem().getCraftingRemainder();
				ItemStack resto = rt == null ? ItemStack.EMPTY : rt.create();
				st.shrink(1);
				if (resto != null && !resto.isEmpty()) {
					if (st.isEmpty()) griglia.setItem(u, resto.copy());
					else if (!giocatore.getInventory().add(resto.copy()) && giocatore.level() instanceof net.minecraft.server.level.ServerLevel sl) giocatore.spawnAtLocation(sl, resto.copy());
				}
			}
			griglia.setChanged();
		}

		@Override
		public boolean stillValid(Player p) {
			return stillValid(access, p, TAGLIERE_BLOCCO);
		}

		@Override
		public void removed(Player p) {
			super.removed(p);
			access.execute((l, pos) -> clearContainer(p, griglia));
		}

		@Override
		public ItemStack quickMoveStack(Player p, int i) {
			Slot s = slots.get(i);
			if (!s.hasItem()) return ItemStack.EMPTY;
			ItemStack st = s.getItem(), copia = st.copy();
			if (i == 0) {
				// risultato: prendi quanti più possibile
				int volte = 0;
				while (s.hasItem() && volte++ < 64) {
					ItemStack r = s.getItem().copy();
					if (!moveItemStackTo(r, 7, 43, true)) break;
					consuma();
				}
				return ItemStack.EMPTY;
			}
			if (i < 7) {
				if (!moveItemStackTo(st, 7, 43, true)) return ItemStack.EMPTY;
			} else if (!moveItemStackTo(st, 1, 7, false)) return ItemStack.EMPTY;
			if (st.isEmpty()) s.setByPlayer(ItemStack.EMPTY);
			else s.setChanged();
			return copia;
		}
	}

	public static Block TAGLIERE_BLOCCO;

	// ---------- forma di formaggio ----------
	public static class Formaggio extends Block {
		public static final IntegerProperty FETTE = IntegerProperty.create("fette", 1, 4);
		private static final VoxelShape FORMA = box(2, 0, 2, 14, 6, 14);

		public Formaggio(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(FETTE, 4));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FETTE);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!player.canEat(false)) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				player.getFoodData().eat(3, 0.5F);
				level.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 1F, 1F);
				int f = s.getValue(FETTE);
				if (f > 1) level.setBlock(pos, s.setValue(FETTE, f - 1), 3);
				else level.removeBlock(pos, false);
			}
			return InteractionResult.SUCCESS;
		}
	}

	// ---------- registrazione ----------
	private static Item cibo(String n, int fame, float sat, Item resto, int stack, List<Item> tab) {
		Identifier i = id(n);
		Item.Properties p = new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).stacksTo(stack)
			.food(new FoodProperties.Builder().nutrition(fame).saturationModifier(sat).build(), Consumables.DEFAULT_FOOD);
		if (resto != null) p = p.usingConvertsTo(resto);
		Item it = Registry.register(BuiltInRegistries.ITEM, i, new Item(p));
		tab.add(it);
		return it;
	}

	private static Item semplice(String n, List<Item> tab) {
		Identifier i = id(n);
		Item it = Registry.register(BuiltInRegistries.ITEM, i, new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i))));
		tab.add(it);
		return it;
	}

	public static void registra() {
		List<Item> tab = new ArrayList<>();
		Identifier pi = id("pentola");
		PENTOLA_BLOCCO = Registry.register(BuiltInRegistries.BLOCK, pi, new PentolaBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
			.strength(1.5F).noOcclusion().setId(ResourceKey.create(Registries.BLOCK, pi))));
		tab.add(Registry.register(BuiltInRegistries.ITEM, pi, new BlockItem(PENTOLA_BLOCCO, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, pi)).useBlockDescriptionPrefix())));
		PENTOLA_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, pi, new BlockEntityType<>(PentolaBE::new, java.util.Set.of(PENTOLA_BLOCCO)));
		PENTOLA_MENU = Registry.register(BuiltInRegistries.MENU, pi, new MenuType<>(PentolaMenu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
		Identifier ti = id("tagliere");
		TAGLIERE_BLOCCO = Registry.register(BuiltInRegistries.BLOCK, ti, new TagliereBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
			.strength(1.0F).noOcclusion().setId(ResourceKey.create(Registries.BLOCK, ti))));
		tab.add(Registry.register(BuiltInRegistries.ITEM, ti, new BlockItem(TAGLIERE_BLOCCO, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ti)).useBlockDescriptionPrefix())));
		TAGLIERE_MENU = Registry.register(BuiltInRegistries.MENU, ti, new MenuType<>(TagliereMenu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));

		Identifier fi = id("forma_formaggio");
		Block forma = Registry.register(BuiltInRegistries.BLOCK, fi, new Formaggio(BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE)
			.setId(ResourceKey.create(Registries.BLOCK, fi))));
		Item formaI = Registry.register(BuiltInRegistries.ITEM, fi, new BlockItem(forma, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, fi)).stacksTo(16).useBlockDescriptionPrefix()));
		tab.add(formaI);

		Item zuppaZucca = cibo("zuppa_zucca", 6, 0.6F, Items.BOWL, 16, tab);
		Item zuppaPesce = cibo("zuppa_pesce", 7, 0.6F, Items.BOWL, 16, tab);
		Item maiale = cibo("maiale_brasato", 8, 0.6F, Items.BOWL, 16, tab);
		Item pure = cibo("pure_patate", 7, 0.6F, Items.BOWL, 16, tab);
		Item fetta = cibo("fetta_formaggio", 3, 0.5F, null, 64, tab);
		Item farina = semplice("farina", tab);
		Item impasto = semplice("impasto", tab);

		PENTOLA.add(new RicettaPentola(List.of(di(Items.PUMPKIN), di(Items.BAKED_POTATO)), Items.BOWL, zuppaZucca, 1, 200));
		PENTOLA.add(new RicettaPentola(List.of(di(Items.COOKED_SALMON, Items.COOKED_COD), di(Items.DRIED_KELP)), Items.BOWL, zuppaPesce, 1, 200));
		PENTOLA.add(new RicettaPentola(List.of(di(Items.COOKED_PORKCHOP), di(Items.APPLE)), Items.BOWL, maiale, 1, 200));
		PENTOLA.add(new RicettaPentola(List.of(di(Items.BAKED_POTATO), di(Items.BAKED_POTATO), di(Items.MILK_BUCKET)), Items.BOWL, pure, 1, 200));
		PENTOLA.add(new RicettaPentola(List.of(di(Items.MILK_BUCKET)), null, formaI, 1, 400));
		for (RicettaPentola r : PENTOLA) if (r.contenitore() != null) CONTENITORE.put(r.risultato(), r.contenitore());

		TAGLIERE.add(new RicettaTagliere(List.of(di(Items.WHEAT), di(Items.WHEAT)), farina, 2));
		TAGLIERE.add(new RicettaTagliere(List.of(di(farina), di(farina), di(Items.WATER_BUCKET)), impasto, 3));
		TAGLIERE.add(new RicettaTagliere(List.of(di(formaI)), fetta, 4));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(out -> tab.forEach(out::accept));
	}
}

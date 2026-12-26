package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Kitchen, fase 2b: salsa a 4 dosi, succhi, panini, piatti grandi, credenze, ricettario, cuoco. */
public final class Kitchen3 {
	private Kitchen3() {
	}

	static Identifier id(String s) {
		return Names.id(s);
	}

	static final List<Item> TAB = new ArrayList<>();
	public static Block PENTOLA_POI_DUMMY;

	/** Frutto del baobab: pende sotto le foglie del baobab; se le foglie sopra spariscono, cade. */
	public static class FruttoBaobab extends Block {
		static final net.minecraft.world.phys.shapes.VoxelShape FORMA = Block.box(5, 2, 5, 11, 16, 11);

		public FruttoBaobab(BlockBehaviour.Properties p) {
			super(p);
		}

		static boolean leaf(net.minecraft.world.level.block.state.BlockState s) {
			return s.is(BuiltInRegistries.BLOCK.getValue(id("baobab_leaves")));
		}

		@Override
		protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.LevelReader l, net.minecraft.core.BlockPos p) {
			return leaf(l.getBlockState(p.above()));
		}

		@Override
		protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.LevelReader l,
				net.minecraft.world.level.ScheduledTickAccess t, net.minecraft.core.BlockPos p, net.minecraft.core.Direction d, net.minecraft.core.BlockPos q,
				net.minecraft.world.level.block.state.BlockState qs, net.minecraft.util.RandomSource r) {
			return d == net.minecraft.core.Direction.UP && !canSurvive(s, l, p) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : s;
		}

		@Override
		protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.BlockGetter g,
				net.minecraft.core.BlockPos p, net.minecraft.world.phys.shapes.CollisionContext c) {
			return FORMA;
		}

		@Override
		protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.BlockGetter g,
				net.minecraft.core.BlockPos p, net.minecraft.world.phys.shapes.CollisionContext c) {
			return net.minecraft.world.phys.shapes.Shapes.empty();
		}
	}

	static Item.Properties ip(String n) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n)));
	}

	static Item reg(String n, Item i) {
		Item it = Registry.register(BuiltInRegistries.ITEM, id(n), i);
		TAB.add(it);
		return it;
	}

	static Block registerBlock(String n, Block b) {
		return Registry.register(BuiltInRegistries.BLOCK, id(n), b);
	}

	static BlockBehaviour.Properties pr(String n, Block base) {
		return BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, id(n)));
	}

	static FoodProperties food(float cosce, float sat) {
		int n = Math.round(cosce * 2);
		return new FoodProperties.Builder().nutrition(n).saturationModifier(sat / (2f * n)).build();
	}

	static Item dish(String n, float cosce, float sat, Item resto, int stack) {
		Item.Properties p = ip(n).stacksTo(stack).food(food(cosce, sat), Consumables.DEFAULT_FOOD);
		if (resto != null) p = p.usingConvertsTo(resto);
		return reg(n, new Item(p));
	}

	static Item drink(String n, float cosce, float sat, Item resto) {
		Item.Properties p = ip(n).stacksTo(16).food(food(cosce, sat), Consumables.DEFAULT_DRINK).usingConvertsTo(resto);
		return reg(n, resto == Items.GLASS_BOTTLE ? new Item(p) : new Bottles.Bottiglia(p));
	}

	static Item te(String n, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> eff, int tick) {
		var c = net.minecraft.world.item.component.Consumable.builder().consumeSeconds(1.6F)
			.animation(net.minecraft.world.item.ItemUseAnimation.DRINK).sound(SoundEvents.GENERIC_DRINK).hasConsumeParticles(false)
			.onConsume(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(new net.minecraft.world.effect.MobEffectInstance(eff, tick, 0)))
			.build();
		return reg(n, new Item(ip(n).stacksTo(16).component(DataComponents.CONSUMABLE, c).usingConvertsTo(Items.GLASS_BOTTLE)));
	}

	static Item indossabile(String n, net.minecraft.world.entity.EquipmentSlot slot) {
		var eq = net.minecraft.world.item.equipment.Equippable.builder(slot)
			.setAsset(ResourceKey.create(net.minecraft.world.item.equipment.EquipmentAssets.ROOT_ID, id(n))).build();
		return reg(n, new Item(ip(n).stacksTo(1).component(DataComponents.EQUIPPABLE, eq)));
	}

	static Item it(String n) {
		return BuiltInRegistries.ITEM.getValue(id(n));
	}

	/** Piatto grande: 4 porzioni, si mangia a mano vuota; con l'ultima torna la ciotola e restano gli avanzi. */
	public static class Banchetto extends Block {
		public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
		public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, 4);
		private static final VoxelShape FORMA = box(1, 0, 1, 15, 9, 15);
		final int fame;
		final float sat;
		final String porzione;

		public Banchetto(Properties p, float cosce, float sat, String porzione) {
			super(p);
			this.porzione = porzione;
			this.fame = Math.round(cosce * 2);
			this.sat = sat;
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(SERVINGS, 4));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, SERVINGS);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		/** Con la ciotola si prende una porzione (come Farmer's Delight). */
		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
			int n = s.getValue(SERVINGS);
			if (!st.is(Items.BOWL) || n <= 0) return super.useItemOn(st, s, level, pos, player, hand, hit);
			if (!level.isClientSide()) {
				ItemStack p = new ItemStack(BuiltInRegistries.ITEM.getValue(Names.id(porzione)));
				if (!player.isCreative()) st.shrink(1);
				if (!player.getInventory().add(p)) Block.popResource(level, pos, p);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 1.0F);
				level.setBlock(pos, s.setValue(SERVINGS, n - 1), 3);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			int n = s.getValue(SERVINGS);
			if (n == 0) {
				if (!level.isClientSide()) {
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 0.8F);
					level.removeBlock(pos, false);
				}
				return InteractionResult.SUCCESS;
			}
			if (!player.canEat(false)) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				player.getFoodData().eat(fame, sat / (2f * fame));
				level.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 1F, 1F);
				level.setBlock(pos, s.setValue(SERVINGS, n - 1), 3);
				if (n == 1 && !player.getInventory().add(new ItemStack(Items.BOWL))) Block.popResource(level, pos, new ItemStack(Items.BOWL));
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState s, Player player) {
			if (!level.isClientSide() && !player.isCreative() && s.getValue(SERVINGS) == 4)
				Block.popResource(level, pos, new ItemStack(this.asItem()));
			return super.playerWillDestroy(level, pos, s, player);
		}
	}

	/** Credenza: un barile che si piazza solo di lato. */
	public static class Credenza extends BarrelBlock {
		public Credenza(Properties p) {
			super(p);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
		}
	}

	/** Fornello in mattoni (Farmer's Delight): fonte di calore per la pentola. Si accende con l'acciarino, si spegne con la pala. */
	public static class Fornello extends net.minecraft.world.level.block.HorizontalDirectionalBlock implements net.minecraft.world.level.block.EntityBlock {
		public static final net.minecraft.world.level.block.state.properties.BooleanProperty LIT = BlockStateProperties.LIT;

		public Fornello(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, LIT);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
			boolean acceso = s.getValue(LIT);
			if (!acceso && (st.is(Items.FLINT_AND_STEEL) || st.is(Items.FIRE_CHARGE))) {
				if (!level.isClientSide()) {
					level.setBlock(pos, s.setValue(LIT, true), 11);
					level.playSound(null, pos, st.is(Items.FIRE_CHARGE) ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1F, 1F);
					if (st.is(Items.FIRE_CHARGE)) { if (!player.isCreative()) st.shrink(1); }
					else st.hurtAndBreak(1, player, hand);
				}
				return InteractionResult.SUCCESS;
			}
			if (acceso && st.is(net.minecraft.tags.ItemTags.SHOVELS)) {
				if (!level.isClientSide()) {
					level.setBlock(pos, s.setValue(LIT, false), 11);
					level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1F);
					st.hurtAndBreak(1, player, hand);
				}
				return InteractionResult.SUCCESS;
			}
			if (hit.getDirection() == Direction.UP && st.has(DataComponents.FOOD) && level.getBlockEntity(pos) instanceof FD2.FornelloBE be && be.isFree()) {
				if (!level.isClientSide()) {
					ItemStack c = player.isCreative() ? st.copy() : st;
					if (!be.placeIfFree(c)) return InteractionResult.TRY_WITH_EMPTY_HAND;
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 0.8F);
				}
				return InteractionResult.SUCCESS;
			}
			return super.useItemOn(st, s, level, pos, player, hand, hit);
		}

		@Override
		public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
			return new FD2.FornelloBE(pos, s);
		}

		@Override
		@SuppressWarnings("unchecked")
		public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState s, net.minecraft.world.level.block.entity.BlockEntityType<T> t) {
			return level.isClientSide() || t != FD2.FORNELLO_BE ? null : (l, p, st, be) -> FD2.FornelloBE.tick(l, p, st, (FD2.FornelloBE) be);
		}

		@Override
		public void animateTick(BlockState s, Level level, BlockPos pos, net.minecraft.util.RandomSource r) {
			if (!s.getValue(LIT)) return;
			if (r.nextInt(10) == 0) level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.6F, 1F, false);
			Direction f = s.getValue(FACING);
			double x = pos.getX() + 0.5 + f.getStepX() * 0.52, z = pos.getZ() + 0.5 + f.getStepZ() * 0.52;
			level.addParticle(net.minecraft.core.particles.ParticleTypes.FLAME, x + (r.nextDouble() - 0.5) * 0.4 * Math.abs(f.getStepZ()), pos.getY() + 0.3,
				z + (r.nextDouble() - 0.5) * 0.4 * Math.abs(f.getStepX()), 0, 0, 0);
		}
	}

	static String nome(Item i) {
		return new ItemStack(i).getHoverName().getString();
	}

	/** Disegni a matita dei piatti: oggetto -> carattere del font riccos:ricettario (tools/schizzi/genera_disegni.py). */
	static java.util.Map<String, Integer> DISEGNI;

	static java.util.Map<String, Integer> disegni() {
		if (DISEGNI == null) {
			DISEGNI = new java.util.HashMap<>();
			for (var e : FD.readJson("disegni.json")) DISEGNI.put(e.getAsJsonArray().get(0).getAsString(), e.getAsJsonArray().get(1).getAsInt());
		}
		return DISEGNI;
	}

	static MutableComponent pagina(Item risultato, int quanti, List<Predicate<ItemStack>> ingr, Item contenitore) {
		MutableComponent c = Component.empty();
		// in cima il disegno del piatto (un carattere alto 32 pixel, centrato con gli spazi), sotto la ricetta
		Integer cp = disegni().get(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(risultato).getPath());
		if (cp != null) c.append(Component.literal("          ")).append(Component.literal(new String(Character.toChars(cp)))
			.withStyle(st -> st.withFont(new net.minecraft.network.chat.FontDescription.Resource(net.minecraft.resources.Identifier.fromNamespaceAndPath("riccos", "font_ricettario"))))).append("\n\n\n\n");
		c.append(Component.literal(nome(risultato) + (quanti > 1 ? " x" + quanti : "")).withStyle(ChatFormatting.BOLD, ChatFormatting.DARK_RED));
		c.append("\n");
		FoodProperties f = new ItemStack(risultato).get(DataComponents.FOOD);
		if (f != null) c.append(Component.literal((f.nutrition() / 2f) + " cosce, sat. " + Math.round(f.saturation() * 10) / 10f + "\n").withStyle(ChatFormatting.DARK_GRAY));
		c.append("\n");
		if (contenitore != null) c.append("- " + nome(contenitore) + "\n");
		for (Predicate<ItemStack> p : ingr) {
			if (p instanceof Kitchen.Ingr g) {
				StringBuilder sb = new StringBuilder();
				for (int k = 0; k < g.it().length; k++) sb.append(k > 0 ? " o " : "").append(nome(g.it()[k]));
				c.append("- " + sb + "\n");
			}
		}
		return c;
	}

	static WrittenBookContent libro() {
		List<Filterable<Component>> pp = new ArrayList<>();
		pp.add(Filterable.passThrough(Component.empty()
			.append(Component.literal("Ricettario\n\n").withStyle(ChatFormatting.BOLD, ChatFormatting.DARK_RED))
			.append("Tutte le ricette della cucina.\n\nPrima la Pentola (va su un fuoco acceso), poi il Tagliere.")));
		pp.add(Filterable.passThrough(Component.literal("\n\n\n      PENTOLA").withStyle(ChatFormatting.BOLD)));
		boolean mistoFatto = false;
		for (Kitchen.RicettaPentola r : Kitchen.PENTOLA) if (Kitchen.RIFINITURA.containsKey(r)) {
			if (!mistoFatto) pp.add(Filterable.passThrough(Component.empty().append(Component.literal("Tè misto\n\n").withStyle(ChatFormatting.BOLD, ChatFormatting.DARK_RED))
				.append("- Bottiglia di vetro\n- 2 fiori secchi diversi\n- Secchio d'acqua\n\nDà entrambi gli effetti, a metà durata.")));
			mistoFatto = true;
		} else pp.add(Filterable.passThrough(pagina(r.risultato(), r.quanti(), r.ingr(), r.contenitore())));
		if (pp.size() > 100) pp = pp.subList(0, 100);
		return new WrittenBookContent(Filterable.passThrough("Ricettario"), "Cuoco", 0, pp, true);
	}

	static ResourceKey<Block> bk2(Identifier i) {
		return ResourceKey.create(Registries.BLOCK, i);
	}

	static ResourceKey<Item> ik2(Identifier i) {
		return ResourceKey.create(Registries.ITEM, i);
	}

	static void barattoli() {
		Identifier miele = id("barattolo_miele");
		RiccosMod.BARATTOLO_MIELE_ITEM = Registry.register(BuiltInRegistries.ITEM, miele, new BlockItem(RiccosMod.BARATTOLO_MIELE, new Item.Properties().setId(ik2(miele)).stacksTo(16)
			.food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.1f).build(), Consumables.HONEY_BOTTLE)
			.usingConvertsTo(BuiltInRegistries.ITEM.getValue(id("barattolo_vuoto"))).craftRemainder(BuiltInRegistries.ITEM.getValue(id("barattolo_vuoto"))).useItemDescriptionPrefix()));
		TAB.add(RiccosMod.BARATTOLO_MIELE_ITEM);
		// barattolo di lucciole (luce 8, con lucciole che volano) e barattoli di fiori secchi
		Identifier luc = id("barattolo_lucciole");
		Item[] tieniL = new Item[1];
		Block lucB = Registry.register(BuiltInRegistries.BLOCK, luc, new JarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT).noOcclusion().instabreak()
			.lightLevel(st -> 8).setId(bk2(luc)), () -> tieniL[0]) {
			@Override
			public void animateTick(BlockState st, net.minecraft.world.level.Level l, net.minecraft.core.BlockPos p, net.minecraft.util.RandomSource r) {
				if (r.nextInt(4) == 0) l.addParticle(net.minecraft.core.particles.ParticleTypes.FIREFLY, p.getX() + 0.3 + r.nextDouble() * 0.4, p.getY() + 0.2 + r.nextDouble() * 0.3, p.getZ() + 0.3 + r.nextDouble() * 0.4, 0, 0, 0);
			}
		});
		tieniL[0] = Registry.register(BuiltInRegistries.ITEM, luc, new BlockItem(lucB, new Item.Properties().setId(ik2(luc)).stacksTo(16).useItemDescriptionPrefix()));
		TAB.add(tieniL[0]);
		for (String f : new String[] {"camomilla", "margherita", "fiordaliso", "papavero", "allium", "dente_di_leone"}) {
			Identifier fi = id("barattolo_fiori_" + f);
			Item[] tf = new Item[1];
			Block fb = Registry.register(BuiltInRegistries.BLOCK, fi, new JarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT).noOcclusion().instabreak().setId(bk2(fi)), () -> tf[0]));
			tf[0] = Registry.register(BuiltInRegistries.ITEM, fi, new BlockItem(fb, new Item.Properties().setId(ik2(fi)).stacksTo(16)
				.craftRemainder(BuiltInRegistries.ITEM.getValue(id("barattolo_vuoto"))).useItemDescriptionPrefix()));
			TAB.add(tf[0]);
		}
	}

	static void cuoco() {
		ResourceKey<net.minecraft.world.entity.ai.village.poi.PoiType> poi = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, id("cuoco"));
		java.util.Set<BlockState> stati = java.util.Set.copyOf(Kitchen.PENTOLA_BLOCCO.getStateDefinition().getPossibleStates());
		var ph = Registry.registerForHolder(BuiltInRegistries.POINT_OF_INTEREST_TYPE, poi, new net.minecraft.world.entity.ai.village.poi.PoiType(stati, 1, 1));
		net.minecraft.world.entity.ai.village.poi.PoiTypes.registerBlockStates(ph, stati);
		var scambi = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<ResourceKey<net.minecraft.world.item.trading.TradeSet>>();
		for (int liv = 1; liv <= 5; liv++) scambi.put(liv, ResourceKey.create(Registries.TRADE_SET, id("cuoco/level_" + liv)));
		Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, id("cuoco"), new net.minecraft.world.entity.npc.villager.VillagerProfession(
			Component.translatable("entity.riccos.villager.cuoco"), h -> h.is(poi), h -> h.is(poi),
			com.google.common.collect.ImmutableSet.of(), com.google.common.collect.ImmutableSet.of(), SoundEvents.VILLAGER_WORK_BUTCHER, scambi));
	}

	public static void register() {
		Item pomodoro = it("pomodoro"), cipolla = it("cipolla"), lattuga = it("lattuga"), fetta = it("fetta_formaggio");
		Item sale = it("sale"), mirtilli = it("mirtilli"), fragole = it("fragole");
		barattoli();

		// salsa di pomodoro: 4 dosi, ogni uso torna la bottiglia con una dose in meno
		Item bott = reg("bottiglia_allungata", new Bottles.Bottiglia(ip("bottiglia_allungata").stacksTo(16)));
		Item s1 = reg("salsa_pomodoro_1", new Bottles.Bottiglia(ip("salsa_pomodoro_1").stacksTo(16).craftRemainder(bott)));
		Item s2 = reg("salsa_pomodoro_2", new Bottles.Bottiglia(ip("salsa_pomodoro_2").stacksTo(16).craftRemainder(s1)));
		Item s3 = reg("salsa_pomodoro_3", new Bottles.Bottiglia(ip("salsa_pomodoro_3").stacksTo(16).craftRemainder(s2)));
		Item s4 = reg("salsa_pomodoro", new Bottles.Bottiglia(ip("salsa_pomodoro").stacksTo(16).craftRemainder(s3)));
		TAB.remove(s1); TAB.remove(s2); TAB.remove(s3);
		var SALSA = Kitchen.ingredient(s4, s3, s2, s1);
		var P = Kitchen.PENTOLA;
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(pomodoro), Kitchen.ingredient(pomodoro), Kitchen.ingredient(pomodoro), Kitchen.ingredient(sale)), bott, s4, 1, 200));
		Item umido = dish("manzo_umido", 4, 9, Items.BOWL, 16);
		Item polp = dish("polpette_salsa", 4, 9, Items.BOWL, 16);
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Items.COOKED_BEEF), SALSA, Kitchen.ingredient(cipolla)), Items.BOWL, umido, 1, 200));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_MUTTON), Kitchen.ingredient(Items.BREAD), SALSA), Items.BOWL, polp, 1, 200));

		// succhi (boccali, torna la bottiglia di vetro)
		Item sAng = drink("succo_anguria", 1.5F, 1.5F, bott);
		Item sMel = drink("sidro_mele", 2, 2, bott);
		Item cioc = drink("cioccolata_calda", 2, 2, Items.GLASS_BOTTLE);
		Item sBac = drink("succo_bacche", 1.5F, 1.5F, bott);
		Item sMir = drink("succo_mirtilli", 1.5F, 1.5F, bott);
		Item sFra = drink("succo_fragole", 1.5F, 1.5F, bott);
		Item sCar = drink("succo_carota", 1.5F, 1.5F, bott);
		// frutto del baobab (si mangia anche crudo; si rimette appeso sotto le foglie del baobab) e il suo succo
		Block fruttoB = registerBlock("frutto_baobab", new FruttoBaobab(pr("frutto_baobab", net.minecraft.world.level.block.Blocks.COCOA).noCollision()));
		Item fruttoI = reg("frutto_baobab", new net.minecraft.world.item.BlockItem(fruttoB, ip("frutto_baobab").food(food(1.5F, 1.5F)).useBlockDescriptionPrefix()));
		Item sBao = drink("succo_baobab", 2, 2, bott);
		Item vetro = bott;
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Items.MELON_SLICE), Kitchen.ingredient(Items.MELON_SLICE), Kitchen.ingredient(Items.MELON_SLICE), Kitchen.ingredient(Items.SUGAR)), vetro, sAng, 1, 200));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Items.APPLE), Kitchen.ingredient(Items.APPLE), Kitchen.ingredient(Items.SUGAR)), vetro, sMel, 1, 200));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Items.COCOA_BEANS), Kitchen.ingredient(Items.COCOA_BEANS), Kitchen.ingredient(Items.MILK_BUCKET), Kitchen.ingredient(Items.SUGAR)), Items.GLASS_BOTTLE, cioc, 1, 200));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Items.SWEET_BERRIES), Kitchen.ingredient(Items.SWEET_BERRIES), Kitchen.ingredient(Items.SWEET_BERRIES), Kitchen.ingredient(Items.SUGAR)), vetro, sBac, 1, 200));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(mirtilli), Kitchen.ingredient(mirtilli), Kitchen.ingredient(mirtilli), Kitchen.ingredient(Items.SUGAR)), vetro, sMir, 1, 200));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(fragole), Kitchen.ingredient(fragole), Kitchen.ingredient(fragole), Kitchen.ingredient(Items.SUGAR)), vetro, sFra, 1, 200));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Items.CARROT), Kitchen.ingredient(Items.CARROT), Kitchen.ingredient(Items.CARROT), Kitchen.ingredient(Items.SUGAR)), vetro, sCar, 1, 200));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(fruttoI), Kitchen.ingredient(fruttoI), Kitchen.ingredient(fruttoI), Kitchen.ingredient(Items.SUGAR)), vetro, sBao, 1, 200));

		// panini al tagliere: 2 pani + fetta di formaggio + carne cotta -> 2
		var T = Kitchen.TAGLIERE;
		Object[][] panini = {{"panino_manzo", Items.COOKED_BEEF, 4F}, {"panino_maiale", Items.COOKED_PORKCHOP, 4F},
			{"panino_montone", Items.COOKED_MUTTON, 3.5F}, {"panino_pollo", Items.COOKED_CHICKEN, 3F}};
		for (Object[] p : panini) {
			float c = (Float) p[2];
			Item pan = dish((String) p[0], c, c * 2, null, 16);
			T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BREAD), Kitchen.ingredient(Items.BREAD), Kitchen.ingredient(fetta), Kitchen.ingredient((Item) p[1])), pan, 2));
			Item ver = dish(p[0] + "_verdure", c + 0.5F, c * 2 + 1, null, 16);
			T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BREAD), Kitchen.ingredient(Items.BREAD), Kitchen.ingredient(fetta), Kitchen.ingredient((Item) p[1]), Kitchen.ingredient(lattuga), Kitchen.ingredient(pomodoro)), ver, 2));
		}


		// altri cibi
		var cs = net.minecraft.world.item.component.Consumable.builder().consumeSeconds(0.8F).animation(net.minecraft.world.item.ItemUseAnimation.EAT)
			.sound(SoundEvents.GENERIC_EAT).build();
		Item carneSecca = reg("carne_secca", new Item(ip("carne_secca").stacksTo(64).food(food(2.5F, 6), cs)));
		for (Item m : new Item[] {Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_MUTTON})
			T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(m), Kitchen.ingredient(sale)), carneSecca, 2));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BREAD), Kitchen.ingredient(fetta)), dish("pane_formaggio", 3.5F, 7, null, 16), 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BREAD), Kitchen.ingredient(RiccosMod.BARATTOLO_MIELE_ITEM)), dish("pane_miele", 3.5F, 7, null, 16), 1));
		for (String g : RiccosMod.MARMELLATE)
			T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BREAD), Kitchen.ingredient(java.util.Arrays.copyOfRange(Jams.LIVELLI.get(g), 1, 5))), g.equals("chorus") ? reg("pane_marmellata_chorus", new Item(ip("pane_marmellata_chorus").stacksTo(16).food(food(3.5F, 7),
				net.minecraft.world.item.component.Consumable.builder().onConsume(new net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect(Config.raggioChorus, true)).build())))
				: dish("pane_marmellata_" + g, 3.5F, 7, null, 16), 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BAKED_POTATO), Kitchen.ingredient(Items.BAKED_POTATO), Kitchen.ingredient(Items.BAKED_POTATO), Kitchen.ingredient(Items.BAKED_POTATO),
			Kitchen.ingredient(fetta), Kitchen.ingredient(Items.COOKED_BEEF)), dish("patata_ripiena", 3.5F, 7, null, 16), 4));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BOWL), Kitchen.ingredient(fetta), Kitchen.ingredient(fetta), Kitchen.ingredient(Items.APPLE), Kitchen.ingredient(Items.SWEET_BERRIES)),
			dish("piatto_formaggi", 4, 8, Items.BOWL, 16), 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.STICK), Kitchen.ingredient(Items.STICK), Kitchen.ingredient(Items.MELON_SLICE), Kitchen.ingredient(Items.MELON_SLICE),
			Kitchen.ingredient(Items.SWEET_BERRIES), Kitchen.ingredient(Items.SWEET_BERRIES)), dish("spiedino_frutta", 2, 4, Items.STICK, 16), 2));
		// fiori essiccati e tè (boccale, torna la bottiglia di vetro)
		Object[][] tisane = {{"camomilla", net.minecraft.world.effect.MobEffects.ABSORPTION, 400}, {"margherita", net.minecraft.world.effect.MobEffects.REGENERATION, 400},
			{"fiordaliso", net.minecraft.world.effect.MobEffects.JUMP_BOOST, 400}, {"papavero", net.minecraft.world.effect.MobEffects.NIGHT_VISION, 400},
			{"allium", net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, 400}, {"dente_di_leone", net.minecraft.world.effect.MobEffects.SATURATION, 7}};
		Item misto = te("te_misto", net.minecraft.world.effect.MobEffects.ABSORPTION, 0);
		Item[] secchi = new Item[tisane.length];
		for (int k = 0; k < tisane.length; k++) {
			Object[] t = tisane[k];
			// il fiore secco si piazza: mazzo appeso sotto un blocco o al muro
			String ns = "fiore_secco_" + t[0];
			Block mazzo = registerBlock(ns, new MazzoSecco(pr(ns, Blocks.TORCH).lightLevel(st -> 0).noOcclusion()));
			Item secco = reg(ns, new net.minecraft.world.item.BlockItem(mazzo, ip(ns).useItemDescriptionPrefix()));
			secchi[k] = secco;
			@SuppressWarnings("unchecked")
			Item tea = te("te_" + t[0], (net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>) t[1], (Integer) t[2]);
			P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(secco), Kitchen.ingredient(secco), Kitchen.ingredient(Items.WATER_BUCKET)), Items.GLASS_BOTTLE, tea, 1, 200));
		}
		// tè misto: 2 fiori diversi, entrambi gli effetti a metà durata
		for (int a = 0; a < tisane.length; a++) for (int b = a + 1; b < tisane.length; b++) {
			@SuppressWarnings("unchecked")
			var ea = new net.minecraft.world.effect.MobEffectInstance((net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>) tisane[a][1], Math.max(4, (Integer) tisane[a][2] / 2), 0);
			@SuppressWarnings("unchecked")
			var eb = new net.minecraft.world.effect.MobEffectInstance((net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>) tisane[b][1], Math.max(4, (Integer) tisane[b][2] / 2), 0);
			Item fa = secchi[a], fb = secchi[b];
			var r = new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(fa), Kitchen.ingredient(fb), Kitchen.ingredient(Items.WATER_BUCKET)), Items.GLASS_BOTTLE, misto, 1, 200);
			P.add(r);
			Kitchen.RIFINITURA.put(r, st -> {
				st.set(DataComponents.CONSUMABLE, net.minecraft.world.item.component.Consumable.builder().consumeSeconds(1.6F)
					.animation(net.minecraft.world.item.ItemUseAnimation.DRINK).sound(SoundEvents.GENERIC_DRINK).hasConsumeParticles(false)
					.onConsume(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(List.of(new net.minecraft.world.effect.MobEffectInstance(ea), new net.minecraft.world.effect.MobEffectInstance(eb))))
					.build());
				st.set(DataComponents.ITEM_NAME, Component.translatable("item.riccos.te_misto.con",
					Component.translatable("fiore.riccos." + Names.percorso(BuiltInRegistries.ITEM.getKey(fa))),
					Component.translatable("fiore.riccos." + Names.percorso(BuiltInRegistries.ITEM.getKey(fb)))));
				return st;
			});
		}

		indossabile("cappello_cuoco", net.minecraft.world.entity.EquipmentSlot.HEAD);
		indossabile("grembiule", net.minecraft.world.entity.EquipmentSlot.LEGS);

		// piatti grandi a porzioni (in pentola, con la ciotola)
		Object[][] feste = {{"pollo_arrosto", 3F, 7F, "roast_chicken"}, {"prosciutto_miele", 3.5F, 8F, "honey_glazed_ham"}, {"zucca_ripiena", 3F, 7F, "stuffed_pumpkin"}};
		Item[] festeI = new Item[3];
		for (int k = 0; k < 3; k++) {
			String n = (String) feste[k][0];
			Block b = registerBlock(n, new Banchetto(pr(n, Blocks.CAKE).noOcclusion(), (Float) feste[k][1], (Float) feste[k][2], (String) feste[k][3]));
			festeI[k] = reg(n, new BlockItem(b, ip(n).stacksTo(1).useBlockDescriptionPrefix()));
		}
		var FUNGO = Kitchen.ingredient(Items.RED_MUSHROOM, Items.BROWN_MUSHROOM);
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Items.COOKED_CHICKEN), Kitchen.ingredient(Items.COOKED_CHICKEN), Kitchen.ingredient(Items.BAKED_POTATO), Kitchen.ingredient(Items.BAKED_POTATO), Kitchen.ingredient(Items.CARROT), Kitchen.ingredient(Items.CARROT)), Items.BOWL, festeI[0], 1, 400));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Items.COOKED_PORKCHOP), Kitchen.ingredient(Items.COOKED_PORKCHOP), Kitchen.ingredient(RiccosMod.BARATTOLO_MIELE_ITEM), Kitchen.ingredient(Items.APPLE), Kitchen.ingredient(Items.APPLE)), Items.BOWL, festeI[1], 1, 400));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Items.PUMPKIN), Kitchen.ingredient(Items.BAKED_POTATO), Kitchen.ingredient(Items.BAKED_POTATO), FUNGO, Kitchen.ingredient(fetta)), Items.BOWL, festeI[2], 1, 400));
		for (Kitchen.RicettaPentola r : P) if (r.contenitore() != null) Kitchen.CONTENITORE.put(r.risultato(), r.contenitore());

		// fornello in mattoni (Farmer's Delight)
		Block forn = registerBlock("fornello", new Fornello(pr("fornello", Blocks.BRICKS).lightLevel(st -> st.getValue(BlockStateProperties.LIT) ? 13 : 0)));
		reg("fornello", new BlockItem(forn, ip("fornello").useBlockDescriptionPrefix()));

		// credenze (Farmer's Delight)
		for (String l : new String[] {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "poplar", "bamboo", "crimson", "warped", "willow", "baobab", "palm", "olive", "jacaranda", "beech", "palo_verde", "spirit", "void"}) {
			String n = "credenza_" + l;
			Block b = registerBlock(n, new Credenza(pr(n, Blocks.BARREL)));
			((FabricBlockEntityType) BlockEntityTypes.BARREL).addValidBlock(b);
			reg(n, new BlockItem(b, ip(n).useBlockDescriptionPrefix()));
		}

		// ricettario
		Item libro = reg("ricettario", new WrittenBookItem(ip("ricettario").stacksTo(1)));
		net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(ctx ->
			ctx.modify(libro, b -> b.set(DataComponents.WRITTEN_BOOK_CONTENT, libro())));

		if (Config.cuoco) cuoco();
		// carne marcia nella compostiera (50%)
		net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(Items.ROTTEN_FLESH, b -> b.set(DataComponents.COMPOSTABLE,
			new net.minecraft.world.item.component.Compostable(net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COMPOSTABLE_LOW_MEDIUM))));
		if (Config.zuppe16) net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(ctx -> {
			for (Item z : new Item[] {Items.MUSHROOM_STEW, Items.RABBIT_STEW, Items.BEETROOT_SOUP, Items.SUSPICIOUS_STEW})
				ctx.modify(z, b -> b.set(DataComponents.MAX_STACK_SIZE, 16));
		});

		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.FOOD_AND_DRINKS).register(out -> TAB.forEach(out::accept));
	}
}

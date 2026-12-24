package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BeetrootBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/** Kitchen, parte 2a: pomodoro, cipolla, lattuga, riso, casse, piatti. Grafica di Farmer's Delight (MIT). */
public final class Kitchen2 {
	private Kitchen2() {
	}

	static Identifier id(String s) {
		return Names.id(s);
	}

	/** Coltura a 4 stadi (come la barbabietola). */
	public static class Coltura extends BeetrootBlock {
		final Supplier<Item> seme;

		public Coltura(Properties p, Supplier<Item> seme) {
			super(p);
			this.seme = seme;
		}

		@Override
		protected ItemLike getBaseSeedId() {
			return seme.get();
		}
		@Override
		protected void randomTick(BlockState s, net.minecraft.server.level.ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource r) {
			super.randomTick(s, level, pos, r);
			FD3.sali(level.getBlockState(pos), level, pos);
		}
	}

	/** Riso: si pianta in acqua bassa su terra/fango/terra arata, 4 stadi. */
	public static class Riso extends BushBlock implements BonemealableBlock, LiquidBlockContainer {
		public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 3);

		public Riso(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(AGE, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(AGE);
		}

		@Override
		protected boolean mayPlaceOn(BlockState s, BlockGetter l, BlockPos p) {
			return s.is(BlockTags.SUBSTRATE_OVERWORLD) || s.is(Blocks.FARMLAND) || s.is(Blocks.MUD);
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
			FluidState f = level.getFluidState(pos);
			return super.canSurvive(s, level, pos) && f.is(Fluids.WATER) && f.isSource() && level.getFluidState(pos.above()).isEmpty();
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext ctx) {
			BlockState s = defaultBlockState();
			return canSurvive(s, ctx.getLevel(), ctx.getClickedPos()) ? s : null;
		}

		@Override
		protected FluidState getFluidState(BlockState s) {
			return Fluids.WATER.getSource();
		}

		@Override
		public boolean canPlaceLiquid(net.minecraft.world.entity.LivingEntity e, BlockGetter l, BlockPos p, BlockState s, FluidState f) {
			return false;
		}

		@Override
		public boolean placeLiquid(net.minecraft.world.level.LevelAccessor l, BlockPos p, BlockState s, FluidState f) {
			return false;
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return s.getValue(AGE) < 3;
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
			if (r.nextInt(5) == 0 && level.getRawBrightness(pos, 0) >= 9) level.setBlock(pos, s.setValue(AGE, s.getValue(AGE) + 1), 2);
		}

		@Override
		public boolean isValidBonemealTarget(LevelReader l, BlockPos p, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return s.getValue(AGE) < 3;
		}

		@Override
		public boolean isBonemealSuccess(net.minecraft.world.level.Level l, RandomSource r, BlockPos p, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return true;
		}

		@Override
		public void performBonemeal(ServerLevel level, RandomSource r, BlockPos pos, BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			level.setBlock(pos, s.setValue(AGE, Math.min(3, s.getValue(AGE) + 1 + r.nextInt(2))), 2);
		}
	}

	private static final List<Item> TAB = new ArrayList<>();

	private static Block registerBlock(String n, Block b) {
		return Registry.register(BuiltInRegistries.BLOCK, id(n), b);
	}

	private static BlockBehaviour.Properties pr(String n, Block base) {
		return BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, id(n)));
	}

	static Item.Properties ip(String n) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n)));
	}

	static Item reg(String n, Item i) {
		Item it = Registry.register(BuiltInRegistries.ITEM, id(n), i);
		TAB.add(it);
		return it;
	}

	static FoodProperties food(int n, float sat) {
		return new FoodProperties.Builder().nutrition(n).saturationModifier(sat / (2f * n)).build();
	}

	/** Piatto: n = punti fame, sat = saturazione, resto = ciotola/bastoncino o null. */
	static Item dish(String nome, int n, float sat, Item resto, int stack) {
		Item.Properties p = ip(nome).stacksTo(stack).food(food(n, sat), Consumables.DEFAULT_FOOD);
		if (resto != null) p = p.usingConvertsTo(resto);
		return reg(nome, new Item(p));
	}

	static ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> pf(String n) {
		return ResourceKey.create(Registries.PLACED_FEATURE, id(n));
	}

	public static void register() {
		Item[] semi = new Item[4];
		Block pomB = registerBlock("pomodori", new Coltura(pr("pomodori", Blocks.BEETROOTS), () -> semi[0]));
		Block cipB = registerBlock("cipolle", new Coltura(pr("cipolle", Blocks.BEETROOTS), () -> semi[1]));
		Block latB = registerBlock("lattughe", new Coltura(pr("lattughe", Blocks.BEETROOTS), () -> semi[2]));
		Block risB = registerBlock("riso_pianta", new Riso(pr("riso_pianta", Blocks.SHORT_GRASS).noCollision().instabreak()));
		// semi di pomodoro e di lattuga (Farmer's Delight, MIT): si piantano i semi, il frutto si mangia
		semi[0] = reg("semi_pomodoro", new BlockItem(pomB, ip("semi_pomodoro").useItemDescriptionPrefix()));
		Item pomodoro = reg("pomodoro", new Item(ip("pomodoro").food(food(2, 1), Consumables.DEFAULT_FOOD)));
		Item cipolla = semi[1] = reg("cipolla", new BlockItem(cipB, ip("cipolla").useItemDescriptionPrefix()));
		semi[2] = reg("semi_lattuga", new BlockItem(latB, ip("semi_lattuga").useItemDescriptionPrefix()));
		Item lattuga = reg("lattuga", new Item(ip("lattuga").food(food(2, 1), Consumables.DEFAULT_FOOD)));
		Item riso = semi[3] = reg("riso", new BlockItem(risB, ip("riso").useItemDescriptionPrefix()));
		Item risoCotto = dish("riso_cotto", 2, 2, null, 64);
		Item uovo = dish("uovo_tegamino", 3, 3, null, 16);

		// piante selvatiche (per trovare i primi semi)
		for (String w : new String[] {"pomodori_selvatici", "cipolle_selvatiche", "lattughe_selvatiche"}) {
			Block b = registerBlock(w, new BushBlock(pr(w, Blocks.SHORT_GRASS).noCollision().instabreak()) {});
			reg(w, new BlockItem(b, ip(w).useBlockDescriptionPrefix()));
		}

		// casse (Farmer's Delight)
		for (String c : new String[] {"cassa_carote", "cassa_patate", "cassa_barbabietole", "cassa_lattughe", "cassa_pomodori", "cassa_cipolle"}) {
			Block b = registerBlock(c, new Block(pr(c, Blocks.OAK_PLANKS)));
			reg(c, new BlockItem(b, ip(c).useBlockDescriptionPrefix()));
		}
		Block sacco = registerBlock("sacco_riso", new Block(pr("sacco_riso", Blocks.HAY_BLOCK)));
		reg("sacco_riso", new BlockItem(sacco, ip("sacco_riso").useBlockDescriptionPrefix()));

		Item sale = BuiltInRegistries.ITEM.getValue(id("sale"));
		Item fetta = BuiltInRegistries.ITEM.getValue(id("fetta_formaggio"));
		Item mirtilli = BuiltInRegistries.ITEM.getValue(id("mirtilli"));
		Item impasto = BuiltInRegistries.ITEM.getValue(id("impasto"));
		var R = Kitchen.ingredient(riso, risoCotto);
		var CARNE = Kitchen.ingredient(Items.COOKED_BEEF, Items.COOKED_PORKCHOP);
		var PESCE = Kitchen.ingredient(Items.COOKED_SALMON, Items.COOKED_COD);
		var FUNGO = Kitchen.ingredient(Items.RED_MUSHROOM, Items.BROWN_MUSHROOM);

		// pentola
		Item zPom = dish("zuppa_pomodoro", 6, 7, Items.BOWL, 16);
		Item rZuc = dish("risotto_zucca", 7, 8, Items.BOWL, 16);
		Item rPol = dish("riso_pollo", 8, 9, Items.BOWL, 16);
		Item frit = dish("frittata", 7, 8, null, 16);
		Item spez = dish("spezzatino_montone", 8, 9, Items.BOWL, 16);
		var P = Kitchen.PENTOLA;
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(pomodoro), Kitchen.ingredient(pomodoro), Kitchen.ingredient(Items.BAKED_POTATO)), Items.BOWL, zPom, 1, 200));
		P.add(new Kitchen.RicettaPentola(List.of(R, Kitchen.ingredient(Items.PUMPKIN), Kitchen.ingredient(cipolla)), Items.BOWL, rZuc, 1, 200));
		P.add(new Kitchen.RicettaPentola(List.of(R, Kitchen.ingredient(Items.COOKED_CHICKEN), Kitchen.ingredient(Items.CARROT)), Items.BOWL, rPol, 1, 200));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Items.EGG), Kitchen.ingredient(fetta), Kitchen.ingredient(cipolla)), null, frit, 1, 200));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Items.COOKED_MUTTON), Kitchen.ingredient(Items.POTATO), Kitchen.ingredient(Items.CARROT), Kitchen.ingredient(pomodoro)), Items.BOWL, spez, 1, 200));
		for (Kitchen.RicettaPentola r : P) if (r.contenitore() != null) Kitchen.CONTENITORE.put(r.risultato(), r.contenitore());

		// tagliere
		Item brus = dish("bruschetta", 7, 7, null, 16);
		Item invL = dish("involto_lattuga", 7, 7, null, 16);
		Item iMis = dish("insalata_mista", 6, 6, Items.BOWL, 16);
		Item iPom = dish("insalata_pomodoro", 5, 5, Items.BOWL, 16);
		Item iPat = dish("insalata_patate", 7, 7, Items.BOWL, 16);
		Item sVer = dish("spiedino_verdure", 5, 5, Items.STICK, 16);
		Item sPes = dish("spiedino_pesce", 6, 6, Items.STICK, 16);
		Item mace = dish("macedonia", 7, 7, Items.BOWL, 16);
		Item pVeg = dish("panino_vegetariano", 7, 7, null, 16);
		Item impS = reg("impasto_salato", new Item(ip("impasto_salato")));
		dish("focaccia", 6, 6, null, 16);
		var T = Kitchen.TAGLIERE;
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BREAD), Kitchen.ingredient(pomodoro), Kitchen.ingredient(cipolla)), brus, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(lattuga), Kitchen.ingredient(lattuga), CARNE, Kitchen.ingredient(pomodoro)), invL, 2));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BOWL), Kitchen.ingredient(lattuga), Kitchen.ingredient(lattuga), Kitchen.ingredient(pomodoro), Kitchen.ingredient(cipolla), Kitchen.ingredient(Items.CARROT)), iMis, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BOWL), Kitchen.ingredient(pomodoro), Kitchen.ingredient(pomodoro), Kitchen.ingredient(cipolla), Kitchen.ingredient(sale)), iPom, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BOWL), Kitchen.ingredient(Items.BAKED_POTATO), Kitchen.ingredient(Items.BAKED_POTATO), Kitchen.ingredient(cipolla), Kitchen.ingredient(lattuga), Kitchen.ingredient(sale)), iPat, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.STICK), Kitchen.ingredient(Items.STICK), Kitchen.ingredient(pomodoro), Kitchen.ingredient(cipolla), FUNGO), sVer, 2));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.STICK), Kitchen.ingredient(Items.STICK), PESCE, Kitchen.ingredient(pomodoro)), sPes, 2));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BOWL), Kitchen.ingredient(Items.APPLE), Kitchen.ingredient(Items.MELON_SLICE), Kitchen.ingredient(mirtilli), Kitchen.ingredient(Items.SWEET_BERRIES)), mace, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BREAD), Kitchen.ingredient(Items.BREAD), Kitchen.ingredient(fetta), Kitchen.ingredient(fetta), Kitchen.ingredient(lattuga), Kitchen.ingredient(pomodoro)), pVeg, 2));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(impasto), Kitchen.ingredient(sale)), impS, 1));

		// compostiera 65% per le colture
		net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(ctx -> {
			for (Item i : new Item[] {pomodoro, cipolla, lattuga, riso})
				ctx.modify(i, b -> b.set(net.minecraft.core.component.DataComponents.COMPOSTABLE,
					new net.minecraft.world.item.component.Compostable(net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH)));
		});

		// le colture selvatiche non nascono più: si trovano negli orti dei villaggi e dal cuoco
		TAB.removeIf(i -> Names.percorso(BuiltInRegistries.ITEM.getKey(i)).contains("selvatic"));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(out -> TAB.forEach(out::accept));
	}
}

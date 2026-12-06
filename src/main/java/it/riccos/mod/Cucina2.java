package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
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
import net.minecraft.world.level.biome.Biomes;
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
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/** Cucina, parte 2a: pomodoro, cipolla, lattuga, riso, casse, piatti. Grafica di Farmer's Delight (MIT). */
public final class Cucina2 {
	private Cucina2() {
	}

	static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath("riccos", s);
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
			return s.is(BlockTags.DIRT) || s.is(Blocks.FARMLAND) || s.is(Blocks.MUD);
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

	private static Block blocco(String n, Block b) {
		return Registry.register(BuiltInRegistries.BLOCK, id(n), b);
	}

	private static BlockBehaviour.Properties pr(String n, Block base) {
		return BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, id(n)));
	}

	private static Item.Properties ip(String n) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n)));
	}

	private static Item reg(String n, Item i) {
		Item it = Registry.register(BuiltInRegistries.ITEM, id(n), i);
		TAB.add(it);
		return it;
	}

	static FoodProperties cibo(int n, float sat) {
		return new FoodProperties.Builder().nutrition(n).saturationModifier(sat / (2f * n)).build();
	}

	/** Piatto: n = punti fame, sat = saturazione, resto = ciotola/bastoncino o null. */
	static Item piatto(String nome, int n, float sat, Item resto, int stack) {
		Item.Properties p = ip(nome).stacksTo(stack).food(cibo(n, sat), Consumables.DEFAULT_FOOD);
		if (resto != null) p = p.usingConvertsTo(resto);
		return reg(nome, new Item(p));
	}

	static ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> pf(String n) {
		return ResourceKey.create(Registries.PLACED_FEATURE, id(n));
	}

	public static void registra() {
		Item[] semi = new Item[4];
		Block pomB = blocco("pomodori", new Coltura(pr("pomodori", Blocks.BEETROOTS), () -> semi[0]));
		Block cipB = blocco("cipolle", new Coltura(pr("cipolle", Blocks.BEETROOTS), () -> semi[1]));
		Block latB = blocco("lattughe", new Coltura(pr("lattughe", Blocks.BEETROOTS), () -> semi[2]));
		Block risB = blocco("riso_pianta", new Riso(pr("riso_pianta", Blocks.SHORT_GRASS).noCollision().instabreak()));
		Item pomodoro = semi[0] = reg("pomodoro", new BlockItem(pomB, ip("pomodoro").food(cibo(2, 1), Consumables.DEFAULT_FOOD).useItemDescriptionPrefix()));
		Item cipolla = semi[1] = reg("cipolla", new BlockItem(cipB, ip("cipolla").useItemDescriptionPrefix()));
		Item lattuga = semi[2] = reg("lattuga", new BlockItem(latB, ip("lattuga").food(cibo(2, 1), Consumables.DEFAULT_FOOD).useItemDescriptionPrefix()));
		Item riso = semi[3] = reg("riso", new BlockItem(risB, ip("riso").useItemDescriptionPrefix()));
		Item risoCotto = piatto("riso_cotto", 2, 2, null, 64);
		Item uovo = piatto("uovo_tegamino", 3, 3, null, 16);

		// piante selvatiche (per trovare i primi semi)
		for (String w : new String[] {"pomodori_selvatici", "cipolle_selvatiche", "lattughe_selvatiche"}) {
			Block b = blocco(w, new BushBlock(pr(w, Blocks.SHORT_GRASS).noCollision().instabreak()) {});
			reg(w, new BlockItem(b, ip(w).useBlockDescriptionPrefix()));
		}

		// casse (Farmer's Delight)
		for (String c : new String[] {"cassa_carote", "cassa_patate", "cassa_barbabietole", "cassa_lattughe", "cassa_pomodori", "cassa_cipolle"}) {
			Block b = blocco(c, new Block(pr(c, Blocks.OAK_PLANKS)));
			reg(c, new BlockItem(b, ip(c).useBlockDescriptionPrefix()));
		}
		Block sacco = blocco("sacco_riso", new Block(pr("sacco_riso", Blocks.HAY_BLOCK)));
		reg("sacco_riso", new BlockItem(sacco, ip("sacco_riso").useBlockDescriptionPrefix()));

		Item sale = BuiltInRegistries.ITEM.getValue(id("sale"));
		Item fetta = BuiltInRegistries.ITEM.getValue(id("fetta_formaggio"));
		Item mirtilli = BuiltInRegistries.ITEM.getValue(id("mirtilli"));
		Item impasto = BuiltInRegistries.ITEM.getValue(id("impasto"));
		var R = Cucina.di(riso, risoCotto);
		var CARNE = Cucina.di(Items.COOKED_BEEF, Items.COOKED_PORKCHOP);
		var PESCE = Cucina.di(Items.COOKED_SALMON, Items.COOKED_COD);
		var FUNGO = Cucina.di(Items.RED_MUSHROOM, Items.BROWN_MUSHROOM);

		// pentola
		Item zPom = piatto("zuppa_pomodoro", 6, 7, Items.BOWL, 16);
		Item zCip = piatto("zuppa_cipolle", 7, 8, Items.BOWL, 16);
		Item invo = piatto("involtini_lattuga", 7, 8, null, 16);
		Item rFun = piatto("risotto_funghi", 7, 8, Items.BOWL, 16);
		Item rZuc = piatto("risotto_zucca", 7, 8, Items.BOWL, 16);
		Item rPol = piatto("riso_pollo", 8, 9, Items.BOWL, 16);
		Item frit = piatto("frittata", 7, 8, null, 16);
		Item zCar = piatto("zuppa_carne", 8, 9, Items.BOWL, 16);
		Item verd = piatto("verdure_vapore", 6, 7, Items.BOWL, 16);
		Item spez = piatto("spezzatino_montone", 8, 9, Items.BOWL, 16);
		var P = Cucina.PENTOLA;
		P.add(new Cucina.RicettaPentola(List.of(Cucina.di(pomodoro), Cucina.di(pomodoro), Cucina.di(Items.BAKED_POTATO)), Items.BOWL, zPom, 1, 200));
		P.add(new Cucina.RicettaPentola(List.of(Cucina.di(cipolla), Cucina.di(cipolla), Cucina.di(fetta)), Items.BOWL, zCip, 1, 200));
		P.add(new Cucina.RicettaPentola(List.of(Cucina.di(lattuga), Cucina.di(lattuga), CARNE, Cucina.di(Items.CARROT)), null, invo, 2, 200));
		P.add(new Cucina.RicettaPentola(List.of(R, FUNGO, Cucina.di(fetta)), Items.BOWL, rFun, 1, 200));
		P.add(new Cucina.RicettaPentola(List.of(R, Cucina.di(Items.PUMPKIN), Cucina.di(cipolla)), Items.BOWL, rZuc, 1, 200));
		P.add(new Cucina.RicettaPentola(List.of(R, Cucina.di(Items.COOKED_CHICKEN), Cucina.di(Items.CARROT)), Items.BOWL, rPol, 1, 200));
		P.add(new Cucina.RicettaPentola(List.of(Cucina.di(Items.EGG), Cucina.di(fetta), Cucina.di(cipolla)), null, frit, 1, 200));
		P.add(new Cucina.RicettaPentola(List.of(Cucina.di(Items.COOKED_BEEF), Cucina.di(Items.BAKED_POTATO), Cucina.di(Items.CARROT), Cucina.di(cipolla)), Items.BOWL, zCar, 1, 200));
		P.add(new Cucina.RicettaPentola(List.of(Cucina.di(Items.CARROT), Cucina.di(Items.POTATO), Cucina.di(Items.BEETROOT), Cucina.di(cipolla)), Items.BOWL, verd, 1, 200));
		P.add(new Cucina.RicettaPentola(List.of(Cucina.di(Items.COOKED_MUTTON), Cucina.di(Items.POTATO), Cucina.di(Items.CARROT), Cucina.di(pomodoro)), Items.BOWL, spez, 1, 200));
		for (Cucina.RicettaPentola r : P) if (r.contenitore() != null) Cucina.CONTENITORE.put(r.risultato(), r.contenitore());

		// tagliere
		Item brus = piatto("bruschetta", 7, 7, null, 16);
		Item invL = piatto("involto_lattuga", 7, 7, null, 16);
		Item iMis = piatto("insalata_mista", 6, 6, Items.BOWL, 16);
		Item iPom = piatto("insalata_pomodoro", 5, 5, Items.BOWL, 16);
		Item iPat = piatto("insalata_patate", 7, 7, Items.BOWL, 16);
		Item sVer = piatto("spiedino_verdure", 5, 5, Items.STICK, 16);
		Item sPes = piatto("spiedino_pesce", 6, 6, Items.STICK, 16);
		Item mace = piatto("macedonia", 7, 7, Items.BOWL, 16);
		Item pVeg = piatto("panino_vegetariano", 7, 7, null, 16);
		Item impS = reg("impasto_salato", new Item(ip("impasto_salato")));
		piatto("focaccia", 6, 6, null, 16);
		var T = Cucina.TAGLIERE;
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(Items.BREAD), Cucina.di(pomodoro), Cucina.di(cipolla)), brus, 1));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(lattuga), Cucina.di(lattuga), CARNE, Cucina.di(pomodoro)), invL, 2));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(Items.BOWL), Cucina.di(lattuga), Cucina.di(lattuga), Cucina.di(pomodoro), Cucina.di(cipolla), Cucina.di(Items.CARROT)), iMis, 1));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(Items.BOWL), Cucina.di(pomodoro), Cucina.di(pomodoro), Cucina.di(cipolla), Cucina.di(sale)), iPom, 1));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(Items.BOWL), Cucina.di(Items.BAKED_POTATO), Cucina.di(Items.BAKED_POTATO), Cucina.di(cipolla), Cucina.di(lattuga), Cucina.di(sale)), iPat, 1));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(Items.STICK), Cucina.di(Items.STICK), Cucina.di(pomodoro), Cucina.di(cipolla), FUNGO), sVer, 2));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(Items.STICK), Cucina.di(Items.STICK), PESCE, Cucina.di(pomodoro)), sPes, 2));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(Items.BOWL), Cucina.di(Items.APPLE), Cucina.di(Items.MELON_SLICE), Cucina.di(mirtilli), Cucina.di(Items.SWEET_BERRIES)), mace, 1));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(Items.BREAD), Cucina.di(Items.BREAD), Cucina.di(fetta), Cucina.di(fetta), Cucina.di(lattuga), Cucina.di(pomodoro)), pVeg, 2));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(impasto), Cucina.di(sale)), impS, 1));

		// compostiera 65% per le colture
		net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(ctx -> {
			for (Item i : new Item[] {pomodoro, cipolla, lattuga, riso})
				ctx.modify(i, b -> b.set(net.minecraft.core.component.DataComponents.COMPOSTABLE,
					new net.minecraft.world.item.component.Compostable(net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH)));
		});

		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA),
			GenerationStep.Decoration.VEGETAL_DECORATION, pf("pomodori_selvatici"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.FOREST, Biomes.BIRCH_FOREST),
			GenerationStep.Decoration.VEGETAL_DECORATION, pf("cipolle_selvatiche"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.MEADOW, Biomes.SUNFLOWER_PLAINS, Biomes.FLOWER_FOREST),
			GenerationStep.Decoration.VEGETAL_DECORATION, pf("lattughe_selvatiche"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP),
			GenerationStep.Decoration.VEGETAL_DECORATION, pf("riso_selvatico"));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(out -> TAB.forEach(out::accept));
	}
}

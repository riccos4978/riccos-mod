package it.riccos.mod;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Fiori nuovi per riempire i colori che avevano poche piante (grigio, nero, lime, verde, ciano, azzurro, blu)
 * e il giro di fiori di prima. Dove nascono è in genera().
 */
public final class NewFlowers {
	private NewFlowers() {
	}

	/** Fior di luna: di giorno resta chiuso, di notte si apre e il cuore arancione brilla, come l'eyeblossom. */
	public static class MoonbloomBlock extends Flowers.FioreBonemeal {
		public static final BooleanProperty APERTO = BooleanProperty.create("aperto");

		public MoonbloomBlock(Holder<MobEffect> eff, float sec, Properties p) {
			super(eff, sec, p);
			registerDefaultState(defaultBlockState().setValue(APERTO, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(APERTO);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return defaultBlockState().setValue(APERTO, c.getLevel().isDarkOutside());
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return true;
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel l, BlockPos pos, RandomSource r) {
			boolean notte = l.isDarkOutside();
			if (s.getValue(APERTO) != notte) l.setBlockAndUpdate(pos, s.setValue(APERTO, notte));
		}
	}

	/** Lanterna delle anime: cresce sulla sabbia e sulla terra delle anime, e fa un po' di luce. */
	public static class SoulLanternflowerBlock extends Flowers.FioreBonemeal {
		public SoulLanternflowerBlock(Holder<MobEffect> eff, float sec, Properties p) {
			super(eff, sec, p);
		}

		@Override
		protected boolean mayPlaceOn(BlockState s, BlockGetter l, BlockPos pos) {
			return s.is(BlockTags.SOUL_FIRE_BASE_BLOCKS) || super.mayPlaceOn(s, l, pos);
		}
	}

	/** Nome, effetto nello stufato sospetto e durata, blocco vanilla da cui prende suoni e comportamento. */
	record Fiore(String nome, Holder<MobEffect> effetto, float secondi, Block base) {
	}

	static final Fiore[] FIORI = {
		// giro di prima
		new Fiore("aloe", MobEffects.REGENERATION, 4, Blocks.ALLIUM),
		new Fiore("crocus", MobEffects.SPEED, 5, Blocks.ALLIUM),
		new Fiore("foxglove", MobEffects.POISON, 6, Blocks.ALLIUM),
		new Fiore("wild_carnation", MobEffects.STRENGTH, 4, Blocks.POPPY),
		new Fiore("columbine", MobEffects.JUMP_BOOST, 5, Blocks.ALLIUM),
		new Fiore("mallow", MobEffects.REGENERATION, 5, Blocks.ALLIUM),
		new Fiore("mullein", MobEffects.FIRE_RESISTANCE, 4, Blocks.ALLIUM),
		new Fiore("thistle", MobEffects.RESISTANCE, 4, Blocks.ALLIUM),
		new Fiore("calendula", MobEffects.SATURATION, 0.35F, Blocks.POPPY),
		// colori che mancavano
		new Fiore("pale_bellflower", MobEffects.SLOW_FALLING, 5, Blocks.ALLIUM),
		new Fiore("pale_lily_of_the_valley", MobEffects.WEAKNESS, 6, Blocks.LILY_OF_THE_VALLEY),
		new Fiore("black_iris", MobEffects.NIGHT_VISION, 5, Blocks.CORNFLOWER),
		new Fiore("black_tulip", MobEffects.BLINDNESS, 4, Blocks.RED_TULIP),
		new Fiore("black_hollyhock", MobEffects.WITHER, 4, Blocks.ALLIUM),
		new Fiore("spurge", MobEffects.NAUSEA, 5, Blocks.ALLIUM),
		new Fiore("bells_of_ireland", MobEffects.LUCK, 8, Blocks.ALLIUM),
		new Fiore("lime_tulip", MobEffects.JUMP_BOOST, 4, Blocks.RED_TULIP),
		new Fiore("green_gladiolus", MobEffects.HASTE, 5, Blocks.ALLIUM),
		new Fiore("green_orchid", MobEffects.SATURATION, 0.35F, Blocks.BLUE_ORCHID),
		new Fiore("morning_glory", MobEffects.SPEED, 4, Blocks.ALLIUM),
		new Fiore("aster", MobEffects.SATURATION, 0.35F, Blocks.OXEYE_DAISY),
		new Fiore("forget_me_not", MobEffects.NIGHT_VISION, 4, Blocks.CORNFLOWER),
		new Fiore("blue_tulip", MobEffects.WATER_BREATHING, 4, Blocks.RED_TULIP),
		new Fiore("borage", MobEffects.REGENERATION, 4, Blocks.CORNFLOWER),
	};

	static void conVaso(String n, Block b) {
		Vegetation.registerWithItem(n, b);
		Vegetation.vaso(n, b);
	}

	public static void register() {
		for (Fiore f : FIORI) {
			// l'aloe sta anche sulla sabbia
			boolean sabbia = f.nome().equals("aloe");
			Block b = sabbia ? new Flowers.FioreDeserto(f.effetto(), f.secondi(), Flowers.pr(f.nome(), f.base()))
				: new Flowers.FioreBonemeal(f.effetto(), f.secondi(), Flowers.pr(f.nome(), f.base()));
			conVaso(f.nome(), Flowers.registerBlock(f.nome(), b));
		}
		conVaso("helenium", Flowers.registerBlock("helenium", new Flowers.FioreBonemeal(MobEffects.FIRE_RESISTANCE, 4, Flowers.pr("helenium", Blocks.ALLIUM))));
		// rosa di Gerico: pianta secca del deserto, sta anche sulla sabbia
		conVaso("rose_of_jericho", Flowers.registerBlock("rose_of_jericho", new Flowers.FioreDeserto(MobEffects.REGENERATION, 6, Flowers.pr("rose_of_jericho", Blocks.DEAD_BUSH))));
		conVaso("moonbloom", Flowers.registerBlock("moonbloom", new MoonbloomBlock(MobEffects.NIGHT_VISION, 6,
			Flowers.pr("moonbloom", Blocks.ALLIUM).lightLevel(s -> s.getValue(MoonbloomBlock.APERTO) ? 5 : 0))));
		conVaso("soul_lanternflower", Flowers.registerBlock("soul_lanternflower", new SoulLanternflowerBlock(MobEffects.FIRE_RESISTANCE, 6,
			Flowers.pr("soul_lanternflower", Blocks.ALLIUM).lightLevel(s -> 7))));
		genera();
	}

	static Block blocco(String n) {
		return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(Names.id(n));
	}

	static ResourceKey<Biome> b(String n) {
		return ResourceKey.create(Registries.BIOME, Names.id(n));
	}

	/** Un gruppo di fiori che nasce in certi biomi: ogni volta ne sceglie uno solo e lo sparge a mazzetto. */
	static void gruppo(String nome, java.util.function.Predicate<BlockState> suolo, String[] fiori, ResourceKey<Biome>... biomi) {
		Nature2.feature(nome, (l, r, o) -> {
			Block f = blocco(fiori[r.nextInt(fiori.length)]);
			return macchia(l, r, o, suolo, f);
		});
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(biomi), GenerationStep.Decoration.VEGETAL_DECORATION,
			ResourceKey.create(Registries.PLACED_FEATURE, Names.id(nome)));
	}

	/**
	 * Una macchia di fiori come quelle vanilla: 24 tentativi in un quadrato di 9 blocchi. Il fiore prende anche il posto
	 * dell'erba bassa, della felce e dell'erba secca (prima saltava quei punti, e nei prati non nasceva quasi mai).
	 */
	static boolean macchia(net.minecraft.world.level.WorldGenLevel l, net.minecraft.util.RandomSource r, net.minecraft.core.BlockPos o,
			java.util.function.Predicate<BlockState> suolo, Block f) {
		boolean fatto = false;
		// non un quadrato pieno: 3-4 gruppetti lungo una linea storta, più radi verso i bordi
		int cx = o.getX(), cz = o.getZ();
		for (int i = 0; i < 24; i++) {
			if (i % 7 == 0) { cx += r.nextInt(7) - 3; cz += r.nextInt(7) - 3; }
			int raggio = r.nextInt(4) == 0 ? 4 : 2;
			net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(cx + r.nextInt(2 * raggio + 1) - raggio, o.getY() + r.nextInt(5) - 2, cz + r.nextInt(2 * raggio + 1) - raggio);
			BlockState qui = l.getBlockState(p);
			boolean libero = qui.isAir() || qui.is(net.minecraft.world.level.block.Blocks.SHORT_GRASS) || qui.is(net.minecraft.world.level.block.Blocks.FERN)
				|| qui.is(net.minecraft.world.level.block.Blocks.SHORT_DRY_GRASS);
			if (!libero || !suolo.test(l.getBlockState(p.below()))) continue;
			if (f instanceof net.minecraft.world.level.block.DoublePlantBlock) {
				if (!l.isEmptyBlock(p.above())) continue;
				net.minecraft.world.level.block.DoublePlantBlock.placeAt(l, f.defaultBlockState(), p, 2);
			} else l.setBlock(p, f.defaultBlockState(), 2);
			fatto = true;
		}
		return fatto;
	}

	/** Dove nascono i fiori nuovi: pochi per bioma, così ogni posto ha i suoi. */
	static void genera() {
		java.util.function.Predicate<BlockState> terra = s -> s.is(BlockTags.SUBSTRATE_OVERWORLD);
		java.util.function.Predicate<BlockState> sabbia = s -> s.is(BlockTags.SAND) || s.is(BlockTags.SUBSTRATE_OVERWORLD);
		gruppo("fiori_bosco_pallido", terra, new String[]{"pale_bellflower", "pale_lily_of_the_valley", "moonbloom"}, Biomes.PALE_GARDEN);
		gruppo("fiori_jacarande", terra, new String[]{"black_iris", "black_tulip", "black_hollyhock"}, b("jacaranda_grove"));
		gruppo("fiori_uliveto", terra, new String[]{"spurge", "thistle", "calendula"}, b("olive_grove"));
		gruppo("fiori_macchia", sabbia, new String[]{"aloe", "rose_of_jericho"}, b("palo_verde_scrub"));
		gruppo("rose_di_gerico", sabbia, new String[]{"rose_of_jericho"}, Biomes.DESERT);
		gruppo("fiori_savana", sabbia, new String[]{"aloe", "helenium"}, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU);
		gruppo("fiori_faggeta", terra, new String[]{"foxglove", "columbine", "bells_of_ireland"}, b("beech_forest"));
		gruppo("fiori_pianura", terra, new String[]{"mallow", "mullein", "aster"}, Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS);
		gruppo("fiori_prati_alti", terra, new String[]{"crocus", "forget_me_not", "borage"}, Biomes.MEADOW);
		gruppo("garofani_monti", terra, new String[]{"wild_carnation"}, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.MEADOW);
		gruppo("fiori_foresta_fiorita", terra, new String[]{"lime_tulip", "blue_tulip", "green_gladiolus", "morning_glory"}, Biomes.FLOWER_FOREST);
		// foresta fiorita: tanti fiori diversi sparsi uno per uno in tutto il chunk, non a macchie tonde
		final String[] misti = {"minecraft:poppy", "minecraft:dandelion", "minecraft:allium", "minecraft:azure_bluet", "minecraft:red_tulip",
			"minecraft:orange_tulip", "minecraft:white_tulip", "minecraft:pink_tulip", "minecraft:oxeye_daisy", "minecraft:cornflower",
			"minecraft:lily_of_the_valley", "lime_tulip", "blue_tulip", "green_gladiolus", "morning_glory", "foxglove", "columbine", "mallow", "aster", "forget_me_not"};
		Nature2.feature("scattered_flower_forest_flowers", (l, r, o) -> {
			boolean fatto = false;
			int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4;
			for (int i = 0; i < 18; i++) {
				int x = x0 + r.nextInt(16), z = z0 + r.nextInt(16);
				net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(x, l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
				BlockState qui = l.getBlockState(p);
				if (!(qui.isAir() || qui.is(net.minecraft.world.level.block.Blocks.SHORT_GRASS)) || !terra.test(l.getBlockState(p.below()))) continue;
				String n = misti[r.nextInt(misti.length)];
				Block f = n.startsWith("minecraft:") ? net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.parse(n)) : blocco(n);
				if (f == null || f == net.minecraft.world.level.block.Blocks.AIR) continue;
				l.setBlock(p, f.defaultBlockState(), 2);
				fatto = true;
			}
			return fatto;
		});
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.FLOWER_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION,
			ResourceKey.create(Registries.PLACED_FEATURE, Names.id("scattered_flower_forest_flowers")));
		// lavanda alta a ciuffi sotto le jacarande, insieme a quella bassa
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(b("jacaranda_grove")), GenerationStep.Decoration.VEGETAL_DECORATION,
			ResourceKey.create(Registries.PLACED_FEATURE, Names.id("lavanda_alta_jacarande")));
		gruppo("orchidee_verdi", terra, new String[]{"green_orchid"}, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE);
		// lanterna delle anime: nel Nether non c'è "superficie", quindi cerca il pavimento della valle scendendo
		Nature2.feature("lanterne_anime", (l, r, o) -> {
			boolean fatto = false;
			for (int i = 0; i < 6; i++) {
				BlockPos p = o.offset(r.nextInt(11) - 5, 0, r.nextInt(11) - 5);
				for (int k = 0; k < 24 && !(l.isEmptyBlock(p) && l.getBlockState(p.below()).is(BlockTags.SOUL_FIRE_BASE_BLOCKS)); k++) p = p.below();
				if (l.isEmptyBlock(p) && l.getBlockState(p.below()).is(BlockTags.SOUL_FIRE_BASE_BLOCKS)) {
					l.setBlock(p, blocco("soul_lanternflower").defaultBlockState(), 2);
					fatto = true;
				}
			}
			return fatto;
		});
		// fiori ed erba delle anime: tanti nel bosco delle anime, pochi nella valle delle anime
		var boscoAnime = ResourceKey.create(Registries.BIOME, Names.id("spirit_forest"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(boscoAnime), GenerationStep.Decoration.VEGETAL_DECORATION,
			ResourceKey.create(Registries.PLACED_FEATURE, Names.id("lanterne_anime")));
		for (String f : new String[] {"lanterne_anime_rade", "erba_anime_rada"})
			BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SOUL_SAND_VALLEY), GenerationStep.Decoration.VEGETAL_DECORATION,
				ResourceKey.create(Registries.PLACED_FEATURE, Names.id(f)));
	}
}

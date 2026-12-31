package it.riccos.mod;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import java.util.function.Predicate;

/**
 * Paesaggio: i biomi vanilla con lo stesso dettaglio dei nostri (sottobosco, siepi, termitai, alberi morti),
 * bordi sfumati fra i biomi, montagne (ghiaioni, cascate, neve a chiazze), microbiomi (radure, boschetti,
 * affioramenti, prati fioriti), grotte (cristalli, fango, muschio) e coste (legni portati dal mare, dune).
 */
public final class Paesaggio {
	private Paesaggio() {
	}

	static Block b(String n) {
		return BuiltInRegistries.BLOCK.getValue(Names.id(n));
	}

	static ResourceKey<Biome> mod(String n) {
		return ResourceKey.create(Registries.BIOME, Names.id(n));
	}

	static void metti(String n, GenerationStep.Decoration step, Predicate<BiomeSelectionContext> sel) {
		BiomeModifications.addFeature(sel, step, ResourceKey.create(Registries.PLACED_FEATURE, Names.id(n)));
	}

	static final GenerationStep.Decoration VEG = GenerationStep.Decoration.VEGETAL_DECORATION;
	static final GenerationStep.Decoration TOP = GenerationStep.Decoration.TOP_LAYER_MODIFICATION;
	static final GenerationStep.Decoration LOC = GenerationStep.Decoration.LOCAL_MODIFICATIONS;
	static final GenerationStep.Decoration GROTTE = GenerationStep.Decoration.UNDERGROUND_DECORATION;

	public static void register() {
		var faggeta = mod("beech_forest");
		var jac = mod("jacaranda_grove");
		var dappled = ResourceKey.create(Registries.BIOME, net.minecraft.resources.Identifier.withDefaultNamespace("dappled_forest"));
		Predicate<BiomeSelectionContext> foreste = BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.BIRCH_FOREST,
			Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST, dappled, Biomes.WINDSWEPT_FOREST);
		Predicate<BiomeSelectionContext> taighe = BiomeSelectors.includeByKey(Biomes.TAIGA, Biomes.SNOWY_TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA,
			Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.GROVE);
		Predicate<BiomeSelectionContext> pianure = BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW);
		Predicate<BiomeSelectionContext> savane = BiomeSelectors.includeByKey(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA);
		Predicate<BiomeSelectionContext> paludi = BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP);
		Predicate<BiomeSelectionContext> monti = BiomeSelectors.tag(BiomeTags.IS_MOUNTAIN).or(BiomeSelectors.includeByKey(Biomes.WINDSWEPT_HILLS,
			Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.STONY_PEAKS, Biomes.SNOWY_SLOPES, Biomes.FROZEN_PEAKS, Biomes.JAGGED_PEAKS));
		Predicate<BiomeSelectionContext> spiagge = BiomeSelectors.tag(BiomeTags.IS_BEACH);

		// 1. sottobosco dei biomi vanilla
		Nature2.feature("forest_stumps", (l, r, o) -> ceppo(l, r, o));
		// ceppi tolti: erano troppi e non servivano
		Nature2.feature("forest_ferns", (l, r, o) -> macchia(l, r, o, 3, Blocks.FERN, Blocks.LARGE_FERN, 0.5));
		metti("forest_ferns", VEG, foreste.or(taighe));
		Nature2.feature("taiga_podzol", (l, r, o) -> macchiaTerreno(l, r, o, 6 + r.nextInt(5), Blocks.PODZOL.defaultBlockState(), Blocks.COARSE_DIRT.defaultBlockState()));
		metti("taiga_podzol", TOP, BiomeSelectors.includeByKey(Biomes.TAIGA, Biomes.SNOWY_TAIGA));
		Nature2.feature("taiga_mossy_boulders", (l, r, o) -> massoMuschioso(l, r, o));
		metti("taiga_mossy_boulders", VEG, BiomeSelectors.includeByKey(Biomes.TAIGA, Biomes.SNOWY_TAIGA, Biomes.GROVE));
		Nature2.feature("hedgerows", Paesaggio::siepe);
		// siepi di foglie nelle pianure tolte
		Nature2.feature("lone_trees", Paesaggio::alberoIsolato);
		metti("lone_trees", VEG, BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW));
		Nature2.feature("savanna_dry_grass", (l, r, o) -> macchia(l, r, o, 4, Blocks.SHORT_DRY_GRASS, Blocks.TALL_DRY_GRASS, 0.4));
		metti("savanna_dry_grass", VEG, savane);
		Nature2.feature("termite_mounds", Paesaggio::termitaio);
		// termitai tolti dalla generazione (la feature resta registrata, non si piazza da nessuna parte)
		Nature2.feature("dead_trees", Paesaggio::alberoMorto);
		metti("dead_trees", VEG, paludi);
		Nature2.feature("sunken_logs", Paesaggio::troncoAffondato);
		metti("sunken_logs", VEG, paludi);
		Nature2.feature("few_fireflies", (l, r, o) -> pianta(l, r, o, Blocks.FIREFLY_BUSH.defaultBlockState()));
		metti("few_fireflies", VEG, paludi);

		// 2. bordi sfumati fra i biomi
		Nature2.feature("biome_edges", Paesaggio::bordi);
		// bordi sfumati tolti: spargevano sabbia e terra a pixel fra i biomi (e pesavano su ogni chunk)

		// 3. montagne
		Nature2.feature("scree", Paesaggio::ghiaione);
		metti("scree", TOP, monti);
		Nature2.feature("waterfalls", Paesaggio::cascata);
		metti("waterfalls", GenerationStep.Decoration.FLUID_SPRINGS, monti.or(BiomeSelectors.includeByKey(Biomes.WINDSWEPT_FOREST, Biomes.CHERRY_GROVE)));
		Nature2.feature("patchy_snow", Paesaggio::neveAChiazze);
		metti("patchy_snow", TOP, BiomeSelectors.includeByKey(Biomes.SNOWY_SLOPES, Biomes.FROZEN_PEAKS, Biomes.JAGGED_PEAKS, Biomes.GROVE));
		Nature2.feature("erratic_boulders", Nature2::massi);
		metti("erratic_boulders", VEG, BiomeSelectors.includeByKey(Biomes.MEADOW, Biomes.WINDSWEPT_HILLS, Biomes.STONY_PEAKS));

		// 4. microbiomi
		Nature2.feature("forest_clearings", Paesaggio::radura);
		metti("forest_clearings", TOP, foreste.or(BiomeSelectors.includeByKey(faggeta)));
		Nature2.feature("birch_groves", (l, r, o) -> boschetto(l, r, o, "minecraft:birch", 4 + r.nextInt(4)));
		metti("birch_groves", VEG, BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.DARK_FOREST, faggeta));
		Nature2.feature("willow_groves", Paesaggio::saliciAllAcqua);
		metti("willow_groves", VEG, BiomeSelectors.includeByKey(Biomes.SWAMP));   // i salici solo nella palude
		Nature2.feature("rocky_outcrops", Paesaggio::affioramento);
		metti("rocky_outcrops", VEG, pianure.or(savane).or(BiomeSelectors.includeByKey(Biomes.WINDSWEPT_HILLS)));
		Nature2.feature("flower_meadows", Paesaggio::pratoFiorito);
		metti("flower_meadows", VEG, pianure.or(BiomeSelectors.includeByKey(mod("clover_meadow"))));

		// 5. grotte
		Nature2.feature("crystal_caves", Paesaggio::cristalli);
		metti("crystal_caves", GROTTE, BiomeSelectors.foundInOverworld());
		Nature2.feature("mud_caves", Paesaggio::grottaFango);
		metti("mud_caves", GROTTE, paludi);
		Nature2.feature("mossy_caves", Paesaggio::grottaMuschio);
		metti("mossy_caves", GROTTE, foreste.or(BiomeSelectors.includeByKey(faggeta, jac, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE)));

		// 6. coste
		Nature2.feature("driftwood", Paesaggio::legnoDiMare);
		// legni spiaggiati tolti
		Nature2.feature("shore_pebbles", (l, r, o) -> sassiRiva(l, r, o));
		metti("shore_pebbles", VEG, spiagge.or(BiomeSelectors.includeByKey(Biomes.STONY_SHORE)));
		Nature2.feature("beach_dunes", Paesaggio::duna);
		// dune tolte; al loro posto ciuffi di erba secca sparsi sulla sabbia, come i sassolini
		Nature2.feature("beach_dry_grass", Paesaggio::erbaSecca);
		metti("beach_dry_grass", VEG, BiomeSelectors.includeByKey(Biomes.BEACH));
	}

	// ---------------- aiuti ----------------

	static BlockPos suolo(WorldGenLevel l, BlockPos o) {
		return l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o).below();
	}

	static boolean erboso(BlockState s) {
		return s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.PODZOL) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.DIRT) || s.is(Blocks.MYCELIUM);
	}

	static boolean libero(WorldGenLevel l, BlockPos p) {
		BlockState s = l.getBlockState(p);
		return s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty();
	}

	static void doppia(WorldGenLevel l, BlockPos p, Block d) {
		if (!d.defaultBlockState().hasProperty(DoublePlantBlock.HALF)) {   // l'erba secca alta è un blocco solo
			if (libero(l, p) && d.defaultBlockState().canSurvive(l, p)) l.setBlock(p, d.defaultBlockState(), 2);
			return;
		}
		if (!libero(l, p) || !libero(l, p.above())) return;
		l.setBlock(p, d.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER), 2);
		l.setBlock(p.above(), d.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), 2);
	}

	/** il legno del bioma, per ceppi e tronchi */
	static String legno(Holder<Biome> b) {
		if (b.is(Biomes.BIRCH_FOREST) || b.is(Biomes.OLD_GROWTH_BIRCH_FOREST)) return "birch";
		if (b.is(Biomes.DARK_FOREST)) return "dark_oak";
		if (b.is(BiomeTags.IS_TAIGA) || b.is(Biomes.GROVE)) return "spruce";
		if (b.is(mod("beech_forest"))) return "beech";
		if (b.is(mod("jacaranda_grove"))) return "jacaranda";
		return "oak";
	}

	static boolean piazza(WorldGenLevel l, RandomSource r, BlockPos p, String feature) {
		var reg = l.registryAccess().lookupOrThrow(Registries.FEATURE);
		var h = reg.get(ResourceKey.create(Registries.FEATURE, net.minecraft.resources.Identifier.parse(feature)));
		if (h.isEmpty()) return false;
		net.minecraft.world.level.levelgen.feature.Feature f = h.get().value();
		return f.place(l, l.getLevel().getChunkSource().getGenerator(), r, p);
	}

	// ---------------- 1. sottobosco ----------------

	static boolean ceppo(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos g = suolo(l, o);
		if (!erboso(l.getBlockState(g)) || !libero(l, g.above())) return false;
		Block c = b(legno(l.getBiome(g)) + "_stump");
		if (c == Blocks.AIR) return false;
		l.setBlock(g.above(), c.defaultBlockState(), 2);
		if (r.nextInt(3) == 0 && libero(l, g.above().relative(Direction.Plane.HORIZONTAL.getRandomDirection(r))))
			l.setBlock(g.above().relative(Direction.Plane.HORIZONTAL.getRandomDirection(r)), Blocks.MOSS_CARPET.defaultBlockState(), 2);
		return true;
	}

	/** una macchia di piante basse con qualche pianta alta in mezzo */
	static boolean macchia(WorldGenLevel l, RandomSource r, BlockPos o, int rag, Block bassa, Block alta, double fitta) {
		boolean fatto = false;
		for (int i = 0; i < rag * rag * 3; i++) {
			BlockPos g = suolo(l, o.offset(r.nextInt(2 * rag + 1) - rag, 0, r.nextInt(2 * rag + 1) - rag));
			BlockState s = l.getBlockState(g);
			if (!(erboso(s) || s.is(Blocks.SAND) || s.is(Blocks.RED_SAND)) || r.nextDouble() > fitta) continue;
			if (r.nextInt(4) == 0) doppia(l, g.above(), alta);
			else if (libero(l, g.above()) && bassa.defaultBlockState().canSurvive(l, g.above())) l.setBlock(g.above(), bassa.defaultBlockState(), 2);
			fatto = true;
		}
		return fatto;
	}

	static boolean pianta(WorldGenLevel l, RandomSource r, BlockPos o, BlockState s) {
		BlockPos g = suolo(l, o);
		if (!libero(l, g.above()) || !s.canSurvive(l, g.above())) return false;
		l.setBlock(g.above(), s, 2);
		return true;
	}

	/** chiazza irregolare di un terreno (podzol, terra brulla...) sopra l'erba */
	static boolean chiazza(WorldGenLevel l, RandomSource r, BlockPos o, int rag, BlockState a, BlockState c) {
		for (int x = -rag; x <= rag; x++)
			for (int z = -rag; z <= rag; z++) {
				if (x * x + z * z > rag * rag + r.nextInt(3) - 1) continue;
				BlockPos g = suolo(l, o.offset(x, 0, z));
				if (l.getBlockState(g).is(Blocks.GRASS_BLOCK)) l.setBlock(g, r.nextInt(5) == 0 ? c : a, 2);
			}
		return true;
	}

	/**
	 * Macchia di terreno grande e irregolare: il bordo segue un rumore morbido (niente cerchi), e il secondo terreno
	 * forma una zona sua dentro la macchia invece di essere sparso a pixel.
	 */
	static boolean macchiaTerreno(WorldGenLevel l, RandomSource r, BlockPos o, int rag, BlockState a, BlockState c) {
		long seme = l.getSeed() ^ o.asLong();
		for (int x = -rag; x <= rag; x++)
			for (int z = -rag; z <= rag; z++) {
				double d = Math.sqrt(x * x + z * z) / rag;
				// il bordo entra ed esce fino a metà raggio
				if (d > 0.5 + 0.55 * Fiumi.tratto(seme, o.getX() + x, o.getZ() + z, 5)) continue;
				BlockPos g = suolo(l, o.offset(x, 0, z));
				if (!l.getBlockState(g).is(Blocks.GRASS_BLOCK)) continue;
				boolean secondo = Fiumi.tratto(seme + 1, o.getX() + x, o.getZ() + z, 4) > 0.68;
				l.setBlock(g, secondo ? c : a, 2);
			}
		return true;
	}

	static boolean massoMuschioso(WorldGenLevel l, RandomSource r, BlockPos o) {
		if (!Nature2.unaOgni(o, 2, 43)) return false;
		BlockPos g = suolo(l, o);
		if (!erboso(l.getBlockState(g))) return false;
		int rag = 1 + r.nextInt(2);
		java.util.Set<BlockPos> messi = new java.util.HashSet<>();
		for (int x = -rag; x <= rag; x++)
			for (int y = 0; y <= rag; y++)
				for (int z = -rag; z <= rag; z++)
					if (x * x + y * y * 1.5 + z * z <= rag * rag + 0.5 + r.nextFloat()) {
						BlockPos p = g.offset(x, y, z);
						if (libero(l, p) || l.getBlockState(p).is(BlockTags.DIRT)) {
							l.setBlock(p, (r.nextInt(3) == 0 ? Blocks.COBBLESTONE : Blocks.MOSSY_COBBLESTONE).defaultBlockState(), 2);
							messi.add(p);
						}
					}
		Nature2.sistemaSotto(l, messi);
		BlockPos su = suolo(l, g).above();
		if (libero(l, su)) l.setBlock(su, Blocks.MOSS_CARPET.defaultBlockState(), 2);
		return true;
	}

	/** siepe: una fila storta di cespugli di foglie, alta 1-2, con qualche fiore ai piedi */
	static boolean siepe(WorldGenLevel l, RandomSource r, BlockPos o) {
		Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
		int lun = 6 + r.nextInt(7);
		BlockPos p = new BlockPos((o.getX() & ~15) + 8, o.getY(), (o.getZ() & ~15) + 8).relative(d.getOpposite(), lun / 2);
		BlockState foglia = Blocks.OAK_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
		for (int i = 0; i < lun; i++) {
			if (r.nextInt(4) == 0) p = p.relative(d.getClockWise(), r.nextBoolean() ? 1 : -1);
			p = p.relative(d);
			if (r.nextInt(9) == 0) continue;   // un buco ogni tanto
			BlockPos g = suolo(l, p);
			if (!l.getBlockState(g).is(Blocks.GRASS_BLOCK) || !libero(l, g.above())) continue;
			l.setBlock(g.above(), foglia, 2);
			if (r.nextInt(3) == 0 && libero(l, g.above(2))) l.setBlock(g.above(2), foglia, 2);
			BlockPos lato = suolo(l, g.relative(d.getClockWise())).above();
			if (r.nextInt(5) == 0 && libero(l, lato) && Blocks.POPPY.defaultBlockState().canSurvive(l, lato))
				l.setBlock(lato, (r.nextBoolean() ? Blocks.POPPY : Blocks.OXEYE_DAISY).defaultBlockState(), 2);
		}
		return true;
	}

	/** quercia isolata nel prato con un cerchio di fiori sotto la chioma */
	static boolean alberoIsolato(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos g = suolo(l, o);
		if (!l.getBlockState(g).is(Blocks.GRASS_BLOCK)) return false;
		if (!piazza(l, r, g.above(), r.nextInt(3) == 0 ? "minecraft:fancy_oak" : "minecraft:oak")) return false;
		Block[] fiori = {Blocks.DANDELION, Blocks.POPPY, Blocks.OXEYE_DAISY, Blocks.AZURE_BLUET, Blocks.CORNFLOWER};
		Block f = fiori[r.nextInt(fiori.length)];
		for (int i = 0; i < 26; i++) {
			double a = r.nextDouble() * Math.PI * 2, d = 2 + r.nextDouble() * 3;
			BlockPos q = suolo(l, g.offset((int) Math.round(Math.cos(a) * d), 0, (int) Math.round(Math.sin(a) * d))).above();
			if (libero(l, q) && f.defaultBlockState().canSurvive(l, q)) l.setBlock(q, (r.nextInt(4) == 0 ? Blocks.SHORT_GRASS : f).defaultBlockState(), 2);
		}
		return true;
	}

	/** termitaio: un cono di terra brulla alto 2-4, a volte doppio */
	static boolean termitaio(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos g = suolo(l, o);
		BlockState s = l.getBlockState(g);
		if (!(erboso(s) || s.is(Blocks.RED_SAND) || s.is(Blocks.SAND))) return false;
		int h = 2 + r.nextInt(3);
		BlockState t = (r.nextInt(3) == 0 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT).defaultBlockState();
		for (int y = 1; y <= h; y++) {
			if (!libero(l, g.above(y))) break;
			l.setBlock(g.above(y), t, 2);
		}
		for (Direction d : Direction.Plane.HORIZONTAL)
			if (r.nextInt(2) == 0 && libero(l, g.above().relative(d))) l.setBlock(g.above().relative(d), t, 2);
		if (r.nextInt(3) == 0) {
			BlockPos f = g.relative(Direction.Plane.HORIZONTAL.getRandomDirection(r), 2);
			BlockPos fg = suolo(l, f);
			for (int y = 1; y <= h - 1; y++) if (libero(l, fg.above(y))) l.setBlock(fg.above(y), t, 2);
		}
		return true;
	}

	/** albero morto della palude: tronco nudo con uno o due rami spogli e qualche liana */
	static boolean alberoMorto(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos g = suolo(l, o);
		BlockState s = l.getBlockState(g);
		if (!(erboso(s) || s.is(Blocks.MUD) || s.is(Blocks.CLAY))) return false;
		Block log = r.nextInt(3) == 0 ? Blocks.STRIPPED_OAK_LOG : Blocks.OAK_LOG;
		int h = 4 + r.nextInt(4);
		for (int y = 1; y <= h; y++) {
			if (!libero(l, g.above(y))) return y > 2;
			l.setBlock(g.above(y), log.defaultBlockState(), 2);
		}
		int rami = 1 + r.nextInt(2);
		for (int k = 0; k < rami; k++) {
			Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
			BlockPos p = g.above(h - r.nextInt(2));
			for (int i = 1; i <= 1 + r.nextInt(2); i++) {
				BlockPos q = p.relative(d, i).above(i > 1 ? 1 : 0);
				if (!libero(l, q)) break;
				l.setBlock(q, log.defaultBlockState().setValue(BlockStateProperties.AXIS, i > 1 ? Direction.Axis.Y : d.getAxis()), 2);
			}
		}
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos v = g.above(h - 1).relative(d);
			if (r.nextInt(3) == 0 && libero(l, v)) {
				var prop = net.minecraft.world.level.block.VineBlock.getPropertyForFace(d.getOpposite());
				for (int y = 0; y < 3 && libero(l, v.below(y)); y++) l.setBlock(v.below(y), Blocks.VINE.defaultBlockState().setValue(prop, true), 2);
			}
		}
		return true;
	}

	/** tronco mezzo affondato nell'acqua della palude */
	static boolean troncoAffondato(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos p = l.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, o).below();
		if (!l.getBlockState(p).is(Blocks.WATER) || l.getBlockState(p.below()).is(Blocks.WATER) && l.getBlockState(p.below(2)).is(Blocks.WATER)) return false;
		Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
		int lun = 3 + r.nextInt(3);
		for (int i = 0; i < lun; i++) {
			BlockPos q = p.relative(d, i);
			if (!l.getBlockState(q).is(Blocks.WATER)) break;
			l.setBlock(q, Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, d.getAxis()), 2);
			if (r.nextInt(3) == 0 && l.isEmptyBlock(q.above())) l.setBlock(q.above(), Blocks.MOSS_CARPET.defaultBlockState(), 2);
		}
		return true;
	}

	// ---------------- 2. bordi ----------------

	static boolean terreno(BlockState s) {
		return s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.SAND) || s.is(Blocks.RED_SAND) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.PODZOL)
			|| s.is(Blocks.MUD) || s.is(Blocks.GRAVEL) || s.is(Blocks.MYCELIUM) || s.is(Blocks.SNOW_BLOCK);
	}

	/** Dove due biomi si toccano, il terreno dell'uno entra a chiazze nell'altro per una decina di blocchi. */
	static boolean bordi(WorldGenLevel l, RandomSource r, BlockPos o) {
		int x0 = o.getX() & ~15, z0 = o.getZ() & ~15;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		int[][] dir = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {1, -1}, {-1, 1}};
		boolean fatto = false;
		int mare = l.getSeaLevel();
		for (int dx = 0; dx < 16; dx++)
			for (int dz = 0; dz < 16; dz++) {
				int x = x0 + dx, z = z0 + dz;
				int y = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
				if (y < mare - 1 || l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1 != y) continue;
				BlockState t = l.getBlockState(p.set(x, y, z));
				if (!terreno(t)) continue;
				Holder<Biome> bio = l.getBiome(p);
				long h = (x * 341873128712L) ^ (z * 132897987541L) ^ l.getSeed();
				RandomSource rr = RandomSource.create(h);
				int[] d = dir[rr.nextInt(8)];
				int dist = 2 + rr.nextInt(9);
				int nx = x + d[0] * dist, nz = z + d[1] * dist;
				int ny = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, nx, nz) - 1;
				if (Math.abs(ny - y) > 2) continue;
				BlockState n = l.getBlockState(p.set(nx, ny, nz));
				if (!terreno(n) || n.getBlock() == t.getBlock()) continue;
				if (l.getBiome(p).is(bio)) continue;   // stesso bioma: niente bordo
				// più vicino al confine, più probabile
				if (rr.nextInt(11) < dist) continue;
				l.setBlock(p.set(x, y, z), n.is(Blocks.SNOW_BLOCK) ? Blocks.SNOW_BLOCK.defaultBlockState() : n, 2);
				// l'erba non ha senso sulla sabbia: se la cima era erba e sopra c'era una pianta, la tolgo
				BlockState sopra = l.getBlockState(p.above());
				if (!sopra.isAir() && !sopra.canSurvive(l, p.above())) l.setBlock(p.above(), Blocks.AIR.defaultBlockState(), 2);
				fatto = true;
			}
		return fatto;
	}

	// ---------------- 3. montagne ----------------

	/** ghiaioni: ai piedi delle pareti ripide il terreno diventa ghiaia, ciottoli e andesite */
	static boolean ghiaione(WorldGenLevel l, RandomSource r, BlockPos o) {
		int x0 = o.getX() & ~15, z0 = o.getZ() & ~15;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		boolean fatto = false;
		for (int dx = 0; dx < 16; dx++)
			for (int dz = 0; dz < 16; dz++) {
				int x = x0 + dx, z = z0 + dz;
				int y = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
				if (y < 90) continue;
				int alto = 0;
				for (int[] d : new int[][] {{2, 0}, {-2, 0}, {0, 2}, {0, -2}})
					alto = Math.max(alto, l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x + d[0], z + d[1]) - 1 - y);
				if (alto < 4) continue;
				BlockState t = l.getBlockState(p.set(x, y, z));
				if (!(t.is(Blocks.STONE) || t.is(Blocks.GRASS_BLOCK) || t.is(Blocks.DIRT) || t.is(Blocks.SNOW_BLOCK) || t.is(Blocks.COARSE_DIRT))) continue;
				long h = (x * 341873128712L) ^ (z * 132897987541L) ^ l.getSeed();
				int k = (int) Math.floorMod(h >>> 13, 10);
				if (k > 6) continue;
				l.setBlock(p, (k < 3 ? Blocks.GRAVEL : k < 5 ? Blocks.COBBLESTONE : Blocks.ANDESITE).defaultBlockState(), 2);
				BlockState sopra = l.getBlockState(p.above());
				if (!sopra.isAir() && !sopra.canSurvive(l, p.above())) l.setBlock(p.above(), Blocks.AIR.defaultBlockState(), 2);
				fatto = true;
			}
		return fatto;
	}

	/** cascata: una sorgente in una parete di pietra che dà sul vuoto, sotto una pozza di ciottoli muschiosi */
	static boolean cascata(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos g = suolo(l, o);
		for (int t = 0; t < 24; t++) {
			BlockPos p = g.offset(r.nextInt(9) - 4, -2 - r.nextInt(12), r.nextInt(9) - 4);
			if (p.getY() < l.getSeaLevel() + 15) continue;
			if (!l.getBlockState(p).is(Blocks.STONE)) continue;
			Direction aperto = null;
			int solidi = 0;
			for (Direction d : Direction.values()) {
				BlockState v = l.getBlockState(p.relative(d));
				if (v.isAir() && d.getAxis().isHorizontal()) aperto = d;
				else if (v.isSolid()) solidi++;
			}
			if (aperto == null || solidi < 5) continue;
			// sotto l'apertura dev'esserci un bel salto
			BlockPos fuori = p.relative(aperto);
			int salto = 0;
			while (salto < 30 && l.getBlockState(fuori.below(salto + 1)).isAir()) salto++;
			if (salto < 6) continue;
			l.setBlock(p, Blocks.WATER.defaultBlockState(), 2);
			l.scheduleTick(p, Fluids.WATER, 0);
			BlockPos fondo = fuori.below(salto + 1);
			for (int x = -2; x <= 2; x++)
				for (int z = -2; z <= 2; z++) {
					BlockPos q = l.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR_WG, fondo.offset(x, 0, z)).below();
					if (Math.abs(q.getY() - fondo.getY()) <= 2 && (l.getBlockState(q).is(Blocks.STONE) || erboso(l.getBlockState(q))) && r.nextInt(3) > 0)
						l.setBlock(q, (r.nextBoolean() ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE).defaultBlockState(), 2);
				}
			return true;
		}
		return false;
	}

	/** rumore lento per chiazze: valori 0..1 su una griglia di 12 blocchi, interpolati */
	static double lento(long seme, int x, int z, int passo) {
		int gx = Math.floorDiv(x, passo), gz = Math.floorDiv(z, passo);
		double fx = (x - gx * passo) / (double) passo, fz = (z - gz * passo) / (double) passo;
		double a = hv(seme, gx, gz), b2 = hv(seme, gx + 1, gz), c = hv(seme, gx, gz + 1), d = hv(seme, gx + 1, gz + 1);
		fx = fx * fx * (3 - 2 * fx);
		fz = fz * fz * (3 - 2 * fz);
		return (a * (1 - fx) + b2 * fx) * (1 - fz) + (c * (1 - fx) + d * fx) * fz;
	}

	static double hv(long s, int x, int z) {
		long h = s ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL);
		h ^= h >>> 31;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 29;
		return (h >>> 11) / (double) (1L << 53);
	}

	/** neve a chiazze: dove le chiazze lo dicono, la neve lascia vedere la pietra (solo sotto le cime più alte) */
	static boolean neveAChiazze(WorldGenLevel l, RandomSource r, BlockPos o) {
		int x0 = o.getX() & ~15, z0 = o.getZ() & ~15;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int dx = 0; dx < 16; dx++)
			for (int dz = 0; dz < 16; dz++) {
				int x = x0 + dx, z = z0 + dz;
				int y = l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
				if (y > 175) continue;   // le cime vere restano bianche
				double n = lento(l.getSeed() ^ 77, x, z, 11) * 0.7 + lento(l.getSeed() ^ 31, x, z, 4) * 0.3;
				if (n < 0.62) continue;
				BlockState t = l.getBlockState(p.set(x, y, z));
				if (t.is(Blocks.SNOW)) {
					l.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
					p.move(0, -1, 0);
					t = l.getBlockState(p);
				}
				if (t.is(Blocks.SNOW_BLOCK) || t.is(Blocks.POWDER_SNOW))
					l.setBlock(p, (n > 0.75 ? Blocks.STONE : Blocks.GRAVEL).defaultBlockState(), 2);
				else if (t.is(Blocks.GRASS_BLOCK) && t.hasProperty(BlockStateProperties.SNOWY))
					l.setBlock(p, t.setValue(BlockStateProperties.SNOWY, false), 2);
			}
		return true;
	}

	// ---------------- 4. microbiomi ----------------

	/** radura: toglie gli alberi in un cerchio e ci mette erba alta e fiori */
	static boolean radura(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos c = new BlockPos((o.getX() & ~15) + 8, 0, (o.getZ() & ~15) + 8);
		int rag = 5 + r.nextInt(4);
		java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>();
		java.util.Set<BlockPos> visti = new java.util.HashSet<>();
		for (int x = -rag; x <= rag; x++)
			for (int z = -rag; z <= rag; z++) {
				if (x * x + z * z > rag * rag) continue;
				BlockPos g = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, c.offset(x, 0, z)).below();
				for (int y = 0; y < 3; y++) if (l.getBlockState(g.below(y)).is(BlockTags.LOGS)) { q.add(g.below(y)); break; }
			}
		// via gli alberi interi: tronchi e foglie attaccate, entro 5 blocchi dal tronco
		while (!q.isEmpty() && visti.size() < 4000) {
			BlockPos p = q.poll();
			if (!visti.add(p)) continue;
			BlockState s = l.getBlockState(p);
			boolean log = s.is(BlockTags.LOGS), foglia = s.is(BlockTags.LEAVES);
			if (!log && !foglia) continue;
			if (Math.abs(p.getX() - c.getX()) > rag + 5 || Math.abs(p.getZ() - c.getZ()) > rag + 5) continue;
			l.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
			for (int dx = -1; dx <= 1; dx++)
				for (int dy = -1; dy <= 1; dy++)
					for (int dz = -1; dz <= 1; dz++) {
						BlockPos n = p.offset(dx, dy, dz);
						BlockState ns = l.getBlockState(n);
						if (ns.is(BlockTags.LOGS) || ns.is(BlockTags.LEAVES) && foglia || ns.is(BlockTags.LEAVES) && log) q.add(n);
					}
		}
		// sotto, il prato
		Block[] fiori = {Blocks.DANDELION, Blocks.POPPY, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.AZURE_BLUET};
		for (int x = -rag; x <= rag; x++)
			for (int z = -rag; z <= rag; z++) {
				if (x * x + z * z > rag * rag) continue;
				BlockPos g = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, c.offset(x, 0, z)).below();
				BlockState t = l.getBlockState(g);
				if (t.is(Blocks.PODZOL) || t.is(Blocks.COARSE_DIRT) || t.is(Blocks.DIRT)) l.setBlock(g, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
				if (!l.getBlockState(g).is(Blocks.GRASS_BLOCK)) continue;
				BlockPos su = g.above();
				int k = r.nextInt(10);
				if (k < 3) doppia(l, su, Blocks.TALL_GRASS);
				else if (k < 6 && libero(l, su)) l.setBlock(su, Blocks.SHORT_GRASS.defaultBlockState(), 2);
				else if (k < 8 && libero(l, su)) l.setBlock(su, fiori[r.nextInt(fiori.length)].defaultBlockState(), 2);
			}
		return true;
	}

	/** boschetto: qualche albero di un'altra specie tutto insieme */
	static boolean boschetto(WorldGenLevel l, RandomSource r, BlockPos o, String feature, int n) {
		boolean fatto = false;
		for (int i = 0; i < n; i++) {
			BlockPos g = suolo(l, o.offset(r.nextInt(11) - 5, 0, r.nextInt(11) - 5));
			if (l.getBlockState(g).is(Blocks.GRASS_BLOCK) && libero(l, g.above())) fatto |= piazza(l, r, g.above(), feature);
		}
		return fatto;
	}

	/** salici vicino all'acqua: cerca la riva nel chunk e ne mette 2-3 */
	static boolean saliciAllAcqua(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos c0 = new BlockPos(o.getX() & ~15, o.getY(), o.getZ() & ~15);
		for (int t = 0; t < 20; t++) {
			BlockPos g = suolo(l, c0.offset(3 + r.nextInt(10), 0, 3 + r.nextInt(10)));
			if (!l.getBlockState(g).is(Blocks.GRASS_BLOCK) && !l.getBlockState(g).is(Blocks.MUD)) continue;
			boolean acqua = false;
			for (int dx = -3; dx <= 3 && !acqua; dx++)
				for (int dz = -3; dz <= 3 && !acqua; dz++) acqua = l.getBlockState(g.offset(dx, 0, dz)).is(Blocks.WATER);
			if (!acqua) continue;
			boolean fatto = false;
			for (int k = 0; k < 2 + r.nextInt(2); k++) {
				BlockPos q = suolo(l, g.offset(r.nextInt(7) - 3, 0, r.nextInt(7) - 3));
				if ((l.getBlockState(q).is(Blocks.GRASS_BLOCK) || l.getBlockState(q).is(Blocks.MUD)) && libero(l, q.above()))
					fatto |= piazza(l, r, q.above(), r.nextBoolean() ? "riccos:willow" : "riccos:willow_small");
			}
			return fatto;
		}
		return false;
	}

	/** affioramento roccioso: una cresta bassa di pietre diverse, con erba e muschio negli incavi */
	static boolean affioramento(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos g = suolo(l, o);
		if (!erboso(l.getBlockState(g))) return false;
		if (!Nature2.unaOgni(o, 3, 41)) return false;
		Block[] pietre = {Blocks.STONE, Blocks.ANDESITE, Blocks.COBBLESTONE, Blocks.STONE};   // solo pietra, ciottoli e andesite
		double a = r.nextDouble() * Math.PI, lx = Math.cos(a), lz = Math.sin(a);
		int lun = 5 + r.nextInt(6);
		java.util.Set<BlockPos> messi = new java.util.HashSet<>();
		for (int x = -lun; x <= lun; x++)
			for (int z = -lun; z <= lun; z++) {
				double lungo = x * lx + z * lz, largo = -x * lz + z * lx;
				double e = (lungo * lungo) / (lun * lun) + (largo * largo) / 4.0;
				if (e > 1) continue;
				int h = (int) Math.round((1 - e) * (2 + r.nextInt(2)));
				BlockPos base = suolo(l, g.offset(x, 0, z));
				BlockState b0 = l.getBlockState(base);
				if (!erboso(b0) && !b0.is(Blocks.STONE) && !b0.is(Blocks.DIORITE) && !b0.is(Blocks.GRANITE)) continue;
				l.setBlock(base, pietre[r.nextInt(pietre.length)].defaultBlockState(), 2);
				messi.add(base.immutable());
				for (int y = 1; y <= h; y++) if (libero(l, base.above(y))) {
					l.setBlock(base.above(y), pietre[r.nextInt(pietre.length)].defaultBlockState(), 2);
					messi.add(base.above(y));
				}
				BlockPos cima = base.above(h + 1);
				if (h > 0 && r.nextInt(4) == 0 && libero(l, cima)) l.setBlock(cima, (r.nextBoolean() ? Blocks.MOSS_CARPET : Blocks.SHORT_GRASS).defaultBlockState(), 2);
			}
		Nature2.sistemaSotto(l, messi);
		return true;
	}

	/** prato fiorito: una macchia fitta di fiori di due o tre tipi */
	static boolean pratoFiorito(WorldGenLevel l, RandomSource r, BlockPos o) {
		Block[] tutti = {Blocks.POPPY, Blocks.DANDELION, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.AZURE_BLUET, Blocks.ALLIUM, Blocks.RED_TULIP,
			Blocks.WHITE_TULIP, Blocks.PINK_TULIP, Blocks.ORANGE_TULIP};
		Block[] questi = {tutti[r.nextInt(tutti.length)], tutti[r.nextInt(tutti.length)], tutti[r.nextInt(tutti.length)]};
		int rag = 4 + r.nextInt(4);
		boolean fatto = false;
		for (int x = -rag; x <= rag; x++)
			for (int z = -rag; z <= rag; z++) {
				if (x * x + z * z > rag * rag || r.nextInt(3) == 0) continue;
				BlockPos su = suolo(l, o.offset(x, 0, z)).above();
				if (!l.getBlockState(su.below()).is(Blocks.GRASS_BLOCK) || !libero(l, su)) continue;
				l.setBlock(su, (r.nextInt(5) == 0 ? Blocks.SHORT_GRASS : questi[r.nextInt(3)]).defaultBlockState(), 2);
				fatto = true;
			}
		return fatto;
	}

	// ---------------- 5. grotte ----------------

	static boolean roccia(BlockState s) {
		return s.is(Blocks.STONE) || s.is(Blocks.DEEPSLATE) || s.is(Blocks.TUFF) || s.is(Blocks.ANDESITE) || s.is(Blocks.DIORITE) || s.is(Blocks.GRANITE);
	}

	/** in alcune zone (una ogni tanto, decisa dalla regione) le pareti delle grotte hanno cristalli di citrino, zaffiro o quarzo rosa */
	static boolean cristalli(WorldGenLevel l, RandomSource r, BlockPos o) {
		int rx = Math.floorDiv(o.getX(), 64), rz = Math.floorDiv(o.getZ(), 64);
		double z0 = hv(l.getSeed() ^ 4242, rx, rz);
		if (z0 > 0.22) return false;
		String gemma = new String[] {"citrine", "sapphire", "rose_quartz"}[(int) (z0 * 1000) % 3];
		Block grappolo = b(gemma + "_cluster");
		Block blocco = b(gemma + "_block");
		if (grappolo == Blocks.AIR) return false;
		boolean fatto = false;
		for (int t = 0; t < 60; t++) {
			BlockPos p = o.offset(r.nextInt(16) - 8, r.nextInt(16) - 8, r.nextInt(16) - 8);
			if (!l.getBlockState(p).isAir() || p.getY() > 40) continue;
			for (Direction d : Direction.values()) {
				BlockPos m = p.relative(d);
				if (!roccia(l.getBlockState(m))) continue;
				if (r.nextInt(4) == 0 && blocco != Blocks.AIR) l.setBlock(m, (r.nextBoolean() ? Blocks.CALCITE : blocco).defaultBlockState(), 2);
				BlockState g = grappolo.defaultBlockState();
				if (g.hasProperty(BlockStateProperties.FACING)) g = g.setValue(BlockStateProperties.FACING, d.getOpposite());
				l.setBlock(p, g, 2);
				fatto = true;
				break;
			}
		}
		return fatto;
	}

	/** sotto le paludi: le pareti delle grotte diventano fango e argilla */
	static boolean grottaFango(WorldGenLevel l, RandomSource r, BlockPos o) {
		boolean fatto = false;
		for (int t = 0; t < 200; t++) {
			BlockPos p = o.offset(r.nextInt(16) - 8, r.nextInt(10) - 5, r.nextInt(16) - 8);
			if (!roccia(l.getBlockState(p))) continue;
			boolean esposto = false;
			for (Direction d : Direction.values()) if (l.getBlockState(p.relative(d)).isAir()) esposto = true;
			if (!esposto) continue;
			l.setBlock(p, (r.nextInt(4) == 0 ? Blocks.CLAY : Blocks.MUD).defaultBlockState(), 2);
			fatto = true;
		}
		return fatto;
	}

	/** sotto le foreste: muschio sul pavimento delle grotte e radici che pendono dal soffitto */
	static boolean grottaMuschio(WorldGenLevel l, RandomSource r, BlockPos o) {
		boolean fatto = false;
		for (int t = 0; t < 160; t++) {
			BlockPos p = o.offset(r.nextInt(16) - 8, r.nextInt(10) - 5, r.nextInt(16) - 8);
			if (!l.getBlockState(p).isAir()) continue;
			BlockState giu = l.getBlockState(p.below()), su = l.getBlockState(p.above());
			if (roccia(giu) && r.nextInt(2) == 0) {
				l.setBlock(p.below(), Blocks.MOSS_BLOCK.defaultBlockState(), 2);
				if (r.nextInt(3) == 0) l.setBlock(p, Blocks.MOSS_CARPET.defaultBlockState(), 2);
				fatto = true;
			} else if (roccia(su) && r.nextInt(2) == 0) {
				l.setBlock(p.above(), Blocks.ROOTED_DIRT.defaultBlockState(), 2);
				l.setBlock(p, Blocks.HANGING_ROOTS.defaultBlockState(), 2);
				fatto = true;
			}
		}
		return fatto;
	}

	// ---------------- 6. coste ----------------

	/** legno portato dal mare: un tronco scortecciato sdraiato sulla sabbia */
	static boolean legnoDiMare(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos g = suolo(l, o);
		if (!l.getBlockState(g).is(Blocks.SAND) || g.getY() > l.getSeaLevel() + 3) return false;
		Block[] legni = {Blocks.STRIPPED_OAK_LOG, Blocks.STRIPPED_SPRUCE_LOG, Blocks.STRIPPED_BIRCH_LOG, Blocks.STRIPPED_ACACIA_LOG};
		Block log = legni[r.nextInt(legni.length)];
		Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
		int lun = 2 + r.nextInt(3);
		for (int i = 0; i < lun; i++) {
			BlockPos q = suolo(l, g.relative(d, i)).above();
			if (!libero(l, q) || Math.abs(q.getY() - g.getY() - 1) > 1) break;
			l.setBlock(q, log.defaultBlockState().setValue(BlockStateProperties.AXIS, d.getAxis()), 2);
		}
		return true;
	}

	static boolean sassiRiva(WorldGenLevel l, RandomSource r, BlockPos o) {
		Block s = b("stone_pebbles"), c = b("cobblestone_pebbles");
		boolean fatto = false;
		for (int i = 0; i < 6; i++) {
			BlockPos g = suolo(l, o.offset(r.nextInt(9) - 4, 0, r.nextInt(9) - 4));
			BlockState t = l.getBlockState(g);
			if (!(t.is(Blocks.SAND) || t.is(Blocks.GRAVEL) || t.is(Blocks.STONE)) || !libero(l, g.above())) continue;
			Block p = r.nextBoolean() ? s : c;
			if (p != Blocks.AIR && p.defaultBlockState().canSurvive(l, g.above())) {
				l.setBlock(g.above(), p.defaultBlockState(), 2);
				fatto = true;
			}
		}
		return fatto;
	}

	/** duna bassa: un dosso di sabbia di 1-2 blocchi con l'erba secca sopra */
	/** un ciuffo di erba secca sulla sabbia della spiaggia */
	static boolean erbaSecca(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos g = suolo(l, o);
		if (!l.getBlockState(g).is(Blocks.SAND) || g.getY() < l.getSeaLevel()) return false;
		BlockPos su = g.above();
		if (!libero(l, su)) return false;
		if (r.nextInt(4) == 0 && libero(l, su.above())) doppia(l, su, Blocks.TALL_DRY_GRASS);
		else l.setBlock(su, Blocks.SHORT_DRY_GRASS.defaultBlockState(), 2);
		return true;
	}

	static boolean duna(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos g = suolo(l, o);
		if (!l.getBlockState(g).is(Blocks.SAND) || g.getY() < l.getSeaLevel() + 1) return false;
		double rx = 3 + r.nextDouble() * 3, rz = 2 + r.nextDouble() * 2;
		for (int x = -6; x <= 6; x++)
			for (int z = -6; z <= 6; z++) {
				double e = x * x / (rx * rx) + z * z / (rz * rz);
				if (e > 1) continue;
				BlockPos b0 = suolo(l, g.offset(x, 0, z));
				if (!l.getBlockState(b0).is(Blocks.SAND) || Math.abs(b0.getY() - g.getY()) > 1) continue;
				int h = e < 0.35 ? 2 : 1;
				for (int y = 1; y <= h; y++) if (libero(l, b0.above(y))) l.setBlock(b0.above(y), Blocks.SAND.defaultBlockState(), 2);
				BlockPos su = b0.above(h + 1);
				if (r.nextInt(3) == 0 && libero(l, su)) l.setBlock(su, (r.nextInt(3) == 0 ? Blocks.TALL_DRY_GRASS : Blocks.SHORT_DRY_GRASS).defaultBlockState(), 2);
			}
		return true;
	}
}

package it.riccos.mod;

import java.util.List;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Natura: foglie secche colorate, muschi e cespugli autunnali, coralli nuovi, abete innevato, sassi e generazione. */
public final class Natura2 {
	static final String[] FOGLIE = {"rosse", "gialle", "arancioni", "rosa", "verdi"};
	static final String[] MUSCHI = {"red", "orange", "yellow"};
	/** colore, corallo morto vanilla usato quando muore */
	static final String[][] CORALLI = {{"lime", "horn"}, {"green", "tube"}, {"turquoise", "bubble"}, {"light_blue", "brain"}, {"orange", "fire"}};
	static final String[] SASSI = {"stone", "cobblestone", "sandstone", "red_sandstone"};

	static Block abeteInnevato;

	private Natura2() {
	}

	static Identifier id(String n) {
		return Identifier.fromNamespaceAndPath("riccos", n);
	}

	static Block blocco(String n) {
		return BuiltInRegistries.BLOCK.getValue(id(n));
	}

	static Block vanilla(String n) {
		return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(n));
	}

	/** Sassi: da 1 a 4 sassolini sullo stesso blocco, come i petali. */
	public static class Sassi extends HorizontalDirectionalBlock {
		public static final IntegerProperty SASSI = IntegerProperty.create("sassi", 1, 4);
		/** Forma dei sassi (5 serie): fissata quando li piazzi, così non cambia mai. */
		public static final IntegerProperty VARIANTE = IntegerProperty.create("variante", 0, 4);
		private static final VoxelShape FORMA = Block.box(1, 0, 1, 15, 3, 15);

		public Sassi(Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SASSI, 1).setValue(VARIANTE, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, SASSI, VARIANTE);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			BlockState s = c.getLevel().getBlockState(c.getClickedPos());
			if (s.is(this)) return s.setValue(SASSI, Math.min(4, s.getValue(SASSI) + 1));
			return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite())
				.setValue(VARIANTE, Gruppetti.varianteDi(c.getClickedPos()));
		}

		@Override
		protected boolean canBeReplaced(BlockState s, BlockPlaceContext c) {
			if (c.getItemInHand().is(asItem())) return !c.isSecondaryUseActive() && s.getValue(SASSI) < 4;
			// occupano il blocco: niente li sostituisce, si aggiungono solo altri sassi uguali
			return false;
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
	}

	private static void registraCorallo(String c, String morto) {
		// versioni morte proprie della mod
		Block mortoPianta = Fango.blocco("dead_" + c + "_coral", BaseCoralPlantBlock::new, Blocks.DEAD_TUBE_CORAL);
		Block mortoBlocco = Fango.blocco("dead_" + c + "_coral_block", Block::new, Blocks.DEAD_TUBE_CORAL_BLOCK);
		Identifier dv = id("dead_" + c + "_coral_fan"), dm = id("dead_" + c + "_coral_wall_fan");
		Block mortoVentaglio = Registry.register(BuiltInRegistries.BLOCK, dv,
			new BaseCoralFanBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEAD_TUBE_CORAL_FAN).setId(ResourceKey.create(Registries.BLOCK, dv))));
		Block mortoMuro = Registry.register(BuiltInRegistries.BLOCK, dm,
			new BaseCoralWallFanBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEAD_TUBE_CORAL_WALL_FAN).overrideLootTable(mortoVentaglio.getLootTable())
				.overrideDescription(mortoVentaglio.getDescriptionId()).setId(ResourceKey.create(Registries.BLOCK, dm))));
		Registry.register(BuiltInRegistries.ITEM, dv, new StandingAndWallBlockItem(mortoVentaglio, mortoMuro, Direction.DOWN,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, dv)).useBlockDescriptionPrefix()));
		Fango.blocco(c + "_coral", p -> new CoralPlantBlock(mortoPianta, p), Blocks.TUBE_CORAL);
		Fango.blocco(c + "_coral_block", p -> new CoralBlock(mortoBlocco, p), Blocks.TUBE_CORAL_BLOCK);
		Identifier iv = id(c + "_coral_fan"), im = id(c + "_coral_wall_fan");
		Block ventaglio = Registry.register(BuiltInRegistries.BLOCK, iv,
			new CoralFanBlock(mortoVentaglio, BlockBehaviour.Properties.ofFullCopy(Blocks.TUBE_CORAL_FAN).setId(ResourceKey.create(Registries.BLOCK, iv))));
		Block muro = Registry.register(BuiltInRegistries.BLOCK, im,
			new CoralWallFanBlock(mortoMuro, BlockBehaviour.Properties.ofFullCopy(Blocks.TUBE_CORAL_WALL_FAN).overrideLootTable(ventaglio.getLootTable())
				.overrideDescription(ventaglio.getDescriptionId()).setId(ResourceKey.create(Registries.BLOCK, im))));
		Registry.register(BuiltInRegistries.ITEM, iv, new StandingAndWallBlockItem(ventaglio, muro, Direction.DOWN,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, iv)).useBlockDescriptionPrefix()));
	}

	public static void registra() {
		for (String f : FOGLIE) Fango.blocco("foglie_secche_" + f, LeafLitterBlock::new, Blocks.LEAF_LITTER);
		for (String m : MUSCHI) {
			Fango.blocco(m + "_moss_block", p -> new Natura3.Muschio(p, m), Blocks.MOSS_BLOCK);
			Fango.blocco(m + "_moss_carpet", CarpetBlock::new, Blocks.MOSS_CARPET);
		}
		for (String m : new String[] {"orange", "yellow"}) Fango.blocco(m + "_shrub", BushBlock::new, Blocks.BUSH);
		for (String[] c : CORALLI) registraCorallo(c[0], c[1]);
		abeteInnevato = Fango.blocco("snowy_spruce_leaves", p -> new TintedParticleLeavesBlock(0.01F, p), Blocks.SPRUCE_LEAVES);
		for (String s : SASSI) Fango.blocco(s + "_pebbles", p -> new Sassi(p.noCollision().noOcclusion().instabreak()), vanilla(s));

		// ---- generazione ----
		feature("sottobosco_pioppo", Natura2::sottobosco);
		feature("funghi_tronchi", Natura2::funghi);
		feature("sassi_sparsi", Natura2::sassi);
		feature("terra_ferruginosa", Natura2::ferruginosa);
		feature("abete_innevato", Natura2::abeti);
		feature("tronchi_cavi", Natura2::tronchiCavi);
		feature("coralli_nuovi", Natura2::coralli);
		feature("foglie_verdi", Natura2::foglieVerdi);
		feature("campo_lavanda_pieno", Natura2::campoLavanda);
		feature("tane", (l, r, o) -> tana(l, r, o, new String[]{"tana_1", "tana_2", "tana_3", "tana_4", "tana_5", "tana_6"}));
		feature("tane_dappled", (l, r, o) -> tana(l, r, o, new String[]{"dappled_1", "dappled_2", "dappled_3"}));
		feature("tane_neve", (l, r, o) -> tana(l, r, o, new String[]{"neve_1", "neve_2", "neve_3", "neve_4", "neve_5", "neve_6"}));
		feature("tane_deserto", (l, r, o) -> tana(l, r, o, new String[]{"deserto_1", "deserto_2", "deserto_3"}));
		// la pale_3 ha il cuore del creaking: rarissima (1 su 31 tane del pale garden)
		String[] pale = new String[31];
		for (int i = 0; i < 30; i++) pale[i] = i % 2 == 0 ? "pale_1" : "pale_2";
		pale[30] = "pale_3";
		feature("tane_pale", (l, r, o) -> tana(l, r, o, pale));
		feature("foglie_secche_betulle", (l, r, o) -> foglieSotto(l, r, o, Blocks.LEAF_LITTER, 6));
		ResourceKey<Biome> dappled = ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace("dappled_forest"));
		aggiungi("sottobosco_pioppo", GenerationStep.Decoration.TOP_LAYER_MODIFICATION, BiomeSelectors.includeByKey(dappled, Biomes.CHERRY_GROVE));
		aggiungi("funghi_tronchi", GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
			BiomeSelectors.includeByKey(Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST, dappled,
				Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE, Biomes.PALE_GARDEN));
		// funghi nuovi per terra: piccoli a gruppetti, tappeti e, raramente, giganti
		var df = Biomes.DARK_FOREST; var bf = Biomes.BIRCH_FOREST; var ogb = Biomes.OLD_GROWTH_BIRCH_FOREST; var fo = Biomes.FOREST;
		var tai = Biomes.TAIGA; var ogp = Biomes.OLD_GROWTH_PINE_TAIGA; var ogs = Biomes.OLD_GROWTH_SPRUCE_TAIGA;
		java.util.Map<String, ResourceKey<Biome>[]> dove = new java.util.LinkedHashMap<>();
		dove.put("porcini", arr(df, ogp, ogs, fo));
		dove.put("green_russula", arr(bf, ogb, fo, Biomes.SWAMP, Biomes.MANGROVE_SWAMP));
		dove.put("saffron_milk_cap", arr(tai, ogp, Biomes.SNOWY_TAIGA));
		dove.put("chanterelle", arr(bf, ogp, ogs, dappled));
		for (var e : dove.entrySet()) {
			String t = e.getKey();
			feature("funghi_" + t, (l, r, o) -> piccoli(l, r, o, blocco(t)));
			feature("gigante_" + t, (l, r, o) -> gigante(l, r, o, t));
			aggiungi("funghi_" + t, GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(e.getValue()));
			// i giganti solo nell'isola dei funghi
			aggiungi("gigante_" + t, GenerationStep.Decoration.VEGETAL_DECORATION, t.equals("green_russula")
				? BiomeSelectors.includeByKey(Biomes.MUSHROOM_FIELDS, Biomes.SWAMP, Biomes.MANGROVE_SWAMP) // la colombina gigante anche nelle paludi
				: BiomeSelectors.includeByKey(Biomes.MUSHROOM_FIELDS));
		}
		java.util.Map<String, ResourceKey<Biome>[]> tappeti = new java.util.LinkedHashMap<>();
		tappeti.put("red_mushroom_carpet", arr(df, tai, Biomes.SWAMP));
		tappeti.put("brown_mushroom_carpet", arr(df, tai, Biomes.SWAMP));
		tappeti.put("porcini_carpet", arr(df, ogp, ogs, fo));
		tappeti.put("chanterelle_carpet", arr(bf, ogp, ogs, dappled));
		tappeti.put("cremino_carpet", arr(fo, bf));
		tappeti.put("prugnolo_carpet", arr(Biomes.MEADOW, Biomes.CHERRY_GROVE, Biomes.PLAINS));
		for (var e : tappeti.entrySet()) {
			String t = e.getKey();
			feature(t, (l, r, o) -> tappeto(l, r, o, blocco(t)));
			aggiungi(t, GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(e.getValue()));
		}
		net.minecraft.tags.TagKey<Biome> innevati = net.minecraft.tags.TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("c", "is_snowy"));
		net.minecraft.tags.TagKey<Biome> ghiacciati = net.minecraft.tags.TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("c", "is_icy"));
		aggiungi("sassi_sparsi", GenerationStep.Decoration.VEGETAL_DECORATION,
			BiomeSelectors.foundInOverworld().and(BiomeSelectors.tag(innevati).negate()).and(BiomeSelectors.tag(ghiacciati).negate()));
		aggiungi("terra_ferruginosa", GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
			BiomeSelectors.includeByKey(Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA));
		aggiungi("abete_innevato", GenerationStep.Decoration.TOP_LAYER_MODIFICATION, BiomeSelectors.foundInOverworld());
		aggiungi("tronchi_cavi", GenerationStep.Decoration.TOP_LAYER_MODIFICATION, BiomeSelectors.foundInOverworld());
		aggiungi("coralli_nuovi", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.WARM_OCEAN));
		aggiungi("tane", GenerationStep.Decoration.UNDERGROUND_STRUCTURES, BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_FOREST).or(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW))
			.and(BiomeSelectors.excludeByKey(dappled, Biomes.PALE_GARDEN, Biomes.GROVE)));
		aggiungi("tane_neve", GenerationStep.Decoration.UNDERGROUND_STRUCTURES, BiomeSelectors.includeByKey(Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.GROVE));
		aggiungi("tane_dappled", GenerationStep.Decoration.UNDERGROUND_STRUCTURES, BiomeSelectors.includeByKey(dappled));
		aggiungi("tane_deserto", GenerationStep.Decoration.UNDERGROUND_STRUCTURES, BiomeSelectors.includeByKey(Biomes.DESERT));
		aggiungi("tane_pale", GenerationStep.Decoration.UNDERGROUND_STRUCTURES, BiomeSelectors.includeByKey(Biomes.PALE_GARDEN));
		aggiungi("foglie_secche_betulle", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST));
		aggiungi("foglie_verdi", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.FLOWER_FOREST,
			Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.WINDSWEPT_FOREST));
	}

	interface Piazza {
		boolean fai(WorldGenLevel l, RandomSource r, BlockPos o);
	}

	@SuppressWarnings("unchecked")
	static void feature(String n, Piazza p) {
		final MapCodec<Feature>[] codec = new MapCodec[1];
		Feature f = new Feature() {
			@Override
			public MapCodec<? extends Feature> codec() {
				return codec[0];
			}

			@Override
			public boolean place(WorldGenLevel l, ChunkGenerator g, RandomSource r, BlockPos o) {
				return p.fai(l, r, o);
			}
		};
		codec[0] = MapCodec.unit(f);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, id(n), codec[0]);
	}

	private static void aggiungi(String n, GenerationStep.Decoration step, java.util.function.Predicate<net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext> sel) {
		BiomeModifications.addFeature(sel, step, ResourceKey.create(Registries.PLACED_FEATURE, id(n)));
	}

	// ---------------- feature ----------------

	private static BlockPos terreno(WorldGenLevel l, BlockPos o) {
		return l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o);
	}

	/** Il blocco di terreno vero sotto la colonna: salta tappeti di muschio, foglie per terra, erba e simili. */
	private static BlockPos suoloVero(WorldGenLevel l, BlockPos o) {
		BlockPos p = terreno(l, o).below();
		for (int k = 0; k < 4; k++) {
			BlockState s = l.getBlockState(p);
			if (s.isAir() || s.canBeReplaced() || s.is(Blocks.PALE_MOSS_CARPET) || s.is(Blocks.MOSS_CARPET) || s.is(Blocks.LEAF_LITTER)
				|| s.getBlock() instanceof net.minecraft.world.level.block.VegetationBlock || !s.isSolid()) p = p.below();
			else break;
		}
		return p;
	}

	private static boolean erboso(BlockState s) {
		return s.is(BlockTags.DIRT) || s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.PODZOL);
	}

	static final String[] COLORI_PIOPPO = {"red", "orange", "yellow"};

	static final ResourceKey<Biome> DAPPLED = ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace("dappled_forest"));

	/** La colonna è davvero bosco di pioppi o ciliegeto (non basta il bioma dell'angolo del chunk). */
	private static boolean giusto(WorldGenLevel l, BlockPos p) {
		var b = l.getBiome(p);
		return b.is(DAPPLED) || b.is(Biomes.CHERRY_GROVE);
	}

	private static String coloreFoglie(WorldGenLevel l, BlockPos p) {
		for (int h = 2; h < 26; h++) {
			String k = BuiltInRegistries.BLOCK.getKey(l.getBlockState(p.above(h)).getBlock()).getPath();
			if (k.equals("red_poplar_leaves")) return "red";
			if (k.equals("orange_poplar_leaves")) return "orange";
			if (k.equals("yellow_poplar_leaves")) return "yellow";
			if (k.equals("cherry_leaves")) return "pink";
		}
		return null;
	}

	private static String foglieDi(String colore) {
		return switch (colore) {
			case "red" -> "rosse";
			case "orange" -> "arancioni";
			case "yellow" -> "gialle";
			default -> "rosa";
		};
	}

	/** rumore a celle: ogni zona 5x5 ha la sua "densità", così le foglie vengono a chiazze */
	private static float chiazza(int x, int z, long seme) {
		long h = (Math.floorDiv(x, 5) * 73856093L) ^ (Math.floorDiv(z, 5) * 19349663L) ^ seme;
		h = (h ^ (h >>> 13)) * 0x5bd1e995L;
		return ((h >>> 8) & 0xFFFF) / 65535F;
	}

	private static BlockState lettiera(String colore, RandomSource r, BlockState vecchia) {
		BlockState s = blocco("foglie_secche_" + foglieDi(colore)).defaultBlockState();
		Direction f = vecchia != null && vecchia.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? vecchia.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.Plane.HORIZONTAL.getRandomDirection(r);
		int n = vecchia != null && vecchia.hasProperty(BlockStateProperties.SEGMENT_AMOUNT) ? vecchia.getValue(BlockStateProperties.SEGMENT_AMOUNT) : 1 + r.nextInt(4);
		return s.setValue(BlockStateProperties.HORIZONTAL_FACING, f).setValue(BlockStateProperties.SEGMENT_AMOUNT, n);
	}

	/**
	 * Sottobosco dei pioppi (e dei ciliegi): le foglie secche vanilla diventano del colore degli alberi sopra,
	 * il terreno si riempie di foglie colorate a chiazze e ogni tanto c'è una grande macchia di muschio con i cespugli dello stesso colore.
	 */
	private static boolean sottobosco(WorldGenLevel l, RandomSource r, BlockPos o) {
		int x0 = o.getX() & ~15, z0 = o.getZ() & ~15;
		long seme = l.getSeed();
		boolean fatto = false;
		boolean ciliegi = l.getBiome(new BlockPos(x0 + 8, o.getY() + 64, z0 + 8)).is(Biomes.CHERRY_GROVE);
		for (int dx = 0; dx < 16; dx++)
			for (int dz = 0; dz < 16; dz++) {
				BlockPos p = terreno(l, new BlockPos(x0 + dx, 0, z0 + dz));
				if (!giusto(l, p)) continue;
				BlockState qui = l.getBlockState(p);
				if (!erboso(l.getBlockState(p.below()))) continue;
				String c = coloreFoglie(l, p);
				if (ciliegi && !"pink".equals(c)) continue;
				if (c == null) c = COLORI_PIOPPO[(int) (chiazza(p.getX() + 17, p.getZ() + 17, seme * 31) * 2.999F)];
				if (qui.is(Blocks.LEAF_LITTER)) {
					l.setBlock(p, lettiera(c, r, qui), 2);
					fatto = true;
				} else if (!ciliegi && qui.isAir() && r.nextInt(70) == 0) {
					// cespuglio sparso del colore degli alberi sopra
					Block cesp = c.equals("red") ? vanilla("red_shrub") : c.equals("pink") ? null : blocco(c + "_shrub");
					if (cesp != null && cesp != Blocks.AIR) { l.setBlock(p, cesp.defaultBlockState(), 2); fatto = true; }
				} else if (qui.isAir() && r.nextFloat() < 0.15F + 0.6F * chiazza(p.getX(), p.getZ(), seme)) {
					l.setBlock(p, lettiera(c, r, null), 2);
					fatto = true;
				}
			}
		// chiazze di terra brulla (1-2 per chunk)
		if (!ciliegi) for (int k = 1 + r.nextInt(2); k > 0; k--) {
			BlockPos centro = terreno(l, new BlockPos(x0 + r.nextInt(16), 0, z0 + r.nextInt(16)));
			if (!giusto(l, centro)) continue;
			double rx = 1.5 + r.nextDouble() * 2, rz = 1.5 + r.nextDouble() * 2;
			for (int dx = -4; dx <= 4; dx++)
				for (int dz = -4; dz <= 4; dz++) {
					if (dx * dx / (rx * rx) + dz * dz / (rz * rz) > 1 + r.nextFloat() * 0.3) continue;
					BlockPos q = terreno(l, centro.offset(dx, 0, dz)).below();
					if (l.getBlockState(q).is(Blocks.GRASS_BLOCK)) l.setBlock(q, (r.nextInt(5) == 0 ? Blocks.DIRT : Blocks.COARSE_DIRT).defaultBlockState(), 2);
				}
		}
		// grande macchia di muschio colorato, circa in un chunk su due
		if (!ciliegi && r.nextInt(6) == 0) {
			BlockPos centro = terreno(l, new BlockPos(x0 + 4 + r.nextInt(8), 0, z0 + 4 + r.nextInt(8)));
			if (!giusto(l, centro)) return fatto;
			String c = coloreFoglie(l, centro);
			if (c == null || c.equals("pink")) c = COLORI_PIOPPO[r.nextInt(3)];
			Block muschio = blocco(c + "_moss_block"), tappeto = blocco(c + "_moss_carpet");
			Block cesp = c.equals("red") ? vanilla("red_shrub") : blocco(c + "_shrub");
			double rx = 4 + r.nextInt(4), rz = 4 + r.nextInt(4);
			for (int dx = -8; dx <= 8; dx++)
				for (int dz = -8; dz <= 8; dz++) {
					double d = (dx * dx) / (rx * rx) + (dz * dz) / (rz * rz);
					if (d > 1 + r.nextFloat() * 0.35) continue; // bordo frastagliato
					BlockPos p = terreno(l, centro.offset(dx, 0, dz));
					if (!giusto(l, p)) continue;
					BlockState sotto = l.getBlockState(p.below());
					if (!erboso(sotto) && !sotto.is(Blocks.MOSS_BLOCK)) continue;
					BlockState qui = l.getBlockState(p);
					if (!qui.isAir() && !qui.is(BlockTags.REPLACEABLE) && !qui.is(Blocks.LEAF_LITTER) && !BuiltInRegistries.BLOCK.getKey(qui.getBlock()).getPath().startsWith("foglie_secche")) continue;
					l.setBlock(p.below(), muschio.defaultBlockState(), 2);
					float t = r.nextFloat();
					if (t < 0.28F) l.setBlock(p, tappeto.defaultBlockState(), 2);
					else if (t < 0.32F && cesp != null && cesp != Blocks.AIR) l.setBlock(p, cesp.defaultBlockState(), 2);
					else l.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
				}
			fatto = true;
		}
		return fatto;
	}

	/** Dov'è il buco d'entrata di ogni tana (nel tetto, strato 2). */
	private static final java.util.Map<String, BlockPos> BUCHI = java.util.Map.ofEntries(
		java.util.Map.entry("neve_1", new BlockPos(5, 2, 3)), java.util.Map.entry("neve_2", new BlockPos(5, 2, 3)), java.util.Map.entry("neve_3", new BlockPos(5, 2, 3)),
		java.util.Map.entry("neve_4", new BlockPos(5, 2, 3)), java.util.Map.entry("neve_5", new BlockPos(3, 2, 2)), java.util.Map.entry("neve_6", new BlockPos(3, 2, 2)),
		java.util.Map.entry("tana_1", new BlockPos(5, 2, 3)),
		java.util.Map.entry("tana_2", new BlockPos(5, 2, 3)),
		java.util.Map.entry("tana_3", new BlockPos(5, 2, 3)),
		java.util.Map.entry("tana_4", new BlockPos(5, 2, 3)),
		java.util.Map.entry("tana_5", new BlockPos(3, 2, 2)),
		java.util.Map.entry("tana_6", new BlockPos(3, 2, 2)),
		java.util.Map.entry("dappled_1", new BlockPos(5, 2, 3)),
		java.util.Map.entry("dappled_2", new BlockPos(5, 2, 3)),
		java.util.Map.entry("dappled_3", new BlockPos(1, 2, 1)),
		java.util.Map.entry("deserto_1", new BlockPos(3, 2, 4)),
		java.util.Map.entry("deserto_2", new BlockPos(3, 2, 4)),
		java.util.Map.entry("deserto_3", new BlockPos(0, 2, 1)),
		java.util.Map.entry("pale_1", new BlockPos(5, 2, 1)),
		java.util.Map.entry("pale_2", new BlockPos(5, 2, 1)),
		java.util.Map.entry("pale_3", new BlockPos(5, 2, 1)));

	/** Tana sottoterra: il tetto della tana diventa il terreno, da fuori si vede solo il buco d'entrata. */
	private static boolean tana(WorldGenLevel l, RandomSource r, BlockPos o, String[] tane) {
		String nome = tane[r.nextInt(tane.length)];
		var tpl = l.getLevel().getServer().getStructureTemplateManager().get(id("tane/" + nome));
		if (tpl.isEmpty()) return false;
		// cerco un punto buono: provo qualche colonna (nei boschi fitti tante finiscono su un tronco)
		BlockPos suolo = null;
		for (int prova = 0; prova < 8 && suolo == null; prova++) {
			BlockPos q = suoloVero(l, new BlockPos((o.getX() & ~15) + 4 + r.nextInt(8), 0, (o.getZ() & ~15) + 4 + r.nextInt(8)));
			BlockState ss = l.getBlockState(q);
			if (ss.is(Blocks.GRASS_BLOCK) || ss.is(Blocks.PODZOL) || ss.is(Blocks.MOSS_BLOCK) || ss.is(Blocks.PALE_MOSS_BLOCK) || ss.is(Blocks.SAND)) suolo = q;
		}
		if (suolo == null) return false;
		var rot = net.minecraft.world.level.block.Rotation.getRandom(r);
		var imp = new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings().setRotation(rot).setIgnoreEntities(true);
		// terreno abbastanza piatto: controllo i quattro angoli (girati come la tana)
		BlockPos base = suolo.below(2);
		var dim = tpl.get().getSize();
		for (BlockPos c : new BlockPos[]{new BlockPos(0, 0, 0), new BlockPos(dim.getX() - 1, 0, 0), new BlockPos(0, 0, dim.getZ() - 1), new BlockPos(dim.getX() - 1, 0, dim.getZ() - 1)}) {
			BlockPos q = base.offset(net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.transform(c, net.minecraft.world.level.block.Mirror.NONE, rot, BlockPos.ZERO));
			int h = suoloVero(l, q).getY();
			if (Math.abs(h - suolo.getY()) > 1) return false;
		}
		// prima mi segno com'è il terreno sopra la tana (il suo tetto), così dopo lo rimetto uguale e la tana si mimetizza
		java.util.Map<BlockPos, BlockState> prima = new java.util.HashMap<>();
		for (int tx = 0; tx < dim.getX(); tx++)
			for (int tz = 0; tz < dim.getZ(); tz++) {
				BlockPos q = base.offset(net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.transform(new BlockPos(tx, dim.getY() - 1, tz), net.minecraft.world.level.block.Mirror.NONE, rot, BlockPos.ZERO));
				prima.put(q, l.getBlockState(q));
			}
		tpl.get().placeInWorld(l, base, base, imp, r, 2);
		BlockPos bucoTetto = base.offset(net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.transform(BUCHI.get(nome), net.minecraft.world.level.block.Mirror.NONE, rot, BlockPos.ZERO));
		for (var e : prima.entrySet()) {
			if (e.getKey().equals(bucoTetto)) continue;
			BlockState ora = l.getBlockState(e.getKey()), era = e.getValue();
			// la terra brulla e quella con le radici del tetto restano: sono il segno che lì sotto c'è una tana
			if (ora.is(Blocks.COARSE_DIRT) || ora.is(Blocks.ROOTED_DIRT)) continue;
			boolean terraOra = ora.is(Blocks.DIRT) || ora.is(Blocks.COARSE_DIRT) || ora.is(Blocks.ROOTED_DIRT) || ora.is(Blocks.GRASS_BLOCK) || ora.is(Blocks.MOSS_BLOCK) || ora.is(Blocks.PODZOL)
				|| ora.is(Blocks.PALE_MOSS_BLOCK) || ora.is(Blocks.SAND) || ora.is(Blocks.SANDSTONE);
			boolean terraEra = era.is(Blocks.GRASS_BLOCK) || era.is(Blocks.PODZOL) || era.is(Blocks.MOSS_BLOCK) || era.is(Blocks.DIRT) || era.is(Blocks.COARSE_DIRT)
				|| era.is(Blocks.PALE_MOSS_BLOCK) || era.is(Blocks.SAND) || era.is(Blocks.SANDSTONE);
			if (terraOra && terraEra) l.setBlock(e.getKey(), era, 2);
		}
		if (nome.startsWith("neve_")) {
			// un po' di neve sul tetto, ma la terra brulla e quella con le radici restano scoperte: si capisce che sotto c'è qualcosa
			for (BlockPos q : prima.keySet()) {
				if (q.equals(bucoTetto)) continue;
				BlockState t = l.getBlockState(q), sopra = l.getBlockState(q.above());
				if (t.is(Blocks.COARSE_DIRT) || t.is(Blocks.ROOTED_DIRT)) {
					if (sopra.is(Blocks.SNOW)) l.setBlock(q.above(), Blocks.AIR.defaultBlockState(), 2);
				} else if (t.is(Blocks.GRASS_BLOCK) && sopra.isAir()) {
					l.setBlock(q.above(), Blocks.SNOW.defaultBlockState(), 2);
					l.setBlock(q, t.setValue(BlockStateProperties.SNOWY, true), 2);
				}
			}
		}
		// sopra il buco via erba, fiori, sassi e simili, così si vede
		BlockPos buco = base.offset(net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.transform(BUCHI.get(nome), net.minecraft.world.level.block.Mirror.NONE, rot, BlockPos.ZERO));
		for (int k = 1; k <= 2; k++) {
			BlockState s = l.getBlockState(buco.above(k));
			if (!s.isAir() && (s.canBeReplaced() || s.getBlock() instanceof net.minecraft.world.level.block.VegetationBlock || s.is(Blocks.SNOW))) l.setBlock(buco.above(k), Blocks.AIR.defaultBlockState(), 2);
		}
		return true;
	}

	static final ResourceKey<Biome> CAMPI_LAVANDA = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("riccos", "lavender_fields"));

	/** Punti intorno alla colonna per capire quanto si è vicini al bordo del bioma. */
	private static final int[][] BORDO = {{0, 0}, {4, 0}, {-4, 0}, {0, 4}, {0, -4}, {7, 7}, {-7, 7}, {7, -7}, {-7, -7}, {10, 0}, {-10, 0}, {0, 10}, {0, -10}};

	/** Campi di lavanda: quasi ogni blocco d'erba ha la sua lavanda (circa il 90%), un terzo è lavanda alta. */
	private static boolean campoLavanda(WorldGenLevel l, RandomSource r, BlockPos o) {
		int x0 = o.getX() & ~15, z0 = o.getZ() & ~15;
		Block bassa = blocco("lavanda"), alta = blocco("lavanda_alta");
		boolean fatto = false;
		for (int dx = 0; dx < 16; dx++)
			for (int dz = 0; dz < 16; dz++) {
				BlockPos p = terreno(l, new BlockPos(x0 + dx, 0, z0 + dz));
				if (!l.getBiome(p).is(CAMPI_LAVANDA)) continue;
				if (!l.getBlockState(p.below()).is(Blocks.GRASS_BLOCK)) continue;
				BlockState qui = l.getBlockState(p);
				if (!qui.isAir() && !qui.is(Blocks.SHORT_GRASS)) continue;
				// verso il bordo del bioma la lavanda si dirada piano piano, così non sembra tagliata col coltello
				int dentro = 0;
				for (int[] d : BORDO) if (l.getBiome(p.offset(d[0], 0, d[1])).is(CAMPI_LAVANDA)) dentro++;
				float f = Math.max(0F, (dentro / (float) BORDO.length - 0.15F) / 0.85F);
				if (r.nextFloat() >= 0.9F * f * f) continue;
				if (r.nextInt(3) == 0 && (l.getBlockState(p.above()).isAir())) {
					l.setBlock(p, alta.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER), 2);
					l.setBlock(p.above(), alta.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2);
				} else l.setBlock(p, bassa.defaultBlockState(), 2);
				fatto = true;
			}
		return fatto;
	}

	/** Il 70% dei tronchi caduti diventa tronco cavo (stessa specie, stesso verso). */
	private static boolean tronchiCavi(WorldGenLevel l, RandomSource r, BlockPos o) {
		int x0 = o.getX() & ~15, z0 = o.getZ() & ~15;
		// niente tronchi cavi nei chunk con villaggi o altre strutture a jigsaw: lì i tronchi orizzontali sono travi delle case
		for (var st : l.getChunk(o).getAllReferences().entrySet())
			if (!st.getValue().isEmpty() && st.getKey().type() == net.minecraft.world.level.levelgen.structure.StructureType.JIGSAW) return false;
		java.util.Set<BlockPos> visti = new java.util.HashSet<>();
		boolean fatto = false;
		for (int dx = 0; dx < 16; dx++)
			for (int dz = 0; dz < 16; dz++) {
				BlockPos p = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x0 + dx, 0, z0 + dz)).below();
				for (int k = 0; k < 2; k++, p = p.below()) {
					BlockState s = l.getBlockState(p);
					if (visti.contains(p) || !s.is(BlockTags.LOGS) || !s.hasProperty(BlockStateProperties.AXIS)) continue;
					Direction.Axis ax = s.getValue(BlockStateProperties.AXIS);
					if (ax == Direction.Axis.Y) break;
					Block cavo = BuiltInRegistries.BLOCK.getValue(id("hollow_" + BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath()));
					if (cavo == null || cavo == Blocks.AIR) break;
					// tutto il tronco caduto, lungo il suo asse
					Direction avanti = Direction.fromAxisAndDirection(ax, Direction.AxisDirection.POSITIVE);
					BlockPos inizio = p;
					while (l.getBlockState(inizio.relative(avanti.getOpposite())).is(s.getBlock())) inizio = inizio.relative(avanti.getOpposite());
					java.util.List<BlockPos> tronco = new java.util.ArrayList<>();
					for (BlockPos q = inizio; l.getBlockState(q).is(s.getBlock()) && tronco.size() < 16; q = q.relative(avanti)) tronco.add(q);
					visti.addAll(tronco);
					// solo tronchi caduti a terra: sotto quasi tutto il tronco ci dev'essere terreno (non aria, foglie o altri tronchi),
					// così i rami orizzontali degli alberi (acacia, quercia scura, ciliegio...) restano normali
					int appoggiati = 0;
					for (BlockPos q : tronco) {
						BlockState sotto = l.getBlockState(q.below());
						if (!sotto.isAir() && !sotto.is(BlockTags.LOGS) && !sotto.is(BlockTags.LEAVES) && sotto.isFaceSturdy(l, q.below(), Direction.UP)) appoggiati++;
					}
					if (appoggiati * 4 < tronco.size() * 3) break;
					long h = (inizio.asLong() * 0x9E3779B97F4A7C15L) ^ l.getSeed();
					if (Math.floorMod(h >>> 17, 100) >= 70) break;
					for (BlockPos q : tronco) {
						BlockState v = l.getBlockState(q);
						l.setBlock(q, cavo.defaultBlockState().setValue(BlockStateProperties.AXIS, v.getValue(BlockStateProperties.AXIS)), 2);
					}
					fatto = true;
					break;
				}
			}
		return fatto;
	}

	/** Barriere dei coralli nuovi nell'oceano caldo: piccoli blocchi di corallo con sopra coralli e ventagli, e ventagli sui fianchi. */
	private static boolean coralli(WorldGenLevel l, RandomSource r, BlockPos o) {
		boolean fatto = false;
		for (int i = 0; i < 3; i++) {
			String c = CORALLI[r.nextInt(CORALLI.length)][0];
			Block blocco = blocco(c + "_coral_block"), pianta = blocco(c + "_coral"), ventaglio = blocco(c + "_coral_fan"), muro = blocco(c + "_coral_wall_fan");
			BlockPos fondo = l.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR_WG, o.offset(r.nextInt(16) - 8, 0, r.nextInt(16) - 8));
			if (!l.getBlockState(fondo).is(Blocks.WATER) || !l.getBlockState(fondo.above(3)).is(Blocks.WATER)) continue;
			java.util.List<BlockPos> blocchi = new java.util.ArrayList<>();
			int alto = 1 + r.nextInt(3);
			for (int y = 0; y < alto; y++) blocchi.add(fondo.above(y));
			for (int b = r.nextInt(4); b > 0; b--) {
				BlockPos q = fondo.above(r.nextInt(alto)).relative(Direction.Plane.HORIZONTAL.getRandomDirection(r));
				if (l.getBlockState(q).is(Blocks.WATER) && l.getBlockState(q.below()).isSolid() || blocchi.contains(q.below())) blocchi.add(q);
			}
			for (BlockPos q : blocchi) if (l.getBlockState(q).is(Blocks.WATER)) l.setBlock(q, blocco.defaultBlockState(), 2);
			for (BlockPos q : blocchi) {
				BlockPos su = q.above();
				if (l.getBlockState(su).is(Blocks.WATER) && r.nextInt(3) != 0) l.setBlock(su, (r.nextBoolean() ? pianta : ventaglio).defaultBlockState(), 2);
				for (Direction d : Direction.Plane.HORIZONTAL) {
					BlockPos lato = q.relative(d);
					if (r.nextInt(4) == 0 && l.getBlockState(lato).is(Blocks.WATER))
						l.setBlock(lato, muro.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, d), 2);
				}
			}
			// qualche corallo sparso intorno
			for (int k = 0; k < 6; k++) {
				BlockPos q = l.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR_WG, fondo.offset(r.nextInt(7) - 3, 0, r.nextInt(7) - 3));
				if (l.getBlockState(q).is(Blocks.WATER) && l.getBlockState(q.above()).is(Blocks.WATER) && l.getBlockState(q.below()).isSolid())
					l.setBlock(q, (r.nextBoolean() ? pianta : ventaglio).defaultBlockState(), 2);
			}
			fatto = true;
		}
		return fatto;
	}

	/** Funghi a mensola sui fianchi dei tronchi: chiari sulle betulle, scuri sulle querce scure. */
	@SafeVarargs
	private static ResourceKey<Biome>[] arr(ResourceKey<Biome>... b) {
		return b;
	}

	private static boolean suoloFunghi(BlockState s) {
		return s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.PODZOL) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.DIRT) || s.is(Blocks.MOSS_BLOCK) || s.is(Blocks.MYCELIUM) || s.is(Blocks.MUD);
	}

	/** Gruppetto di 2-5 funghi piccoli intorno al punto. */
	private static boolean piccoli(WorldGenLevel l, RandomSource r, BlockPos o, Block fungo) {
		int quanti = 2 + r.nextInt(4), fatti = 0;
		for (int i = 0; i < 14 && fatti < quanti; i++) {
			BlockPos p = terreno(l, o.offset(r.nextInt(9) - 4, 0, r.nextInt(9) - 4));
			BlockState qui = l.getBlockState(p);
			if (!(qui.isAir() || qui.is(Blocks.SHORT_GRASS)) || !suoloFunghi(l.getBlockState(p.below()))) continue;
			l.setBlock(p, fungo.defaultBlockState(), 2);
			fatti++;
		}
		return fatti > 0;
	}

	/** Chiazza di 2-5 tappeti di funghetti, ognuno con 1-4 quarti e girato a caso. */
	private static boolean tappeto(WorldGenLevel l, RandomSource r, BlockPos o, Block t) {
		int quanti = 2 + r.nextInt(4), fatti = 0;
		for (int i = 0; i < 12 && fatti < quanti; i++) {
			BlockPos p = terreno(l, o.offset(r.nextInt(7) - 3, 0, r.nextInt(7) - 3));
			BlockState qui = l.getBlockState(p);
			if (!(qui.isAir() || qui.is(Blocks.SHORT_GRASS)) || !suoloFunghi(l.getBlockState(p.below()))) continue;
			l.setBlock(p, t.defaultBlockState().setValue(net.minecraft.world.level.block.FlowerBedBlock.AMOUNT, 1 + r.nextInt(4))
				.setValue(net.minecraft.world.level.block.FlowerBedBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r)), 2);
			fatti++;
		}
		return fatti > 0;
	}

	/** Fungo gigante raro, su terreno libero. */
	private static boolean gigante(WorldGenLevel l, RandomSource r, BlockPos o, String tipo) {
		BlockPos p = terreno(l, o);
		BlockState sotto = l.getBlockState(p.below());
		if (!suoloFunghi(sotto)) return false;
		return Funghi.gigante(l, p, tipo, r);
	}

	private static boolean funghi(WorldGenLevel l, RandomSource r, BlockPos o) {
		// come i funghi vanilla sui tronchi caduti: si attaccano al legno dopo che gli alberi sono già stati generati.
		// Il 60% dei tronchi in piedi ha un gruppetto di 2-4 funghi, a volte su due lati.
		int x0 = o.getX() & ~15, z0 = o.getZ() & ~15;
		boolean fatto = false;
		for (int dx = 0; dx < 16; dx++)
			for (int dz = 0; dz < 16; dz++) {
				BlockPos cima = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x0 + dx, 0, z0 + dz));
				// scendo fino al primo legno e poi lungo il tronco fino a terra
				BlockPos p = cima.below();
				int giri = 0;
				while (giri++ < 40 && (l.getBlockState(p).isAir() || l.getBlockState(p).is(BlockTags.LEAVES))) p = p.below();
				BlockState s = l.getBlockState(p);
				Block fungo = s.is(Blocks.BIRCH_LOG) ? blocco("fungo_mensola_betulla") : (s.is(Blocks.DARK_OAK_LOG) || s.is(vanilla("poplar_log"))) ? blocco("fungo_mensola")
					: s.is(Blocks.OAK_LOG) ? blocco("banded_shelf_fungus") : s.is(Blocks.JUNGLE_LOG) ? blocco("golden_shelf_fungus") : s.is(Blocks.PALE_OAK_LOG) ? blocco("pale_shelf_mushroom") : null;
				if (fungo == null || s.getValue(BlockStateProperties.AXIS) != Direction.Axis.Y) continue;
				// sulle querce e nella giungla gli alberi sono tantissimi: lì solo un tronco ogni tanto
				if ((s.is(Blocks.OAK_LOG) || s.is(Blocks.JUNGLE_LOG)) && r.nextInt(4) != 0) continue;
				BlockPos base = p;
				while (l.getBlockState(base.below()).is(s.getBlock())) base = base.below();
				int altezza = p.getY() - base.getY() + 1;
				if (altezza < 3 || r.nextInt(5) >= 3) continue;
				Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
				int y = 1 + r.nextInt(Math.max(1, Math.min(4, altezza - 1)));
				for (int k = 2 + r.nextInt(3); k > 0 && y < altezza; k--, y += 1 + r.nextInt(2)) {
					if (k == 2 && r.nextBoolean()) d = d.getClockWise();
					BlockPos q = base.above(y).relative(d);
					if (!l.getBlockState(q).isAir() || !l.getBlockState(q.relative(d.getOpposite())).is(s.getBlock())) continue;
					l.setBlock(q, fungo.defaultBlockState().setValue(FungoMensola.FACING, d).setValue(FungoMensola.MENSOLE, 1 + r.nextInt(3)), 2);
					fatto = true;
				}
			}
		return fatto;
	}

	/** Pozza: poca acqua bassa in una conca piana del prato. */
	private static boolean pozza(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos b0 = l.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, o).below();
		if (!l.getBlockState(b0).is(Blocks.GRASS_BLOCK)) return false;
		double rx = 1.5 + r.nextDouble() * 1.5, rz = 1.5 + r.nextDouble() * 1.5;
		List<BlockPos> acqua = new java.util.ArrayList<>();
		for (int dx = -4; dx <= 4; dx++)
			for (int dz = -4; dz <= 4; dz++)
				if (dx * dx / (rx * rx) + dz * dz / (rz * rz) <= 1) acqua.add(b0.offset(dx, 0, dz));
		for (BlockPos p : acqua) {
			if (!l.getBlockState(p).is(Blocks.GRASS_BLOCK) && !l.getBlockState(p).is(Blocks.DIRT)) return false;
			if (!l.getBlockState(p.below()).isSolid()) return false;
			for (Direction d : Direction.Plane.HORIZONTAL) {
				BlockPos n = p.relative(d);
				if (!acqua.contains(n) && !l.getBlockState(n).isSolid()) return false;
			}
		}
		for (BlockPos p : acqua) {
			l.setBlock(p, Blocks.WATER.defaultBlockState(), 2);
			BlockState sopra = l.getBlockState(p.above());
			if (!sopra.isAir() && !sopra.is(BlockTags.LOGS)) l.setBlock(p.above(), Blocks.AIR.defaultBlockState(), 2);
			if (r.nextInt(3) == 0) l.setBlock(p.below(), Blocks.CLAY.defaultBlockState(), 2);
		}
		return true;
	}

	/** Chiazze di terra ferruginosa nella taiga secolare (una ogni 3 chunk circa, bordi irregolari). */
	private static boolean ferruginosa(WorldGenLevel l, RandomSource r, BlockPos o) {
		// poche chiazze ma grandi: strisce lunghe e storte, come le vene di calcite nelle montagne
		if (r.nextInt(9) != 0) return false;
		Block terra = blocco("ferruginous_dirt");
		BlockPos c = new BlockPos((o.getX() & ~15) + 4 + r.nextInt(8), 0, (o.getZ() & ~15) + 4 + r.nextInt(8));
		double ang = r.nextDouble() * Math.PI, cos = Math.cos(ang), sin = Math.sin(ang);
		double lung = 7 + r.nextDouble() * 5, larg = 1.8 + r.nextDouble() * 1.6, curva = (r.nextDouble() - 0.5) * 0.25;
		boolean fatto = false;
		for (int dx = -13; dx <= 13; dx++)
			for (int dz = -13; dz <= 13; dz++) {
				double u = dx * cos + dz * sin, v = -dx * sin + dz * cos;
				v -= curva * u * u / 2; // la striscia si piega un po'
				double w = larg * (1 - 0.5 * (u / lung) * (u / lung)); // più sottile alle punte
				if (Math.abs(u) > lung || Math.abs(v) > w + r.nextFloat() * 0.6) continue;
				BlockPos q = terreno(l, c.offset(dx, 0, dz)).below();
				BlockState s = l.getBlockState(q);
				if (!s.is(Blocks.GRASS_BLOCK) && !s.is(Blocks.PODZOL) && !s.is(Blocks.COARSE_DIRT) && !s.is(Blocks.DIRT)) continue;
				l.setBlock(q, terra.defaultBlockState(), 2);
				if (r.nextInt(2) == 0 && l.getBlockState(q.below()).is(Blocks.DIRT)) l.setBlock(q.below(), terra.defaultBlockState(), 2);
				fatto = true;
			}
		return fatto;
	}

	/** Foglie verdi appena cadute: qualche mucchietto sotto gli alberi dei boschi. */
	private static boolean foglieVerdi(WorldGenLevel l, RandomSource r, BlockPos o) {
		return foglieSotto(l, r, o, blocco("foglie_secche_verdi"), 8);
	}

	/** Foglie per terra sotto gli alberi, intorno al punto. */
	private static boolean foglieSotto(WorldGenLevel l, RandomSource r, BlockPos o, Block foglie, int tentativi) {
		boolean fatto = false;
		for (int i = 0; i < tentativi; i++) {
			BlockPos p = terreno(l, o.offset(r.nextInt(12) - 6, 0, r.nextInt(12) - 6));
			if (!erboso(l.getBlockState(p.below())) || !(l.getBlockState(p).isAir() || l.getBlockState(p).is(Blocks.SHORT_GRASS))) continue;
			boolean sottoAlbero = false;
			for (int h = 2; h < 20 && !sottoAlbero; h++) sottoAlbero = l.getBlockState(p.above(h)).is(BlockTags.LEAVES);
			if (!sottoAlbero) continue;
			l.setBlock(p, foglie.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r))
				.setValue(BlockStateProperties.SEGMENT_AMOUNT, 1 + r.nextInt(4)), 2);
			fatto = true;
		}
		return fatto;
	}

	/** Sassi sparsi: pietra e ciottolo nei prati, arenaria nel deserto e sulle spiagge, arenaria rossa nelle badlands. */
	private static boolean sassi(WorldGenLevel l, RandomSource r, BlockPos o) {
		boolean fatto = false;
		for (int i = 0; i < 4; i++) {
			BlockPos p = terreno(l, o.offset(r.nextInt(8) - 4, 0, r.nextInt(8) - 4));
			BlockState sotto = l.getBlockState(p.below());
			String tipo;
			if (sotto.is(Blocks.SAND)) tipo = "sandstone";
			else if (sotto.is(Blocks.RED_SAND) || sotto.is(BlockTags.TERRACOTTA)) tipo = "red_sandstone";
			else if (erboso(sotto) || sotto.is(Blocks.STONE) || sotto.is(Blocks.GRAVEL) || sotto.is(Blocks.MUD)) tipo = r.nextBoolean() ? "stone" : "cobblestone";
			else continue;
			if (sotto.is(Blocks.SNOW_BLOCK) || sotto.is(Blocks.POWDER_SNOW)) continue;
			if (!l.getBlockState(p).isAir() && !l.getBlockState(p).is(Blocks.SHORT_GRASS)) continue;
			l.setBlock(p, blocco(tipo + "_pebbles").defaultBlockState().setValue(Sassi.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r))
				.setValue(Sassi.SASSI, 1 + r.nextInt(4)).setValue(Sassi.VARIANTE, r.nextInt(5)), 2);
			fatto = true;
		}
		return fatto;
	}

	/** Tana: piccola buca nel fianco di una collina, con dentro foglie secche, muschio o un cespuglio. */
	private static boolean tana(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos p = terreno(l, o);
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos a = p.relative(d), b = a.relative(d);
			// collina: davanti a noi c'è terra piena per 2 blocchi e anche sopra
			if (!erboso(l.getBlockState(a)) && !l.getBlockState(a).is(Blocks.STONE)) continue;
			if (!l.getBlockState(a.above()).isSolid() || !l.getBlockState(b).isSolid() || !l.getBlockState(b.above()).isSolid()) continue;
			if (!l.getBlockState(p).isAir()) continue;
			l.setBlock(a, Blocks.AIR.defaultBlockState(), 2);
			l.setBlock(b, Blocks.AIR.defaultBlockState(), 2);
			BlockPos fondo = b;
			int s = r.nextInt(3);
			BlockState dentro = switch (s) {
				case 0 -> Blocks.LEAF_LITTER.defaultBlockState().setValue(BlockStateProperties.SEGMENT_AMOUNT, 2 + r.nextInt(3));
				case 1 -> Blocks.MOSS_CARPET.defaultBlockState();
				default -> Blocks.BUSH.defaultBlockState();
			};
			if (dentro.canSurvive(l, fondo)) l.setBlock(fondo, dentro, 2);
			if (r.nextBoolean() && Blocks.LEAF_LITTER.defaultBlockState().canSurvive(l, a))
				l.setBlock(a, Blocks.LEAF_LITTER.defaultBlockState().setValue(BlockStateProperties.SEGMENT_AMOUNT, 1 + r.nextInt(2)), 2);
			return true;
		}
		return false;
	}

	/** Chiazze di muschio sopra le pietre sparse (massi di pietra e ciottolo), non in montagna. */
	private static boolean muschioPietre(WorldGenLevel l, RandomSource r, BlockPos o) {
		boolean fatto = false;
		for (int i = 0; i < 16; i++) {
			BlockPos p = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o.offset(r.nextInt(16) - 8, 0, r.nextInt(16) - 8));
			BlockState sotto = l.getBlockState(p.below());
			if (!(sotto.is(Blocks.COBBLESTONE) || sotto.is(Blocks.MOSSY_COBBLESTONE) || sotto.is(Blocks.STONE) || sotto.is(Blocks.ANDESITE)
				|| sotto.is(Blocks.GRANITE) || sotto.is(Blocks.DIORITE))) continue;
			if (!l.getBlockState(p).isAir()) continue;
			l.setBlock(p, Blocks.MOSS_CARPET.defaultBlockState(), 2);
			fatto = true;
		}
		return fatto;
	}

	/** Negli abeti dei biomi freddi le foglie in cima diventano innevate. */
	private static boolean abeti(WorldGenLevel l, RandomSource r, BlockPos o) {
		boolean fatto = false;
		for (int x = 0; x < 16; x++)
			for (int z = 0; z < 16; z++) {
				BlockPos top = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(o.getX() + x, 0, o.getZ() + z)).below();
				for (int k = 0; k < 2; k++) {
					BlockPos p = top.below(k);
					BlockState s = l.getBlockState(p);
					if (s.is(Blocks.SPRUCE_LEAVES) && l.getBiome(p).value().coldEnoughToSnow(p, l.getSeaLevel())) {
						l.setBlock(p, abeteInnevato.withPropertiesOf(s), 2);
						fatto = true;
					}
					// piante basse nei biomi innevati: nascono già con la neve dentro
					BlockPos pianta = p.above();
					if (k == 0 && Natura3.accettaNeve(l.getBlockState(pianta)) && l.getBiome(pianta).value().coldEnoughToSnow(pianta, l.getSeaLevel())) fatto |= Natura3.innevaBlocco(l, pianta, 1);
				}
			}
		return fatto;
	}

	/** Usato dal mixin: quando nevica su un abete, le foglie in cima si innevano. */
	public static void nevica(net.minecraft.server.level.ServerLevel l, BlockPos top) {
		BlockPos p = top.below();
		BlockState s = l.getBlockState(p);
		if (!l.isRaining() || !l.getBiome(top).value().coldEnoughToSnow(top, l.getSeaLevel())) return;
		if (s.is(Blocks.SPRUCE_LEAVES)) l.setBlockAndUpdate(p, abeteInnevato.withPropertiesOf(s));
		// neve dentro piante, staccionate e sbarre (come in Bedrock)
		if (Natura3.accettaNeve(l.getBlockState(top))) Natura3.innevaBlocco(l, top, 1);
		else if (Natura3.accettaNeve(s)) Natura3.innevaBlocco(l, p, 1);
	}
}

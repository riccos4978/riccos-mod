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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Nature: foglie secche colorate, muschi e cespugli autunnali, coralli nuovi, abete innevato, sassi e generazione. */
public final class Nature2 {
	static final String[] FOGLIE = {"rosse", "gialle", "arancioni", "rosa", "verdi"};
	static final String[] MUSCHI = {"red", "orange", "yellow"};
	/** colore, corallo morto vanilla usato quando muore */
	static final String[][] CORALLI = {{"lime", "horn"}, {"green", "tube"}, {"turquoise", "bubble"}, {"light_blue", "brain"}, {"orange", "fire"}};
	static final String[] SASSI = {"stone", "cobblestone", "sandstone", "red_sandstone"};

	static Block abeteInnevato;

	private Nature2() {
	}

	static Identifier id(String n) {
		return Names.id(n);
	}

	/** Cache dei blocchi per nome: la generazione li chiede di continuo, colonna per colonna. */
	private static final java.util.Map<String, Block> CACHE = new java.util.concurrent.ConcurrentHashMap<>();

	private static Block cerca(String chiave) {
		Block b = CACHE.get(chiave);
		if (b != null) return b;
		b = BuiltInRegistries.BLOCK.getValue(Names.parse(chiave));
		if (b != Blocks.AIR) CACHE.put(chiave, b); // non salvo i blocchi non ancora registrati
		return b;
	}

	static Block registerBlock(String n) {
		return cerca("riccos:" + Names.nuovo(n));
	}

	static Block vanilla(String n) {
		return cerca("minecraft:" + n);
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
				.setValue(VARIANTE, SmallPiles.variantOf(c.getClickedPos()));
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
		Block mortoPianta = Mud.registerBlock("dead_" + c + "_coral", BaseCoralPlantBlock::new, Blocks.DEAD_TUBE_CORAL);
		Block mortoBlocco = Mud.registerBlock("dead_" + c + "_coral_block", Block::new, Blocks.DEAD_TUBE_CORAL_BLOCK);
		Identifier dv = id("dead_" + c + "_coral_fan"), dm = id("dead_" + c + "_coral_wall_fan");
		Block mortoVentaglio = Registry.register(BuiltInRegistries.BLOCK, dv,
			new BaseCoralFanBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEAD_TUBE_CORAL_FAN).setId(ResourceKey.create(Registries.BLOCK, dv))));
		Block mortoMuro = Registry.register(BuiltInRegistries.BLOCK, dm,
			new BaseCoralWallFanBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEAD_TUBE_CORAL_WALL_FAN).overrideLootTable(mortoVentaglio.getLootTable())
				.overrideDescription(mortoVentaglio.getDescriptionId()).setId(ResourceKey.create(Registries.BLOCK, dm))));
		Registry.register(BuiltInRegistries.ITEM, dv, new StandingAndWallBlockItem(mortoVentaglio, mortoMuro, Direction.DOWN,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, dv)).useBlockDescriptionPrefix()));
		Mud.registerBlock(c + "_coral", p -> new CoralPlantBlock(mortoPianta, p), Blocks.TUBE_CORAL);
		Mud.registerBlock(c + "_coral_block", p -> new CoralBlock(mortoBlocco, p), Blocks.TUBE_CORAL_BLOCK);
		Identifier iv = id(c + "_coral_fan"), im = id(c + "_coral_wall_fan");
		Block ventaglio = Registry.register(BuiltInRegistries.BLOCK, iv,
			new CoralFanBlock(mortoVentaglio, BlockBehaviour.Properties.ofFullCopy(Blocks.TUBE_CORAL_FAN).setId(ResourceKey.create(Registries.BLOCK, iv))));
		Block muro = Registry.register(BuiltInRegistries.BLOCK, im,
			new CoralWallFanBlock(mortoMuro, BlockBehaviour.Properties.ofFullCopy(Blocks.TUBE_CORAL_WALL_FAN).overrideLootTable(ventaglio.getLootTable())
				.overrideDescription(ventaglio.getDescriptionId()).setId(ResourceKey.create(Registries.BLOCK, im))));
		Registry.register(BuiltInRegistries.ITEM, iv, new StandingAndWallBlockItem(ventaglio, muro, Direction.DOWN,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, iv)).useBlockDescriptionPrefix()));
	}

	public static void register() {
		for (String f : FOGLIE) Mud.registerBlock("foglie_secche_" + f, LeafLitterBlock::new, Blocks.LEAF_LITTER);
		for (String m : MUSCHI) {
			Mud.registerBlock(m + "_moss_block", p -> new Nature3.Muschio(p, m), Blocks.MOSS_BLOCK);
			Mud.registerBlock(m + "_moss_carpet", CarpetBlock::new, Blocks.MOSS_CARPET);
		}
		for (String m : new String[] {"orange", "yellow"}) Mud.registerBlock(m + "_shrub", BushBlock::new, Blocks.BUSH);
		for (String[] c : CORALLI) registraCorallo(c[0], c[1]);
		// foglie innevate dei mondi vecchi (ora le fa la mod Snow): tornano foglie di abete normali
		abeteInnevato = Mud.registerBlock("snowy_spruce_leaves", p -> new TintedParticleLeavesBlock(0.01F, p) {
			@Override
			protected boolean isRandomlyTicking(BlockState s) {
				return true;
			}

			@Override
			protected void randomTick(BlockState s, net.minecraft.server.level.ServerLevel l, BlockPos q, RandomSource r) {
				l.setBlock(q, Blocks.SPRUCE_LEAVES.withPropertiesOf(s), 2);
			}
		}, Blocks.SPRUCE_LEAVES);
		for (String s : SASSI) Mud.registerBlock(s + "_pebbles", p -> new Sassi(p.noCollision().noOcclusion().instabreak()), vanilla(s));

		// ---- generazione ----
		feature("sottobosco_pioppo", Nature2::sottobosco);
		feature("funghi_tronchi", Nature2::funghi);
		feature("sassi_sparsi", Nature2::sassi);
		feature("massi_mediterranei", Nature2::massi);
		feature("massi_comuni", Nature2::massiComuni);
		feature("terra_ferruginosa", Nature2::ferruginosa);
		feature("tronchi_cavi", Nature2::tronchiCavi);
		// sottobosco fitto delle foreste nuove: erba, felci, cespugli, erba alta e foglie secche per terra
		feature("sottobosco_faggeta", (l, r, o) -> sottoboscoFitto(l, r, o, true));
		feature("sottobosco_jacarande", (l, r, o) -> sottoboscoFitto(l, r, o, false));
		// chiazze di muschio vanilla per terra nella faggeta, col tappeto di muschio qua e là
		feature("muschio_faggeta", (l, r, o) -> {
			boolean fatto = false;
			int rag = 2 + r.nextInt(3);
			for (int dx = -rag; dx <= rag; dx++)
				for (int dz = -rag; dz <= rag; dz++) {
					if (dx * dx + dz * dz > rag * rag + r.nextInt(3)) continue;
					BlockPos p = groundAt(l, o.offset(dx, 0, dz)).below();
					if (!l.getBlockState(p).is(Blocks.GRASS_BLOCK)) continue;
					l.setBlock(p, Blocks.MOSS_BLOCK.defaultBlockState(), 2);
					BlockPos su = p.above();
					BlockState qui = l.getBlockState(su);
					if ((qui.isAir() || qui.is(Blocks.SHORT_GRASS)) && r.nextInt(3) == 0) l.setBlock(su, Blocks.MOSS_CARPET.defaultBlockState(), 2);
					fatto = true;
				}
			return fatto;
		});
		// macchia di palo verde: massi di arenaria rossa e terracotta, e cactus alti 3-5 blocchi
		feature("rocce_rosse", (l, r, o) -> {
			BlockPos c = groundAt(l, o);
			if (!l.getBlockState(c.below()).is(BlockTags.SAND)) return false;
			int rag = 1 + r.nextInt(2);
			Block[] pietre = {Blocks.RED_SANDSTONE, Blocks.RED_SANDSTONE, Blocks.TERRACOTTA, cerca("minecraft:orange_terracotta"), cerca("minecraft:red_terracotta")};
			for (int x = -rag; x <= rag; x++)
				for (int y = -1; y <= rag; y++)
					for (int z = -rag; z <= rag; z++)
						if (x * x + y * y * 1.6 + z * z <= rag * rag + 0.6 + r.nextFloat())
							l.setBlock(c.offset(x, y, z), pietre[r.nextInt(pietre.length)].defaultBlockState(), 2);
			return true;
		});
		feature("cactus_alti", (l, r, o) -> {
			BlockPos c = groundAt(l, o);
			if (!l.getBlockState(c.below()).is(BlockTags.SAND) || !l.isEmptyBlock(c)) return false;
			for (Direction d : Direction.Plane.HORIZONTAL) if (!l.isEmptyBlock(c.relative(d))) return false;
			int h = 3 + r.nextInt(3);
			for (int i = 0; i < h; i++) { if (!l.isEmptyBlock(c.above(i))) break; l.setBlock(c.above(i), Blocks.CACTUS.defaultBlockState(), 2); }
			return true;
		});
		// alberi caduti dei legni nuovi (poi tronchi_cavi ne svuota una parte, come per quelli vanilla)
		for (String legno : new String[] {"beech", "jacaranda", "olive"})
			feature("tronchi_caduti_" + legno, (l, r, o) -> troncoCaduto(l, r, o, registerBlock(legno + "_log")));
		feature("coralli_nuovi", Nature2::coralli);
		feature("foglie_verdi", Nature2::foglieVerdi);
		feature("campo_lavanda_pieno", Nature2::campoLavanda);
		feature("foglie_secche_betulle", (l, r, o) -> foglieSotto(l, r, o, Blocks.LEAF_LITTER, 6));
		ResourceKey<Biome> dappled = ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace("dappled_forest"));
		addTo("sottobosco_pioppo", GenerationStep.Decoration.TOP_LAYER_MODIFICATION, BiomeSelectors.includeByKey(dappled, Biomes.CHERRY_GROVE));
		// le foreste nuove della mod: funghi a mensola sui tronchi, funghi per terra e tappeti di funghi
		ResourceKey<Biome> faggeta = ResourceKey.create(Registries.BIOME, Names.id("beech_forest"));
		ResourceKey<Biome> jacarande = ResourceKey.create(Registries.BIOME, Names.id("jacaranda_grove"));
		addTo("funghi_tronchi", GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
			BiomeSelectors.includeByKey(faggeta, jacarande, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST, dappled,
				Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE, Biomes.PALE_GARDEN,
				Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA));
		// funghi nuovi per terra: piccoli a gruppetti, tappeti e, raramente, giganti
		var df = Biomes.DARK_FOREST; var bf = Biomes.BIRCH_FOREST; var ogb = Biomes.OLD_GROWTH_BIRCH_FOREST; var fo = Biomes.FOREST;
		var tai = Biomes.TAIGA; var ogp = Biomes.OLD_GROWTH_PINE_TAIGA; var ogs = Biomes.OLD_GROWTH_SPRUCE_TAIGA;
		java.util.Map<String, ResourceKey<Biome>[]> dove = new java.util.LinkedHashMap<>();
		dove.put("porcini", arr(df, ogp, ogs, fo, faggeta));
		dove.put("green_russula", arr(bf, ogb, Biomes.SWAMP, Biomes.MANGROVE_SWAMP, jacarande));   // non nella foresta normale
		dove.put("saffron_milk_cap", arr(tai, ogp, Biomes.SNOWY_TAIGA));
		dove.put("chanterelle", arr(bf, ogp, ogs, dappled, faggeta));
		for (var e : dove.entrySet()) {
			String t = e.getKey();
			feature("funghi_" + t, (l, r, o) -> piccoli(l, r, o, registerBlock(t)));
			feature("gigante_" + t, (l, r, o) -> gigante(l, r, o, t));
			addTo("funghi_" + t, GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(e.getValue()));
			// i giganti solo nell'isola dei funghi
			addTo("gigante_" + t, GenerationStep.Decoration.VEGETAL_DECORATION, t.equals("green_russula")
				? BiomeSelectors.includeByKey(Biomes.MUSHROOM_FIELDS, Biomes.SWAMP, Biomes.MANGROVE_SWAMP) // la colombina gigante anche nelle paludi
				: BiomeSelectors.includeByKey(Biomes.MUSHROOM_FIELDS));
		}
		java.util.Map<String, ResourceKey<Biome>[]> tappeti = new java.util.LinkedHashMap<>();
		ResourceKey<Biome> uliveto = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Names.id("olive_grove"));
		tappeti.put("red_mushroom_carpet", arr(df, tai, Biomes.SWAMP, uliveto, jacarande));
		tappeti.put("brown_mushroom_carpet", arr(df, tai, Biomes.SWAMP, uliveto, jacarande, faggeta));
		tappeti.put("porcini_carpet", arr(df, ogp, ogs, fo, faggeta));
		tappeti.put("chanterelle_carpet", arr(bf, ogp, ogs, dappled));
		tappeti.put("cremino_carpet", arr(fo, bf, faggeta));
		tappeti.put("prugnolo_carpet", arr(Biomes.MEADOW, Biomes.CHERRY_GROVE, Biomes.PLAINS));
		for (var e : tappeti.entrySet()) {
			String t = e.getKey();
			feature(t, (l, r, o) -> tappeto(l, r, o, registerBlock(t)));
			addTo(t, GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(e.getValue()));
		}
		net.minecraft.tags.TagKey<Biome> innevati = net.minecraft.tags.TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("c", "is_snowy"));
		net.minecraft.tags.TagKey<Biome> ghiacciati = net.minecraft.tags.TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("c", "is_icy"));
		addTo("sassi_sparsi", GenerationStep.Decoration.VEGETAL_DECORATION,
			BiomeSelectors.foundInOverworld().and(BiomeSelectors.tag(innevati).negate()).and(BiomeSelectors.tag(ghiacciati).negate()));
		addTo("terra_ferruginosa", GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
			BiomeSelectors.includeByKey(Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA));
		addTo("tronchi_cavi", GenerationStep.Decoration.TOP_LAYER_MODIFICATION, BiomeSelectors.foundInOverworld());
		addTo("palm_beach", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.BEACH, Laguna.CHIAVE));
		addTo("palme_acqua", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.DESERT));
		addTo("oasi", GenerationStep.Decoration.LAKES, BiomeSelectors.includeByKey(Biomes.DESERT));
		addTo("baobab_savanna", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA));
		// ulivi: per ora sparsi nelle pianure e un po' più fitti sull'altopiano della savana (niente bioma loro)
		// massi in tutti i biomi di terra (non in mare, fiumi, spiagge, deserti, badlands, funghi e uliveto, che ha i suoi)
		addTo("massi_comuni", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.foundInOverworld()
			.and(BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_OCEAN).negate()).and(BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_RIVER).negate())
			.and(BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_BEACH).negate()).and(BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_BADLANDS).negate())
			.and(BiomeSelectors.excludeByKey(Biomes.DESERT, Biomes.MUSHROOM_FIELDS, Biomes.STONY_SHORE, Biomes.FROZEN_PEAKS, Biomes.JAGGED_PEAKS, Biomes.ICE_SPIKES))
			.and(BiomeSelectors.excludeByKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, id("olive_grove")),
				net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, id("palo_verde_scrub")))));
		addTo("coralli_nuovi", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.WARM_OCEAN));
		// foglie secche in più nelle foreste vanilla che le hanno già (stessa macchia vanilla, una volta in più)
		addTo("foglie_secche_extra", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.DARK_FOREST));
		// faggeta: sentieri di terra brulla, una striscia storta e interrotta invece delle chiazze tonde
		feature("sentieri_faggeta", Nature2::sentiero);
		addTo("sentieri_faggeta", GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
			BiomeSelectors.includeByKey(ResourceKey.create(Registries.BIOME, id("beech_forest"))));
		addTo("foglie_secche_betulle", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST));
		addTo("foglie_verdi", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.FLOWER_FOREST,
			Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.WINDSWEPT_FOREST));
	}

	/** Sentiero: parte dal punto del chunk e cammina storto per 14-26 passi; dove passa l'erba diventa terra brulla,
	 *  con qualche buco e ogni tanto un pixel di lato, così sembra un sentiero battuto e non una chiazza. */
	static boolean sentiero(WorldGenLevel l, RandomSource r, BlockPos o) {
		double x = o.getX() + 0.5, z = o.getZ() + 0.5, a = r.nextDouble() * Math.PI * 2, curva = 0;
		boolean fatto = false;
		for (int k = 14 + r.nextInt(13); k > 0; k--) {
			// la curva cambia piano piano: il sentiero fa delle anse invece di andare dritto
			curva = curva * 0.7 + (r.nextDouble() - 0.5) * 0.6;
			a += curva;
			x += Math.cos(a); z += Math.sin(a);
			if (Math.abs(x - o.getX()) > 14 || Math.abs(z - o.getZ()) > 14) break;   // resto nei chunk vicini
			double px = -Math.sin(a), pz = Math.cos(a);   // di traverso al sentiero
			// largo 1-3 con i bordi frastagliati: il centro quasi sempre, i lati a caso, ogni tanto un pezzetto più fuori
			for (int w = -2; w <= 2; w++) {
				float p = w == 0 ? 0.8F : Math.abs(w) == 1 ? 0.4F : 0.08F;
				if (r.nextFloat() >= p) continue;
				double j = (r.nextDouble() - 0.5) * 0.6;
				if (calpesta(l, BlockPos.containing(x + px * (w + j), 0, z + pz * (w + j)), r)) fatto = true;
			}
		}
		return fatto;
	}

	private static boolean calpesta(WorldGenLevel l, BlockPos q, RandomSource r) {
		q = groundAt(l, q).below();
		if (!l.getBlockState(q).is(Blocks.GRASS_BLOCK)) return false;
		l.setBlock(q, (r.nextInt(6) == 0 ? Blocks.DIRT : Blocks.COARSE_DIRT).defaultBlockState(), 2);
		return true;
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
				if (!Tempo.ATTIVO) {
					if (struttura(l, o)) return false;
					return p.fai(l, r, o);
				}
				long t0 = System.nanoTime();
				try {
					if (struttura(l, o)) return false;
					return p.fai(l, r, o);
				} finally {
					Tempo.aggiungi(n, System.nanoTime() - t0);
				}
			}
		};
		codec[0] = MapCodec.unit(f);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, id(n), codec[0]);
	}

	/** C'è una struttura di superficie (villaggio, avamposto, rovine...) in questo chunk? Allora le decorazioni lo lasciano stare. */
	static boolean struttura(WorldGenLevel l, BlockPos o) {
		var reg = l.registryAccess().lookupOrThrow(Registries.STRUCTURE);
		for (var e : l.getChunk(o).getAllReferences().entrySet()) {
			if (e.getValue().isEmpty() || e.getKey().step() != GenerationStep.Decoration.SURFACE_STRUCTURES) continue;
			var k = reg.getKey(e.getKey());
			// i laghi della mod sono strutture anche loro, ma le rive e le piante ci devono andare
			if (k != null && k.getNamespace().equals("riccos") && k.getPath().matches(".*(lake|pond|oasis).*")) continue;
			return true;
		}
		return false;
	}

	private static void addTo(String n, GenerationStep.Decoration step, java.util.function.Predicate<net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext> sel) {
		BiomeModifications.addFeature(sel, step, ResourceKey.create(Registries.PLACED_FEATURE, id(n)));
	}

	// ---------------- feature ----------------

	private static BlockPos groundAt(WorldGenLevel l, BlockPos o) {
		return l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o);
	}

	/** Il blocco di terreno vero sotto la colonna: salta tappeti di muschio, foglie per terra, erba e simili. */
	private static BlockPos realGround(WorldGenLevel l, BlockPos o) {
		BlockPos p = groundAt(l, o).below();
		for (int k = 0; k < 4; k++) {
			BlockState s = l.getBlockState(p);
			if (s.isAir() || s.canBeReplaced() || s.is(Blocks.PALE_MOSS_CARPET) || s.is(Blocks.MOSS_CARPET) || s.is(Blocks.LEAF_LITTER)
				|| s.getBlock() instanceof net.minecraft.world.level.block.VegetationBlock || !s.isSolid()) p = p.below();
			else break;
		}
		return p;
	}

	private static boolean isGrassy(BlockState s) {
		return s.is(BlockTags.SUBSTRATE_OVERWORLD) || s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.PODZOL);
	}

	static final String[] COLORI_PIOPPO = {"red", "orange", "yellow"};

	static final ResourceKey<Biome> DAPPLED = ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace("dappled_forest"));

	/** La colonna è davvero bosco di pioppi o ciliegeto (non basta il bioma dell'angolo del chunk). */
	private static boolean rightTool(WorldGenLevel l, BlockPos p) {
		var b = l.getBiome(p);
		return b.is(DAPPLED) || b.is(Biomes.CHERRY_GROVE);
	}

	private static String coloreFoglie(WorldGenLevel l, BlockPos p) {
		for (int h = 2; h < 26; h++) {
			String k = Names.percorso(BuiltInRegistries.BLOCK.getKey(l.getBlockState(p.above(h)).getBlock()));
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
		BlockState s = registerBlock("foglie_secche_" + foglieDi(colore)).defaultBlockState();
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
		for (int dx = 0; dx < 16; dx++)
			for (int dz = 0; dz < 16; dz++) {
				BlockPos p = groundAt(l, new BlockPos(x0 + dx, 0, z0 + dz));
				if (!rightTool(l, p)) continue;
				BlockState qui = l.getBlockState(p);
				if (!isGrassy(l.getBlockState(p.below()))) continue;
				// si guarda il bioma colonna per colonna: ai bordi tra pioppi e ciliegi i colori dei pioppi non devono finire tra i ciliegi
				boolean ciliegi = l.getBiome(p).is(Biomes.CHERRY_GROVE);
				String c = coloreFoglie(l, p);
				if (ciliegi && !"pink".equals(c)) continue;
				if (c == null) c = COLORI_PIOPPO[(int) (chiazza(p.getX() + 17, p.getZ() + 17, seme * 31) * 2.999F)];
				if (qui.is(Blocks.LEAF_LITTER)) {
					l.setBlock(p, lettiera(c, r, qui), 2);
					fatto = true;
				} else if (!ciliegi && qui.isAir() && r.nextInt(70) == 0) {
					// cespuglio sparso del colore degli alberi sopra
					Block cesp = c.equals("red") ? vanilla("red_shrub") : c.equals("pink") ? null : registerBlock(c + "_shrub");
					if (cesp != null && cesp != Blocks.AIR) { l.setBlock(p, cesp.defaultBlockState(), 2); fatto = true; }
				} else if (qui.isAir() && r.nextFloat() < 0.15F + 0.6F * chiazza(p.getX(), p.getZ(), seme)) {
					l.setBlock(p, lettiera(c, r, null), 2);
					fatto = true;
				}
			}
		// chiazze di terra brulla (1-2 per chunk)
		for (int k = 1 + r.nextInt(2); k > 0; k--) {
			BlockPos centro = groundAt(l, new BlockPos(x0 + r.nextInt(16), 0, z0 + r.nextInt(16)));
			if (!l.getBiome(centro).is(DAPPLED)) continue;   // terra brulla solo tra i pioppi
			double rx = 1.5 + r.nextDouble() * 2, rz = 1.5 + r.nextDouble() * 2;
			for (int dx = -4; dx <= 4; dx++)
				for (int dz = -4; dz <= 4; dz++) {
					if (dx * dx / (rx * rx) + dz * dz / (rz * rz) > 1 + r.nextFloat() * 0.3) continue;
					BlockPos q = groundAt(l, centro.offset(dx, 0, dz)).below();
					if (l.getBlockState(q).is(Blocks.GRASS_BLOCK)) l.setBlock(q, (r.nextInt(5) == 0 ? Blocks.DIRT : Blocks.COARSE_DIRT).defaultBlockState(), 2);
				}
		}
		// grande macchia di muschio colorato, circa in un chunk su due
		if (r.nextInt(6) == 0) {
			BlockPos centro = groundAt(l, new BlockPos(x0 + 4 + r.nextInt(8), 0, z0 + 4 + r.nextInt(8)));
			if (!l.getBiome(centro).is(DAPPLED)) return fatto;   // muschio colorato solo tra i pioppi
			String c = coloreFoglie(l, centro);
			if (c == null || c.equals("pink")) c = COLORI_PIOPPO[r.nextInt(3)];
			Block muschio = registerBlock(c + "_moss_block"), tappeto = registerBlock(c + "_moss_carpet");
			Block cesp = c.equals("red") ? vanilla("red_shrub") : registerBlock(c + "_shrub");
			double rx = 4 + r.nextInt(4), rz = 4 + r.nextInt(4);
			for (int dx = -8; dx <= 8; dx++)
				for (int dz = -8; dz <= 8; dz++) {
					double d = (dx * dx) / (rx * rx) + (dz * dz) / (rz * rz);
					if (d > 1 + r.nextFloat() * 0.35) continue; // bordo frastagliato
					BlockPos p = groundAt(l, centro.offset(dx, 0, dz));
					if (!l.getBiome(p).is(DAPPLED)) continue;
					BlockState sotto = l.getBlockState(p.below());
					if (!isGrassy(sotto) && !sotto.is(Blocks.MOSS_BLOCK)) continue;
					BlockState qui = l.getBlockState(p);
					if (!qui.isAir() && !qui.is(BlockTags.REPLACEABLE) && !qui.is(Blocks.LEAF_LITTER) && !Names.percorso(BuiltInRegistries.BLOCK.getKey(qui.getBlock())).startsWith("foglie_secche")) continue;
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

	/** Burrows sottoterra: il tetto della tana diventa il terreno, da fuori si vede solo il buco d'entrata. */
	static boolean suoloTana(BlockState ss) {
		return ss.is(Blocks.GRASS_BLOCK) || ss.is(Blocks.PODZOL) || ss.is(Blocks.MOSS_BLOCK) || ss.is(Blocks.PALE_MOSS_BLOCK) || ss.is(Blocks.SAND);
	}

	/** Usata dalla struttura riccos:tana_*: piazza la tana nella colonna x,z già scelta. */
	static boolean tanaQui(WorldGenLevel l, RandomSource r, int x, int z, String nome, net.minecraft.world.level.block.Rotation rot) {
		BlockPos suolo = realGround(l, new BlockPos(x, 0, z));
		if (!suoloTana(l.getBlockState(suolo))) return false;
		return piazzaTana(l, r, suolo, nome, rot);
	}

	private static boolean piazzaTana(WorldGenLevel l, RandomSource r, BlockPos suolo, String nome, net.minecraft.world.level.block.Rotation rot) {
		var tpl = l.getLevel().getServer().getStructureTemplateManager().get(id("tane/" + nome));
		if (tpl.isEmpty()) return false;
		var imp = new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings().setRotation(rot).setIgnoreEntities(true);
		// terreno abbastanza piatto: controllo i quattro angoli (girati come la tana)
		BlockPos base = suolo.below(2);
		var dim = tpl.get().getSize();
		for (BlockPos c : new BlockPos[]{new BlockPos(0, 0, 0), new BlockPos(dim.getX() - 1, 0, 0), new BlockPos(0, 0, dim.getZ() - 1), new BlockPos(dim.getX() - 1, 0, dim.getZ() - 1)}) {
			BlockPos q = base.offset(net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.transform(c, net.minecraft.world.level.block.Mirror.NONE, rot, BlockPos.ZERO));
			int h = realGround(l, q).getY();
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

	static final ResourceKey<Biome> CAMPI_LAVANDA = ResourceKey.create(Registries.BIOME, Names.id("lavender_fields"));

	/** Punti intorno alla colonna per capire quanto si è vicini al bordo del bioma. */
	private static final int[][] BORDO = {{0, 0}, {4, 0}, {-4, 0}, {0, 4}, {0, -4}, {7, 7}, {-7, 7}, {7, -7}, {-7, -7}, {10, 0}, {-10, 0}, {0, 10}, {0, -10}};

	/** Campi di lavanda: quasi ogni blocco d'erba ha la sua lavanda (circa il 90%), un terzo è lavanda alta. */
	private static boolean campoLavanda(WorldGenLevel l, RandomSource r, BlockPos o) {
		int x0 = o.getX() & ~15, z0 = o.getZ() & ~15;
		Block bassa = registerBlock("lavanda"), alta = registerBlock("lavanda_alta");
		boolean fatto = false;
		for (int dx = 0; dx < 16; dx++)
			for (int dz = 0; dz < 16; dz++) {
				BlockPos p = groundAt(l, new BlockPos(x0 + dx, 0, z0 + dz));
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

	/** Tanta erba bassa, felci, cespugli, qualche ciuffo d'erba alta e (in faggeta) tappeti di foglie secche, sotto e tra gli alberi. */
	private static boolean sottoboscoFitto(WorldGenLevel l, RandomSource r, BlockPos o, boolean foglie) {
		boolean fatto = false;
		for (int i = 0; i < 48; i++) {
			BlockPos p = o.offset(r.nextInt(15) - 7, r.nextInt(5) - 2, r.nextInt(15) - 7);
			if (!l.isEmptyBlock(p) || !l.getBlockState(p.below()).is(Blocks.GRASS_BLOCK) && !l.getBlockState(p.below()).is(Blocks.PODZOL)) continue;
			int t = r.nextInt(100);
			if (foglie && t < 22) l.setBlock(p, Blocks.LEAF_LITTER.defaultBlockState()
				.setValue(BlockStateProperties.SEGMENT_AMOUNT, 1 + r.nextInt(4))
				.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r)), 2);
			else if (t < 60) l.setBlock(p, Blocks.SHORT_GRASS.defaultBlockState(), 2);
			else if (t < 75) l.setBlock(p, Blocks.FERN.defaultBlockState(), 2);
			else if (t < 87) l.setBlock(p, Blocks.BUSH.defaultBlockState(), 2);
			else if (l.isEmptyBlock(p.above())) net.minecraft.world.level.block.DoublePlantBlock.placeAt(l,
				(r.nextBoolean() ? Blocks.TALL_GRASS : Blocks.LARGE_FERN).defaultBlockState(), p, 2);
			fatto = true;
		}
		return fatto;
	}

	/** Albero caduto: un tronco sdraiato di 4-6 blocchi appoggiato a terra, con un po' di muschio o funghi sopra. */
	static boolean troncoCaduto(WorldGenLevel l, RandomSource r, BlockPos o, Block log) {
		BlockPos base = groundAt(l, o);
		Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
		int lun = 4 + r.nextInt(3);
		java.util.List<BlockPos> posti = new java.util.ArrayList<>();
		for (int i = 0; i < lun; i++) {
			BlockPos q = base.relative(d, i);
			BlockState qui = l.getBlockState(q), sotto = l.getBlockState(q.below());
			if (!(qui.isAir() || qui.canBeReplaced()) || !sotto.isFaceSturdy(l, q.below(), Direction.UP) || sotto.is(BlockTags.LOGS) || sotto.is(BlockTags.LEAVES)) return false;
			posti.add(q);
		}
		for (BlockPos q : posti) {
			if (l.getBlockState(q.above()).getBlock() instanceof net.minecraft.world.level.block.DoublePlantBlock) l.setBlock(q.above(), Blocks.AIR.defaultBlockState(), 2);
			l.setBlock(q, log.defaultBlockState().setValue(BlockStateProperties.AXIS, d.getAxis()), 2);
			if (l.isEmptyBlock(q.above()) && r.nextInt(3) == 0)
				l.setBlock(q.above(), (r.nextInt(3) == 0 ? Blocks.BROWN_MUSHROOM : Blocks.MOSS_CARPET).defaultBlockState(), 2);
		}
		return true;
	}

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
					// palme e baobab hanno tronchi storti e rami orizzontali appoggiati a terra: non sono tronchi caduti
					if (s.getBlock() == registerBlock("palm_log") || s.getBlock() == registerBlock("baobab_log")) break;
					Block cavo = BuiltInRegistries.BLOCK.getValue(id("hollow_" + Names.percorso(BuiltInRegistries.BLOCK.getKey(s.getBlock()))));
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
					// i tronchi sdraiati attaccati a un tronco in piedi sono radici o rami dell'albero (faggi, alberi nuovi): restano normali
					boolean attaccato = false;
					for (BlockPos q : tronco) for (Direction d : Direction.values()) {
						BlockState v = l.getBlockState(q.relative(d));
						if (v.is(s.getBlock()) && v.getValue(BlockStateProperties.AXIS) == Direction.Axis.Y) attaccato = true;
					}
					if (attaccato) break;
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
	/** C'è un corallo vanilla qui vicino? (le barriere coralline vere, non tutto l'oceano caldo) */
	private static boolean scogliera(WorldGenLevel l, BlockPos p) {
		for (int dx = -8; dx <= 8; dx += 2)
			for (int dz = -8; dz <= 8; dz += 2)
				for (int dy = -3; dy <= 3; dy++) {
					BlockState s = l.getBlockState(p.offset(dx, dy, dz));
					if ((s.is(BlockTags.CORAL_BLOCKS) || s.is(BlockTags.CORAL_PLANTS)) && BuiltInRegistries.BLOCK.getKey(s.getBlock()).getNamespace().equals("minecraft")) return true;
				}
		return false;
	}

	private static boolean coralli(WorldGenLevel l, RandomSource r, BlockPos o) {
		boolean fatto = false;
		for (int i = 0; i < 3; i++) {
			String c = CORALLI[r.nextInt(CORALLI.length)][0];
			Block registerBlock = registerBlock(c + "_coral_block"), pianta = registerBlock(c + "_coral"), ventaglio = registerBlock(c + "_coral_fan"), muro = registerBlock(c + "_coral_wall_fan");
			BlockPos fondo = l.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR_WG, o.offset(r.nextInt(16) - 8, 0, r.nextInt(16) - 8));
			if (!l.getBlockState(fondo).is(Blocks.WATER) || !l.getBlockState(fondo.above(3)).is(Blocks.WATER)) continue;
			if (!scogliera(l, fondo)) continue; // solo dove c'è già una barriera corallina vanilla
			java.util.List<BlockPos> blocchi = new java.util.ArrayList<>();
			int alto = 1 + r.nextInt(3);
			for (int y = 0; y < alto; y++) blocchi.add(fondo.above(y));
			for (int b = r.nextInt(4); b > 0; b--) {
				BlockPos q = fondo.above(r.nextInt(alto)).relative(Direction.Plane.HORIZONTAL.getRandomDirection(r));
				if (l.getBlockState(q).is(Blocks.WATER) && l.getBlockState(q.below()).isSolid() || blocchi.contains(q.below())) blocchi.add(q);
			}
			for (BlockPos q : blocchi) if (l.getBlockState(q).is(Blocks.WATER)) l.setBlock(q, registerBlock.defaultBlockState(), 2);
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

	/** Mushrooms a mensola sui fianchi dei tronchi: chiari sulle betulle, scuri sulle querce scure. */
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
			BlockPos p = groundAt(l, o.offset(r.nextInt(9) - 4, 0, r.nextInt(9) - 4));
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
			BlockPos p = groundAt(l, o.offset(r.nextInt(7) - 3, 0, r.nextInt(7) - 3));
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
		BlockPos p = groundAt(l, o);
		BlockState sotto = l.getBlockState(p.below());
		if (!suoloFunghi(sotto)) return false;
		return Mushrooms.gigante(l, p, tipo, r);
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
				Block fungo = s.is(Blocks.BIRCH_LOG) ? registerBlock("fungo_mensola_betulla") : (s.is(Blocks.DARK_OAK_LOG) || s.is(vanilla("poplar_log"))) ? registerBlock("fungo_mensola")
					: s.is(Blocks.OAK_LOG) ? registerBlock("banded_shelf_fungus") : s.is(Blocks.JUNGLE_LOG) ? registerBlock("golden_shelf_fungus") : s.is(Blocks.PALE_OAK_LOG) ? registerBlock("pale_shelf_mushroom")
					// faggi (le mensole scure tipiche delle faggete) e abeti delle taighe (quelle a bande)
					: s.is(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(Names.id("beech_log"))) ? registerBlock("fungo_mensola")
					: s.is(Blocks.SPRUCE_LOG) ? registerBlock("banded_shelf_fungus") : null;
				if (fungo == null || s.getValue(BlockStateProperties.AXIS) != Direction.Axis.Y) continue;
				// sulle querce e nella giungla gli alberi sono tantissimi: lì solo un tronco ogni tanto
				if ((s.is(Blocks.OAK_LOG) || s.is(Blocks.JUNGLE_LOG) || s.is(Blocks.SPRUCE_LOG)) && r.nextInt(4) != 0) continue;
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
					l.setBlock(q, fungo.defaultBlockState().setValue(ShelfFungus.FACING, d).setValue(ShelfFungus.MENSOLE, 1 + r.nextInt(3)), 2);
					fatto = true;
				}
			}
		return fatto;
	}

	/** Chiazze di terra ferruginosa nella taiga secolare (una ogni 3 chunk circa, bordi irregolari). */
	private static boolean ferruginosa(WorldGenLevel l, RandomSource r, BlockPos o) {
		// poche chiazze ma grandi: strisce lunghe e storte, come le vene di calcite nelle montagne
		if (r.nextInt(9) != 0) return false;
		Block terra = registerBlock("ferruginous_dirt");
		BlockPos c = new BlockPos((o.getX() & ~15) + 4 + r.nextInt(8), 0, (o.getZ() & ~15) + 4 + r.nextInt(8));
		double ang = r.nextDouble() * Math.PI, cos = Math.cos(ang), sin = Math.sin(ang);
		double lung = 7 + r.nextDouble() * 5, larg = 1.8 + r.nextDouble() * 1.6, curvePath = (r.nextDouble() - 0.5) * 0.25;
		boolean fatto = false;
		for (int dx = -13; dx <= 13; dx++)
			for (int dz = -13; dz <= 13; dz++) {
				double u = dx * cos + dz * sin, v = -dx * sin + dz * cos;
				v -= curvePath * u * u / 2; // la striscia si piega un po'
				double w = larg * (1 - 0.5 * (u / lung) * (u / lung)); // più sottile alle punte
				if (Math.abs(u) > lung || Math.abs(v) > w + r.nextFloat() * 0.6) continue;
				BlockPos q = groundAt(l, c.offset(dx, 0, dz)).below();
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
		return foglieSotto(l, r, o, registerBlock("foglie_secche_verdi"), 8);
	}

	/** Foglie per terra sotto gli alberi, intorno al punto. */
	private static boolean foglieSotto(WorldGenLevel l, RandomSource r, BlockPos o, Block foglie, int tentativi) {
		boolean fatto = false;
		for (int i = 0; i < tentativi; i++) {
			BlockPos p = groundAt(l, o.offset(r.nextInt(12) - 6, 0, r.nextInt(12) - 6));
			if (!isGrassy(l.getBlockState(p.below())) || !(l.getBlockState(p).isAir() || l.getBlockState(p).is(Blocks.SHORT_GRASS))) continue;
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
			BlockPos p = groundAt(l, o.offset(r.nextInt(8) - 4, 0, r.nextInt(8) - 4));
			BlockState sotto = l.getBlockState(p.below());
			String tipo;
			if (sotto.is(Blocks.SAND)) tipo = "sandstone";
			else if (sotto.is(Blocks.RED_SAND) || sotto.is(BlockTags.TERRACOTTA)) tipo = "red_sandstone";
			else if (isGrassy(sotto) || sotto.is(Blocks.STONE) || sotto.is(Blocks.GRAVEL) || sotto.is(Blocks.MUD)) tipo = r.nextBoolean() ? "stone" : "cobblestone";
			else continue;
			if (sotto.is(Blocks.SNOW_BLOCK) || sotto.is(Blocks.POWDER_SNOW)) continue;
			if (!l.getBlockState(p).isAir() && !l.getBlockState(p).is(Blocks.SHORT_GRASS)) continue;
			l.setBlock(p, registerBlock(tipo + "_pebbles").defaultBlockState().setValue(Sassi.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r))
				.setValue(Sassi.SASSI, 1 + r.nextInt(4)).setValue(Sassi.VARIANTE, r.nextInt(5)), 2);
			fatto = true;
		}
		return fatto;
	}


	// ---------------- massi dell'uliveto: forme diverse dai massi tondi della taiga ----------------

	/** Le pietre dei massi: solo pietrisco, pietra e andesite. */
	private static BlockState pietra(RandomSource r) {
		int k = r.nextInt(3);
		return (k == 0 ? Blocks.COBBLESTONE : k == 1 ? Blocks.STONE : Blocks.ANDESITE).defaultBlockState();
	}

	/** Sopra i massi, ogni tanto, un tappeto di muschio. */
	private static void muschio(WorldGenLevel l, java.util.Set<BlockPos> messi, RandomSource r, float prob) {
		for (BlockPos p : messi)
			if (!messi.contains(p.above()) && l.getBlockState(p).isCollisionShapeFullBlock(l, p) && l.getBlockState(p.above()).isAir() && r.nextFloat() < prob)
				l.setBlock(p.above(), Blocks.MOSS_CARPET.defaultBlockState(), 2);
	}

	private static BlockState stairStep(RandomSource r, boolean lastra) {
		int k = r.nextInt(3);
		Block b = lastra ? (k == 0 ? Blocks.COBBLESTONE_SLAB : k == 1 ? Blocks.STONE_SLAB : Blocks.ANDESITE_SLAB)
			: (k == 0 ? Blocks.COBBLESTONE_STAIRS : k == 1 ? Blocks.STONE_STAIRS : Blocks.ANDESITE_STAIRS);
		BlockState s = b.defaultBlockState();
		if (!lastra) s = s.setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r));
		return s;
	}

	/**
	 * Dopo un masso: sotto la pietra niente erba (diventa terra, come succede nel gioco quando ci metti sopra un blocco)
	 * e la diorite o il granito del terreno che toccano il masso diventano pietra, così il masso resta solo pietra, ciottoli e andesite.
	 */
	static void sistemaSotto(WorldGenLevel l, java.util.Collection<BlockPos> messi) {
		for (BlockPos p : messi) {
			BlockState sotto = l.getBlockState(p.below());
			if (!messi.contains(p.below()) && (sotto.is(Blocks.GRASS_BLOCK) || sotto.is(Blocks.PODZOL) || sotto.is(Blocks.MYCELIUM)))
				l.setBlock(p.below(), Blocks.DIRT.defaultBlockState(), 2);
			for (Direction d : Direction.values()) {
				BlockState v = l.getBlockState(p.relative(d));
				if (v.is(Blocks.DIORITE) || v.is(Blocks.GRANITE)) l.setBlock(p.relative(d), Blocks.STONE.defaultBlockState(), 2);
			}
		}
	}

	/** Mette un blocco solo dove c'è aria, erba o piante (non rompe alberi né altro). */
	private static void placeIfFree(WorldGenLevel l, BlockPos p, BlockState s) {
		BlockState c = l.getBlockState(p);
		if (c.isAir() || c.canBeReplaced() || c.getBlock() instanceof net.minecraft.world.level.block.VegetationBlock || isGrassy(c) || c.is(Blocks.COARSE_DIRT) || c.is(Blocks.STONE) || c.is(Blocks.DIORITE) || c.is(Blocks.GRANITE))
			l.setBlock(p, s, 2);
	}

	/**
	 * I massi non devono fare mucchi: il mondo è diviso in quadrati di n x n chunk e in ognuno solo un chunk (scelto a caso
	 * ma sempre lo stesso) può avere il masso. Così sono sparsi in modo regolare, senza tre o quattro vicini.
	 */
	static boolean unaOgni(BlockPos o, int n, long sale) {
		int cx = o.getX() >> 4, cz = o.getZ() >> 4;
		int qx = Math.floorDiv(cx, n), qz = Math.floorDiv(cz, n);
		long h = (qx * 0x9E3779B97F4A7C15L) ^ (qz * 0xC2B2AE3D27D4EB4FL) ^ sale;
		h ^= h >>> 31;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 29;
		int scelto = (int) Math.floorMod(h, (long) n * n);
		return Math.floorMod(cx, n) + Math.floorMod(cz, n) * n == scelto;
	}

	static boolean massi(WorldGenLevel l, RandomSource r, BlockPos o) {
		if (!unaOgni(o, 2, 31)) return false;
		BlockPos base = realGround(l, o);
		BlockState sotto = l.getBlockState(base);
		if (!(isGrassy(sotto) || sotto.is(Blocks.COARSE_DIRT) || sotto.is(Blocks.STONE) || sotto.is(Blocks.GRAVEL))) return false;
		if (!l.getBlockState(base.above()).isAir() && !l.getBlockState(base.above()).canBeReplaced()) return false;
		java.util.Set<BlockPos> messi = new java.util.HashSet<>();
		java.util.function.BiConsumer<BlockPos, BlockState> mt = (p, st) -> { placeIfFree(l, p, st); if (l.getBlockState(p) == st) messi.add(p); };
		int forma = r.nextInt(4);
		switch (forma) {
			case 0 -> { // lastra piatta allungata, mezza interrata
				Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
				int lun = 3 + r.nextInt(3), lar = 2 + r.nextInt(2);
				for (int i = 0; i < lun; i++) for (int j = 0; j < lar; j++) {
					BlockPos q = base.relative(d, i).relative(d.getClockWise(), j);
					boolean bordo = i == 0 || i == lun - 1 || j == lar - 1;
					mt.accept(q, pietra(r));
					if (!bordo || r.nextInt(3) == 0) mt.accept(q.above(), bordo ? stairStep(r, true) : pietra(r));
					else if (r.nextBoolean()) mt.accept(q.above(), stairStep(r, true));
				}
			}
			case 1 -> { // pietra in piedi, un po' storta
				int h = 2 + r.nextInt(2);   // al massimo 3 blocchi fuori terra
				Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
				BlockPos q = base;
				mt.accept(q, pietra(r));
				for (int y = 1; y <= h; y++) {
					q = q.above();
					if (y == h - 1 && r.nextBoolean()) q = q.relative(d);
					mt.accept(q, y == h ? stairStep(r, false) : pietra(r));
					if (y == 1 && r.nextBoolean()) mt.accept(q.relative(d.getOpposite()), pietra(r));
				}
				if (r.nextBoolean()) mt.accept(base.relative(d.getClockWise()).above(), stairStep(r, true));
			}
			case 2 -> { // mucchio di pietre piccole
				int n = 4 + r.nextInt(4);
				for (int i = 0; i < n; i++) {
					BlockPos q = realGround(l, base.offset(r.nextInt(5) - 2, 0, r.nextInt(5) - 2)).above();
					int k = r.nextInt(3);
					mt.accept(q, k == 0 ? pietra(r) : stairStep(r, k == 1));
				}
			}
			default -> { // masso schiacciato e irregolare, affondato (qualche volta col muschio sopra)
				double rx = 1.5 + r.nextDouble() * 1.5, rz = 1.2 + r.nextDouble() * 1.2, ry = 1.0 + r.nextDouble() * 0.8;
				for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = -1; y <= 2; y++) {
					double d = (x * x) / (rx * rx) + (z * z) / (rz * rz) + (y * y) / (ry * ry);
					if (d <= 1.0 - r.nextDouble() * 0.25) mt.accept(base.offset(x, y, z), pietra(r));
				}
			}
		}
		muschio(l, messi, r, 0.25F);
		sistemaSotto(l, messi);
		return true;
	}

	// ---------------- massi di tutti i biomi: formazioni diverse da quelle dell'uliveto ----------------

	private static boolean massiComuni(WorldGenLevel l, RandomSource r, BlockPos o) {
		if (!unaOgni(o, 2, 37)) return false;
		BlockPos base = realGround(l, o);
		BlockState sotto = l.getBlockState(base);
		if (!(isGrassy(sotto) || sotto.is(Blocks.COARSE_DIRT) || sotto.is(Blocks.STONE) || sotto.is(Blocks.GRAVEL) || sotto.is(Blocks.PODZOL))) return false;
		if (!l.getBlockState(base.above()).isAir() && !l.getBlockState(base.above()).canBeReplaced()) return false;
		java.util.Set<BlockPos> messi = new java.util.HashSet<>();
		java.util.function.BiConsumer<BlockPos, BlockState> m = (p, st) -> { placeIfFree(l, p, st); if (l.getBlockState(p) == st) messi.add(p); };
		Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
		switch (r.nextInt(4)) {
			case 0 -> { // dente: una punta alta e storta, coi fianchi a gradoni
				int h = 2;   // al massimo 3 blocchi fuori terra, col gradino in cima
				for (int y = 0; y <= h; y++) {
					int raggio = y < 2 ? 1 : 0;
					BlockPos c = base.above(y).relative(d, y / 2);
					for (int x = -raggio; x <= raggio; x++) for (int z = -raggio; z <= raggio; z++)
						if (Math.abs(x) + Math.abs(z) <= raggio && (raggio == 0 || r.nextInt(4) > 0)) m.accept(c.offset(x, 0, z), pietra(r));
					if (y == h) m.accept(c.above(), stairStep(r, false));
				}
			}
			case 1 -> { // masso spaccato: due metà tonde e spesse, con una fessura stretta in mezzo (non due pareti)
				Direction lato = d.getClockWise();
				for (int k = -1; k <= 1; k += 2) {
					for (int i = -1; i <= 1; i++)
						for (int j = 1; j <= 2; j++) {   // ogni metà è spessa 2
							BlockPos q = base.relative(lato, k * j).relative(d, i);
							int h = (i == 0 && j == 1) ? 2 : (i == 0 || j == 1) ? 1 : 0;   // più alta vicino alla fessura e al centro
							if (h == 0 && r.nextInt(3) == 0) continue;
							m.accept(q, pietra(r));
							for (int y = 1; y <= h; y++) m.accept(q.above(y), pietra(r));
							if (h < 2 && r.nextInt(3) == 0) m.accept(q.above(h + 1), stairStep(r, true));
						}
				}
			}
			case 2 -> { // lastroni crollati: un mucchio largo 2-3 che scende a gradini da una parte
				int lun = 3 + r.nextInt(2);
				Direction lato = d.getClockWise();
				for (int i = 0; i < lun; i++) {
					int h = Math.max(0, 2 - i * 2 / lun);   // alto all'inizio, basso in fondo
					for (int j = -1; j <= 1; j++) {
						if (j != 0 && r.nextInt(4) == 0) continue;
						BlockPos q = base.relative(d, i).relative(lato, j);
						int hh = j == 0 ? h : Math.max(0, h - 1);
						m.accept(q, pietra(r));
						for (int y = 1; y <= hh; y++) m.accept(q.above(y), pietra(r));
						if (r.nextInt(2) == 0) m.accept(q.above(hh + 1), stairStep(r, j != 0 || i == lun - 1));
					}
				}
			}
			default -> { // cumulo tondo e basso, coi bordi a gradini
				for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
					int dd = x * x + z * z;
					if (dd > 5) continue;
					BlockPos q = realGround(l, base.offset(x, 0, z));
					if (dd <= 2) { m.accept(q.above(), pietra(r)); if (dd == 0) m.accept(q.above(2), pietra(r)); }
					else if (r.nextInt(3) > 0) m.accept(q.above(), stairStep(r, r.nextBoolean()));
				}
			}
		}
		muschio(l, messi, r, 0.35F);
		sistemaSotto(l, messi);
		return true;
	}
}

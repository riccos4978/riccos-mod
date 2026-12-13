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
	static final String[] FOGLIE = {"rosse", "gialle", "arancioni", "rosa"};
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
		private static final VoxelShape FORMA = Block.box(1, 0, 1, 15, 3, 15);

		public Sassi(Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SASSI, 1));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, SASSI);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			BlockState s = c.getLevel().getBlockState(c.getClickedPos());
			if (s.is(this)) return s.setValue(SASSI, Math.min(4, s.getValue(SASSI) + 1));
			return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
		}

		@Override
		protected boolean canBeReplaced(BlockState s, BlockPlaceContext c) {
			if (!c.isSecondaryUseActive() && c.getItemInHand().is(asItem()) && s.getValue(SASSI) < 4) return true;
			return super.canBeReplaced(s, c);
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
		Block mortoPianta = vanilla("dead_" + morto + "_coral"), mortoVentaglio = vanilla("dead_" + morto + "_coral_fan"),
			mortoMuro = vanilla("dead_" + morto + "_coral_wall_fan"), mortoBlocco = vanilla("dead_" + morto + "_coral_block");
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
		feature("pozza", Natura2::pozza);
		feature("sassi_sparsi", Natura2::sassi);
		feature("tana", Natura2::tana);
		feature("muschio_pietre", Natura2::muschioPietre);
		feature("abete_innevato", Natura2::abeti);
		ResourceKey<Biome> dappled = ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace("dappled_forest"));
		aggiungi("sottobosco_pioppo", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(dappled, Biomes.CHERRY_GROVE));
		aggiungi("funghi_tronchi", GenerationStep.Decoration.VEGETAL_DECORATION,
			BiomeSelectors.includeByKey(Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST, Biomes.PALE_GARDEN));
		aggiungi("pozza", GenerationStep.Decoration.LAKES, BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW));
		aggiungi("sassi_sparsi", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW,
			Biomes.DESERT, Biomes.BEACH, Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS));
		aggiungi("tana", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST,
			Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.PLAINS, Biomes.MEADOW, Biomes.WINDSWEPT_FOREST, dappled));
		aggiungi("muschio_pietre", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.foundInOverworld()
			.and(BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_MOUNTAIN).negate()).and(BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_OCEAN).negate()));
		aggiungi("abete_innevato", GenerationStep.Decoration.TOP_LAYER_MODIFICATION, BiomeSelectors.foundInOverworld());
	}

	interface Piazza {
		boolean fai(WorldGenLevel l, RandomSource r, BlockPos o);
	}

	@SuppressWarnings("unchecked")
	private static void feature(String n, Piazza p) {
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

	private static boolean erboso(BlockState s) {
		return s.is(BlockTags.DIRT) || s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.PODZOL);
	}

	/** Sotto i pioppi: foglie secche, muschio e cespugli dello stesso colore delle foglie sopra. Sotto i ciliegi: foglie rosa. */
	private static boolean sottobosco(WorldGenLevel l, RandomSource r, BlockPos o) {
		boolean fatto = false;
		for (int i = 0; i < 24; i++) {
			BlockPos p = terreno(l, o.offset(r.nextInt(16) - 8, 0, r.nextInt(16) - 8));
			if (!l.getBlockState(p).isAir() || !erboso(l.getBlockState(p.below()))) continue;
			String colore = null;
			for (int h = 2; h < 24 && colore == null; h++) {
				String k = BuiltInRegistries.BLOCK.getKey(l.getBlockState(p.above(h)).getBlock()).getPath();
				if (k.equals("red_poplar_leaves")) colore = "red";
				else if (k.equals("orange_poplar_leaves")) colore = "orange";
				else if (k.equals("yellow_poplar_leaves")) colore = "yellow";
				else if (k.equals("cherry_leaves")) colore = "pink";
			}
			if (colore == null) continue;
			String foglie = switch (colore) {
				case "red" -> "rosse";
				case "orange" -> "arancioni";
				case "yellow" -> "gialle";
				default -> "rosa";
			};
			int scelta = colore.equals("pink") ? 0 : r.nextInt(10);
			BlockState s;
			if (scelta < 6) {
				s = blocco("foglie_secche_" + foglie).defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r))
					.setValue(BlockStateProperties.SEGMENT_AMOUNT, 1 + r.nextInt(4));
			} else if (scelta < 8) {
				s = blocco(colore + "_moss_carpet").defaultBlockState();
				if (r.nextBoolean()) l.setBlock(p.below(), blocco(colore + "_moss_block").defaultBlockState(), 2);
			} else {
				Block cesp = colore.equals("red") ? vanilla("red_shrub") : blocco(colore + "_shrub");
				if (cesp == null || cesp == Blocks.AIR) continue;
				s = cesp.defaultBlockState();
			}
			l.setBlock(p, s, 2);
			fatto = true;
		}
		return fatto;
	}

	/** Funghi a mensola sui fianchi dei tronchi: chiari sulle betulle, scuri sulle querce scure. */
	private static boolean funghi(WorldGenLevel l, RandomSource r, BlockPos o) {
		boolean fatto = false;
		for (int i = 0; i < 6; i++) {
			BlockPos base = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o.offset(r.nextInt(16) - 8, 0, r.nextInt(16) - 8));
			for (int h = 1; h < 8; h++) {
				BlockPos p = base.above(h);
				BlockState s = l.getBlockState(p);
				Block fungo = s.is(Blocks.BIRCH_LOG) ? blocco("fungo_mensola_betulla") : s.is(Blocks.DARK_OAK_LOG) ? blocco("fungo_mensola") : null;
				if (fungo == null) continue;
				Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
				BlockPos q = p.relative(d);
				if (!l.getBlockState(q).isAir()) continue;
				l.setBlock(q, fungo.defaultBlockState().setValue(FungoMensola.FACING, d).setValue(FungoMensola.MENSOLE, 1 + r.nextInt(3)), 2);
				fatto = true;
				break;
			}
		}
		// i tronchi sono già lì: cerco anche nelle colonne vicino al punto di partenza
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

	/** Sassi sparsi: pietra e ciottolo nei prati, arenaria nel deserto e sulle spiagge, arenaria rossa nelle badlands. */
	private static boolean sassi(WorldGenLevel l, RandomSource r, BlockPos o) {
		boolean fatto = false;
		for (int i = 0; i < 4; i++) {
			BlockPos p = terreno(l, o.offset(r.nextInt(8) - 4, 0, r.nextInt(8) - 4));
			BlockState sotto = l.getBlockState(p.below());
			String tipo;
			if (sotto.is(Blocks.SAND)) tipo = "sandstone";
			else if (sotto.is(Blocks.RED_SAND) || sotto.is(BlockTags.TERRACOTTA)) tipo = "red_sandstone";
			else if (erboso(sotto)) tipo = r.nextBoolean() ? "stone" : "cobblestone";
			else continue;
			if (!l.getBlockState(p).isAir() && !l.getBlockState(p).is(Blocks.SHORT_GRASS)) continue;
			l.setBlock(p, blocco(tipo + "_pebbles").defaultBlockState().setValue(Sassi.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r))
				.setValue(Sassi.SASSI, 1 + r.nextInt(4)), 2);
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
					if (k == 0 && Natura3.accettaNeve(s) && l.getBiome(p).value().coldEnoughToSnow(p, l.getSeaLevel())) fatto |= Natura3.innevaBlocco(l, p, 1);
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

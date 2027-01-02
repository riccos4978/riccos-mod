package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Blocchi da costruzione di BiomeBlocks (CC0): Sablum Slate, pannelli di terracotta, paglia, terra ferruginosa, trifogli, rampicanti fioriti. */
public final class Building {
	private static final List<Item> TAB = new ArrayList<>(), NAT = new ArrayList<>();

	private Building() {
	}

	public enum Coccio implements StringRepresentable {
		NONE, ANGLER, ARCHER, ARMS_UP, BLADE, BREWER, BURN, DANGER, EXPLORER, FLOW, FRIEND, GUSTER, HEART, HEARTBREAK, HOWL,
		MINER, MOURNER, PLENTY, PRIZE, SCRAPE, SHEAF, SHELTER, SKULL, SNORT,
		CORONA, SOLE, GIRASOLE, ALLIUM, ZUCCA, ACACIA, FIORE_DI_SPORA, LILLA, CAMPANA, ANCORA, STELLA, CHIAVE, SMERALDO,
		RANA, CONCHIGLIA, ANFORA, BUSSOLA, LANTERNA, VETTE, LIBRO, SCUDO, OCCHIO, CHORUS;

		@Override
		public String getSerializedName() {
			return name().toLowerCase();
		}
	}

	/** Lastra di Sablum: ci appoggi un coccio vanilla e ne prende il disegno. */
	public static class Sablum extends RotatedPillarBlock {
		public static final EnumProperty<Coccio> SHERD = EnumProperty.create("sherd", Coccio.class);

		public Sablum(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(SHERD, Coccio.NONE));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b);
			b.add(SHERD);
		}

		@Override
		protected InteractionResult useItemOn(ItemStack stack, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
			if (stack.is(ItemTags.DECORATED_POT_SHERDS)) {
				String p = Names.percorso(BuiltInRegistries.ITEM.getKey(stack.getItem()));
				if (p.endsWith("_pottery_sherd")) {
					String n = p.substring(0, p.length() - "_pottery_sherd".length());
					for (Coccio c : Coccio.values())
						if (c.getSerializedName().equals(n) && s.getValue(SHERD) != c) {
							if (!level.isClientSide()) {
								level.setBlock(pos, s.setValue(SHERD, c), 3);
								level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 1.0F, 1.0F);
								if (!player.getAbilities().instabuild) stack.shrink(1);
							}
							return InteractionResult.SUCCESS;
						}
				}
			}
			return super.useItemOn(stack, s, level, pos, player, hand, hit);
		}
	}

	public static class Pannelli extends HorizontalDirectionalBlock {
		public Pannelli(Properties p) {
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
	}

	private static Block registerBlock(String nome, Function<BlockBehaviour.Properties, Block> f, BlockBehaviour.Properties p, List<Item> tab) {
		Identifier i = Names.id(nome);
		Block b = Registry.register(BuiltInRegistries.BLOCK, i, f.apply(p.setId(ResourceKey.create(Registries.BLOCK, i))));
		tab.add(Registry.register(BuiltInRegistries.ITEM, i,
			new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).useBlockDescriptionPrefix())));
		return b;
	}

	private static BlockBehaviour.Properties ingredient(Block b) {
		return BlockBehaviour.Properties.ofFullCopy(b);
	}

	/** Undici schede: pietre, terracotta, colorati, legna, metalli, natura, cucina, ceramica, decorazioni, luci e fuochi, attrezzi. */
	static Block FERRUGINOSA;
	static final String COLORATI = "(white|orange|magenta|light_blue|yellow|lime|pink|gray|light_gray|cyan|purple|blue|brown|green|red|black|bordeaux|coral|sage|ochre|lilac|aquamarine|forest|cream|teal|mauve)_.*";

	/** i dieci colori aggiunti dalla mod: i loro blocchi (tranne la terracotta) hanno una scheda tutta loro */
	static final String COLORI_NUOVI = "(bordeaux|coral|sage|ochre|lilac|aquamarine|forest|cream|teal|mauve)_.*";

	static final String BASI_COLORATE = "terracotta_panels|terracotta_shingles?(_.*)?|terracotta_(stairs|slab|wall)|terracotta_brick.*";

	static String categoria(String n) {
		// attrezzi, metalli, zucche accese e spugne prima di tutto: i loro nomi somigliano a quelli di altre schede
		if (n.matches("falce_.*|pennello_.*|palette|(wet_)?cleaning_sponge|trowel|measuring_rod|tool_belt|builders_bag")) return "attrezzi";
		// mobili e oggetti fatti di legno che però stanno con i loro simili, qualunque sia il legno
		if (n.matches(".*_cabinet|credenza_.*")) return "cucina";
		if (n.matches(".*_feeder|mangiatoia_.*|.*_shutter")) return "decorazioni";
		if (n.matches(".*_beehive")) return "legna";
		if (n.matches("salt_sack|sacco_sale")) return "cucina";
		if (n.matches("straw_bale|balla_paglia")) return "natura";
		// tutti i vetri con i blocchi colorati
		if (n.matches(".*glass.*")) return n.matches(COLORI_NUOVI) ? "nuovi_colori" : "colorati";
		if (n.matches(".*copper_rail|.*copper_nozzle|wrought_iron_.*|.*cut_copper_wall")) return "metalli";
		if (n.matches(".*jack_o_lantern")) return "luci";
		if (n.matches(".*_chiseled_bookshelf")) return "legna";
		if (n.matches("raw_oyster")) return "cucina";
		if (n.matches("mussels|oyster|pearl|nacre_block")) return "natura";
		if (n.matches(".*_sponge")) return "natura";   // spugne di mare, vive e morte, e spugne colorate
		if (n.matches("coconut_milk")) return "cucina";
		// prima le eccezioni: cibi con nomi da albero, luci, piante e cristalli con nomi da legno o da pietra
		// apicoltura: arnie e cera con la natura, i dolci col favo in cucina
		if (n.matches("wax|wax_block")) return "natura";
		if (n.matches("caramelized_honeycomb|sweet_dough|honey_brioche")) return "cucina";
		if (n.matches("(focaccia|insalata)_olive|olive|olive_in_salamoia|prickly_pear_fruit|frutto_baobab|succo_baobab|sea_urchin_roe|sea_urchin_pasta")) return "cucina";
		if (n.matches(".*campfire|candelabro.*|lampadario.*|teschio_candela|(amber|sulfur)_(torch|lantern)")) return "luci";
		if (n.matches("aloe|crocus|sea_daffodil|foxglove|wild_carnation|columbine|mallow|mullein|thistle|calendula|pale_bellflower|pale_lily_of_the_valley|black_iris|black_tulip|black_hollyhock|spurge|bells_of_ireland|lime_tulip|green_gladiolus|green_orchid|morning_glory|aster|forget_me_not|blue_tulip|borage|moonbloom|soul_lanternflower|helenium|rose_of_jericho|rhododendron|sea_urchin|.*_sea_sponge|.*_starfish|void_nylium|void_grass|starry_moss_block|starry_moss_carpet|end_bellflower|void_eye|void_vines|end_lichen|soul_grass|tall_soul_grass|barnacles|prickly_pear|desert_rose.*|ocotillo|agave|flowering_agave|ciclamino|cisto|iris|rose_quartz_block|budding_rose_quartz|small_rose_quartz_bud|medium_rose_quartz_bud|large_rose_quartz_bud|rose_quartz_cluster|rose_quartz_shard|citrine_block|budding_citrine|small_citrine_bud|medium_citrine_bud|large_citrine_bud|citrine_cluster|citrine_shard|sapphire_block|budding_sapphire|small_sapphire_bud|medium_sapphire_bud|large_sapphire_bud|sapphire_cluster|sapphire_shard")) return "natura";
		if (n.matches(".*_shutter|cancello_largo_.*|.*(jacaranda|beech|palo_verde|greenbark|spirit|void).*")) return "legna";
		if (n.matches(".*(coccio|sherd).*")) return "ceramica";
		if (n.matches("cappello_cuoco|grembiule|credenza_.*")) return "cucina";
		if (n.matches(".*(corona|_shutter|candelabro|lampadario|teschio_candela|cornice_|manichino|cappello|grembiule|canvas_sign|basket).*")
			|| n.matches("barile_.*|rope|rope_fence|rope_fence_gate|safety_net|canvas_rug|tatami|half_tatami_mat|full_tatami_mat")) return "decorazioni";
		if (n.matches(".*(coccio|sherd|vaso|tornio|forno_vasaio|mattone_crudo|fioriera).*")) return "ceramica";
		if (n.matches("(amber|sulfur)_(torch|lantern)|gold_chain|.*_item_frame")) return "decorazioni";
		if (n.matches("(te|barattolo_fiori|fiore_secco)_.*")) return "cucina";
		if (n.matches("volcanic_ash|coconut|coconut_slice|suspicious_.*|chanterelle.*|porcini.*|green_russula.*|saffron_milk_cap.*|.*_mushroom_carpet|cremino_carpet|prugnolo_carpet|.*shelf_fungus|pale_shelf_mushroom")) return "natura";
		if (n.matches(".*campfire|pennello_.*|abbeveratoio|mangiatoia_.*|cancello_largo_.*")) return "decorazioni";
		if (n.matches("falce_.*")) return "natura";
		if (n.matches(".*(willow|baobab|palm|olive|charcoal|hollow|stump|segheria).*|carved_.*")) return "legna";
		if (n.matches("wild_.*|rich_soil.*|organic_compost|.*_mushroom_colony|.*(camomilla|clovers|flowering_vines|ferruginous_dirt|salgemma|fungo_mensola|foglie_secche|nido_gallina|_moss_block|_moss_carpet|_shrub|_coral|snowy_spruce_leaves|_pebbles|lavanda|stella_alpina|onion_flower|fiore_deserto|_orchid|yellow_cactus_flower|tifa|ninfea_fiorita|glicine|fiori_azzurri|fiori_viola|fiori_arancioni|fiori_magenta|fiori_rossi).*")) return "natura";
		if (n.matches("(te|barattolo_fiori|fiore_secco)_.*|credenza_.*|.*_bag|skillet|rice_bale|canvas")) return "cucina";
		if (FD.IDS.contains(n)) return "cucina";
		if (n.matches(".*(marmellata|barattolo|cassa|crate|sacco_riso|pentola|tagliere|fornello|credenza|bottiglia|salsa|succo|frullato|sidro|cioccolata|^te_|fiore_secco|"
			+ "panino|pane_|zuppa|risotto|riso|pomodor|cipoll|lattug|farina|impasto|focaccia|formaggio|frittata|uovo|insalata|involt|spiedino|macedonia|bruschetta|"
			+ "maiale|manzo|pollo|polpette|spezzatino|verdure|prosciutto|zucca_ripiena|patata|pure|carne_secca|piatto|crostata|torta|ricettario|"
			+ "^sale$|mirtilli|fragole|olive|olio|cupcake|biscott).*")) return "cucina";
		// blocchi da costruzione colorati (e la loro base senza colore) nella scheda dei colorati
		if ((n.matches(COLORATI) && !n.startsWith("red_sandstone")) || n.matches(BASI_COLORATE))
			return n.contains("terracotta") ? "terracotta" : n.matches(COLORI_NUOVI) ? "nuovi_colori" : "colorati";
		return "costruzione";
	}

	/** Gruppi di ogni scheda, nell'ordine in cui compaiono: in costruzione prima i blocchi colorati, poi quelli nuovi. */
	/** Set di un materiale in ordine: grezzo, levigato, mattoni, cesellato, colonna; ogni blocco seguito da scale, lastra e muretto. */
	static String set(String m, String grezzo) {
		return String.join("|", grezzo, m + "_stairs", m + "_slab", m + "_wall",
			"polished_" + m, "polished_" + m + "_stairs", "polished_" + m + "_slab", "polished_" + m + "_wall",
			m + "_bricks", m + "_brick_stairs", m + "_brick_slab", m + "_brick_wall", "cracked_" + m + "_bricks", "chiseled_" + m + "(_bricks)?", "chiseled_polished_" + m,
			"smooth_" + m, "smooth_" + m + "_stairs", "smooth_" + m + "_slab", "smooth_" + m + "_wall", "cut_" + m + "_stairs", "cut_" + m + "_slab", "cut_" + m + "_wall",
			m + "_pillar");
	}

	/**
	 * Costruzione: un gruppo per materiale, come nella scheda dei colorati (prima tutte le pietre vanilla, poi quelle di grotta,
	 * le gemme, il deserto, il Nether, il mare, il fango), e dentro ogni gruppo blocco, scale, lastra, muretto.
	 */
	static final String[] GRUPPI_COSTRUZIONE = {
		set("stone", "stone") + "|chiseled_smooth_stone", set("granite", "granite"), set("diorite", "diorite"), set("andesite", "andesite"),
		set("deepslate", "deepslate"), set("tuff", "tuff"), set("dripstone", "dripstone") + "|chiseled_calcite",
		set("jade", "jade"), set("lapis", "lapis"), set("salt", "salt_block"), set("porphyry", "porphyry"), set("olivine", "olivine"),
		set("amethyst", "amethyst"),
		set("amber", "amber_block") + "|amber_glass|amber_glass_pane",
		set("sandstone", "sandstone"), set("red_sandstone", "red_sandstone"),
		set("netherrack", "netherrack") + "|chiseled_red_nether_bricks", set("basalt", "basalt"), set("blackstone", "blackstone"), set("cinnabar", "cinnabar"), set("sulfur", "sulfur"),
		set("end_stone", "end_stone") + "|purpur_wall|chiseled_purpur_block",
		set("quartz", "quartz") + "|quartz_brick_(stairs|slab|wall)",
		"prismarine_pillar|prismarine_brick_wall|chiseled_prismarine_bricks|" + set("dark_prismarine", "dark_prismarine"),
		set("mud", "mud") + "|packed_mud_(stairs|slab|wall)|polished_packed_mud.*|chiseled_mud_bricks",
		"ferruginous_mud|packed_ferruginous_mud|" + set("ferruginous_mud", "ferruginous_mud"),
		set("clay", "clay") + "|chiseled_bricks",
		".*cut_copper_wall",
		"gridded_glass|gridded_glass_pane|tinted_glass_pane|tinted_gridded_glass|tinted_gridded_glass_pane",
		"thatch|thatch_stairs|thatch_slab|thatch_wall|straw_bale|sabuulum_slate",
		".*_(stairs|slab|wall)"};
	/** Scheda dei colorati: pannelli, tegole, terracotta, mattoni di terracotta, mattoni, mattoni di fango, cemento. */
	static final String[] GRUPPI_COLORATI = {
		"terracotta_panels|" + COLORATI.replace(".*", "terracotta_panels"),
		"terracotta_shingle.*|" + COLORATI.replace(".*", "terracotta_shingle.*"),
		"terracotta_(stairs|slab|wall)|" + COLORATI.replace(".*", "terracotta_(stairs|slab|wall)"),
		"terracotta_brick.*|" + COLORATI.replace(".*", "terracotta_brick.*"),
		COLORATI.replace(".*", "brick.*"),
		COLORATI.replace(".*", "mud_brick.*"),
		COLORATI.replace(".*", "chiseled_mud_bricks"),
		COLORATI.replace(".*", "concrete.*"),
		COLORATI.replace(".*", "stained_gridded_glass.*"),
		COLORATI.replace(".*", "froglight"),
		"gridded_glass|gridded_glass_pane|tinted_glass_pane|tinted_gridded_glass|tinted_gridded_glass_pane|amber_glass|amber_glass_pane",
		COLORATI.replace(".*", "stained_glass.*")};
	/** Terracotta: pannelli, tegole, terracotta con scale/lastre/muretti, mattoni di terracotta, smaltata. */
	static final String[] GRUPPI_TERRACOTTA = {GRUPPI_COLORATI[0], GRUPPI_COLORATI[1], GRUPPI_COLORATI[2], GRUPPI_COLORATI[3],
		COLORATI.replace(".*", "terracotta"), COLORATI.replace(".*", "glazed_terracotta")};
	/** Metalli: rame, poi il ferro battuto dal lingotto ai pezzi finiti. */
	static final String[] GRUPPI_METALLI = {".*cut_copper_wall", ".*copper_nozzle", ".*copper_rail",
		"wrought_iron_ingot|wrought_iron_nugget|wrought_iron_block|wrought_iron_bars|wrought_iron_fence|wrought_iron_fence_gate|wrought_iron_door|wrought_iron_trapdoor"};
	/** Attrezzi: falci, pennelli e tavolozza, pulizia, cazzuola, metro e cintura. */
	static final String[] GRUPPI_ATTREZZI = {"falce_rame|falce_ferro|falce_oro|falce_diamante|falce_netherite", "palette", "pennello_.*",
		"cleaning_sponge|wet_cleaning_sponge", "trowel|measuring_rod|tool_belt|builders_bag"};
	static final String[] GRUPPI_LEGNA = {
		"(stripped_)?willow_(log|wood)|willow_(planks|stairs|slab|fence|fence_gate|door|trapdoor|pressure_plate|button|sign|hanging_sign|shelf|boat|chest_boat)",
		"willow_(leaves|sapling|fronds)",
		"(stripped_)?baobab_(log|wood)|baobab_(planks|stairs|slab|fence|fence_gate|door|trapdoor|pressure_plate|button|sign|hanging_sign|shelf|boat|chest_boat)",
		"baobab_(leaves|sapling)",
		"(stripped_)?palm_(log|wood)|palm_(planks|stairs|slab|fence|fence_gate|door|trapdoor|pressure_plate|button|sign|hanging_sign|shelf|boat|chest_boat)",
		"palm_(leaves|sapling)",
		"(stripped_)?olive_(log|wood)|olive_(planks|stairs|slab|fence|fence_gate|door|trapdoor|pressure_plate|button|sign|hanging_sign|shelf|boat|chest_boat)",
		"(fruiting_)?olive_(leaves|sapling)",
		"(stripped_)?jacaranda_(log|wood)|jacaranda_(planks|stairs|slab|fence|fence_gate|door|trapdoor|pressure_plate|button|sign|hanging_sign|shelf|boat|chest_boat)",
		"jacaranda_(leaves|sapling)",
		"(stripped_)?beech_(log|wood)|beech_(planks|stairs|slab|fence|fence_gate|door|trapdoor|pressure_plate|button|sign|hanging_sign|shelf|boat|chest_boat)",
		"beech_(leaves|sapling)",
		"(stripped_)?(?:palo_verde|greenbark)_(log|wood)|(?:palo_verde|greenbark)_(planks|stairs|slab|fence|fence_gate|door|trapdoor|pressure_plate|button|sign|hanging_sign|shelf|boat|chest_boat)",
		"(?:palo_verde|greenbark)_(leaves|flowering_leaves|sapling)",
		"(stripped_)?spirit_(log|wood)|spirit_(planks|stairs|slab|fence|fence_gate|door|trapdoor|pressure_plate|button|sign|hanging_sign|shelf|boat|chest_boat)",
		"spirit_(leaves|sapling)",
		"(stripped_)?void_(log|wood)|void_(planks|stairs|slab|fence|fence_gate|door|trapdoor|pressure_plate|button|sign|hanging_sign|shelf|boat|chest_boat)",
		"void_(leaves|sapling)",
		"charcoal_(?!stump).*",
		"(stripped_)?hollow_.*",
		"segheria", ".*_stump", "carved_.*", ".*_shutter", "cancello_largo_.*"};
	/**
	 * Natura, dal basso in alto: terra, erba e cespugli, fiori piccoli per colore, fiori a tappeto, fiori e piante alti,
	 * piante del deserto, ortaggi selvatici, funghi, mare, Nether, End, gemme, poi cocco e falci.
	 */
	static final String[] GRUPPI_NATURA = {
		"rich_soil.*|organic_compost|ferruginous_dirt|salgemma|volcanic_ash|suspicious_dirt|suspicious_end_stone",
		".*_shrub|.*_moss_block|.*_moss_carpet|foglie_secche_.*|.*_pebbles|nido_gallina",
		// fiori piccoli per colore: bianchi, gialli, arancioni, rossi, rosa, viola, blu, verdi, neri
		"camomilla|stella_alpina|white_orchid|fiore_deserto_bianco|onion_flower|pale_lily_of_the_valley|pale_bellflower|moonbloom"
			+ "|yellow_orchid|yellow_cactus_flower|helenium|mullein|spurge|sea_daffodil"
			+ "|calendula|fiore_deserto_arancio"
			+ "|wild_carnation|rhododendron"
			+ "|pink_orchid|fiore_deserto_rosa|ciclamino|cisto|mallow|rose_of_jericho"
			+ "|lavanda|iris|aster|crocus|thistle|foxglove|morning_glory"
			+ "|columbine|forget_me_not|borage|blue_tulip"
			+ "|lime_tulip|green_gladiolus|green_orchid|bells_of_ireland"
			+ "|black_iris|black_tulip|black_hollyhock",
		"clovers|fiori_.*|flowering_vines",
		"lavanda_alta|tifa|ninfea_fiorita|glicine.*|baccello_glicine",
		"prickly_pear|desert_rose.*|agave|flowering_agave|aloe|ocotillo",
		"wild_.*",
		// funghi: piccoli, tappeti, a mensola, colonie, blocchi giganti
		"porcini|green_russula|saffron_milk_cap|chanterelle",
		"red_mushroom_carpet|brown_mushroom_carpet|porcini_carpet|chanterelle_carpet|cremino_carpet|prugnolo_carpet",
		"banded_shelf_fungus|golden_shelf_fungus|pale_shelf_mushroom|fungo_mensola.*",
		"brown_mushroom_colony|red_mushroom_colony",
		"porcini_block|green_russula_block|saffron_milk_cap_block|chanterelle_block",
		// mare: coralli vivi e morti (corallo, ventaglio, blocco), spugne, ricci, balani
		"lime_coral|green_coral|turquoise_coral|light_blue_coral|orange_coral",
		"lime_coral_fan|green_coral_fan|turquoise_coral_fan|light_blue_coral_fan|orange_coral_fan",
		"lime_coral_block|green_coral_block|turquoise_coral_block|light_blue_coral_block|orange_coral_block",
		"dead_lime_coral|dead_green_coral|dead_turquoise_coral|dead_light_blue_coral|dead_orange_coral",
		"dead_lime_coral_fan|dead_green_coral_fan|dead_turquoise_coral_fan|dead_light_blue_coral_fan|dead_orange_coral_fan",
		"dead_lime_coral_block|dead_green_coral_block|dead_turquoise_coral_block|dead_light_blue_coral_block|dead_orange_coral_block",
		".*_sea_sponge|sea_urchin|barnacles|.*_starfish",
		"soul_grass|tall_soul_grass|soul_lanternflower",
		"void_nylium|void_grass|starry_moss_block|starry_moss_carpet|end_bellflower|void_eye|void_vines|end_lichen",
		"citrine_block|budding_citrine|small_citrine_bud|medium_citrine_bud|large_citrine_bud|citrine_cluster|citrine_shard",
		"rose_quartz_block|budding_rose_quartz|small_rose_quartz_bud|medium_rose_quartz_bud|large_rose_quartz_bud|rose_quartz_cluster|rose_quartz_shard",
		"sapphire_block|budding_sapphire|small_sapphire_bud|medium_sapphire_bud|large_sapphire_bud|sapphire_cluster|sapphire_shard",
		"coconut|coconut_slice",
		"falce_rame|falce_ferro|falce_oro|falce_diamante|falce_netherite"};
	static final String[] GRUPPI_DECORAZIONI = {
		"cornice_.*", "candelabro.*|lampadario.*|teschio_candela", "manichino|cappello_paglia", "modello_corona|corona_.*",
		".*_shutter", "barile_.*", "rope|rope_fence|rope_fence_gate|safety_net|canvas_rug|tatami|half_tatami_mat|full_tatami_mat",
		".*basket", "(amber|sulfur)_(torch|lantern)|gold_chain", ".*campfire", "pennello_.*", "hanging_canvas_sign|canvas_sign", ".*_hanging_canvas_sign", ".*_canvas_sign", "abbeveratoio", "mangiatoia_.*|.*_feeder", "cancello_largo_.*",
		COLORATI.replace(".*", "item_frame"), COLORATI.replace(".*", "glow_item_frame")};
	/** Luci e fuochi: candelabri e lampadari, torce e lanterne, poi i falò legno per legno. */
	static final String[] GRUPPI_LUCI = {"candelabro.*", "lampadario.*", "teschio_candela", "amber_torch|sulfur_torch|amber_lantern|sulfur_lantern", ".*campfire"};
	/** Ordine della scheda cucina: attrezzi, ingredienti, scorte, barattoli, bevande, piatti, panini, dolci. */
	static final String[] GRUPPI_CUCINA = {
		"flint_knife|wooden_knife|stone_knife|copper_knife|iron_knife|golden_knife|diamond_knife|netherite_knife|cutting_board|tagliere|skillet|pentola|fornello|credenza_.*|ricettario|cappello_cuoco|grembiule",
		"sale|farina|impasto.*|frutto_baobab|pomodoro|rotten_tomato|cipolla|lattuga|riso|riso_cotto|mirtilli|fragole|fetta_formaggio|forma_formaggio|straw|tree_bark|raw_pasta|pie_crust|milk_bottle",
		"(cooked_)?(bacon|chicken_cuts|cod_slice|salmon_slice|mutton_chops)|ham|smoked_ham|minced_beef|beef_patty|pumpkin_slice|bread_slice|fiore_secco_.*",
		"cassa_.*|.*crate.*|sacco_riso|.*_bag|rice_bale",
		"barattolo_vuoto|bottiglia_allungata|marmellata_.*|barattolo_.*",
		"salsa_pomodoro|succo_.*|frullato_.*|sidro_mele|cioccolata_calda|te_.*",
		"zuppa.*|.*_soup|.*_stew|bone_broth|noodle_soup|risotto.*|riso_.*|.*rice.*|ratatouille|.*pasta.*|vegetable_noodles|dumplings|maiale_brasato|manzo_umido|polpette_salsa|spezzatino.*",
		"pure_patate|mashed_potatoes|diced_potatoes.*|steak_and_potatoes|patata_ripiena|uovo_tegamino|frittata|omelette|bacon_and_eggs|grilled_salmon|roasted_mutton_chops|carne_secca|cabbage_rolls|.*_roll|kelp_roll.*",
		"bruschetta|focaccia|toast.*|pane_.*|panino_.*|.*sandwich.*|.*hamburger.*",
		"insalata_.*|.*_salad|involt.*|spiedino_.*|barbecue_stick|macedonia|piatto_formaggi",
		"pollo_arrosto|roast_chicken|prosciutto_miele|honey_glazed_ham|zucca_ripiena|stuffed_pumpkin|shepherds_pie.*|rice_roll_medley_block|gleaming_salad_block",
		"torta_.*|crostata_.*|.*_pie|.*_pie_slice|cake_slice|.*cheesecake.*|.*cookie|.*popsicle"};
	static final String[] GRUPPI_CERAMICA = {
		"tornio|forno_vasaio", "mattone_crudo|vaso_crudo", ".*_coccio_crudo", ".*_pottery_sherd", "vaso_(?!fiori|agricolo).*", "vaso_fiori_.*", "vaso_agricolo.*", "fioriera.*"};
	static final String[] COLORI = Colori.SCHEDA;
	static final String[] LEGNI = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "poplar", "bamboo", "crimson", "warped", "willow", "baobab", "palm", "olive", "jacaranda", "beech", "palo_verde", "spirit", "void", "charcoal",
		"copper", "exposed_copper", "weathered_copper", "oxidized_copper", "waxed_copper", "waxed_exposed_copper", "waxed_weathered_copper", "waxed_oxidized_copper"};
	static final String[] FORME = {"log", "wood", "stripped_willow_log", "stripped_willow_wood", "stripped_baobab_log", "stripped_baobab_wood", "stripped_palm_log", "stripped_palm_wood", "stripped_olive_log", "stripped_olive_wood", "stripped_jacaranda_log", "stripped_jacaranda_wood", "stripped_beech_log", "stripped_beech_wood", "stripped_palo_verde_log", "stripped_palo_verde_wood", "stripped_spirit_log", "stripped_spirit_wood", "stripped_void_log", "stripped_void_wood", "planks", "stairs", "slab", "wall", "fence", "fence_gate", "door", "trapdoor",
		"pressure_plate", "button", "sign", "hanging_sign", "shelf", "boat", "chest_boat", "leaves", "sapling", "fronds"};

	/** Posizione dentro il gruppo: l'ordine delle voci scritte nel gruppo (coltelli dal più povero al più ricco, ecc.). */
	static int posto(String[] g, String n) {
		int k = groupIndex(g, n);
		if (k >= g.length) return 0;
		// divide solo sulle | fuori dalle parentesi, così ogni voce resta un'espressione valida
		java.util.List<String> voci = new java.util.ArrayList<>();
		int liv = 0, da = 0;
		String r = g[k];
		for (int i = 0; i < r.length(); i++) {
			char c = r.charAt(i);
			if (c == '(') liv++;
			else if (c == ')') liv--;
			else if (c == '|' && liv == 0) {
				voci.add(r.substring(da, i));
				da = i + 1;
			}
		}
		voci.add(r.substring(da));
		for (int i = 0; i < voci.size(); i++) if (n.matches(voci.get(i))) return i;
		return voci.size();
	}

	static int groupIndex(String[] g, String n) {
		for (int i = 0; i < g.length; i++) if (n.matches(g[i])) return i;
		return g.length;
	}

	/** Chiave d'ordine dentro al gruppo: materiale (legni nell'ordine vanilla), poi forma, poi colore. */
	static String chiave(String n) {
		int col = 99, leg = 99, forma = 99;
		String nn = n;
		String m = n.replace("stripped_", "");
		for (int i = 0; i < COLORI.length; i++) if (m.startsWith(COLORI[i] + "_") && (col == 99 || COLORI[i].length() > COLORI[col].length())) col = i;
		if (col != 99) m = m.substring(COLORI[col].length() + 1);
		else for (int i = 0; i < COLORI.length; i++) if (m.endsWith("_" + COLORI[i]) && (col == 99 || COLORI[i].length() > COLORI[col].length())) col = i;
		if (col != 99 && m.endsWith("_" + COLORI[col])) m = m.substring(0, m.length() - COLORI[col].length() - 1);
		for (int i = 0; i < FORME.length; i++) if (n.equals(FORME[i]) || n.endsWith("_" + FORME[i])) forma = i;
		if (forma != 99 && m.endsWith("_" + FORME[forma])) m = m.substring(0, m.length() - FORME[forma].length() - 1);
		else if (forma != 99 && FORME[forma].startsWith("stripped_")) m = m.substring(0, m.lastIndexOf('_'));
		String ml = m.replaceFirst("^(hollow|carved|cancello_largo|credenza)_", "").replaceFirst("_(log|stem|block)$", "");
		for (int i = 0; i < LEGNI.length; i++) if ((ml.equals(LEGNI[i]) || ml.startsWith(LEGNI[i] + "_")) && (leg == 99 || LEGNI[i].length() > LEGNI[leg].length())) leg = i;
		String mat = leg != 99 ? String.format("%02d", leg) : m;
		// senza colore prima di tutti i colori (candelabro, poi candelabro bianco...)
		return mat + "|" + String.format("%02d|%02d", forma == 99 ? 0 : forma, col == 99 ? -1 : col) + "|" + n;
	}

	public static void schedaCreativo() {
		java.util.Set<String> nascosti = java.util.Set.of("snowy_spruce_leaves", "barile_bacche", "barile_mirtilli", "barile_barbabietole", "barile_carote", "barile_mele", "barile_merluzzo", "barile_patate", "barile_pesce_palla", "barile_polvere_da_sparo", "barile_salmone", "barile_tropicali_arancioni", "glow_berry_custard");
		String[][] schede = {{"costruzione", "granite_bricks"}, {"terracotta", "red_terracotta_shingles"}, {"colorati", "red_mud_bricks"}, {"nuovi_colori", "aquamarine_bricks"}, {"legna", "willow_log"},
			{"metalli", "wrought_iron_fence_gate"}, {"natura", "lavanda"}, {"cucina", "pentola"}, {"ceramica", "forno_vasaio"}, {"decorazioni", "cornice_spettrale"},
			{"luci", "amber_lantern"}, {"attrezzi", "palette"}};
		for (String[] sc : schede) {
			Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Names.id(sc[0]),
				net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab.builder()
					.title(net.minecraft.network.chat.Component.translatable("itemGroup.riccos." + sc[0]))
					.icon(() -> new ItemStack(BuiltInRegistries.ITEM.getValue(Names.id(sc[1]))))
					.displayItems((params, out) -> {
						java.util.List<Item> lista = new java.util.ArrayList<>();
						for (Item i : BuiltInRegistries.ITEM) {
							Identifier k = BuiltInRegistries.ITEM.getKey(i);
							String n = Names.percorso(k);
							if (!k.getNamespace().equals("riccos") || nascosti.contains(n) || n.contains("popsicle") || n.contains("selvatic") || n.matches(".*_[123]$")) continue;
							if (categoria(n).equals(sc[0])) lista.add(i);
						}
						String[] g = switch (sc[0]) {
							case "cucina" -> GRUPPI_CUCINA;
							case "natura" -> GRUPPI_NATURA;
							case "legna" -> GRUPPI_LEGNA;
							case "decorazioni" -> GRUPPI_DECORAZIONI;
							case "luci" -> GRUPPI_LUCI;
							case "costruzione" -> GRUPPI_COSTRUZIONE;
							case "colorati", "nuovi_colori" -> GRUPPI_COLORATI;
							case "terracotta" -> GRUPPI_TERRACOTTA;
							case "metalli" -> GRUPPI_METALLI;
							case "attrezzi" -> GRUPPI_ATTREZZI;
							default -> GRUPPI_CERAMICA;
						};
						boolean forme = true;
						// ordine: gruppo, poi l'ordine delle voci scritte nel gruppo, poi materiale/forma/colore (mai alfabetico puro)
						lista.sort(java.util.Comparator.comparingInt((Item i) -> groupIndex(g, Names.percorso(BuiltInRegistries.ITEM.getKey(i))))
							.thenComparingInt(i -> posto(g, Names.percorso(BuiltInRegistries.ITEM.getKey(i))))
							.thenComparing(i -> forme ? chiave(Names.percorso(BuiltInRegistries.ITEM.getKey(i))) : Names.percorso(BuiltInRegistries.ITEM.getKey(i))));
						lista.forEach(out::accept);
					}).build());
		}
	}

	/** Foglie, arboscello, tralci, trifogli e rampicanti nel compostiera (30%, come le foglie vanilla). */
	public static void compostabili() {
		net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(ctx -> {
			for (String n : new String[] {"willow_leaves", "willow_sapling", "willow_fronds", "baobab_leaves", "baobab_sapling", "palm_leaves", "palm_sapling", "olive_leaves", "fruiting_olive_leaves", "olive_sapling", "void_nylium", "jacaranda_leaves", "jacaranda_sapling", "beech_leaves", "beech_sapling", "palo_verde_leaves", "palo_verde_sapling", "spirit_leaves", "spirit_sapling", "void_leaves", "void_sapling", "coconut", "coconut_slice", "clovers", "flowering_vines", "semi_pomodoro", "semi_lattuga"})
				ctx.modify(BuiltInRegistries.ITEM.getValue(Names.id(n)),
					b -> b.set(net.minecraft.core.component.DataComponents.COMPOSTABLE,
						new net.minecraft.world.item.component.Compostable(net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COMPOSTABLE_LOW)));
		});
	}

	public static void register() {
		registerBlock("sabuulum_slate", Sablum::new, ingredient(Blocks.SMOOTH_SANDSTONE), TAB);
		registerBlock("terracotta_panels", Pannelli::new, ingredient(Blocks.TERRACOTTA), TAB);
		for (String c : Colori.SCHEDA)
			registerBlock(c + "_terracotta_panels", Pannelli::new, ingredient(Colori.blocco(c, "_terracotta")), TAB);
		Block paglia = registerBlock("thatch", Block::new, ingredient(Blocks.HAY_BLOCK), TAB);
		registerBlock("thatch_stairs", p -> new StairBlock(paglia.defaultBlockState(), p) {}, ingredient(Blocks.HAY_BLOCK), TAB);
		registerBlock("thatch_slab", SlabBlock::new, ingredient(Blocks.HAY_BLOCK), TAB);
		registerBlock("thatch_wall", WallBlock::new, ingredient(Blocks.HAY_BLOCK), TAB);
		FERRUGINOSA = registerBlock("ferruginous_dirt", Block::new, ingredient(Blocks.DIRT), NAT);
		registerBlock("clovers", Trifogli::new, ingredient(Blocks.PINK_PETALS), NAT);
		registerBlock("flowering_vines", RampicantiFioriti::new, ingredient(Blocks.VINE), NAT);
		FireBlock fuoco = (FireBlock) Blocks.FIRE;
		fuoco.setFlammable(BuiltInRegistries.BLOCK.getValue(Names.id("thatch")), 60, 20);
		fuoco.setFlammable(BuiltInRegistries.BLOCK.getValue(Names.id("thatch_stairs")), 60, 20);
		fuoco.setFlammable(BuiltInRegistries.BLOCK.getValue(Names.id("thatch_slab")), 60, 20);
		fuoco.setFlammable(BuiltInRegistries.BLOCK.getValue(Names.id("thatch_wall")), 60, 20);
		fuoco.setFlammable(BuiltInRegistries.BLOCK.getValue(Names.id("flowering_vines")), 15, 100);
		fuoco.setFlammable(BuiltInRegistries.BLOCK.getValue(Names.id("clovers")), 60, 100);
		compostabili();
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(out -> {
			out.getDisplayStacks().removeIf(st -> st.is(net.minecraft.world.item.Items.HONEY_BOTTLE));
			out.getSearchTabStacks().removeIf(st -> st.is(net.minecraft.world.item.Items.HONEY_BOTTLE));
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(out -> TAB.forEach(out::accept));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(out -> NAT.forEach(out::accept));
	}

	/** Trifogli: con la farina d'ossa si infittiscono (fino a 4), poi ne fanno cadere un mazzetto. */
	public static class Trifogli extends LeafLitterBlock implements net.minecraft.world.level.block.BonemealableBlock {
		public Trifogli(BlockBehaviour.Properties p) {
			super(p);
		}

		@Override
		public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader l, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return true;
		}

		@Override
		public boolean isBonemealSuccess(net.minecraft.world.level.Level l, net.minecraft.util.RandomSource r, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return true;
		}

		@Override
		public void performBonemeal(net.minecraft.server.level.ServerLevel l, net.minecraft.util.RandomSource r, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			var a = net.minecraft.world.level.block.state.properties.BlockStateProperties.SEGMENT_AMOUNT;
			if (s.hasProperty(a) && s.getValue(a) < 4) l.setBlock(pos, s.setValue(a, s.getValue(a) + 1), 2);
			else Block.popResource(l, pos, new net.minecraft.world.item.ItemStack(this));
		}
	}

	/** Rampicanti fioriti: con la farina d'ossa scendono di un blocco. */
	public static class RampicantiFioriti extends VineBlock implements net.minecraft.world.level.block.BonemealableBlock {
		public RampicantiFioriti(BlockBehaviour.Properties p) {
			super(p);
		}

		@Override
		public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader l, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return true;
		}

		@Override
		public boolean isBonemealSuccess(net.minecraft.world.level.Level l, net.minecraft.util.RandomSource r, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			return true;
		}

		@Override
		public void performBonemeal(net.minecraft.server.level.ServerLevel l, net.minecraft.util.RandomSource r, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.BonemealSource src) {
			net.minecraft.core.BlockPos p = pos.below();
			while (l.getBlockState(p).is(this) && p.getY() > pos.getY() - 16) p = p.below();
			net.minecraft.world.level.block.state.BlockState giu = s.setValue(UP, false);
			if (l.getBlockState(p).isAir() && giu.canSurvive(l, p)) l.setBlock(p, giu, 2);
			else Block.popResource(l, pos, new net.minecraft.world.item.ItemStack(this));
		}
	}
}

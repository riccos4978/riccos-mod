package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class RiccosMod implements ModInitializer {
	public static final String MOD_ID = "riccos";

	public static Block CANDELABRO;
	public static Block CESPUGLIO_MIRTILLI;
	public static Item MIRTILLI, FRAGOLE;
	public static Block CESPUGLIO_FRAGOLE;
	public static Block CROSTATA_ZUCCA;
	public static Block BARATTOLO_MIELE;
	public static Item BARATTOLO_MIELE_ITEM;
	public static Block MODELLO_CORNICE;
	public static Block PILA_LIBRI;
	public static net.minecraft.world.level.block.entity.BlockEntityType<BookPileBlockEntity> PILA_LIBRI_BE;
	public static Block FORNO;
	public static Item FORNO_ITEM;
	public static net.minecraft.world.level.block.entity.BlockEntityType<KilnBlockEntity> FORNO_BE;
	public static net.minecraft.world.inventory.MenuType<KilnMenu> FORNO_MENU;
	public static net.minecraft.world.item.crafting.RecipeType<KilnRecipe> COTTURA;
	public static net.minecraft.world.item.crafting.RecipeBookCategory COTTURA_BLOCCHI;
	public static net.minecraft.world.item.crafting.RecipeBookCategory COTTURA_VARIE;
	public static CookingBook COTTURA_TUTTO;
	public static final ResourceKey<net.minecraft.world.item.crafting.RecipePropertySet> COTTURA_INPUT =
		ResourceKey.create(net.minecraft.world.item.crafting.RecipePropertySet.TYPE_KEY, Names.id("cottura_input"));
	public static Block TORNIO;
	public static net.minecraft.world.inventory.MenuType<PotteryWheelMenu> TORNIO_MENU;
	public static EntityType<SpectralFrame> CORNICE;
	public static EntityType<SpectralFrame> CORNICE_LUMINOSA;
	public static Item CORNICE_ITEM;
	public static Item CORNICE_LUMINOSA_ITEM;
	public static final String[] MARMELLATE = {"mirtilli", "bacche", "bacche_luminose", "mele", "zucca", "chorus", "fragole", "fichi"};
	public static final String[] CORONE = {"rame", "ferro", "oro", "diamante", "netherite"};

	public static final String[] TORTE = {"bacche", "mirtilli", "cioccolato", "biscotto", "bacche_luminose", "fragole"};
	public static final String[] BARILI = {"mele", "carote", "patate", "barbabietole", "bacche", "mirtilli", "pesci",
		"merluzzo", "salmone", "pesce_palla", "tropicali_arancioni", "carbone", "polvere_da_sparo"};
	public static final String[] COLORI_VASI = Colori.SCHEDA;
	public static final String[] COCCI = {"corona", "sole", "girasole", "allium", "zucca", "acacia", "fiore_di_spora", "lilla",
		"campana", "ancora", "stella", "chiave", "smeraldo",
		"rana", "conchiglia", "anfora", "bussola", "lanterna", "vette", "libro", "scudo", "occhio", "chorus"};
	public static final String[] CROSTATE = {"bacche", "mirtilli", "bacche_luminose", "zucca", "chorus", "fragole"};

	private static ResourceKey<Block> bk(Identifier i) {
		return ResourceKey.create(Registries.BLOCK, i);
	}

	/** Le cose fatte con le bacche luminose fanno un po' di luce. */
	private static BlockBehaviour.Properties luce(BlockBehaviour.Properties p, String gusto) {
		return gusto.equals("bacche_luminose") ? p.lightLevel(s -> 7) : p;
	}

	private static EntityType<SpectralFrame> cornice(String nome) {
		Identifier i = id(nome);
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, i,
			EntityType.Builder.<SpectralFrame>of(SpectralFrame::new, MobCategory.MISC).noLootTable()
				.sized(0.5F, 0.5F).eyeHeight(0.0F).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE)
				.build(ResourceKey.create(Registries.ENTITY_TYPE, i)));
	}

	private static ResourceKey<Item> ik(Identifier i) {
		return ResourceKey.create(Registries.ITEM, i);
	}

	private static Identifier id(String path) {
		return Names.id(path);
	}

	@Override
	public void onInitialize() {
		Config.carica();
		Checks.register();
		ChestSorting.register();
		Cauldrons.register();
		Paintings.register();
		EndHarbor.register();
		EndRuins.register();
		Burrows.register();
		java.util.List<String> nomiL = new java.util.ArrayList<>(java.util.List.of("candelabro"));
		for (String c : Colori.SCHEDA) nomiL.add("candelabro_" + c);
		String[] nomi = nomiL.toArray(new String[0]);
		List<Item> items = new ArrayList<>();
		for (String nome : nomi) {
			Identifier cid = id(nome);
			Block block = Registry.register(BuiltInRegistries.BLOCK, cid,
				new CandelabraBlock(BlockBehaviour.Properties.of()
					.setId(ResourceKey.create(Registries.BLOCK, cid))
					.strength(1.0f)
					.noOcclusion()
					.lightLevel(s -> s.getValue(CandelabraBlock.LIT) ? 12 : 0)));
			if (nome.equals("candelabro")) CANDELABRO = block;
			items.add(Registry.register(BuiltInRegistries.ITEM, cid,
				new BlockItem(block, new Item.Properties()
					.setId(ResourceKey.create(Registries.ITEM, cid))
					.useBlockDescriptionPrefix())));
		}
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(out -> items.forEach(out::accept));

		// Cespuglio di mirtilli + mirtilli (i mirtilli si piantano e fanno nascere il cespuglio)
		Identifier cesp = id("cespuglio_mirtilli");
		CESPUGLIO_MIRTILLI = Registry.register(BuiltInRegistries.BLOCK, cesp,
			new BlueberryBushBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH).setId(bk(cesp))));
		Identifier mid = id("mirtilli");
		MIRTILLI = Registry.register(BuiltInRegistries.ITEM, mid,
			new BlockItem(CESPUGLIO_MIRTILLI, new Item.Properties().setId(ik(mid)).food(Foods.SWEET_BERRIES).useItemDescriptionPrefix()));

		// Piantina di fragole + fragole (le fragole si piantano)
		Identifier cfr = id("cespuglio_fragole");
		CESPUGLIO_FRAGOLE = Registry.register(BuiltInRegistries.BLOCK, cfr,
			new StrawberryBushBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH).setId(bk(cfr))));
		Identifier frid = id("fragole");
		FRAGOLE = Registry.register(BuiltInRegistries.ITEM, frid,
			new BlockItem(CESPUGLIO_FRAGOLE, new Item.Properties().setId(ik(frid)).food(Foods.SWEET_BERRIES).useItemDescriptionPrefix()));

		List<Item> food = new ArrayList<>();
		food.add(MIRTILLI);
		food.add(FRAGOLE);
		for (String t : TORTE) {
			Identifier tid = id("torta_" + t);
			Block b = Registry.register(BuiltInRegistries.BLOCK, tid,
				new LayerCakeBlock(luce(BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE).setId(bk(tid)), t)));
			food.add(Registry.register(BuiltInRegistries.ITEM, tid,
				new BlockItem(b, new Item.Properties().setId(ik(tid)).stacksTo(1).useBlockDescriptionPrefix())));
		}
		for (String c : CROSTATE) {
			Identifier cid2 = id("crostata_" + c);
			Block b = Registry.register(BuiltInRegistries.BLOCK, cid2,
				new TartBlock(luce(BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE).setId(bk(cid2)), c)));
			// la crostata di zucca non ha un item suo: si piazza con la torta di zucca vanilla
			if (c.equals("zucca")) { CROSTATA_ZUCCA = b; continue; }
			food.add(Registry.register(BuiltInRegistries.ITEM, cid2,
				new BlockItem(b, new Item.Properties().setId(ik(cid2)).stacksTo(1).useBlockDescriptionPrefix())));
		}
		// Teschio con candela
		Identifier tid2 = id("teschio_candela");
		Block teschio = Registry.register(BuiltInRegistries.BLOCK, tid2,
			new SkullCandleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SKELETON_SKULL).setId(bk(tid2))
				.noOcclusion().lightLevel(st -> st.getValue(SkullCandleBlock.LIT) ? 10 : 0)));
		Identifier tmuro = id("teschio_candela_muro");
		Block teschioMuro = Registry.register(BuiltInRegistries.BLOCK, tmuro,
			new SkullCandleWallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SKELETON_WALL_SKULL).setId(bk(tmuro))
				.noOcclusion().lightLevel(st -> st.getValue(CandelabraBlock.LIT) ? 10 : 0)));
		Item teschioItem = Registry.register(BuiltInRegistries.ITEM, tid2,
			new StandingAndWallBlockItem(teschio, teschioMuro, Direction.DOWN, new Item.Properties().setId(ik(tid2)).useBlockDescriptionPrefix()));

		// Barili veri (si aprono e tengono la roba), con sopra il contenuto
		List<Item> barili = new ArrayList<>();
		for (String b : BARILI) {
			Identifier bid = id("barile_" + b);
			Block registerBlock = Registry.register(BuiltInRegistries.BLOCK, bid,
				new BarrelBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL).setId(bk(bid))));
			((FabricBlockEntityType) BlockEntityTypes.BARREL).addValidBlock(registerBlock);
			Item bi = Registry.register(BuiltInRegistries.ITEM, bid,
				new BlockItem(registerBlock, new Item.Properties().setId(ik(bid)).useBlockDescriptionPrefix()));
			// bacche e mirtilli: sostituiti dalle casse, restano solo per i mondi vecchi
			if (!b.equals("bacche") && !b.equals("mirtilli")) barili.add(bi);
		}
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(out -> {
			out.accept(teschioItem);
			barili.forEach(out::accept);
		});

		// Barattoli di vetro: marmellate (si mangiano, lasciano la bottiglia), biscotti, miele (bottiglia vanilla)
		List<Item> barattoli = new ArrayList<>();

		Identifier bisc = id("barattolo_biscotti");
		Item[] tieniB = new Item[1];
		Block bb = Registry.register(BuiltInRegistries.BLOCK, bisc,
			new JarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT).noOcclusion().instabreak().setId(bk(bisc)), () -> tieniB[0]));
		tieniB[0] = Registry.register(BuiltInRegistries.ITEM, bisc,
			new BlockItem(bb, new Item.Properties().setId(ik(bisc)).stacksTo(16).useBlockDescriptionPrefix()));
		barattoli.add(tieniB[0]);
		Identifier miele = id("barattolo_miele");
		BARATTOLO_MIELE = Registry.register(BuiltInRegistries.BLOCK, miele,
			new JarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT).noOcclusion().instabreak().setId(bk(miele)), () -> BARATTOLO_MIELE_ITEM));


		// Corone: elmi veri con la texture della corona
		ArmorMaterial[] base = {ArmorMaterials.COPPER, ArmorMaterials.IRON, ArmorMaterials.GOLD, ArmorMaterials.DIAMOND, ArmorMaterials.NETHERITE};
		List<Item> corone = new ArrayList<>();
		for (int i = 0; i < CORONE.length; i++) {
			ArmorMaterial a = base[i];
			Identifier cor = id("corona_" + CORONE[i]);
			ArmorMaterial mat = new ArmorMaterial(a.durability(), a.defense(), a.enchantmentValue(), a.equipSound(), a.toughness(),
				a.knockbackResistance(), a.repairIngredient(), ResourceKey.create(EquipmentAssets.ROOT_ID, cor));
			Item.Properties props = new Item.Properties().setId(ik(cor)).humanoidArmor(mat, ArmorType.HELMET);
			if (CORONE[i].equals("netherite")) props = props.fireResistant();
			corone.add(Registry.register(BuiltInRegistries.ITEM, cor, new Item(props)));
		}
		Identifier mc = id("modello_corona");
		Item modello = Registry.register(BuiltInRegistries.ITEM, mc, new Item(new Item.Properties().setId(ik(mc))));
		Identifier cp = id("cappello_paglia");
		Item mushroomCap = Registry.register(BuiltInRegistries.ITEM, cp, new Item(new Item.Properties().setId(ik(cp)).stacksTo(1)
			.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER)
				.setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, cp)).build())));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(out -> {
			corone.forEach(out::accept);
			out.accept(mushroomCap);
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(out -> out.accept(modello));

		// Cornici spettrali (membrana di phantom): spariscono quando ci metti un oggetto
		Identifier mcor = id("modello_cornice");
		MODELLO_CORNICE = Registry.register(BuiltInRegistries.BLOCK, mcor,
			new FrameModelBlock(BlockBehaviour.Properties.of().noOcclusion().setId(bk(mcor))));
		CORNICE = cornice("cornice_spettrale");
		CORNICE_LUMINOSA = cornice("cornice_spettrale_luminosa");
		Identifier ci1 = id("cornice_spettrale"), ci2 = id("cornice_spettrale_luminosa");
		CORNICE_ITEM = Registry.register(BuiltInRegistries.ITEM, ci1, new FrameItem(new Item.Properties().setId(ik(ci1)), () -> CORNICE));
		CORNICE_LUMINOSA_ITEM = Registry.register(BuiltInRegistries.ITEM, ci2, new FrameItem(new Item.Properties().setId(ik(ci2)), () -> CORNICE_LUMINOSA));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(out -> {
			out.accept(CORNICE_ITEM);
			out.accept(CORNICE_LUMINOSA_ITEM);
		});

		// Pile di libri: si craftano con 1-5 libri e tengono i colori di ciascuno
		Identifier pila = id("pila_libri");
		PILA_LIBRI = Registry.register(BuiltInRegistries.BLOCK, pila,
			new BookPileBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BOOKSHELF).strength(0.3f).noOcclusion().noLootTable().setId(bk(pila))));
		PILA_LIBRI_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, pila,
			new net.minecraft.world.level.block.entity.BlockEntityType<>(BookPileBlockEntity::new, java.util.Set.of(PILA_LIBRI)));
		// Vases decorativi nei 16 colori della terracotta: ogni colore è un blocco a sé
		List<Item> vasi = new ArrayList<>();
		for (String c : COLORI_VASI) {
			Identifier vid = id("vaso_" + c);
			Block v = Registry.register(BuiltInRegistries.BLOCK, vid,
				new VaseBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT).noOcclusion().setId(bk(vid))));
			((FabricBlockEntityType) BlockEntityTypes.DECORATED_POT).addValidBlock(v);
			vasi.add(Registry.register(BuiltInRegistries.ITEM, vid,
				new BlockItem(v, new Item.Properties().setId(ik(vid)).useBlockDescriptionPrefix()
				.component(DataComponents.POT_DECORATIONS, net.minecraft.world.level.block.entity.PotDecorations.EMPTY))));
		}
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(out -> vasi.forEach(out::accept));

		// I libri scritti non luccicano (prima lo faceva il datapack)
		net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(ctx ->
			ctx.modify(Items.WRITTEN_BOOK, b -> b.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false)));
		// vasi decorati a 64 (quelli con i cocci restano a 1, vedi ItemStackMixin)
		if (Config.vasiA64) net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(ctx ->
			ctx.modify(Items.DECORATED_POT, b -> b.set(DataComponents.MAX_STACK_SIZE, 64)
				.set(DataComponents.POT_DECORATIONS, net.minecraft.world.level.block.entity.PotDecorations.EMPTY)));

		// I cespugli di mirtilli nascono negli stessi biomi di quelli di bacche dolci, con la stessa frequenza
		for (String k : new String[]{"common", "rare"}) {
			ResourceKey<PlacedFeature> vanilla = ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath("minecraft", "patch_berry_" + k));
			if (Config.mirtilliNelMondo) BiomeModifications.addFeature(ctx -> ctx.hasPlacedFeature(vanilla), GenerationStep.Decoration.VEGETAL_DECORATION,
				ResourceKey.create(Registries.PLACED_FEATURE, id("patch_mirtilli_" + k)));
		}

		// Fragole selvatiche nei boschi e nei prati
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.FOREST, net.minecraft.world.level.biome.Biomes.FLOWER_FOREST,
			net.minecraft.world.level.biome.Biomes.BIRCH_FOREST, net.minecraft.world.level.biome.Biomes.OLD_GROWTH_BIRCH_FOREST, net.minecraft.world.level.biome.Biomes.MEADOW),
			GenerationStep.Decoration.VEGETAL_DECORATION, ResourceKey.create(Registries.PLACED_FEATURE, id("patch_fragole_common")));

		// Forno da vasaio: cuoce al doppio, ma solo blocchi (niente minerali né cibo)
		Identifier cott = id("cottura");
		COTTURA = Registry.register(BuiltInRegistries.RECIPE_TYPE, cott, new net.minecraft.world.item.crafting.RecipeType<KilnRecipe>() {
			@Override
			public String toString() {
				return "riccos:cottura";
			}
		});
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, cott, KilnRecipe.SERIALIZER);
		COTTURA_BLOCCHI = Registry.register(BuiltInRegistries.RECIPE_BOOK_CATEGORY, id("cottura_blocchi"), new net.minecraft.world.item.crafting.RecipeBookCategory());
		COTTURA_VARIE = Registry.register(BuiltInRegistries.RECIPE_BOOK_CATEGORY, id("cottura_varie"), new net.minecraft.world.item.crafting.RecipeBookCategory());
		COTTURA_TUTTO = new CookingBook(COTTURA_BLOCCHI, COTTURA_VARIE);
		Identifier fid = id("forno_vasaio");
		FORNO = Registry.register(BuiltInRegistries.BLOCK, fid,
			new KilnBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BLAST_FURNACE).setId(bk(fid))));
		FORNO_ITEM = Registry.register(BuiltInRegistries.ITEM, fid,
			new BlockItem(FORNO, new Item.Properties().setId(ik(fid)).useBlockDescriptionPrefix()));
		FORNO_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, fid,
			new net.minecraft.world.level.block.entity.BlockEntityType<>(KilnBlockEntity::new, java.util.Set.of(FORNO)));
		FORNO_MENU = Registry.register(BuiltInRegistries.MENU, fid,
			new net.minecraft.world.inventory.MenuType<>(KilnMenu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));

		// Tornio del vasaio: cambia facce e colore dei vasi
		Identifier tor = id("tornio");
		TORNIO = Registry.register(BuiltInRegistries.BLOCK, tor,
			new PotteryWheelBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MUD_BRICKS).noOcclusion().setId(bk(tor))));
		Item tornioItem = Registry.register(BuiltInRegistries.ITEM, tor,
			new BlockItem(TORNIO, new Item.Properties().setId(ik(tor)).useBlockDescriptionPrefix()));
		TORNIO_MENU = Registry.register(BuiltInRegistries.MENU, tor,
			new net.minecraft.world.inventory.MenuType<>(PotteryWheelMenu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(out -> {
			out.accept(FORNO_ITEM);
			out.accept(tornioItem);
		});

		// Cocci nuovi: si trovano con l'archeologia, funzionano su vasi normali e colorati
		List<Item> cocci = new ArrayList<>();
		for (String c : COCCI) {
			Identifier sid = id(c + "_pottery_sherd");
			cocci.add(Registry.register(BuiltInRegistries.ITEM, sid, new Item(new Item.Properties().setId(ik(sid))
				.rarity(net.minecraft.world.item.Rarity.UNCOMMON)
				.potPattern(ResourceKey.create(Registries.DECORATED_POT_PATTERN, id(c))))));
		}
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(out -> cocci.forEach(out::accept));

		// Cocci crudi: coccio + blocco d'argilla = 2 crudi, che cotti nel forno da vasaio tornano cocci veri
		String[] vanilla = {"angler", "archer", "arms_up", "blade", "brewer", "burn", "danger", "explorer", "flow", "friend", "guster",
			"heart", "heartbreak", "howl", "miner", "mourner", "plenty", "prize", "scrape", "sheaf", "shelter", "skull", "snort"};
		List<Item> crudi = new ArrayList<>();
		List<Identifier> sorgenti = new ArrayList<>();
		for (String v : vanilla) sorgenti.add(Identifier.withDefaultNamespace(v + "_pottery_sherd"));
		for (String c : COCCI) sorgenti.add(id(c + "_pottery_sherd"));
		for (Identifier src : sorgenti) {
			Item coccio = BuiltInRegistries.ITEM.getValue(src);
			String nome = Names.percorso(src).replace("_pottery_sherd", "");
			Identifier cid = id(nome + "_coccio_crudo");
			crudi.add(Registry.register(BuiltInRegistries.ITEM, cid, new RawSherd(new Item.Properties().setId(ik(cid)), coccio)));
		}
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(out -> crudi.forEach(out::accept));

		Colori.register();
		ColoriEstesi.collega();
		Woods.register();
		Palm.register();
		Olive.register();
		PricklyPear.register();
		Geodes.register();
		GeodeShapes.register();
		GemStones.register();
		NewTrees.register();
		EndPlants.register();
		SoulGrassAndBarnacles.register();
		Vegetation.register();
		GlowingArmor.register();
		CharredWood.register();
		Canvas.register();
		Lumber.register();
		Vases2.register();
		Mud.register();
		Stones.register();
		Nature2.register();
		SuspiciousBlocks.register();
		Mushrooms.register();
		Nature3.register();
		Farm.register();
		ToolHelpers.register();
		RandomVases.register();
		Twigs.register();
		ColoredFrames.register();
		SmallPiles.register();
		Amber.register();
		MissingVariants.register();
		HollowLogs.register();
		Boats.register();
		Building.register();
		Nature.register();
		Flowers.register();
		Decorations.register();
		Kitchen.register();
		Kitchen2.register();
		Bottles.register();
		Shutters.register();
		Jams.register();
		Salt.register();
		Honey.register();
		Kitchen3.register();
		Api.register();
		Laghi.register();
		Fiumi.register();
		FiumiMod.register();
		MappaRumore.register();
		Tempo.register();
		Cascate.register();
		ErbaValli.register();
		Paesaggio.register();
		Treni.register();
		Binari.register();
		VillageDecor.register();
		Spugne.register();
		Zucche.register();
		Ugello.register();
		FerroBattuto.register();
		Tavolozza.register();
		Kitchen4.register();
		Seabed.register();
		Laguna.register();
		Mari.register();
		Starfish.register();
		Molluschi.register();
		Librerie.register();
		NewFlowers.register();
		Trowel.register();
		BuildersBag.register();
		ToolBelt.register();
		Connessioni.register();
		Metro.register();
		FD.register();
		FD2.register();
		FD3.register();
		for (String c : new String[] {"crate_of_berries", "crate_of_blueberries", "crate_of_strawberries", "sunflower_crate"}) {
			Identifier cid = id(c);
			Block cb = Registry.register(BuiltInRegistries.BLOCK, cid, new net.minecraft.world.level.block.RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).setId(bk(cid))));
			Item ci = Registry.register(BuiltInRegistries.ITEM, cid, new BlockItem(cb, new Item.Properties().setId(ik(cid)).useBlockDescriptionPrefix()));
			CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(out -> out.accept(ci));
		}

		// Giro dell'argilla: vaso crudo (4 palline a rombo) e mattone crudo (2 palline), da cuocere
		Identifier vcid = id("vaso_crudo");
		Block vasoCrudo = Registry.register(BuiltInRegistries.BLOCK, vcid, new RawVaseBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CLAY).noOcclusion().setId(bk(vcid))));
		Item vasoCrudoItem = Registry.register(BuiltInRegistries.ITEM, vcid, new BlockItem(vasoCrudo, new Item.Properties().setId(ik(vcid)).useBlockDescriptionPrefix()));
		Identifier mcid = id("mattone_crudo");
		Item mattoneCrudo = Registry.register(BuiltInRegistries.ITEM, mcid, new Item(new Item.Properties().setId(ik(mcid))));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(out -> { out.accept(vasoCrudoItem); out.accept(mattoneCrudo); });

		// Vases da fiori colorati: piazzano il vaso da fiori vanilla con la proprietà "colore"
		List<Item> vasiFiori = new ArrayList<>();
		for (int ci = 0; ci < Colori.ORDINE.length; ci++) {
			Identifier fid2 = id("vaso_fiori_" + Colori.ORDINE[ci]);
			Item it = Registry.register(BuiltInRegistries.ITEM, fid2, new FlowerPotItem(new Item.Properties().setId(ik(fid2)), ci + 1));
			FlowerPots.ITEM[ci] = it;
			vasiFiori.add(it);
		}
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(out -> vasiFiori.forEach(out::accept));

		// Vasaio: villager nuovo, lavora al tornio, vende vasi colorati e cocci
		ResourceKey<net.minecraft.world.entity.ai.village.poi.PoiType> poiVasaio =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, id("vasaio"));
		java.util.Set<net.minecraft.world.level.block.state.BlockState> statiTornio =
			java.util.Set.copyOf(TORNIO.getStateDefinition().getPossibleStates());
		net.minecraft.core.Holder<net.minecraft.world.entity.ai.village.poi.PoiType> poiHolder = Registry.registerForHolder(
			BuiltInRegistries.POINT_OF_INTEREST_TYPE, poiVasaio, new net.minecraft.world.entity.ai.village.poi.PoiType(statiTornio, 1, 1));
		net.minecraft.world.entity.ai.village.poi.PoiTypes.registerBlockStates(poiHolder, statiTornio);
		it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<ResourceKey<net.minecraft.world.item.trading.TradeSet>> scambi =
			new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>();
		for (int liv = 1; liv <= 5; liv++) scambi.put(liv, ResourceKey.create(Registries.TRADE_SET, id("vasaio/level_" + liv)));
		Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, id("vasaio"), new net.minecraft.world.entity.npc.villager.VillagerProfession(
			net.minecraft.network.chat.Component.translatable("entity.riccos.villager.vasaio"),
			h -> h.is(poiVasaio), h -> h.is(poiVasaio),
			com.google.common.collect.ImmutableSet.of(), com.google.common.collect.ImmutableSet.of(),
			SoundEvents.VILLAGER_WORK_MASON, scambi));

		food.addAll(barattoli);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(out -> food.forEach(out::accept));
		Building.schedaCreativo();
	}
}

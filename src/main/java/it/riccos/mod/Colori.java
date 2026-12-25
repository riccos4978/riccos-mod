package it.riccos.mod;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.GlazedTerracottaBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.BannerItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * I colori della mod: i 16 vanilla più quelli nuovi (bordeaux, corallo, salvia, ocra, lilla, acqua marina, verde bosco, crema, turchese, malva).
 * L'ordine di {@link #ORDINE} è quello degli id vanilla (DyeColor.getId) con i nuovi in fondo: serve alle proprietà
 * "colore" (vasi da fiori, cornici), dove 1 = bianco ... 16 = nero, 17 = bordeaux ... 26 = malva.
 * Per i colori nuovi i blocchi "vanilla" (lana, cemento, terracotta, vetro, candele...) sono della mod.
 */
public final class Colori {
	public static final String[] VANILLA = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
		"light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
	public static final String[] NUOVI = ColoriDati.NOMI;
	public static final String[] ORDINE;
	/** Tutti i colori nell'ordine della scheda creativa: i nuovi accanto al colore vanilla più vicino. */
	public static final String[] SCHEDA = {"white", "cream", "light_gray", "gray", "black", "brown", "ochre", "red", "bordeaux", "orange", "coral", "yellow",
		"lime", "green", "forest", "sage", "cyan", "teal", "aquamarine", "light_blue", "blue", "purple", "lilac", "magenta", "pink", "mauve"};

	static {
		ORDINE = new String[VANILLA.length + NUOVI.length];
		System.arraycopy(VANILLA, 0, ORDINE, 0, VANILLA.length);
		System.arraycopy(NUOVI, 0, ORDINE, VANILLA.length, NUOVI.length);
	}

	private Colori() {
	}

	public static boolean vanilla(String c) {
		for (String v : VANILLA) if (v.equals(c)) return true;
		return false;
	}

	/** Posizione del colore in ORDINE (0..19), -1 se non è un colore. */
	public static int indice(String c) {
		for (int i = 0; i < ORDINE.length; i++) if (ORDINE[i].equals(c)) return i;
		return -1;
	}

	/** Il blocco colorato "vanilla" (lana, cemento, terracotta...): di Minecraft per i 16 colori, della mod per i nuovi. */
	public static Block blocco(String c, String suffisso) {
		Identifier i = vanilla(c) ? Identifier.withDefaultNamespace(c + suffisso) : Names.id(c + suffisso);
		return BuiltInRegistries.BLOCK.getValue(i);
	}

	static Block registra(String n, java.util.function.Function<BlockBehaviour.Properties, Block> f, Block base) {
		Identifier i = Names.id(n);
		Block b = Registry.register(BuiltInRegistries.BLOCK, i, f.apply(BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, i))));
		Registry.register(BuiltInRegistries.ITEM, i, new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).useBlockDescriptionPrefix()));
		return b;
	}

	static Block v(String n) {
		return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(n));
	}

	/** I blocchi di base e i coloranti dei 4 colori nuovi: vanno registrati prima di tutto quello che li colora. */
	static final java.util.Set<String> SENZA_SMALTATA = java.util.Set.of("forest");

	public static void register() {
		for (String c : NUOVI) {
			Identifier di = Names.id(c + "_dye");
			DyeColor dc = DyeColor.byName(c, null);
			Registry.register(BuiltInRegistries.ITEM, di, new DyeItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, di)).component(DataComponents.DYE, dc)));
			Block lana = registra(c + "_wool", Block::new, v("white_wool"));
			registra(c + "_wool_slab", net.minecraft.world.level.block.SlabBlock::new, v("white_wool"));
			registra(c + "_wool_stairs", p -> new net.minecraft.world.level.block.StairBlock(lana.defaultBlockState(), p) {}, v("white_wool"));
			// tappeto: si mette anche sui lama, con la texture entity/equipment/llama_body/<colore>.png
			Identifier ti0 = Names.id(c + "_carpet");
			Block tappeto = Registry.register(BuiltInRegistries.BLOCK, ti0, new WoolCarpetBlock(dc, BlockBehaviour.Properties.ofFullCopy(v("white_carpet")).setId(ResourceKey.create(Registries.BLOCK, ti0))));
			Registry.register(BuiltInRegistries.ITEM, ti0, new BlockItem(tappeto, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ti0))
				.component(DataComponents.EQUIPPABLE, net.minecraft.world.item.equipment.Equippable.llamaSwag(dc)).useBlockDescriptionPrefix()));
			Block cemento = registra(c + "_concrete", Block::new, v("white_concrete"));
			registra(c + "_concrete_slab", net.minecraft.world.level.block.SlabBlock::new, v("white_concrete"));
			registra(c + "_concrete_stairs", p -> new net.minecraft.world.level.block.StairBlock(cemento.defaultBlockState(), p) {}, v("white_concrete"));
			registra(c + "_concrete_powder", p -> new ConcretePowderBlock(cemento, p), v("white_concrete_powder"));
			registra(c + "_terracotta", Block::new, v("white_terracotta"));
			// la smaltata verde bosco non c'è ancora: Riccardo deve scegliere il disegno
			if (!SENZA_SMALTATA.contains(c)) registra(c + "_glazed_terracotta", GlazedTerracottaBlock::new, v("white_glazed_terracotta"));
			registra(c + "_stained_glass", p -> new StainedGlassBlock(dc, p), v("white_stained_glass"));
			registra(c + "_stained_glass_pane", p -> new StainedGlassPaneBlock(dc, p), v("white_stained_glass_pane"));
			Block candela = registra(c + "_candle", CandleBlock::new, v("white_candle"));
			Identifier bi = Names.id(c + "_banner"), wi = Names.id(c + "_wall_banner");
			Block banner = Registry.register(BuiltInRegistries.BLOCK, bi, new BannerBlock(dc, BlockBehaviour.Properties.ofFullCopy(v("white_banner")).setId(ResourceKey.create(Registries.BLOCK, bi))));
			Block wall = Registry.register(BuiltInRegistries.BLOCK, wi, new WallBannerBlock(dc, BlockBehaviour.Properties.ofFullCopy(v("white_wall_banner"))
				.overrideLootTable(banner.getLootTable()).overrideDescription(banner.getDescriptionId()).setId(ResourceKey.create(Registries.BLOCK, wi))));
			Registry.register(BuiltInRegistries.ITEM, bi, new BannerItem(banner, wall, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, bi))
				.stacksTo(16).component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).useBlockDescriptionPrefix()));
			net.minecraft.world.level.block.entity.BlockEntityTypes.BANNER.addValidBlock(banner);
			net.minecraft.world.level.block.entity.BlockEntityTypes.BANNER.addValidBlock(wall);
			// finimenti del ghast felice
			Identifier fi = Names.id(c + "_harness");
			Registry.register(BuiltInRegistries.ITEM, fi, new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, fi)).stacksTo(1)
				.delayedComponent(DataComponents.EQUIPPABLE, ctx -> net.minecraft.world.item.equipment.Equippable.harness(ctx, dc))));
			// bundle e cuscino
			Identifier bu = Names.id(c + "_bundle");
			Registry.register(BuiltInRegistries.ITEM, bu, new net.minecraft.world.item.BundleItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, bu)).stacksTo(1)
				.component(DataComponents.BUNDLE_CONTENTS, net.minecraft.world.item.component.BundleContents.EMPTY)));
			Identifier cu = Names.id(c + "_cushion");
			Registry.register(BuiltInRegistries.ITEM, cu, new net.minecraft.world.item.CushionItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, cu)).stacksTo(16)
				.component(DataComponents.CUSHION_COLOR, dc)));
			// letto, scatola di shulker, torta con candela
			Identifier li = Names.id(c + "_bed");
			Block letto = Registry.register(BuiltInRegistries.BLOCK, li, new net.minecraft.world.level.block.BedBlock(dc, BlockBehaviour.Properties.ofFullCopy(v("white_bed")).setId(ResourceKey.create(Registries.BLOCK, li))));
			Registry.register(BuiltInRegistries.ITEM, li, new BlockItem(letto, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, li)).stacksTo(1).useBlockDescriptionPrefix()));
			Identifier si = Names.id(c + "_shulker_box");
			Block shulker = Registry.register(BuiltInRegistries.BLOCK, si, new net.minecraft.world.level.block.ShulkerBoxBlock(dc, BlockBehaviour.Properties.ofFullCopy(v("white_shulker_box")).setId(ResourceKey.create(Registries.BLOCK, si))));
			Registry.register(BuiltInRegistries.ITEM, si, new BlockItem(shulker, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, si)).stacksTo(1)
				.component(DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.EMPTY).useBlockDescriptionPrefix()));
			net.minecraft.world.level.block.entity.BlockEntityTypes.SHULKER_BOX.addValidBlock(shulker);
			Identifier ti = Names.id(c + "_candle_cake");
			Registry.register(BuiltInRegistries.BLOCK, ti, new net.minecraft.world.level.block.CandleCakeBlock(candela, BlockBehaviour.Properties.ofFullCopy(v("white_candle_cake")).setId(ResourceKey.create(Registries.BLOCK, ti))) {});
		}
	}
}

package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.core.Direction;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.food.Foods;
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
	public static Item MIRTILLI;
	public static Block CROSTATA_ZUCCA;

	public static final String[] TORTE = {"bacche", "mirtilli", "cioccolato", "biscotto", "bacche_luminose"};
	public static final String[] BARILI = {"mele", "carote", "patate", "barbabietole", "bacche", "mirtilli", "pesci",
		"merluzzo", "salmone", "pesce_palla", "tropicali_arancioni", "carbone", "polvere_da_sparo"};
	public static final String[] CROSTATE = {"bacche", "mirtilli", "zucca"};

	private static ResourceKey<Block> bk(Identifier i) {
		return ResourceKey.create(Registries.BLOCK, i);
	}

	private static ResourceKey<Item> ik(Identifier i) {
		return ResourceKey.create(Registries.ITEM, i);
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		String[] nomi = {"candelabro", "candelabro_white", "candelabro_light_gray", "candelabro_gray", "candelabro_black",
			"candelabro_brown", "candelabro_red", "candelabro_orange", "candelabro_yellow", "candelabro_lime", "candelabro_green",
			"candelabro_cyan", "candelabro_light_blue", "candelabro_blue", "candelabro_purple", "candelabro_magenta", "candelabro_pink"};
		List<Item> items = new ArrayList<>();
		for (String nome : nomi) {
			Identifier cid = id(nome);
			Block block = Registry.register(BuiltInRegistries.BLOCK, cid,
				new CandelabroBlock(BlockBehaviour.Properties.of()
					.setId(ResourceKey.create(Registries.BLOCK, cid))
					.strength(1.0f)
					.noOcclusion()
					.lightLevel(s -> s.getValue(CandelabroBlock.LIT) ? 12 : 0)));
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
			new CespuglioMirtilliBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH).setId(bk(cesp))));
		Identifier mid = id("mirtilli");
		MIRTILLI = Registry.register(BuiltInRegistries.ITEM, mid,
			new BlockItem(CESPUGLIO_MIRTILLI, new Item.Properties().setId(ik(mid)).food(Foods.SWEET_BERRIES).useItemDescriptionPrefix()));

		List<Item> cibo = new ArrayList<>();
		cibo.add(MIRTILLI);
		for (String t : TORTE) {
			Identifier tid = id("torta_" + t);
			Block b = Registry.register(BuiltInRegistries.BLOCK, tid,
				new TortaBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE).setId(bk(tid))));
			cibo.add(Registry.register(BuiltInRegistries.ITEM, tid,
				new BlockItem(b, new Item.Properties().setId(ik(tid)).stacksTo(1).useBlockDescriptionPrefix())));
		}
		for (String c : CROSTATE) {
			Identifier cid2 = id("crostata_" + c);
			Block b = Registry.register(BuiltInRegistries.BLOCK, cid2,
				new CrostataBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE).setId(bk(cid2))));
			// la crostata di zucca non ha un item suo: si piazza con la torta di zucca vanilla
			if (c.equals("zucca")) { CROSTATA_ZUCCA = b; continue; }
			cibo.add(Registry.register(BuiltInRegistries.ITEM, cid2,
				new BlockItem(b, new Item.Properties().setId(ik(cid2)).stacksTo(1).useBlockDescriptionPrefix())));
		}
		// Teschio con candela
		Identifier tid2 = id("teschio_candela");
		Block teschio = Registry.register(BuiltInRegistries.BLOCK, tid2,
			new TeschioCandelaBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SKELETON_SKULL).setId(bk(tid2))
				.noOcclusion().lightLevel(st -> st.getValue(TeschioCandelaBlock.LIT) ? 10 : 0)));
		Identifier tmuro = id("teschio_candela_muro");
		Block teschioMuro = Registry.register(BuiltInRegistries.BLOCK, tmuro,
			new TeschioCandelaMuroBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SKELETON_WALL_SKULL).setId(bk(tmuro))
				.noOcclusion().lightLevel(st -> st.getValue(CandelabroBlock.LIT) ? 10 : 0)));
		Item teschioItem = Registry.register(BuiltInRegistries.ITEM, tid2,
			new StandingAndWallBlockItem(teschio, teschioMuro, Direction.DOWN, new Item.Properties().setId(ik(tid2)).useBlockDescriptionPrefix()));

		// Barili veri (si aprono e tengono la roba), con sopra il contenuto
		List<Item> barili = new ArrayList<>();
		for (String b : BARILI) {
			Identifier bid = id("barile_" + b);
			Block blocco = Registry.register(BuiltInRegistries.BLOCK, bid,
				new BarrelBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL).setId(bk(bid))));
			((FabricBlockEntityType) BlockEntityTypes.BARREL).addValidBlock(blocco);
			barili.add(Registry.register(BuiltInRegistries.ITEM, bid,
				new BlockItem(blocco, new Item.Properties().setId(ik(bid)).useBlockDescriptionPrefix())));
		}
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(out -> {
			out.accept(teschioItem);
			barili.forEach(out::accept);
		});

		// I cespugli di mirtilli nascono negli stessi biomi di quelli di bacche dolci, con la stessa frequenza
		for (String k : new String[]{"common", "rare"}) {
			ResourceKey<PlacedFeature> vanilla = ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath("minecraft", "patch_berry_" + k));
			BiomeModifications.addFeature(ctx -> ctx.hasPlacedFeature(vanilla), GenerationStep.Decoration.VEGETAL_DECORATION,
				ResourceKey.create(Registries.PLACED_FEATURE, id("patch_mirtilli_" + k)));
		}

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(out -> cibo.forEach(out::accept));
	}
}

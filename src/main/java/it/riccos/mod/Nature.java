package it.riccos.mod;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** Camomilla, salgemma e sale, generazione di trifogli e rampicanti fioriti. */
public final class Nature {
	private Nature() {
	}

	/** Rampicanti fioriti: si attaccano ai lati di foglie e tronchi (come le liane vanilla). */
	public record Rampicanti() implements Feature {
		public static final MapCodec<Rampicanti> CODEC = MapCodec.unit(new Rampicanti());

		@Override
		public MapCodec<Rampicanti> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator gen, RandomSource r, BlockPos pos) {
			if (!level.isEmptyBlock(pos)) return false;
			Block v = BuiltInRegistries.BLOCK.getValue(Names.id("flowering_vines"));
			for (Direction d : Direction.Plane.HORIZONTAL) {
				BlockPos n = pos.relative(d);
				BlockState ns = level.getBlockState(n);
				if (ns.is(BlockTags.LEAVES) || ns.is(BlockTags.LOGS)) {
					BlockState s = v.defaultBlockState().setValue(VineBlock.getPropertyForFace(d), true);
					int len = 1 + r.nextInt(4);
					BlockPos p = pos;
					for (int i = 0; i < len && level.isEmptyBlock(p); i++) {
						level.setBlock(p, s, 2);
						p = p.below();
					}
					return true;
				}
			}
			return false;
		}
	}

	private static ResourceKey<PlacedFeature> pf(String n) {
		return ResourceKey.create(Registries.PLACED_FEATURE, Names.id(n));
	}

	private static Block registerBlock(String nome, java.util.function.Function<BlockBehaviour.Properties, Block> f, BlockBehaviour.Properties p, java.util.List<Item> tab) {
		Identifier i = Names.id(nome);
		Block b = Registry.register(BuiltInRegistries.BLOCK, i, f.apply(p.setId(ResourceKey.create(Registries.BLOCK, i))));
		tab.add(Registry.register(BuiltInRegistries.ITEM, i, new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).useBlockDescriptionPrefix())));
		return b;
	}

	public static void register() {
		Identifier ci = Names.id("camomilla");
		Block cam = Registry.register(BuiltInRegistries.BLOCK, ci, new Flowers.FioreBonemeal(MobEffects.REGENERATION, 5,
			BlockBehaviour.Properties.ofFullCopy(Blocks.OXEYE_DAISY).setId(ResourceKey.create(Registries.BLOCK, ci))));
		Item camI = Registry.register(BuiltInRegistries.ITEM, ci, new BlockItem(cam, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ci)).useBlockDescriptionPrefix()));
		Identifier si = Names.id("salgemma");
		Block sal = Registry.register(BuiltInRegistries.BLOCK, si, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE)
			.strength(1.5F).requiresCorrectToolForDrops().setId(ResourceKey.create(Registries.BLOCK, si))));
		Item salI = Registry.register(BuiltInRegistries.ITEM, si, new BlockItem(sal, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, si)).useBlockDescriptionPrefix()));
		Identifier sa = Names.id("sale");
		// il sale si piazza come la resina: a terra, sui muri e sul soffitto
		Identifier ss = Names.id("sale_sparso");
		Block sparso = Registry.register(BuiltInRegistries.BLOCK, ss, new net.minecraft.world.level.block.MultifaceBlock(
			BlockBehaviour.Properties.ofFullCopy(Blocks.RESIN_CLUMP).setId(ResourceKey.create(Registries.BLOCK, ss))));
		Item sale = Registry.register(BuiltInRegistries.ITEM, sa, new BlockItem(sparso, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, sa)).useItemDescriptionPrefix()));
		// camomilla nel vaso (anche nei vasi colorati)
		Identifier pc = Names.id("potted_camomilla");
		Registry.register(BuiltInRegistries.BLOCK, pc, new net.minecraft.world.level.block.FlowerPotBlock(cam,
			BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, pc))));
		// blocco di sale (scale, lastre, muretti) e sacco di sale
		java.util.List<Item> saleTab = new java.util.ArrayList<>();
		Block sb = registerBlock("salt_block", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE).requiresCorrectToolForDrops(), saleTab);
		registerBlock("salt_stairs", p -> new net.minecraft.world.level.block.StairBlock(sb.defaultBlockState(), p) {}, BlockBehaviour.Properties.ofFullCopy(sb), saleTab);
		registerBlock("salt_slab", net.minecraft.world.level.block.SlabBlock::new, BlockBehaviour.Properties.ofFullCopy(sb), saleTab);
		registerBlock("salt_wall", net.minecraft.world.level.block.WallBlock::new, BlockBehaviour.Properties.ofFullCopy(sb), saleTab);
		registerBlock("salt_sack", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.HAY_BLOCK), saleTab);
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(out -> saleTab.forEach(out::accept));
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(out -> {
			out.accept(camI);
			out.accept(salI);
		});
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(out -> out.accept(sale));
		net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(camI, b -> b.set(net.minecraft.core.component.DataComponents.COMPOSTABLE,
			new net.minecraft.world.item.component.Compostable(net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COMPOSTABLE_LOW))));

		Registry.register(BuiltInRegistries.FEATURE_TYPE, Names.id("climbers"), Rampicanti.CODEC);

		if (Config.camomillaNelMondo)
			BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Names.id("olive_grove"))),
				GenerationStep.Decoration.VEGETAL_DECORATION, pf("patch_chamomile"));
		// taighe antiche più fitte: 5 alberi in più per chunk oltre ai 10 vanilla
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.OLD_GROWTH_SPRUCE_TAIGA), net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, net.minecraft.resources.Identifier.fromNamespaceAndPath("riccos", "trees_taiga_old_growth_spruce")));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.OLD_GROWTH_PINE_TAIGA), net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, net.minecraft.resources.Identifier.fromNamespaceAndPath("riccos", "trees_taiga_old_growth_pine")));
		if (Config.saleNelMondo)
			BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.BEACH, Biomes.SNOWY_BEACH, Biomes.STONY_SHORE).or(BiomeSelectors.tag(BiomeTags.IS_OCEAN)),
				GenerationStep.Decoration.UNDERGROUND_ORES, pf("ore_rock_salt"));
		// i trifogli adesso nascono solo nella prateria di trifogli (bioma con TerraBlender)
		if (Config.rampicantiNelMondo)
			BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.FLOWER_FOREST),
				GenerationStep.Decoration.VEGETAL_DECORATION, pf("flowering_climbers"));
	}
}

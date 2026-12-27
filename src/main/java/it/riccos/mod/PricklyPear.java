package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/** Fico d'India (pianta a 4 stadi che punge, si raccolgono i frutti) e rosa del deserto (cristallo di gesso come l'ametista). */
public class PricklyPear {
	public static Block FICO, ROSA, GERMOGLIO_ROSA;
	public static Item PALA, FRUTTO;

	/** La pianta: cresce come le bacche dolci e punge; dallo stadio 3 si raccolgono i fichi e torna allo stadio 2. */
	public static class Fico extends SweetBerryBushBlock {
		public Fico(Properties p) { super(p); }

		@Override
		protected boolean mayPlaceOn(BlockState s, BlockGetter l, BlockPos p) {
			return s.is(BlockTags.SAND) || s.is(BlockTags.TERRACOTTA) || s.is(BlockTags.SUBSTRATE_OVERWORLD) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.GRASS_BLOCK);
		}

		@Override
		protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
			return new ItemStack(PALA);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (state.getValue(AGE) == 3) {
				if (level instanceof ServerLevel sl) {
					popResource(sl, pos, new ItemStack(FRUTTO, 1 + sl.getRandom().nextInt(3)));
					sl.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + sl.getRandom().nextFloat() * 0.4F);
					BlockState nuovo = state.setValue(AGE, 2);
					sl.setBlock(pos, nuovo, 2);
					sl.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, nuovo));
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		}
	}

	public static void register() {
		FICO = Flowers.registerBlock("prickly_pear", new Fico(Flowers.pr("prickly_pear", Blocks.SWEET_BERRY_BUSH)));
		PALA = Flowers.registerItem("prickly_pear", new BlockItem(FICO, Flowers.ip("prickly_pear").useBlockDescriptionPrefix()));
		FRUTTO = Flowers.registerItem("prickly_pear_fruit", new Item(Flowers.ip("prickly_pear_fruit")
			.food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.35F).build(), Consumables.DEFAULT_FOOD)));
		ROSA = Flowers.registerBlock("desert_rose", new AmethystClusterBlock(7.0F, 3.0F,
			Flowers.pr("desert_rose", Blocks.AMETHYST_CLUSTER).lightLevel(s -> 0)));
		GERMOGLIO_ROSA = Flowers.registerBlock("desert_rose_bud", new AmethystClusterBlock(4.0F, 3.0F,
			Flowers.pr("desert_rose_bud", Blocks.SMALL_AMETHYST_BUD).lightLevel(s -> 0)));
		Item ir = Flowers.registerItem("desert_rose", new BlockItem(ROSA, Flowers.ip("desert_rose").useBlockDescriptionPrefix()));
		Item ig = Flowers.registerItem("desert_rose_bud", new BlockItem(GERMOGLIO_ROSA, Flowers.ip("desert_rose_bud").useBlockDescriptionPrefix()));
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(out -> {
			out.accept(PALA); out.accept(ig); out.accept(ir);
		});
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(out -> out.accept(FRUTTO));
		// fichi d'India nelle badlands (mesa) e nella macchia di palo verde e, più radi, nell'uliveto
		var uliveto = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Flowers.id("olive_grove"));
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_BADLANDS).or(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(
				net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Flowers.id("greenbark_scrub")))),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION, net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Flowers.id("patch_prickly_pear")));
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(uliveto),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION, net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Flowers.id("patch_prickly_pear_olive_grove")));
	}
}

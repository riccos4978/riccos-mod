package it.riccos.mod;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;

/** Set da costruzione di giada (grezza, levigata, mattoni, colonna) e lapislazzuli (levigato, mattoni, colonna). */
public class GemStones {
	private static void set(String pezzo, String pieno, Block base) {
		Block b = Mud.registerBlock(pieno, Block::new, base);
		Mud.registerBlock(pezzo + "_stairs", p -> new StairBlock(b.defaultBlockState(), p) {}, base);
		Mud.registerBlock(pezzo + "_slab", SlabBlock::new, base);
		Mud.registerBlock(pezzo + "_wall", WallBlock::new, base);
	}

	public static void register() {
		set("jade", "jade", Blocks.CALCITE);
		set("polished_jade", "polished_jade", Blocks.CALCITE);
		set("jade_brick", "jade_bricks", Blocks.CALCITE);
		Mud.registerBlock("jade_pillar", RotatedPillarBlock::new, Blocks.CALCITE);
		set("polished_lapis", "polished_lapis", Blocks.LAPIS_BLOCK);
		set("lapis_brick", "lapis_bricks", Blocks.LAPIS_BLOCK);
		Mud.registerBlock("lapis_pillar", RotatedPillarBlock::new, Blocks.LAPIS_BLOCK);
		// sale (il grezzo con scale/lastra/muretto è già in Nature), porfido e olivina
		set("polished_salt", "polished_salt", Blocks.CALCITE);
		set("salt_brick", "salt_bricks", Blocks.CALCITE);
		Mud.registerBlock("salt_pillar", RotatedPillarBlock::new, Blocks.CALCITE);
		set("porphyry", "porphyry", Blocks.GRANITE);
		set("polished_porphyry", "polished_porphyry", Blocks.GRANITE);
		set("porphyry_brick", "porphyry_bricks", Blocks.GRANITE);
		Mud.registerBlock("porphyry_pillar", RotatedPillarBlock::new, Blocks.GRANITE);
		set("olivine", "olivine", Blocks.GRANITE);
		set("olivine_brick", "olivine_bricks", Blocks.GRANITE);
		Mud.registerBlock("olivine_pillar", RotatedPillarBlock::new, Blocks.GRANITE);
		set("polished_olivine", "polished_olivine", Blocks.GRANITE);
		// ametista (il viola che il purpur non dà) e le altre gemme dei geodi; ambra levigata e colonna
		set("polished_amethyst", "polished_amethyst", Blocks.AMETHYST_BLOCK);
		set("amethyst_brick", "amethyst_bricks", Blocks.AMETHYST_BLOCK);
		Mud.registerBlock("amethyst_pillar", RotatedPillarBlock::new, Blocks.AMETHYST_BLOCK);
		for (String g : new String[] {"citrine", "rose_quartz", "sapphire"}) {
			set("polished_" + g, "polished_" + g, Blocks.AMETHYST_BLOCK);
			set(g + "_brick", g + "_bricks", Blocks.AMETHYST_BLOCK);
		}
		set("polished_amber", "polished_amber", Blocks.RESIN_BRICKS);
		Mud.registerBlock("amber_pillar", RotatedPillarBlock::new, Blocks.RESIN_BRICKS);
		var orePasso = net.minecraft.world.level.levelgen.GenerationStep.Decoration.UNDERGROUND_ORES;
		// porfido sotto deserti e badlands (come il porfido egiziano)
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
			net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.DESERT)
				.or(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_BADLANDS)),
			orePasso, net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Flowers.id("ore_porphyry")));
		// olivina sotto giungle e coste rocciose (come le spiagge verdi delle Hawaii)
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
			net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_JUNGLE)
				.or(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.STONY_SHORE)),
			orePasso, net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Flowers.id("ore_olivine")));
		// giada: macchie grandi come quelle di tufo, sopra il livello della lava; un po' di più sotto le montagne
		var tutti = net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld();
		var monti = net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_MOUNTAIN);
		var passo = net.minecraft.world.level.levelgen.GenerationStep.Decoration.UNDERGROUND_ORES;
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(tutti, passo,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Flowers.id("ore_jade")));
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(monti, passo,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Flowers.id("ore_jade_monti")));
	}
}

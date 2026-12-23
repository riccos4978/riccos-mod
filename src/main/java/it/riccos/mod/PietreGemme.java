package it.riccos.mod;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;

/** Set da costruzione di giada (grezza, levigata, mattoni, colonna) e lapislazzuli (levigato, mattoni, colonna). */
public class PietreGemme {
	private static void set(String pezzo, String pieno, Block base) {
		Block b = Fango.blocco(pieno, Block::new, base);
		Fango.blocco(pezzo + "_stairs", p -> new StairBlock(b.defaultBlockState(), p) {}, base);
		Fango.blocco(pezzo + "_slab", SlabBlock::new, base);
		Fango.blocco(pezzo + "_wall", WallBlock::new, base);
	}

	public static void registra() {
		set("jade", "jade", Blocks.CALCITE);
		set("polished_jade", "polished_jade", Blocks.CALCITE);
		set("jade_brick", "jade_bricks", Blocks.CALCITE);
		Fango.blocco("jade_pillar", RotatedPillarBlock::new, Blocks.CALCITE);
		set("polished_lapis", "polished_lapis", Blocks.LAPIS_BLOCK);
		set("lapis_brick", "lapis_bricks", Blocks.LAPIS_BLOCK);
		Fango.blocco("lapis_pillar", RotatedPillarBlock::new, Blocks.LAPIS_BLOCK);
		// giada: ammassi nell'ardesia profonda, più frequenti sotto le montagne
		var tutti = net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld();
		var monti = net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_MOUNTAIN);
		var passo = net.minecraft.world.level.levelgen.GenerationStep.Decoration.UNDERGROUND_ORES;
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(tutti, passo,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Fiori.id("ore_jade")));
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(monti, passo,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Fiori.id("ore_jade_monti")));
	}
}

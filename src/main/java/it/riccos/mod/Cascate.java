package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;

/**
 * Cascate: dove l'acqua di un fiume tocca una parete alta almeno 6 blocchi (la sorgente in collina, o una gola),
 * metto una sorgente d'acqua dentro la parete, vicino alla cima. L'acqua esce dalla parete e cade nel fiume.
 * Al massimo una per chunk, e non in tutti.
 */
public final class Cascate {
	private Cascate() {
	}

	public static void register() {
		Nature2.feature("river_waterfalls", Cascate::piazza);
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.LOCAL_MODIFICATIONS,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Names.id("river_waterfalls")));
	}

	static boolean piazza(WorldGenLevel l, RandomSource r, BlockPos o) {
		if (r.nextInt(3) != 0) return false;
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4;
		int mare = l.getSeaLevel() - 1;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		// parto da un punto a caso del chunk, così la cascata non è sempre nello stesso angolo
		int s = r.nextInt(256);
		for (int k = 0; k < 256; k++) {
			int i = (s + k * 37) & 255;
			int x = x0 + (i & 15), z = z0 + (i >> 4);
			int acqua = l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
			if (acqua != mare || !l.getFluidState(p.set(x, acqua, z)).is(Fluids.WATER)) continue;
			for (Direction d : Direction.Plane.HORIZONTAL) {
				// cammino verso la riva per al massimo 4 blocchi: cerco un salto di almeno 3 blocchi (un gradino di roccia)
				int prima = mare;
				for (int passo = 1; passo <= 4; passo++) {
					int px = x + d.getStepX() * passo, pz = z + d.getStepZ() * passo;
					if ((px >> 4) != (x >> 4) || (pz >> 4) != (z >> 4)) break;   // resto nel chunk
					int cima = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, px, pz) - 1;
					if (cima - prima >= 3 && cima - mare >= 5) {
						// la sorgente sta sotto la cima, dentro il gradino: esce solo verso il fiume
						int y = cima - 1;
						BlockPos sorgente = new BlockPos(px, y, pz);
						BlockPos fuori = sorgente.relative(d.getOpposite());
						if (!l.getBlockState(sorgente).isSolid() || !l.getBlockState(fuori).isAir()) break;
						boolean chiusa = true;
						for (Direction e : Direction.values())
							if (e != d.getOpposite() && !l.getBlockState(sorgente.relative(e)).isSolid()) chiusa = false;
						if (!chiusa) break;
						l.setBlock(sorgente, Blocks.WATER.defaultBlockState(), 2);
						l.scheduleTick(sorgente, Fluids.WATER, 1);
						return true;
					}
					prima = cima;
				}
			}
		}
		return false;
	}
}

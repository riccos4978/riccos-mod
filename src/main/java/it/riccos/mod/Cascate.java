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
		Nature2.feature("waterfalls", Cascate::piazza);
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.LOCAL_MODIFICATIONS,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Names.id("waterfalls")));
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
				int px = x + d.getStepX(), pz = z + d.getStepZ();
				if ((px >> 4) != (x >> 4) || (pz >> 4) != (z >> 4)) continue;   // resto nel chunk
				int cima = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, px, pz) - 1;
				if (cima - mare < 6) continue;
				// la sorgente sta 1-2 blocchi sotto la cima, dentro la parete: esce solo verso il fiume
				int y = cima - 1 - r.nextInt(2);
				BlockPos sorgente = new BlockPos(px, y, pz);
				if (!l.getBlockState(sorgente).isSolid()) continue;
				BlockPos fuori = sorgente.relative(d.getOpposite());
				if (!l.getBlockState(fuori).isAir()) continue;
				boolean chiusa = true;
				for (Direction e : Direction.values()) {
					if (e == d.getOpposite()) continue;
					if (!l.getBlockState(sorgente.relative(e)).isSolid()) chiusa = false;
				}
				if (!chiusa) continue;
				l.setBlock(sorgente, Blocks.WATER.defaultBlockState(), 2);
				l.scheduleTick(sorgente, Fluids.WATER, 1);
				return true;
			}
		}
		return false;
	}
}

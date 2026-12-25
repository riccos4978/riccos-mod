package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Caverne di cristallo (un bioma sotterraneo, come le caverne di gocciolatoi): nella grotta le pareti si coprono a chiazze del blocco di una gemma
 * (quarzo rosa, citrino o zaffiro) e dai blocchi spuntano germogli e grappoli, anche dal soffitto.
 */
public final class CrystalCaves {
	private CrystalCaves() {
	}

	static Block blocco(String n) {
		return BuiltInRegistries.BLOCK.getValue(Names.id(n));
	}

	/** Cerca, sopra o sotto il punto di partenza, l'aria di una grotta (non la superficie). */
	static BlockPos aria(WorldGenLevel l, BlockPos o) {
		for (int dy = 0; dy < 16; dy++)
			for (int s : new int[]{1, -1}) {
				BlockPos p = o.above(dy * s);
				if (l.isEmptyBlock(p) && !l.canSeeSky(p)) return p;
			}
		return null;
	}

	static boolean grotta(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos c = aria(l, o);
		if (c == null) return false;
		// una gemma per chiazza, scelta tra le quattro (ametista compresa)
		String g = GeodeShapes.TUTTE[r.nextInt(GeodeShapes.TUTTE.length)];
		boolean ame = g.equals("amethyst");
		Block pieno = ame ? net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK : blocco(g + "_block");
		Block[] germogli = ame ? new Block[]{net.minecraft.world.level.block.Blocks.SMALL_AMETHYST_BUD, net.minecraft.world.level.block.Blocks.MEDIUM_AMETHYST_BUD,
			net.minecraft.world.level.block.Blocks.LARGE_AMETHYST_BUD, net.minecraft.world.level.block.Blocks.AMETHYST_CLUSTER}
			: new Block[]{blocco("small_" + g + "_bud"), blocco("medium_" + g + "_bud"), blocco("large_" + g + "_bud"), blocco(g + "_cluster")};
		boolean fatto = false;
		// qualche chiazza di grandezza diversa, non una sfera perfetta
		int chiazze = 3 + r.nextInt(4);
		for (int k = 0; k < chiazze; k++) {
			BlockPos centro = c.offset(r.nextInt(13) - 6, r.nextInt(7) - 3, r.nextInt(13) - 6);
			int raggio = 2 + r.nextInt(3);
			for (BlockPos p : BlockPos.betweenClosed(centro.offset(-raggio, -raggio, -raggio), centro.offset(raggio, raggio, raggio))) {
				if (p.distSqr(centro) > raggio * raggio + r.nextInt(3)) continue;
				BlockState s = l.getBlockState(p);
				if (!s.is(BlockTags.BASE_STONE_OVERWORLD)) continue;
				// solo la pietra che dà sull'aria della grotta
				Direction aperta = null;
				for (Direction d : Direction.values())
					if (l.isEmptyBlock(p.relative(d))) {
						aperta = d;
						break;
					}
				if (aperta == null || r.nextInt(5) == 0) continue;
				l.setBlock(p, pieno.defaultBlockState(), 2);
				fatto = true;
				if (r.nextInt(3) == 0) {
					// i grappoli grandi sono più rari dei germogli piccoli
					int f = r.nextInt(10);
					Block b = germogli[f < 4 ? 0 : f < 7 ? 1 : f < 9 ? 2 : 3];
					l.setBlock(p.relative(aperta), b.defaultBlockState().setValue(AmethystClusterBlock.FACING, aperta), 2);
				}
			}
		}
		return fatto;
	}

	public static void register() {
		// solo nel bioma delle caverne di cristallo (TerraBlenderBiomes), non più sparsi in tutte le grotte
		// le caverne di cristallo sono state tolte: la feature resta registrata ma nessun bioma la usa
		Nature2.feature("caverna_cristalli", CrystalCaves::grotta);
	}
}

package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

/** L'albero di baobab: tronco grosso e panciuto, poche rami corti in cima con le chiome piatte. */
public final class Baobab {
	private Baobab() {
	}

	private static Block b(String n) {
		return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("riccos", n));
	}

	private static boolean libero(WorldGenLevel l, BlockPos p) {
		BlockState s = l.getBlockState(p);
		return s.isAir() || s.canBeReplaced() || s.is(BlockTags.LEAVES) || s.is(BlockTags.SAPLINGS);
	}

	private static boolean terra(BlockState s) {
		return s.is(BlockTags.DIRT) || s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.PODZOL);
	}

	static boolean albero(WorldGenLevel l, RandomSource r, BlockPos o) {
		if (!terra(l.getBlockState(o.below()))) return false;
		Block log = b("baobab_log"), foglie = b("baobab_leaves");
		int h = 9 + r.nextInt(5);
		// spazio libero per il tronco
		for (int y = 0; y <= h; y++)
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++)
					if (!libero(l, o.offset(dx, y, dz))) return false;
		Set<BlockPos> legni = new HashSet<>();
		BlockState su = log.defaultBlockState();
		// tronco 3x3, panciuto in basso (croce 5x5 per i primi blocchi) e con le radici che scendono nel terreno
		int pancia = 2 + r.nextInt(3);
		for (int y = -3; y <= h; y++)
			for (int dx = -2; dx <= 2; dx++)
				for (int dz = -2; dz <= 2; dz++) {
					boolean dentro = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
					boolean angolo = Math.abs(dx) == 2 && Math.abs(dz) == 2;
					if (dentro) {
						if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && y > h - 2) continue; // angoli smussati in cima
					} else {
						if (angolo || y < 0) continue;
						boolean pieno = y < pancia - 1, croce = y < pancia && (dx == 0 || dz == 0);
						if (!pieno && !croce) continue;
					}
					BlockPos p = o.offset(dx, y, dz);
					if (!libero(l, p)) continue; // sotto terra riempio solo i buchi: su un pendio non resta sospeso
					l.setBlock(p, su, 3);
					legni.add(p);
				}
		// rami in cima: corti e un po' all'insù, ognuno con la sua chioma piatta
		List<int[]> dir = new ArrayList<>(List.of(new int[]{1, 0}, new int[]{-1, 0}, new int[]{0, 1}, new int[]{0, -1}, new int[]{1, 1}, new int[]{-1, 1}, new int[]{1, -1}, new int[]{-1, -1}));
		Collections.shuffle(dir, new Random(r.nextLong()));
		int rami = 4 + r.nextInt(3);
		List<BlockPos> chiome = new ArrayList<>();
		chiome.add(o.above(h + 1));
		for (int i = 0; i < rami; i++) {
			int[] d = dir.get(i);
			int lung = 2 + r.nextInt(3);
			BlockPos p = o.offset(d[0], h - r.nextInt(2), d[1]);
			Direction.Axis asse = d[0] != 0 ? Direction.Axis.X : Direction.Axis.Z;
			for (int k = 0; k < lung; k++) {
				p = p.offset(d[0], (k % 2 == 1) ? 1 : 0, d[1]);
				if (!libero(l, p)) break;
				l.setBlock(p, su.setValue(RotatedPillarBlock.AXIS, (k % 2 == 1) ? Direction.Axis.Y : asse), 3);
				legni.add(p);
			}
			// un pezzetto dritto all'insù prima della chioma
			BlockPos cima = p.above();
			if (libero(l, cima)) {
				l.setBlock(cima, su, 3);
				legni.add(cima);
			}
			chiome.add(cima.above());
		}
		// chiome piatte come le acacie: uno strato largo e uno più piccolo sopra
		Set<BlockPos> messe = new HashSet<>();
		for (BlockPos c : chiome) {
			int rg = 2 + r.nextInt(2);
			for (int dy = 0; dy <= 1; dy++) {
				int rr = dy == 0 ? rg : rg - 1;
				for (int dx = -rr; dx <= rr; dx++)
					for (int dz = -rr; dz <= rr; dz++) {
						if (dx * dx + dz * dz > rr * rr + 1) continue;
						if (Math.abs(dx) == rr && Math.abs(dz) == rr) continue;
						if (dy == 0 && dx * dx + dz * dz >= rr * rr && r.nextInt(4) == 0) continue; // bordo un po' irregolare
						BlockPos p = c.offset(dx, dy - 1, dz);
						if (legni.contains(p) || !libero(l, p)) continue;
						messe.add(p);
					}
			}
		}
		metteFoglie(l, legni, messe, foglie);
		return true;
	}

	/** Distanza delle foglie dal legno, come gli alberi vanilla: così non si seccano e si staccano bene quando tagli. */
	static void metteFoglie(WorldGenLevel l, Set<BlockPos> legni, Set<BlockPos> messe, Block foglie) {
		Map<BlockPos, Integer> dist = new HashMap<>();
		ArrayDeque<BlockPos> coda = new ArrayDeque<>();
		for (BlockPos p : legni) {
			dist.put(p, 0);
			coda.add(p);
		}
		while (!coda.isEmpty()) {
			BlockPos p = coda.poll();
			int d = dist.get(p);
			if (d >= 6) continue;
			for (Direction dd : Direction.values()) {
				BlockPos q = p.relative(dd);
				if (messe.contains(q) && !dist.containsKey(q)) {
					dist.put(q, d + 1);
					coda.add(q);
				}
			}
		}
		for (BlockPos p : messe) {
			Integer d = dist.get(p);
			if (d == null) continue; // troppo lontana dal legno: niente foglia
			l.setBlock(p, foglie.defaultBlockState().setValue(LeavesBlock.DISTANCE, d).setValue(LeavesBlock.PERSISTENT, false), 3);
		}
	}

	static boolean liberoPub(WorldGenLevel l, BlockPos p) {
		return libero(l, p);
	}
}

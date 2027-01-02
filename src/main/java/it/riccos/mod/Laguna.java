package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * Lagune dei mari caldi: acqua bassa e calma dietro una barriera di sabbia con isolotti e passaggi
 * (la forma è nelle density function lagoon_mask e lagoon_barrier). Qui il bioma e la vita sul fondo:
 * sabbia, coralli solo a ventaglio e piante di corallo (niente blocchi), a macchie.
 */
public final class Laguna {
	public static final ResourceKey<Biome> CHIAVE = ResourceKey.create(Registries.BIOME, Names.id("lagoon"));
	static final ResourceKey<NormalNoise.NoiseParameters> RUMORE = ResourceKey.create(Registries.NOISE, Names.id("lagoon"));
	private static final ThreadLocal<Object[]> NOISE = new ThreadLocal<>();

	private Laguna() {
	}

	/** stessi conti di lagoon_mask: fascia di costa (continenti tra -0.265 e -0.185), mare caldo, dove il rumore della laguna è alto */
	static boolean dentro(RandomState rs, int qx, int qz) {
		var p = rs.sampler().sample(qx, 16, qz);
		double c = p.continentalness() / 10000.0, t = p.temperature() / 10000.0;
		if (c <= -0.265 || c >= -0.185 || (t - 0.35) * 8 < 0.5) return false;
		Object[] g = NOISE.get();
		if (g == null || g[0] != rs) {
			g = new Object[] {rs, rs.getOrCreateNoise(RUMORE)};
			NOISE.set(g);
		}
		double n = ((NormalNoise) g[1]).getValue(qx * 4, 0, qz * 4);
		return (n - 0.2) * 4 > 0.5;
	}

	static final Block[] PIANTE = {Blocks.TUBE_CORAL, Blocks.BRAIN_CORAL, Blocks.BUBBLE_CORAL, Blocks.FIRE_CORAL, Blocks.HORN_CORAL};
	static final Block[] VENTAGLI = {Blocks.TUBE_CORAL_FAN, Blocks.BRAIN_CORAL_FAN, Blocks.BUBBLE_CORAL_FAN, Blocks.FIRE_CORAL_FAN, Blocks.HORN_CORAL_FAN};

	/** una volta per chunk: fondo di sabbia e macchie di coralli a ventaglio */
	static boolean vita(WorldGenLevel l, RandomSource r, BlockPos o) {
		long seme = l.getSeed() + 7311;
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4, mare = l.getSeaLevel();
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		boolean fatto = false;
		for (int x = x0; x < x0 + 16; x++)
			for (int z = z0; z < z0 + 16; z++) {
				int fondo = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
				if (fondo < mare - 14) continue;
				Holder<Biome> b = l.getBiome(p.set(x, Math.max(fondo, mare - 2), z));
				if (!b.is(CHIAVE)) continue;
				// sabbia bianca: i primi 3 blocchi, sopra la pietra
				for (int k = 0; k < 3; k++) {
					BlockState s = l.getBlockState(p.set(x, fondo - k, z));
					if (s.isSolid() && !s.is(Blocks.SAND)) l.setBlock(p, (k == 2 ? Blocks.SANDSTONE : Blocks.SAND).defaultBlockState(), 2);
				}
				fatto = true;
				if (fondo >= mare - 2) continue;   // sulla barriera e sugli isolotti niente coralli
				if (!l.getBlockState(p.set(x, fondo + 1, z)).is(Blocks.WATER) || !l.getBlockState(p.set(x, fondo + 2, z)).is(Blocks.WATER)) continue;
				// macchie di coralli (circa 20-30 blocchi), dentro una pianta ogni 3-4 blocchi
				double v = Fiumi.tratto(seme, x, z, 7);
				if (v < 0.66 || r.nextInt(v > 0.8 ? 3 : 5) != 0) continue;
				int tipo = (int) (Fiumi.val(seme + 1, x >> 3, z >> 3) * 5) % 5;   // ogni macchia ha 1-2 colori
				if (r.nextInt(4) == 0) tipo = r.nextInt(5);
				Block c = (r.nextInt(3) == 0 ? PIANTE : VENTAGLI)[tipo];
				l.setBlock(p.set(x, fondo + 1, z), c.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true), 2);
			}
		return fatto;
	}

	public static void register() {
		Nature2.feature("lagoon_life", Laguna::vita);
	}
}

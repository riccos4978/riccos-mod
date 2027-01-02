package it.riccos.mod;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * I mari divisi per profondità:
 * - barriera (5-15 blocchi sotto l'acqua) nei mari caldi: fasce continue di corallo, con colonie di spugne;
 * - fondali vari in tutti i mari: chiazze di argilla, ghiaia e zone di roccia con massi;
 * - foreste di alghe fitte nei mari freddi, con qualche spugna dei colori freddi;
 * - il mare profondo resta vuoto e buio.
 * Ogni feature lavora solo nel suo chunk, colonna per colonna; i rumori dipendono dal seme, quindi i chunk combaciano.
 */
public final class Mari {
	private Mari() {
	}

	static final String[] CORALLI_VANILLA = {"tube", "brain", "bubble", "fire", "horn"};
	static final String[] SPUGNE_FREDDE = {"light_blue", "purple"};

	/** rumore morbido a due scale, così i bordi non vengono a quadretti */
	static double rum(long seme, int x, int z, int c) {
		return 0.7 * Fiumi.tratto(seme, x, z, c) + 0.3 * Fiumi.tratto(seme + 1, x, z, Math.max(3, c / 4));
	}

	static boolean caldo(Holder<Biome> b) {
		return b.is(Biomes.WARM_OCEAN) || b.is(Biomes.LUKEWARM_OCEAN) || b.is(Biomes.DEEP_LUKEWARM_OCEAN);
	}

	static boolean freddo(Holder<Biome> b) {
		return b.is(Biomes.COLD_OCEAN) || b.is(Biomes.DEEP_COLD_OCEAN);
	}

	static boolean acqua(BlockState s) {
		return s.is(Blocks.WATER);
	}

	static Block blocco(String id) {
		return BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.parse(id));
	}

	// ---------------- barriera ----------------

	static boolean barriera(WorldGenLevel l, RandomSource r, BlockPos o) {
		long seme = l.getSeed() + 4411;
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4, mare = l.getSeaLevel() - 1;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		boolean fatto = false;
		for (int x = x0; x < x0 + 16; x++)
			for (int z = z0; z < z0 + 16; z++) {
				int fondo = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);   // primo blocco d'acqua sopra il fondo
				int prof = mare - fondo + 1;
				if (prof < 5 || prof > 13) continue;
				Holder<Biome> b = l.getBiome(p.set(x, fondo, z));
				if (!caldo(b)) continue;
				boolean tiepido = !b.is(Biomes.WARM_OCEAN);
				// la barriera è una fascia: c'è dove il rumore è alto, più rara nei mari tiepidi
				double v = 0.75 * Fiumi.tratto(seme, x, z, 48) + 0.25 * Fiumi.tratto(seme + 1, x, z, 16);
				if (v < (tiepido ? 0.62 : 0.5)) continue;
				if (!acqua(l.getBlockState(p.set(x, fondo, z)))) continue;
				// gruppetti di corallo di colori misti, come in vanilla, con fondale libero in mezzo: solo dentro la fascia
				// niente blocchi isolati: il punto deve essere dentro il gruppetto, con almeno 3 vicini su 4 anche loro dentro
				if (!gruppo(seme, x, z)) continue;
				int vicini = (gruppo(seme, x + 1, z) ? 1 : 0) + (gruppo(seme, x - 1, z) ? 1 : 0) + (gruppo(seme, x, z + 1) ? 1 : 0) + (gruppo(seme, x, z - 1) ? 1 : 0);
				if (vicini < 3) continue;
				// colori misti: cambiano ogni 1-3 blocchi, con i bordi mossi
				int wx = x + (int) (2.5 * Fiumi.tratto(seme + 21, x, z, 3)), wz = z + (int) (2.5 * Fiumi.tratto(seme + 22, x, z, 3));
				double t = Fiumi.val(seme + 20, Math.floorDiv(wx, 2), Math.floorDiv(wz, 2));
				String c;
				Block bl, pianta, ventaglio, muro;
				if (t < 0.5) {
					c = CORALLI_VANILLA[(int) (t * 10) % 5];
					bl = blocco("minecraft:" + c + "_coral_block"); pianta = blocco("minecraft:" + c + "_coral");
					ventaglio = blocco("minecraft:" + c + "_coral_fan"); muro = blocco("minecraft:" + c + "_coral_wall_fan");
				} else {
					c = Nature2.CORALLI[(int) ((t - 0.5) * 10) % 5][0];
					bl = Nature2.registerBlock(c + "_coral_block"); pianta = Nature2.registerBlock(c + "_coral");
					ventaglio = Nature2.registerBlock(c + "_coral_fan"); muro = Nature2.registerBlock(c + "_coral_wall_fan");
				}
				// altezza: più alta in mezzo alla fascia, mai fino alla superficie
				int alto = 1 + (int) (Fiumi.val(seme + 3, x, z) * 2.2 + (v - 0.5) * 3);
				alto = Math.max(0, Math.min(alto, prof - 3));
				int cima = fondo - 1;
				for (int y = fondo; y < fondo + alto; y++) {
					if (!acqua(l.getBlockState(p.set(x, y, z)))) break;
					l.setBlock(p, bl.defaultBlockState(), 2);
					cima = y;
				}
				fatto = true;
				// sopra: piante, ventagli, o una spugna (colonie dello stesso colore)
				BlockPos su = new BlockPos(x, cima + 1, z);
				if (!acqua(l.getBlockState(su)) || !acqua(l.getBlockState(su.above()))) continue;
				double k = Fiumi.val(seme + 5, x, z);
				double colonia = Fiumi.tratto(seme + 30, x, z, 14);
				if (colonia > 0.74 && k < 0.45) {
					String col = Seabed.COLORI_SPUGNA[(int) (Fiumi.val(seme + 31, Math.floorDiv(x, 14), Math.floorDiv(z, 14)) * Seabed.COLORI_SPUGNA.length)];
					Block sp = blocco("riccos:" + col + "_sea_sponge");
					l.setBlock(su, sp.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true), 2);
				} else if (k < 0.6) l.setBlock(su, (k < 0.3 ? pianta : ventaglio).defaultBlockState(), 2);
				else if (k < 0.66 && alto > 0)
					l.setBlock(su, Blocks.SEA_PICKLE.defaultBlockState().setValue(BlockStateProperties.PICKLES, 1 + (int) (Fiumi.val(seme + 6, x, z) * 4)), 2);
				// ventagli sui fianchi
				if (alto > 1)
					for (Direction d : Direction.Plane.HORIZONTAL) {
						BlockPos lato = new BlockPos(x, cima, z).relative(d);
						if ((lato.getX() >> 4) != (x >> 4) || (lato.getZ() >> 4) != (z >> 4)) continue;
						if (Fiumi.val(seme + 7 + d.ordinal(), x, z) < 0.2 && acqua(l.getBlockState(lato)))
							l.setBlock(lato, muro.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, d), 2);
					}
			}
		return fatto;
	}

	static boolean gruppo(long seme, int x, int z) {
		return Fiumi.tratto(seme + 50, x, z, 4) >= 0.36;
	}

	// ---------------- fondali ----------------

	static boolean fondali(WorldGenLevel l, RandomSource r, BlockPos o) {
		long seme = l.getSeed() + 5522;
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4, mare = l.getSeaLevel() - 1;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		boolean fatto = false;
		for (int x = x0; x < x0 + 16; x++)
			for (int z = z0; z < z0 + 16; z++) {
				int fondo = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
				if (mare - fondo < 5) continue;
				Holder<Biome> b = l.getBiome(p.set(x, fondo, z));
				if (!b.is(BiomeTags.IS_OCEAN)) continue;
				BlockState s = l.getBlockState(p.set(x, fondo, z));
				if (!Seabed.fondale(s)) continue;
				if (!acqua(l.getBlockState(p.set(x, fondo + 1, z)))) continue;
				double v = rum(seme, x, z, 28);
				boolean f = freddo(b) || b.is(Biomes.FROZEN_OCEAN) || b.is(Biomes.DEEP_FROZEN_OCEAN);
				BlockState nuovo = null;
				if (v < 0.18) nuovo = Blocks.CLAY.defaultBlockState();
				else if (v < (f ? 0.42 : 0.3)) nuovo = Blocks.GRAVEL.defaultBlockState();
				else if (v > (f ? 0.76 : 0.84)) {
					// zona di roccia: pietra e qualche masso
					double k = Fiumi.val(seme + 2, x, z);
					nuovo = (k < 0.6 ? Blocks.STONE : k < 0.85 ? Blocks.ANDESITE : Blocks.GRAVEL).defaultBlockState();
					if (Fiumi.val(seme + 3, x, z) < 0.035) masso(l, p, x, fondo + 1, z, seme);
				}
				if (nuovo == null) continue;
				l.setBlock(p.set(x, fondo, z), nuovo, 2);
				if (nuovo.is(Blocks.CLAY) || nuovo.is(Blocks.GRAVEL)) {
					// sotto la ghiaia e l'argilla niente vuoti: altrimenti cadono
					BlockState sotto = l.getBlockState(p.set(x, fondo - 1, z));
					if (!sotto.isSolid()) l.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
				}
				fatto = true;
			}
		return fatto;
	}

	/** un masso basso di ciottoli (anche muschiosi), dentro il chunk */
	static void masso(WorldGenLevel l, BlockPos.MutableBlockPos p, int x, int y, int z, long seme) {
		int alto = 1 + (int) (Fiumi.val(seme + 9, x, z) * 2);
		for (int dx = 0; dx <= 1; dx++)
			for (int dz = 0; dz <= 1; dz++) {
				int xx = x + dx, zz = z + dz;
				if ((xx >> 4) != (x >> 4) || (zz >> 4) != (z >> 4)) continue;
				int h = dx + dz == 2 ? alto - 1 : alto;
				for (int k = 0; k < h; k++) {
					if (!acqua(l.getBlockState(p.set(xx, y + k, zz)))) break;
					double t = Fiumi.val(seme + 11 + k, xx, zz);
					l.setBlock(p, (t < 0.5 ? Blocks.COBBLESTONE : t < 0.8 ? Blocks.MOSSY_COBBLESTONE : Blocks.STONE).defaultBlockState(), 2);
				}
			}
	}

	// ---------------- foreste di alghe ----------------

	static boolean alghe(WorldGenLevel l, RandomSource r, BlockPos o) {
		long seme = l.getSeed() + 6633;
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4, mare = l.getSeaLevel() - 1;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		boolean fatto = false;
		for (int x = x0; x < x0 + 16; x++)
			for (int z = z0; z < z0 + 16; z++) {
				int fondo = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
				int prof = mare - fondo + 1;
				if (prof < 8 || prof > 35) continue;
				Holder<Biome> b = l.getBiome(p.set(x, fondo, z));
				if (!freddo(b)) continue;
				double v = rum(seme, x, z, 36);
				if (v < 0.5) continue;
				if (!acqua(l.getBlockState(p.set(x, fondo, z))) || !l.getBlockState(p.set(x, fondo - 1, z)).isSolid()) continue;
				double k = Fiumi.val(seme + 1, x, z);
				// colonia di spugne fredde qua e là sul fondo, tra le alghe
				if (k < 0.03 && rum(seme + 40, x, z, 16) > 0.62) {
					String col = SPUGNE_FREDDE[(int) (Fiumi.val(seme + 41, Math.floorDiv(x, 16), Math.floorDiv(z, 16)) * SPUGNE_FREDDE.length)];
					l.setBlock(p.set(x, fondo, z), blocco("riccos:" + col + "_sea_sponge").defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true), 2);
					fatto = true;
					continue;
				}
				// più fitte in mezzo alla foresta
				if (k > 0.35 + (v - 0.5) * 1.2) continue;
				// alte quasi fino alla superficie, un po' diverse tra loro
				int alto = (int) Math.round((prof - 2) * (0.6 + 0.4 * Fiumi.val(seme + 2, x, z)));
				alto = Math.max(2, Math.min(alto, prof - 1));
				int y = fondo;
				for (; y < fondo + alto - 1; y++) {
					if (!acqua(l.getBlockState(p.set(x, y, z))) || !l.getFluidState(p).isSource()) break;
					l.setBlock(p, Blocks.KELP_PLANT.defaultBlockState(), 2);
				}
				if (acqua(l.getBlockState(p.set(x, y, z))) && l.getFluidState(p).isSource())
					l.setBlock(p, Blocks.KELP.defaultBlockState().setValue(BlockStateProperties.AGE_25, 25), 2);
				else if (y > fondo) l.setBlock(p.set(x, y - 1, z), Blocks.KELP.defaultBlockState().setValue(BlockStateProperties.AGE_25, 25), 2);
				fatto = true;
			}
		return fatto;
	}

	// ---------------- praterie di erba marina ----------------

	/** distese fitte e continue di erba marina, bassa e alta, su sabbia e ghiaia a 4-12 blocchi; non sulla barriera */
	static boolean praterie(WorldGenLevel l, RandomSource r, BlockPos o) {
		long seme = l.getSeed() + 7744;
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4, mare = l.getSeaLevel() - 1;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		boolean fatto = false;
		for (int x = x0; x < x0 + 16; x++)
			for (int z = z0; z < z0 + 16; z++) {
				double v = rum(seme, x, z, 64);
				if (v < 0.55) continue;
				int fondo = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
				int prof = mare - fondo + 1;
				if (prof < 4 || prof > 12) continue;
				Holder<Biome> b = l.getBiome(p.set(x, fondo, z));
				if (!(b.is(Biomes.OCEAN) || b.is(Biomes.LUKEWARM_OCEAN) || b.is(Biomes.WARM_OCEAN))) continue;
				if (!acqua(l.getBlockState(p.set(x, fondo, z))) || !l.getFluidState(p).isSource()) continue;
				if (!Seabed.fondale(l.getBlockState(p.set(x, fondo - 1, z)))) continue;
				// più fitta in mezzo alla macchia, più rada sui bordi
				double k = Fiumi.val(seme + 1, x, z);
				if (k > 0.35 + (v - 0.55) * 2.5) continue;
				if (k < 0.18 && prof >= 3 && acqua(l.getBlockState(p.set(x, fondo + 1, z)))) {
					l.setBlock(p.set(x, fondo, z), Blocks.TALL_SEAGRASS.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER), 2);
					l.setBlock(p.set(x, fondo + 1, z), Blocks.TALL_SEAGRASS.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2);
				} else l.setBlock(p.set(x, fondo, z), Blocks.SEAGRASS.defaultBlockState(), 2);
				fatto = true;
			}
		return fatto;
	}

	// ---------------- mari ghiacciati ----------------

	/** il ghiaccio fragile di 26.4, se c'è ed è attivo nel mondo; altrimenti ghiaccio normale */
	static BlockState ghiaccioFragile(WorldGenLevel l) {
		Block b = BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("brittle_ice"));
		if (b == null || b == Blocks.AIR || !b.isEnabled(l.enabledFeatures())) return Blocks.ICE.defaultBlockState();
		return b.defaultBlockState();
	}

	/**
	 * Lastre di ghiaccio fragile lungo la costa (dove l'acqua è bassa), con buchi e crepe;
	 * al largo pezzi di ghiaccio compatto che galleggiano. Sotto, il fondale è già fatto da "fondali".
	 */
	static boolean ghiacci(WorldGenLevel l, RandomSource r, BlockPos o) {
		long seme = l.getSeed() + 8855;
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4, mare = l.getSeaLevel() - 1;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		BlockState fragile = ghiaccioFragile(l);
		boolean fatto = false;
		for (int x = x0; x < x0 + 16; x++)
			for (int z = z0; z < z0 + 16; z++) {
				BlockState top = l.getBlockState(p.set(x, mare, z));
				if (!(top.is(Blocks.WATER) || top.is(Blocks.ICE))) continue;
				Holder<Biome> b = l.getBiome(p);
				if (!(b.is(Biomes.FROZEN_OCEAN) || b.is(Biomes.DEEP_FROZEN_OCEAN))) continue;
				int fondo = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
				int prof = mare - fondo + 1;
				double crepa = Fiumi.tratto(seme + 3, x, z, 5);
				if (prof <= 18) {
					// lastra lungo la costa: tutta ghiaccio fragile, con crepe (righe d'acqua) e qualche buco
					boolean buco = Math.abs(crepa - 0.5) < 0.035 || Fiumi.val(seme + 4, x, z) < 0.04;
					l.setBlock(p.set(x, mare, z), buco ? Blocks.WATER.defaultBlockState() : fragile, 2);
				} else {
					// al largo: lastroni sparsi di ghiaccio compatto, a volte alti 2
					double v = rum(seme, x, z, 12);
					if (v > 0.66) {
						l.setBlock(p.set(x, mare, z), Blocks.PACKED_ICE.defaultBlockState(), 2);
						if (v > 0.8 && l.getBlockState(p.set(x, mare + 1, z)).isAir()) l.setBlock(p, Blocks.PACKED_ICE.defaultBlockState(), 2);
					} else if (top.is(Blocks.ICE) && v < 0.45) l.setBlock(p.set(x, mare, z), Blocks.WATER.defaultBlockState(), 2);
				}
				fatto = true;
			}
		return fatto;
	}

	// ---------------- scogli e faraglioni ----------------

	/** colonne di pietra che escono dall'acqua vicino alla costa, più strette in cima, con ghiaia e muschio */
	static boolean faraglioni(WorldGenLevel l, RandomSource r, BlockPos o) {
		int mare = l.getSeaLevel() - 1;
		int cx = (o.getX() & ~15) + 4 + r.nextInt(8), cz = (o.getZ() & ~15) + 4 + r.nextInt(8);
		int fondo = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, cx, cz);
		int prof = mare - fondo + 1;
		if (prof < 2 || prof > 12) return false;
		Holder<Biome> b = l.getBiome(new BlockPos(cx, fondo, cz));
		if (!b.is(BiomeTags.IS_OCEAN) || b.is(Biomes.FROZEN_OCEAN) || b.is(Biomes.DEEP_FROZEN_OCEAN)) return false;
		// vicino alla costa: entro 24 blocchi c'è terra sopra il mare
		boolean costa = false;
		for (int k = 0; k < 12 && !costa; k++) {
			double a = k * Math.PI / 6;
			int tx = cx + (int) (Math.cos(a) * 20), tz = cz + (int) (Math.sin(a) * 20);
			costa = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, tx, tz) > mare + 1;
		}
		if (!costa) return false;
		int alto = 4 + r.nextInt(11);
		int cima = mare + alto;
		double rb = 2.2 + r.nextDouble() * 1.6;
		long seme = l.getSeed() + 9966 + cx * 31L + cz;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int y = fondo - 2; y <= cima; y++) {
			double t = (double) (y - fondo) / (cima - fondo);
			double rr = rb * Math.pow(1 - 0.75 * t, 0.8);
			int R = (int) Math.ceil(rr + 1);
			for (int dx = -R; dx <= R; dx++)
				for (int dz = -R; dz <= R; dz++) {
					double n = 0.9 * Fiumi.tratto(seme, cx + dx, cz + dz + y * 7, 3) - 0.45;
					if (Math.hypot(dx, dz) > rr + n) continue;
					p.set(cx + dx, y, cz + dz);
					BlockState ora = l.getBlockState(p);
					if (!(ora.isAir() || ora.is(Blocks.WATER) || ora.canBeReplaced() || Seabed.fondale(ora))) continue;
					double k = Fiumi.val(seme + y, cx + dx, cz + dz);
					BlockState m = (k < 0.7 ? Blocks.STONE : k < 0.85 ? Blocks.ANDESITE : Blocks.COBBLESTONE).defaultBlockState();
					if (y >= mare - 1 && y <= mare + 1 && k < 0.35) m = Blocks.MOSSY_COBBLESTONE.defaultBlockState();   // fascia muschiosa dove batte l'acqua
					l.setBlock(p, m, 2);
				}
		}
		// in cima un po' di ghiaia e muschio
		for (int dx = -1; dx <= 1; dx++)
			for (int dz = -1; dz <= 1; dz++) {
				int y = l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx + dx, cz + dz) - 1;
				if (y < cima - 2) continue;
				p.set(cx + dx, y, cz + dz);
				if (!l.getBlockState(p).is(Blocks.STONE) && !l.getBlockState(p).is(Blocks.ANDESITE) && !l.getBlockState(p).is(Blocks.COBBLESTONE)) continue;
				double k = Fiumi.val(seme + 77, cx + dx, cz + dz);
				if (k < 0.35) l.setBlock(p, Blocks.GRAVEL.defaultBlockState(), 2);
				else if (k < 0.6) l.setBlock(p, Blocks.MOSS_BLOCK.defaultBlockState(), 2);
			}
		return true;
	}

	// ---------------- fondo delle fosse ----------------

	/** in fondo alle fosse (sotto y 0): chiazze di magma e basalto, e colonne di bolle che salgono */
	static boolean fondoFosse(WorldGenLevel l, RandomSource r, BlockPos o) {
		long seme = l.getSeed() + 1213;
		int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		boolean fatto = false;
		for (int x = x0; x < x0 + 16; x++)
			for (int z = z0; z < z0 + 16; z++) {
				int fondo = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
				if (fondo > 0) continue;
				if (!acqua(l.getBlockState(p.set(x, fondo + 1, z)))) continue;
				double v = rum(seme, x, z, 10);
				if (v > 0.62) l.setBlock(p.set(x, fondo, z), (v > 0.75 ? Blocks.MAGMA_BLOCK : Blocks.BASALT).defaultBlockState(), 2);
				else if (v < 0.25) l.setBlock(p.set(x, fondo, z), Blocks.DEEPSLATE.defaultBlockState(), 2);
				if (v > 0.75 && Fiumi.val(seme + 1, x, z) < 0.12) {
					// colonna di bolle fino alla superficie (il magma la tira su)
					for (int y = fondo + 1; y < l.getSeaLevel(); y++) {
						if (!acqua(l.getBlockState(p.set(x, y, z))) || !l.getFluidState(p).isSource()) break;
						l.setBlock(p, Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BlockStateProperties.DRAG, false), 2);
					}
				}
				fatto = true;
			}
		return fatto;
	}

	public static void register() {
		Nature2.feature("coral_reefs", Mari::barriera);
		Nature2.feature("seabed_patches", Mari::fondali);
		Nature2.feature("kelp_forests", Mari::alghe);

		var caldi = BiomeSelectors.includeByKey(Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN);
		var tutti = BiomeSelectors.tag(BiomeTags.IS_OCEAN);
		var freddi = BiomeSelectors.includeByKey(Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN);
		BiomeModifications.addFeature(tutti, GenerationStep.Decoration.LOCAL_MODIFICATIONS, chiave("seabed_patches"));
		BiomeModifications.addFeature(caldi, GenerationStep.Decoration.VEGETAL_DECORATION, chiave("coral_reefs"));
		// via i vecchi coralli sparsi della mod e i cetrioli di mare sparsi
		BiomeModifications.create(Names.id("via_coralli_sparsi")).add(net.fabricmc.fabric.api.biome.v1.ModificationPhase.REMOVALS, caldi,
			ctx -> {
				// le formazioni vanilla (alberi, artigli e funghi di corallo) restano: usano anche i coralli della mod, che sono nei tag vanilla
				ctx.getGenerationSettings().removeFeature(GenerationStep.Decoration.VEGETAL_DECORATION, chiave("new_corals"));
				// anche i cetrioli di mare sparsi: ora stanno sopra i coralli della barriera
				ctx.getGenerationSettings().removeFeature(GenerationStep.Decoration.VEGETAL_DECORATION,
					ResourceKey.create(Registries.PLACED_FEATURE, net.minecraft.resources.Identifier.withDefaultNamespace("sea_pickle")));
			});
		BiomeModifications.addFeature(freddi, GenerationStep.Decoration.VEGETAL_DECORATION, chiave("kelp_forests"));
		Nature2.feature("seagrass_meadows", Mari::praterie);
		Nature2.feature("ice_shelves", Mari::ghiacci);
		Nature2.feature("sea_stacks", Mari::faraglioni);
		Nature2.feature("trench_floor", Mari::fondoFosse);
		BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_DEEP_OCEAN), GenerationStep.Decoration.LOCAL_MODIFICATIONS, chiave("trench_floor"));
		var ghiacciati = BiomeSelectors.includeByKey(Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN);
		var praterie = BiomeSelectors.includeByKey(Biomes.OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.WARM_OCEAN, Laguna.CHIAVE);
		BiomeModifications.addFeature(praterie, GenerationStep.Decoration.VEGETAL_DECORATION, chiave("seagrass_meadows"));
		BiomeModifications.addFeature(ghiacciati, GenerationStep.Decoration.TOP_LAYER_MODIFICATION, chiave("ice_shelves"));
		BiomeModifications.addFeature(tutti, GenerationStep.Decoration.RAW_GENERATION, chiave("sea_stacks"));
		// più pesci tropicali nei mari caldi, in banchi sopra la barriera
		BiomeModifications.addSpawn(caldi, net.minecraft.world.entity.MobCategory.WATER_AMBIENT, BuiltInRegistries.ENTITY_TYPE.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("tropical_fish")), 40, 8, 12);
	}

	static ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> chiave(String n) {
		return ResourceKey.create(Registries.PLACED_FEATURE, Names.id(n));
	}
}

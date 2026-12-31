package it.riccos.mod;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import java.util.Optional;

/**
 * Laghi grandi (fino a ~100 blocchi di diametro), stagni nel bosco e oasi fangose.
 * Sono strutture: ogni chunk scava la sua parte di lago, così possono essere più larghi dei 3x3 chunk di una feature.
 * Il pelo dell'acqua sta sotto il terreno intorno, con una riva che scende a gradini.
 */
public class Laghi extends Structure {
	private static volatile boolean avvisato;
	public static final MapCodec<Laghi> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i),
		Codec.STRING.fieldOf("tipo").forGetter(t -> t.tipo),
		Codec.INT.fieldOf("raggio_min").forGetter(t -> t.rMin),
		Codec.INT.fieldOf("raggio_max").forGetter(t -> t.rMax)).apply(i, Laghi::new));
	public static StructureType<Laghi> TIPO;
	public static StructurePieceType PEZZO;
	final String tipo;
	final int rMin, rMax;

	public Laghi(StructureSettings s, String tipo, int rMin, int rMax) {
		super(s);
		this.tipo = tipo;
		this.rMin = rMin;
		this.rMax = rMax;
	}

	public static void register() {
		TIPO = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Names.id("lake"), () -> CODEC);
		PEZZO = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Names.id("lake"), (StructurePieceType) Pezzo::new);
	}

	@Override
	public StructureType<?> type() {
		return TIPO;
	}

	private static int h(GenerationContext c, int x, int z, Heightmap.Types t) {
		return c.chunkGenerator().getFirstFreeHeight(x, z, t, c.heightAccessor(), c.randomState());
	}

	@Override
	protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
		RandomSource r = c.random();
		int x = c.chunkPos().getMiddleBlockX(), z = c.chunkPos().getMiddleBlockZ();
		int R = rMin + r.nextInt(rMax - rMin + 1);
		// guardo il terreno su due anelli: niente acqua già presente, dislivello non troppo forte
		int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
		for (int k = 0; k < 16; k++) {
			double a = k * Math.PI / 8;
			for (double f : new double[] {0.0, 0.55, 1.0}) {
				int px = x + (int) (Math.cos(a) * R * f), pz = z + (int) (Math.sin(a) * R * f);
				int y = h(c, px, pz, Heightmap.Types.WORLD_SURFACE_WG);
				if (y != h(c, px, pz, Heightmap.Types.OCEAN_FLOOR_WG)) return Optional.empty();
				min = Math.min(min, y);
				max = Math.max(max, y);
			}
		}
		int sea = c.chunkGenerator().getSeaLevel();
		if (min <= sea || max - min > (R > 20 ? 16 : 6)) return Optional.empty();
		// pelo dell'acqua un po' sotto il punto più basso: il lago sta in una conca
		int livello = min - 2;
		int prof = R > 20 ? 6 + r.nextInt(5) : 2 + r.nextInt(2);
		// niente laghi sopra le grotte: sotto il fondo deve esserci roccia piena per qualche blocco, sennò l'acqua resta appesa
		try {
			for (int k = 0; k < 9; k++) {
				double a = k * Math.PI / 4;
				double f = k == 8 ? 0 : 0.6;
				int px = x + (int) (Math.cos(a) * R * f), pz = z + (int) (Math.sin(a) * R * f);
				var col = c.chunkGenerator().getBaseColumn(px, pz, c.heightAccessor(), c.randomState());
				for (int y = livello - prof - 8; y < livello; y++)
					if (col.getBlock(y).isAir()) return Optional.empty();
			}
		} catch (RuntimeException ex) {
			if (!avvisato) ColoriEstesi.LOG.warn("[riccos] controllo grotte sotto il lago non riuscito", ex);
			avvisato = true;
		}
		Pezzo p = new Pezzo(x, z, R, livello, prof, tipo, r.nextLong());
		return Optional.of(new GenerationStub(new BlockPos(x, livello, z), b -> b.addPiece(p)));
	}

	public static class Pezzo extends StructurePiece {
		final int cx, cz, R, livello, prof;
		final String tipo;
		final long seme;
		final double a1, a2, a3, b1, b2;

		Pezzo(int cx, int cz, int R, int livello, int prof, String tipo, long seme) {
			super(PEZZO, 0, new BoundingBox(cx - R * 2 - 16, livello - prof - 4, cz - R * 2 - 16, cx + R * 2 + 16, livello + 50, cz + R * 2 + 16));
			this.cx = cx;
			this.cz = cz;
			this.R = R;
			this.livello = livello;
			this.prof = prof;
			this.tipo = tipo;
			this.seme = seme;
			RandomSource r = RandomSource.create(seme);
			a1 = r.nextDouble() * 6.3;
			a2 = r.nextDouble() * 6.3;
			a3 = r.nextDouble() * 6.3;
			b1 = 0.18 + r.nextDouble() * 0.17;
			b2 = 0.08 + r.nextDouble() * 0.12;
		}

		public Pezzo(StructurePieceSerializationContext ctx, CompoundTag t) {
			this(t.getIntOr("cx", 0), t.getIntOr("cz", 0), t.getIntOr("r", 10), t.getIntOr("liv", 64), t.getIntOr("prof", 3),
				t.getStringOr("tipo", "lago"), t.getLongOr("seme", 0L));
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag t) {
			t.putInt("cx", cx);
			t.putInt("cz", cz);
			t.putInt("r", R);
			t.putInt("liv", livello);
			t.putInt("prof", prof);
			t.putString("tipo", tipo);
			t.putLong("seme", seme);
		}

		/** raggio della sponda nella direzione dell'angolo: forma irregolare, allungata */
		double raggio(double ang) {
			return R * (1 + b1 * Math.sin(2 * ang + a1) + b2 * Math.sin(3 * ang + a2) + 0.06 * Math.sin(5 * ang + a3));
		}

		/** quanto si è dentro: 1 al centro, 0 sulla riva, negativo fuori (in blocchi/raggio) */
		double dentro(int x, int z) {
			double dx = x - cx, dz = z - cz;
			double d = Math.sqrt(dx * dx + dz * dz);
			// rumore piccolo sulla riva, così non è una curva liscia
			long hsh = (x * 3129871L) ^ (z * 116129781L) ^ seme;
			double j = ((hsh >>> 20) & 7) / 7.0 - 0.5;
			return 1 - (d + j * 1.3) / raggio(Math.atan2(dz, dx));
		}

		@Override
		public void postProcess(WorldGenLevel l, StructureManager sm, ChunkGenerator g, RandomSource r, BoundingBox chunk, ChunkPos cp, BlockPos pivot) {
			BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
			for (int x = chunk.minX(); x <= chunk.maxX(); x++)
				for (int z = chunk.minZ(); z <= chunk.maxZ(); z++) {
					double e = dentro(x, z);
					if (e < -14.0 / R) continue;
					int suolo = l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
					Holder<Biome> bio = l.getBiome(p.set(x, livello, z));
					RandomSource rr = RandomSource.create(seme ^ (x * 341873128712L) ^ (z * 132897987541L));
					if (e > 0) acqua(l, p, x, z, e, suolo, bio, rr);
					else riva(l, p, x, z, -e * R, suolo, bio, rr);
				}
		}

		private void set(WorldGenLevel l, BlockPos p, BlockState s) {
			l.setBlock(p, s, 2);
		}

		/** il fondo, secondo il tipo di lago e il bioma */
		int fx, fz;

		BlockState fondo(Holder<Biome> b, double e, RandomSource r) {
			if (tipo.equals("oasi")) {
				// il fondo dell'oasi: chiazze di fango, sabbia e argilla
				double t = Fiumi.tratto(seme, fx, fz, 6);
				return (t < 0.45 ? Blocks.MUD : t < 0.75 ? Blocks.SAND : Blocks.CLAY).defaultBlockState();
			}
			if (tipo.equals("stagno") || b.is(Biomes.SWAMP) || b.is(Biomes.MANGROVE_SWAMP))
				return r.nextInt(5) == 0 ? Blocks.CLAY.defaultBlockState() : Blocks.MUD.defaultBlockState();
			if (e < 0.18) return r.nextInt(3) == 0 ? Blocks.GRAVEL.defaultBlockState() : Blocks.SAND.defaultBlockState();
			int k = r.nextInt(10);
			if (k < 4) return Blocks.GRAVEL.defaultBlockState();
			if (k < 7) return Blocks.CLAY.defaultBlockState();
			return Blocks.DIRT.defaultBlockState();
		}

		BlockState spiaggia(Holder<Biome> b, RandomSource r) {
			if (tipo.equals("stagno")) return r.nextInt(3) == 0 ? Blocks.MOSS_BLOCK.defaultBlockState() : Blocks.MUD.defaultBlockState();
			if (tipo.equals("oasi")) return r.nextInt(2) == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.MUD.defaultBlockState();
			if (b.is(BiomeTags.IS_TAIGA) || b.is(Biomes.SNOWY_PLAINS) || b.is(Biomes.GROVE))
				return r.nextInt(4) == 0 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.GRAVEL.defaultBlockState();
			return r.nextInt(3) == 0 ? Blocks.GRAVEL.defaultBlockState() : Blocks.SAND.defaultBlockState();
		}

		void acqua(WorldGenLevel l, BlockPos.MutableBlockPos p, int x, int z, double e, int suolo, Holder<Biome> b, RandomSource r) {
			int fondoY = livello - Math.max(1, (int) Math.round(Math.pow(e, 0.6) * prof));
			// via tutto sopra l'acqua (alberi dei chunk vicini compresi, fino a 30 blocchi)
			for (int y = Math.max(suolo, livello) + 30; y > livello; y--) {
				p.set(x, y, z);
				if (!l.getBlockState(p).isAir()) set(l, p, Blocks.AIR.defaultBlockState());
			}
			for (int y = livello; y > fondoY; y--) set(l, p.set(x, y, z), Blocks.WATER.defaultBlockState());
			fx = x;
			fz = z;
			set(l, p.set(x, fondoY, z), fondo(b, e, r));
			// sotto il fondo niente buchi (grotte), sennò l'acqua scappa
			for (int y = fondoY - 1; y > fondoY - 4; y--) {
				p.set(x, y, z);
				if (!l.getBlockState(p).isSolid()) set(l, p, Blocks.STONE.defaultBlockState());   // pietra: se sotto c'è una grotta, il tappo sembra roccia
			}
			int fondale = livello - fondoY;
			// canne nell'acqua bassa, su un lato solo; un po' di alghe sul fondo
			if (fondale == 1 && r.nextInt(3) == 0 && lato(x, z)) tifa(l, p.set(x, fondoY + 1, z));
			else if (fondale >= 3 && r.nextInt(14) == 0) set(l, p.set(x, fondoY + 1, z), Blocks.SEAGRASS.defaultBlockState());
		}

		/** il lato del canneto: un quarto circa della riva */
		boolean lato(int x, int z) {
			double a = Math.atan2(z - cz, x - cx) - a1;
			return Math.cos(a) > 0.35;
		}

		void tifa(WorldGenLevel l, BlockPos p) {
			Block t = BuiltInRegistries.BLOCK.getValue(Names.id("tifa"));
			if (t == Blocks.AIR) return;
			BlockState s = t.defaultBlockState();
			if (!s.hasProperty(DoublePlantBlock.HALF)) return;
			BlockPos su = p.above();
			if (!l.getBlockState(su).isAir()) return;
			BlockState giu = s.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
			if (giu.hasProperty(BlockStateProperties.WATERLOGGED)) giu = giu.setValue(BlockStateProperties.WATERLOGGED, true);
			set(l, p, giu);
			set(l, su, s.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
		}

		/** la riva: d = blocchi fuori dall'acqua. Il terreno scende a gradini verso il lago e lo chiude tutto intorno. */
		void riva(WorldGenLevel l, BlockPos.MutableBlockPos p, int x, int z, double d, int suolo, Holder<Biome> b, RandomSource r) {
			// a filo dell'acqua per il primo blocco e mezzo, poi sale piano: dal lago si esce camminando
			int alto = livello + (int) (d * 0.7);
			if (suolo > alto) {
				// abbasso la riva: tolgo quello che sta sopra, la cima diventa erba (o spiaggia vicino all'acqua)
				for (int y = suolo + 30; y > alto; y--) {
					p.set(x, y, z);
					if (!l.getBlockState(p).isAir()) set(l, p, Blocks.AIR.defaultBlockState());
				}
				suolo = alto;
			} else if (suolo < livello && d < 3) {
				// il terreno è più basso dell'acqua: alzo un argine per tenerla dentro
				for (int y = suolo + 1; y <= livello; y++) set(l, p.set(x, y, z), Blocks.DIRT.defaultBlockState());
				suolo = livello;
			}
			p.set(x, suolo, z);
			BlockState cima = l.getBlockState(p);
			if (!(cima.is(Blocks.GRASS_BLOCK) || cima.is(Blocks.DIRT) || cima.is(Blocks.COARSE_DIRT) || cima.is(Blocks.PODZOL) || cima.is(Blocks.SAND)
				|| cima.is(Blocks.RED_SAND) || cima.is(Blocks.MUD) || cima.is(Blocks.STONE) || cima.is(Blocks.SNOW_BLOCK) || cima.is(Blocks.GRAVEL)))
				return;
			if (d < 1.6 && suolo <= livello + 2) set(l, p, spiaggia(b, r));
			else if (cima.is(Blocks.DIRT) || cima.is(Blocks.STONE)) set(l, p, (tipo.equals("oasi") ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK).defaultBlockState());
			// sotto la cima terra, non aria (dopo aver abbassato può restare un buco)
			BlockState sopra = l.getBlockState(p);
			// piante sulla riva: canna da zucchero accanto all'acqua, erba e felci più in là
			BlockPos su = p.above();
			if (!l.getBlockState(su).isAir()) return;
			if (d < 1.6 && r.nextInt(4) == 0 && Blocks.SUGAR_CANE.defaultBlockState().canSurvive(l, su)) {
				int h = 1 + r.nextInt(3);
				for (int k = 0; k < h; k++) set(l, su.above(k), Blocks.SUGAR_CANE.defaultBlockState());
			} else if (sopra.is(Blocks.GRASS_BLOCK) && r.nextInt(3) == 0)
				set(l, su, (tipo.equals("stagno") && r.nextInt(2) == 0 ? Blocks.FERN : Blocks.SHORT_GRASS).defaultBlockState());
		}
	}
}

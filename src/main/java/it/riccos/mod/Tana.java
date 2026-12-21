package it.riccos.mod;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.List;
import java.util.Optional;

/** Le tane come strutture vere: così si trovano con /locate structure riccos:tana_... */
public class Tana extends Structure {
	public static final MapCodec<Tana> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i),
		Codec.STRING.listOf().fieldOf("tane").forGetter(t -> t.tane)).apply(i, Tana::new));
	public static StructureType<Tana> TIPO;
	public static StructurePieceType PEZZO;
	private final List<String> tane;

	public Tana(StructureSettings s, List<String> tane) {
		super(s);
		this.tane = tane;
	}

	public static void registra() {
		TIPO = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Identifier.fromNamespaceAndPath("riccos", "tana"), () -> CODEC);
		PEZZO = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Identifier.fromNamespaceAndPath("riccos", "tana"), (StructurePieceType) Pezzo::new);
	}

	@Override
	public StructureType<?> type() { return TIPO; }

	private static int h(GenerationContext c, int x, int z, Heightmap.Types t) {
		return c.chunkGenerator().getFirstFreeHeight(x, z, t, c.heightAccessor(), c.randomState());
	}

	@Override
	protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
		RandomSource r = c.random();
		String nome = tane.get(r.nextInt(tane.size()));
		Rotation rot = Rotation.getRandom(r);
		var tpl = c.structureTemplateManager().get(Identifier.fromNamespaceAndPath("riccos", "tane/" + nome));
		if (tpl.isEmpty()) return Optional.empty();
		var dim = tpl.get().getSize();
		// provo qualche colonna del chunk: serve terreno piatto e asciutto
		for (int prova = 0; prova < 6; prova++) {
			int x = c.chunkPos().getMinBlockX() + 4 + r.nextInt(8), z = c.chunkPos().getMinBlockZ() + 4 + r.nextInt(8);
			int y = h(c, x, z, Heightmap.Types.WORLD_SURFACE_WG);
			if (y != h(c, x, z, Heightmap.Types.OCEAN_FLOOR_WG)) continue; // sott'acqua no
			boolean piatto = true;
			BlockPos base = new BlockPos(x, y - 3, z);
			for (BlockPos k : new BlockPos[]{new BlockPos(0, 0, 0), new BlockPos(dim.getX() - 1, 0, 0), new BlockPos(0, 0, dim.getZ() - 1), new BlockPos(dim.getX() - 1, 0, dim.getZ() - 1)}) {
				BlockPos q = base.offset(StructureTemplate.transform(k, Mirror.NONE, rot, BlockPos.ZERO));
				if (Math.abs(h(c, q.getX(), q.getZ(), Heightmap.Types.WORLD_SURFACE_WG) - y) > 1) { piatto = false; break; }
			}
			if (!piatto) continue;
			BlockPos pos = new BlockPos(x, y, z);
			return Optional.of(new GenerationStub(pos, b -> b.addPiece(new Pezzo(x, y, z, nome, rot))));
		}
		return Optional.empty();
	}

	/** Un solo pezzo grande una colonna: lo lavora solo il chunk dove sta l'entrata, che piazza tutta la tana. */
	public static class Pezzo extends StructurePiece {
		private final String nome;
		private final Rotation rot;

		Pezzo(int x, int y, int z, String nome, Rotation rot) {
			super(PEZZO, 0, new BoundingBox(x, y - 6, z, x, y + 1, z));
			this.nome = nome;
			this.rot = rot;
		}

		public Pezzo(StructurePieceSerializationContext ctx, CompoundTag t) {
			super(PEZZO, t);
			this.nome = t.getStringOr("nome", "tana_1");
			this.rot = Rotation.values()[Math.floorMod(t.getIntOr("rot", 0), 4)];
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag t) {
			t.putString("nome", nome);
			t.putInt("rot", rot.ordinal());
		}

		@Override
		public void postProcess(WorldGenLevel l, StructureManager sm, ChunkGenerator g, RandomSource r, BoundingBox chunk, ChunkPos cp, BlockPos pivot) {
			int x = boundingBox.minX(), z = boundingBox.minZ();
			if (x < chunk.minX() || x > chunk.maxX() || z < chunk.minZ() || z > chunk.maxZ()) return;
			Natura2.tanaQui(l, r, x, z, nome, rot);
		}
	}
}

package it.riccos.mod;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;

import java.util.Optional;

/** Rovine dell'End: struttura jigsaw normale che nasce solo dove sotto c'è tutta isola (niente bordi sul vuoto). */
public class RovineEnd extends Structure {
	public static final MapCodec<RovineEnd> CODEC = JigsawStructure.CODEC.xmap(RovineEnd::new, p -> p.dentro);
	public static StructureType<RovineEnd> TIPO;
	private final JigsawStructure dentro;

	public RovineEnd(JigsawStructure dentro) {
		super(new StructureSettings(dentro.biomes(), dentro.spawnOverrides(), dentro.step(), dentro.terrainAdaptation()));
		this.dentro = dentro;
	}

	public static void registra() {
		TIPO = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Identifier.fromNamespaceAndPath("riccos", "end_ruins"), () -> CODEC);
	}

	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
		int x = ctx.chunkPos().getMinBlockX(), z = ctx.chunkPos().getMinBlockZ();
		// la rovina può girare in tutti i versi: controllo il punto di partenza e quattro punti a 16 blocchi in diagonale
		for (int[] d : new int[][]{{0, 0}, {16, 16}, {-16, 16}, {16, -16}, {-16, -16}})
			if (ctx.chunkGenerator().getFirstOccupiedHeight(x + d[0], z + d[1], Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState()) < 45)
				return Optional.empty();
		Optional<GenerationStub> stub = dentro.findGenerationPoint(ctx);
		if (stub.isEmpty()) return stub;
		// la rovina deve stare dentro al terreno: la metto poco sotto l'altezza mediana del terreno sotto di lei
		// (il pavimento della tenda è lo strato 3 del file, quindi la tenda finisce a livello del terreno e il resto sotto)
		var builder = stub.get().getPiecesBuilder();
		var bb = builder.getBoundingBox();
		int[] h = new int[9];
		int k = 0;
		for (int i = 0; i < 3; i++)
			for (int j = 0; j < 3; j++)
				h[k++] = ctx.chunkGenerator().getFirstOccupiedHeight(bb.minX() + (bb.maxX() - bb.minX()) * i / 2, bb.minZ() + (bb.maxZ() - bb.minZ()) * j / 2,
					Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
		java.util.Arrays.sort(h);
		int dy = (h[4] - 1) - (bb.minY() + 3); // alla mediana: la tenda a livello del terreno
		builder.offsetPiecesVertically(dy);
		return Optional.of(new GenerationStub(stub.get().position().offset(0, dy, 0), com.mojang.datafixers.util.Either.right(builder)));
	}

	/**
	 * Dopo aver piazzato la rovina: dove la cima della rovina è aria (sopra il cratere e la tenda),
	 * tolgo l'end stone dell'isola che resta più in alto, così cratere e tenda si vedono da fuori.
	 */
	@Override
	public void afterPlace(net.minecraft.world.level.WorldGenLevel l, net.minecraft.world.level.StructureManager sm, net.minecraft.world.level.chunk.ChunkGenerator g,
			net.minecraft.util.RandomSource r, net.minecraft.world.level.levelgen.structure.BoundingBox chunk, net.minecraft.world.level.ChunkPos cp,
			net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer pezzi) {
		var bb = pezzi.calculateBoundingBox();
		int cima = bb.maxY();
		for (int x = Math.max(bb.minX(), chunk.minX()); x <= Math.min(bb.maxX(), chunk.maxX()); x++)
			for (int z = Math.max(bb.minZ(), chunk.minZ()); z <= Math.min(bb.maxZ(), chunk.maxZ()); z++) {
				net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(x, cima, z);
				var top = l.getBlockState(p);
				if (!top.isAir() && !top.is(net.minecraft.tags.BlockTags.WOOL_CARPETS) && !top.getBlock().getDescriptionId().contains("wool_slab")) continue;
				for (int k = 1; k <= 40; k++) {
					var s = l.getBlockState(p.above(k));
					if (s.isAir()) break;
					if (s.is(net.minecraft.world.level.block.Blocks.END_STONE) || s.is(net.minecraft.world.level.block.Blocks.CHORUS_PLANT) || s.is(net.minecraft.world.level.block.Blocks.CHORUS_FLOWER))
						l.setBlock(p.above(k), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
					else break;
				}
			}
		// pezzi di end stone rimasti a mezz'aria (sopra i crateri o ai bordi): li tolgo, colonna per colonna
		var END = net.minecraft.world.level.block.Blocks.END_STONE;
		for (int x = Math.max(bb.minX() - 3, chunk.minX()); x <= Math.min(bb.maxX() + 3, chunk.maxX()); x++)
			for (int z = Math.max(bb.minZ() - 3, chunk.minZ()); z <= Math.min(bb.maxZ() + 3, chunk.maxZ()); z++) {
				boolean vuoto = false;
				for (int y = bb.minY() - 2; y <= cima + 16; y++) {
					net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(x, y, z);
					var s = l.getBlockState(p);
					if (s.isAir()) vuoto = true;
					else if (s.is(END) || s.is(net.minecraft.world.level.block.Blocks.CHORUS_PLANT) || s.is(net.minecraft.world.level.block.Blocks.CHORUS_FLOWER)) {
						// end stone con sotto il vuoto: è sospesa, via (e tutto quello che le sta sopra, fino al prossimo vuoto)
						if (vuoto) l.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
					} else vuoto = false; // un blocco della rovina regge quello che c'è sopra
				}
			}
	}

	@Override
	public StructureType<?> type() { return TIPO; }
}

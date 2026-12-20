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
	private static int contati = 0;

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
		int dy = (h[2] - 1) - (bb.minY() + 3); // un po' sotto la mediana: meglio affondata che sporgente
		builder.offsetPiecesVertically(dy);
		if (contati < 30) {
			contati++;
			for (var pz : builder.build().pieces())
				if (pz instanceof net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece pe)
					org.slf4j.LoggerFactory.getLogger("riccos").info("[rovine] variante {}", pe.getElement());
		}
		return Optional.of(new GenerationStub(stub.get().position().offset(0, dy, 0), com.mojang.datafixers.util.Either.right(builder)));
	}

	@Override
	public StructureType<?> type() { return TIPO; }
}

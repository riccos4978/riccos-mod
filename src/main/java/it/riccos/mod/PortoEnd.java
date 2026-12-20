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

/** Porto dell'End: una struttura jigsaw normale (porto + nave agganciata al molo),
 *  che però nasce solo dove c'è un'isola sotto, non nel vuoto. */
public class PortoEnd extends Structure {
	public static final MapCodec<PortoEnd> CODEC = JigsawStructure.CODEC.xmap(PortoEnd::new, p -> p.dentro);
	public static StructureType<PortoEnd> TIPO;
	private final JigsawStructure dentro;

	public PortoEnd(JigsawStructure dentro) {
		super(new StructureSettings(dentro.biomes(), dentro.spawnOverrides(), dentro.step(), dentro.terrainAdaptation()));
		this.dentro = dentro;
	}

	public static void registra() {
		TIPO = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Identifier.fromNamespaceAndPath("riccos", "end_harbor"), () -> CODEC);
	}

	private static int altezza(GenerationContext ctx, int x, int z) {
		return ctx.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
	}

	/** Punti campione di un riquadro: angoli, centro e metà dei lati. */
	private static int[][] campioni(net.minecraft.world.level.levelgen.structure.BoundingBox bb) {
		int x0 = bb.minX(), x1 = bb.maxX(), z0 = bb.minZ(), z1 = bb.maxZ(), xm = (x0 + x1) / 2, zm = (z0 + z1) / 2;
		return new int[][]{{x0, z0}, {x1, z0}, {x0, z1}, {x1, z1}, {xm, zm}, {xm, z0}, {xm, z1}, {x0, zm}, {x1, zm}};
	}

	/**
	 * Il porto deve stare sul bordo di un'isola: il porto sulla terra e la nave nel vuoto.
	 * Provo qualche posizione vicino al chunk e le rotazioni finché la nave finisce sul vuoto.
	 */
	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
		int[] passi = {0, 16, -16, 32, -32};
		for (int ox : passi)
			for (int oz : passi) {
				net.minecraft.world.level.ChunkPos cp = new net.minecraft.world.level.ChunkPos(ctx.chunkPos().x() + ox / 16, ctx.chunkPos().z() + oz / 16);
				int x = cp.getMinBlockX(), z = cp.getMinBlockZ();
				// prima un controllo veloce: serve terra qui
				if (altezza(ctx, x, z) < 45) continue;
				GenerationContext c = new GenerationContext(ctx.registryAccess(), ctx.chunkGenerator(), ctx.biomeSource(), ctx.climateSampler(), ctx.noiseBiomeResolver(),
					ctx.randomState(), ctx.structureTemplateManager(), ctx.random(), ctx.seed(), cp, ctx.heightAccessor(), ctx.validBiome());
				for (int prova = 0; prova < 4; prova++) {
					Optional<GenerationStub> stub = dentro.findGenerationPoint(c);
					if (stub.isEmpty()) continue;
					var builder = stub.get().getPiecesBuilder();
					net.minecraft.world.level.levelgen.structure.StructurePiece porto = null, nave = null;
					for (var pz : builder.build().pieces()) {
						if (pz instanceof net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece pe && pe.getElement().toString().contains("riccos:end_harbor/ship")) nave = pz;
						else if (porto == null) porto = pz;
					}
					if (porto == null || nave == null) continue;
					// il porto tutto sulla terra
					int terra = 0, cima = Integer.MIN_VALUE;
					for (int[] q : campioni(porto.getBoundingBox())) {
						int h = altezza(ctx, q[0], q[1]);
						if (h >= 45) { terra++; cima = Math.max(cima, h); }
					}
					if (terra < 6) continue;
					// la nave tutta sul vuoto
					// (controllo una griglia fitta, un po' più larga della nave, così non taglia il bordo dell'isola)
					var bn = nave.getBoundingBox();
					boolean libera = true;
					for (int i = 0; i <= 5 && libera; i++)
						for (int j = 0; j <= 6 && libera; j++) {
							int qx = bn.minX() - 2 + (bn.maxX() - bn.minX() + 4) * i / 5, qz = bn.minZ() - 2 + (bn.maxZ() - bn.minZ() + 4) * j / 6;
							if (altezza(ctx, qx, qz) >= 20) libera = false;
						}
					if (!libera) continue;
					// il pavimento del porto sopra il punto più alto del terreno, così niente resta sepolto
					int dy = cima - porto.getBoundingBox().minY();
					builder.offsetPiecesVertically(dy);
					return Optional.of(new GenerationStub(stub.get().position().offset(0, dy, 0), com.mojang.datafixers.util.Either.right(builder)));
				}
			}
		return Optional.empty();
	}

	@Override
	public StructureType<?> type() { return TIPO; }
}

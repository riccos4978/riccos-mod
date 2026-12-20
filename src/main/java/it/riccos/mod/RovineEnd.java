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
		return dentro.findGenerationPoint(ctx);
	}

	@Override
	public StructureType<?> type() { return TIPO; }
}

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
		TIPO = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Identifier.fromNamespaceAndPath("riccos", "porto_end"), () -> CODEC);
	}

	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
		int x = ctx.chunkPos().getMinBlockX(), z = ctx.chunkPos().getMinBlockZ();
		int terra = 0;
		for (int[] d : new int[][]{{0, 0}, {8, 8}, {-8, 8}, {8, -8}, {-8, -8}}) {
			int y = ctx.chunkGenerator().getFirstOccupiedHeight(x + d[0], z + d[1], Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
			if (y >= 45) terra++;
		}
		// serve terra sotto il porto (il centro e quasi tutto intorno)
		if (terra < 4) return Optional.empty();
		return dentro.findGenerationPoint(ctx);
	}

	@Override
	public StructureType<?> type() { return TIPO; }
}

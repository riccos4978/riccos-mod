package it.riccos.mod.mixin;

import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** La nave del porto dell'End resta sospesa nel vuoto: il terreno si adatta solo sotto il porto. */
@Mixin(Beardifier.class)
public class BeardifierMixin {
	@Redirect(method = "forStructuresInChunk", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/structure/pools/StructurePoolElement;getProjection()Lnet/minecraft/world/level/levelgen/structure/pools/StructureTemplatePool$Projection;"))
	private static StructureTemplatePool.Projection riccos$naveSospesa(StructurePoolElement e) {
		StructureTemplatePool.Projection p = e.getProjection();
		if (p == StructureTemplatePool.Projection.RIGID && e.toString().contains("riccos:end_harbor/ship")) return StructureTemplatePool.Projection.TERRAIN_MATCHING;
		return p;
	}
}

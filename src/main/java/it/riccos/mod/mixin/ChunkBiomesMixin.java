package it.riccos.mod.mixin;

import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Quando il chunk sceglie i biomi: dove il fiume vanilla è molto largo diventa lago. */
@Mixin(ChunkAccess.class)
public abstract class ChunkBiomesMixin {
	@ModifyVariable(method = "fillBiomes", at = @At("HEAD"), argsOnly = true)
	private BiomeResolver riccos$lago(BiomeResolver r) {
		return it.riccos.mod.FiumiMod.avvolgi(r);
	}
}

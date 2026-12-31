package it.riccos.mod.mixin;

import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Quando il chunk sceglie i biomi (a quarti di chunk): dove il fiume vanilla è molto largo diventa lago. */
@Mixin(ChunkGenerator.class)
public abstract class ChunkBiomesMixin {
	@Inject(method = "doCreateNoiseBiomes", at = @At("HEAD"))
	private void riccos$stato(Blender b, RandomState rs, ProtoChunk c, PalettedContainerFactory f, CallbackInfo ci) {
		it.riccos.mod.FiumiMod.STATO.set(rs);
	}

	@ModifyArg(method = "doCreateNoiseBiomes", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/ProtoChunk;fillNoiseBiomesFromNoise(Lnet/minecraft/world/level/chunk/PalettedContainerFactory;Lnet/minecraft/world/level/biome/NoiseBiomeResolver;)V"), index = 1)
	private NoiseBiomeResolver riccos$lago(NoiseBiomeResolver r) {
		return it.riccos.mod.FiumiMod.avvolgi(r, ((ChunkGenerator) (Object) this).getBiomeSource());
	}
}

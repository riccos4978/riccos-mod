package it.riccos.mod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Quando nevica sopra un abete, le foglie in cima diventano innevate. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelNeveMixin {
	@Inject(method = "tickPrecipitation", at = @At("HEAD"), require = 0)
	private void riccos$neveSugliAbeti(BlockPos pos, CallbackInfo ci) {
		ServerLevel l = (ServerLevel) (Object) this;
		it.riccos.mod.Natura2.nevica(l, l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos));
	}
}

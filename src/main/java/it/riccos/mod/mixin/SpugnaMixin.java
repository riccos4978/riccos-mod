package it.riccos.mod.mixin;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SpongeBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** La spugna colorata, quando assorbe, diventa la sua bagnata e non quella gialla. */
@Mixin(SpongeBlock.class)
public abstract class SpugnaMixin {
	@Redirect(method = "tryAbsorbWater", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;WET_SPONGE:Lnet/minecraft/world/level/block/Block;"))
	private Block riccos$bagnata() {
		return it.riccos.mod.Spugne.bagnata(this);
	}
}

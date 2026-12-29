package it.riccos.mod.mixin;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WetSpongeBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Nel Nether la spugna colorata bagnata si asciuga nella sua asciutta. */
@Mixin(WetSpongeBlock.class)
public abstract class SpugnaBagnataMixin {
	@Redirect(method = "onPlace", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;SPONGE:Lnet/minecraft/world/level/block/Block;"))
	private Block riccos$asciutta() {
		return it.riccos.mod.Spugne.asciutta(this);
	}
}

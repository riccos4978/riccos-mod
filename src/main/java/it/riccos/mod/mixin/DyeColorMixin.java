package it.riccos.mod.mixin;

import java.util.Arrays;
import java.util.Locale;

import it.riccos.mod.ColoriDati;
import net.minecraft.world.item.DyeColor;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Aggiunge i colori della mod a DyeColor, subito dopo i 16 vanilla e prima che Minecraft costruisca i codec:
 * così bordeaux, corallo, salvia e ocra si salvano, viaggiano in rete e si usano negli stendardi come gli altri.
 */
@Mixin(DyeColor.class)
public abstract class DyeColorMixin {
	@Shadow
	@Final
	@Mutable
	private static DyeColor[] $VALUES;

	@Inject(method = "<clinit>", at = @At(value = "FIELD", opcode = Opcodes.PUTSTATIC, target = "Lnet/minecraft/world/item/DyeColor;$VALUES:[Lnet/minecraft/world/item/DyeColor;", shift = At.Shift.AFTER))
	private static void riccos$coloriNuovi(CallbackInfo ci) {
		DyeColor[] tutti = Arrays.copyOf($VALUES, $VALUES.length + ColoriDati.NOMI.length);
		for (int i = 0; i < ColoriDati.NOMI.length; i++) {
			int n = $VALUES.length + i;
			tutti[n] = DyeColorInvoker.riccos$nuovo(ColoriDati.NOMI[i].toUpperCase(Locale.ROOT), n, n, ColoriDati.NOMI[i]);
		}
		$VALUES = tutti;
	}
}

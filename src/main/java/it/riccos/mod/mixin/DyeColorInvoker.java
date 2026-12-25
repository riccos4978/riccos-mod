package it.riccos.mod.mixin;

import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Costruttore di DyeColor, per creare i colori della mod. */
@Mixin(DyeColor.class)
public interface DyeColorInvoker {
	@Invoker("<init>")
	static DyeColor riccos$nuovo(String nomeInterno, int ordinale, int id, String nome) {
		throw new AssertionError();
	}
}

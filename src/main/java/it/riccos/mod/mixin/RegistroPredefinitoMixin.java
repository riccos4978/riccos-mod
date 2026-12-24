package it.riccos.mod.mixin;

import it.riccos.mod.Nomi;
import net.minecraft.core.DefaultedMappedRegistry;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Come RegistroMixin, per i registri di blocchi e oggetti, che riscrivono queste due ricerche. */
@Mixin(DefaultedMappedRegistry.class)
public abstract class RegistroPredefinitoMixin {
	private static Identifier riccos$nuovo(Identifier id) {
		if (id == null || !id.getNamespace().equals("riccos")) return id;
		String n = Nomi.nuovo(id.getPath());
		return n.equals(id.getPath()) ? id : Identifier.fromNamespaceAndPath("riccos", n);
	}

	@ModifyVariable(method = "getValue(Lnet/minecraft/resources/Identifier;)Ljava/lang/Object;", at = @At("HEAD"), argsOnly = true)
	private Identifier riccos$getValue(Identifier id) { return riccos$nuovo(id); }

	@ModifyVariable(method = "getOptional(Lnet/minecraft/resources/Identifier;)Ljava/util/Optional;", at = @At("HEAD"), argsOnly = true)
	private Identifier riccos$getOptional(Identifier id) { return riccos$nuovo(id); }
}

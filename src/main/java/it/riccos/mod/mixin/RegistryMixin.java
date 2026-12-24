package it.riccos.mod.mixin;

import it.riccos.mod.Names;
import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Mondi salvati prima dei nomi in inglese: quando il gioco cerca riccos:vaso_red trova riccos:red_vase.
 * Vale per blocchi, oggetti, blocchi con dati e tutto il resto della mod (la tabella è in Names).
 */
@Mixin(MappedRegistry.class)
public abstract class RegistryMixin {
	private static Identifier riccos$nuovo(Identifier id) {
		if (id == null || !id.getNamespace().equals("riccos")) return id;
		String n = Names.nuovo(id.getPath());
		return n.equals(id.getPath()) ? id : Identifier.fromNamespaceAndPath("riccos", n);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static ResourceKey riccos$nuovo(ResourceKey k) {
		if (k == null) return null;
		Identifier n = riccos$nuovo(k.identifier());
		return n == k.identifier() ? k : ResourceKey.create(k.registryKey(), n);
	}

	@ModifyVariable(method = "get(Lnet/minecraft/resources/Identifier;)Ljava/util/Optional;", at = @At("HEAD"), argsOnly = true)
	private Identifier riccos$get(Identifier id) { return riccos$nuovo(id); }

	@ModifyVariable(method = "getValue(Lnet/minecraft/resources/Identifier;)Ljava/lang/Object;", at = @At("HEAD"), argsOnly = true)
	private Identifier riccos$getValue(Identifier id) { return riccos$nuovo(id); }

	@ModifyVariable(method = "containsKey(Lnet/minecraft/resources/Identifier;)Z", at = @At("HEAD"), argsOnly = true)
	private Identifier riccos$contiene(Identifier id) { return riccos$nuovo(id); }

	@ModifyVariable(method = "get(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;", at = @At("HEAD"), argsOnly = true)
	private ResourceKey<?> riccos$getChiave(ResourceKey<?> k) { return riccos$nuovo(k); }

	@ModifyVariable(method = "getValue(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;", at = @At("HEAD"), argsOnly = true)
	private ResourceKey<?> riccos$getValueChiave(ResourceKey<?> k) { return riccos$nuovo(k); }

	@ModifyVariable(method = "containsKey(Lnet/minecraft/resources/ResourceKey;)Z", at = @At("HEAD"), argsOnly = true)
	private ResourceKey<?> riccos$contieneChiave(ResourceKey<?> k) { return riccos$nuovo(k); }
}

package it.riccos.mod.mixin;

import it.riccos.mod.VasoBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vaso rotto (con spada, ascia, piccone...): le facce lisce ridanno il mattone, come in vanilla.
 * Noi salviamo i vasi lisci senza mattoni (così si impilano), quindi i mattoni li rimettiamo qui.
 * Un vaso colorato ridà anche la sua tinta.
 */
@Mixin(DecoratedPotBlock.class)
public abstract class DecoratedPotBlockMixin {
	@Inject(method = "getDrops", at = @At("RETURN"), cancellable = true)
	private void riccos$cocci(BlockState s, LootParams.Builder b, CallbackInfoReturnable<List<ItemStack>> cir) {
		if (!s.getValue(DecoratedPotBlock.CRACKED)) return;
		if (!(b.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof DecoratedPotBlockEntity be)) return;
		PotDecorations d = be.getDecorations();
		int mattoni = 0;
		for (var faccia : List.of(d.back(), d.left(), d.right(), d.front())) if (faccia.isEmpty()) mattoni++;
		List<ItemStack> l = new ArrayList<>(cir.getReturnValue());
		if (mattoni > 0) l.add(new ItemStack(Items.BRICK, mattoni));
		String c = VasoBlock.colore(s);
		if (c != null) {
			var tinta = BuiltInRegistries.ITEM.getOptional(Identifier.withDefaultNamespace(c + "_dye"));
			tinta.ifPresent(t -> l.add(new ItemStack(t)));
		}
		cir.setReturnValue(l);
	}
}

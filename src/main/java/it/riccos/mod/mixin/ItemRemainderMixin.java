package it.riccos.mod.mixin;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** I cocci restano nel banco da lavoro (per fare il coccio crudo il coccio originale non si consuma). */
@Mixin(Item.class)
public abstract class ItemRemainderMixin {
	@Inject(method = "getCraftingRemainder", at = @At("HEAD"), cancellable = true)
	private void riccos$coccioResta(CallbackInfoReturnable<ItemStackTemplate> cir) {
		Item self = (Item) (Object) this;
		if (self.builtInRegistryHolder().is(ItemTags.DECORATED_POT_SHERDS)) cir.setReturnValue(new ItemStackTemplate(self));
	}
}

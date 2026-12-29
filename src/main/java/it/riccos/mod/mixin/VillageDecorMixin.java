package it.riccos.mod.mixin;

import com.mojang.datafixers.util.Either;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Le case dei villaggi vanilla passano anche dal processore che le arreda coi blocchi della mod. */
@Mixin(SinglePoolElement.class)
public abstract class VillageDecorMixin {
	@Shadow
	@Final
	protected Either<Identifier, StructureTemplate> template;

	@Inject(method = "getSettings", at = @At("RETURN"))
	private void riccos$arreda(Rotation r, BoundingBox b, LiquidSettings l, boolean k, CallbackInfoReturnable<StructurePlaceSettings> cir) {
		template.left().ifPresent(id -> {
			it.riccos.mod.VillageDecor d = it.riccos.mod.VillageDecor.per(id);
			if (d != null) cir.getReturnValue().addProcessor(d);
		});
	}
}

package it.riccos.mod.mixin;

import it.riccos.mod.FornoMenu;
import it.riccos.mod.FornoScreen;
import it.riccos.mod.TornioMenu;
import it.riccos.mod.TornioScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Collega le schermate di forno e tornio ai loro menu (in snapshot 8 è un registro). */
@Mixin(MenuScreens.class)
public abstract class MenuScreensMixin {
	@Inject(method = "bootstrap", at = @At("TAIL"))
	private static void riccos$schermate(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> reg, CallbackInfo ci) {
		MenuScreens.ScreenConstructor<FornoMenu, FornoScreen> forno = FornoScreen::new;
		MenuScreens.ScreenConstructor<TornioMenu, TornioScreen> tornio = TornioScreen::new;
		Registry.register(reg, Identifier.fromNamespaceAndPath("riccos", "forno_vasaio"), forno);
		Registry.register(reg, Identifier.fromNamespaceAndPath("riccos", "tornio"), tornio);
		MenuScreens.ScreenConstructor<it.riccos.mod.Cucina.PentolaMenu, it.riccos.mod.CucinaScreens.Pentola> pentola = it.riccos.mod.CucinaScreens.Pentola::new;
		MenuScreens.ScreenConstructor<it.riccos.mod.Cucina.TagliereMenu, it.riccos.mod.CucinaScreens.Tagliere> tagliere = it.riccos.mod.CucinaScreens.Tagliere::new;
		Registry.register(reg, Identifier.fromNamespaceAndPath("riccos", "pentola"), pentola);
		Registry.register(reg, Identifier.fromNamespaceAndPath("riccos", "tagliere"), tagliere);
		@SuppressWarnings({"rawtypes", "unchecked"})
		MenuScreens.ScreenConstructor segheria = (m, inv, t) -> new net.minecraft.client.gui.screens.inventory.StonecutterScreen((net.minecraft.world.inventory.StonecutterMenu) m, inv, t);
		Registry.register(reg, Identifier.fromNamespaceAndPath("riccos", "segheria"), segheria);
	}
}

package it.riccos.mod.mixin;

import it.riccos.mod.Names;
import it.riccos.mod.KilnMenu;
import it.riccos.mod.KilnScreen;
import it.riccos.mod.PotteryWheelMenu;
import it.riccos.mod.PotteryWheelScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Collega le schermate di forno e tornio ai loro menu (in snapshot 8 è un registro). */
@Mixin(MenuScreens.class)
public abstract class MenuScreensMixin {
	@Inject(method = "bootstrap", at = @At("TAIL"))
	private static void riccos$schermate(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> reg, CallbackInfo ci) {
		MenuScreens.ScreenConstructor<KilnMenu, KilnScreen> forno = KilnScreen::new;
		MenuScreens.ScreenConstructor<PotteryWheelMenu, PotteryWheelScreen> tornio = PotteryWheelScreen::new;
		Registry.register(reg, Names.id("forno_vasaio"), forno);
		Registry.register(reg, Names.id("tornio"), tornio);
		MenuScreens.ScreenConstructor<it.riccos.mod.Kitchen.PentolaMenu, it.riccos.mod.KitchenScreens.Pentola> pentola = it.riccos.mod.KitchenScreens.Pentola::new;
		Registry.register(reg, Names.id("pentola"), pentola);
		MenuScreens.ScreenConstructor<it.riccos.mod.Tavolozza.Menu, it.riccos.mod.TavolozzaScreen> tavolozza = it.riccos.mod.TavolozzaScreen::new;
		Registry.register(reg, Names.id("palette"), tavolozza);
		@SuppressWarnings({"rawtypes", "unchecked"})
		MenuScreens.ScreenConstructor segheria = (m, inv, t) -> new net.minecraft.client.gui.screens.inventory.StonecutterScreen((net.minecraft.world.inventory.StonecutterMenu) m, inv, t);
		Registry.register(reg, Names.id("segheria"), segheria);
	}
}

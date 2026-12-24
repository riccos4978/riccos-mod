package it.riccos.mod;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Kitchen mediterranea: olive, olio, salamoia, focaccia e insalata alle olive, fragole con panna, macedonia con fragole e fichi. */
public class Kitchen4 {
	public static Item OLIVE;

	public static void registra() {
		OLIVE = Kitchen2.piatto("olive", 1, 0.6F, null, 64);
		Item barattolo = Kitchen3.it("barattolo_vuoto"), bott = Kitchen3.it("bottiglia_allungata");
		Item salamoia = Kitchen2.piatto("olive_in_salamoia", 5, 6, barattolo, 16);
		Item olio = Kitchen2.reg("olio_oliva", new Item(Kitchen2.ip("olio_oliva").stacksTo(16).craftRemainder(bott)));
		Item focOl = Kitchen2.piatto("focaccia_olive", 8, 8, null, 16);
		Item insOl = Kitchen2.piatto("insalata_olive", 7, 7, Items.BOWL, 16);
		Item fraPan = Kitchen2.piatto("fragole_con_panna", 6, 7, Items.BOWL, 16);
		Item sale = Kitchen3.it("sale"), pomodoro = Kitchen3.it("pomodoro"), lattuga = Kitchen3.it("lattuga"),
			focaccia = Kitchen3.it("focaccia"), brus = Kitchen3.it("bruschetta"), mace = Kitchen3.it("macedonia");

		var P = Kitchen.PENTOLA;
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.di(OLIVE), Kitchen.di(OLIVE), Kitchen.di(OLIVE), Kitchen.di(sale)), barattolo, salamoia, 1, 300));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.di(OLIVE), Kitchen.di(OLIVE), Kitchen.di(OLIVE), Kitchen.di(OLIVE)), bott, olio, 1, 200));
		for (Kitchen.RicettaPentola r : List.of(P.get(P.size() - 2), P.get(P.size() - 1))) Kitchen.CONTENITORE.put(r.risultato(), r.contenitore());

		// risotto ai porcini (pentola) e frullato di fragole (tagliere, torna la bottiglia)
		Item risPor = Kitchen2.piatto("risotto_porcini", 8, 9, Items.BOWL, 16);
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.di(Kitchen3.it("riso"), Kitchen3.it("riso_cotto")), Kitchen.di(Kitchen3.it("porcini")), Kitchen.di(Kitchen3.it("porcini")), Kitchen.di(Kitchen3.it("cipolla"))), Items.BOWL, risPor, 1, 200));
		Kitchen.CONTENITORE.put(risPor, Items.BOWL);
		Item frull = Kitchen3.reg("frullato_fragole", new Item(Kitchen3.ip("frullato_fragole").stacksTo(16)
			.food(Kitchen3.cibo(3, 4), net.minecraft.world.item.component.Consumables.DEFAULT_DRINK).usingConvertsTo(bott)));

		var T = Kitchen.TAGLIERE;
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.di(bott), Kitchen.di(RiccosMod.FRAGOLE), Kitchen.di(RiccosMod.FRAGOLE), Kitchen.di(Items.MILK_BUCKET), Kitchen.di(Items.SUGAR)), frull, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.di(Items.BREAD), Kitchen.di(pomodoro), Kitchen.di(olio)), brus, 2));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.di(focaccia), Kitchen.di(OLIVE), Kitchen.di(OLIVE), Kitchen.di(olio)), focOl, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.di(Items.BOWL), Kitchen.di(lattuga), Kitchen.di(pomodoro), Kitchen.di(OLIVE), Kitchen.di(olio)), insOl, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.di(Items.BOWL), Kitchen.di(RiccosMod.FRAGOLE), Kitchen.di(RiccosMod.FRAGOLE), Kitchen.di(Items.MILK_BUCKET), Kitchen.di(Items.SUGAR)), fraPan, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.di(Items.BOWL), Kitchen.di(Items.APPLE), Kitchen.di(RiccosMod.FRAGOLE), Kitchen.di(PricklyPear.FRUTTO), Kitchen.di(Items.MELON_SLICE)), mace, 1));
	}
}

package it.riccos.mod;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Cucina mediterranea: olive, olio, salamoia, focaccia e insalata alle olive, fragole con panna, macedonia con fragole e fichi. */
public class Cucina4 {
	public static Item OLIVE;

	public static void registra() {
		OLIVE = Cucina2.piatto("olive", 1, 0.6F, null, 64);
		Item barattolo = Cucina3.it("barattolo_vuoto"), bott = Cucina3.it("bottiglia_allungata");
		Item salamoia = Cucina2.piatto("olive_in_salamoia", 5, 6, barattolo, 16);
		Item olio = Cucina2.reg("olio_oliva", new Item(Cucina2.ip("olio_oliva").stacksTo(16).craftRemainder(bott)));
		Item focOl = Cucina2.piatto("focaccia_olive", 8, 8, null, 16);
		Item insOl = Cucina2.piatto("insalata_olive", 7, 7, Items.BOWL, 16);
		Item fraPan = Cucina2.piatto("fragole_con_panna", 6, 7, Items.BOWL, 16);
		Item sale = Cucina3.it("sale"), pomodoro = Cucina3.it("pomodoro"), lattuga = Cucina3.it("lattuga"),
			focaccia = Cucina3.it("focaccia"), brus = Cucina3.it("bruschetta"), mace = Cucina3.it("macedonia");

		var P = Cucina.PENTOLA;
		P.add(new Cucina.RicettaPentola(List.of(Cucina.di(OLIVE), Cucina.di(OLIVE), Cucina.di(OLIVE), Cucina.di(sale)), barattolo, salamoia, 1, 300));
		P.add(new Cucina.RicettaPentola(List.of(Cucina.di(OLIVE), Cucina.di(OLIVE), Cucina.di(OLIVE), Cucina.di(OLIVE)), bott, olio, 1, 200));
		for (Cucina.RicettaPentola r : List.of(P.get(P.size() - 2), P.get(P.size() - 1))) Cucina.CONTENITORE.put(r.risultato(), r.contenitore());

		// risotto ai porcini (pentola) e frullato di fragole (tagliere, torna la bottiglia)
		Item risPor = Cucina2.piatto("risotto_porcini", 8, 9, Items.BOWL, 16);
		P.add(new Cucina.RicettaPentola(List.of(Cucina.di(Cucina3.it("riso"), Cucina3.it("riso_cotto")), Cucina.di(Cucina3.it("porcini")), Cucina.di(Cucina3.it("porcini")), Cucina.di(Cucina3.it("cipolla"))), Items.BOWL, risPor, 1, 200));
		Cucina.CONTENITORE.put(risPor, Items.BOWL);
		Item frull = Cucina3.reg("frullato_fragole", new Item(Cucina3.ip("frullato_fragole").stacksTo(16)
			.food(Cucina3.cibo(3, 4), net.minecraft.world.item.component.Consumables.DEFAULT_DRINK).usingConvertsTo(bott)));

		var T = Cucina.TAGLIERE;
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(bott), Cucina.di(RiccosMod.FRAGOLE), Cucina.di(RiccosMod.FRAGOLE), Cucina.di(Items.MILK_BUCKET), Cucina.di(Items.SUGAR)), frull, 1));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(Items.BREAD), Cucina.di(pomodoro), Cucina.di(olio)), brus, 2));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(focaccia), Cucina.di(OLIVE), Cucina.di(OLIVE), Cucina.di(olio)), focOl, 1));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(Items.BOWL), Cucina.di(lattuga), Cucina.di(pomodoro), Cucina.di(OLIVE), Cucina.di(olio)), insOl, 1));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(Items.BOWL), Cucina.di(RiccosMod.FRAGOLE), Cucina.di(RiccosMod.FRAGOLE), Cucina.di(Items.MILK_BUCKET), Cucina.di(Items.SUGAR)), fraPan, 1));
		T.add(new Cucina.RicettaTagliere(List.of(Cucina.di(Items.BOWL), Cucina.di(Items.APPLE), Cucina.di(RiccosMod.FRAGOLE), Cucina.di(FicoRosa.FRUTTO), Cucina.di(Items.MELON_SLICE)), mace, 1));
	}
}

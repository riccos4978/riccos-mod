package it.riccos.mod;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Kitchen mediterranea: olive, olio, salamoia, focaccia e insalata alle olive, fragole con panna, macedonia con fragole e fichi. */
public class Kitchen4 {
	public static Item OLIVE;

	public static void register() {
		OLIVE = Kitchen2.dish("olive", 1, 0.6F, null, 64);
		Item barattolo = Kitchen3.it("barattolo_vuoto"), bott = Kitchen3.it("bottiglia_allungata");
		// olive in salamoia: si mangiano come prima, e si possono anche piazzare a terra come i barattoli di miele (fino a 3 per blocco)
		Item[] tieniS = new Item[1];
		net.minecraft.world.level.block.Block salB = Flowers.registerBlock("olive_in_salamoia", new JarBlock(
			Flowers.pr("olive_in_salamoia", net.minecraft.world.level.block.Blocks.DECORATED_POT).noOcclusion().instabreak(), () -> tieniS[0]));
		Item salamoia = tieniS[0] = Kitchen2.reg("olive_in_salamoia", new net.minecraft.world.item.BlockItem(salB, Kitchen2.ip("olive_in_salamoia").stacksTo(16)
			.food(Kitchen2.food(5, 6), net.minecraft.world.item.component.Consumables.DEFAULT_FOOD).usingConvertsTo(barattolo).useItemDescriptionPrefix()));
		Item olio = Kitchen2.reg("olio_oliva", new Item(Kitchen2.ip("olio_oliva").stacksTo(16).craftRemainder(bott)));
		Item focOl = Kitchen2.dish("focaccia_olive", 8, 8, null, 16);
		Item insOl = Kitchen2.dish("insalata_olive", 7, 7, Items.BOWL, 16);
		Item fraPan = Kitchen2.dish("fragole_con_panna", 6, 7, Items.BOWL, 16);
		Item sale = Kitchen3.it("sale"), pomodoro = Kitchen3.it("pomodoro"), lattuga = Kitchen3.it("lattuga"),
			focaccia = Kitchen3.it("focaccia"), brus = Kitchen3.it("bruschetta"), mace = Kitchen3.it("macedonia");

		var P = Kitchen.PENTOLA;
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(OLIVE), Kitchen.ingredient(OLIVE), Kitchen.ingredient(OLIVE), Kitchen.ingredient(sale)), barattolo, salamoia, 1, 300));
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(OLIVE), Kitchen.ingredient(OLIVE), Kitchen.ingredient(OLIVE), Kitchen.ingredient(OLIVE)), bott, olio, 1, 200));
		for (Kitchen.RicettaPentola r : List.of(P.get(P.size() - 2), P.get(P.size() - 1))) Kitchen.CONTENITORE.put(r.risultato(), r.contenitore());

		// risotto ai porcini (pentola) e frullato di fragole (tagliere, torna la bottiglia)
		Item risPor = Kitchen2.dish("risotto_porcini", 8, 9, Items.BOWL, 16);
		P.add(new Kitchen.RicettaPentola(List.of(Kitchen.ingredient(Kitchen3.it("riso"), Kitchen3.it("riso_cotto")), Kitchen.ingredient(Kitchen3.it("porcini")), Kitchen.ingredient(Kitchen3.it("porcini")), Kitchen.ingredient(Kitchen3.it("cipolla"))), Items.BOWL, risPor, 1, 200));
		Kitchen.CONTENITORE.put(risPor, Items.BOWL);
		Item frull = Kitchen3.reg("frullato_fragole", new Item(Kitchen3.ip("frullato_fragole").stacksTo(16)
			.food(Kitchen3.food(3, 4), net.minecraft.world.item.component.Consumables.DEFAULT_DRINK).usingConvertsTo(bott)));

		var T = Kitchen.TAGLIERE;
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(bott), Kitchen.ingredient(RiccosMod.FRAGOLE), Kitchen.ingredient(RiccosMod.FRAGOLE), Kitchen.ingredient(Items.MILK_BUCKET), Kitchen.ingredient(Items.SUGAR)), frull, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BREAD), Kitchen.ingredient(pomodoro), Kitchen.ingredient(olio)), brus, 2));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(focaccia), Kitchen.ingredient(OLIVE), Kitchen.ingredient(OLIVE), Kitchen.ingredient(olio)), focOl, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BOWL), Kitchen.ingredient(lattuga), Kitchen.ingredient(pomodoro), Kitchen.ingredient(OLIVE), Kitchen.ingredient(olio)), insOl, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BOWL), Kitchen.ingredient(RiccosMod.FRAGOLE), Kitchen.ingredient(RiccosMod.FRAGOLE), Kitchen.ingredient(Items.MILK_BUCKET), Kitchen.ingredient(Items.SUGAR)), fraPan, 1));
		T.add(new Kitchen.RicettaTagliere(List.of(Kitchen.ingredient(Items.BOWL), Kitchen.ingredient(Items.APPLE), Kitchen.ingredient(RiccosMod.FRAGOLE), Kitchen.ingredient(PricklyPear.FRUTTO), Kitchen.ingredient(Items.MELON_SLICE)), mace, 1));
	}
}

package it.riccos.mod;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

/** Barca e barca con baule di salice. */
public final class Barche {
	public static final String[] LEGNI = {"willow", "baobab", "palm", "olive", "jacaranda", "beech", "palo_verde"};
	private static final java.util.List<Item> ITEMS = new java.util.ArrayList<>();

	private Barche() {
	}

	private static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath("riccos", s);
	}

	public static void registra() {
		for (String w : LEGNI) barche(w);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(out -> ITEMS.forEach(out::accept));
	}

	private static void barche(String w) {
		ResourceKey<EntityType<?>> kb = ResourceKey.create(Registries.ENTITY_TYPE, id(w + "_boat"));
		ResourceKey<EntityType<?>> kc = ResourceKey.create(Registries.ENTITY_TYPE, id(w + "_chest_boat"));
		Item[] it = new Item[2];
		EntityType<Boat> barca = Registry.register(BuiltInRegistries.ENTITY_TYPE, kb, EntityType.Builder.<Boat>of((t, l) -> new Boat(t, l, () -> it[0]), MobCategory.MISC)
			.noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(kb));
		EntityType<ChestBoat> baule = Registry.register(BuiltInRegistries.ENTITY_TYPE, kc, EntityType.Builder.<ChestBoat>of((t, l) -> new ChestBoat(t, l, () -> it[1]), MobCategory.MISC)
			.noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(kc));
		it[0] = Registry.register(BuiltInRegistries.ITEM, id(w + "_boat"), new BoatItem(
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(w + "_boat"))).stacksTo(1).spawns(barca).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.BOAT)));
		it[1] = Registry.register(BuiltInRegistries.ITEM, id(w + "_chest_boat"), new BoatItem(
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(w + "_chest_boat"))).stacksTo(1).spawns(baule).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.BOAT)));
		ITEMS.add(it[0]);
		ITEMS.add(it[1]);
	}
}

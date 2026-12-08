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
	public static EntityType<Boat> BARCA;
	public static EntityType<ChestBoat> BARCA_BAULE;
	public static Item BARCA_ITEM, BARCA_BAULE_ITEM;

	private Barche() {
	}

	private static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath("riccos", s);
	}

	public static void registra() {
		ResourceKey<EntityType<?>> kb = ResourceKey.create(Registries.ENTITY_TYPE, id("willow_boat"));
		ResourceKey<EntityType<?>> kc = ResourceKey.create(Registries.ENTITY_TYPE, id("willow_chest_boat"));
		BARCA = Registry.register(BuiltInRegistries.ENTITY_TYPE, kb, EntityType.Builder.<Boat>of((t, l) -> new Boat(t, l, () -> BARCA_ITEM), MobCategory.MISC)
			.noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(kb));
		BARCA_BAULE = Registry.register(BuiltInRegistries.ENTITY_TYPE, kc, EntityType.Builder.<ChestBoat>of((t, l) -> new ChestBoat(t, l, () -> BARCA_BAULE_ITEM), MobCategory.MISC)
			.noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(kc));
		BARCA_ITEM = Registry.register(BuiltInRegistries.ITEM, id("willow_boat"), new BoatItem(
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("willow_boat"))).stacksTo(1).spawns(BARCA).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.BOAT)));
		BARCA_BAULE_ITEM = Registry.register(BuiltInRegistries.ITEM, id("willow_chest_boat"), new BoatItem(
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("willow_chest_boat"))).stacksTo(1).spawns(BARCA_BAULE).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.BOAT)));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(out -> {
			out.accept(BARCA_ITEM);
			out.accept(BARCA_BAULE_ITEM);
		});
	}
}

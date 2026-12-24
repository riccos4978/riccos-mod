package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;

/** Legno di salice: set completo, foglie, arboscello, tralci. */
public final class Woods {
	public static Block TRALCI;
	private static final List<Item> COSTRUZIONE = new ArrayList<>();
	private static final List<Item> NATURA = new ArrayList<>();

	private Woods() {
	}

	private static Identifier id(String s) {
		return Names.id(s);
	}

	private static Block registerBlock(String nome, Function<BlockBehaviour.Properties, Block> f, BlockBehaviour.Properties p, List<Item> tab) {
		Identifier i = id(nome);
		Block b = Registry.register(BuiltInRegistries.BLOCK, i, f.apply(p.setId(ResourceKey.create(Registries.BLOCK, i))));
		if (tab != null) tab.add(Registry.register(BuiltInRegistries.ITEM, i,
			new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).useBlockDescriptionPrefix())));
		return b;
	}

	private static BlockBehaviour.Properties come(Block b) {
		return BlockBehaviour.Properties.ofFullCopy(b);
	}

	private static void woodSet(String w, int particelle, boolean tralci) {
		WoodType woodSet = new WoodType(w, BlockSetType.DEFAULT_WOOD);
		BlockSetType set = BlockSetType.DEFAULT_WOOD;
		Block log = registerBlock(w + "_log", RotatedPillarBlock::new, come(Blocks.OAK_LOG), COSTRUZIONE);
		Block wood = registerBlock(w + "_wood", RotatedPillarBlock::new, come(Blocks.OAK_WOOD), COSTRUZIONE);
		Block slog = registerBlock("stripped_" + w + "_log", RotatedPillarBlock::new, come(Blocks.STRIPPED_OAK_LOG), COSTRUZIONE);
		Block swood = registerBlock("stripped_" + w + "_wood", RotatedPillarBlock::new, come(Blocks.STRIPPED_OAK_WOOD), COSTRUZIONE);
		Block planks = registerBlock(w + "_planks", Block::new, come(Blocks.OAK_PLANKS), COSTRUZIONE);
		registerBlock(w + "_stairs", p -> new StairBlock(planks.defaultBlockState(), p) {}, come(Blocks.OAK_STAIRS), COSTRUZIONE);
		registerBlock(w + "_slab", SlabBlock::new, come(Blocks.OAK_SLAB), COSTRUZIONE);
		registerBlock(w + "_fence", FenceBlock::new, come(Blocks.OAK_FENCE), COSTRUZIONE);
		registerBlock(w + "_fence_gate", p -> new FenceGateBlock(woodSet, p), come(Blocks.OAK_FENCE_GATE), COSTRUZIONE);
		Block door = registerBlock(w + "_door", p -> new DoorBlock(set, p) {}, come(Blocks.OAK_DOOR), null);
		COSTRUZIONE.add(Registry.register(BuiltInRegistries.ITEM, id(w + "_door"), new net.minecraft.world.item.DoubleHighBlockItem(door,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(w + "_door"))).useBlockDescriptionPrefix())));
		registerBlock(w + "_trapdoor", p -> new TrapDoorBlock(set, p) {}, come(Blocks.OAK_TRAPDOOR), COSTRUZIONE);
		registerBlock(w + "_button", p -> new ButtonBlock(set, 30, p) {}, come(Blocks.OAK_BUTTON), COSTRUZIONE);
		registerBlock(w + "_pressure_plate", p -> new PressurePlateBlock(set, p) {}, come(Blocks.OAK_PRESSURE_PLATE), COSTRUZIONE);
		Block sign = registerBlock(w + "_sign", p -> new StandingSignBlock(woodSet, p), come(Blocks.OAK_SIGN), null);
		Block wsign = registerBlock(w + "_wall_sign", p -> new WallSignBlock(woodSet, p), come(Blocks.OAK_WALL_SIGN).overrideLootTable(sign.getLootTable()), null);
		COSTRUZIONE.add(Registry.register(BuiltInRegistries.ITEM, id(w + "_sign"), new StandingAndWallBlockItem(sign, wsign, Direction.DOWN,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(w + "_sign"))).stacksTo(16).useBlockDescriptionPrefix())));
		Block hsign = registerBlock(w + "_hanging_sign", p -> new CeilingHangingSignBlock(woodSet, p), come(Blocks.OAK_HANGING_SIGN), null);
		Block whsign = registerBlock(w + "_wall_hanging_sign", p -> new WallHangingSignBlock(woodSet, p), come(Blocks.OAK_WALL_HANGING_SIGN).overrideLootTable(hsign.getLootTable()), null);
		COSTRUZIONE.add(Registry.register(BuiltInRegistries.ITEM, id(w + "_hanging_sign"), new HangingSignItem(hsign, whsign,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(w + "_hanging_sign"))).stacksTo(16).useBlockDescriptionPrefix())));
		Block shelf = registerBlock(w + "_shelf", ShelfBlock::new, come(Blocks.OAK_SHELF), COSTRUZIONE);
		var part = net.minecraft.core.particles.ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, particelle);
		Block leaves = registerBlock(w + "_leaves", w.equals("palm") ? p -> new Palm.Foglie(0.01F, part, p)
			: w.equals("olive") ? p -> new OliveLeaves(false, 0.01F, part, p)
			// le jacarande perdono petali viola di continuo, come i ciliegi
			: p -> new UntintedParticleLeavesBlock(w.equals("jacaranda") ? 0.1F : 0.01F, part, java.util.Optional.empty(), p), come(Blocks.OAK_LEAVES), NATURA);
		ResourceKey<net.minecraft.world.level.levelgen.feature.Feature> albero = ResourceKey.create(Registries.FEATURE, id(w));
		// il baobab nasce solo da quattro alberelli messi a quadrato (come la quercia scura)
		TreeGrower grower = w.equals("baobab") ? new TreeGrower(WeightedList.of(), WeightedList.of(albero), WeightedList.of(), albero)
			: new TreeGrower(WeightedList.of(albero), WeightedList.of(), WeightedList.of(albero), albero);
		boolean sabbia = w.equals("palm");
		Block sapling = registerBlock(w + "_sapling", p -> new SaplingBlock(grower, p) {
			@Override
			protected boolean mayPlaceOn(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.BlockGetter l, net.minecraft.core.BlockPos pos) {
				return super.mayPlaceOn(s, l, pos) || (sabbia && s.is(net.minecraft.tags.BlockTags.SAND))
					|| (w.equals("spirit") && (s.is(Blocks.SOUL_SOIL) || s.is(Blocks.SOUL_SAND)))
					|| (w.equals("void") && (s.is(Blocks.END_STONE) || Names.percorso(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock())).equals("void_nylium")))
					|| (w.equals("palo_verde") && s.is(net.minecraft.tags.BlockTags.SAND));
			}
		}, come(Blocks.OAK_SAPLING), NATURA);
		Flowers.registerBlock("potted_" + w + "_sapling", new net.minecraft.world.level.block.FlowerPotBlock(sapling, Flowers.pr("potted_" + w + "_sapling", Blocks.POTTED_OAK_SAPLING)));
		if (tralci) TRALCI = registerBlock(w + "_fronds", FrondsBlock::new, come(Blocks.VINE), NATURA);

		((FabricBlockEntityType) BlockEntityTypes.SIGN).addValidBlock(sign);
		((FabricBlockEntityType) BlockEntityTypes.SIGN).addValidBlock(wsign);
		((FabricBlockEntityType) BlockEntityTypes.HANGING_SIGN).addValidBlock(hsign);
		((FabricBlockEntityType) BlockEntityTypes.HANGING_SIGN).addValidBlock(whsign);
		((FabricBlockEntityType) BlockEntityTypes.SHELF).addValidBlock(shelf);

		FireBlock fuoco = (FireBlock) Blocks.FIRE;
		// i legni delle anime e dell'End non bruciano, come cremisi e distorto
		boolean brucia = !w.equals("spirit") && !w.equals("void");
		if (brucia) for (Block b : List.of(log, wood, slog, swood)) fuoco.setFlammable(b, 5, 5);
		if (brucia) fuoco.setFlammable(planks, 5, 20);
		if (brucia) fuoco.setFlammable(leaves, 30, 60);
		// ulivo: anche le foglie con le olive, come l'azalea fiorita
		if (w.equals("olive")) fuoco.setFlammable(registerBlock("fruiting_olive_leaves", p -> new OliveLeaves(true, 0.01F, part, p), come(Blocks.OAK_LEAVES), NATURA), 30, 60);
		if (tralci) fuoco.setFlammable(TRALCI, 15, 100);

	}

	public static void register() {
		woodSet("willow", 0xFF4E6E22, true);
		woodSet("baobab", 0xFF6E8A2C, false);
		woodSet("palm", 0xFF5E8C2E, false);
		woodSet("olive", 0xFF7E8C5A, false);
		woodSet("jacaranda", 0xFFB48CDC, false);
		woodSet("beech", 0xFF5E8A2E, false);
		woodSet("palo_verde", 0xFF9CBF3A, false);
		woodSet("spirit", 0xFF5CD8E8, false);
		woodSet("void", 0xFF3C4CB0, false);
		FrondsDecorator.TIPO = Registry.register(BuiltInRegistries.TREE_DECORATOR_TYPE, id("tralci"),
			new net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<>(FrondsDecorator.CODEC));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(out -> COSTRUZIONE.forEach(out::accept));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(out -> NATURA.forEach(out::accept));
	}
}

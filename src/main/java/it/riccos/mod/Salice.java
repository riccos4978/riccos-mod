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
public final class Salice {
	public static Block TRALCI;
	private static final List<Item> COSTRUZIONE = new ArrayList<>();
	private static final List<Item> NATURA = new ArrayList<>();

	private Salice() {
	}

	private static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath("riccos", s);
	}

	private static Block blocco(String nome, Function<BlockBehaviour.Properties, Block> f, BlockBehaviour.Properties p, List<Item> tab) {
		Identifier i = id(nome);
		Block b = Registry.register(BuiltInRegistries.BLOCK, i, f.apply(p.setId(ResourceKey.create(Registries.BLOCK, i))));
		if (tab != null) tab.add(Registry.register(BuiltInRegistries.ITEM, i,
			new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).useBlockDescriptionPrefix())));
		return b;
	}

	private static BlockBehaviour.Properties come(Block b) {
		return BlockBehaviour.Properties.ofFullCopy(b);
	}

	private static void legno(String w, int particelle, boolean tralci) {
		WoodType legno = new WoodType(w, BlockSetType.DEFAULT_WOOD);
		BlockSetType set = BlockSetType.DEFAULT_WOOD;
		Block log = blocco(w + "_log", RotatedPillarBlock::new, come(Blocks.OAK_LOG), COSTRUZIONE);
		Block wood = blocco(w + "_wood", RotatedPillarBlock::new, come(Blocks.OAK_WOOD), COSTRUZIONE);
		Block slog = blocco("stripped_" + w + "_log", RotatedPillarBlock::new, come(Blocks.STRIPPED_OAK_LOG), COSTRUZIONE);
		Block swood = blocco("stripped_" + w + "_wood", RotatedPillarBlock::new, come(Blocks.STRIPPED_OAK_WOOD), COSTRUZIONE);
		Block planks = blocco(w + "_planks", Block::new, come(Blocks.OAK_PLANKS), COSTRUZIONE);
		blocco(w + "_stairs", p -> new StairBlock(planks.defaultBlockState(), p) {}, come(Blocks.OAK_STAIRS), COSTRUZIONE);
		blocco(w + "_slab", SlabBlock::new, come(Blocks.OAK_SLAB), COSTRUZIONE);
		blocco(w + "_fence", FenceBlock::new, come(Blocks.OAK_FENCE), COSTRUZIONE);
		blocco(w + "_fence_gate", p -> new FenceGateBlock(legno, p), come(Blocks.OAK_FENCE_GATE), COSTRUZIONE);
		Block door = blocco(w + "_door", p -> new DoorBlock(set, p) {}, come(Blocks.OAK_DOOR), null);
		COSTRUZIONE.add(Registry.register(BuiltInRegistries.ITEM, id(w + "_door"), new net.minecraft.world.item.DoubleHighBlockItem(door,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(w + "_door"))).useBlockDescriptionPrefix())));
		blocco(w + "_trapdoor", p -> new TrapDoorBlock(set, p) {}, come(Blocks.OAK_TRAPDOOR), COSTRUZIONE);
		blocco(w + "_button", p -> new ButtonBlock(set, 30, p) {}, come(Blocks.OAK_BUTTON), COSTRUZIONE);
		blocco(w + "_pressure_plate", p -> new PressurePlateBlock(set, p) {}, come(Blocks.OAK_PRESSURE_PLATE), COSTRUZIONE);
		Block sign = blocco(w + "_sign", p -> new StandingSignBlock(legno, p), come(Blocks.OAK_SIGN), null);
		Block wsign = blocco(w + "_wall_sign", p -> new WallSignBlock(legno, p), come(Blocks.OAK_WALL_SIGN).overrideLootTable(sign.getLootTable()), null);
		COSTRUZIONE.add(Registry.register(BuiltInRegistries.ITEM, id(w + "_sign"), new StandingAndWallBlockItem(sign, wsign, Direction.DOWN,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(w + "_sign"))).stacksTo(16).useBlockDescriptionPrefix())));
		Block hsign = blocco(w + "_hanging_sign", p -> new CeilingHangingSignBlock(legno, p), come(Blocks.OAK_HANGING_SIGN), null);
		Block whsign = blocco(w + "_wall_hanging_sign", p -> new WallHangingSignBlock(legno, p), come(Blocks.OAK_WALL_HANGING_SIGN).overrideLootTable(hsign.getLootTable()), null);
		COSTRUZIONE.add(Registry.register(BuiltInRegistries.ITEM, id(w + "_hanging_sign"), new HangingSignItem(hsign, whsign,
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(w + "_hanging_sign"))).stacksTo(16).useBlockDescriptionPrefix())));
		Block shelf = blocco(w + "_shelf", ShelfBlock::new, come(Blocks.OAK_SHELF), COSTRUZIONE);
		var part = net.minecraft.core.particles.ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, particelle);
		Block leaves = blocco(w + "_leaves", w.equals("palm") ? p -> new Palma.Foglie(0.01F, part, p)
			: w.equals("olive") ? p -> new FoglieUlivo(false, 0.01F, part, p)
			: p -> new UntintedParticleLeavesBlock(0.01F, part, java.util.Optional.empty(), p), come(Blocks.OAK_LEAVES), NATURA);
		ResourceKey<net.minecraft.world.level.levelgen.feature.Feature> albero = ResourceKey.create(Registries.FEATURE, id(w));
		// il baobab nasce solo da quattro alberelli messi a quadrato (come la quercia scura)
		TreeGrower grower = w.equals("baobab") ? new TreeGrower(WeightedList.of(), WeightedList.of(albero), WeightedList.of(), albero)
			: new TreeGrower(WeightedList.of(albero), WeightedList.of(), WeightedList.of(albero), albero);
		boolean sabbia = w.equals("palm");
		Block sapling = blocco(w + "_sapling", p -> new SaplingBlock(grower, p) {
			@Override
			protected boolean mayPlaceOn(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.BlockGetter l, net.minecraft.core.BlockPos pos) {
				return super.mayPlaceOn(s, l, pos) || (sabbia && s.is(net.minecraft.tags.BlockTags.SAND))
					|| (w.equals("spirit") && (s.is(Blocks.SOUL_SOIL) || s.is(Blocks.SOUL_SAND)))
					|| (w.equals("void") && (s.is(Blocks.END_STONE) || net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().equals("void_nylium")))
					|| (w.equals("palo_verde") && s.is(net.minecraft.tags.BlockTags.SAND));
			}
		}, come(Blocks.OAK_SAPLING), NATURA);
		Fiori.blocco("potted_" + w + "_sapling", new net.minecraft.world.level.block.FlowerPotBlock(sapling, Fiori.pr("potted_" + w + "_sapling", Blocks.POTTED_OAK_SAPLING)));
		if (tralci) TRALCI = blocco(w + "_fronds", TralciBlock::new, come(Blocks.VINE), NATURA);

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
		if (w.equals("olive")) fuoco.setFlammable(blocco("fruiting_olive_leaves", p -> new FoglieUlivo(true, 0.01F, part, p), come(Blocks.OAK_LEAVES), NATURA), 30, 60);
		if (tralci) fuoco.setFlammable(TRALCI, 15, 100);

	}

	public static void registra() {
		legno("willow", 0xFF4E6E22, true);
		legno("baobab", 0xFF6E8A2C, false);
		legno("palm", 0xFF5E8C2E, false);
		legno("olive", 0xFF7E8C5A, false);
		legno("jacaranda", 0xFFB48CDC, false);
		legno("beech", 0xFF5E8A2E, false);
		legno("palo_verde", 0xFF9CBF3A, false);
		legno("spirit", 0xFF5CD8E8, false);
		legno("void", 0xFF3C4CB0, false);
		TralciDecorator.TIPO = Registry.register(BuiltInRegistries.TREE_DECORATOR_TYPE, id("tralci"),
			new net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<>(TralciDecorator.CODEC));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(out -> COSTRUZIONE.forEach(out::accept));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(out -> NATURA.forEach(out::accept));
	}
}

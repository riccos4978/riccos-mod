package it.riccos.mod;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** Amber e zolfo: blocchi d'ambra, vetro ambrato, torce, lanterne e falò colorati; cenere vulcanica dei delta di basalto. */
public class Amber {
	static Identifier id(String n) {
		return Names.id(n);
	}

	public static SimpleParticleType FIAMMA_ZOLFO;

	static BlockBehaviour.Properties bp(String n, Block base) {
		return BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, id(n)));
	}

	static Item.Properties ip(String n) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n)));
	}

	static Block solo(String n, Block b) {
		return Registry.register(BuiltInRegistries.BLOCK, id(n), b);
	}

	/** Cenere vulcanica: a strati come la neve, ma non si scioglie. In mano fa da concime per le colture. */
	public static class Cenere extends SnowLayerBlock {
		public Cenere(Properties p) {
			super(p);
		}

		/** La cenere non si scioglie: niente tick casuali (la neve vanilla li usa solo per sciogliersi). */
		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return false;
		}
	}

	public static class CenereItem extends BlockItem {
		public CenereItem(Block b, Properties p) {
			super(b, p);
		}

		@Override
		public InteractionResult useOn(UseOnContext c) {
			Level l = c.getLevel();
			BlockPos p = c.getClickedPos();
			if (l.getBlockState(p).getBlock() instanceof CropBlock) {
				if (BoneMealItem.growCrop(c.getItemInHand(), l, p)) {
					if (!l.isClientSide()) l.levelEvent(1505, p, 15);
					return InteractionResult.SUCCESS;
				}
				return InteractionResult.PASS;
			}
			return super.useOn(c);
		}
	}

	static void torcia(String n, SimpleParticleType fiamma) {
		Block t = solo(n + "_torch", new TorchBlock(fiamma, bp(n + "_torch", Blocks.TORCH)) {});
		Block m = solo(n + "_wall_torch", new WallTorchBlock(fiamma, bp(n + "_wall_torch", Blocks.WALL_TORCH).overrideLootTable(t.getLootTable())) {});
		Registry.register(BuiltInRegistries.ITEM, id(n + "_torch"), new StandingAndWallBlockItem(t, m, Direction.DOWN, ip(n + "_torch").useBlockDescriptionPrefix()));
	}

	/** Cenere sopra il basalto e la pietranera dei delta, a chiazze, da 1 a 3 strati. */
	private static boolean cenere(WorldGenLevel l, RandomSource r, BlockPos o) {
		Block c = BuiltInRegistries.BLOCK.getValue(id("volcanic_ash"));
		int x0 = o.getX() & ~15, z0 = o.getZ() & ~15;
		boolean fatto = false;
		for (int dx = 0; dx < 16; dx++)
			for (int dz = 0; dz < 16; dz++) {
				double chiazza = Math.sin((x0 + dx) * 0.31) + Math.cos((z0 + dz) * 0.27) + Math.sin((x0 + dx + z0 + dz) * 0.13);
				if (chiazza < 0.0 || r.nextInt(6) == 0) continue;
				for (int y = 120; y > 25; y--) {
					BlockPos p = new BlockPos(x0 + dx, y, z0 + dz);
					BlockState s = l.getBlockState(p);
					if (!s.isAir()) continue;
					BlockState sotto = l.getBlockState(p.below());
					if (!sotto.is(Blocks.BASALT) && !sotto.is(Blocks.BLACKSTONE) && !sotto.is(Blocks.POLISHED_BASALT)) continue;
					int strati = chiazza > 1.4 ? 3 : chiazza > 0.7 ? 2 : 1;
					l.setBlock(p, c.defaultBlockState().setValue(SnowLayerBlock.LAYERS, strati), 2);
					fatto = true;
					y -= 6;
				}
			}
		return fatto;
	}

	public static void register() {
		FIAMMA_ZOLFO = Registry.register(BuiltInRegistries.PARTICLE_TYPE, id("sulfur_flame"), FabricParticleTypes.simple());

		// ambra: dal blocco di resina cotto, più set di scale, lastre, muretti e mattoni
		Block ambra = Mud.registerBlock("amber_block", Block::new, Blocks.RESIN_BRICKS);
		Mud.registerBlock("amber_stairs", p -> new StairBlock(ambra.defaultBlockState(), p) {}, Blocks.RESIN_BRICKS);
		Mud.registerBlock("amber_slab", SlabBlock::new, Blocks.RESIN_BRICKS);
		Mud.registerBlock("amber_wall", WallBlock::new, Blocks.RESIN_BRICKS);
		Block mattoni = Mud.registerBlock("amber_bricks", Block::new, Blocks.RESIN_BRICKS);
		Mud.registerBlock("amber_brick_stairs", p -> new StairBlock(mattoni.defaultBlockState(), p) {}, Blocks.RESIN_BRICKS);
		Mud.registerBlock("amber_brick_slab", SlabBlock::new, Blocks.RESIN_BRICKS);
		Mud.registerBlock("amber_brick_wall", WallBlock::new, Blocks.RESIN_BRICKS);
		Mud.registerBlock("amber_glass", p -> new TransparentBlock(p) {}, Blocks.GLASS);
		Mud.registerBlock("amber_glass_pane", p -> new IronBarsBlock(p) {}, Blocks.GLASS_PANE);
		// vetri a quadretti: vetro normale e i 16 colori, blocco e lastra
		java.util.List<String> vetri = new java.util.ArrayList<>(java.util.List.of("gridded_glass"));
		for (String c : Building.COLORI) vetri.add(c + "_stained_gridded_glass");
		for (String v : vetri) {
			Mud.registerBlock(v, p -> new TransparentBlock(p) {}, Blocks.GLASS);
			Mud.registerBlock(v + "_pane", p -> new IronBarsBlock(p) {}, Blocks.GLASS_PANE);
		}
		// vetro oscurato: il pannello che manca in vanilla, e la versione a quadretti (blocca la luce come quello vanilla)
		Mud.registerBlock("tinted_glass_pane", p -> new IronBarsBlock(p) {}, Blocks.GLASS_PANE);
		Mud.registerBlock("tinted_gridded_glass", net.minecraft.world.level.block.TintedGlassBlock::new, Blocks.TINTED_GLASS);
		Mud.registerBlock("tinted_gridded_glass_pane", p -> new IronBarsBlock(p) {}, Blocks.GLASS_PANE);

		torcia("amber", ParticleTypes.FLAME);
		torcia("sulfur", FIAMMA_ZOLFO);
		Mud.registerBlock("amber_lantern", LanternBlock::new, Blocks.LANTERN);
		Mud.registerBlock("sulfur_lantern", LanternBlock::new, Blocks.LANTERN);
		// catena d'oro, da abbinare alla lanterna allo zolfo
		Mud.registerBlock("gold_chain", net.minecraft.world.level.block.ChainBlock::new, Blocks.IRON_CHAIN);

		// falò d'ambra e allo zolfo, in tutti i legni dei falò della mod
		for (String l : new String[] {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "poplar", "willow", "baobab", "palm", "olive", "jacaranda", "beech", "palo_verde", "spirit", "void"})
			for (String v : new String[] {"amber_", "sulfur_"}) {
				String n = l + "_" + v + "campfire";
				Block f = solo(n, new CampfireBlock(true, 1, bp(n, Blocks.CAMPFIRE)));
				Registry.register(BuiltInRegistries.ITEM, id(n), new BlockItem(f, ip(n).useBlockDescriptionPrefix()));
				((net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType) net.minecraft.world.level.block.entity.BlockEntityTypes.CAMPFIRE).addValidBlock(f);
			}

		// cenere vulcanica
		Block cen = solo("volcanic_ash", new Cenere(bp("volcanic_ash", Blocks.SNOW).randomTicks()));
		Registry.register(BuiltInRegistries.ITEM, id("volcanic_ash"), new CenereItem(cen, ip("volcanic_ash").useBlockDescriptionPrefix()));
		Nature2.feature("cenere_vulcanica", Amber::cenere);
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.BASALT_DELTAS),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
			ResourceKey.create(Registries.PLACED_FEATURE, id("cenere_vulcanica")));
	}
}

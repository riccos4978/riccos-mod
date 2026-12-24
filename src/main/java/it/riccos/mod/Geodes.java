package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/** Geodes colorati: quarzo rosa, citrino, zaffiro. Blocco, blocco gemmato (fa crescere i germogli), 3 germogli e grappolo. */
public class Geodes {
	public static final String[] GEMME = {"rose_quartz", "citrine", "sapphire"};

	/** Blocco gemmato: come l'ametista gemmata, ma fa crescere i germogli della sua gemma. */
	public static class Gemmato extends Block {
		private final String gemma;
		public Gemmato(String gemma, Properties p) { super(p); this.gemma = gemma; }

		private Block fase(int i) {
			String[] n = {"small_" + gemma + "_bud", "medium_" + gemma + "_bud", "large_" + gemma + "_bud", gemma + "_cluster"};
			return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(Flowers.id(n[i]));
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
			if (r.nextInt(5) != 0) return;
			Direction d = Direction.values()[r.nextInt(6)];
			BlockPos q = p.relative(d);
			BlockState t = l.getBlockState(q);
			Block prossimo = null;
			if (BuddingAmethystBlock.canClusterGrowAtState(t)) prossimo = fase(0);
			else for (int i = 0; i < 3; i++)
				if (t.is(fase(i)) && t.getValue(AmethystClusterBlock.FACING) == d) { prossimo = fase(i + 1); break; }
			if (prossimo != null)
				l.setBlockAndUpdate(q, prossimo.defaultBlockState().setValue(AmethystClusterBlock.FACING, d)
					.setValue(AmethystClusterBlock.WATERLOGGED, t.getFluidState().getType() == Fluids.WATER));
		}
	}

	public static void register() {
		java.util.List<net.minecraft.world.item.Item> oggetti = new java.util.ArrayList<>();
		for (String g : GEMME) {
			Block b = Flowers.registerBlock(g + "_block", new Block(Flowers.pr(g + "_block", Blocks.AMETHYST_BLOCK)));
			Block bud = Flowers.registerBlock("budding_" + g, new Gemmato(g, Flowers.pr("budding_" + g, Blocks.BUDDING_AMETHYST)));
			Block s = Flowers.registerBlock("small_" + g + "_bud", new AmethystClusterBlock(3.0F, 4.0F, Flowers.pr("small_" + g + "_bud", Blocks.SMALL_AMETHYST_BUD)));
			Block m = Flowers.registerBlock("medium_" + g + "_bud", new AmethystClusterBlock(4.0F, 3.0F, Flowers.pr("medium_" + g + "_bud", Blocks.MEDIUM_AMETHYST_BUD)));
			Block lg = Flowers.registerBlock("large_" + g + "_bud", new AmethystClusterBlock(5.0F, 3.0F, Flowers.pr("large_" + g + "_bud", Blocks.LARGE_AMETHYST_BUD)));
			Block c = Flowers.registerBlock(g + "_cluster", new AmethystClusterBlock(7.0F, 3.0F, Flowers.pr(g + "_cluster", Blocks.AMETHYST_CLUSTER)));
			for (Block x : new Block[]{b, bud, s, m, lg, c}) {
				String n = Names.percorso(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(x));
				oggetti.add(Flowers.registerItem(n, new BlockItem(x, Flowers.ip(n).useBlockDescriptionPrefix())));
			}
		}
		java.util.List<net.minecraft.world.item.Item> frammenti = new java.util.ArrayList<>();
		for (String g : GEMME) frammenti.add(Flowers.registerItem(g + "_shard", new net.minecraft.world.item.Item(Flowers.ip(g + "_shard")
			.trimMaterial(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.TRIM_MATERIAL, Flowers.id(g))))));   // finitura per armature
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(out -> oggetti.forEach(out::accept));
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(out -> frammenti.forEach(out::accept));
	}
}

package it.riccos.mod;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Solo per i test (-Driccos.verifica=true): elenca i blocchi che chiedono l'attrezzo giusto ma non ne hanno nessuno. */
public final class Verifica {
	private Verifica() {}

	public static void registra() {
		if (!Boolean.getBoolean("riccos.verifica")) return;
		ServerLifecycleEvents.SERVER_STARTED.register(s -> {
			for (Block b : BuiltInRegistries.BLOCK) {
				var id = BuiltInRegistries.BLOCK.getKey(b);
				if (!id.getNamespace().equals("riccos")) continue;
				BlockState st = b.defaultBlockState();
				boolean attrezzo = st.is(BlockTags.MINEABLE_WITH_PICKAXE) || st.is(BlockTags.MINEABLE_WITH_AXE)
					|| st.is(BlockTags.MINEABLE_WITH_SHOVEL) || st.is(BlockTags.MINEABLE_WITH_HOE);
				if (st.requiresCorrectToolForDrops() && !attrezzo) System.out.println("SENZAATTREZZO " + id);
				else if (st.requiresCorrectToolForDrops() && !st.is(BlockTags.MINEABLE_WITH_PICKAXE)) System.out.println("ATTREZZONONPICCONE " + id);
			}
		});
	}
}

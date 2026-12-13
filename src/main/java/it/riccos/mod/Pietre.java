package it.riccos.mod;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.*;

/** Pilastri per le pietre, mattoni per i set che non li hanno, set di dripstone e fango rosso. */
public final class Pietre {
	/** nome del pilastro → blocco vanilla di cui copia le proprietà */
	static final String[][] PILASTRI = {
		{"stone", "stone"}, {"granite", "polished_granite"}, {"diorite", "polished_diorite"}, {"andesite", "polished_andesite"},
		{"deepslate", "polished_deepslate"}, {"tuff", "polished_tuff"}, {"dripstone", "dripstone_block"}, {"blackstone", "polished_blackstone"},
		{"sandstone", "cut_sandstone"}, {"red_sandstone", "cut_red_sandstone"}, {"end_stone", "end_stone"}, {"prismarine", "prismarine"},
		{"cinnabar", "polished_cinnabar"}, {"sulfur", "polished_sulfur"}, {"mud", "packed_mud"}};
	static final String[][] MATTONI = {
		{"granite", "polished_granite"}, {"diorite", "polished_diorite"}, {"andesite", "polished_andesite"}, {"dripstone", "dripstone_block"},
		{"sandstone", "cut_sandstone"}, {"red_sandstone", "cut_red_sandstone"}, {"basalt", "smooth_basalt"}};

	static Block fangoRosso;

	private Pietre() {
	}

	private static Block v(String n) {
		return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(n));
	}

	private static void set(String brick, String pieno, Block base) {
		Block b = Fango.blocco(pieno, Block::new, base);
		Fango.blocco(brick + "_stairs", p -> new StairBlock(b.defaultBlockState(), p) {}, base);
		Fango.blocco(brick + "_slab", SlabBlock::new, base);
		Fango.blocco(brick + "_wall", WallBlock::new, base);
	}

	public static void registra() {
		for (String[] p : PILASTRI) Fango.blocco(p[0] + "_pillar", RotatedPillarBlock::new, v(p[1]));
		for (String[] m : MATTONI) set(m[0] + "_brick", m[0] + "_bricks", v(m[1]));
		// dripstone: scale, lastre e muretti del blocco
		Block dr = Blocks.DRIPSTONE_BLOCK;
		Fango.blocco("dripstone_stairs", p -> new StairBlock(dr.defaultBlockState(), p) {}, dr);
		Fango.blocco("dripstone_slab", SlabBlock::new, dr);
		Fango.blocco("dripstone_wall", WallBlock::new, dr);
		// fango rosso
		fangoRosso = Fango.blocco("ferruginous_mud", MudBlock::new, Blocks.MUD);
		Fango.blocco("packed_ferruginous_mud", Block::new, Blocks.PACKED_MUD);
		set("ferruginous_mud_brick", "ferruginous_mud_bricks", Blocks.MUD_BRICKS);
		Fango.blocco("ferruginous_mud_pillar", RotatedPillarBlock::new, Blocks.PACKED_MUD);

		// bottiglia d'acqua sulla terra ferruginosa → fango rosso
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack st = player.getItemInHand(hand);
			if (!st.is(Items.POTION)) return InteractionResult.PASS;
			PotionContents pc = st.get(DataComponents.POTION_CONTENTS);
			if (pc == null || !pc.is(Potions.WATER)) return InteractionResult.PASS;
			BlockPos pos = hit.getBlockPos();
			if (!level.getBlockState(pos).is(Costruzione.FERRUGINOSA)) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 1.0F, 1.0F);
				player.setItemInHand(hand, ItemUtils.createFilledResult(st, player, new ItemStack(Items.GLASS_BOTTLE)));
				level.setBlockAndUpdate(pos, fangoRosso.defaultBlockState());
				if (level instanceof ServerLevel sl)
					for (int i = 0; i < 5; i++)
						sl.sendParticles(ParticleTypes.SPLASH, pos.getX() + sl.getRandom().nextDouble(), pos.getY() + 1, pos.getZ() + sl.getRandom().nextDouble(), 1, 0, 0, 0, 1);
			}
			return InteractionResult.SUCCESS;
		});
	}
}

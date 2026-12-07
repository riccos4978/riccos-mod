package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Miele solo nel barattolo: raccolta a mano e col distributore. */
public final class Miele {
	private Miele() {
	}

	public static Item vuoto() {
		return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("riccos", "barattolo_vuoto"));
	}

	/** Svuota l'alveare: col fumo del falò le api restano calme, sennò si arrabbiano. */
	public static void raccogli(Level level, BlockState s, BlockPos pos, Player player) {
		level.playSound(player, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
		BeehiveBlock b = (BeehiveBlock) s.getBlock();
		if (CampfireBlock.isSmokeyPos(level, pos)) b.resetHoneyLevel(level, s, pos);
		else b.releaseBeesAndResetHoneyLevel(level, s, pos, player, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
	}

	public static void registra() {
		// bottiglia di vetro nel distributore: con l'alveare non fa più niente
		DispenseItemBehavior vecchio = DispenserBlock.DISPENSER_REGISTRY.get(Items.GLASS_BOTTLE);
		DispenserBlock.registerBehavior(Items.GLASS_BOTTLE, new DefaultDispenseItemBehavior() {
			@Override
			protected ItemStack execute(BlockSource src, ItemStack st) {
				BlockPos p = src.pos().relative(src.state().getValue(DispenserBlock.FACING));
				if (src.level().getBlockState(p).getBlock() instanceof BeehiveBlock) return st;
				return vecchio != null ? vecchio.dispense(src, st) : super.execute(src, st);
			}
		});
		// barattolo vuoto nel distributore: raccoglie il miele dall'alveare pieno
		DispenserBlock.registerBehavior(vuoto(), new DefaultDispenseItemBehavior() {
			@Override
			protected ItemStack execute(BlockSource src, ItemStack st) {
				BlockPos p = src.pos().relative(src.state().getValue(DispenserBlock.FACING));
				BlockState s = src.level().getBlockState(p);
				if (s.getBlock() instanceof BeehiveBlock b && s.getValue(BeehiveBlock.HONEY_LEVEL) >= 5) {
					b.releaseBeesAndResetHoneyLevel(src.level(), s, p, null, BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED);
					src.level().playSound(null, p, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
					return consumeWithRemainder(src, st, new ItemStack(RiccosMod.BARATTOLO_MIELE_ITEM));
				}
				return super.execute(src, st);
			}
		});
	}
}

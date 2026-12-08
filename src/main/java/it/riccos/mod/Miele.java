package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.CampfireBlock;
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

	/** Barattolo vuoto nel distributore: raccoglie il miele dall'alveare pieno. */
	public record RaccogliMiele() implements net.minecraft.core.dispenser.DispenseBehavior {
		public static final com.mojang.serialization.MapCodec<RaccogliMiele> CODEC = com.mojang.serialization.MapCodec.unit(new RaccogliMiele());

		@Override
		public DispenseResult execute(net.minecraft.core.dispenser.BlockSource src, net.minecraft.world.item.ItemStack st) {
			BlockPos p = src.pos().relative(src.state().getValue(net.minecraft.world.level.block.DispenserBlock.FACING));
			BlockState s = src.level().getBlockState(p);
			if (s.getBlock() instanceof BeehiveBlock b && s.getValue(BeehiveBlock.HONEY_LEVEL) >= 5) {
				b.releaseBeesAndResetHoneyLevel(src.level(), s, p, null, BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED);
				src.level().playSound(null, p, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
				return net.minecraft.core.dispenser.DispenseBehavior.consumeWithRemainder(src, st, new net.minecraft.world.item.ItemStack(RiccosMod.BARATTOLO_MIELE_ITEM));
			}
			return DispenseResult.failure();
		}

		@Override
		public com.mojang.serialization.MapCodec<RaccogliMiele> codec() {
			return CODEC;
		}
	}

	/** Bottiglia di vetro nel distributore: davanti a un alveare non fa niente (il miele va solo nel barattolo). */
	public record BloccaAlveare() implements net.minecraft.core.dispenser.DispenseBehavior {
		public static final com.mojang.serialization.MapCodec<BloccaAlveare> CODEC = com.mojang.serialization.MapCodec.unit(new BloccaAlveare());

		@Override
		public DispenseResult execute(net.minecraft.core.dispenser.BlockSource src, net.minecraft.world.item.ItemStack st) {
			BlockPos p = src.pos().relative(src.state().getValue(net.minecraft.world.level.block.DispenserBlock.FACING));
			return src.level().getBlockState(p).getBlock() instanceof BeehiveBlock ? DispenseResult.stoppingFailure() : DispenseResult.failure();
		}

		@Override
		public com.mojang.serialization.MapCodec<BloccaAlveare> codec() {
			return CODEC;
		}
	}

	public static void registra() {
		net.minecraft.core.Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, Identifier.fromNamespaceAndPath("riccos", "raccogli_miele"), RaccogliMiele.CODEC);
		net.minecraft.core.Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, Identifier.fromNamespaceAndPath("riccos", "blocca_alveare"), BloccaAlveare.CODEC);
	}
}

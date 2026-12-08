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

	/** In 26.4 i comportamenti del distributore sono passati ai dati: la raccolta col distributore va rifatta. */
	public static void registra() {
	}
}

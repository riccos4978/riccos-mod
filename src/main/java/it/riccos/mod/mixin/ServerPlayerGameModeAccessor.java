package it.riccos.mod.mixin;

import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Serve alla cintura degli attrezzi per sapere se il giocatore sta ancora rompendo un blocco. */
@Mixin(ServerPlayerGameMode.class)
public interface ServerPlayerGameModeAccessor {
	@Accessor("isDestroyingBlock")
	boolean riccos$staRompendo();
}

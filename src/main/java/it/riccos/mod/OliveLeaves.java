package it.riccos.mod;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/** Foglie d'ulivo: col tempo mettono le olive; quelle con le olive si raccolgono col click destro e tornano normali. */
public class OliveLeaves extends UntintedParticleLeavesBlock {
	private final boolean conOlive;

	public OliveLeaves(boolean conOlive, float p, ParticleOptions part, Properties props) {
		super(p, part, Optional.empty(), props);
		this.conOlive = conOlive;
	}

	private static Block registerBlock(String n) { return BuiltInRegistries.BLOCK.getValue(Flowers.id(n)); }

	@Override
	protected boolean isRandomlyTicking(BlockState s) { return !conOlive || super.isRandomlyTicking(s); }

	@Override
	protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
		super.randomTick(s, l, p, r);                               // decadimento delle foglie lontane dal tronco
		if (!conOlive && l.getBlockState(p).is(this) && r.nextInt(45) == 0)
			l.setBlock(p, registerBlock("fruiting_olive_leaves").withPropertiesOf(l.getBlockState(p)), 2);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!conOlive) return InteractionResult.PASS;
		if (level instanceof ServerLevel sl) {
			popResource(sl, pos, new ItemStack(Kitchen4.OLIVE, 1 + sl.getRandom().nextInt(2)));
			sl.playSound(null, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + sl.getRandom().nextFloat() * 0.4F);
			BlockState n = registerBlock("olive_leaves").withPropertiesOf(s);
			sl.setBlock(pos, n, 2);
			sl.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, n));
		}
		return InteractionResult.SUCCESS;
	}
}

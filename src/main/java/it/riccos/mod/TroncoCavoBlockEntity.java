package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Il blocco infilato nel tronco cavo (e gli oggetti da ridare quando si rompe). */
public class TroncoCavoBlockEntity extends BlockEntity {
	private BlockState blocco = Blocks.AIR.defaultBlockState();
	private ItemStack oggetto = ItemStack.EMPTY;
	private ItemStack extra = ItemStack.EMPTY;

	public TroncoCavoBlockEntity(BlockPos pos, BlockState state) {
		super(TroncoCavo.BE, pos, state);
	}

	public BlockState blocco() {
		return blocco;
	}

	/** Mette un blocco dentro; se c'era già il vaso, "extra" è il fiore aggiunto. */
	public void metti(ItemStack oggetto, BlockState blocco, ItemStack extra) {
		this.oggetto = oggetto;
		this.blocco = blocco;
		if (!extra.isEmpty()) this.extra = extra;
		setChanged();
		if (level != null) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		blocco = in.read("blocco", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
		oggetto = in.read("oggetto", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
		extra = in.read("extra", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.store("blocco", BlockState.CODEC, blocco);
		out.store("oggetto", ItemStack.OPTIONAL_CODEC, oggetto);
		out.store("extra", ItemStack.OPTIONAL_CODEC, extra);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		return saveWithoutMetadata(registries);
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null && !level.isClientSide()) {
			if (!oggetto.isEmpty()) Block.popResource(level, pos, oggetto);
			if (!extra.isEmpty()) Block.popResource(level, pos, extra);
			oggetto = ItemStack.EMPTY;
			extra = ItemStack.EMPTY;
		}
	}
}

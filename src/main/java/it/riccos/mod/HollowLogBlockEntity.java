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
public class HollowLogBlockEntity extends BlockEntity {
	private BlockState registerBlock = Blocks.AIR.defaultBlockState();
	private ItemStack registerItem = ItemStack.EMPTY;
	private ItemStack extra = ItemStack.EMPTY;

	public HollowLogBlockEntity(BlockPos pos, BlockState state) {
		super(HollowLogs.BE, pos, state);
	}

	public BlockState registerBlock() {
		return registerBlock;
	}

	/** Mette un blocco dentro; se c'era già il vaso, "extra" è il fiore aggiunto. */
	public void placeIfFree(ItemStack registerItem, BlockState registerBlock, ItemStack extra) {
		this.registerItem = registerItem;
		this.registerBlock = registerBlock;
		if (!extra.isEmpty()) this.extra = extra;
		setChanged();
		if (level != null) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		registerBlock = in.read("blocco", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
		registerItem = in.read("oggetto", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
		extra = in.read("extra", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.store("blocco", BlockState.CODEC, registerBlock);
		out.store("oggetto", ItemStack.OPTIONAL_CODEC, registerItem);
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
			if (!registerItem.isEmpty()) Block.popResource(level, pos, registerItem);
			if (!extra.isEmpty()) Block.popResource(level, pos, extra);
			registerItem = ItemStack.EMPTY;
			extra = ItemStack.EMPTY;
		}
	}
}

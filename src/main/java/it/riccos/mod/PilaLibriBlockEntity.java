package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Ricorda i colori dei libri della pila, dal basso verso l'alto. */
public class PilaLibriBlockEntity extends BlockEntity {
	private int[] colori = {PilaLibri.MARRONE_LIBRO};

	public PilaLibriBlockEntity(BlockPos pos, BlockState state) {
		super(RiccosMod.PILA_LIBRI_BE, pos, state);
	}

	public int[] colori() {
		return colori;
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		colori = in.getIntArray("colori").orElse(new int[]{PilaLibri.MARRONE_LIBRO});
		if (level != null && level.isClientSide()) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 8);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putIntArray("colori", colori);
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
	protected void applyImplicitComponents(DataComponentGetter getter) {
		super.applyImplicitComponents(getter);
		CustomModelData cmd = getter.get(DataComponents.CUSTOM_MODEL_DATA);
		if (cmd != null && !cmd.colors().isEmpty()) {
			colori = cmd.colors().stream().limit(PilaLibriBlock.MAX).mapToInt(Integer::intValue).toArray();
		}
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder builder) {
		super.collectImplicitComponents(builder);
		builder.set(DataComponents.CUSTOM_MODEL_DATA, PilaLibri.dati(colori));
	}

	public ItemStack comeOggetto() {
		ItemStack s = new ItemStack(RiccosMod.PILA_LIBRI_ITEM);
		s.set(DataComponents.CUSTOM_MODEL_DATA, PilaLibri.dati(colori));
		return s;
	}
}

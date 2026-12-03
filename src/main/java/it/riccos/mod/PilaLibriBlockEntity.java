package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** I libri veri della pila (dal basso verso l'alto), con tutto quello che hanno dentro. */
public class PilaLibriBlockEntity extends BlockEntity {
	private final List<ItemStack> libri = new ArrayList<>();

	public PilaLibriBlockEntity(BlockPos pos, BlockState state) {
		super(RiccosMod.PILA_LIBRI_BE, pos, state);
	}

	private int disegnati = 0;

	/** Lato client, ogni tick: se i colori sono cambiati da quando la pila è stata disegnata, la ridisegna subito. */
	public static void tickClient(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, PilaLibriBlockEntity be) {
		int h = java.util.Arrays.hashCode(be.colori()) * 31 + be.libri.size();
		if (h != be.disegnati) {
			be.disegnati = h;
			level.sendBlockUpdated(pos, state, state, 8);
		}
	}

	public boolean haIncantati() {
		for (ItemStack s : libri) if (s.is(Items.ENCHANTED_BOOK) || s.hasFoil()) return true;
		return false;
	}

	public List<ItemStack> libri() {
		return libri;
	}

	public void aggiungi(ItemStack libro) {
		if (libri.size() < PilaLibriBlock.MAX) libri.add(libro);
		aggiorna();
	}

	public ItemStack togliInCima() {
		ItemStack s = libri.isEmpty() ? ItemStack.EMPTY : libri.remove(libri.size() - 1);
		aggiorna();
		return s;
	}

	/** Salva e manda subito i dati nuovi ai giocatori vicini. */
	private void aggiorna() {
		setChanged();
		if (level != null && !level.isClientSide()) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
	}

	/** Colori per il disegno, dal basso verso l'alto. */
	public int[] colori() {
		int[] c = new int[libri.size()];
		for (int i = 0; i < c.length; i++) c[i] = PilaLibri.colore(libri.get(i));
		return c;
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		libri.clear();
		libri.addAll(in.read("libri", ItemStack.CODEC.listOf()).orElse(List.of()));
		if (libri.isEmpty()) {
			// pile fatte con la versione precedente (solo colori): diventano libri del colore giusto
			for (int col : in.getIntArray("colori").orElse(new int[0])) libri.add(PilaLibri.libroDiColore(col));
		}
		if (level != null && level.isClientSide()) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 8);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.store("libri", ItemStack.CODEC.listOf(), List.copyOf(libri));
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		return saveWithoutMetadata(registries);
	}

	/** Quando la pila viene distrutta, i libri cadono per terra. */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null && !level.isClientSide()) {
			for (ItemStack s : libri) Block.popResource(level, pos, s);
			libri.clear();
		}
	}
}

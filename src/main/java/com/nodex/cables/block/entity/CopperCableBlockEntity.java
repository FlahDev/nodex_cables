package com.nodex.cables.block.entity;

import com.nodex.cables.registry.BlockRegistry;
import com.nodex.cables.screen.CopperCableLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class CopperCableBlockEntity extends BlockEntity implements MenuProvider {

  public enum RedstoneMode { ALWAYS_ACTIVE, ACTIVE_WITH_SIGNAL, ACTIVE_WITHOUT_SIGNAL, NEVER_ACTIVE }

  public enum ConnectionMode {
    INPUT,      // Puxa do vizinho para o cabo
    OUTPUT,     // Empurra do cabo para o vizinho
    IN_OUT,     // Faz ambos
    DISABLED    // Desativado
  }

  // Buffer interno do cabo (4 slots como você definiu)
  public final ItemStackHandler inventory = new ItemStackHandler(4) {
    @Override
    protected void onContentsChanged(int slot) {
      setChanged();
    }
  };

  // Usando EnumMap por ser mais performático que HashMap para Directions
  private final Map<Direction, ConnectionMode> sideModes = new EnumMap<>(Direction.class);
  private RedstoneMode redstoneMode = RedstoneMode.ALWAYS_ACTIVE;

  public CopperCableBlockEntity(BlockPos pos, BlockState state) {
    super(BlockRegistry.COPPER_CABLE_ENTITY.get(), pos, state);
    // Inicializa todas as faces como DISABLED ou IN_OUT conforme sua preferência
    for (Direction dir : Direction.values()) {
      sideModes.put(dir, ConnectionMode.DISABLED);
    }
  }

  // --- LÓGICA DE EXECUÇÃO (TICK) ---

  public static void tick(Level level, BlockPos pos, BlockState state, CopperCableBlockEntity be) {
    if (level.isClientSide) return;

    if (!be.isRedstoneEnabled()) return;

    for (Direction dir : Direction.values()) {
      ConnectionMode mode = be.getSideMode(dir);
      if (mode == ConnectionMode.DISABLED) continue;

      // Tenta obter o inventário vizinho
      IItemHandler neighborInv = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(dir), dir.getOpposite());

      if (neighborInv != null) {
        // Lógica de Entrada (Puxar)
        if (mode == ConnectionMode.INPUT || mode == ConnectionMode.IN_OUT) {
          moveItems(neighborInv, be.inventory, 1);
        }

        // Lógica de Saída (Empurrar)
        if (mode == ConnectionMode.OUTPUT || mode == ConnectionMode.IN_OUT) {
          moveItems(be.inventory, neighborInv, 1);
        }
      }
    }
  }

  private static void moveItems(IItemHandler from, IItemHandler to, int amount) {
    for (int i = 0; i < from.getSlots(); i++) {
      ItemStack stackInSlot = from.getStackInSlot(i);
      if (stackInSlot.isEmpty()) continue;

      // Simula a extração
      ItemStack extracted = from.extractItem(i, amount, true);
      if (extracted.isEmpty()) continue;

      // Simula a inserção
      ItemStack remaining = ItemHandlerHelper.insertItemStacked(to, extracted, true);
      int accepted = extracted.getCount() - remaining.getCount();

      if (accepted > 0) {
        // Realiza a transferência real
        ItemStack realExtracted = from.extractItem(i, accepted, false);
        ItemHandlerHelper.insertItemStacked(to, realExtracted, false);
        break; // Transfere um tipo de item por braço por tick
      }
    }
  }

  public boolean isRedstoneEnabled() {
    boolean hasSignal = level != null && level.hasNeighborSignal(worldPosition);
    return switch (this.redstoneMode) {
      case ALWAYS_ACTIVE -> true;
      case ACTIVE_WITH_SIGNAL -> hasSignal;
      case ACTIVE_WITHOUT_SIGNAL -> !hasSignal;
      case NEVER_ACTIVE -> false;
    };
  }

  // --- INTERAÇÃO E UI ---

  public void cycleMode(Direction side) {
    ConnectionMode current = getSideMode(side);
    ConnectionMode next = ConnectionMode.values()[(current.ordinal() + 1) % ConnectionMode.values().length];
    sideModes.put(side, next);
    sync();
  }

  public ConnectionMode getSideMode(Direction side) {
    return sideModes.getOrDefault(side, ConnectionMode.DISABLED);
  }

  public void cycleRedstoneMode() {
    Map<RedstoneMode, RedstoneMode> cycleMap = Map.of(
            RedstoneMode.ALWAYS_ACTIVE, RedstoneMode.ACTIVE_WITH_SIGNAL,
            RedstoneMode.ACTIVE_WITH_SIGNAL, RedstoneMode.ACTIVE_WITHOUT_SIGNAL,
            RedstoneMode.ACTIVE_WITHOUT_SIGNAL, RedstoneMode.NEVER_ACTIVE,
            RedstoneMode.NEVER_ACTIVE, RedstoneMode.ALWAYS_ACTIVE
    );
    this.redstoneMode = cycleMap.getOrDefault(this.redstoneMode, RedstoneMode.ALWAYS_ACTIVE);
    sync();
  }

  public RedstoneMode getRedstoneMode() {
    return this.redstoneMode;
  }

  private void sync() {
    setChanged();
    if (level != null) {
      level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }
  }

  // --- PERSISTÊNCIA (NBT) ---

  @Override
  protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    tag.put("Inventory", inventory.serializeNBT(registries));
    tag.putInt("RedstoneMode", redstoneMode.ordinal());
    for (Direction dir : Direction.values()) {
      tag.putInt("Mode_" + dir.getName(), sideModes.get(dir).ordinal());
    }
  }

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    if (tag.contains("Inventory")) {
      inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
    }
    if (tag.contains("RedstoneMode")) {
      redstoneMode = RedstoneMode.values()[tag.getInt("RedstoneMode")];
    }
    for (Direction dir : Direction.values()) {
      String key = "Mode_" + dir.getName();
      if (tag.contains(key)) {
        sideModes.put(dir, ConnectionMode.values()[tag.getInt(key)]);
      }
    }
  }

  // --- CAPABILITIES E MENU ---

  @Override
  public ClientboundBlockEntityDataPacket getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    return saveWithoutMetadata(registries);
  }

  @Override
  public Component getDisplayName() {
    return Component.literal("Cabo de Cobre");
  }

  @Nullable
  @Override
  public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
    return new CopperCableLogic(containerId, playerInventory, this.worldPosition);
  }
}
package com.nodex.cables.screen;

import com.nodex.cables.block.entity.CopperCableBlockEntity;
import com.nodex.cables.modules.screen.ScreenLogic;
import com.nodex.cables.registry.ScreensRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.items.SlotItemHandler;

public class CopperCableLogic extends ScreenLogic {
  private final BlockPos pos;
  private CopperCableBlockEntity blockEntity;

  public CopperCableLogic(int containerId, Inventory inv, BlockPos pos) {
    super(ScreensRegistry.COPPER_CABLE_LOGIC.get(), containerId, inv, pos, 123);
    this.pos = pos;

  // No construtor da CopperCableLogic.java
    if (inv.player.level().getBlockEntity(pos) instanceof CopperCableBlockEntity be) {
      this.blockEntity = be;

      // Tente estes valores (ajuste conforme necessário):
      // Se antes era 80, 35 -> Vamos para 81, 37
      this.addSlot(new SlotItemHandler(be.inventory, 0, 96, 40));
    }
  }

  public CopperCableLogic(int containerId, Inventory inv, FriendlyByteBuf extraData) {
    this(containerId, inv, extraData.readBlockPos());
  }

  // --- MÉTODOS DE ACESSO PARA A UI ---

  // Este é o método que a sua UI está procurando!
  public CopperCableBlockEntity getBlockEntity() {
    return this.blockEntity;
  }

  public BlockPos getBlockPos() {
    return this.pos;
  }

  private void addPlayerInventory(Inventory playerInventory) {
    int xPadrao = 8; // O padrão do Minecraft é 8
    int yInventario = 84; // Onde começa o blocão de 3x9
    int yHotbar = 142; // Onde fica a fileira de baixo

    // Inventário
    for (int i = 0; i < 3; ++i) {
      for (int j = 0; j < 9; ++j) {
        this.addSlot(new Slot(playerInventory, j + i * 9 + 9, xPadrao + j * 18, yInventario + i * 18));
      }
    }

    // Hotbar
    for (int k = 0; k < 9; ++k) {
      this.addSlot(new Slot(playerInventory, k, xPadrao + k * 18, yHotbar));
    }
  }
}
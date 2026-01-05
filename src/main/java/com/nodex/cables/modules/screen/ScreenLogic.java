package com.nodex.cables.modules.screen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public abstract class ScreenLogic extends AbstractContainerMenu {
  protected final BlockPos pos;

  protected ScreenLogic(MenuType<?> menuType, int containerId, Inventory inv, BlockPos pos, int inventoryStartY) {
    super(menuType, containerId);
    this.pos = pos;

    // Adiciona os slots do player na posição informada
    addPlayerInventory(inv, inventoryStartY);
    addPlayerHotbar(inv, inventoryStartY + 58);
  }

  // Na ScreenLogic.java (ou na sua classe base de Menu)
  private void addPlayerInventory(Inventory playerInventory, int startY) {
    // 25 é o ajuste para bater com o desenho em 24 (item centralizado)
    int xStart = (176/*largura padrão*/ == 210/*sua largura*/) ? 8 : 25;
    // Ou simplesmente force o 25 se todas as suas telas forem de 210px:
    xStart = 25;

    for (int i = 0; i < 3; ++i) {
      for (int l = 0; l < 9; ++l) {
        this.addSlot(new Slot(playerInventory, l + i * 9 + 9, xStart + l * 18, startY + i * 18));
      }
    }
  }

  private void addPlayerHotbar(Inventory playerInventory, int startY) {
    int xStart = 25; // O mesmo valor usado acima
    for (int i = 0; i < 9; ++i) {
      this.addSlot(new Slot(playerInventory, i, xStart + i * 18, startY));
    }
  }

  @Override
  public boolean stillValid(Player player) { return true; }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    ItemStack itemstack = ItemStack.EMPTY;
    Slot slot = this.slots.get(index);
    if (slot != null && slot.hasItem()) {
      ItemStack itemstack1 = slot.getItem();
      itemstack = itemstack1.copy();
      if (index < 36) { // Inventário para Máquina
        if (!this.moveItemStackTo(itemstack1, 36, this.slots.size(), false)) return ItemStack.EMPTY;
      } else { // Máquina para Inventário
        if (!this.moveItemStackTo(itemstack1, 0, 36, true)) return ItemStack.EMPTY;
      }
      if (itemstack1.isEmpty()) slot.set(ItemStack.EMPTY);
      else slot.setChanged();
    }
    return itemstack;
  }
}
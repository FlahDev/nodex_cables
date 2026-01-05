package com.nodex.cables.modules.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class ScreenUI<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {

  public ScreenUI(T menu, Inventory inventory, Component title, int customHeight) {
    super(menu, inventory, title);
    this.imageWidth = 210;
    this.imageHeight = customHeight + 112;
    this.inventoryLabelY = customHeight + 12;
    this.titleLabelY = 6;
  }

  @Override
  protected void init() {
    super.init();
    // Centraliza o título
    this.titleLabelX = (this.imageWidth / 2) - (this.font.width(this.title) / 2);

    // CENTRALIZA o label "Inventory"
    this.inventoryLabelX = (this.imageWidth - 162) / 2;
  }

  @Override
  protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
    int x = (this.width - this.imageWidth) / 2;
    int y = (this.height - this.imageHeight) / 2;

    // 1. Fundo da tela
    renderBackgroundBox(graphics, x, y, this.imageWidth, this.imageHeight);

    // 2. DESENHO DO SLOT CENTRAL (O slot do cabo)
    // x + 95 centraliza horizontalmente (considerando slot de 18px em tela de 210px)
    // y + 39 coloca o slot no meio da área customizada de 100px
    drawSlot(graphics, x + 95, y + 39);

    // 3. Linha de divisão
    int lineY = y + (this.inventoryLabelY - 8);
    graphics.fill(x + 7, lineY, x + this.imageWidth - 7, lineY + 1, 0xFF8B8B8B);
    graphics.fill(x + 7, lineY + 1, x + this.imageWidth - 7, lineY + 2, 0xFFFFFFFF);

    // 4. Inventário do Jogador centralizado
    drawInventorySlots(graphics, x + 24, y + this.inventoryLabelY + 10);
  }

  private void drawInventorySlots(GuiGraphics graphics, int startX, int startY) {
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        drawSlot(graphics, startX + col * 18, startY + row * 18);
      }
    }
    int hotbarY = startY + 58;
    for (int col = 0; col < 9; col++) {
      drawSlot(graphics, startX + col * 18, hotbarY);
    }
  }

  private void drawSlot(GuiGraphics graphics, int x, int y) {
    // Desenho clássico de slot (Sombra, Luz e Fundo)
    graphics.fill(x, y, x + 18, y + 18, 0xFF373737); // Borda superior/esquerda escura
    graphics.fill(x + 1, y + 1, x + 18, y + 18, 0xFFFFFFFF); // Borda inferior/direita clara
    graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B); // Fundo cinza padrão
  }

  protected void renderBackgroundBox(GuiGraphics graphics, int x, int y, int w, int h) {
    graphics.fill(x + 1, y, x + w - 1, y + h, 0xFFC6C6C6);
    graphics.fill(x, y + 1, x + 1, y + h - 1, 0xFFC6C6C6);
    graphics.fill(x + w - 1, y + 1, x + w, y + h - 1, 0xFFC6C6C6);
    graphics.fill(x + 1, y, x + w - 1, y + 1, 0xFFFFFFFF);
    graphics.fill(x, y + 1, x + 1, y + h - 1, 0xFFFFFFFF);
    graphics.fill(x + w - 1, y + 1, x + w, y + h, 0xFF555555);
    graphics.fill(x + 1, y + h - 1, x + w, y + h, 0xFF555555);
  }

  @Override
  public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
    this.renderBackground(graphics, mouseX, mouseY, partialTicks);
    super.render(graphics, mouseX, mouseY, partialTicks);
    this.renderTooltip(graphics, mouseX, mouseY);
  }
}
package com.nodex.cables.screen;

import com.nodex.cables.block.entity.CopperCableBlockEntity;
import com.nodex.cables.modules.screen.ScreenUI;
import com.nodex.cables.network.RedstoneModePayload;
import com.nodex.cables.network.SideModePayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

public class CopperCableUI extends ScreenUI<CopperCableLogic> {
  private Button redstoneButton;
  // Lista para guardarmos os botões de face e facilitar a atualização
  private final List<FaceButton> faceButtons = new ArrayList<>();

  public CopperCableUI(CopperCableLogic menu, Inventory inventory, Component title) {
    super(menu, inventory, title, 100);
  }

  // Record auxiliar para mapear o botão à sua direção
  private record FaceButton(Button button, Direction direction) {}

  @Override
  protected void init() {
    super.init();
    faceButtons.clear();
    int x = (this.width - this.imageWidth) / 2;
    int y = (this.height - this.imageHeight) / 2;

    Direction[] dirs = Direction.values();
    int buttonWidth = 20;
    int spacing = 2;
    int totalGroupWidth = (dirs.length * buttonWidth) + ((dirs.length - 1) * spacing);
    int startX = (this.imageWidth - totalGroupWidth) / 2;

    // Criando os botões de face (N, S, E, W, U, D)
    for (int i = 0; i < dirs.length; i++) {
      Direction dir = dirs[i];

      Button btn = Button.builder(getButtonText(dir), (b) -> {
                PacketDistributor.sendToServer(new SideModePayload(menu.getBlockPos(), dir));
              })
              .pos(x + startX + (i * (buttonWidth + spacing)), y + 70)
              .size(buttonWidth, 20)
              .build();

      addRenderableWidget(btn);
      faceButtons.add(new FaceButton(btn, dir));
    }

    // Botão de Redstone
    this.redstoneButton = addRenderableWidget(Button.builder(Component.literal("A"), (btn) -> {
              PacketDistributor.sendToServer(new RedstoneModePayload(menu.getBlockPos()));
            })
            .pos(x + 148, y + 37)
            .size(20, 20)
            .build());
  }

  @Override
  public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
    super.render(graphics, mouseX, mouseY, partialTicks);

    CopperCableBlockEntity be = menu.getBlockEntity();
    if (be == null) return;

    // 1. Atualiza o texto do botão de Redstone
    if (this.redstoneButton != null) {
      String label = switch(be.getRedstoneMode()) {
        case ALWAYS_ACTIVE -> "A";
        case ACTIVE_WITH_SIGNAL -> "S";
        case ACTIVE_WITHOUT_SIGNAL -> "W";
        case NEVER_ACTIVE -> "N";
      };
      this.redstoneButton.setMessage(Component.literal(label));
    }

    // 2. Atualiza o texto e cor dos botões de face dinamicamente
    for (FaceButton fb : faceButtons) {
      fb.button().setMessage(getButtonText(fb.direction()));
    }
  }

  private Component getButtonText(Direction dir) {
    CopperCableBlockEntity.ConnectionMode mode = menu.getBlockEntity().getSideMode(dir);
    // Pegamos apenas a primeira letra: North -> N
    String label = dir.getName().substring(0,1).toUpperCase();

    return switch(mode) {
      case INPUT -> Component.literal(label).withStyle(ChatFormatting.BLUE);    // Azul
      case OUTPUT -> Component.literal(label).withStyle(ChatFormatting.GOLD);   // Laranja
      case IN_OUT -> Component.literal(label).withStyle(ChatFormatting.GREEN);  // Verde
      case DISABLED -> Component.literal(label).withStyle(ChatFormatting.GRAY); // Cinza
    };
  }
}
package com.nodex.cables;

import com.nodex.cables.init.InitializeScreens;
import com.nodex.cables.registry.NetworkRegistry;

import com.nodex.cables.registry.BlockRegistry;
import com.nodex.cables.registry.ItemRegistry;
import com.nodex.cables.registry.ScreensRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.javafmlmod.FMLModContainer;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(NodexCables.MOD_ID)
public class NodexCables {
  public static final String MOD_ID = "nodex_cables";

  public NodexCables(IEventBus modEventBus, FMLModContainer container) {
    // Registros básicos (Servidor e Cliente)
    BlockRegistry.BLOCKS.register(modEventBus);
    ItemRegistry.ITEMS.register(modEventBus);
    BlockRegistry.BLOCK_ENTITIES.register(modEventBus);
    ScreensRegistry.MENUS.register(modEventBus);


    // Tudo o que for apenas do CLIENTE (Visual)
    if (FMLEnvironment.dist.isClient()) {
      // DEV Config - Maximizar a janela
      modEventBus.addListener(this::onClientSetup);


      // Registrar as telas (Screens)
      modEventBus.addListener(InitializeScreens::initialize);

      // newtork
      modEventBus.addListener(NetworkRegistry::register);

    }
  }

  // Método para configurar coisas do cliente (como a janela)
  private void onClientSetup(FMLClientSetupEvent event) {
    event.enqueueWork(() -> {
      long windowHandle = net.minecraft.client.Minecraft.getInstance().getWindow().getWindow();
      org.lwjgl.glfw.GLFW.glfwMaximizeWindow(windowHandle);
    });
  }


}
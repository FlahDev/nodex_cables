package com.nodex.cables.init;

import com.nodex.cables.registry.ScreensRegistry;

import com.nodex.cables.screen.CopperCableUI;

import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

// Método para ligar o Menu à Screen
public class InitializeScreens {
  public static void initialize(RegisterMenuScreensEvent event) {
    event.register(ScreensRegistry.COPPER_CABLE_LOGIC.get(), CopperCableUI::new);
  }
}

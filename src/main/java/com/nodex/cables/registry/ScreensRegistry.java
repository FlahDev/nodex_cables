package com.nodex.cables.registry;

import com.nodex.cables.NodexCables;
import com.nodex.cables.screen.CopperCableLogic;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ScreensRegistry {
  public static final DeferredRegister<MenuType<?>> MENUS =
          DeferredRegister.create(Registries.MENU, NodexCables.MOD_ID);

  // Corrigido: Usando FeatureFlags.VANILLA_SET
  public static final DeferredHolder<MenuType<?>, MenuType<CopperCableLogic>> COPPER_CABLE_LOGIC =
          MENUS.register("copper_cable", () -> new MenuType<>(
                  (IContainerFactory<CopperCableLogic>) CopperCableLogic::new,
                  FeatureFlags.VANILLA_SET // O nome correto é VANILLA_SET
          ));
}
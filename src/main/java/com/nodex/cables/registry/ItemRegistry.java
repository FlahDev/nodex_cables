package com.nodex.cables.registry;

import com.nodex.cables.NodexCables;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ItemRegistry {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, NodexCables.MOD_ID);

    public static final DeferredHolder<Item, BlockItem> COPPER_CABLE_ITEM =
            ITEMS.register(
                    "copper_cable",
                    () -> new BlockItem(
                            BlockRegistry.COPPER_CABLE.get(),
                            new Item.Properties()
                    )
            );
}

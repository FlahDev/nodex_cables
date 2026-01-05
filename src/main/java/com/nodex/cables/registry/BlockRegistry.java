package com.nodex.cables.registry;

import com.nodex.cables.NodexCables;
import com.nodex.cables.block.CopperCableBlock; // Importe a SUA classe de bloco
import com.nodex.cables.block.entity.CopperCableBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class BlockRegistry {

  public static final DeferredRegister<Block> BLOCKS =
          DeferredRegister.create(Registries.BLOCK, NodexCables.MOD_ID);

  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
          DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, NodexCables.MOD_ID);

  // CORREÇÃO 1: Use 'CopperCableBlock' em vez de apenas 'Block'
  public static final DeferredHolder<Block, CopperCableBlock> COPPER_CABLE =
          BLOCKS.register(
                  "copper_cable",
                  () -> new CopperCableBlock(BlockBehaviour.Properties.of()
                          .mapColor(MapColor.COLOR_ORANGE)
                          .strength(1.5f)
                          .noOcclusion()
                  )
          );

  // CORREÇÃO 2: Tipagem correta para o Block Entity
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopperCableBlockEntity>> COPPER_CABLE_ENTITY =
          BLOCK_ENTITIES.register(
                  "copper_cable", // Nome no registro
                  () -> BlockEntityType.Builder.of(
                          CopperCableBlockEntity::new,
                          COPPER_CABLE.get() // Vincula o BE ao Bloco
                  ).build(null)
          );
}
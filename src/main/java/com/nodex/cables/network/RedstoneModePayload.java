package com.nodex.cables.network;

import com.nodex.cables.block.entity.CopperCableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RedstoneModePayload(BlockPos pos) implements CustomPacketPayload {

  // CORREÇÃO: Usando ResourceLocation.fromNamespaceAndPath
  public static final Type<RedstoneModePayload> TYPE = new Type<>(
          ResourceLocation.fromNamespaceAndPath("nodex_cables", "redstone_mode")
  );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  // Usando o StreamCodec moderno da 1.21
  public static final StreamCodec<FriendlyByteBuf, RedstoneModePayload> STREAM_CODEC = StreamCodec.composite(
          BlockPos.STREAM_CODEC, RedstoneModePayload::pos,
          RedstoneModePayload::new
  );

  public static void handle(final RedstoneModePayload payload, final IPayloadContext context) {
    context.enqueueWork(() -> {
      var level = context.player().level();
      // Verifica se o bloco ainda existe e é o cabo correto
      if (level.getBlockEntity(payload.pos()) instanceof CopperCableBlockEntity be) {
        be.cycleRedstoneMode();
      }
    });
  }
}
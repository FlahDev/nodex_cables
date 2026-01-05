package com.nodex.cables.network;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SideModePayload(BlockPos pos, Direction side) implements CustomPacketPayload {
  public static final Type<SideModePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("nodex_cables", "side_mode"));

  public static final StreamCodec<FriendlyByteBuf, SideModePayload> CODEC = StreamCodec.ofMember(
          SideModePayload::write, SideModePayload::new);

  public SideModePayload(FriendlyByteBuf buffer) {
    this(buffer.readBlockPos(), buffer.readEnum(Direction.class));
  }

  public void write(FriendlyByteBuf buffer) {
    buffer.writeBlockPos(pos);
    buffer.writeEnum(side);
  }

  @Override
  public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
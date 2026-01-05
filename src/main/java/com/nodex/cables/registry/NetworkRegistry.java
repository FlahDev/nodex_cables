package com.nodex.cables.registry;

import com.nodex.cables.block.entity.CopperCableBlockEntity;
import com.nodex.cables.network.RedstoneModePayload;
import com.nodex.cables.network.SideModePayload;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class NetworkRegistry {

  public static void register(final RegisterPayloadHandlersEvent event) {
    final PayloadRegistrar registrar = event.registrar("1.0.0");

    registrar.playToServer(RedstoneModePayload.TYPE, RedstoneModePayload.STREAM_CODEC, RedstoneModePayload::handle);

// No seu registrador de payloads (NeoForge)
    registrar.playToServer(
            SideModePayload.TYPE,
            SideModePayload.CODEC,
            (payload, context) -> {
              context.enqueueWork(() -> {
                // Este código executa apenas no Servidor quando o pacote chega
                net.minecraft.world.level.Level level = context.player().level();

                // Localizamos a Block Entity pela posição enviada no pacote
                if (level.getBlockEntity(payload.pos()) instanceof com.nodex.cables.block.entity.CopperCableBlockEntity be) {
                  // Chamamos o método de ciclo que criamos na Entity
                  // Nota: Verifique se na sua classe o campo é 'side' ou 'dir' (no seu record é 'side')
                  be.cycleMode(payload.side());
                }
              });
            }
    );
  }
}

package de.elicosmetics;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Läuft auf dem Server (auch in LAN-Welten) und verteilt die Auswahl an alle. */
public class EliCosmeticsCommon implements ModInitializer {
    private final Map<UUID, Integer> players = new HashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(SyncPayload.TYPE, SyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncPayload.TYPE, SyncPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SyncPayload.TYPE, (payload, context) -> {
            UUID id = context.player().getUUID();
            boolean isNew = !players.containsKey(id);
            players.put(id, payload.data());
            for (var other : PlayerLookup.all(context.server())) {
                if (ServerPlayNetworking.canSend(other, SyncPayload.TYPE)) {
                    ServerPlayNetworking.send(other, new SyncPayload(id, payload.data()));
                }
            }
            if (isNew) players.forEach((uuid, data) ->
                    ServerPlayNetworking.send(context.player(), new SyncPayload(uuid, data)));
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> players.remove(handler.player.getUUID()));
    }
}

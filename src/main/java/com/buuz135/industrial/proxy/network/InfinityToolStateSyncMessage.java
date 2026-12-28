package com.buuz135.industrial.proxy.network;

import com.buuz135.industrial.proxy.client.InfinityToolClientState;
import com.hrznstudio.titanium.network.Message;
import dev.xhyrom.graft.core.network.IPayloadContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.UUID;

public class InfinityToolStateSyncMessage extends Message {

    public UUID playerId;
    public int action;

    public InfinityToolStateSyncMessage(UUID playerId, int action) {
        this.playerId = playerId;
        this.action = action;
    }

    public InfinityToolStateSyncMessage() {
    }

    @Override
    protected void handleMessage(IPayloadContext context) {
        if (context.player().level().isClientSide) {
            ClientHandler.apply(playerId, action);
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class ClientHandler {
        private static void apply(UUID playerId, int action) {
            InfinityToolClientState.setRemoteAction(playerId, action);
        }
    }
}

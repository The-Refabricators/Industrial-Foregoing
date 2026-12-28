package com.buuz135.industrial.proxy.network;

import com.buuz135.industrial.proxy.event.InfinityToolStateTracker;
import com.hrznstudio.titanium.network.Message;
import dev.xhyrom.graft.core.network.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;

public class InfinityToolStateMessage extends Message {

    public int action;

    public InfinityToolStateMessage(int action) {
        this.action = action;
    }

    public InfinityToolStateMessage() {
    }

    @Override
    protected void handleMessage(IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            InfinityToolStateTracker.handleState(player, action);
        }
    }
}

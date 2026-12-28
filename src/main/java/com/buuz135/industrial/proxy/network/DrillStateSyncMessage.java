/*
 * This file is part of Industrial Foregoing.
 *
 * Copyright 2021, Buuz135
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in the
 * Software without restriction, including without limitation the rights to use, copy,
 * modify, merge, publish, distribute, sublicense, and/or sell copies of the Software,
 * and to permit persons to whom the Software is furnished to do so, subject to the
 * following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies
 * or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE
 * FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE,
 * ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package com.buuz135.industrial.proxy.network;

import com.buuz135.industrial.proxy.client.InfinityDrillClientState;
import com.hrznstudio.titanium.network.Message;
import dev.xhyrom.graft.core.network.IPayloadContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.UUID;

public class DrillStateSyncMessage extends Message {

    public UUID playerId;
    public boolean drilling;

    public DrillStateSyncMessage(UUID playerId, boolean drilling) {
        this.playerId = playerId;
        this.drilling = drilling;
    }

    public DrillStateSyncMessage() {
    }

    @Override
    protected void handleMessage(IPayloadContext context) {
        if (context.player().level().isClientSide) {
            ClientHandler.apply(playerId, drilling);
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class ClientHandler {
        private static void apply(UUID playerId, boolean drilling) {
            InfinityDrillClientState.setRemoteDrilling(playerId, drilling);
        }
    }
}

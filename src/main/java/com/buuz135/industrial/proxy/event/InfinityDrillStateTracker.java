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
package com.buuz135.industrial.proxy.event;

import com.buuz135.industrial.IndustrialForegoing;
import com.buuz135.industrial.item.infinity.item.ItemInfinityDrill;
import com.buuz135.industrial.proxy.network.DrillStateSyncMessage;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class InfinityDrillStateTracker {

    private static final Map<UUID, Boolean> ACTIVE = new HashMap<>();

    private InfinityDrillStateTracker() {
    }

    public static void init() {
        EntityTrackingEvents.START_TRACKING.register((tracked, tracker) -> {
            if (tracked instanceof ServerPlayer miner && tracker instanceof ServerPlayer viewer && isActive(miner.getUUID())) {
                IndustrialForegoing.NETWORK.sendTo(new DrillStateSyncMessage(miner.getUUID(), true), viewer);
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ACTIVE.remove(handler.getPlayer().getUUID()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> clear());
    }

    public static boolean setDrilling(UUID playerId, boolean drilling) {
        if (drilling) return ACTIVE.put(playerId, Boolean.TRUE) == null;
        return ACTIVE.remove(playerId) != null;
    }

    public static boolean isActive(UUID playerId) {
        return Boolean.TRUE.equals(ACTIVE.get(playerId));
    }

    public static void clear() {
        ACTIVE.clear();
    }

    public static void handleState(ServerPlayer player, boolean drilling) {
        if (drilling && !ItemInfinityDrill.isHoldingDrill(player)) return;
        if (!setDrilling(player.getUUID(), drilling)) return;
        DrillStateSyncMessage message = new DrillStateSyncMessage(player.getUUID(), drilling);
        for (ServerPlayer viewer : PlayerLookup.tracking(player)) {
            IndustrialForegoing.NETWORK.sendTo(message, viewer);
        }
    }
}

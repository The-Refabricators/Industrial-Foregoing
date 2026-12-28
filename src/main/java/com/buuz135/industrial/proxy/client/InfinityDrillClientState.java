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
package com.buuz135.industrial.proxy.client;

import com.buuz135.industrial.IndustrialForegoing;
import com.buuz135.industrial.item.infinity.item.ItemInfinityDrill;
import com.buuz135.industrial.proxy.network.DrillStateMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class InfinityDrillClientState {

    private static final Map<UUID, Boolean> REMOTE_DRILLING = new HashMap<>();
    private static boolean localDrilling;
    private static boolean smokeForceDrilling;

    private InfinityDrillClientState() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        boolean active = player != null && minecraft.gameMode != null
                && shouldDrill(minecraft.gameMode.isDestroying(), ItemInfinityDrill.isHoldingDrill(player));
        if (active == localDrilling) return;
        localDrilling = active;
        if (minecraft.getConnection() != null) {
            IndustrialForegoing.NETWORK.sendToServer(new DrillStateMessage(active));
        }
    }

    public static boolean shouldDrill(boolean destroying, boolean holdingDrill) {
        return destroying && holdingDrill;
    }

    public static boolean isDrilling(Entity entity) {
        if (entity instanceof Player player && Minecraft.getInstance().player == player) {
            return localDrilling || smokeForceDrilling;
        }
        return entity != null && REMOTE_DRILLING.getOrDefault(entity.getUUID(), false);
    }

    public static void setRemoteDrilling(UUID playerId, boolean drilling) {
        if (drilling) {
            REMOTE_DRILLING.put(playerId, Boolean.TRUE);
        } else {
            REMOTE_DRILLING.remove(playerId);
        }
    }

    public static void setSmokeForceDrilling(boolean value) {
        smokeForceDrilling = value;
    }

    public static void reset() {
        REMOTE_DRILLING.clear();
        localDrilling = false;
        smokeForceDrilling = false;
    }
}

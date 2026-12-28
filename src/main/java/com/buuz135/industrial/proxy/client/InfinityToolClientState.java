package com.buuz135.industrial.proxy.client;

import com.buuz135.industrial.IndustrialForegoing;
import com.buuz135.industrial.item.infinity.InfinityToolAction;
import com.buuz135.industrial.item.infinity.item.ItemInfinityDrill;
import com.buuz135.industrial.item.infinity.item.ItemInfinityHammer;
import com.buuz135.industrial.item.infinity.item.ItemInfinitySaw;
import com.buuz135.industrial.proxy.network.InfinityToolStateMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class InfinityToolClientState {

    private static final Map<UUID, InfinityToolAction> REMOTE_ACTIONS = new HashMap<>();
    private static InfinityToolAction localAction = InfinityToolAction.NONE;
    private static InfinityToolAction smokeForceAction = InfinityToolAction.NONE;

    private InfinityToolClientState() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        InfinityToolAction action = player != null && minecraft.gameMode != null
                ? shouldActivate(minecraft.gameMode.isDestroying(), player.getMainHandItem())
                : InfinityToolAction.NONE;
        if (action == localAction) return;
        localAction = action;
        if (minecraft.getConnection() != null) {
            IndustrialForegoing.NETWORK.sendToServer(new InfinityToolStateMessage(action.id()));
        }
    }

    public static InfinityToolAction shouldActivate(boolean destroying, ItemStack held) {
        if (!destroying || held.isEmpty()) return InfinityToolAction.NONE;
        if (held.getItem() instanceof ItemInfinityDrill) return InfinityToolAction.DRILL;
        if (held.getItem() instanceof ItemInfinitySaw) return InfinityToolAction.SAW;
        if (held.getItem() instanceof ItemInfinityHammer) return InfinityToolAction.HAMMER;
        return InfinityToolAction.NONE;
    }

    public static boolean isActive(Entity entity, InfinityToolAction action) {
        if (action == null || action == InfinityToolAction.NONE || entity == null) return false;
        InfinityToolAction current;
        if (entity instanceof Player player && Minecraft.getInstance().player == player) {
            current = smokeForceAction != InfinityToolAction.NONE ? smokeForceAction : localAction;
        } else {
            current = REMOTE_ACTIONS.getOrDefault(entity.getUUID(), InfinityToolAction.NONE);
        }
        return current == action;
    }

    public static void setRemoteAction(UUID playerId, int actionId) {
        InfinityToolAction action = InfinityToolAction.byId(actionId);
        if (action == null || action == InfinityToolAction.NONE) {
            REMOTE_ACTIONS.remove(playerId);
        } else {
            REMOTE_ACTIONS.put(playerId, action);
        }
    }

    public static void setSmokeForceAction(InfinityToolAction action) {
        smokeForceAction = action == null ? InfinityToolAction.NONE : action;
    }

    public static void reset() {
        REMOTE_ACTIONS.clear();
        localAction = InfinityToolAction.NONE;
        smokeForceAction = InfinityToolAction.NONE;
    }
}

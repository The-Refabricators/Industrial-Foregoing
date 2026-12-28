package com.buuz135.industrial.proxy.event;

import com.buuz135.industrial.IndustrialForegoing;
import com.buuz135.industrial.item.infinity.InfinityToolAction;
import com.buuz135.industrial.item.infinity.item.ItemInfinityDrill;
import com.buuz135.industrial.item.infinity.item.ItemInfinityHammer;
import com.buuz135.industrial.item.infinity.item.ItemInfinitySaw;
import com.buuz135.industrial.proxy.network.InfinityToolStateSyncMessage;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class InfinityToolStateTracker {

    private static final Map<UUID, InfinityToolAction> ACTIVE = new HashMap<>();

    private InfinityToolStateTracker() {
    }

    public static void init() {
        EntityTrackingEvents.START_TRACKING.register((tracked, tracker) -> {
            if (tracked instanceof ServerPlayer miner && tracker instanceof ServerPlayer viewer) {
                InfinityToolAction action = getAction(miner.getUUID());
                if (action != InfinityToolAction.NONE) {
                    IndustrialForegoing.NETWORK.sendTo(new InfinityToolStateSyncMessage(miner.getUUID(), action.id()), viewer);
                }
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ACTIVE.remove(handler.getPlayer().getUUID()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> clear());
    }

    public static boolean setAction(UUID playerId, InfinityToolAction action) {
        if (action == InfinityToolAction.NONE) return ACTIVE.remove(playerId) != null;
        InfinityToolAction previous = ACTIVE.put(playerId, action);
        return previous != action;
    }

    public static InfinityToolAction getAction(UUID playerId) {
        return ACTIVE.getOrDefault(playerId, InfinityToolAction.NONE);
    }

    public static boolean isActive(UUID playerId) {
        return getAction(playerId) != InfinityToolAction.NONE;
    }

    public static void clear() {
        ACTIVE.clear();
    }

    public static void handleState(ServerPlayer player, int actionId) {
        InfinityToolAction action = InfinityToolAction.byId(actionId);
        if (action == null) return;
        if (action != InfinityToolAction.NONE && !isHoldingToolForAction(player, action)) return;
        if (!setAction(player.getUUID(), action)) return;
        InfinityToolStateSyncMessage message = new InfinityToolStateSyncMessage(player.getUUID(), action.id());
        for (ServerPlayer viewer : PlayerLookup.tracking(player)) {
            IndustrialForegoing.NETWORK.sendTo(message, viewer);
        }
    }

    private static boolean isHoldingToolForAction(ServerPlayer player, InfinityToolAction action) {
        ItemStack stack = player.getMainHandItem();
        return switch (action) {
            case DRILL -> stack.getItem() instanceof ItemInfinityDrill;
            case SAW -> stack.getItem() instanceof ItemInfinitySaw;
            case HAMMER -> stack.getItem() instanceof ItemInfinityHammer;
            case NONE -> true;
        };
    }
}

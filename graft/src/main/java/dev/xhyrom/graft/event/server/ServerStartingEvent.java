package dev.xhyrom.graft.event.server;

import dev.xhyrom.graft.event.Event;
import net.minecraft.server.MinecraftServer;

public class ServerStartingEvent extends Event {
    private final MinecraftServer server;

    public ServerStartingEvent(MinecraftServer server) {
        this.server = server;
    }

    public MinecraftServer getServer() {
        return this.server;
    }
}

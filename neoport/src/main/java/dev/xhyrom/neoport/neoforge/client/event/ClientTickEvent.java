package dev.xhyrom.neoport.neoforge.client.event;

import dev.xhyrom.neoport.bus.api.Event;

public abstract class ClientTickEvent extends Event {
    public static class Post extends ClientTickEvent {
    }
}

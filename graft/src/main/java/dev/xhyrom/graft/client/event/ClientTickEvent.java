package dev.xhyrom.graft.client.event;

import dev.xhyrom.graft.event.Event;

public abstract class ClientTickEvent extends Event {
    public static class Post extends ClientTickEvent {
    }
}

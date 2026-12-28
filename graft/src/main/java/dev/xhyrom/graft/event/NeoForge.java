package dev.xhyrom.graft.event;

import dev.xhyrom.graft.event.EventBus;
import dev.xhyrom.graft.event.IEventBus;

public class NeoForge {
    /** The bus for events that happen while the game runs. */
    public static final IEventBus EVENT_BUS = new EventBus();

    private NeoForge() {}
}

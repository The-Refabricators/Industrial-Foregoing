package dev.xhyrom.neoport.neoforge.common;

import dev.xhyrom.neoport.bus.EventBus;
import dev.xhyrom.neoport.bus.api.IEventBus;

public class NeoForge {
    /** The bus for events that happen while the game runs. */
    public static final IEventBus EVENT_BUS = new EventBus();

    private NeoForge() {}
}

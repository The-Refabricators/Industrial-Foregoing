package dev.xhyrom.graft.registry;

import dev.xhyrom.graft.event.Event;
import net.minecraft.core.Registry;

public class NewRegistryEvent extends Event {
    public <T> Registry<T> create(RegistryBuilder<T> builder) {
        return builder.create();
    }
}

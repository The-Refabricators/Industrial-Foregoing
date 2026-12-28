package dev.xhyrom.neoport.neoforge.registries;

import dev.xhyrom.neoport.bus.api.Event;
import net.minecraft.core.Registry;

public class NewRegistryEvent extends Event {
    public <T> Registry<T> create(RegistryBuilder<T> builder) {
        return builder.create();
    }
}

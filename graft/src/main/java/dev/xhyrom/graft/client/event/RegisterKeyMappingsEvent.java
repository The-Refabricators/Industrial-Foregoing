package dev.xhyrom.graft.client.event;

import dev.xhyrom.graft.event.Event;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

public class RegisterKeyMappingsEvent extends Event {
    public void register(KeyMapping key) {
        KeyBindingHelper.registerKeyBinding(key);
    }
}

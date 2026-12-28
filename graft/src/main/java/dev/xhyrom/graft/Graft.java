package dev.xhyrom.graft;

import dev.xhyrom.graft.registry.NeoForgeMod;
import dev.xhyrom.graft.registry.NeoForgeRegistries;
import net.fabricmc.api.ModInitializer;
import dev.xhyrom.graft.event.FabricEvents;

public class Graft implements ModInitializer {
    @Override
    public void onInitialize() {
        NeoForgeRegistries.init();
        NeoForgeMod.init();
        FabricEvents.init();
    }
}

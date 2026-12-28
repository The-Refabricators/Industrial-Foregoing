package dev.xhyrom.neoport;

import dev.xhyrom.neoport.neoforge.common.NeoForgeMod;
import dev.xhyrom.neoport.neoforge.registries.NeoForgeRegistries;
import net.fabricmc.api.ModInitializer;

public class NeoPort implements ModInitializer {
    @Override
    public void onInitialize() {
        NeoForgeRegistries.init();
        NeoForgeMod.init();
        FabricEvents.init();
    }
}

package dev.xhyrom.neoport;

import dev.xhyrom.neoport.fml.FabricModLoading;
import net.fabricmc.api.DedicatedServerModInitializer;

public class NeoPortServer implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        FabricModLoading.commonSetup();
    }
}

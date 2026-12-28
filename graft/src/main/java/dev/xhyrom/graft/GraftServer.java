package dev.xhyrom.graft;

import dev.xhyrom.graft.core.loader.FabricModLoading;
import net.fabricmc.api.DedicatedServerModInitializer;

public class GraftServer implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        FabricModLoading.commonSetup();
    }
}

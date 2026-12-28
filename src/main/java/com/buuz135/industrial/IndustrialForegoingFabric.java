package com.buuz135.industrial;

import dev.xhyrom.graft.core.loader.FabricModLoading;
import dev.xhyrom.graft.core.loading.FMLEnvironment;
import com.buuz135.industrial.utils.Reference;
import net.fabricmc.api.ModInitializer;

public class IndustrialForegoingFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        FabricModLoading.construct(Reference.MOD_ID, container ->
                new IndustrialForegoing(FMLEnvironment.dist, container.getEventBus(), container));
    }
}

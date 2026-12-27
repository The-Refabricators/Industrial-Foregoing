package com.buuz135.industrial;

import com.acula.neoport.fml.FabricModLoading;
import com.acula.neoport.fml.loading.FMLEnvironment;
import com.buuz135.industrial.utils.Reference;
import net.fabricmc.api.ModInitializer;

public class IndustrialForegoingFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        FabricModLoading.construct(Reference.MOD_ID, container ->
                new IndustrialForegoing(FMLEnvironment.dist, container.getEventBus(), container));
    }
}

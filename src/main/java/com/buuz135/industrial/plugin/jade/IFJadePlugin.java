package com.buuz135.industrial.plugin.jade;

import com.buuz135.industrial.block.IndustrialBlock;
import com.buuz135.industrial.utils.Reference;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin(Reference.MOD_ID)
public class IFJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(IndustrialMachineProvider.INSTANCE, IndustrialBlock.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(IndustrialMachineProvider.INSTANCE, IndustrialBlock.class);
    }
}

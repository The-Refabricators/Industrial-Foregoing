package com.buuz135.industrial.proxy.client;

import com.buuz135.industrial.utils.Reference;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.resources.ResourceLocation;

public final class IndustrialForegoingModels implements ModelLoadingPlugin {
    public static final ResourceLocation CAT_EARS = ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "block/catears");
    public static final ResourceLocation HYDROPONIC_SIM_PROCESSOR = ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "item/clean_hydroponic_simulation_processor");

    @Override
    public void onInitializeModelLoader(Context context) {
        context.addModels(CAT_EARS, HYDROPONIC_SIM_PROCESSOR);
    }
}

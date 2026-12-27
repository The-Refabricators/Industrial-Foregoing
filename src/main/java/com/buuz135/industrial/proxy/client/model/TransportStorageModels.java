package com.buuz135.industrial.proxy.client.model;

import com.acula.neoport.neoforge.client.event.ModelEvent;
import com.acula.neoport.neoforge.client.model.SimpleModelState;
import com.buuz135.industrial.block.transportstorage.ConveyorBlock;
import com.buuz135.industrial.api.conveyor.ConveyorUpgradeFactory;
import com.buuz135.industrial.api.transporter.TransporterTypeFactory;
import com.buuz135.industrial.module.ModuleTransportStorage;
import com.buuz135.industrial.utils.Reference;
import com.hrznstudio.titanium.event.handler.EventManager;
import com.mojang.math.Transformation;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;

/** Client-only model loading hooks for conveyors and transporters. */
public final class TransportStorageModels {

    public static HashMap<ResourceLocation, BakedModel> CONVEYOR_UPGRADES_CACHE = new HashMap<>();
    public static HashMap<ResourceLocation, BakedModel> TRANSPORTER_CACHE = new HashMap<>();

    private TransportStorageModels() {}

    public static void init() {
        EventManager.mod(ModelEvent.BakingCompleted.class).process(TransportStorageModels::bakingCompleted).subscribe();
        EventManager.mod(ModelEvent.ModifyBakingResult.class).process(TransportStorageModels::modifyBakingResult).subscribe();
    }

    private static void bakingCompleted(ModelEvent.BakingCompleted event) {
        var models = event.getModels();
        var modelBakery = event.getModelBakery();
        for (TransporterTypeFactory transporterTypeFactory : TransporterTypeFactory.FACTORIES) {
            for (Direction upgradeFacing : transporterTypeFactory.getValidFacings()) {
                for (TransporterTypeFactory.TransporterAction actions : TransporterTypeFactory.TransporterAction.values()) {
                    try {
                        ResourceLocation resourceLocation = transporterTypeFactory.getModel(upgradeFacing, actions);
                        var modelResourceLocation = new ModelResourceLocation(resourceLocation, "standalone");
                        UnbakedModel unbakedModel = event.getModelBakery().getModel(resourceLocation);
                        ModelBaker baker = modelBakery.new ModelBakerImpl((modelLoc, material) -> material.sprite(), modelResourceLocation);
                        BakedModel bakedModel = unbakedModel.bake(baker, Material::sprite, new SimpleModelState(Transformation.identity()));
                        TRANSPORTER_CACHE.put(resourceLocation, bakedModel);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        for (ConveyorUpgradeFactory conveyorUpgradeFactory : ConveyorUpgradeFactory.FACTORIES) {
            for (Direction upgradeFacing : conveyorUpgradeFactory.getValidFacings()) {
                for (Direction conveyorFacing : ConveyorBlock.FACING.getPossibleValues()) {
                    try {
                        ResourceLocation resourceLocation = conveyorUpgradeFactory.getModel(upgradeFacing, conveyorFacing);
                        var modelResourceLocation = new ModelResourceLocation(resourceLocation, "standalone");
                        UnbakedModel unbakedModel = event.getModelBakery().getModel(resourceLocation);
                        ModelBaker baker = modelBakery.new ModelBakerImpl((modelLoc, material) -> material.sprite(), modelResourceLocation);
                        CONVEYOR_UPGRADES_CACHE.put(resourceLocation, unbakedModel.bake(baker, Material::sprite, new SimpleModelState(Transformation.identity())));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        for (ModelResourceLocation resourceLocation : event.getModels().keySet()) {
            if (resourceLocation.id().getNamespace().equals(Reference.MOD_ID)) {
                if (resourceLocation.id().getPath().contains("transporter") && !resourceLocation.id().getPath().contains("transporters/") && !resourceLocation.id().getPath().contains("type")) {
                    event.getModels().put(resourceLocation, new TransporterBlockModel(event.getModels().get(resourceLocation)));
                }
                if (resourceLocation.id().getPath().contains("conveyor") && !resourceLocation.id().getPath().contains("upgrade")) {
                    event.getModels().put(resourceLocation, new ConveyorBlockModel(event.getModels().get(resourceLocation)));
                }
            }
        }
    }
}

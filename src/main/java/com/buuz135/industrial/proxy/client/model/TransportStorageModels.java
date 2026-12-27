package com.buuz135.industrial.proxy.client.model;

import com.buuz135.industrial.api.conveyor.ConveyorUpgradeFactory;
import com.buuz135.industrial.api.transporter.TransporterType;
import com.buuz135.industrial.api.transporter.TransporterTypeFactory;
import com.buuz135.industrial.api.conveyor.ConveyorUpgrade;
import com.buuz135.industrial.block.transportstorage.tile.ConveyorTile;
import com.buuz135.industrial.block.transportstorage.tile.TransporterTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;
import com.buuz135.industrial.block.transportstorage.ConveyorBlock;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/** Client-only model loading hooks for conveyors and transporters. */
public final class TransportStorageModels {

    public static HashMap<ResourceLocation, BakedModel> CONVEYOR_UPGRADES_CACHE = new HashMap<>();
    public static HashMap<ResourceLocation, BakedModel> TRANSPORTER_CACHE = new HashMap<>();
    private static final Set<ResourceLocation> TRANSPORTER_MODELS = new HashSet<>();
    private static final Set<ResourceLocation> CONVEYOR_MODELS = new HashSet<>();

    private TransportStorageModels() {}

    public static void renderConveyorUpgrades(ConveyorTile tile, PoseStack stack, MultiBufferSource buffer, int light, int overlay) {
        BlockState state = tile.getBlockState();
        for (ConveyorUpgrade upgrade : tile.getUpgradeMap().values()) {
            if (upgrade == null) continue;
            BakedModel model = CONVEYOR_UPGRADES_CACHE.get(upgrade.getFactory().getModel(upgrade.getSide(), tile.getFacing()));
            if (model != null) renderModel(model, tile.getBlockState(), stack, buffer, light, overlay);
        }
    }

    public static void renderTransporterUpgrades(TransporterTile tile, PoseStack stack, MultiBufferSource buffer, int light, int overlay) {
        for (TransporterType type : tile.getTransporterTypeMap().values()) {
            if (type == null) continue;
            BakedModel model = TRANSPORTER_CACHE.get(type.getFactory().getModel(type.getSide(), type.getAction()));
            if (model != null) renderModel(model, tile.getBlockState(), stack, buffer, light, overlay);
        }
    }

    private static void renderModel(BakedModel model, BlockState state, PoseStack stack, MultiBufferSource buffer, int light, int overlay) {
        VertexConsumer consumer = buffer.getBuffer(RenderType.cutout());
        RandomSource random = RandomSource.create(42);
        for (Direction side : Direction.values()) {
            renderQuads(model.getQuads(state, side, random), consumer, stack, light, overlay);
        }
        renderQuads(model.getQuads(state, null, random), consumer, stack, light, overlay);
    }

    private static void renderQuads(List<BakedQuad> quads, VertexConsumer consumer, PoseStack stack, int light, int overlay) {
        for (BakedQuad quad : quads) {
            consumer.putBulkData(stack.last(), quad, 1f, 1f, 1f, 1f, light, overlay);
        }
    }

    public static void init() {
        ModelLoadingPlugin.register(context -> {
            Set<ResourceLocation> all = new HashSet<>();
            for (TransporterTypeFactory factory : TransporterTypeFactory.FACTORIES) {
                for (Direction facing : factory.getValidFacings()) {
                    for (TransporterTypeFactory.TransporterAction action : TransporterTypeFactory.TransporterAction.values()) {
                        ResourceLocation id = factory.getModel(facing, action);
                        TRANSPORTER_MODELS.add(id);
                        all.add(id);
                    }
                }
            }
            for (ConveyorUpgradeFactory factory : ConveyorUpgradeFactory.FACTORIES) {
                for (Direction upgradeFacing : factory.getValidFacings()) {
                    for (Direction conveyorFacing : ConveyorBlock.FACING.getPossibleValues()) {
                        ResourceLocation id = factory.getModel(upgradeFacing, conveyorFacing);
                        CONVEYOR_MODELS.add(id);
                        all.add(id);
                    }
                }
            }
            context.addModels(all);
            context.modifyModelAfterBake().register((model, afterBakeContext) -> {
                ResourceLocation id = afterBakeContext.resourceId();
                ModelResourceLocation topLevel = afterBakeContext.topLevelId();
                if (topLevel != null && "standalone".equals(topLevel.variant())) {
                    if (TRANSPORTER_MODELS.contains(id)) {
                        TRANSPORTER_CACHE.put(id, model);
                    }
                    if (CONVEYOR_MODELS.contains(id)) {
                        CONVEYOR_UPGRADES_CACHE.put(id, model);
                    }
                }
                return model;
            });
        });
    }
}

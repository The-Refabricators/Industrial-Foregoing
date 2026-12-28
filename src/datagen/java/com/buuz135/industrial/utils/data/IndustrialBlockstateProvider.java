package com.buuz135.industrial.utils.data;

import com.buuz135.industrial.block.IndustrialBlock;
import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.module.ModuleTool;
import com.buuz135.industrial.module.ModuleTransportStorage;
import com.buuz135.industrial.utils.Reference;
import com.hrznstudio.titanium.block.RotatableBlock;
import dev.xhyrom.neoport.neoforge.common.util.Lazy;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

import java.util.List;

public class IndustrialBlockstateProvider extends FabricModelProvider {

    private final Lazy<List<Block>> blocks;

    public IndustrialBlockstateProvider(FabricDataOutput output, Lazy<List<Block>> blocks) {
        super(output);
        this.blocks = blocks;
    }

    public static ResourceLocation getModel(Block block) {
        return ResourceLocation.fromNamespaceAndPath(BuiltInRegistries.BLOCK.getKey(block).getNamespace(), "block/" + BuiltInRegistries.BLOCK.getKey(block).getPath());
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generator) {
        blocks.get().stream().filter(blockBase -> blockBase instanceof IndustrialBlock)
                .map(blockBase -> (IndustrialBlock<?>) blockBase)
                .forEach(industrialBlock -> generateForBlock(industrialBlock, generator));
        generateSimpleBlock(generator, ModuleTransportStorage.TRANSPORTER.getBlock());
        generateSimpleBlock(generator, ModuleCore.PITY.get());
        generateSimpleBlock(generator, ModuleCore.SIMPLE.get());
        generateSimpleBlock(generator, ModuleCore.ADVANCED.get());
        generateSimpleBlock(generator, ModuleCore.SUPREME.get());
        generateForBlock((RotatableBlock<?>) ModuleTool.INFINITY_BACKPACK_BLOCK.getBlock(), generator);

        // Existing item models in src/main/resources are hand-tuned (for example custom display transforms);
        // only let vanilla generate simple block-item models for blocks that do not have one yet.
        for (Block block : blocks.get()) {
            if (block.asItem() != Items.AIR && modelExists(block)) {
                generator.skipAutoItemBlock(block);
            }
        }
    }

    private static boolean modelExists(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        String relative = "assets/" + Reference.MOD_ID + "/models/item/" + id.getPath() + ".json";
        if (IndustrialBlockstateProvider.class.getResource("/" + relative) != null) return true;
        return net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(Reference.MOD_ID)
                .map(container -> container.getRootPaths().stream().anyMatch(root -> java.nio.file.Files.exists(root.resolve(relative))))
                .orElse(false);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
    }

    private void generateSimpleBlock(BlockModelGenerators generator, Block block) {
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block,
                Variant.variant().with(VariantProperties.MODEL, getModel(block))));
    }

    private void generateForBlock(RotatableBlock<?> block, BlockModelGenerators generator) {
        DirectionProperty[] properties = block.getRotationType().getProperties();
        if (properties.length == 0) {
            generateSimpleBlock(generator, block);
            return;
        }
        DirectionProperty property = properties[0];
        MultiVariantGenerator state = MultiVariantGenerator.multiVariant(block);
        PropertyDispatch.C1<Direction> dispatch = PropertyDispatch.property(property);
        for (Direction allowedValue : property.getPossibleValues()) {
            Variant variant = Variant.variant().with(VariantProperties.MODEL, getModel(block));
            int xRotation = allowedValue.get2DDataValue() == -1 ? allowedValue.getOpposite().getAxisDirection().getStep() * 90 : 0;
            int yRotation = (int) allowedValue.getOpposite().toYRot();
            if (xRotation != 0) variant = variant.with(VariantProperties.X_ROT, rotation(xRotation));
            if (yRotation != 0) variant = variant.with(VariantProperties.Y_ROT, rotation(yRotation));
            dispatch = dispatch.select(allowedValue, variant);
        }
        generator.blockStateOutput.accept(state.with(dispatch));
    }

    private static VariantProperties.Rotation rotation(int degrees) {
        return switch (Math.floorMod(degrees, 360)) {
            case 0 -> VariantProperties.Rotation.R0;
            case 90 -> VariantProperties.Rotation.R90;
            case 180 -> VariantProperties.Rotation.R180;
            case 270 -> VariantProperties.Rotation.R270;
            default -> throw new IllegalArgumentException("Unsupported blockstate rotation: " + degrees);
        };
    }
}

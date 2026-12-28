package com.buuz135.industrial.datagen;

import com.buuz135.industrial.recipe.provider.IndustrialRecipeProvider;
import com.buuz135.industrial.recipe.provider.IndustrialTagsProvider;
import com.buuz135.industrial.utils.Reference;
import com.buuz135.industrial.utils.data.IndustrialBlockstateProvider;
import com.hrznstudio.titanium.datagenerator.loot.TitaniumLootTableProvider;
import dev.xhyrom.neoport.neoforge.common.util.Lazy;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Fabric data generation entrypoint (run with {@code ./gradlew runDatagen}).
 * Writes recipes, tags, loot tables, blockstates and block item models into {@code src/generated/resources}.
 */
public class IndustrialDataGenerator implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();
        Lazy<List<Block>> blocksToProcess = Lazy.of(() ->
                BuiltInRegistries.BLOCK
                        .stream()
                        .filter(block -> !block.getClass().equals(LiquidBlock.class))
                        .filter(block -> Optional.ofNullable(BuiltInRegistries.BLOCK.getKey(block))
                                .map(ResourceLocation::getNamespace)
                                .filter(Reference.MOD_ID::equalsIgnoreCase)
                                .isPresent())
                        .collect(Collectors.toList())
        );

        IndustrialTagsProvider.Blocks blockTags = pack.addProvider((output, registries) -> new IndustrialTagsProvider.Blocks(output, registries));
        pack.addProvider((output, registries) -> new IndustrialTagsProvider.Items(output, registries, blockTags));
        pack.addProvider((output, registries) -> new IndustrialRecipeProvider(output, registries, blocksToProcess));
        pack.addProvider((output, registries) -> new TitaniumLootTableProvider(output, blocksToProcess::get, registries));
        pack.addProvider((net.fabricmc.fabric.api.datagen.v1.FabricDataOutput output) -> new IndustrialBlockstateProvider(output, blocksToProcess));
    }
}

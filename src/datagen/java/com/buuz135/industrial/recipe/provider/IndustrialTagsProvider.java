package com.buuz135.industrial.recipe.provider;

import com.buuz135.industrial.module.ModuleAgricultureHusbandry;
import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.utils.IndustrialTags;
import com.buuz135.industrial.utils.Reference;
import com.hrznstudio.titanium.util.TagUtil;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import dev.xhyrom.neoport.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

public class IndustrialTagsProvider {

    public static class Blocks extends FabricTagProvider.BlockTagProvider {

        public Blocks(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider);
        }

        @Override
        protected void addTags(HolderLookup.Provider provider) {
            getOrCreateTagBuilder(IndustrialTags.Blocks.MACHINE_FRAME_PITY).add(ModuleCore.PITY.get());
            getOrCreateTagBuilder(IndustrialTags.Blocks.MACHINE_FRAME_SIMPLE).add(ModuleCore.SIMPLE.get());
            getOrCreateTagBuilder(IndustrialTags.Blocks.MACHINE_FRAME_ADVANCED).add(ModuleCore.ADVANCED.get());
            getOrCreateTagBuilder(IndustrialTags.Blocks.MACHINE_FRAME_SUPREME).add(ModuleCore.SUPREME.get());
            getOrCreateTagBuilder(BlockTags.DIRT).add(ModuleAgricultureHusbandry.HYDROPONIC_BED.getBlock());
            getOrCreateTagBuilder(BlockTags.LUSH_GROUND_REPLACEABLE).remove(ModuleAgricultureHusbandry.HYDROPONIC_BED.getBlock());
            getOrCreateTagBuilder(BlockTags.AZALEA_ROOT_REPLACEABLE).remove(ModuleAgricultureHusbandry.HYDROPONIC_BED.getBlock());
            getOrCreateTagBuilder(BlockTags.OVERWORLD_CARVER_REPLACEABLES).remove(ModuleAgricultureHusbandry.HYDROPONIC_BED.getBlock());
            getOrCreateTagBuilder(BlockTags.SCULK_REPLACEABLE).remove(ModuleAgricultureHusbandry.HYDROPONIC_BED.getBlock());
            getOrCreateTagBuilder(BlockTags.MOSS_REPLACEABLE).remove(ModuleAgricultureHusbandry.HYDROPONIC_BED.getBlock());

            var tTagAppender = this.getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_PICKAXE);
            getOrCreateTagBuilder(TagUtil.getBlockTag(ResourceLocation.parse("c:storage_blocks"))).add(ModuleCore.PINK_SLIME_BLOCK.get());
            getOrCreateTagBuilder(TagUtil.getBlockTag(ResourceLocation.parse("c:storage_blocks/pink_slime"))).add(ModuleCore.PINK_SLIME_BLOCK.get());
            BuiltInRegistries.BLOCK.stream().filter(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(Reference.MOD_ID)).forEach(block -> tTagAppender.add(BuiltInRegistries.BLOCK.getResourceKey(block).get()));
        }
    }

    public static class Items extends FabricTagProvider.ItemTagProvider {

        public Items(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries, FabricTagProvider.BlockTagProvider blockTags) {
            super(output, registries, blockTags);
        }

        @Override
        protected void addTags(HolderLookup.Provider provider) {
            this.copy(IndustrialTags.Blocks.MACHINE_FRAME_PITY, IndustrialTags.Items.MACHINE_FRAME_PITY);
            this.copy(IndustrialTags.Blocks.MACHINE_FRAME_SIMPLE, IndustrialTags.Items.MACHINE_FRAME_SIMPLE);
            this.copy(IndustrialTags.Blocks.MACHINE_FRAME_ADVANCED, IndustrialTags.Items.MACHINE_FRAME_ADVANCED);
            this.copy(IndustrialTags.Blocks.MACHINE_FRAME_SUPREME, IndustrialTags.Items.MACHINE_FRAME_SUPREME);

            getOrCreateTagBuilder(IndustrialTags.Items.PLASTIC).add(ModuleCore.PLASTIC.get());
            getOrCreateTagBuilder(IndustrialTags.Items.SLUDGE_OUTPUT).add(net.minecraft.world.item.Items.DIRT, net.minecraft.world.item.Items.CLAY, net.minecraft.world.item.Items.GRAVEL, net.minecraft.world.item.Items.SAND, net.minecraft.world.item.Items.RED_SAND, net.minecraft.world.item.Items.SOUL_SAND);
            getOrCreateTagBuilder(Tags.Items.SLIMEBALLS).add(ModuleCore.PINK_SLIME_ITEM.get());
            getOrCreateTagBuilder(IndustrialTags.Items.GEAR_DIAMOND).add(ModuleCore.DIAMOND_GEAR.get());
            getOrCreateTagBuilder(IndustrialTags.Items.GEAR_GOLD).add(ModuleCore.GOLD_GEAR.get());
            getOrCreateTagBuilder(IndustrialTags.Items.GEAR_IRON).add(ModuleCore.IRON_GEAR.get());
            getOrCreateTagBuilder(IndustrialTags.Items.GEARS).add(ModuleCore.DIAMOND_GEAR.get(), ModuleCore.GOLD_GEAR.get(), ModuleCore.IRON_GEAR.get());

            getOrCreateTagBuilder(TagUtil.getItemTag(ResourceLocation.parse("c:ingots"))).add(ModuleCore.PINK_SLIME_INGOT.get());
            getOrCreateTagBuilder(TagUtil.getItemTag(ResourceLocation.parse("c:ingots/pink_slime"))).add(ModuleCore.PINK_SLIME_INGOT.get());
        }
    }

}

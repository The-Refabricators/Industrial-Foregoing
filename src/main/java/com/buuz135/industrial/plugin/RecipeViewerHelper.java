package com.buuz135.industrial.plugin;

import com.buuz135.industrial.block.generator.tile.BioReactorTile;
import com.buuz135.industrial.block.resourceproduction.tile.MaterialStoneWorkFactoryTile;
import com.buuz135.industrial.config.machine.generator.PitifulGeneratorConfig;
import com.buuz135.industrial.module.ModuleAgricultureHusbandry;
import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.module.ModuleResourceProduction;
import com.buuz135.industrial.plugin.jei.StoneWorkWrapper;
import com.buuz135.industrial.plugin.jei.category.BioReactorRecipeCategory;
import com.buuz135.industrial.plugin.jei.generator.PitifulGeneratorFuel;
import com.buuz135.industrial.plugin.jei.machineproduce.MachineProduceWrapper;
import com.buuz135.industrial.recipe.StoneWorkGenerateRecipe;
import com.hrznstudio.titanium.util.RecipeUtil;
import dev.xhyrom.graft.fluid.FluidStack;
import dev.xhyrom.graft.registry.NeoForgeMod;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RecipeViewerHelper {

    public static List<BioReactorRecipeCategory.ReactorRecipeWrapper> generateBioreactorRecipes() {
        List<BioReactorRecipeCategory.ReactorRecipeWrapper> recipes = new ArrayList<>();
        for (TagKey<Item> itemTag : BioReactorTile.VALID) {
            recipes.add(new BioReactorRecipeCategory.ReactorRecipeWrapper(itemTag, new FluidStack(ModuleCore.BIOFUEL.getSourceFluid().get(), 80)));
        }
        return recipes;
    }

    public static List<MachineProduceWrapper> machineProduceRecipes() {
        return List.of(
                new MachineProduceWrapper(ModuleAgricultureHusbandry.MOB_CRUSHER.getBlock(), new FluidStack(ModuleCore.ESSENCE.getSourceFluid().get(), 1000)),
                new MachineProduceWrapper(ModuleAgricultureHusbandry.SLAUGHTER_FACTORY.getBlock(), new FluidStack(ModuleCore.MEAT.getSourceFluid().get(), 1000)),
                new MachineProduceWrapper(ModuleAgricultureHusbandry.SLAUGHTER_FACTORY.getBlock(), new FluidStack(ModuleCore.PINK_SLIME.getSourceFluid().get(), 1000)),
                new MachineProduceWrapper(ModuleAgricultureHusbandry.ANIMAL_RANCHER.getBlock(), new FluidStack(NeoForgeMod.MILK.get(), 1000)),
                new MachineProduceWrapper(ModuleAgricultureHusbandry.SEWER.getBlock(), new FluidStack(ModuleCore.SEWAGE.getSourceFluid().get(), 1000)),
                new MachineProduceWrapper(ModuleAgricultureHusbandry.PLANT_GATHERER.getBlock(), new FluidStack(ModuleCore.SLUDGE.getSourceFluid().get(), 1000)),
                new MachineProduceWrapper(ModuleResourceProduction.WATER_CONDENSATOR.getBlock(), new FluidStack(Fluids.WATER, 1000))
        );
    }

    public static List<PitifulGeneratorFuel> pitifulGeneratorFuels() {
        List<PitifulGeneratorFuel> fuels = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            Integer burnTicks = FuelRegistry.INSTANCE.get(item);
            if (burnTicks == null || burnTicks <= 0) continue;
            fuels.add(new PitifulGeneratorFuel(new ItemStack(item), burnTicks, (long) burnTicks * PitifulGeneratorConfig.powerPerTick));
        }
        fuels.sort(Comparator.comparingLong(PitifulGeneratorFuel::totalEnergy).reversed()
                .thenComparing(fuel -> BuiltInRegistries.ITEM.getKey(fuel.fuel().getItem()).toString()));
        return fuels;
    }

    public static FluidStack biofuelGeneratorFuel() {
        return new FluidStack(ModuleCore.BIOFUEL.getSourceFluid().get(), 1000);
    }

    public static long biofuelGeneratorBurnTicks() {
        return 1000L * 4L;
    }

    public static long biofuelGeneratorTotalEnergy() {
        return biofuelGeneratorBurnTicks() * com.buuz135.industrial.config.machine.generator.BiofuelGeneratorConfig.powerPerTick;
    }

    /** Plain bucket item for a fluid, used to link bucket lookups to fluid recipes in JEI. */
    public static ItemStack bucketFor(FluidStack stack) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        Item bucket = stack.getFluid().getBucket();
        return bucket == null || bucket == Items.AIR ? ItemStack.EMPTY : new ItemStack(bucket);
    }

    public static ItemStack getStoneWorkOutputFrom(ItemStack stack, MaterialStoneWorkFactoryTile.StoneWorkAction mode) {
        return mode.getWork().apply(Minecraft.getInstance().level, stack.copyWithCount(9));
    }

    public static ItemStack getStoneWorkOutputFrom(ItemStack stack, List<MaterialStoneWorkFactoryTile.StoneWorkAction> modes) {
        for (MaterialStoneWorkFactoryTile.StoneWorkAction mode : modes) {
            stack = getStoneWorkOutputFrom(stack.copy(), mode);
            if (stack.isEmpty()) return ItemStack.EMPTY;
        }
        return stack;
    }

    public static List<StoneWorkWrapper> findAllStoneWorkOutputs(ItemStack parent, List<MaterialStoneWorkFactoryTile.StoneWorkAction> usedModes) {
        List<StoneWorkWrapper> wrappers = new ArrayList<>();
        if (usedModes.size() >= 4) return wrappers;
        for (MaterialStoneWorkFactoryTile.StoneWorkAction mode : MaterialStoneWorkFactoryTile.ACTION_RECIPES) {
            if (mode.getAction().equals("none")) continue;
            List<MaterialStoneWorkFactoryTile.StoneWorkAction> usedModesInternal = new ArrayList<>(usedModes);
            usedModesInternal.add(mode);
            ItemStack output = getStoneWorkOutputFrom(parent, new ArrayList<>(usedModesInternal));
            if (!output.isEmpty()) {
                wrappers.add(new StoneWorkWrapper(parent, new ArrayList<>(usedModesInternal), output.copy()));
                wrappers.addAll(findAllStoneWorkOutputs(parent, new ArrayList<>(usedModesInternal)));
            }
        }
        return wrappers;
    }

    public static List<StoneWorkWrapper> getStoneWork() {
        List<StoneWorkWrapper> perfectStoneWorkWrappers = new ArrayList<>();
        for (StoneWorkGenerateRecipe generatorRecipe : RecipeUtil.getRecipes(Minecraft.getInstance().level, (RecipeType<StoneWorkGenerateRecipe>) ModuleCore.STONEWORK_GENERATE_TYPE.get())) {
            List<StoneWorkWrapper> wrappers = findAllStoneWorkOutputs(generatorRecipe.output, new ArrayList<>());
            for (StoneWorkWrapper workWrapper : new ArrayList<>(wrappers)) {
                if (perfectStoneWorkWrappers.stream().noneMatch(stoneWorkWrapper -> ItemStack.isSameItem(workWrapper.output(), stoneWorkWrapper.output()))) {
                    boolean isSomoneShorter = false;
                    for (StoneWorkWrapper workWrapperCompare : new ArrayList<>(wrappers)) {
                        if (ItemStack.isSameItem(workWrapper.output(), workWrapperCompare.output())) {
                            List<MaterialStoneWorkFactoryTile.StoneWorkAction> workWrapperCompareModes = new ArrayList<>(workWrapperCompare.modes());
                            workWrapperCompareModes.removeIf(mode -> mode.getAction().equalsIgnoreCase("none"));
                            List<MaterialStoneWorkFactoryTile.StoneWorkAction> workWrapperModes = new ArrayList<>(workWrapper.modes());
                            workWrapperModes.removeIf(mode -> mode.getAction().equalsIgnoreCase("none"));
                            if (workWrapperModes.size() > workWrapperCompareModes.size()) {
                                isSomoneShorter = true;
                                break;
                            }
                        }
                    }
                    if (!isSomoneShorter) perfectStoneWorkWrappers.add(workWrapper);
                }
            }
        }
        return perfectStoneWorkWrappers;
    }
}

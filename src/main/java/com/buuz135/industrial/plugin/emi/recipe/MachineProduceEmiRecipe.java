package com.buuz135.industrial.plugin.emi.recipe;

import com.buuz135.industrial.plugin.emi.EmiFluids;
import com.buuz135.industrial.plugin.emi.IFEmiPlugin;
import com.buuz135.industrial.plugin.emi.widget.SmallTankEmiWidget;
import com.buuz135.industrial.plugin.jei.machineproduce.MachineProduceWrapper;
import com.buuz135.industrial.utils.Reference;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Arrays;
import java.util.List;

public class MachineProduceEmiRecipe extends CustomEmiRecipe {

    private final MachineProduceWrapper recipe;

    public MachineProduceEmiRecipe(MachineProduceWrapper recipe) {
        super(recipeId(recipe), IFEmiPlugin.MACHINE_PRODUCE_EMI_CATEGORY,
                fromInput(EmiIngredient.of(Ingredient.of(recipe.getBlock()))),
                outputs(recipe));
        this.recipe = recipe;
    }

    private static ResourceLocation recipeId(MachineProduceWrapper recipe) {
        String block = BuiltInRegistries.BLOCK.getKey(recipe.getBlock()).getPath();
        if (recipe.getOutputItem() == null) {
            return ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "/machine_produce/" + block + "_" + BuiltInRegistries.FLUID.getKey(recipe.getOutputFluid().getFluid()).getPath());
        }
        return ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "/machine_produce/" + block + "_" + BuiltInRegistries.ITEM.getKey(recipe.getOutputItem().getItems()[0].getItem()).getPath());
    }

    private static List<EmiStack> outputs(MachineProduceWrapper recipe) {
        if (recipe.getOutputItem() == null) {
            return appendOutputBuckets(List.of(EmiFluids.of(recipe.getOutputFluid())), recipe.getOutputFluid());
        }
        return Arrays.stream(recipe.getOutputItem().getItems()).map(EmiStack::of).toList();
    }

    @Override
    public int getDisplayWidth() {
        return 80;
    }

    @Override
    public int getDisplayHeight() {
        return 26;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(this.getInputs().get(0), 1, 4);
        if (recipe.getOutputItem() == null) {
            widgets.add(new SmallTankEmiWidget(this.getOutputs().get(0), Math.max(1, recipe.getOutputFluid().getAmount()), 56, 4));
        } else {
            widgets.addSlot(this.getOutputs().get(0), 57, 5).recipeContext(this);
        }
        widgets.addFillingArrow(29, 8, 1000);
    }
}

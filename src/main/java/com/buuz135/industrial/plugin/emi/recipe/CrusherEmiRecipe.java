package com.buuz135.industrial.plugin.emi.recipe;

import com.buuz135.industrial.plugin.emi.IFEmiPlugin;
import com.buuz135.industrial.recipe.CrusherRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Arrays;
import java.util.List;

public class CrusherEmiRecipe extends CustomEmiRecipe {

    private final RecipeHolder<CrusherRecipe> recipe;

    public CrusherEmiRecipe(RecipeHolder<CrusherRecipe> recipe) {
        super(recipe.id(), IFEmiPlugin.CRUSHER_EMI_CATEGORY,
                fromInput(EmiIngredient.of(recipe.value().input)),
                Arrays.stream(recipe.value().output.getItems()).map(EmiStack::of).toList());
        this.recipe = recipe;
    }

    @Override
    public int getDisplayWidth() {
        return 100;
    }

    @Override
    public int getDisplayHeight() {
        return 36;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(this.getInputs().getFirst(), 5, 9);
        if (!this.getOutputs().isEmpty()) {
            widgets.addSlot(this.getOutputs().getFirst(), 73, 9).recipeContext(this);
        }
        widgets.addFillingArrow(34, 13, 1000);
    }

    public RecipeHolder<CrusherRecipe> getRecipe() {
        return recipe;
    }
}

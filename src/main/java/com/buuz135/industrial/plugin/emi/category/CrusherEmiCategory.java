package com.buuz135.industrial.plugin.emi.category;

import com.buuz135.industrial.module.ModuleResourceProduction;
import com.buuz135.industrial.utils.Reference;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.ResourceLocation;

public class CrusherEmiCategory extends EmiRecipeCategory {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "crusher");

    public CrusherEmiCategory() {
        super(ID, EmiStack.of(ModuleResourceProduction.MATERIAL_STONEWORK_FACTORY.getBlock()));
    }
}

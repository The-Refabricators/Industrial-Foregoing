package com.buuz135.industrial.plugin.jei.generator;

import com.buuz135.industrial.plugin.jei.JEIHelper;
import com.buuz135.industrial.config.machine.generator.BiofuelGeneratorConfig;
import com.buuz135.industrial.module.ModuleGenerator;
import com.buuz135.industrial.plugin.RecipeViewerHelper;
import com.buuz135.industrial.plugin.jei.JeiFluids;
import com.buuz135.industrial.utils.Reference;
import com.hrznstudio.titanium.api.client.AssetTypes;
import com.hrznstudio.titanium.client.screen.asset.DefaultAssetProvider;
import com.hrznstudio.titanium.util.AssetUtil;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.fabric.constants.FabricTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.text.DecimalFormat;

public class BiofuelGeneratorCategory implements IRecipeCategory<BiofuelGeneratorCategory.Recipe> {

    public record Recipe() {
    }

    public static final RecipeType<Recipe> RECIPE_TYPE = RecipeType.create(Reference.MOD_ID, "biofuel_generator", Recipe.class);

    private final IGuiHelper helper;
    private final IDrawable bigTank;

    public BiofuelGeneratorCategory(IGuiHelper helper) {
        this.helper = helper;
        this.bigTank = helper.createDrawable(DefaultAssetProvider.DEFAULT_LOCATION, 177 + 3, 1 + 3, 12, 50);
    }

    @Override
    public RecipeType<Recipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable(ModuleGenerator.BIOFUEL_GENERATOR.getBlock().getDescriptionId());
    }

    @Override
    public IDrawable getBackground() {
        return helper.createBlankDrawable(170, 68);
    }

    @Override
    public IDrawable getIcon() {
        return helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModuleGenerator.BIOFUEL_GENERATOR.getBlock()));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1 + 3, 1 + 3)
                .setFluidRenderer(JeiFluids.droplets(1000), false, 12, 50)
                .setOverlay(bigTank, 0, 0)
                .addIngredients(FabricTypes.FLUID_STACK, JeiFluids.of(RecipeViewerHelper.biofuelGeneratorFuel()));
        JEIHelper.addFluidBucket(builder, RecipeIngredientRole.INPUT, RecipeViewerHelper.biofuelGeneratorFuel());
    }

    @Override
    public void draw(Recipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        AssetUtil.drawAsset(guiGraphics, Minecraft.getInstance().screen, DefaultAssetProvider.DEFAULT_PROVIDER.getAsset(AssetTypes.TANK_NORMAL), 1, 1);
        int x = 24;
        guiGraphics.drawString(Minecraft.getInstance().font, ChatFormatting.DARK_GRAY + Component.translatable("text.industrialforegoing.jei.recipe.time").getString() + ChatFormatting.DARK_AQUA + new DecimalFormat().format(RecipeViewerHelper.biofuelGeneratorBurnTicks() / 20D) + ChatFormatting.DARK_GRAY + Component.translatable("tooltip.industrialforegoing.sec_short").getString(), x, 4, 0xFFFFFFFF, false);
        guiGraphics.drawString(Minecraft.getInstance().font, ChatFormatting.DARK_GRAY + Component.translatable("text.industrialforegoing.jei.recipe.production").getString() + ChatFormatting.DARK_AQUA + BiofuelGeneratorConfig.powerPerTick + ChatFormatting.DARK_GRAY + Component.translatable("tooltip.industrialforegoing.fe_t").getString(), x, 4 + Minecraft.getInstance().font.lineHeight, 0xFFFFFFFF, false);
        guiGraphics.drawString(Minecraft.getInstance().font, ChatFormatting.DARK_GRAY + Component.translatable("text.industrialforegoing.jei.recipe.total").getString() + ChatFormatting.DARK_AQUA + new DecimalFormat().format(RecipeViewerHelper.biofuelGeneratorTotalEnergy()) + ChatFormatting.DARK_GRAY + Component.translatable("text.industrialforegoing.display._fe").getString(), x, 4 + Minecraft.getInstance().font.lineHeight * 2, 0xFFFFFFFF, false);
    }
}

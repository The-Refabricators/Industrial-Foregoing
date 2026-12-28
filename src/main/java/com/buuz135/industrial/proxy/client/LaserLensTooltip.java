package com.buuz135.industrial.proxy.client;

import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.recipe.LaserDrillFluidRecipe;
import com.buuz135.industrial.recipe.LaserDrillOreRecipe;
import com.hrznstudio.titanium.util.RecipeUtil;
import dev.xhyrom.graft.fluid.FluidStack;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Lists what a laser lens boosts or unlocks, read from the synced recipes so datapack changes show up. */
public final class LaserLensTooltip {

    private static final int MAX_NAMES = 3;

    private LaserLensTooltip() {
    }

    @SuppressWarnings("unchecked")
    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, tooltip) -> {
            var level = Minecraft.getInstance().level;
            if (level == null || stack.isEmpty()) return;
            // Directly under the name, so the mod name and advanced details stay last.
            tooltip.addAll(Math.min(1, tooltip.size()), lines(stack,
                    RecipeUtil.getRecipes(level, (RecipeType<LaserDrillOreRecipe>) ModuleCore.LASER_DRILL_TYPE.get()),
                    RecipeUtil.getRecipes(level, (RecipeType<LaserDrillFluidRecipe>) ModuleCore.LASER_DRILL_FLUID_TYPE.get())));
        });
    }

    public static List<Component> lines(ItemStack lens, List<LaserDrillOreRecipe> ores, List<LaserDrillFluidRecipe> fluids) {
        List<Component> lines = new ArrayList<>();
        addLine(lines, "tooltip.industrialforegoing.laser_lens.boosts", ores.stream()
                .filter(recipe -> recipe.catalyst.test(lens))
                .map(LaserDrillOreRecipe::getOutputStack)
                .filter(output -> !output.isEmpty())
                .map(ItemStack::getHoverName));
        // The Fluid Laser Base always produces the first matching fluid.
        addLine(lines, "tooltip.industrialforegoing.laser_lens.required", fluids.stream()
                .filter(recipe -> recipe.catalyst.test(lens))
                .flatMap(recipe -> Stream.of(recipe.output.getFluids()).limit(1))
                .filter(output -> !output.isEmpty())
                .map(FluidStack::getHoverName));
        return lines;
    }

    private static void addLine(List<Component> lines, String key, Stream<Component> outputs) {
        List<String> names = outputs.map(Component::getString).distinct().sorted().toList();
        if (names.isEmpty()) return;
        Component shown = Component.literal(String.join(", ", names.subList(0, Math.min(MAX_NAMES, names.size()))));
        if (names.size() > MAX_NAMES) {
            shown = Component.translatable("tooltip.industrialforegoing.laser_lens.more", shown, names.size() - MAX_NAMES);
        }
        lines.add(Component.translatable(key, shown.copy().withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.GOLD));
    }
}

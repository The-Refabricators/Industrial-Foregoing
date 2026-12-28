package com.buuz135.industrial.proxy.client;

import com.buuz135.industrial.plugin.emi.IFEmiPlugin;
import com.buuz135.industrial.plugin.jei.JEICustomPlugin;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nullable;

/** Finds a machine's recipes in the installed recipe viewer. The plugin classes only load when their viewer is present. */
public final class MachineRecipes {

    private static final boolean EMI = FabricLoader.getInstance().isModLoaded("emi");
    private static final boolean JEI = FabricLoader.getInstance().isModLoaded("jei");

    private MachineRecipes() {
    }

    /**
     * @return an action that opens the machine's recipes, or null without a viewer or matching recipes
     */
    @Nullable
    public static Runnable find(ItemLike machine) {
        ItemStack stack = new ItemStack(machine);
        if (stack.isEmpty()) return null;
        if (EMI) return IFEmiPlugin.findMachineRecipes(stack);
        if (JEI) return JEICustomPlugin.findMachineRecipes(stack);
        return null;
    }
}

package com.buuz135.industrial.proxy.client.smoke;

import com.buuz135.industrial.IndustrialForegoing;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Development smoke-test hook: logs whether optional integrations are active in the running client.
 * Optional classes are isolated in nested classes that are only loaded when their mod is present.
 */
public final class SmokeOptionalChecks {

    private SmokeOptionalChecks() {
    }

    public static void runBase() {
        try {
            var modelManager = net.minecraft.client.Minecraft.getInstance().getModelManager();
            var missing = modelManager.getMissingModel();
            var ears = com.buuz135.industrial.proxy.client.ClientProxy.getEarsBaked();
            var hydroponic = com.buuz135.industrial.proxy.client.ClientProxy.getHydroponicSimProcessor();
            boolean earsOk = ears != null && ears != missing;
            boolean hydroponicOk = hydroponic != null && hydroponic != missing;
            int conveyorUpgrades = com.buuz135.industrial.proxy.client.model.TransportStorageModels.CONVEYOR_UPGRADES_CACHE.size();
            int transporterUpgrades = com.buuz135.industrial.proxy.client.model.TransportStorageModels.TRANSPORTER_CACHE.size();
            IndustrialForegoing.LOGGER.info("Smoke client check: catears={} hydroponic={} conveyorUpgrades={} transporterUpgrades={}",
                    earsOk, hydroponicOk, conveyorUpgrades, transporterUpgrades);
        } catch (Throwable t) {
            IndustrialForegoing.LOGGER.info("Smoke client check failed: {}", t.toString());
        }
    }

    public static void run() {
        if (FabricLoader.getInstance().isModLoaded("emi")) EmiCheck.run();
        if (FabricLoader.getInstance().isModLoaded("jei")) JeiCheck.run();
        if (FabricLoader.getInstance().isModLoaded("patchouli")) PatchouliCheck.run();
        if (FabricLoader.getInstance().isModLoaded("trinkets")) TrinketsCheck.run();
        if (FabricLoader.getInstance().isModLoaded("ftbchunks")) FTBChunksCheck.run();
    }

    private static final class EmiCheck {
        static void run() {
            try {
                long recipes = 0;
                long fluidStacks = 0;
                boolean fluidUnitsOk = true;
                for (dev.emi.emi.api.recipe.EmiRecipe recipe : dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes()) {
                    if (recipe.getId() == null || !"industrialforegoing".equals(recipe.getId().getNamespace())) continue;
                    recipes++;
                    for (var input : recipe.getInputs()) {
                        for (var stack : input.getEmiStacks()) {
                            if (stack.getKey() instanceof net.minecraft.world.level.material.Fluid) {
                                fluidStacks++;
                                if (stack.getAmount() % 81 != 0) fluidUnitsOk = false;
                            }
                        }
                    }
                    for (var stack : recipe.getOutputs()) {
                        if (stack.getKey() instanceof net.minecraft.world.level.material.Fluid) {
                            fluidStacks++;
                            if (stack.getAmount() % 81 != 0) fluidUnitsOk = false;
                        }
                    }
                }
                boolean tankUnitsOk = tankCapacity(new com.buuz135.industrial.plugin.emi.widget.NormalTankEmiWidget(dev.emi.emi.api.stack.EmiStack.of(net.minecraft.world.level.material.Fluids.WATER), 10, 0, 0)) == 810
                        && tankCapacity(new com.buuz135.industrial.plugin.emi.widget.SmallTankEmiWidget(dev.emi.emi.api.stack.EmiStack.of(net.minecraft.world.level.material.Fluids.WATER), 10, 0, 0)) == 810;
                IndustrialForegoing.LOGGER.info("Smoke optional check: EMI industrialforegoing recipes={} fluidUnitsOk={} tankUnitsOk={} fluidStacks={}",
                        recipes, fluidUnitsOk, tankUnitsOk, fluidStacks);
            } catch (Throwable t) {
                IndustrialForegoing.LOGGER.info("Smoke optional check: EMI check failed: {}", t.toString());
            }
        }

        private static long tankCapacity(dev.emi.emi.api.widget.SlotWidget wrapper) throws ReflectiveOperationException {
            var widgetField = wrapper.getClass().getDeclaredField("widget");
            widgetField.setAccessible(true);
            Object tankWidget = widgetField.get(wrapper);
            var capacityField = dev.emi.emi.api.widget.TankWidget.class.getDeclaredField("capacity");
            capacityField.setAccessible(true);
            return capacityField.getLong(tankWidget);
        }
    }

    private static final class JeiCheck {
        static void run() {
            try {
                var runtime = com.buuz135.industrial.plugin.jei.JEICustomPlugin.getRuntime();
                long count = -1;
                if (runtime != null) {
                    count = runtime.getRecipeManager()
                            .createRecipeLookup(com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes.DISSOLUTION)
                            .includeHidden()
                            .get()
                            .count();
                }
                IndustrialForegoing.LOGGER.info("Smoke optional check: JEI industrialforegoing recipes={}", count);
            } catch (Throwable t) {
                IndustrialForegoing.LOGGER.info("Smoke optional check: JEI check failed: {}", t.toString());
            }
        }
    }

    private static final class PatchouliCheck {
        static void run() {
            try {
                boolean page = vazkii.patchouli.client.book.ClientBookRegistry.INSTANCE.pageTypes
                        .containsKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("industrialforegoing", "dissolution"));
                var book = vazkii.patchouli.common.book.BookRegistry.INSTANCE.books
                        .get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("industrialforegoing", "industrial_foregoing"));
                boolean loaded = book != null && book.getContents() != null;
                boolean ok = loaded && !book.getContents().isErrored();
                IndustrialForegoing.LOGGER.info("Smoke optional check: Patchouli page={} book={} ok={}", page, loaded, ok);
            } catch (Throwable t) {
                IndustrialForegoing.LOGGER.info("Smoke optional check: Patchouli check failed: {}", t.toString());
            }
        }
    }

    private static final class TrinketsCheck {
        static void run() {
            try {
                boolean renderer = dev.emi.trinkets.api.client.TrinketRendererRegistry
                        .getRenderer(com.buuz135.industrial.module.ModuleTool.INFINITY_BACKPACK.get()).isPresent();
                IndustrialForegoing.LOGGER.info("Smoke optional check: Trinkets backpack renderer={}", renderer);
            } catch (Throwable t) {
                IndustrialForegoing.LOGGER.info("Smoke optional check: Trinkets check failed: {}", t.toString());
            }
        }
    }

    private static final class FTBChunksCheck {
        static void run() {
            try {
                boolean loaded = dev.ftb.mods.ftbchunks.api.FTBChunksAPI.api().isManagerLoaded();
                IndustrialForegoing.LOGGER.info("Smoke optional check: FTBChunks managerLoaded={}", loaded);
            } catch (Throwable t) {
                IndustrialForegoing.LOGGER.info("Smoke optional check: FTBChunks check failed: {}", t.toString());
            }
        }
    }
}

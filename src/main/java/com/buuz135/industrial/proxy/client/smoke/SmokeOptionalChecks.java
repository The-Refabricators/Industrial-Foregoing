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
                long count = dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes().stream()
                        .filter(recipe -> recipe.getId() != null && "industrialforegoing".equals(recipe.getId().getNamespace()))
                        .count();
                IndustrialForegoing.LOGGER.info("Smoke optional check: EMI industrialforegoing recipes={}", count);
            } catch (Throwable t) {
                IndustrialForegoing.LOGGER.info("Smoke optional check: EMI check failed: {}", t.toString());
            }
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

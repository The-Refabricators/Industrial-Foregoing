package com.buuz135.industrial.proxy.client.smoke;

import com.buuz135.industrial.IndustrialForegoing;
import com.buuz135.industrial.module.ModuleTool;
import com.buuz135.industrial.proxy.client.InfinityToolClientState;
import com.buuz135.industrial.proxy.client.render.InfinityToolPose;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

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
        runLocalizationCheck();
        SmokeRecipeChecks.run();
        runToolPoseCheck();
        runTransportVisualCheck();
    }

    private static void runTransportVisualCheck() {
        try {
            var mc = net.minecraft.client.Minecraft.getInstance();
            var missing = mc.getModelManager().getMissingModel();
            var random = net.minecraft.util.RandomSource.create(42);
            var upgradeItemsOk = new boolean[]{true};
            var checkItem = (java.util.function.Predicate<net.minecraft.world.level.ItemLike>) itemLike -> {
                var model = mc.getItemRenderer().getModel(new ItemStack(itemLike.asItem()), null, null, 0);
                boolean ok = model != missing && hasQuads(model, random);
                upgradeItemsOk[0] &= ok;
                return ok;
            };
            for (var factory : com.buuz135.industrial.api.conveyor.ConveyorUpgradeFactory.FACTORIES) {
                checkItem.test(factory.getUpgradeItem());
            }
            for (var factory : com.buuz135.industrial.api.transporter.TransporterTypeFactory.FACTORIES) {
                checkItem.test(factory.getUpgradeItem());
            }
            boolean conveyorItem = checkItem.test(com.buuz135.industrial.module.ModuleTransportStorage.CONVEYOR);
            boolean transporterItem = checkItem.test(com.buuz135.industrial.module.ModuleTransportStorage.TRANSPORTER);
            var conveyorIds = new java.util.HashSet<net.minecraft.resources.ResourceLocation>();
            for (var factory : com.buuz135.industrial.api.conveyor.ConveyorUpgradeFactory.FACTORIES) {
                for (var upgradeFacing : factory.getValidFacings()) {
                    for (var conveyorFacing : com.buuz135.industrial.block.transportstorage.ConveyorBlock.FACING.getPossibleValues()) {
                        conveyorIds.add(factory.getModel(upgradeFacing, conveyorFacing));
                    }
                }
            }
            int conveyorFound = 0;
            for (var id : conveyorIds) {
                var model = com.buuz135.industrial.proxy.client.model.TransportStorageModels.CONVEYOR_UPGRADES_CACHE.get(id);
                if (model != null && model != missing && hasQuads(model, random)) conveyorFound++;
            }
            var transporterIds = new java.util.HashSet<net.minecraft.resources.ResourceLocation>();
            for (var factory : com.buuz135.industrial.api.transporter.TransporterTypeFactory.FACTORIES) {
                for (var upgradeFacing : factory.getValidFacings()) {
                    for (var action : com.buuz135.industrial.api.transporter.TransporterTypeFactory.TransporterAction.values()) {
                        transporterIds.add(factory.getModel(upgradeFacing, action));
                    }
                }
            }
            int transporterFound = 0;
            for (var id : transporterIds) {
                var model = com.buuz135.industrial.proxy.client.model.TransportStorageModels.TRANSPORTER_CACHE.get(id);
                if (model != null && model != missing && hasQuads(model, random)) transporterFound++;
            }
            IndustrialForegoing.LOGGER.info("Smoke transport visual check: upgradeItems={} conveyorItem={} transporterItem={} conveyorModels={} transporterModels={}",
                    upgradeItemsOk[0], conveyorItem, transporterItem, conveyorFound + "/" + conveyorIds.size(), transporterFound + "/" + transporterIds.size());
        } catch (Throwable t) {
            IndustrialForegoing.LOGGER.info("Smoke transport visual check failed: {}", t.toString());
        }
    }

    private static boolean hasQuads(net.minecraft.client.resources.model.BakedModel model, net.minecraft.util.RandomSource random) {
        for (var side : net.minecraft.core.Direction.values()) {
            if (!model.getQuads(null, side, random).isEmpty()) return true;
        }
        return !model.getQuads(null, null, random).isEmpty();
    }

    private static void runToolPoseCheck() {
        try {
            ItemStack drillStack = new ItemStack(ModuleTool.INFINITY_DRILL.get());
            ItemStack sawStack = new ItemStack(ModuleTool.INFINITY_SAW.get());
            ItemStack hammerStack = new ItemStack(ModuleTool.INFINITY_HAMMER.get());
            ItemStack launcherStack = new ItemStack(ModuleTool.INFINITY_LAUNCHER.get());
            InfinityToolPose.PoseConfig drill = InfinityToolPose.getConfig(drillStack);
            InfinityToolPose.PoseConfig saw = InfinityToolPose.getConfig(sawStack);
            InfinityToolPose.PoseConfig hammer = InfinityToolPose.getConfig(hammerStack);
            InfinityToolPose.PoseConfig launcher = InfinityToolPose.getConfig(launcherStack);
            boolean registered = drill != null && saw != null && hammer != null && launcher != null
                    && InfinityToolPose.isAnimatedTool(drillStack) && InfinityToolPose.isAnimatedTool(sawStack)
                    && InfinityToolPose.isAnimatedTool(hammerStack) && InfinityToolPose.isAnimatedTool(launcherStack)
                    && !InfinityToolPose.isAnimatedTool(new ItemStack(Items.STONE));
            boolean poseOk = registered
                    && Mth.abs(InfinityToolPose.armPitch(0.0F, drill.mainArm()) - (-Mth.HALF_PI)) < 1.0E-4F
                    && Mth.abs(InfinityToolPose.armYaw(0.0F, HumanoidArm.RIGHT, drill.mainArm()) - (-0.1F)) < 1.0E-4F
                    && Mth.abs(InfinityToolPose.armYaw(0.0F, HumanoidArm.LEFT, drill.mainArm()) - 0.1F) < 1.0E-4F
                    && drill.mainArm().pitch() != saw.mainArm().pitch()
                    && saw.mainArm().pitch() != hammer.mainArm().pitch()
                    && launcher.usingOnly() && launcher.offhandArm() != null
                    && !drill.usingOnly() && !saw.usingOnly() && !hammer.usingOnly();
            boolean animationOk = registered
                    && InfinityToolPose.rotationDegrees(0.05F, drill) != 0.0F
                    && Math.abs(InfinityToolPose.rotationDegrees(0.05F, drill)) <= 15.0F
                    && Math.abs(InfinityToolPose.translationOffset(0.05F, drill)) <= 0.03F
                    && saw.motion().rotationAxis() == InfinityToolPose.LocalAxis.Y
                    && InfinityToolPose.translationOffset(0.05F, saw) != 0.0F
                    && hammer.attackSwing()
                    && InfinityToolPose.translationOffset(0.05F, hammer) != 0.0F
                    && InfinityToolPose.chargePullback(0.0F, launcher) == 0.0F
                    && InfinityToolPose.chargePullback(1.0F, launcher) > 0.0F;
            boolean contextOk = !InfinityToolPose.isThirdPerson(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                    && !InfinityToolPose.isThirdPerson(ItemDisplayContext.GUI)
                    && InfinityToolPose.isThirdPerson(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                    && InfinityToolPose.isThirdPerson(ItemDisplayContext.THIRD_PERSON_LEFT_HAND);
            boolean stateOk = InfinityToolClientState.shouldActivate(true, drillStack) == com.buuz135.industrial.item.infinity.InfinityToolAction.DRILL
                    && InfinityToolClientState.shouldActivate(true, sawStack) == com.buuz135.industrial.item.infinity.InfinityToolAction.SAW
                    && InfinityToolClientState.shouldActivate(true, hammerStack) == com.buuz135.industrial.item.infinity.InfinityToolAction.HAMMER
                    && InfinityToolClientState.shouldActivate(true, new ItemStack(Items.STONE)) == com.buuz135.industrial.item.infinity.InfinityToolAction.NONE
                    && InfinityToolClientState.shouldActivate(false, drillStack) == com.buuz135.industrial.item.infinity.InfinityToolAction.NONE;
            boolean ok = registered && poseOk && animationOk && contextOk && stateOk;
            IndustrialForegoing.LOGGER.info("Smoke tool math check: ok={} registered={} poseOk={} animationOk={} contextOk={} stateOk={}",
                    ok, registered, poseOk, animationOk, contextOk, stateOk);
        } catch (Throwable t) {
            IndustrialForegoing.LOGGER.info("Smoke tool math check failed: {}", t.toString());
        }
    }

    private static void runLocalizationCheck() {
        try {
            var fluids = java.util.List.of(
                    com.buuz135.industrial.module.ModuleCore.LATEX.getSourceFluid().get(),
                    com.buuz135.industrial.module.ModuleCore.MEAT.getSourceFluid().get(),
                    com.buuz135.industrial.module.ModuleCore.SEWAGE.getSourceFluid().get(),
                    com.buuz135.industrial.module.ModuleCore.ESSENCE.getSourceFluid().get(),
                    com.buuz135.industrial.module.ModuleCore.SLUDGE.getSourceFluid().get(),
                    com.buuz135.industrial.module.ModuleCore.PINK_SLIME.getSourceFluid().get(),
                    com.buuz135.industrial.module.ModuleCore.BIOFUEL.getSourceFluid().get(),
                    com.buuz135.industrial.module.ModuleCore.ETHER.getSourceFluid().get(),
                    com.buuz135.industrial.module.ModuleCore.RAW_ORE_MEAT.getSourceFluid(),
                    com.buuz135.industrial.module.ModuleCore.FERMENTED_ORE_MEAT.getSourceFluid()
            );
            boolean fluidNamesOk = true;
            for (var fluid : fluids) {
                var variant = net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant.of(fluid);
                String fluidName = net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes.getName(variant).getString();
                String blockName = fluid.defaultFluidState().createLegacyBlock().getBlock().getName().getString();
                if (fluidName.startsWith("fluid_type.") || blockName.startsWith("block.")) fluidNamesOk = false;
            }
            String latexName = net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes.getName(
                    net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant.of(com.buuz135.industrial.module.ModuleCore.LATEX.getSourceFluid().get())).getString();
            String entityName = net.minecraft.network.chat.Component.translatable("entity.industrialforegoing.pink_slime").getString();
            boolean entityNameOk = !entityName.startsWith("entity.");
            IndustrialForegoing.LOGGER.info("Smoke base localization check: fluidNamesOk={} entityNameOk={} latex={}",
                    fluidNamesOk, entityNameOk, latexName);
        } catch (Throwable t) {
            IndustrialForegoing.LOGGER.info("Smoke base localization check failed: {}", t.toString());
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
                long categories = dev.emi.emi.api.EmiApi.getRecipeManager().getCategories().stream()
                        .filter(category -> "industrialforegoing".equals(category.getId().getNamespace())).count();
                long machineOutputs = 0;
                for (dev.emi.emi.api.recipe.EmiRecipe recipe : dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes()) {
                    if (recipe.getId() != null && "industrialforegoing".equals(recipe.getId().getNamespace())
                            && recipe.getCategory() == com.buuz135.industrial.plugin.emi.IFEmiPlugin.MACHINE_PRODUCE_EMI_CATEGORY) {
                        machineOutputs++;
                    }
                }
                IndustrialForegoing.LOGGER.info("Smoke optional check: EMI industrialforegoing recipes={} fluidUnitsOk={} tankUnitsOk={} fluidStacks={} categories={} machineOutputs={}",
                        recipes, fluidUnitsOk, tankUnitsOk, fluidStacks, categories, machineOutputs);
                var uses = dev.emi.emi.api.EmiApi.getRecipeManager().getRecipesByInput(dev.emi.emi.api.stack.EmiStack.of(SmokeRecipeChecks.lens(DyeColor.ORANGE)));
                IndustrialForegoing.LOGGER.info("Smoke EMI lens uses: copper={} lava={}",
                        uses.stream().anyMatch(recipe -> recipe.getOutputs().stream().anyMatch(stack -> stack.getKey() == Items.RAW_COPPER)),
                        uses.stream().anyMatch(recipe -> recipe.getOutputs().stream().anyMatch(stack -> stack.getKey() == net.minecraft.world.level.material.Fluids.LAVA)));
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
                    var focus = runtime.getJeiHelpers().getFocusFactory().createFocus(mezz.jei.api.recipe.RecipeIngredientRole.INPUT,
                            mezz.jei.api.constants.VanillaTypes.ITEM_STACK, SmokeRecipeChecks.lens(DyeColor.ORANGE));
                    var manager = runtime.getRecipeManager();
                    IndustrialForegoing.LOGGER.info("Smoke JEI lens uses: copper={} lava={}",
                            manager.createRecipeLookup(com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes.LASER_ORE)
                                    .limitFocus(List.of(focus)).get().anyMatch(recipe -> recipe.output.ingredient().test(new ItemStack(Items.RAW_COPPER))),
                            manager.createRecipeLookup(com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes.LASER_FLUID)
                                    .limitFocus(List.of(focus)).get().anyMatch(recipe -> java.util.Arrays.stream(recipe.output.getFluids())
                                            .anyMatch(stack -> stack.getFluid() == net.minecraft.world.level.material.Fluids.LAVA)));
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

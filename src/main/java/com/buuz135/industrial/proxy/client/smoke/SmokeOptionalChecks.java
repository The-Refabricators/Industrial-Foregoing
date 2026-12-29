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
            boolean iconOk = false;
            var iconPath = FabricLoader.getInstance().getModContainer("industrialforegoing")
                    .flatMap(container -> container.getMetadata().getIconPath(512).flatMap(container::findPath));
            if (iconPath.isPresent()) {
                try (var in = java.nio.file.Files.newInputStream(iconPath.get());
                     var image = com.mojang.blaze3d.platform.NativeImage.read(in)) {
                    iconOk = image.getWidth() > 0 && image.getHeight() > 0;
                }
            }
            IndustrialForegoing.LOGGER.info("Smoke client check: catears={} hydroponic={} icon={} conveyorUpgrades={} transporterUpgrades={}",
                    earsOk, hydroponicOk, iconOk, conveyorUpgrades, transporterUpgrades);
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
        if (FabricLoader.getInstance().isModLoaded("jade")) JadeCheck.run();
        if (FabricLoader.getInstance().isModLoaded("patchouli")) PatchouliCheck.run();
        if (FabricLoader.getInstance().isModLoaded("trinkets")) TrinketsCheck.run();
        if (FabricLoader.getInstance().isModLoaded("ftbchunks")) FTBChunksCheck.run();
    }

    public static String liveJadeTooltip() {
        return FabricLoader.getInstance().isModLoaded("jade") ? JadeCheck.liveTooltip() : "";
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
                var emiManager = dev.emi.emi.api.EmiApi.getRecipeManager();
                var latexBucket = dev.emi.emi.api.stack.EmiStack.of(com.buuz135.industrial.module.ModuleCore.LATEX.getBucketFluid().get());
                boolean bucketOut = !emiManager.getRecipesByOutput(latexBucket).isEmpty();
                boolean bucketIn = !emiManager.getRecipesByInput(latexBucket).isEmpty();
                java.util.List<String> noOutput = new java.util.ArrayList<>();
                for (net.minecraft.world.item.Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
                    var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
                    if (!"industrialforegoing".equals(id.getNamespace())) continue;
                    if (emiManager.getRecipesByOutput(dev.emi.emi.api.stack.EmiStack.of(item)).isEmpty()) noOutput.add(id.getPath());
                }
                boolean itemsCovered = noOutput.stream().allMatch("transporter"::equals);
                boolean crusher = emiManager.getCategories().stream().anyMatch(category -> category == com.buuz135.industrial.plugin.emi.IFEmiPlugin.CRUSHER_EMI_CATEGORY)
                        && emiManager.getRecipes(com.buuz135.industrial.plugin.emi.IFEmiPlugin.CRUSHER_EMI_CATEGORY).size() > 0;
                boolean pitiful = emiManager.getRecipes(com.buuz135.industrial.plugin.emi.IFEmiPlugin.PITIFUL_GENERATOR_EMI_CATEGORY).size() > 0;
                boolean biofuel = emiManager.getRecipes(com.buuz135.industrial.plugin.emi.IFEmiPlugin.BIOFUEL_GENERATOR_EMI_CATEGORY).size() == 1;
                boolean fluidBuckets = emiLookup(emiManager, new ItemStack(com.buuz135.industrial.module.ModuleCore.RAW_ORE_MEAT.getBucketFluid()), true)
                        && emiLookup(emiManager, new ItemStack(com.buuz135.industrial.module.ModuleCore.RAW_ORE_MEAT.getBucketFluid()), false)
                        && emiLookup(emiManager, new ItemStack(com.buuz135.industrial.module.ModuleCore.FERMENTED_ORE_MEAT.getBucketFluid()), true)
                        && emiLookup(emiManager, new ItemStack(com.buuz135.industrial.module.ModuleCore.FERMENTED_ORE_MEAT.getBucketFluid()), false)
                        && emiLookup(emiManager, new ItemStack(com.buuz135.industrial.module.ModuleCore.SEWAGE.getBucketFluid().get()), true)
                        && emiLookup(emiManager, new ItemStack(com.buuz135.industrial.module.ModuleCore.SEWAGE.getBucketFluid().get()), false)
                        && emiLookup(emiManager, new ItemStack(com.buuz135.industrial.module.ModuleCore.SLUDGE.getBucketFluid().get()), true)
                        && emiLookup(emiManager, new ItemStack(com.buuz135.industrial.module.ModuleCore.SLUDGE.getBucketFluid().get()), false)
                        && emiLookup(emiManager, new ItemStack(com.buuz135.industrial.module.ModuleCore.BIOFUEL.getBucketFluid().get()), true)
                        && emiLookup(emiManager, new ItemStack(com.buuz135.industrial.module.ModuleCore.BIOFUEL.getBucketFluid().get()), false)
                        && emiLookup(emiManager, new ItemStack(com.buuz135.industrial.module.ModuleCore.ESSENCE.getBucketFluid().get()), true);
                IndustrialForegoing.LOGGER.info("Smoke optional check: EMI itemsCovered={} bucketOutput={} bucketInput={} fluidBuckets={} crusher={} pitiful={} biofuel={} uncovered={}",
                        itemsCovered, bucketOut, bucketIn, fluidBuckets, crusher, pitiful, biofuel, noOutput);
                var uses = dev.emi.emi.api.EmiApi.getRecipeManager().getRecipesByInput(dev.emi.emi.api.stack.EmiStack.of(SmokeRecipeChecks.lens(DyeColor.ORANGE)));
                IndustrialForegoing.LOGGER.info("Smoke EMI lens uses: copper={} lava={}",
                        uses.stream().anyMatch(recipe -> recipe.getOutputs().stream().anyMatch(stack -> stack.getKey() == Items.RAW_COPPER)),
                        uses.stream().anyMatch(recipe -> recipe.getOutputs().stream().anyMatch(stack -> stack.getKey() == net.minecraft.world.level.material.Fluids.LAVA)));
            } catch (Throwable t) {
                IndustrialForegoing.LOGGER.info("Smoke optional check: EMI check failed: {}", t.toString());
            }
        }

        private static boolean emiLookup(dev.emi.emi.api.recipe.EmiRecipeManager manager, ItemStack stack, boolean output) {
            var emiStack = dev.emi.emi.api.stack.EmiStack.of(stack);
            return !(output ? manager.getRecipesByOutput(emiStack) : manager.getRecipesByInput(emiStack)).isEmpty();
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
                long categories = 0;
                boolean bucketOut = false;
                boolean bucketIn = false;
                boolean crusher = false;
                boolean pitiful = false;
                boolean biofuel = false;
                boolean dryRubber = false;
                boolean fluidBuckets = false;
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
                    count = 0;
                    for (var category : manager.createRecipeCategoryLookup().includeHidden().get().toList()) {
                        if (!"industrialforegoing".equals(category.getRecipeType().getUid().getNamespace())) continue;
                        categories++;
                        count += manager.createRecipeLookup((mezz.jei.api.recipe.RecipeType) category.getRecipeType()).includeHidden().get().count();
                    }
                    var focusFactory = runtime.getJeiHelpers().getFocusFactory();
                    var bucket = new ItemStack(com.buuz135.industrial.module.ModuleCore.LATEX.getBucketFluid().get());
                    bucketOut = manager.createRecipeLookup(com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes.FLUID_EXTRACTOR)
                            .limitFocus(List.of(focusFactory.createFocus(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, mezz.jei.api.constants.VanillaTypes.ITEM_STACK, bucket))).get().count() > 0;
                    bucketIn = manager.createRecipeLookup(com.buuz135.industrial.plugin.jei.category.LatexProcessingUnitCategory.RECIPE_TYPE)
                            .limitFocus(List.of(focusFactory.createFocus(mezz.jei.api.recipe.RecipeIngredientRole.INPUT, mezz.jei.api.constants.VanillaTypes.ITEM_STACK, bucket))).get().count() > 0;
                    dryRubber = manager.createRecipeLookup(com.buuz135.industrial.plugin.jei.category.LatexProcessingUnitCategory.RECIPE_TYPE)
                            .limitFocus(List.of(focusFactory.createFocus(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, mezz.jei.api.constants.VanillaTypes.ITEM_STACK,
                                    new ItemStack(com.buuz135.industrial.module.ModuleCore.DRY_RUBBER.get())))).get().count() > 0;
                    crusher = manager.createRecipeLookup(com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes.CRUSHER).includeHidden().get().count() > 0;
                    pitiful = manager.createRecipeLookup(com.buuz135.industrial.plugin.jei.generator.PitifulGeneratorCategory.RECIPE_TYPE).includeHidden().get().count() > 0;
                    biofuel = manager.createRecipeLookup(com.buuz135.industrial.plugin.jei.generator.BiofuelGeneratorCategory.RECIPE_TYPE).includeHidden().get().count() == 1;
                    fluidBuckets = jeiLookup(runtime, com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes.ORE_WASHER, mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, new ItemStack(com.buuz135.industrial.module.ModuleCore.RAW_ORE_MEAT.getBucketFluid()))
                            && jeiLookup(runtime, com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes.FERMENTER, mezz.jei.api.recipe.RecipeIngredientRole.INPUT, new ItemStack(com.buuz135.industrial.module.ModuleCore.RAW_ORE_MEAT.getBucketFluid()))
                            && jeiLookup(runtime, com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes.FERMENTER, mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, new ItemStack(com.buuz135.industrial.module.ModuleCore.FERMENTED_ORE_MEAT.getBucketFluid()))
                            && jeiLookup(runtime, com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes.ORE_SIEVE, mezz.jei.api.recipe.RecipeIngredientRole.INPUT, new ItemStack(com.buuz135.industrial.module.ModuleCore.FERMENTED_ORE_MEAT.getBucketFluid()))
                            && jeiLookup(runtime, com.buuz135.industrial.plugin.jei.category.SewageComposterCategory.RECIPE_TYPE, mezz.jei.api.recipe.RecipeIngredientRole.INPUT, new ItemStack(com.buuz135.industrial.module.ModuleCore.SEWAGE.getBucketFluid().get()))
                            && jeiLookup(runtime, com.buuz135.industrial.plugin.jei.category.SludgeRefinerCategory.RECIPE_TYPE, mezz.jei.api.recipe.RecipeIngredientRole.INPUT, new ItemStack(com.buuz135.industrial.module.ModuleCore.SLUDGE.getBucketFluid().get()))
                            && jeiLookup(runtime, com.buuz135.industrial.plugin.jei.generator.BiofuelGeneratorCategory.RECIPE_TYPE, mezz.jei.api.recipe.RecipeIngredientRole.INPUT, new ItemStack(com.buuz135.industrial.module.ModuleCore.BIOFUEL.getBucketFluid().get()))
                            && jeiLookup(runtime, com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes.BIOREACTOR, mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, new ItemStack(com.buuz135.industrial.module.ModuleCore.BIOFUEL.getBucketFluid().get()))
                            && jeiLookup(runtime, com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes.MACHINE_PRODUCE, mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, new ItemStack(com.buuz135.industrial.module.ModuleCore.ESSENCE.getBucketFluid().get()));
                }
                IndustrialForegoing.LOGGER.info("Smoke optional check: JEI industrialforegoing recipes={} categories={} bucketOutput={} bucketInput={} fluidBuckets={} dryRubber={} crusher={} pitiful={} biofuel={}",
                        count, categories, bucketOut, bucketIn, fluidBuckets, dryRubber, crusher, pitiful, biofuel);
            } catch (Throwable t) {
                IndustrialForegoing.LOGGER.info("Smoke optional check: JEI check failed: {}", t.toString());
            }
        }

        private static boolean jeiLookup(mezz.jei.api.runtime.IJeiRuntime runtime, mezz.jei.api.recipe.RecipeType<?> type, mezz.jei.api.recipe.RecipeIngredientRole role, ItemStack stack) {
            var focus = runtime.getJeiHelpers().getFocusFactory().createFocus(role, mezz.jei.api.constants.VanillaTypes.ITEM_STACK, stack);
            return runtime.getRecipeManager().createRecipeLookup((mezz.jei.api.recipe.RecipeType) type).limitFocus(List.of(focus)).get().count() > 0;
        }
    }

    private static final class JadeCheck {
        static String liveTooltip() {
            var root = snownee.jade.overlay.WailaTickHandler.instance().rootElement;
            if (root == null) return "";
            String msg = root.getTooltip().getMessage();
            return msg == null ? "" : msg.replace('\n', ' ');
        }

        static void run() {
            try {
                boolean provider = net.fabricmc.loader.api.FabricLoader.getInstance()
                        .getEntrypointContainers("jade", snownee.jade.api.IWailaPlugin.class)
                        .stream().anyMatch(container -> container.getEntrypoint() instanceof com.buuz135.industrial.plugin.jade.IFJadePlugin);
                var client = net.minecraft.client.Minecraft.getInstance();
                com.hrznstudio.titanium.block.tile.PoweredTile<?> tile = null;
                net.minecraft.core.BlockPos origin = client.player.blockPosition();
                for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(origin.offset(-4, -3, -4), origin.offset(4, 3, 4))) {
                    if (client.level.getBlockEntity(pos) instanceof com.hrznstudio.titanium.block.tile.PoweredTile<?> machine) {
                        tile = machine;
                        break;
                    }
                }
                boolean serverSync = false;
                boolean noDuplicateEnergy = false;
                boolean progressBar = false;
                boolean progressDetails = false;
                if (tile != null) {
                    serverSync = snownee.jade.impl.WailaCommonRegistration.instance()
                            .getBlockNBTProviders(tile.getBlockState().getBlock(), tile)
                            .contains(com.buuz135.industrial.plugin.jade.IndustrialMachineProvider.INSTANCE);
                    var idleData = com.buuz135.industrial.plugin.jade.IndustrialMachineProvider.writeServerData(tile);
                    var idleTooltip = snownee.jade.api.ui.IElementHelper.get().tooltip();
                    com.buuz135.industrial.plugin.jade.IndustrialMachineProvider.appendFromServerData(idleTooltip, idleData, false);
                    noDuplicateEnergy = !idleTooltip.getMessage().contains("Energy:");
                    if (!tile.getProgressBars().isEmpty()) {
                        var bar = tile.getProgressBars().getFirst();
                        int old = bar.getProgress();
                        bar.setProgress(Math.max(1, bar.getMaxProgress() / 2));
                        var activeData = com.buuz135.industrial.plugin.jade.IndustrialMachineProvider.writeServerData(tile);
                        var compactTooltip = snownee.jade.api.ui.IElementHelper.get().tooltip();
                        com.buuz135.industrial.plugin.jade.IndustrialMachineProvider.appendFromServerData(compactTooltip, activeData, false);
                        var detailedTooltip = snownee.jade.api.ui.IElementHelper.get().tooltip();
                        com.buuz135.industrial.plugin.jade.IndustrialMachineProvider.appendFromServerData(detailedTooltip, activeData, true);
                        var tag = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("industrialforegoing", "progress_0");
                        progressBar = !compactTooltip.get(tag).isEmpty() && compactTooltip.getMessage(tag).startsWith("Progress:");
                        progressDetails = detailedTooltip.getMessage(tag).contains("/");
                        noDuplicateEnergy &= !compactTooltip.getMessage().contains("Energy:");
                        bar.setProgress(old);
                    }
                }
                IndustrialForegoing.LOGGER.info("Smoke optional check: Jade provider={} serverSync={} noDuplicateEnergy={} progressBar={} progressDetails={}",
                        provider, serverSync, noDuplicateEnergy, progressBar, progressDetails);
            } catch (Throwable t) {
                IndustrialForegoing.LOGGER.info("Smoke optional check: Jade check failed: {}", t.toString());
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

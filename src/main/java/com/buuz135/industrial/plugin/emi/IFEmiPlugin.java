package com.buuz135.industrial.plugin.emi;

import com.buuz135.industrial.api.recipe.ore.OreFluidEntryFermenter;
import com.buuz135.industrial.api.recipe.ore.OreFluidEntryRaw;
import com.buuz135.industrial.api.recipe.ore.OreFluidEntrySieve;
import com.buuz135.industrial.block.generator.MycelialGeneratorBlock;
import com.buuz135.industrial.block.generator.mycelial.IMycelialGeneratorType;
import com.buuz135.industrial.block.resourceproduction.tile.DyeMixerTile;
import com.buuz135.industrial.fluid.OreTitaniumFluidType;
import com.buuz135.industrial.module.ModuleAgricultureHusbandry;
import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.module.ModuleGenerator;
import com.buuz135.industrial.module.ModuleMisc;
import com.buuz135.industrial.module.ModuleResourceProduction;
import com.buuz135.industrial.module.ModuleTool;
import com.buuz135.industrial.plugin.RecipeViewerHelper;
import com.buuz135.industrial.plugin.emi.category.BiofuelGeneratorEmiCategory;
import com.buuz135.industrial.plugin.emi.category.BioreactorEmiCategory;
import com.buuz135.industrial.plugin.emi.category.CrusherEmiCategory;
import com.buuz135.industrial.plugin.emi.category.DissolutionChamberEmiCategory;
import com.buuz135.industrial.plugin.emi.category.DyeMixerEmiCategory;
import com.buuz135.industrial.plugin.emi.category.FermentationStationEmiCategory;
import com.buuz135.industrial.plugin.emi.category.FluidExtractorEmiCategory;
import com.buuz135.industrial.plugin.emi.category.FluidSieveEmiCategory;
import com.buuz135.industrial.plugin.emi.category.LaserDrillFluidEmiCategory;
import com.buuz135.industrial.plugin.emi.category.LaserDrillOreEmiCategory;
import com.buuz135.industrial.plugin.emi.category.LatexProcessingUnitEmiCategory;
import com.buuz135.industrial.plugin.emi.category.MachineProduceEmiCategory;
import com.buuz135.industrial.plugin.emi.category.MycelialGeneratorEmiCategory;
import com.buuz135.industrial.plugin.emi.category.OreWasherEmiCategory;
import com.buuz135.industrial.plugin.emi.category.PitifulGeneratorEmiCategory;
import com.buuz135.industrial.plugin.emi.category.SewageComposterEmiCategory;
import com.buuz135.industrial.plugin.emi.category.SludgeRefinerEmiCategory;
import com.buuz135.industrial.plugin.emi.category.SporesRecreatorEmiCategory;
import com.buuz135.industrial.plugin.emi.category.StoneWorkEmiCategory;
import com.buuz135.industrial.plugin.emi.category.StoneWorkGeneratorEmiCategory;
import com.buuz135.industrial.plugin.emi.recipe.BiofuelGeneratorEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.BioreactorEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.CrusherEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.DissChamberEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.DyeMixerEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.FermentationStationEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.FluidExtractorEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.FluidSieveEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.LaserDrillFluidEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.LaserDrillOreEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.LatexProcessingUnitEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.MachineProduceEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.MycelialGeneratorEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.OreWasherEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.PitifulGeneratorEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.SewageComposterEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.SludgeRefinerEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.SporesRecreatorEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.StoneWorkEmiRecipe;
import com.buuz135.industrial.plugin.emi.recipe.StoneWorkGeneratorEmiRecipe;
import com.buuz135.industrial.plugin.jei.category.BioReactorRecipeCategory;
import com.buuz135.industrial.plugin.jei.generator.MycelialGeneratorRecipe;
import com.buuz135.industrial.plugin.jei.machineproduce.MachineProduceWrapper;
import com.buuz135.industrial.recipe.CrusherRecipe;
import com.buuz135.industrial.recipe.DissolutionChamberRecipe;
import com.buuz135.industrial.recipe.FluidExtractorRecipe;
import com.buuz135.industrial.recipe.LaserDrillFluidRecipe;
import com.buuz135.industrial.recipe.LaserDrillOreRecipe;
import com.buuz135.industrial.recipe.StoneWorkGenerateRecipe;
import com.buuz135.industrial.utils.IFAttachments;
import com.buuz135.industrial.utils.Reference;
import com.hrznstudio.titanium.module.BlockWithTile;
import com.hrznstudio.titanium.util.TagUtil;
import com.buuz135.industrial.gui.conveyor.GuiConveyor;
import com.buuz135.industrial.gui.transporter.GuiTransporter;
import com.buuz135.industrial.proxy.block.filter.IFilter;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.EmiDragDropHandler;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiInitRegistry;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluids;
import dev.xhyrom.graft.registry.NeoForgeMod;
import dev.xhyrom.graft.tag.Tags;
import dev.xhyrom.graft.fluid.FluidStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

@EmiEntrypoint
public class IFEmiPlugin implements EmiPlugin {

    public static final DissolutionChamberEmiCategory DISSOLUTION_CHAMBER_EMI_CATEGORY = new DissolutionChamberEmiCategory();
    public static final BioreactorEmiCategory BIOREACTOR_EMI_CATEGORY = new BioreactorEmiCategory();
    public static final FermentationStationEmiCategory FERMENTATION_STATION_EMI_CATEGORY = new FermentationStationEmiCategory();
    public static final FluidExtractorEmiCategory FLUID_EXTRACTOR_EMI_CATEGORY = new FluidExtractorEmiCategory();
    public static final FluidSieveEmiCategory FLUID_SIEVE_EMI_CATEGORY = new FluidSieveEmiCategory();
    public static final LaserDrillOreEmiCategory LASER_DRILL_ORE_EMI_CATEGORY = new LaserDrillOreEmiCategory();
    public static final LaserDrillFluidEmiCategory LASER_DRILL_FLUID_EMI_CATEGORY = new LaserDrillFluidEmiCategory();
    public static final OreWasherEmiCategory ORE_WASHER_EMI_CATEGORY = new OreWasherEmiCategory();
    public static final StoneWorkEmiCategory STONE_WORK_EMI_CATEGORY = new StoneWorkEmiCategory();
    public static final StoneWorkGeneratorEmiCategory STONE_WORK_GENERATOR = new StoneWorkGeneratorEmiCategory();
    public static final DyeMixerEmiCategory DYE_MIXER_EMI_CATEGORY = new DyeMixerEmiCategory();
    public static final LatexProcessingUnitEmiCategory LATEX_PROCESSING_UNIT_EMI_CATEGORY = new LatexProcessingUnitEmiCategory();
    public static final SewageComposterEmiCategory SEWAGE_COMPOSTER_EMI_CATEGORY = new SewageComposterEmiCategory();
    public static final SludgeRefinerEmiCategory SLUDGE_REFINER_EMI_CATEGORY = new SludgeRefinerEmiCategory();
    public static final SporesRecreatorEmiCategory SPORES_RECREATOR_EMI_CATEGORY = new SporesRecreatorEmiCategory();
    public static final MachineProduceEmiCategory MACHINE_PRODUCE_EMI_CATEGORY = new MachineProduceEmiCategory();
    public static final CrusherEmiCategory CRUSHER_EMI_CATEGORY = new CrusherEmiCategory();
    public static final PitifulGeneratorEmiCategory PITIFUL_GENERATOR_EMI_CATEGORY = new PitifulGeneratorEmiCategory();
    public static final BiofuelGeneratorEmiCategory BIOFUEL_GENERATOR_EMI_CATEGORY = new BiofuelGeneratorEmiCategory();

    @Override
    public void initialize(EmiInitRegistry registry) {

    }

    @Override
    public void register(EmiRegistry registry) {
        RecipeManager manager = registry.getRecipeManager();
        //DISSOLUTION CHAMBER
        registry.addCategory(DISSOLUTION_CHAMBER_EMI_CATEGORY);
        registry.addWorkstation(DISSOLUTION_CHAMBER_EMI_CATEGORY, EmiIngredient.of(Ingredient.of(ModuleCore.DISSOLUTION_CHAMBER.getBlock())));
        for (RecipeHolder<?> recipe : manager.getAllRecipesFor((RecipeType<DissolutionChamberRecipe>) ModuleCore.DISSOLUTION_TYPE.get())) {
            registry.addRecipe(new DissChamberEmiRecipe((RecipeHolder<DissolutionChamberRecipe>) recipe));
        }
        //BIOREACTOR
        registry.addCategory(BIOREACTOR_EMI_CATEGORY);
        registry.addWorkstation(BIOREACTOR_EMI_CATEGORY, EmiIngredient.of(Ingredient.of(ModuleGenerator.BIOREACTOR.getBlock())));
        for (BioReactorRecipeCategory.ReactorRecipeWrapper generateBioreactorRecipe : RecipeViewerHelper.generateBioreactorRecipes()) {
            registry.addRecipe(new BioreactorEmiRecipe(generateBioreactorRecipe.getStack(), generateBioreactorRecipe.getFluid()));
        }

        List<OreFluidEntryRaw> washer = new ArrayList<>();
        List<OreFluidEntryFermenter> fluidEntryFermenters = new ArrayList<>();
        List<OreFluidEntrySieve> fluidSieve = new ArrayList<>();

        BuiltInRegistries.ITEM.getTagNames().map(itemTagKey -> itemTagKey.location())
                .filter(resourceLocation -> resourceLocation.toString().startsWith("c:raw_materials/") && OreTitaniumFluidType.isValid(resourceLocation))
                .forEach(resourceLocation -> {
                    TagKey<Item> tag = TagUtil.getItemTag(resourceLocation);
                    TagKey<Item> dust = TagUtil.getItemTag(ResourceLocation.parse(resourceLocation.toString().replace("c:raw_materials/", "c:dusts/")));
                    washer.add(new OreFluidEntryRaw(tag, new FluidStack(ModuleCore.MEAT.getSourceFluid().get(), 100), OreTitaniumFluidType.getFluidWithTag(ModuleCore.RAW_ORE_MEAT, 100, resourceLocation)));
                    fluidEntryFermenters.add(new OreFluidEntryFermenter(OreTitaniumFluidType.getFluidWithTag(ModuleCore.RAW_ORE_MEAT, 100, resourceLocation), OreTitaniumFluidType.getFluidWithTag(ModuleCore.FERMENTED_ORE_MEAT, 200, resourceLocation)));
                    fluidSieve.add(new OreFluidEntrySieve(OreTitaniumFluidType.getFluidWithTag(ModuleCore.FERMENTED_ORE_MEAT, 100, resourceLocation), TagUtil.getItemWithPreference(dust), ItemTags.SAND));
                });
        //WASHING
        registry.addCategory(ORE_WASHER_EMI_CATEGORY);
        registry.addWorkstation(ORE_WASHER_EMI_CATEGORY, EmiIngredient.of(Ingredient.of(ModuleResourceProduction.WASHING_FACTORY.getBlock())));
        washer.forEach(wash -> registry.addRecipe(new OreWasherEmiRecipe(wash)));
        //FERMENTATION
        registry.addCategory(FERMENTATION_STATION_EMI_CATEGORY);
        registry.addWorkstation(FERMENTATION_STATION_EMI_CATEGORY, EmiIngredient.of(Ingredient.of(ModuleResourceProduction.FERMENTATION_STATION.getBlock())));
        fluidEntryFermenters.forEach(oreFluidEntryFermenter -> registry.addRecipe(new FermentationStationEmiRecipe(oreFluidEntryFermenter)));
        //SIEVE
        registry.addCategory(FLUID_SIEVE_EMI_CATEGORY);
        registry.addWorkstation(FLUID_SIEVE_EMI_CATEGORY, EmiIngredient.of(Ingredient.of(ModuleResourceProduction.FLUID_SIEVING_MACHINE.getBlock())));
        fluidSieve.forEach(fluidSieves -> registry.addRecipe(new FluidSieveEmiRecipe(fluidSieves)));

        //FLUID_EXTRACTOR
        registry.addCategory(FLUID_EXTRACTOR_EMI_CATEGORY);
        registry.addWorkstation(FLUID_EXTRACTOR_EMI_CATEGORY, EmiIngredient.of(Ingredient.of(ModuleCore.FLUID_EXTRACTOR.getBlock())));
        for (RecipeHolder<?> recipe : manager.getAllRecipesFor((RecipeType<FluidExtractorRecipe>) ModuleCore.FLUID_EXTRACTOR_TYPE.get())) {
            registry.addRecipe(new FluidExtractorEmiRecipe((RecipeHolder<FluidExtractorRecipe>) recipe));
        }

        //LASER DRILL ORE
        registry.addCategory(LASER_DRILL_ORE_EMI_CATEGORY);
        registry.addWorkstation(LASER_DRILL_ORE_EMI_CATEGORY, EmiIngredient.of(Ingredient.of(ModuleResourceProduction.ORE_LASER_BASE.getBlock())));
        registry.addWorkstation(LASER_DRILL_ORE_EMI_CATEGORY, EmiIngredient.of(Ingredient.of(ModuleResourceProduction.LASER_DRILL.getBlock())));
        for (RecipeHolder<?> recipe : manager.getAllRecipesFor((RecipeType<LaserDrillOreRecipe>) ModuleCore.LASER_DRILL_TYPE.get())) {
            registry.addRecipe(new LaserDrillOreEmiRecipe((RecipeHolder<LaserDrillOreRecipe>) recipe));
        }
        //LASER DRILL FLUID
        registry.addCategory(LASER_DRILL_FLUID_EMI_CATEGORY);
        registry.addWorkstation(LASER_DRILL_FLUID_EMI_CATEGORY, EmiIngredient.of(Ingredient.of(ModuleResourceProduction.FLUID_LASER_BASE.getBlock())));
        registry.addWorkstation(LASER_DRILL_FLUID_EMI_CATEGORY, EmiIngredient.of(Ingredient.of(ModuleResourceProduction.LASER_DRILL.getBlock())));
        for (RecipeHolder<?> recipe : manager.getAllRecipesFor((RecipeType<LaserDrillFluidRecipe>) ModuleCore.LASER_DRILL_FLUID_TYPE.get())) {
            registry.addRecipe(new LaserDrillFluidEmiRecipe((RecipeHolder<LaserDrillFluidRecipe>) recipe));
        }

        //STONEWORK
        registry.addCategory(STONE_WORK_EMI_CATEGORY);
        registry.addWorkstation(STONE_WORK_EMI_CATEGORY, EmiIngredient.of(Ingredient.of(ModuleResourceProduction.MATERIAL_STONEWORK_FACTORY.getBlock())));
        RecipeViewerHelper.getStoneWork().forEach(stoneWorkWrapper -> registry.addRecipe(new StoneWorkEmiRecipe(stoneWorkWrapper)));

        //STONEWORK GENERATOR
        registry.addCategory(STONE_WORK_GENERATOR);
        registry.addWorkstation(STONE_WORK_GENERATOR, EmiIngredient.of(Ingredient.of(ModuleResourceProduction.MATERIAL_STONEWORK_FACTORY.getBlock())));
        for (RecipeHolder<?> recipe : manager.getAllRecipesFor((RecipeType<StoneWorkGenerateRecipe>) ModuleCore.STONEWORK_GENERATE_TYPE.get())) {
            registry.addRecipe(new StoneWorkGeneratorEmiRecipe((RecipeHolder<StoneWorkGenerateRecipe>) recipe));
        }

        //CRUSHER
        registry.addCategory(CRUSHER_EMI_CATEGORY);
        registry.addWorkstation(CRUSHER_EMI_CATEGORY, EmiStack.of(ModuleResourceProduction.MATERIAL_STONEWORK_FACTORY.getBlock()));
        for (RecipeHolder<?> recipe : manager.getAllRecipesFor((RecipeType<CrusherRecipe>) ModuleCore.CRUSHER_TYPE.get())) {
            if (!((CrusherRecipe) recipe.value()).output.isEmpty()) {
                registry.addRecipe(new CrusherEmiRecipe((RecipeHolder<CrusherRecipe>) recipe));
            }
        }

        registry.addWorkstation(VanillaEmiRecipeCategories.SMELTING, EmiIngredient.of(Ingredient.of(ModuleResourceProduction.RESOURCEFUL_FURNACE.getBlock())));
        registry.addWorkstation(VanillaEmiRecipeCategories.BREWING, EmiIngredient.of(Ingredient.of(ModuleResourceProduction.POTION_BREWER.getBlock())));
        registry.addWorkstation(VanillaEmiRecipeCategories.ANVIL_REPAIRING, EmiIngredient.of(Ingredient.of(ModuleMisc.ENCHANTMENT_APPLICATOR.getBlock())));

        for (IMycelialGeneratorType type : IMycelialGeneratorType.TYPES) {
            ItemLike display = type.getDisplay();
            for (BlockWithTile mycelialGenerator : ModuleGenerator.MYCELIAL_GENERATORS) {
                if (((MycelialGeneratorBlock) mycelialGenerator.getBlock()).getType().equals(type)) {
                    display = mycelialGenerator.getBlock();
                }
            }
            MycelialGeneratorEmiCategory category = new MycelialGeneratorEmiCategory(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "mycellial_" + type.getName()), display.asItem(), type);
            registry.addCategory(category);
            for (BlockWithTile mycelialGenerator : ModuleGenerator.MYCELIAL_GENERATORS) {
                if (((MycelialGeneratorBlock) mycelialGenerator.getBlock()).getType().equals(type)) {
                    registry.addWorkstation(category, EmiStack.of(mycelialGenerator.getBlock()));
                }
            }
            if (ModuleGenerator.MYCELIAL_GENERATORS.stream().noneMatch(generator -> ((MycelialGeneratorBlock) generator.getBlock()).getType().equals(type))) {
                registry.addWorkstation(category, EmiStack.of(display));
            }
            var recipes = type.getRecipes(IFAttachments.registryAccess()).stream().sorted(Comparator.comparingInt(value -> ((MycelialGeneratorRecipe) value).getTicks() * ((MycelialGeneratorRecipe) value).getPowerTick()).reversed()).collect(Collectors.toList());
            for (int i = 0; i < recipes.size(); i++) {
                registry.addRecipe(new MycelialGeneratorEmiRecipe(type, recipes.get(i), category, i));
            }

        }

        registry.addCategory(DYE_MIXER_EMI_CATEGORY);
        registry.addWorkstation(DYE_MIXER_EMI_CATEGORY, EmiStack.of(ModuleResourceProduction.DYE_MIXER.getBlock()));
        for (int i = 0; i < DyeMixerTile.colorUsages.length; i++) {
            var u = DyeMixerTile.colorUsages[i];
            registry.addRecipe(new DyeMixerEmiRecipe(u.r(), u.g(), u.b(), i));
        }

        registry.addCategory(LATEX_PROCESSING_UNIT_EMI_CATEGORY);
        registry.addWorkstation(LATEX_PROCESSING_UNIT_EMI_CATEGORY, EmiStack.of(ModuleCore.LATEX_PROCESSING));
        registry.addRecipe(new LatexProcessingUnitEmiRecipe());

        registry.addCategory(SEWAGE_COMPOSTER_EMI_CATEGORY);
        registry.addWorkstation(SEWAGE_COMPOSTER_EMI_CATEGORY, EmiStack.of(ModuleAgricultureHusbandry.SEWAGE_COMPOSTER));
        registry.addRecipe(new SewageComposterEmiRecipe());

        registry.addCategory(SLUDGE_REFINER_EMI_CATEGORY);
        registry.addWorkstation(SLUDGE_REFINER_EMI_CATEGORY, EmiStack.of(ModuleResourceProduction.SLUDGE_REFINER));
        for (var output : SludgeRefinerEmiRecipe.getPossibleOutputs()) {
            registry.addRecipe(new SludgeRefinerEmiRecipe(output));
        }

        registry.addCategory(SPORES_RECREATOR_EMI_CATEGORY);
        registry.addWorkstation(SPORES_RECREATOR_EMI_CATEGORY, EmiStack.of(ModuleResourceProduction.SPORES_RECREATOR));
        for (var shroom : EmiIngredient.of(Tags.Items.MUSHROOMS).getEmiStacks()) {
            registry.addRecipe(new SporesRecreatorEmiRecipe(shroom));
        }
        registry.addRecipe(new SporesRecreatorEmiRecipe(EmiStack.of(Items.CRIMSON_FUNGUS)));
        registry.addRecipe(new SporesRecreatorEmiRecipe(EmiStack.of(Items.WARPED_FUNGUS)));

        registry.addCategory(MACHINE_PRODUCE_EMI_CATEGORY);
        java.util.Set<net.minecraft.world.level.block.Block> machineProduceWorkstations = new java.util.LinkedHashSet<>();
        for (MachineProduceWrapper wrapper : RecipeViewerHelper.machineProduceRecipes()) {
            if (machineProduceWorkstations.add(wrapper.getBlock())) {
                registry.addWorkstation(MACHINE_PRODUCE_EMI_CATEGORY, EmiStack.of(wrapper.getBlock()));
            }
            registry.addRecipe(new MachineProduceEmiRecipe(wrapper));
        }

        registry.addCategory(PITIFUL_GENERATOR_EMI_CATEGORY);
        registry.addWorkstation(PITIFUL_GENERATOR_EMI_CATEGORY, EmiStack.of(ModuleGenerator.PITIFUL_GENERATOR.getBlock()));
        for (var fuel : RecipeViewerHelper.pitifulGeneratorFuels()) {
            registry.addRecipe(new PitifulGeneratorEmiRecipe(fuel));
        }

        registry.addCategory(BIOFUEL_GENERATOR_EMI_CATEGORY);
        registry.addWorkstation(BIOFUEL_GENERATOR_EMI_CATEGORY, EmiStack.of(ModuleGenerator.BIOFUEL_GENERATOR.getBlock()));
        registry.addRecipe(new BiofuelGeneratorEmiRecipe());

        registerDragDropHandlers(registry);
        registerSubtypeComparisons(registry);
    }

    @Nullable
    public static Runnable findMachineRecipes(ItemStack machine) {
        var manager = EmiApi.getRecipeManager();
        if (manager == null) return null;
        EmiStack stack = EmiStack.of(machine);
        // Machine Outputs recipes take the machine itself as their input rather than registering all producers as workstations.
        var produced = manager.getRecipes(MACHINE_PRODUCE_EMI_CATEGORY).stream().filter(recipe -> contains(recipe.getInputs(), stack)).toList();
        if (produced.size() == 1) return () -> EmiApi.displayRecipe(produced.getFirst());
        if (!produced.isEmpty()) return () -> EmiApi.displayUses(stack);
        var categories = manager.getCategories().stream()
                .filter(category -> contains(manager.getWorkstations(category), stack) && !manager.getRecipes(category).isEmpty())
                .toList();
        if (categories.size() == 1) return () -> EmiApi.displayRecipeCategory(categories.getFirst());
        return categories.isEmpty() ? null : () -> EmiApi.displayUses(stack);
    }

    private static boolean contains(List<EmiIngredient> ingredients, EmiStack stack) {
        return ingredients.stream().anyMatch(ingredient -> ingredient.getEmiStacks().stream().anyMatch(stack::isEqual));
    }

    private static void registerDragDropHandlers(EmiRegistry registry) {
        registry.addDragDropHandler(GuiConveyor.class, ghostSlotHandler(GuiConveyor::getGhostSlots));
        registry.addDragDropHandler(GuiTransporter.class, ghostSlotHandler(GuiTransporter::getGhostSlots));
    }

    private static <T extends Screen> EmiDragDropHandler<T> ghostSlotHandler(Function<T, List<IFilter.GhostSlot>> slots) {
        return new EmiDragDropHandler.BoundsBased<>(screen -> {
            Map<Bounds, Consumer<EmiIngredient>> bounds = new HashMap<>();
            for (IFilter.GhostSlot slot : slots.apply(screen)) {
                var area = slot.getArea();
                bounds.put(new Bounds(area.getX(), area.getY(), area.getWidth(), area.getHeight()), ingredient -> {
                    if (ingredient.isEmpty()) return;
                    EmiStack stack = ingredient.getEmiStacks().get(0);
                    if (stack.getKey() instanceof Item item) {
                        slot.accept(new ItemStack(item));
                    }
                });
            }
            return bounds;
        });
    }

    private static void registerSubtypeComparisons(EmiRegistry registry) {
        List.of(ModuleTool.INFINITY_DRILL.get(), ModuleTool.INFINITY_SAW.get(), ModuleTool.INFINITY_HAMMER.get(), ModuleTool.INFINITY_TRIDENT.get(), ModuleTool.INFINITY_BACKPACK.get(), ModuleTool.INFINITY_LAUNCHER.get(), ModuleTool.INFINITY_NUKE.get())
                .forEach(item -> registry.setDefaultComparison(item, Comparison.compareComponents()));
        for (var addon : ModuleCore.RANGE_ADDONS) {
            registry.setDefaultComparison(addon.get(), Comparison.compareComponents());
        }
        List.of(ModuleCore.EFFICIENCY_ADDON_1.get(), ModuleCore.EFFICIENCY_ADDON_2.get(), ModuleCore.SPEED_ADDON_1.get(), ModuleCore.SPEED_ADDON_2.get(), ModuleCore.PROCESSING_ADDON_1.get())
                .forEach(item -> registry.setDefaultComparison(item, Comparison.compareComponents()));
    }
}

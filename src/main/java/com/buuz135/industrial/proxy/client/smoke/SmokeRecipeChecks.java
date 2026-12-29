package com.buuz135.industrial.proxy.client.smoke;

import com.buuz135.industrial.IndustrialForegoing;
import com.buuz135.industrial.module.ModuleAgricultureHusbandry;
import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.module.ModuleGenerator;
import com.buuz135.industrial.module.ModuleMisc;
import com.buuz135.industrial.module.ModuleResourceProduction;
import com.buuz135.industrial.proxy.client.LaserLensTooltip;
import com.buuz135.industrial.proxy.client.MachineRecipes;
import com.buuz135.industrial.proxy.client.RecipeProgressBar;
import com.buuz135.industrial.recipe.LaserDrillFluidRecipe;
import com.buuz135.industrial.recipe.LaserDrillOreRecipe;
import com.buuz135.industrial.utils.Reference;
import com.hrznstudio.titanium.api.IFactory;
import com.hrznstudio.titanium.api.client.IScreenAddon;
import com.hrznstudio.titanium.block.tile.ActiveTile;
import com.hrznstudio.titanium.client.screen.addon.ProgressBarScreenAddon;
import com.hrznstudio.titanium.client.screen.container.BasicContainerScreen;
import com.hrznstudio.titanium.module.BlockWithTile;
import com.hrznstudio.titanium.util.TagUtil;
import dev.xhyrom.graft.fluid.crafting.SizedFluidIngredient;
import dev.xhyrom.graft.item.crafting.SizedIngredient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.material.Fluids;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/** Development smoke-test hook: exercises lens previews and recipe shortcuts in the running client. */
public final class SmokeRecipeChecks {

    private static final String HINT = "Click to view recipes";

    private SmokeRecipeChecks() {
    }

    static ItemStack lens(DyeColor color) {
        return new ItemStack(ModuleCore.LASER_LENS[color.getId()].get());
    }

    static void run() {
        try {
            runLensCheck();
        } catch (Throwable t) {
            IndustrialForegoing.LOGGER.info("Smoke lens preview failed", t);
        }
        try {
            runMachineCheck();
        } catch (Throwable t) {
            IndustrialForegoing.LOGGER.info("Smoke machine recipes failed", t);
        }
    }

    private static List<String> tooltip(ItemStack stack) {
        var client = Minecraft.getInstance();
        return stack.getTooltipLines(Item.TooltipContext.of(client.level), client.player, TooltipFlag.NORMAL)
                .stream().map(Component::getString).toList();
    }

    private static void runLensCheck() {
        var orange = tooltip(lens(DyeColor.ORANGE));
        boolean ore = orange.contains("Boosts: Raw Copper")
                && tooltip(lens(DyeColor.LIGHT_BLUE)).contains("Boosts: Diamond Ore");
        boolean fluid = orange.contains("Required for: Lava")
                && tooltip(lens(DyeColor.PURPLE)).contains("Required for: Ether Gas");
        boolean control = tooltip(new ItemStack(Items.GLASS)).stream()
                .noneMatch(line -> line.startsWith("Boosts:") || line.startsWith("Required for:"));
        IndustrialForegoing.LOGGER.info("Smoke lens preview: ore={} fluid={} control={} orange={}", ore, fluid, control, orange);

        var missing = SizedIngredient.of(TagUtil.getItemTag(ResourceLocation.fromNamespaceAndPath("c", "raw_materials/missing")), 1);
        boolean empty = preview(missing).isEmpty();
        boolean duplicate = preview(item(Items.RAW_IRON), item(Items.RAW_COPPER), item(Items.RAW_IRON), missing)
                .equals(List.of("Boosts: Raw Copper, Raw Iron"));
        boolean capped = preview(item(Items.RAW_IRON), item(Items.COAL), item(Items.RAW_GOLD), item(Items.EMERALD), item(Items.DIAMOND))
                .equals(List.of("Boosts: Coal, Diamond, Emerald and 2 more"));
        boolean preferred = preview(new SizedIngredient(Ingredient.of(ModuleCore.PLASTIC.get(), Items.RAW_GOLD), 1))
                .equals(List.of("Boosts: Raw Gold"));
        boolean otherLens = LaserLensTooltip.lines(lens(DyeColor.PINK), List.of(new LaserDrillOreRecipe(item(Items.COAL), DyeColor.ORANGE.getId())),
                List.of(new LaserDrillFluidRecipe(SizedFluidIngredient.of(Fluids.LAVA, 1), DyeColor.ORANGE.getId()))).isEmpty();

        var recipes = Minecraft.getInstance().level.getRecipeManager();
        var loaded = List.copyOf(recipes.getRecipes());
        List<String> reloaded;
        try {
            recipes.replaceRecipes(loaded.stream().filter(holder -> holder.value().getType() != ModuleCore.LASER_DRILL_FLUID_TYPE.get()).toList());
            reloaded = tooltip(lens(DyeColor.ORANGE));
        } finally {
            recipes.replaceRecipes(loaded);
        }
        boolean reload = reloaded.contains("Boosts: Raw Copper") && !reloaded.contains("Required for: Lava")
                && tooltip(lens(DyeColor.ORANGE)).contains("Required for: Lava");
        IndustrialForegoing.LOGGER.info("Smoke lens cases: empty={} duplicate={} capped={} preferred={} otherLens={} reload={}",
                empty, duplicate, capped, preferred, otherLens, reload);
    }

    private static SizedIngredient item(ItemLike item) {
        return SizedIngredient.of(item, 1);
    }

    private static List<String> preview(SizedIngredient... outputs) {
        var ores = Stream.of(outputs).map(output -> new LaserDrillOreRecipe(output, DyeColor.ORANGE.getId())).toList();
        return LaserLensTooltip.lines(lens(DyeColor.ORANGE), ores, List.of()).stream().map(Component::getString).toList();
    }

    private static Set<Block> supportedMachines() {
        Set<Block> machines = new LinkedHashSet<>();
        Stream.of(ModuleCore.DISSOLUTION_CHAMBER, ModuleCore.FLUID_EXTRACTOR, ModuleCore.LATEX_PROCESSING, ModuleGenerator.BIOREACTOR,
                ModuleGenerator.PITIFUL_GENERATOR, ModuleGenerator.BIOFUEL_GENERATOR,
                ModuleResourceProduction.ORE_LASER_BASE, ModuleResourceProduction.FLUID_LASER_BASE, ModuleResourceProduction.LASER_DRILL,
                ModuleResourceProduction.WASHING_FACTORY, ModuleResourceProduction.FERMENTATION_STATION, ModuleResourceProduction.FLUID_SIEVING_MACHINE,
                ModuleResourceProduction.MATERIAL_STONEWORK_FACTORY, ModuleResourceProduction.RESOURCEFUL_FURNACE, ModuleResourceProduction.POTION_BREWER,
                ModuleResourceProduction.DYE_MIXER, ModuleResourceProduction.SLUDGE_REFINER, ModuleResourceProduction.SPORES_RECREATOR,
                ModuleResourceProduction.WATER_CONDENSATOR, ModuleMisc.ENCHANTMENT_APPLICATOR, ModuleAgricultureHusbandry.SEWAGE_COMPOSTER,
                ModuleAgricultureHusbandry.MOB_CRUSHER, ModuleAgricultureHusbandry.SLAUGHTER_FACTORY, ModuleAgricultureHusbandry.ANIMAL_RANCHER,
                ModuleAgricultureHusbandry.SEWER, ModuleAgricultureHusbandry.PLANT_GATHERER).map(BlockWithTile::getBlock).forEach(machines::add);
        ModuleGenerator.MYCELIAL_GENERATORS.stream().map(BlockWithTile::getBlock).forEach(machines::add);
        return machines;
    }

    private static List<IScreenAddon> progressBars(Block block) {
        if (!(block instanceof EntityBlock entityBlock)
                || !(entityBlock.newBlockEntity(BlockPos.ZERO, block.defaultBlockState()) instanceof ActiveTile<?> tile)) return List.of();
        tile.setLevel(Minecraft.getInstance().level);
        List<IScreenAddon> bars = new ArrayList<>();
        for (IFactory<? extends IScreenAddon> factory : tile.getScreenAddons()) {
            if (factory.create() instanceof ProgressBarScreenAddon<?> bar) bars.add(bar);
        }
        return bars;
    }

    private static long shortcuts(Block block) {
        return progressBars(block).stream().filter(RecipeProgressBar.class::isInstance).count();
    }

    private static String viewer() {
        var screen = Minecraft.getInstance().screen;
        String name = screen == null ? "" : screen.getClass().getName();
        return name.startsWith("dev.emi.emi.") ? "emi" : name.startsWith("mezz.jei.") ? "jei" : "none";
    }

    /** Points the cursor at the open machine's work bar so the next screenshot shows its tooltip. */
    public static void hoverWorkBar() {
        if (!(Minecraft.getInstance().screen instanceof BasicContainerScreen<?> machine)) return;
        machine.getAddons().stream().filter(RecipeProgressBar.class::isInstance).map(RecipeProgressBar.class::cast).findFirst()
                .ifPresent(bar -> moveCursor(machine.getX() + bar.getPosX() + bar.getXSize() / 2.0, machine.getY() + bar.getPosY() + bar.getYSize() / 2.0));
    }

    /** Puts an orange lens in the selected hotbar slot and points the cursor at it. */
    public static void hoverLens() {
        var client = Minecraft.getInstance();
        if (!(client.screen instanceof BasicContainerScreen<?> machine)) return;
        var inventory = client.player.getInventory();
        inventory.setItem(inventory.selected, lens(DyeColor.ORANGE));
        machine.getMenu().slots.stream().filter(slot -> slot.container == inventory && slot.getContainerSlot() == inventory.selected).findFirst()
                .ifPresent(slot -> moveCursor(machine.getX() + slot.x + 8, machine.getY() + slot.y + 8));
    }

    private static void moveCursor(double x, double y) {
        // GLFW ignores cursor moves while another window has focus, so set the tracked position directly.
        var window = Minecraft.getInstance().getWindow();
        try {
            setMouse("xpos", x * window.getScreenWidth() / window.getGuiScaledWidth());
            setMouse("ypos", y * window.getScreenHeight() / window.getGuiScaledHeight());
        } catch (ReflectiveOperationException e) {
            IndustrialForegoing.LOGGER.info("Smoke cursor move failed: {}", e.toString());
        }
    }

    private static void setMouse(String name, double value) throws ReflectiveOperationException {
        var field = MouseHandler.class.getDeclaredField(name);
        field.setAccessible(true);
        field.setDouble(Minecraft.getInstance().mouseHandler, value);
    }

    private static void runMachineCheck() {
        var client = Minecraft.getInstance();
        if (!(client.screen instanceof BasicContainerScreen<?> machine)) {
            IndustrialForegoing.LOGGER.info("Smoke machine recipes: no machine screen");
            return;
        }
        var bar = (ProgressBarScreenAddon<?>) machine.getAddons().stream().filter(RecipeProgressBar.class::isInstance).findFirst().orElse(null);
        boolean hint = false;
        boolean outside = false;
        boolean rightClick = false;
        boolean returned = false;
        String opened = "none";
        if (bar != null) {
            var lines = bar.getTooltipLines().stream().map(Component::getString).toList();
            hint = lines.contains(HINT);
            double x = machine.getX() + bar.getPosX() + bar.getXSize() / 2.0;
            double y = machine.getY() + bar.getPosY() + bar.getYSize() / 2.0;
            machine.mouseClicked(machine.getX() + bar.getPosX() - 3, y, GLFW.GLFW_MOUSE_BUTTON_LEFT);
            outside = client.screen == machine;
            machine.mouseClicked(x, y, GLFW.GLFW_MOUSE_BUTTON_RIGHT);
            rightClick = client.screen == machine;
            machine.mouseClicked(x, y, GLFW.GLFW_MOUSE_BUTTON_LEFT);
            opened = viewer();
            if (client.screen != machine) client.screen.onClose();
            returned = client.screen == machine;
        }

        var supported = supportedMachines();
        List<String> broken = new ArrayList<>();
        List<String> empty = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            var id = BuiltInRegistries.BLOCK.getKey(block);
            if (!Reference.MOD_ID.equals(id.getNamespace())) continue;
            Runnable recipes = MachineRecipes.find(block);
            if (!supported.contains(block)) {
                if (recipes != null) broken.add(id.getPath() + ":unexpected");
                continue;
            }
            if (shortcuts(block) != 1) broken.add(id.getPath() + ":bar");
            if (recipes == null) {
                empty.add(id.getPath());
                continue;
            }
            recipes.run();
            if (viewer().equals("none")) broken.add(id.getPath() + ":closed");
            else client.screen.onClose();
            if (client.screen != machine) broken.add(id.getPath() + ":return");
        }
        int dyeBars = progressBars(ModuleResourceProduction.DYE_MIXER.getBlock()).size();
        int brewerBars = progressBars(ModuleResourceProduction.POTION_BREWER.getBlock()).size();
        IndustrialForegoing.LOGGER.info("Smoke machine recipes: bar={} hint={} outside={} rightClick={} opened={} returned={} empty={} dyeBars={} brewerBars={} broken={}",
                bar != null, hint, outside, rightClick, opened, returned, empty.size() == supported.size() ? "all" : empty, dyeBars, brewerBars, broken);
    }
}

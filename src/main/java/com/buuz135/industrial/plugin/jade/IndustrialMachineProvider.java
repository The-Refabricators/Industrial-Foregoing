package com.buuz135.industrial.plugin.jade;

import com.buuz135.industrial.block.resourceproduction.tile.FluidLaserBaseTile;
import com.buuz135.industrial.block.resourceproduction.tile.OreLaserBaseTile;
import com.buuz135.industrial.utils.Reference;
import com.hrznstudio.titanium.block.tile.GeneratorTile;
import com.hrznstudio.titanium.block.tile.PoweredTile;
import com.hrznstudio.titanium.component.progress.ProgressBarComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElement;
import snownee.jade.api.ui.IElementHelper;
import snownee.jade.api.ui.ProgressStyle;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Syncs live machine progress bars, active generator output and laser mining depth to Jade.
 * Energy and fluid tanks are left to Jade's built-in universal storage bars.
 */
public final class IndustrialMachineProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    public static final IndustrialMachineProvider INSTANCE = new IndustrialMachineProvider();
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "machine");

    private static final String DATA_KEY = "IFMachine";
    private static final String KEY_GENERATING = "Generating";
    private static final String KEY_DEPTH = "MiningDepth";
    private static final String KEY_PROGRESS_BARS = "ProgressBars";
    private static final String KEY_INDEX = "Index";
    private static final String KEY_PROGRESS = "Progress";
    private static final String KEY_MAX = "Max";
    private static final String KEY_COLOR = "Color";
    private static final String KEY_DECREASING = "Decreasing";

    // Bars shorter than Jade's 5-tick (250ms) poll interval (e.g. Biofuel Generator's 4-tick burn) only flicker.
    private static final int MIN_DISPLAY_MAX_PROGRESS = 5;

    private static final int DEFAULT_PRIMARY_COLOR = 0xFF3A9D5D;
    private static final int DEFAULT_SECONDARY_COLOR = 0xFF266E3F;
    private static final int DARK_PRIMARY_COLOR = 0xFF55606E;
    private static final int DARK_SECONDARY_COLOR = 0xFF3A424D;

    private IndustrialMachineProvider() {
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public int getDefaultPriority() {
        return 1050;
    }

    @Override
    public boolean shouldRequestData(BlockAccessor accessor) {
        return accessor.getBlockEntity() instanceof PoweredTile<?> && isIndustrialBlock(accessor);
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof PoweredTile<?> tile)) return;
        if (!isIndustrialBlock(accessor)) return;
        CompoundTag machine = writeServerData(tile);
        if (!machine.isEmpty()) {
            data.put(DATA_KEY, machine);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!isIndustrialBlock(accessor)) return;
        CompoundTag serverData = accessor.getServerData();
        if (!serverData.contains(DATA_KEY, Tag.TAG_COMPOUND)) return;
        appendFromServerData(tooltip, serverData.getCompound(DATA_KEY), accessor.showDetails());
    }

    public static CompoundTag writeServerData(PoweredTile<?> tile) {
        CompoundTag tag = new CompoundTag();
        if (tile instanceof GeneratorTile<?> generator) {
            int rate = generator.getEnergyProducedEveryTick();
            if (rate > 0 && generator.getProgressBarComponent().getProgress() > 0) {
                tag.putInt(KEY_GENERATING, rate);
            }
        }
        if (tile instanceof OreLaserBaseTile oreLaser) {
            tag.putInt(KEY_DEPTH, oreLaser.getMiningDepth());
        } else if (tile instanceof FluidLaserBaseTile fluidLaser) {
            tag.putInt(KEY_DEPTH, fluidLaser.getMiningDepth());
        }
        ListTag bars = new ListTag();
        List<ProgressBarComponent<?>> progressBars = progressBars(tile);
        for (int i = 0; i < progressBars.size(); i++) {
            ProgressBarComponent<?> bar = progressBars.get(i);
            int max = bar.getMaxProgress();
            int progress = bar.getProgress();
            if (max <= MIN_DISPLAY_MAX_PROGRESS || progress <= 0) continue;
            CompoundTag entry = new CompoundTag();
            entry.putInt(KEY_INDEX, i);
            entry.putInt(KEY_PROGRESS, Math.min(progress, max));
            entry.putInt(KEY_MAX, max);
            DyeColor color = bar.getColor();
            entry.putInt(KEY_COLOR, color == null ? DyeColor.WHITE.getId() : color.getId());
            entry.putBoolean(KEY_DECREASING, !bar.getIncreaseType());
            bars.add(entry);
        }
        if (!bars.isEmpty()) {
            tag.put(KEY_PROGRESS_BARS, bars);
        }
        return tag;
    }

    public static void appendFromServerData(ITooltip tooltip, CompoundTag machine, boolean showDetails) {
        if (machine.contains(KEY_PROGRESS_BARS, Tag.TAG_LIST)) {
            ClientBars.append(tooltip, machine.getList(KEY_PROGRESS_BARS, Tag.TAG_COMPOUND), showDetails);
        }
        if (machine.contains(KEY_GENERATING, Tag.TAG_INT)) {
            tooltip.add(Component.translatable("tooltip.industrialforegoing.jade.generating",
                    format(machine.getInt(KEY_GENERATING))));
        }
        if (machine.contains(KEY_DEPTH, Tag.TAG_INT)) {
            tooltip.add(Component.translatable("tooltip.industrialforegoing.jade.depth",
                    machine.getInt(KEY_DEPTH)));
        }
    }

    private static boolean isIndustrialBlock(BlockAccessor accessor) {
        return Reference.MOD_ID.equals(BuiltInRegistries.BLOCK.getKey(accessor.getBlock()).getNamespace());
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static List<ProgressBarComponent<?>> progressBars(PoweredTile<?> tile) {
        return (List) tile.getProgressBars();
    }

    private static String format(long value) {
        return NumberFormat.getIntegerInstance(Locale.ROOT).format(value);
    }

    /** Isolated so dedicated servers never touch Jade UI element classes that reference client rendering types. */
    private static final class ClientBars {

        private static void append(ITooltip tooltip, ListTag bars, boolean showDetails) {
            IElementHelper helper = IElementHelper.get();
            for (int i = 0; i < bars.size(); i++) {
                CompoundTag entry = bars.getCompound(i);
                int max = entry.getInt(KEY_MAX);
                if (max <= 0) continue;
                int progress = Math.max(0, Math.min(entry.getInt(KEY_PROGRESS), max));
                float ratio = (float) progress / (float) max;
                int percent = Math.round(ratio * 100.0f);
                Component label = (showDetails
                        ? Component.translatable("tooltip.industrialforegoing.jade.progress_detailed",
                                format(progress), format(max), percent + "%")
                        : Component.translatable("tooltip.industrialforegoing.jade.progress", percent + "%"))
                        .withStyle(ChatFormatting.WHITE);
                int[] colors = barColors(DyeColor.byId(entry.getInt(KEY_COLOR)));
                ProgressStyle style = helper.progressStyle().color(colors[0], colors[1]);
                boolean decreasing = entry.getBoolean(KEY_DECREASING);
                int barIndex = entry.getInt(KEY_INDEX);
                IElement element = helper.progress(ratio, label, style, BoxStyle.getNestedBox(), decreasing)
                        .tag(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "progress_" + barIndex));
                tooltip.add(element);
            }
        }

        private static int[] barColors(DyeColor dyeColor) {
            if (dyeColor == null || dyeColor == DyeColor.WHITE) {
                return new int[]{DEFAULT_PRIMARY_COLOR, DEFAULT_SECONDARY_COLOR};
            }
            if (dyeColor == DyeColor.BLACK || dyeColor == DyeColor.GRAY) {
                return new int[]{DARK_PRIMARY_COLOR, DARK_SECONDARY_COLOR};
            }
            int rgb = dyeColor.getTextureDiffuseColor();
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            int max = Math.max(r, Math.max(g, b));
            float scale = max > 172 ? 172.0f / max : (max > 0 && max < 110 ? 120.0f / max : 1.0f);
            int primary = argb(r * scale, g * scale, b * scale);
            int secondary = argb(r * scale * 0.68f, g * scale * 0.68f, b * scale * 0.68f);
            return new int[]{primary, secondary};
        }

        private static int argb(float r, float g, float b) {
            int ri = Math.max(0, Math.min(255, Math.round(r)));
            int gi = Math.max(0, Math.min(255, Math.round(g)));
            int bi = Math.max(0, Math.min(255, Math.round(b)));
            return 0xFF000000 | (ri << 16) | (gi << 8) | bi;
        }
    }
}

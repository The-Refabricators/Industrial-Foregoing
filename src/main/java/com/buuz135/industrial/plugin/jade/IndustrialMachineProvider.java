package com.buuz135.industrial.plugin.jade;

import com.buuz135.industrial.block.resourceproduction.tile.FluidLaserBaseTile;
import com.buuz135.industrial.block.resourceproduction.tile.OreLaserBaseTile;
import com.buuz135.industrial.utils.Reference;
import com.hrznstudio.titanium.block.tile.GeneratorTile;
import com.hrznstudio.titanium.block.tile.PoweredTile;
import com.hrznstudio.titanium.component.fluid.FluidTankComponent;
import com.hrznstudio.titanium.component.progress.ProgressBarComponent;
import dev.xhyrom.graft.fluid.FluidBridge;
import dev.xhyrom.graft.fluid.FluidStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Shows live energy, fluids, progress bars and generator rates for Industrial Foregoing machines in Jade. */
public final class IndustrialMachineProvider implements IBlockComponentProvider {

    public static final IndustrialMachineProvider INSTANCE = new IndustrialMachineProvider();
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "machine");

    private IndustrialMachineProvider() {
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockEntity blockEntity = accessor.getBlockEntity();
        if (!(blockEntity instanceof PoweredTile<?> tile)) return;
        if (!Reference.MOD_ID.equals(BuiltInRegistries.BLOCK.getKey(accessor.getBlock()).getNamespace())) return;
        for (Component line : lines(tile)) {
            tooltip.add(line);
        }
    }

    public static List<Component> lines(PoweredTile<?> tile) {
        List<Component> lines = new ArrayList<>();
        long stored = tile.getEnergyStorage().getEnergyStored();
        long max = tile.getEnergyStorage().getMaxEnergyStored();
        if (max > 0) {
            lines.add(Component.translatable("tooltip.industrialforegoing.jade.energy", format(stored), format(max), stored * 100L / max + "%"));
        }
        if (tile instanceof GeneratorTile<?> generator) {
            lines.add(Component.translatable("tooltip.industrialforegoing.jade.generating", format(generator.getEnergyProducedEveryTick())));
        }
        if (tile instanceof OreLaserBaseTile oreLaser) {
            lines.add(Component.translatable("tooltip.industrialforegoing.jade.depth", oreLaser.getMiningDepth()));
        } else if (tile instanceof FluidLaserBaseTile fluidLaser) {
            lines.add(Component.translatable("tooltip.industrialforegoing.jade.depth", fluidLaser.getMiningDepth()));
        }
        if (tile.getMultiTankComponent() != null) {
            for (FluidTankComponent<?> tank : tile.getMultiTankComponent().getTanks()) {
                if (tank.getCapacity() <= 0 || tank.getFluidAmount() <= 0) continue;
                FluidStack fluid = tank.getFluid();
                lines.add(Component.translatable("tooltip.industrialforegoing.jade.fluid",
                        net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes.getName(FluidBridge.toVariant(fluid)),
                        format(tank.getFluidAmount()), format(tank.getCapacity())));
            }
        }
        for (ProgressBarComponent<?> bar : progressBars(tile)) {
            if (bar.getMaxProgress() <= 0 || bar.getProgress() <= 0) continue;
            int progress = Math.min(bar.getProgress(), bar.getMaxProgress());
            lines.add(Component.translatable("tooltip.industrialforegoing.jade.progress",
                    format(progress), format(bar.getMaxProgress()), progress * 100L / bar.getMaxProgress() + "%"));
        }
        return lines;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static List<ProgressBarComponent<?>> progressBars(PoweredTile<?> tile) {
        return (List) tile.getProgressBars();
    }

    private static String format(long value) {
        return NumberFormat.getIntegerInstance(Locale.ROOT).format(value);
    }
}

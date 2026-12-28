package dev.xhyrom.graft.fluid;

import dev.xhyrom.graft.registry.NeoForgeMod;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Fluid types for vanilla and foreign Fabric fluids that do not register a NeoForge type. */
public final class FluidTypes {
    private static final Map<Fluid, FluidType> FOREIGN = new ConcurrentHashMap<>();

    private FluidTypes() {}

    public static FluidType get(Fluid fluid) {
        if (fluid == Fluids.EMPTY) return NeoForgeMod.EMPTY_TYPE.value();
        if (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER) return NeoForgeMod.WATER_TYPE.value();
        if (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA) return NeoForgeMod.LAVA_TYPE.value();
        Fluid source = fluid instanceof FlowingFluid flowing ? flowing.getSource() : fluid;
        return FOREIGN.computeIfAbsent(source, ForeignFluidType::new);
    }

    private static final class ForeignFluidType extends FluidType {
        private final FluidVariant variant;

        private ForeignFluidType(Fluid fluid) {
            this(FluidVariant.of(fluid));
        }

        private ForeignFluidType(FluidVariant variant) {
            super(Properties.create()
                    .descriptionId(variant.getFluid().defaultFluidState().createLegacyBlock().getBlock().getDescriptionId())
                    .lightLevel(FluidVariantAttributes.getLuminance(variant))
                    .temperature(FluidVariantAttributes.getTemperature(variant))
                    .viscosity(FluidVariantAttributes.getViscosity(variant, null))
                    .density(FluidVariantAttributes.isLighterThanAir(variant) ? -1000 : 1000));
            this.variant = variant;
        }

        @Override
        public Component getDescription() {
            return FluidVariantAttributes.getName(this.variant);
        }

        @Override
        public Component getDescription(FluidStack stack) {
            return FluidVariantAttributes.getName(FluidVariant.of(stack.getFluid(), stack.getComponentsPatch()));
        }
    }
}

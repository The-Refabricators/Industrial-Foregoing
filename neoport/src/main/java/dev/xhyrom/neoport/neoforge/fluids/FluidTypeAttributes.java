package dev.xhyrom.neoport.neoforge.fluids;

import dev.xhyrom.neoport.neoforge.common.NeoForgeMod;
import dev.xhyrom.neoport.neoforge.common.SoundActions;
import dev.xhyrom.neoport.neoforge.registries.NeoForgeRegistries;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributeHandler;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/** Exposes NeoForge {@link FluidType} metadata to Fabric's transfer API and recipe viewers such as Jade or EMI. */
public final class FluidTypeAttributes {
    private FluidTypeAttributes() {}

    public static void registerAll() {
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            FluidType type = fluid.getFluidType();
            if (type == null || NeoForgeRegistries.FLUID_TYPES.getKey(type) == null) continue;
            if (NeoForgeMod.EMPTY_TYPE.isBound() && type == NeoForgeMod.EMPTY_TYPE.value()) continue;
            if (NeoForgeMod.WATER_TYPE.isBound() && type == NeoForgeMod.WATER_TYPE.value()) continue;
            if (NeoForgeMod.LAVA_TYPE.isBound() && type == NeoForgeMod.LAVA_TYPE.value()) continue;
            FluidVariantAttributes.register(fluid, new Handler(type));
        }
    }

    private static final class Handler implements FluidVariantAttributeHandler {
        private final FluidType type;

        private Handler(FluidType type) {
            this.type = type;
        }

        @Override
        public Component getName(FluidVariant variant) {
            if (variant.isBlank()) return type.getDescription();
            FluidStack stack = new FluidStack(variant.getFluid().builtInRegistryHolder(), 1, variant.getComponents());
            return type.getDescription(stack);
        }

        @Override
        public int getLuminance(FluidVariant variant) {
            return type.getLightLevel();
        }

        @Override
        public int getTemperature(FluidVariant variant) {
            return type.getTemperature();
        }

        @Override
        public int getViscosity(FluidVariant variant, @Nullable Level world) {
            return type.getViscosity();
        }

        @Override
        public boolean isLighterThanAir(FluidVariant variant) {
            return type.isLighterThanAir();
        }

        @Override
        public Optional<SoundEvent> getFillSound(FluidVariant variant) {
            return Optional.ofNullable(type.getSound(SoundActions.BUCKET_FILL));
        }

        @Override
        public Optional<SoundEvent> getEmptySound(FluidVariant variant) {
            return Optional.ofNullable(type.getSound(SoundActions.BUCKET_EMPTY));
        }
    }
}

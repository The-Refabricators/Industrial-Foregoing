package dev.xhyrom.graft.fluid;

import dev.xhyrom.graft.registry.DeferredHolder;
import dev.xhyrom.graft.registry.NeoForgeMod;
import dev.xhyrom.graft.registry.NeoForgeRegistries;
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
            if (isVanillaType(type)) continue;
            FluidVariantAttributes.register(fluid, new Handler(type));
        }
    }

    private static boolean isVanillaType(FluidType type) {
        return isBound(NeoForgeMod.EMPTY_TYPE, type) || isBound(NeoForgeMod.WATER_TYPE, type) || isBound(NeoForgeMod.LAVA_TYPE, type);
    }

    private static boolean isBound(DeferredHolder<FluidType, FluidType> holder, FluidType type) {
        return holder.isBound() && holder.value() == type;
    }

    private static final class Handler implements FluidVariantAttributeHandler {
        private final FluidType type;

        private Handler(FluidType type) {
            this.type = type;
        }

        @Override
        public Component getName(FluidVariant variant) {
            if (variant.isBlank()) return this.type.getDescription();
            return this.type.getDescription(new FluidStack(variant.getFluid().builtInRegistryHolder(), 1, variant.getComponents()));
        }

        @Override
        public int getLuminance(FluidVariant variant) {
            return this.type.getLightLevel();
        }

        @Override
        public int getTemperature(FluidVariant variant) {
            return this.type.getTemperature();
        }

        @Override
        public int getViscosity(FluidVariant variant, @Nullable Level world) {
            return this.type.getViscosity();
        }

        @Override
        public boolean isLighterThanAir(FluidVariant variant) {
            return this.type.isLighterThanAir();
        }

        @Override
        public Optional<SoundEvent> getFillSound(FluidVariant variant) {
            return Optional.ofNullable(this.type.getSound(SoundActions.BUCKET_FILL));
        }

        @Override
        public Optional<SoundEvent> getEmptySound(FluidVariant variant) {
            return Optional.ofNullable(this.type.getSound(SoundActions.BUCKET_EMPTY));
        }
    }
}

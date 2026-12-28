package dev.xhyrom.graft.fluid;

import dev.xhyrom.graft.fluid.FluidType;
import dev.xhyrom.graft.registry.NeoForgeRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

/**
 * What an entity knows about the fluids with a registered {@link FluidType} it touches. Vanilla only moves entities in
 * fluids tagged as water or lava, NeoForge does it for every fluid type.
 */
public interface ModdedFluidContact {
    /** Returns the type of the deepest modded fluid the entity is in, or {@code null}. */
    @Nullable
    FluidType graft$getFluid();

    /** Returns how deep the entity is in {@link #graft$getFluid()}. */
    double graft$getFluidHeight();

    /** Returns the type of the modded fluid at the entity's eyes, or {@code null}. */
    @Nullable
    FluidType graft$getEyeFluid();

    /** Returns whether the entity is in a modded fluid it can swim in. */
    default boolean graft$isInSwimmableFluid() {
        FluidType type = this.graft$getFluid();
        return type != null && type.canSwim((Entity) this);
    }

    /** Returns whether the entity's eyes are in a modded fluid it can swim in. */
    default boolean graft$areEyesInSwimmableFluid() {
        FluidType type = this.graft$getEyeFluid();
        return type != null && type.canSwim((Entity) this);
    }

    static ModdedFluidContact of(Entity entity) {
        return (ModdedFluidContact) entity;
    }

    /** Returns the type of a fluid whose physics vanilla does not handle, or {@code null} for all other fluids. */
    @Nullable
    static FluidType typeOf(FluidState state) {
        if (state.isEmpty()) return null;
        Fluid fluid = state.getType();
        if (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER || fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA) return null;
        if (state.is(FluidTags.WATER) || state.is(FluidTags.LAVA)) return null;
        FluidType type = fluid.getFluidType();
        return NeoForgeRegistries.FLUID_TYPES.getKey(type) == null ? null : type;
    }
}

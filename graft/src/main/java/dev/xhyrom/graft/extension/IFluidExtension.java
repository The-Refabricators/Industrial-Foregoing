package dev.xhyrom.graft.extension;

import dev.xhyrom.graft.fluid.FluidType;
import dev.xhyrom.graft.fluid.FluidTypes;
import net.minecraft.world.level.material.Fluid;

public interface IFluidExtension {
    default FluidType getFluidType() {
        return FluidTypes.get((Fluid) this);
    }
}

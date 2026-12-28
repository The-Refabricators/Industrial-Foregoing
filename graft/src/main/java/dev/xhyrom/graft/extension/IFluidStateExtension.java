package dev.xhyrom.graft.extension;

import dev.xhyrom.graft.fluid.FluidType;
import net.minecraft.world.level.material.FluidState;

public interface IFluidStateExtension {
    default FluidType getFluidType() {
        return ((FluidState) this).getType().getFluidType();
    }
}

package dev.xhyrom.neoport.neoforge.common.extensions;

import dev.xhyrom.neoport.neoforge.fluids.FluidType;
import net.minecraft.world.level.material.FluidState;

public interface IFluidStateExtension {
    default FluidType getFluidType() {
        return ((FluidState) this).getType().getFluidType();
    }
}

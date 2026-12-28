package dev.xhyrom.neoport.neoforge.common.extensions;

import dev.xhyrom.neoport.neoforge.fluids.FluidType;
import dev.xhyrom.neoport.neoforge.fluids.FluidTypes;
import net.minecraft.world.level.material.Fluid;

public interface IFluidExtension {
    default FluidType getFluidType() {
        return FluidTypes.get((Fluid) this);
    }
}

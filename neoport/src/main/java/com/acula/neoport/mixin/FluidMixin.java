package com.acula.neoport.mixin;

import com.acula.neoport.neoforge.common.extensions.IFluidExtension;
import com.acula.neoport.neoforge.fluids.FluidType;
import com.acula.neoport.neoforge.fluids.FluidTypes;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Fluid.class)
public abstract class FluidMixin implements IFluidExtension {

    @Override
    public FluidType getFluidType() {
        return FluidTypes.get((Fluid) (Object) this);
    }
}

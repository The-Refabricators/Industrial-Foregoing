package dev.xhyrom.neoport.mixin;

import dev.xhyrom.neoport.neoforge.common.extensions.IFluidExtension;
import dev.xhyrom.neoport.neoforge.fluids.FluidType;
import dev.xhyrom.neoport.neoforge.fluids.FluidTypes;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Fluid.class)
public abstract class FluidMixin implements IFluidExtension {

    @Override
    public FluidType getFluidType() {
        return FluidTypes.get((Fluid) (Object) this);
    }
}

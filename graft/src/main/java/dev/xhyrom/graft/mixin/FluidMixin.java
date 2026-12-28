package dev.xhyrom.graft.mixin;

import dev.xhyrom.graft.extension.IFluidExtension;
import dev.xhyrom.graft.fluid.FluidType;
import dev.xhyrom.graft.fluid.FluidTypes;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Fluid.class)
public abstract class FluidMixin implements IFluidExtension {

    @Override
    public FluidType getFluidType() {
        return FluidTypes.get((Fluid) (Object) this);
    }
}

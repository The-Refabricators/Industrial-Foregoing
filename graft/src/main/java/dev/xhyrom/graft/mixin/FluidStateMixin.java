package dev.xhyrom.graft.mixin;

import dev.xhyrom.graft.extension.IFluidStateExtension;
import dev.xhyrom.graft.fluid.FluidType;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FluidState.class)
public abstract class FluidStateMixin implements IFluidStateExtension {

    @Override
    public FluidType getFluidType() {
        return ((FluidState) (Object) this).getType().getFluidType();
    }
}

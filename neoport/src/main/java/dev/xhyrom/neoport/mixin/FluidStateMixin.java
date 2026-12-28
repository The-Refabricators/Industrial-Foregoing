package dev.xhyrom.neoport.mixin;

import dev.xhyrom.neoport.neoforge.common.extensions.IFluidStateExtension;
import dev.xhyrom.neoport.neoforge.fluids.FluidType;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FluidState.class)
public abstract class FluidStateMixin implements IFluidStateExtension {

    @Override
    public FluidType getFluidType() {
        return ((FluidState) (Object) this).getType().getFluidType();
    }
}

package dev.xhyrom.neoport.mixin;

import dev.xhyrom.neoport.neoforge.capabilities.BlockCapability;
import dev.xhyrom.neoport.neoforge.common.extensions.ILevelExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Level.class)
public abstract class LevelMixin implements ILevelExtension {

    private Level neoport$self() {
        return (Level) (Object) this;
    }

    @Override
    public @Nullable <T, C> T getCapability(BlockCapability<T, C> cap, BlockPos pos, C context) {
        return cap.getCapability(neoport$self(), pos, context);
    }

    @Override
    public @Nullable <T, C> T getCapability(BlockCapability<T, C> cap, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity, C context) {
        return cap.getCapability(neoport$self(), pos, context);
    }

    @Override
    public @Nullable <T> T getCapability(BlockCapability<T, Void> cap, BlockPos pos) {
        return cap.getCapability(neoport$self(), pos, null);
    }

    @Override
    public void invalidateCapabilities(BlockPos pos) {
    }
}

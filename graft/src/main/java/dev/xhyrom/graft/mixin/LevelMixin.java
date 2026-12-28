package dev.xhyrom.graft.mixin;

import dev.xhyrom.graft.capability.BlockCapability;
import dev.xhyrom.graft.extension.ILevelExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Level.class)
public abstract class LevelMixin implements ILevelExtension {
    private Level graft$self() {
        return (Level) (Object) this;
    }

    @Override
    public @Nullable <T, C> T getCapability(BlockCapability<T, C> capability, BlockPos pos, C context) {
        return capability.getCapability(this.graft$self(), pos, context);
    }

    @Override
    public @Nullable <T, C> T getCapability(BlockCapability<T, C> capability, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity, C context) {
        return capability.getCapability(this.graft$self(), pos, context);
    }

    @Override
    public @Nullable <T> T getCapability(BlockCapability<T, Void> capability, BlockPos pos) {
        return capability.getCapability(this.graft$self(), pos, null);
    }

    @Override
    public void invalidateCapabilities(BlockPos pos) {}
}

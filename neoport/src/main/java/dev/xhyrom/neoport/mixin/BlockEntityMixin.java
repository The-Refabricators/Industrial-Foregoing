package dev.xhyrom.neoport.mixin;

import dev.xhyrom.neoport.neoforge.common.extensions.IBlockEntityExtension;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin implements IBlockEntityExtension {

    @Override
    public void invalidateCapabilities() {
    }

    @Override
    public void onLoad() {
    }
}

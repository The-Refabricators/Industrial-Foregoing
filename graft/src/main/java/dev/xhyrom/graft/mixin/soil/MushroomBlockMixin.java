package dev.xhyrom.graft.mixin.soil;

import dev.xhyrom.graft.extension.SoilChecks;

import dev.xhyrom.graft.extension.Soil;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MushroomBlock.class)
public abstract class MushroomBlockMixin {
    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void graft$askSoil(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockState soil = level.getBlockState(pos.below());
        if (soil.is(BlockTags.MUSHROOM_GROW_BLOCK)) return;
        SoilChecks.surviveOnBelow(state, level, pos, cir);
    }
}

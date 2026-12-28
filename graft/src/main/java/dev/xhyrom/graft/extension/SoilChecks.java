package dev.xhyrom.graft.extension;

import dev.xhyrom.graft.util.TriState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shared soil checks for the plant survival mixins. */
public final class SoilChecks {
    private SoilChecks() {}

    public static void surviveOnBelow(BlockState plant, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        apply(Soil.canSustainPlant(level, pos.below(), Direction.UP, plant), cir);
    }

    public static void apply(TriState decision, CallbackInfoReturnable<Boolean> cir) {
        if (!decision.isDefault()) cir.setReturnValue(decision.isTrue());
    }
}

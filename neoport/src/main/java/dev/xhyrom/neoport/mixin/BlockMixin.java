package dev.xhyrom.neoport.mixin;

import dev.xhyrom.neoport.neoforge.common.extensions.IBlockExtension;
import dev.xhyrom.neoport.neoforge.common.util.TriState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.BiConsumer;
import net.minecraft.util.RandomSource;

@Mixin(Block.class)
public abstract class BlockMixin implements IBlockExtension {

    private Block neoport$self() {
        return (Block) (Object) this;
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        return neoport$self().getCloneItemStack(level, pos, state);
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant) {
        return TriState.DEFAULT;
    }

    @Override
    public boolean onTreeGrow(BlockState state, LevelReader level, BiConsumer<BlockPos, BlockState> placeFunction, RandomSource randomSource, BlockPos pos, TreeConfiguration config) {
        return false;
    }
}

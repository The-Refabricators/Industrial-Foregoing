package dev.xhyrom.neoport.neoforge.common;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public interface IShearable {
    default boolean isShearable(@Nullable Player player, ItemStack stack, Level level, BlockPos pos) {
        return false;
    }

    default List<ItemStack> onSheared(@Nullable Player player, ItemStack stack, Level level, BlockPos pos) {
        return List.of();
    }
}

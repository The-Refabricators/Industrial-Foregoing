package dev.xhyrom.graft.event;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayDeque;
import java.util.IdentityHashMap;
import java.util.Map;

/** Calls {@code onLoad} of new block entities once their level ticks, when the level around them can be used. */
public final class BlockEntityLoadQueue {
    private final Map<Level, ArrayDeque<BlockEntity>> waiting = new IdentityHashMap<>();

    public void add(BlockEntity blockEntity, Level level) {
        this.waiting.computeIfAbsent(level, unused -> new ArrayDeque<>()).add(blockEntity);
    }

    public void load(Level level) {
        ArrayDeque<BlockEntity> queue = this.waiting.remove(level);
        if (queue == null) return;
        BlockEntity blockEntity;
        while ((blockEntity = queue.poll()) != null) {
            if (!blockEntity.isRemoved() && blockEntity.getLevel() == level) blockEntity.onLoad();
        }
    }

    public void clear() {
        this.waiting.clear();
    }
}

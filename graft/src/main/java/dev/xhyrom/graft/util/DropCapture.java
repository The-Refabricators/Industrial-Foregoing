package dev.xhyrom.graft.util;

import net.minecraft.world.entity.item.ItemEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Collects the item entities that some code drops, instead of adding them to the world. */
public final class DropCapture {
    private static final ThreadLocal<Deque<List<ItemEntity>>> STACK = ThreadLocal.withInitial(ArrayDeque::new);

    private DropCapture() {}

    public static List<ItemEntity> capture(Runnable code) {
        Deque<List<ItemEntity>> stack = STACK.get();
        List<ItemEntity> drops = new ArrayList<>();
        stack.push(drops);
        try {
            code.run();
        } finally {
            stack.pop();
            if (stack.isEmpty()) STACK.remove();
        }
        return drops;
    }

    /** The list that takes the drops at the moment, or null when they go to the world. */
    @Nullable
    public static List<ItemEntity> current() {
        Deque<List<ItemEntity>> stack = STACK.get();
        return stack.isEmpty() ? null : stack.peek();
    }
}

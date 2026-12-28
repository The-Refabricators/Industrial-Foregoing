package com.buuz135.industrial.item.infinity;

public enum InfinityToolAction {
    NONE(0),
    DRILL(1),
    SAW(2),
    HAMMER(3);

    private final int id;

    InfinityToolAction(int id) {
        this.id = id;
    }

    public int id() {
        return id;
    }

    public static InfinityToolAction byId(int id) {
        for (InfinityToolAction action : values()) {
            if (action.id == id) return action;
        }
        return null;
    }
}

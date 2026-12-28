/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.item;

import com.mojang.serialization.Codec;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ItemAbility {
    private static final Map<String, ItemAbility> ACTIONS = new ConcurrentHashMap<>();
    public static final Codec<ItemAbility> CODEC = Codec.STRING.xmap(ItemAbility::get, ItemAbility::name);

    private final String name;

    private ItemAbility(String name) {
        this.name = name;
    }

    public static Collection<ItemAbility> getActions() {
        return Collections.unmodifiableCollection(ACTIONS.values());
    }

    public static ItemAbility get(String name) {
        return ACTIONS.computeIfAbsent(name, ItemAbility::new);
    }

    public String name() {
        return this.name;
    }

    @Override
    public String toString() {
        return "ItemAbility[" + this.name + "]";
    }
}

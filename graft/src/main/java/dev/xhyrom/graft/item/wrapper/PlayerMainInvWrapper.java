/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.item.wrapper;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Exposes the player's main inventory without the armor and offhand slots. */
public class PlayerMainInvWrapper extends RangedWrapper {
    private final Inventory inventoryPlayer;

    public PlayerMainInvWrapper(Inventory inv) {
        super(new InvWrapper(inv), 0, inv.items.size());
        this.inventoryPlayer = inv;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        ItemStack remainder = super.insertItem(slot, stack, simulate);
        if (remainder.getCount() != stack.getCount()) {
            ItemStack inSlot = this.getStackInSlot(slot);
            if (!inSlot.isEmpty()) {
                if (this.inventoryPlayer.player.level().isClientSide) {
                    inSlot.setPopTime(5);
                } else if (this.inventoryPlayer.player instanceof ServerPlayer) {
                    this.inventoryPlayer.player.containerMenu.broadcastChanges();
                }
            }
        }
        return remainder;
    }

    public Inventory getInventoryPlayer() {
        return this.inventoryPlayer;
    }
}

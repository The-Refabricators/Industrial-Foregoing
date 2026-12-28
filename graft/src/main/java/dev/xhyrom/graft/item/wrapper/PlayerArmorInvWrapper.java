/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.item.wrapper;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class PlayerArmorInvWrapper extends RangedWrapper {
    private final Inventory inventoryPlayer;

    public PlayerArmorInvWrapper(Inventory inv) {
        super(new InvWrapper(inv), inv.items.size(), inv.items.size() + inv.armor.size());
        this.inventoryPlayer = inv;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        EquipmentSlot armorSlot = null;
        for (EquipmentSlot candidate : EquipmentSlot.values()) {
            if (candidate.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && candidate.getIndex() == slot) {
                armorSlot = candidate;
                break;
            }
        }
        if (armorSlot != null && slot < 4 && !stack.isEmpty() && this.inventoryPlayer.player.getEquipmentSlotForItem(stack) == armorSlot) {
            return super.insertItem(slot, stack, simulate);
        }
        return stack;
    }

    public Inventory getInventoryPlayer() {
        return this.inventoryPlayer;
    }
}

/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.item;

import dev.xhyrom.graft.item.wrapper.PlayerMainInvWrapper;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class ItemHandlerHelper {
    public static ItemStack insertItem(IItemHandler destination, ItemStack stack, boolean simulate) {
        if (destination == null || stack.isEmpty()) return stack;
        int slots = destination.getSlots();
        for (int slot = 0; slot < slots && !stack.isEmpty(); slot++) {
            stack = destination.insertItem(slot, stack, simulate);
        }
        return stack;
    }

    /** Inserts into existing stacks first, then into empty slots, like a player picking the stack up. */
    public static ItemStack insertItemStacked(IItemHandler inventory, ItemStack stack, boolean simulate) {
        if (inventory == null || stack.isEmpty()) return stack;
        if (!stack.isStackable()) return insertItem(inventory, stack, simulate);

        int slots = inventory.getSlots();
        for (int slot = 0; slot < slots && !stack.isEmpty(); slot++) {
            if (ItemStack.isSameItemSameComponents(inventory.getStackInSlot(slot), stack)) {
                stack = inventory.insertItem(slot, stack, simulate);
            }
        }
        for (int slot = 0; slot < slots && !stack.isEmpty(); slot++) {
            if (inventory.getStackInSlot(slot).isEmpty()) {
                stack = inventory.insertItem(slot, stack, simulate);
            }
        }
        return stack;
    }

    public static void giveItemToPlayer(Player player, ItemStack stack) {
        giveItemToPlayer(player, stack, -1);
    }

    /** Inserts the stack into the player's inventory, or drops it at the player's position. */
    public static void giveItemToPlayer(Player player, ItemStack stack, int preferredSlot) {
        if (stack.isEmpty()) return;
        IItemHandler inventory = new PlayerMainInvWrapper(player.getInventory());
        Level level = player.level();
        ItemStack remainder = stack;
        if (preferredSlot >= 0 && preferredSlot < inventory.getSlots()) {
            remainder = inventory.insertItem(preferredSlot, stack, false);
        }
        if (!remainder.isEmpty()) remainder = insertItemStacked(inventory, remainder, false);

        if (remainder.isEmpty() || remainder.getCount() != stack.getCount()) {
            level.playSound(null, player.getX(), player.getY() + 0.5, player.getZ(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, ((level.random.nextFloat() - level.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
        }
        if (!remainder.isEmpty() && !level.isClientSide) {
            ItemEntity entity = new ItemEntity(level, player.getX(), player.getY() + 0.5, player.getZ(), remainder);
            entity.setPickUpDelay(40);
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(0, 1, 0));
            level.addFreshEntity(entity);
        }
    }

    /** Calculates the comparator output for how full the inventory is, in the range [0, 15]. */
    public static int calcRedstoneFromInventory(@Nullable IItemHandler inventory) {
        if (inventory == null) return 0;
        int itemsFound = 0;
        float proportion = 0.0F;
        int slots = inventory.getSlots();
        for (int slot = 0; slot < slots; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            proportion += (float) stack.getCount() / (float) Math.min(inventory.getSlotLimit(slot), stack.getMaxStackSize());
            itemsFound++;
        }
        if (slots == 0) return 0;
        proportion /= (float) slots;
        return Mth.floor(proportion * 14.0F) + (itemsFound > 0 ? 1 : 0);
    }
}

package dev.xhyrom.graft.capability.transfer;

/** Lets an item handler map its slots onto shared owners, so pending slot changes stay shared across wrappers. */
public interface SlotMapped {
    Object slotOwner(int slot);

    int ownerSlot(int slot);
}

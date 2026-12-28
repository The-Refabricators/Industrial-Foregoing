package dev.xhyrom.graft.capability;

import dev.xhyrom.graft.event.Event;
import dev.xhyrom.graft.energy.EnergyBridge;
import dev.xhyrom.graft.fluid.FluidBridge;
import dev.xhyrom.graft.item.ItemBridge;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Registers what blocks and items offer, both for {@code getCapability} and for the matching Fabric lookups. */
public class RegisterCapabilitiesEvent extends Event {
    public <T, C, BE extends BlockEntity> void registerBlockEntity(BlockCapability<T, C> capability, BlockEntityType<BE> type, ICapabilityProvider<? super BE, C, T> provider) {
        capability.addProvider(type, provider);
        if (capability == (Object) Capabilities.ItemHandler.BLOCK) ItemBridge.exposeBlockEntity(type);
        if (capability == (Object) Capabilities.FluidHandler.BLOCK) FluidBridge.exposeBlockEntity(type);
        if (capability == (Object) Capabilities.EnergyStorage.BLOCK) EnergyBridge.exposeBlockEntity(type);
    }

    public <T, C> void registerItem(ItemCapability<T, C> capability, ICapabilityProvider<ItemStack, C, T> provider, ItemLike... items) {
        for (ItemLike item : items) {
            capability.addProvider(item.asItem(), provider);
            if (capability == (Object) Capabilities.FluidHandler.ITEM) FluidBridge.exposeItem(item.asItem());
            if (capability == (Object) Capabilities.EnergyStorage.ITEM) EnergyBridge.exposeItem(item.asItem());
        }
    }
}

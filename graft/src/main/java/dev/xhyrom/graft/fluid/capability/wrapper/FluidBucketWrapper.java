/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.fluid.capability.wrapper;

import dev.xhyrom.graft.fluid.FluidStack;
import dev.xhyrom.graft.fluid.FluidType;
import dev.xhyrom.graft.fluid.FluidUtil;
import dev.xhyrom.graft.fluid.capability.IFluidHandlerItem;
import dev.xhyrom.graft.registry.NeoForgeMod;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.level.material.Fluids;

/** Wrapper for vanilla buckets, swapping between the empty and filled bucket. */
public class FluidBucketWrapper implements IFluidHandlerItem {
    protected ItemStack container;

    public FluidBucketWrapper(ItemStack container) {
        this.container = container;
    }

    @Override
    public ItemStack getContainer() {
        return this.container;
    }

    public boolean canFillFluidType(FluidStack fluid) {
        return fluid.is(Fluids.WATER) || fluid.is(Fluids.LAVA) || !fluid.getFluidType().getBucket(fluid).isEmpty();
    }

    public FluidStack getFluid() {
        Item item = this.container.getItem();
        if (item instanceof BucketItem bucket) return new FluidStack(bucket.content, FluidType.BUCKET_VOLUME);
        if (item instanceof MilkBucketItem && NeoForgeMod.MILK.isBound()) return new FluidStack(NeoForgeMod.MILK.get(), FluidType.BUCKET_VOLUME);
        return FluidStack.EMPTY;
    }

    protected void setFluid(FluidStack fluidStack) {
        this.container = fluidStack.isEmpty() ? new ItemStack(Items.BUCKET) : FluidUtil.getFilledBucket(fluidStack);
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return this.getFluid();
    }

    @Override
    public int getTankCapacity(int tank) {
        return FluidType.BUCKET_VOLUME;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return true;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (this.container.getCount() != 1 || resource.getAmount() < FluidType.BUCKET_VOLUME
                || this.container.getItem() instanceof MilkBucketItem || !this.getFluid().isEmpty() || !this.canFillFluidType(resource)) {
            return 0;
        }
        if (action.execute()) this.setFluid(resource);
        return FluidType.BUCKET_VOLUME;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (this.container.getCount() != 1 || resource.getAmount() < FluidType.BUCKET_VOLUME) return FluidStack.EMPTY;
        FluidStack fluidStack = this.getFluid();
        if (fluidStack.isEmpty() || !FluidStack.isSameFluidSameComponents(fluidStack, resource)) return FluidStack.EMPTY;
        if (action.execute()) this.setFluid(FluidStack.EMPTY);
        return fluidStack;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (this.container.getCount() != 1 || maxDrain < FluidType.BUCKET_VOLUME) return FluidStack.EMPTY;
        FluidStack fluidStack = this.getFluid();
        if (fluidStack.isEmpty()) return FluidStack.EMPTY;
        if (action.execute()) this.setFluid(FluidStack.EMPTY);
        return fluidStack;
    }
}

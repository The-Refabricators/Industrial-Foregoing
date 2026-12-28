/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.fluid.capability.wrapper;

import dev.xhyrom.graft.fluid.FluidStack;
import dev.xhyrom.graft.fluid.FluidType;
import dev.xhyrom.graft.fluid.capability.IFluidHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.material.FluidState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Presents a {@link BucketPickup} block, such as a water source, as a fluid handler. */
public class BucketPickupHandlerWrapper implements IFluidHandler {
    private static final Logger LOGGER = LogManager.getLogger();

    protected final Player player;
    protected final BucketPickup bucketPickupHandler;
    protected final Level world;
    protected final BlockPos blockPos;

    public BucketPickupHandlerWrapper(Player player, BucketPickup bucketPickupHandler, Level world, BlockPos blockPos) {
        this.player = player;
        this.bucketPickupHandler = bucketPickupHandler;
        this.world = world;
        this.blockPos = blockPos;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        if (tank != 0) return FluidStack.EMPTY;
        FluidState fluidState = this.world.getFluidState(this.blockPos);
        return fluidState.isEmpty() ? FluidStack.EMPTY : new FluidStack(fluidState.getType(), FluidType.BUCKET_VOLUME);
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
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || resource.getAmount() < FluidType.BUCKET_VOLUME) return FluidStack.EMPTY;
        FluidState fluidState = this.world.getFluidState(this.blockPos);
        if (fluidState.isEmpty() || !resource.is(fluidState.getType())) return FluidStack.EMPTY;
        if (!action.execute()) {
            FluidStack extracted = new FluidStack(fluidState.getType(), FluidType.BUCKET_VOLUME);
            return FluidStack.isSameFluid(resource, extracted) ? extracted : FluidStack.EMPTY;
        }
        ItemStack pickedUp = this.bucketPickupHandler.pickupBlock(this.player, this.world, this.blockPos, this.world.getBlockState(this.blockPos));
        if (pickedUp.isEmpty() || !(pickedUp.getItem() instanceof BucketItem bucket)) return FluidStack.EMPTY;
        FluidStack extracted = new FluidStack(bucket.content, FluidType.BUCKET_VOLUME);
        if (!FluidStack.isSameFluidSameComponents(resource, extracted)) {
            LOGGER.error("Fluid removed without successfully being picked up. Fluid {} at {} in {} matched requested type, but after performing pickup was {}.",
                    BuiltInRegistries.FLUID.getKey(fluidState.getType()), this.blockPos, this.world.dimension().location(), BuiltInRegistries.FLUID.getKey(bucket.content));
            return FluidStack.EMPTY;
        }
        return extracted;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (maxDrain < FluidType.BUCKET_VOLUME) return FluidStack.EMPTY;
        FluidState fluidState = this.world.getFluidState(this.blockPos);
        if (fluidState.isEmpty()) return FluidStack.EMPTY;
        if (action.simulate()) return new FluidStack(fluidState.getType(), FluidType.BUCKET_VOLUME);
        ItemStack pickedUp = this.bucketPickupHandler.pickupBlock(this.player, this.world, this.blockPos, this.world.getBlockState(this.blockPos));
        if (pickedUp.isEmpty() || !(pickedUp.getItem() instanceof BucketItem bucket)) return FluidStack.EMPTY;
        return new FluidStack(bucket.content, FluidType.BUCKET_VOLUME);
    }
}

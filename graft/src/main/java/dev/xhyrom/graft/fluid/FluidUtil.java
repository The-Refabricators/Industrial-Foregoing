/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.fluid;

import com.google.common.base.Preconditions;
import dev.xhyrom.graft.capability.Capabilities;
import dev.xhyrom.graft.fluid.capability.IFluidHandler;
import dev.xhyrom.graft.fluid.capability.IFluidHandlerItem;
import dev.xhyrom.graft.fluid.capability.wrapper.BlockWrapper;
import dev.xhyrom.graft.fluid.capability.wrapper.BucketPickupHandlerWrapper;
import dev.xhyrom.graft.item.IItemHandler;
import dev.xhyrom.graft.item.ItemHandlerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public final class FluidUtil {
    private FluidUtil() {}

    /** Lets a player holding a fluid container fill it from, or empty it into, a fluid handler block. */
    public static boolean interactWithFluidHandler(Player player, InteractionHand hand, Level level, BlockPos pos, @Nullable Direction side) {
        Preconditions.checkNotNull(level);
        Preconditions.checkNotNull(pos);
        return getFluidHandler(level, pos, side).map(handler -> interactWithFluidHandler(player, hand, handler)).orElse(false);
    }

    /** Lets a player holding a fluid container fill it from, or empty it into, the handler. */
    public static boolean interactWithFluidHandler(Player player, InteractionHand hand, IFluidHandler handler) {
        Preconditions.checkNotNull(player);
        Preconditions.checkNotNull(hand);
        Preconditions.checkNotNull(handler);
        ItemStack heldItem = player.getItemInHand(hand);
        if (heldItem.isEmpty()) return false;

        IItemHandler inventory = Objects.requireNonNull(player.getCapability(Capabilities.ItemHandler.ENTITY), "Player item handler is null");
        FluidActionResult result = tryFillContainerAndStow(heldItem, handler, inventory, Integer.MAX_VALUE, player, true);
        if (!result.isSuccess()) result = tryEmptyContainerAndStow(heldItem, handler, inventory, Integer.MAX_VALUE, player, true);
        if (!result.isSuccess()) return false;
        player.setItemInHand(hand, result.getResult());
        return true;
    }

    /** Fills the container from the fluid source without modifying the passed stack. */
    public static FluidActionResult tryFillContainer(ItemStack container, IFluidHandler fluidSource, int maxAmount, @Nullable Player player, boolean doFill) {
        ItemStack containerCopy = container.copyWithCount(1);
        IFluidHandlerItem fluidHandler = getFluidHandler(containerCopy).orElse(null);
        if (fluidHandler == null) return FluidActionResult.FAILURE;

        FluidStack simulatedTransfer = tryFluidTransfer(fluidHandler, fluidSource, maxAmount, false);
        if (simulatedTransfer.isEmpty()) return FluidActionResult.FAILURE;
        if (doFill) {
            tryFluidTransfer(fluidHandler, fluidSource, maxAmount, true);
            playBucketSound(player, simulatedTransfer, SoundActions.BUCKET_FILL);
        } else {
            // The container is a copy, so applying the change only affects the result container.
            fluidHandler.fill(simulatedTransfer, IFluidHandler.FluidAction.EXECUTE);
        }
        return new FluidActionResult(fluidHandler.getContainer());
    }

    /** Empties the filled container into the fluid destination without modifying the passed stack. */
    public static FluidActionResult tryEmptyContainer(ItemStack container, IFluidHandler fluidDestination, int maxAmount, @Nullable Player player, boolean doDrain) {
        ItemStack containerCopy = container.copyWithCount(1);
        IFluidHandlerItem fluidHandler = getFluidHandler(containerCopy).orElse(null);
        if (fluidHandler == null) return FluidActionResult.FAILURE;

        FluidStack transfer = tryFluidTransfer(fluidDestination, fluidHandler, maxAmount, doDrain);
        if (transfer.isEmpty()) return FluidActionResult.FAILURE;
        if (!doDrain) {
            // The container is a copy, so applying the change only affects the result container.
            fluidHandler.drain(transfer, IFluidHandler.FluidAction.EXECUTE);
        }
        if (doDrain) playBucketSound(player, transfer, SoundActions.BUCKET_EMPTY);
        return new FluidActionResult(fluidHandler.getContainer());
    }

    private static void playBucketSound(@Nullable Player player, FluidStack transfer, SoundAction action) {
        if (player == null) return;
        SoundEvent sound = transfer.getFluidType().getSound(transfer, action);
        if (sound != null) {
            player.level().playSound(null, player.getX(), player.getY() + 0.5, player.getZ(), sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    /** Fills a container and stores any extra container stacks in the inventory or gives them to the player. */
    public static FluidActionResult tryFillContainerAndStow(ItemStack container, IFluidHandler fluidSource, IItemHandler inventory, int maxAmount, @Nullable Player player, boolean doFill) {
        if (container.isEmpty()) return FluidActionResult.FAILURE;

        if (player != null && player.getAbilities().instabuild) {
            FluidActionResult filled = tryFillContainer(container, fluidSource, maxAmount, player, doFill);
            return filled.isSuccess() ? new FluidActionResult(container) : FluidActionResult.FAILURE;
        }
        if (container.getCount() == 1) {
            return tryFillContainer(container, fluidSource, maxAmount, player, doFill);
        }

        FluidActionResult simulated = tryFillContainer(container, fluidSource, maxAmount, player, false);
        if (!simulated.isSuccess()) return FluidActionResult.FAILURE;
        ItemStack remainder = ItemHandlerHelper.insertItemStacked(inventory, simulated.getResult(), true);
        if (!remainder.isEmpty() && player == null) return FluidActionResult.FAILURE;

        FluidActionResult filled = tryFillContainer(container, fluidSource, maxAmount, player, doFill);
        remainder = ItemHandlerHelper.insertItemStacked(inventory, filled.getResult(), !doFill);
        if (!remainder.isEmpty() && player != null && doFill) ItemHandlerHelper.giveItemToPlayer(player, remainder);

        ItemStack remainingContainer = container.copy();
        remainingContainer.shrink(1);
        return new FluidActionResult(remainingContainer);
    }

    /** Empties a container and stores any extra container stacks in the inventory or gives them to the player. */
    public static FluidActionResult tryEmptyContainerAndStow(ItemStack container, IFluidHandler fluidDestination, IItemHandler inventory, int maxAmount, @Nullable Player player, boolean doDrain) {
        if (container.isEmpty()) return FluidActionResult.FAILURE;

        if (player != null && player.getAbilities().instabuild) {
            FluidActionResult emptied = tryEmptyContainer(container, fluidDestination, maxAmount, player, doDrain);
            return emptied.isSuccess() ? new FluidActionResult(container) : FluidActionResult.FAILURE;
        }
        if (container.getCount() == 1) {
            return tryEmptyContainer(container, fluidDestination, maxAmount, player, doDrain);
        }

        FluidActionResult simulated = tryEmptyContainer(container, fluidDestination, maxAmount, player, false);
        if (!simulated.isSuccess()) return FluidActionResult.FAILURE;
        ItemStack remainder = ItemHandlerHelper.insertItemStacked(inventory, simulated.getResult(), true);
        if (!remainder.isEmpty() && player == null) return FluidActionResult.FAILURE;

        FluidActionResult emptied = tryEmptyContainer(container, fluidDestination, maxAmount, player, doDrain);
        remainder = ItemHandlerHelper.insertItemStacked(inventory, emptied.getResult(), !doDrain);
        if (!remainder.isEmpty() && player != null && doDrain) ItemHandlerHelper.giveItemToPlayer(player, remainder);

        ItemStack remainingContainer = container.copy();
        remainingContainer.shrink(1);
        return new FluidActionResult(remainingContainer);
    }

    /** Fills a destination fluid handler from a source fluid handler with a max amount. */
    public static FluidStack tryFluidTransfer(IFluidHandler fluidDestination, IFluidHandler fluidSource, int maxAmount, boolean doTransfer) {
        FluidStack drainable = fluidSource.drain(maxAmount, IFluidHandler.FluidAction.SIMULATE);
        return drainable.isEmpty() ? FluidStack.EMPTY : tryFluidTransferInternal(fluidDestination, fluidSource, drainable, doTransfer);
    }

    /** Fills a destination fluid handler from a source fluid handler using a specific fluid. */
    public static FluidStack tryFluidTransfer(IFluidHandler fluidDestination, IFluidHandler fluidSource, FluidStack resource, boolean doTransfer) {
        FluidStack drainable = fluidSource.drain(resource, IFluidHandler.FluidAction.SIMULATE);
        if (drainable.isEmpty() || !FluidStack.isSameFluidSameComponents(resource, drainable)) return FluidStack.EMPTY;
        return tryFluidTransferInternal(fluidDestination, fluidSource, drainable, doTransfer);
    }

    private static FluidStack tryFluidTransferInternal(IFluidHandler fluidDestination, IFluidHandler fluidSource, FluidStack drainable, boolean doTransfer) {
        int fillableAmount = fluidDestination.fill(drainable, IFluidHandler.FluidAction.SIMULATE);
        if (fillableAmount <= 0) return FluidStack.EMPTY;
        drainable.setAmount(fillableAmount);
        if (!doTransfer) return drainable;
        FluidStack drained = fluidSource.drain(drainable, IFluidHandler.FluidAction.EXECUTE);
        if (drained.isEmpty()) return FluidStack.EMPTY;
        drained.setAmount(fluidDestination.fill(drained, IFluidHandler.FluidAction.EXECUTE));
        return drained;
    }

    /** Returns a fluid handler acting directly on the passed item stack; use its container after the action. */
    public static Optional<IFluidHandlerItem> getFluidHandler(ItemStack itemStack) {
        return Optional.ofNullable(itemStack.getCapability(Capabilities.FluidHandler.ITEM));
    }

    /** Returns the fluid contained in an item stack without modifying it. */
    public static Optional<FluidStack> getFluidContained(ItemStack container) {
        if (container.isEmpty()) return Optional.empty();
        ItemStack copy = container.copyWithCount(1);
        IFluidHandlerItem handler = getFluidHandler(copy).orElse(null);
        if (handler == null) return Optional.empty();
        FluidStack drained = handler.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.SIMULATE);
        return drained.isEmpty() ? Optional.empty() : Optional.of(drained);
    }

    /** Returns a fluid handler at a block position. */
    public static Optional<IFluidHandler> getFluidHandler(Level level, BlockPos blockPos, @Nullable Direction side) {
        return Optional.ofNullable(level.getCapability(Capabilities.FluidHandler.BLOCK, blockPos, side));
    }

    /** Picks up a fluid from the level and puts it into the empty container. */
    public static FluidActionResult tryPickUpFluid(ItemStack emptyContainer, @Nullable Player playerIn, Level level, BlockPos pos, Direction side) {
        if (emptyContainer.isEmpty()) return FluidActionResult.FAILURE;
        BlockState state = level.getBlockState(pos);
        IFluidHandler targetFluidHandler;
        if (state.getBlock() instanceof BucketPickup pickup) {
            targetFluidHandler = new BucketPickupHandlerWrapper(playerIn, pickup, level, pos);
        } else {
            IFluidHandler handler = getFluidHandler(level, pos, side).orElse(null);
            if (handler == null) return FluidActionResult.FAILURE;
            targetFluidHandler = handler;
        }
        return tryFillContainer(emptyContainer, targetFluidHandler, Integer.MAX_VALUE, playerIn, true);
    }

    /** ItemStack version of {@link #tryPlaceFluid(Player, Level, InteractionHand, BlockPos, IFluidHandler, FluidStack)}. */
    public static FluidActionResult tryPlaceFluid(@Nullable Player player, Level level, InteractionHand hand, BlockPos pos, ItemStack container, FluidStack resource) {
        ItemStack containerCopy = container.copyWithCount(1);
        IFluidHandlerItem handler = getFluidHandler(containerCopy).orElse(null);
        if (handler == null || !tryPlaceFluid(player, level, hand, pos, handler, resource)) return FluidActionResult.FAILURE;
        return new FluidActionResult(handler.getContainer());
    }

    /** Tries to place a fluid resource into the level as a block and drains the fluid source. */
    public static boolean tryPlaceFluid(@Nullable Player player, Level level, InteractionHand hand, BlockPos pos, IFluidHandler fluidSource, FluidStack resource) {
        Fluid fluid = resource.getFluid();
        if (fluid == Fluids.EMPTY || !fluid.getFluidType().canBePlacedInLevel(level, pos, resource)) return false;
        if (fluidSource.drain(resource, IFluidHandler.FluidAction.SIMULATE).isEmpty()) return false;

        BlockPlaceContext context = new BlockPlaceContext(level, player, hand, player == null ? ItemStack.EMPTY : player.getItemInHand(hand),
                new BlockHitResult(Vec3.ZERO, Direction.UP, pos, false));
        BlockState destBlockState = level.getBlockState(pos);
        boolean isDestNonSolid = !destBlockState.isSolid();
        boolean isDestReplaceable = destBlockState.canBeReplaced(context);
        boolean canDestContainFluid = destBlockState.getBlock() instanceof LiquidBlockContainer container
                && container.canPlaceLiquid(player, level, pos, destBlockState, fluid);
        if (!level.isEmptyBlock(pos) && !isDestNonSolid && !isDestReplaceable && !canDestContainFluid) return false;

        if (fluid.getFluidType().isVaporizedOnPlacement(level, pos, resource)) {
            FluidStack result = fluidSource.drain(resource, IFluidHandler.FluidAction.EXECUTE);
            if (result.isEmpty()) return false;
            result.getFluidType().onVaporize(player, level, pos, result);
            return true;
        }

        IFluidHandler handler = canDestContainFluid
                ? new BlockWrapper.LiquidContainerBlockWrapper((LiquidBlockContainer) destBlockState.getBlock(), level, pos)
                : getFluidBlockHandler(fluid, level, pos);
        FluidStack result = tryFluidTransfer(handler, fluidSource, resource, true);
        if (result.isEmpty()) return false;
        SoundEvent sound = resource.getFluidType().getSound(resource, SoundActions.BUCKET_EMPTY);
        if (sound != null) level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
    }

    private static IFluidHandler getFluidBlockHandler(Fluid fluid, Level level, BlockPos pos) {
        BlockState state = fluid.getFluidType().getBlockForFluidState(level, pos, fluid.defaultFluidState());
        return new BlockWrapper(state, level, pos);
    }

    /** Destroys a block when a fluid is placed in the same position. */
    public static void destroyBlockOnFluidPlacement(Level level, BlockPos pos) {
        if (level.isClientSide) return;
        BlockState destBlockState = level.getBlockState(pos);
        boolean isDestNonSolid = !destBlockState.isSolid();
        if (isDestNonSolid && !destBlockState.liquid()) level.destroyBlock(pos, true);
    }

    /** Returns the filled bucket for the fluid, or an empty stack if no bucket can hold it. */
    public static ItemStack getFilledBucket(FluidStack fluidStack) {
        if (fluidStack.getComponents().isEmpty()) {
            if (fluidStack.is(Fluids.WATER)) return new ItemStack(Items.WATER_BUCKET);
            if (fluidStack.is(Fluids.LAVA)) return new ItemStack(Items.LAVA_BUCKET);
        }
        return fluidStack.getFluidType().getBucket(fluidStack);
    }
}

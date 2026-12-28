/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.fluid.capability.wrapper;

import dev.xhyrom.graft.fluid.FluidStack;
import dev.xhyrom.graft.fluid.FluidType;
import dev.xhyrom.graft.fluid.FluidUtil;
import dev.xhyrom.graft.fluid.capability.template.VoidFluidHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;

/** Wrapper around a block that accounts for fluid placement; other operations go to the void. */
public class BlockWrapper extends VoidFluidHandler {
    protected final BlockState state;
    protected final Level world;
    protected final BlockPos blockPos;

    public BlockWrapper(BlockState state, Level world, BlockPos blockPos) {
        this.state = state;
        this.world = world;
        this.blockPos = blockPos;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.getAmount() < FluidType.BUCKET_VOLUME) return 0;
        if (action.execute()) {
            FluidUtil.destroyBlockOnFluidPlacement(this.world, this.blockPos);
            this.world.setBlock(this.blockPos, this.state, Block.UPDATE_ALL_IMMEDIATE);
        }
        return FluidType.BUCKET_VOLUME;
    }

    public static class LiquidContainerBlockWrapper extends VoidFluidHandler {
        protected final LiquidBlockContainer liquidContainer;
        protected final Level world;
        protected final BlockPos blockPos;

        public LiquidContainerBlockWrapper(LiquidBlockContainer liquidContainer, Level world, BlockPos blockPos) {
            this.liquidContainer = liquidContainer;
            this.world = world;
            this.blockPos = blockPos;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.getAmount() < FluidType.BUCKET_VOLUME) return 0;
            BlockState state = this.world.getBlockState(this.blockPos);
            if (!this.liquidContainer.canPlaceLiquid(null, this.world, this.blockPos, state, resource.getFluid())) return 0;
            if (action.execute()) {
                this.liquidContainer.placeLiquid(this.world, this.blockPos, state, resource.getFluidType().getStateForPlacement(this.world, this.blockPos, resource));
            }
            return FluidType.BUCKET_VOLUME;
        }
    }
}

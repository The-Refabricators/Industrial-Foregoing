package com.buuz135.industrial.gametest;

import dev.xhyrom.graft.capability.Capabilities;
import dev.xhyrom.graft.capability.transfer.SlotMapped;
import dev.xhyrom.graft.event.EventHooks;
import dev.xhyrom.graft.energy.IEnergyStorage;
import dev.xhyrom.graft.fluid.FluidStack;
import dev.xhyrom.graft.fluid.capability.IFluidHandler;
import dev.xhyrom.graft.item.IItemHandler;
import com.buuz135.industrial.block.core.tile.DissolutionChamberTile;
import com.buuz135.industrial.module.ModuleAgricultureHusbandry;
import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.item.infinity.InfinityToolAction;
import com.buuz135.industrial.module.ModuleTool;
import com.buuz135.industrial.proxy.event.InfinityToolStateTracker;
import com.buuz135.industrial.utils.IFAttachments;
import dev.xhyrom.graft.item.ItemStackHandler;
import dev.xhyrom.graft.item.ItemBridge;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import team.reborn.energy.api.EnergyStorage;

import java.lang.management.ManagementFactory;
import java.util.Optional;
import java.util.UUID;

import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import java.util.Iterator;
import java.util.List;
public class IndustrialForegoingGameTests implements FabricGameTest {

    private static final BlockPos MACHINE_POS = new BlockPos(1, 1, 1);

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void machineCapabilitiesAreExposed(GameTestHelper ctx) {
        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        DissolutionChamberTile tile = ctx.getBlockEntity(MACHINE_POS);
        ctx.assertTrue(tile != null, "Dissolution chamber tile missing");

        Direction side = findItemSide(level, abs);
        ctx.assertTrue(side != null, "No side exposes the item handler capability");
        IItemHandler items = Capabilities.ItemHandler.BLOCK.getCapability(level, abs, side);
        ctx.assertTrue(items != null, "Item handler capability is null");
        IFluidHandler fluids = Capabilities.FluidHandler.BLOCK.getCapability(level, abs, side);
        ctx.assertTrue(fluids != null, "Fluid handler capability is null");
        IEnergyStorage energy = Capabilities.EnergyStorage.BLOCK.getCapability(level, abs, side);
        ctx.assertTrue(energy != null, "Energy capability is null");

        // NeoForge-style energy capability writes to the same storage the Fabric team-reborn bridge exposes.
        int received = energy.receiveEnergy(500, false);
        ctx.assertTrue(received == 500, "Energy receive returned " + received);
        ctx.assertTrue(tile.getEnergyStorage().getEnergyStored() == 500, "Tile energy did not update");
        EnergyStorage fabricEnergy = EnergyStorage.SIDED.find(level, abs, side);
        ctx.assertTrue(fabricEnergy != null, "Fabric energy storage bridge missing");
        ctx.assertTrue(fabricEnergy.getAmount() == 500, "Fabric energy amount mismatch: " + fabricEnergy.getAmount());

        // Fabric item storage bridge inserts into the machine input and the NeoForge capability sees it.
        Storage<ItemVariant> itemStorage = ItemStorage.SIDED.find(level, abs, side);
        ctx.assertTrue(itemStorage != null, "Fabric item storage bridge missing");
        try (Transaction tx = Transaction.openOuter()) {
            long inserted = itemStorage.insert(ItemVariant.of(Items.GLASS_PANE), 1, tx);
            ctx.assertTrue(inserted == 1, "Fabric item insert returned " + inserted);
            tx.commit();
        }
        ctx.assertTrue(containsItem(items, Items.GLASS_PANE), "Glass pane not visible through item handler");

        // Fabric fluid storage bridge uses droplets (1 mB = 81 droplets).
        Storage<FluidVariant> fluidStorage = FluidStorage.SIDED.find(level, abs, side);
        ctx.assertTrue(fluidStorage != null, "Fabric fluid storage bridge missing");
        Fluid pinkSlime = ModuleCore.PINK_SLIME.getSourceFluid().get();
        try (Transaction tx = Transaction.openOuter()) {
            long inserted = fluidStorage.insert(FluidVariant.of(pinkSlime), 81L * 300L, tx);
            ctx.assertTrue(inserted == 81L * 300L, "Fabric fluid insert returned " + inserted);
            tx.commit();
        }
        ctx.assertTrue(fluidAmount(fluids, pinkSlime) == 300, "Input tank amount mismatch: " + fluidAmount(fluids, pinkSlime));

        // Item capabilities: Infinity tools expose energy, fluid buckets expose fluid containers.
        ItemStack drill = new ItemStack(ModuleTool.INFINITY_DRILL.get());
        IEnergyStorage drillEnergy = Capabilities.EnergyStorage.ITEM.getCapability(drill, null);
        ctx.assertTrue(drillEnergy != null, "Infinity drill has no energy capability");
        ctx.assertTrue(drillEnergy.canReceive(), "Infinity drill cannot receive energy");
        ctx.assertTrue(drillEnergy.receiveEnergy(1000, false) == 1000, "Infinity drill did not accept energy");
        ctx.assertTrue(drill.getOrDefault(IFAttachments.INFINITY_ITEM_POWER.get(), 0L) == 1000L, "Infinity drill energy component did not update");
        ItemStack bucket = new ItemStack(ModuleCore.LATEX.getBucketFluid());
        IFluidHandler bucketFluid = Capabilities.FluidHandler.ITEM.getCapability(bucket, null);
        ctx.assertTrue(bucketFluid != null, "Latex bucket has no fluid capability");
        ctx.assertTrue(bucketFluid.getFluidInTank(0).getFluid() == ModuleCore.LATEX.getSourceFluid().get(), "Latex bucket reports wrong fluid");

        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void finalizeMobSpawnRunsVanillaFinalization(GameTestHelper ctx) {
        Slime slime = EntityType.SLIME.create(ctx.getLevel());
        ctx.assertTrue(slime != null, "slime was not created");
        slime.setSize(0, true);
        EventHooks.finalizeMobSpawn(slime, ctx.getLevel(), ctx.getLevel().getCurrentDifficultyAt(ctx.absolutePos(BlockPos.ZERO)), MobSpawnType.NATURAL, null);
        ctx.assertTrue(slime.getSize() > 0, "finalizeSpawn did not set the slime size");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void toolStateTrackerOnlyReportsChanges(GameTestHelper ctx) {
        UUID id = UUID.randomUUID();
        ctx.assertFalse(InfinityToolStateTracker.isActive(id), "new id should be inactive");
        ctx.assertTrue(InfinityToolStateTracker.setAction(id, InfinityToolAction.DRILL), "none -> drill should change");
        ctx.assertFalse(InfinityToolStateTracker.setAction(id, InfinityToolAction.DRILL), "drill -> drill should not change");
        ctx.assertTrue(InfinityToolStateTracker.getAction(id) == InfinityToolAction.DRILL, "id should be drilling");
        ctx.assertTrue(InfinityToolStateTracker.setAction(id, InfinityToolAction.SAW), "drill -> saw should change");
        ctx.assertTrue(InfinityToolStateTracker.getAction(id) == InfinityToolAction.SAW, "id should be sawing");
        ctx.assertTrue(InfinityToolStateTracker.setAction(id, InfinityToolAction.HAMMER), "saw -> hammer should change");
        ctx.assertTrue(InfinityToolStateTracker.setAction(id, InfinityToolAction.NONE), "hammer -> none should change");
        ctx.assertFalse(InfinityToolStateTracker.setAction(id, InfinityToolAction.NONE), "none -> none should not change");
        ctx.assertFalse(InfinityToolStateTracker.isActive(id), "id should be inactive");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 400)
    public void dissolutionChamberProcessesAndPersists(GameTestHelper ctx) {
        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        DissolutionChamberTile tile = ctx.getBlockEntity(MACHINE_POS);
        ctx.assertTrue(tile != null, "Dissolution chamber tile missing");
        tile.getEnergyStorage().setEnergyStored(10000);

        Direction side = findItemSide(level, abs);
        ctx.assertTrue(side != null, "No side exposes the item handler capability");
        IItemHandler items = Capabilities.ItemHandler.BLOCK.getCapability(level, abs, side);
        IFluidHandler fluids = Capabilities.FluidHandler.BLOCK.getCapability(level, abs, side);
        ctx.assertTrue(items != null && fluids != null, "Machine capabilities missing");

        int insertedSlot = insertIntoAnySlot(items, new ItemStack(Items.GLASS_PANE));
        ctx.assertTrue(insertedSlot >= 0, "Could not insert glass pane into machine input");
        Fluid pinkSlime = ModuleCore.PINK_SLIME.getSourceFluid().get();
        int filled = fluids.fill(new FluidStack(pinkSlime, 300), IFluidHandler.FluidAction.EXECUTE);
        ctx.assertTrue(filled == 300, "Could not fill pink slime input: " + filled);
        tile.setChanged();

        // Keep the machine powered for the whole 200 tick recipe (its buffer is smaller than 200 * 90 FE).
        ctx.startSequence()
                .thenExecuteFor(230, () -> tile.getEnergyStorage().setEnergyStored(10000))
                .thenExecute(() -> {
                    try {
                        ctx.assertTrue(containsItem(items, ModuleCore.PINK_SLIME_ITEM.get()), "Recipe output pink slime missing after processing");
                        ctx.assertTrue(fluidAmount(fluids, net.minecraft.world.level.material.Fluids.WATER) >= 150, "Water output fluid missing after processing");
                        int storedEnergy = tile.getEnergyStorage().getEnergyStored();
                        int storedPinkSlime = fluidAmount(fluids, pinkSlime);

                        CompoundTag saved = tile.saveWithFullMetadata(level.registryAccess());
                        tile.getEnergyStorage().setEnergyStored(0);
                        tile.loadWithComponents(saved, level.registryAccess());
                        ctx.assertTrue(tile.getEnergyStorage().getEnergyStored() == storedEnergy, "Energy did not survive NBT round-trip");
                        ctx.assertTrue(fluidAmount(fluids, pinkSlime) == storedPinkSlime, "Fluid tank did not survive NBT round-trip");
                        IItemHandler reloadedItems = Capabilities.ItemHandler.BLOCK.getCapability(level, abs, side);
                        ctx.assertTrue(containsItem(reloadedItems, ModuleCore.PINK_SLIME_ITEM.get()), "Output inventory did not survive NBT round-trip");
                    } catch (Throwable t) {
                        ctx.fail(t.getMessage() == null ? t.toString() : t.getMessage());
                        return;
                    }
                    ctx.succeed();
                });
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void recipeConditionsFilterContent(GameTestHelper ctx) {
        var recipes = ctx.getLevel().getRecipeManager();
        ctx.assertTrue(recipes.byKey(ResourceLocation.fromNamespaceAndPath("industrialforegoing", "dissolution_chamber/pink_slime_ball")).isPresent(),
                "Unconditional IF recipe missing");
        ctx.assertTrue(recipes.byKey(ResourceLocation.fromNamespaceAndPath("industrialforegoing", "dissolution_chamber/red_laser_lens")).isPresent(),
                "Registry-content conditional IF recipe missing");
        ctx.assertFalse(recipes.byKey(ResourceLocation.fromNamespaceAndPath("industrialforegoing", "laser_drill_fluid/oil")).isPresent(),
                "PneumaticCraft-gated recipe loaded without PneumaticCraft");
        ctx.assertFalse(recipes.byKey(ResourceLocation.fromNamespaceAndPath("industrialforegoing", "laser_drill_ore/raw_materials/yellorium")).isPresent(),
                "Tag-gated yellorium recipe loaded without a yellorium tag fill");
        ctx.assertTrue(recipes.byKey(ResourceLocation.fromNamespaceAndPath("minecraft", "stick")).isPresent(), "Vanilla recipes did not load");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void itemComponentsRoundTrip(GameTestHelper ctx) {
        ItemStack drill = new ItemStack(ModuleTool.INFINITY_DRILL.get());
        drill.set(IFAttachments.INFINITY_ITEM_POWER, 123456L);
        drill.set(IFAttachments.INFINITY_ITEM_SELECTED_TIER, com.buuz135.industrial.item.infinity.InfinityTier.POOR);
        CompoundTag saved = (CompoundTag) drill.save(ctx.getLevel().registryAccess());
        ItemStack loaded = ItemStack.parseOptional(ctx.getLevel().registryAccess(), saved);
        ctx.assertTrue(loaded.is(ModuleTool.INFINITY_DRILL.get()), "Drill item id lost");
        ctx.assertTrue(loaded.getOrDefault(IFAttachments.INFINITY_ITEM_POWER.get(), 0L) == 123456L, "Drill stored power component lost");
        ctx.assertTrue(loaded.getOrDefault(IFAttachments.INFINITY_ITEM_SELECTED_TIER.get(), com.buuz135.industrial.item.infinity.InfinityTier.POOR) == com.buuz135.industrial.item.infinity.InfinityTier.POOR, "Drill tier component lost");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void conflictingItemExtensionDefaultsAreOverridden(GameTestHelper ctx) throws NoSuchMethodException {
        ctx.assertTrue(net.minecraft.world.item.ItemStack.class
                        .getMethod("getBurnTime", net.minecraft.world.item.crafting.RecipeType.class)
                        .getDeclaringClass() == net.minecraft.world.item.ItemStack.class,
                "ItemStack.getBurnTime is still only a default interface method and can conflict with other mods' item stack extensions");
        ctx.assertTrue(net.minecraft.world.item.Item.class
                        .getMethod("shouldCauseReequipAnimation", net.minecraft.world.item.ItemStack.class, net.minecraft.world.item.ItemStack.class, boolean.class)
                        .getDeclaringClass() == net.minecraft.world.item.Item.class,
                "Item.shouldCauseReequipAnimation is still only a default interface method and can conflict with other mods' item extensions");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void mobCrusherPlacesWithoutReflectionCrash(GameTestHelper ctx) {
        ctx.setBlock(MACHINE_POS, ModuleAgricultureHusbandry.MOB_CRUSHER.getBlock());
        var tile = ctx.getBlockEntity(MACHINE_POS);
        ctx.assertTrue(tile instanceof com.buuz135.industrial.block.agriculturehusbandry.tile.MobCrusherTile,
                "Mob crusher block entity missing after placement");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void reflectionHelperResolvesMappedMethods(GameTestHelper ctx) throws NoSuchMethodException {
        var method = dev.xhyrom.graft.util.ObfuscationReflectionHelper.findMethodWithReturnType(
                net.minecraft.world.entity.Mob.class, "dropCustomDeathLoot", void.class,
                ServerLevel.class, net.minecraft.world.damagesource.DamageSource.class, boolean.class);
        ctx.assertTrue(method != null, "ObfuscationReflectionHelper did not resolve dropCustomDeathLoot");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void trinketsIntegrationWorksWhenLoaded(GameTestHelper ctx) {
        if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("trinkets")) {
            ctx.succeed();
            return;
        }
        TrinketsGameTestHelper.run(ctx);
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void ftbChunksProtectionWorksWhenLoaded(GameTestHelper ctx) {
        if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("ftbchunks")) {
            ctx.succeed();
            return;
        }
        FTBChunksGameTestHelper.run(ctx);
        ctx.succeed();
    }


    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void itemBridgeTransactions(GameTestHelper ctx) {
        ItemStackHandler handler = new ItemStackHandler(2);
        SlottedStorage<ItemVariant> storage = ItemBridge.toStorage(handler);
        SingleSlotStorage<ItemVariant> slot = storage.getSlot(0);
        ItemVariant stone = ItemVariant.of(Items.STONE);

        try (Transaction tx = Transaction.openOuter()) {
            long moved = slot.insert(stone, 10, tx);
            ctx.assertTrue(moved == 10, "Simulated insert should accept 10, got " + moved);
        }
        ctx.assertTrue(handler.getStackInSlot(0).isEmpty(), "Aborted insert changed the handler");

        try (Transaction tx = Transaction.openOuter()) {
            long moved = slot.insert(stone, 30, tx);
            ctx.assertTrue(moved == 30, "Committed insert should accept 30, got " + moved);
            tx.commit();
        }
        ctx.assertTrue(handler.getStackInSlot(0).getCount() == 30, "Committed insert did not reach the handler");

        try (Transaction outer = Transaction.openOuter()) {
            try (Transaction nested = Transaction.openNested(outer)) {
                long moved = slot.insert(stone, 50, nested);
                ctx.assertTrue(moved == 34, "Nested insert should accept 34, got " + moved);
                nested.commit();
            }
            ctx.assertTrue(slot.getAmount() == 64, "Pending nested insert not visible in outer transaction: " + slot.getAmount());
        }
        ctx.assertTrue(handler.getStackInSlot(0).getCount() == 30, "Aborted outer transaction kept the nested insert: " + handler.getStackInSlot(0).getCount());
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void itemBridgeSharedPendingAcrossWrappers(GameTestHelper ctx) {
        ItemStackHandler handler = new ItemStackHandler(2);
        SlottedStorage<ItemVariant> first = ItemBridge.toStorage(handler);
        SlottedStorage<ItemVariant> second = ItemBridge.toStorage(handler);
        ItemVariant stone = ItemVariant.of(Items.STONE);

        try (Transaction tx = Transaction.openOuter()) {
            long moved = first.getSlot(0).insert(stone, 10, tx);
            ctx.assertTrue(moved == 10, "Insert should accept 10, got " + moved);
            ctx.assertTrue(second.getSlot(0).getAmount() == 10, "Second wrapper did not see pending insert: " + second.getSlot(0).getAmount());
        }
        ctx.assertTrue(handler.getStackInSlot(0).isEmpty(), "Aborted shared insert changed the handler");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void fluidBridgeTransactions(GameTestHelper ctx) {
        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        Direction side = findItemSide(level, abs);
        ctx.assertTrue(side != null, "No side exposes capabilities");
        IFluidHandler fluids = Capabilities.FluidHandler.BLOCK.getCapability(level, abs, side);
        Storage<FluidVariant> storage = FluidStorage.SIDED.find(level, abs, side);
        ctx.assertTrue(fluids != null && storage != null, "Fluid capability or storage missing");
        Fluid pinkSlime = ModuleCore.PINK_SLIME.getSourceFluid().get();
        FluidVariant variant = FluidVariant.of(pinkSlime);

        try (Transaction tx = Transaction.openOuter()) {
            long moved = storage.insert(variant, 300L * 81L, tx);
            ctx.assertTrue(moved == 300L * 81L, "Aborted fluid insert should accept 300 mB, got " + moved);
        }
        ctx.assertTrue(fluidAmount(fluids, pinkSlime) == 0, "Aborted fluid insert changed the tank");

        try (Transaction outer = Transaction.openOuter()) {
            try (Transaction nested = Transaction.openNested(outer)) {
                long moved = storage.insert(variant, 50L * 81L, nested);
                ctx.assertTrue(moved == 50L * 81L, "Nested fluid insert should accept 50 mB, got " + moved);
                nested.commit();
            }
        }
        ctx.assertTrue(fluidAmount(fluids, pinkSlime) == 0, "Aborted outer transaction kept the nested fluid insert");

        try (Transaction tx = Transaction.openOuter()) {
            long moved = storage.insert(variant, 100L * 81L, tx);
            ctx.assertTrue(moved == 100L * 81L, "Committed fluid insert should accept 100 mB, got " + moved);
            tx.commit();
        }
        ctx.assertTrue(fluidAmount(fluids, pinkSlime) == 100, "Committed fluid insert missing: " + fluidAmount(fluids, pinkSlime));
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void fluidBridgePartialDroplets(GameTestHelper ctx) {
        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        Direction side = findItemSide(level, abs);
        ctx.assertTrue(side != null, "No side exposes capabilities");
        IFluidHandler fluids = Capabilities.FluidHandler.BLOCK.getCapability(level, abs, side);
        Storage<FluidVariant> storage = FluidStorage.SIDED.find(level, abs, side);
        ctx.assertTrue(fluids != null && storage != null, "Fluid capability or storage missing");
        Fluid pinkSlime = ModuleCore.PINK_SLIME.getSourceFluid().get();
        FluidVariant variant = FluidVariant.of(pinkSlime);

        try (Transaction tx = Transaction.openOuter()) {
            long moved = storage.insert(variant, 100L, tx);
            ctx.assertTrue(moved == 81L, "Partial droplet insert should move 81 droplets (1 mB), got " + moved);
            tx.commit();
        }
        ctx.assertTrue(fluidAmount(fluids, pinkSlime) == 1, "Partial droplet insert should leave 1 mB, got " + fluidAmount(fluids, pinkSlime));
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void energyBridgeTransactions(GameTestHelper ctx) {
        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        DissolutionChamberTile tile = ctx.getBlockEntity(MACHINE_POS);
        ctx.assertTrue(tile != null, "Dissolution chamber tile missing");
        Direction side = findItemSide(level, abs);
        ctx.assertTrue(side != null, "No side exposes capabilities");
        EnergyStorage energy = EnergyStorage.SIDED.find(level, abs, side);
        ctx.assertTrue(energy != null, "Fabric energy storage missing");

        try (Transaction tx = Transaction.openOuter()) {
            long moved = energy.insert(500, tx);
            ctx.assertTrue(moved == 500, "Aborted energy insert should accept 500, got " + moved);
        }
        ctx.assertTrue(tile.getEnergyStorage().getEnergyStored() == 0, "Aborted energy insert changed the tile");

        try (Transaction outer = Transaction.openOuter()) {
            try (Transaction nested = Transaction.openNested(outer)) {
                long moved = energy.insert(200, nested);
                ctx.assertTrue(moved == 200, "Nested energy insert should accept 200, got " + moved);
                nested.commit();
            }
        }
        ctx.assertTrue(tile.getEnergyStorage().getEnergyStored() == 0, "Aborted outer transaction kept the nested energy insert");

        try (Transaction tx = Transaction.openOuter()) {
            long moved = energy.insert(300, tx);
            ctx.assertTrue(moved == 300, "Committed energy insert should accept 300, got " + moved);
            tx.commit();
        }
        ctx.assertTrue(tile.getEnergyStorage().getEnergyStored() == 300, "Committed energy insert missing: " + tile.getEnergyStorage().getEnergyStored());
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 1200)
    public void capabilityLookupBenchmark(GameTestHelper ctx) {
        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        Direction side = findItemSide(level, abs);
        ctx.assertTrue(side != null, "No side exposes capabilities");

        benchmarkLookup("item-capability", () -> Capabilities.ItemHandler.BLOCK.getCapability(level, abs, side));
        benchmarkLookup("item-storage", () -> ItemStorage.SIDED.find(level, abs, side));
        benchmarkLookup("fluid-capability", () -> Capabilities.FluidHandler.BLOCK.getCapability(level, abs, side));
        benchmarkLookup("fluid-storage", () -> FluidStorage.SIDED.find(level, abs, side));
        benchmarkLookup("energy-capability", () -> Capabilities.EnergyStorage.BLOCK.getCapability(level, abs, side));
        benchmarkLookup("energy-storage", () -> EnergyStorage.SIDED.find(level, abs, side));
        ctx.succeed();
    }

    private static void benchmarkLookup(String name, Runnable lookup) {
        for (int i = 0; i < 2000; i++) lookup.run();
        com.sun.management.ThreadMXBean threads = ManagementFactory.getThreadMXBean() instanceof com.sun.management.ThreadMXBean mx ? mx : null;
        long threadId = Thread.currentThread().threadId();
        long totalNanos = 0;
        long totalAllocated = 0;
        int rounds = 5;
        int iterations = 100_000;
        for (int round = 0; round < rounds; round++) {
            long allocatedBefore = threads == null ? 0 : threads.getThreadAllocatedBytes(threadId);
            long start = System.nanoTime();
            for (int i = 0; i < iterations; i++) lookup.run();
            totalNanos += System.nanoTime() - start;
            if (threads != null) totalAllocated += threads.getThreadAllocatedBytes(threadId) - allocatedBefore;
        }
        double ops = (double) rounds * iterations;
        System.out.printf("Graft benchmark: %s lookup=%.1fns/op alloc=%.1fB/op%n", name, totalNanos / ops, totalAllocated / ops);
    }


    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void itemBridgeWrappersReused(GameTestHelper ctx) {
        ItemStackHandler handler = new ItemStackHandler(1);
        ctx.assertTrue(ItemBridge.toStorage(handler) == ItemBridge.toStorage(handler),
                "ItemBridge.toStorage did not reuse the wrapper for the same handler");

        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        Direction side = findItemSide(level, abs);
        ctx.assertTrue(side != null, "No side exposes capabilities");
        Storage<ItemVariant> first = ItemStorage.SIDED.find(level, abs, side);
        Storage<ItemVariant> second = ItemStorage.SIDED.find(level, abs, side);
        ctx.assertTrue(first != null && first == second, "ItemStorage lookup did not reuse the cached wrapper");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void capabilityWrapperNotStaleAfterReplace(GameTestHelper ctx) {
        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        Direction side = findItemSide(level, abs);
        ctx.assertTrue(side != null, "No side exposes capabilities");
        Storage<ItemVariant> first = ItemStorage.SIDED.find(level, abs, side);
        IItemHandler firstHandler = Capabilities.ItemHandler.BLOCK.getCapability(level, abs, side);
        ctx.assertTrue(first != null && firstHandler != null, "Initial machine capabilities missing");

        ctx.setBlock(MACHINE_POS, Blocks.AIR);
        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        Direction newSide = findItemSide(level, abs);
        ctx.assertTrue(newSide != null, "Replaced machine exposes no capabilities");
        Storage<ItemVariant> second = ItemStorage.SIDED.find(level, abs, newSide);
        ctx.assertTrue(second != null, "Replaced machine has no Fabric item storage");
        ctx.assertTrue(first != second, "Item storage wrapper was reused for a new block entity");

        try (Transaction tx = Transaction.openOuter()) {
            long moved = second.insert(ItemVariant.of(Items.GLASS_PANE), 1, tx);
            ctx.assertTrue(moved == 1, "Replaced machine storage should accept 1 item, got " + moved);
            tx.commit();
        }
        IItemHandler newHandler = Capabilities.ItemHandler.BLOCK.getCapability(level, abs, newSide);
        ctx.assertTrue(containsItem(newHandler, Items.GLASS_PANE), "Inserted item did not reach the replaced machine");
        ctx.succeed();
    }


    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void fluidBridgeWrapperReused(GameTestHelper ctx) {
        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        Direction side = findItemSide(level, abs);
        ctx.assertTrue(side != null, "No side exposes capabilities");
        Storage<FluidVariant> first = FluidStorage.SIDED.find(level, abs, side);
        Storage<FluidVariant> second = FluidStorage.SIDED.find(level, abs, side);
        ctx.assertTrue(first != null && first == second, "FluidStorage lookup did not reuse the cached wrapper");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void fluidBridgePendingVisibleThroughSecondLookup(GameTestHelper ctx) {
        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        Direction side = findItemSide(level, abs);
        ctx.assertTrue(side != null, "No side exposes capabilities");
        IFluidHandler fluids = Capabilities.FluidHandler.BLOCK.getCapability(level, abs, side);
        Storage<FluidVariant> first = FluidStorage.SIDED.find(level, abs, side);
        ctx.assertTrue(fluids != null && first != null, "Fluid capability or storage missing");
        Fluid pinkSlime = ModuleCore.PINK_SLIME.getSourceFluid().get();
        FluidVariant variant = FluidVariant.of(pinkSlime);

        try (Transaction tx = Transaction.openOuter()) {
            long moved = first.insert(variant, 100L * 81L, tx);
            ctx.assertTrue(moved == 100L * 81L, "Pending insert should accept 100 mB, got " + moved);
            Storage<FluidVariant> second = FluidStorage.SIDED.find(level, abs, side);
            ctx.assertTrue(second != null, "Second fluid lookup returned null");
            long visible = 0;
            for (var view : second) {
                if (!view.isResourceBlank() && view.getResource().equals(variant)) visible += view.getAmount();
            }
            ctx.assertTrue(visible == 100L * 81L, "Empty tank did not report pending fluid amount: " + visible);
        }
        ctx.assertTrue(fluidAmount(fluids, pinkSlime) == 0, "Aborted pending insert changed the tank");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void energyBridgeWrapperReused(GameTestHelper ctx) {
        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        Direction side = findItemSide(level, abs);
        ctx.assertTrue(side != null, "No side exposes capabilities");
        EnergyStorage first = EnergyStorage.SIDED.find(level, abs, side);
        EnergyStorage second = EnergyStorage.SIDED.find(level, abs, side);
        ctx.assertTrue(first != null && first == second, "EnergyStorage lookup did not reuse the cached wrapper");
        ctx.succeed();
    }


    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void fluidStackRoundTripKeepsComponentsAndAmount(GameTestHelper ctx) {
        Fluid pinkSlime = ModuleCore.PINK_SLIME.getSourceFluid().get();
        FluidStack stack = new FluidStack(pinkSlime, 123);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Round trip"));
        var saved = stack.save(ctx.getLevel().registryAccess());
        FluidStack parsed = FluidStack.parse(ctx.getLevel().registryAccess(), saved).orElse(FluidStack.EMPTY);
        ctx.assertTrue(parsed.is(pinkSlime), "Fluid changed after round trip: " + parsed.getFluid());
        ctx.assertTrue(parsed.getAmount() == 123, "Amount changed after round trip: " + parsed.getAmount());
        ctx.assertTrue(parsed.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_NAME, null) != null,
                "Component was lost in fluid stack round trip");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void fluidTankFillDrainPartial(GameTestHelper ctx) {
        dev.xhyrom.graft.fluid.capability.template.FluidTank tank = new dev.xhyrom.graft.fluid.capability.template.FluidTank(1000);
        Fluid pinkSlime = ModuleCore.PINK_SLIME.getSourceFluid().get();
        FluidStack pink = new FluidStack(pinkSlime, 300);
        ctx.assertTrue(tank.fill(pink, IFluidHandler.FluidAction.SIMULATE) == 300, "Simulated fill should report 300");
        ctx.assertTrue(tank.getFluidAmount() == 0, "Simulated fill changed the tank");
        ctx.assertTrue(tank.fill(pink, IFluidHandler.FluidAction.EXECUTE) == 300, "Fill should accept 300");
        ctx.assertTrue(tank.getFluidAmount() == 300, "Tank should hold 300, holds " + tank.getFluidAmount());
        FluidStack simulatedDrain = tank.drain(100, IFluidHandler.FluidAction.SIMULATE);
        ctx.assertTrue(simulatedDrain.getAmount() == 100 && tank.getFluidAmount() == 300, "Simulated drain changed the tank");
        FluidStack drained = tank.drain(100, IFluidHandler.FluidAction.EXECUTE);
        ctx.assertTrue(drained.getAmount() == 100 && tank.getFluidAmount() == 200, "Drain should leave 200, holds " + tank.getFluidAmount());
        ctx.succeed();
    }


    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void itemStackHandlerSerializationAndLimits(GameTestHelper ctx) {
        ItemStackHandler handler = new ItemStackHandler(2);
        ItemStack stone = new ItemStack(Items.STONE, 64);
        ItemStack remainder = handler.insertItem(0, stone, false);
        ctx.assertTrue(remainder.isEmpty(), "64 stone should fit in an empty slot");
        ItemStack extra = handler.insertItem(0, new ItemStack(Items.STONE, 10), false);
        ctx.assertTrue(extra.getCount() == 10, "Full slot should reject extra stone, remainder " + extra.getCount());
        ItemStack five = handler.insertItem(1, new ItemStack(Items.STONE, 5), false);
        ctx.assertTrue(five.isEmpty(), "Second slot should accept 5 stone");

        ItemStack simulated = handler.extractItem(0, 10, true);
        ctx.assertTrue(simulated.getCount() == 10 && handler.getStackInSlot(0).getCount() == 64, "Simulated extract changed the slot");
        ItemStack extracted = handler.extractItem(0, 10, false);
        ctx.assertTrue(extracted.getCount() == 10 && handler.getStackInSlot(0).getCount() == 54, "Extract should leave 54 stone");

        var provider = ctx.getLevel().registryAccess();
        CompoundTag saved = handler.serializeNBT(provider);
        ItemStackHandler loaded = new ItemStackHandler(0);
        loaded.deserializeNBT(provider, saved);
        ctx.assertTrue(loaded.getSlots() == 2, "Loaded handler has wrong slot count: " + loaded.getSlots());
        ctx.assertTrue(loaded.getStackInSlot(0).getCount() == 54 && loaded.getStackInSlot(0).is(Items.STONE), "Loaded slot 0 mismatch");
        ctx.assertTrue(loaded.getStackInSlot(1).getCount() == 5 && loaded.getStackInSlot(1).is(Items.STONE), "Loaded slot 1 mismatch");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void energyStorageClampsAndSimulates(GameTestHelper ctx) {
        dev.xhyrom.graft.energy.EnergyStorage storage = new dev.xhyrom.graft.energy.EnergyStorage(1000, 100, 100);
        ctx.assertTrue(storage.receiveEnergy(50, true) == 50 && storage.getEnergyStored() == 0, "Simulated receive changed the storage");
        ctx.assertTrue(storage.receiveEnergy(50, false) == 50 && storage.getEnergyStored() == 50, "Receive 50 failed");
        ctx.assertTrue(storage.receiveEnergy(200, false) == 100 && storage.getEnergyStored() == 150, "Receive should clamp to maxReceive");
        ctx.assertTrue(storage.receiveEnergy(500, false) == 100 && storage.getEnergyStored() == 250, "Receive should respect room");
        ctx.assertTrue(storage.extractEnergy(30, true) == 30 && storage.getEnergyStored() == 250, "Simulated extract changed the storage");
        ctx.assertTrue(storage.extractEnergy(200, false) == 100 && storage.getEnergyStored() == 150, "Extract should clamp to maxExtract");
        ctx.assertTrue(storage.extractEnergy(200, false) == 100 && storage.getEnergyStored() == 50, "Second extract failed");
        ctx.assertTrue(storage.extractEnergy(200, false) == 50 && storage.getEnergyStored() == 0, "Extract should stop at stored energy");
        ctx.assertTrue(storage.receiveEnergy(40, false) == 40, "Receive 40 failed");
        var provider = ctx.getLevel().registryAccess();
        var saved = storage.serializeNBT(provider);
        dev.xhyrom.graft.energy.EnergyStorage loaded = new dev.xhyrom.graft.energy.EnergyStorage(1000, 100, 100);
        loaded.deserializeNBT(provider, saved);
        ctx.assertTrue(loaded.getEnergyStored() == 40, "Energy did not survive serialization: " + loaded.getEnergyStored());
        ctx.succeed();
    }


    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void itemBridgeDistinctWrappersSharePending(GameTestHelper ctx) {
        Object owner = new Object();
        class SharedOwnerHandler extends ItemStackHandler implements SlotMapped {
            SharedOwnerHandler() {
                super(2);
            }

            @Override
            public Object slotOwner(int slot) {
                return owner;
            }

            @Override
            public int ownerSlot(int slot) {
                return slot;
            }
        }
        SharedOwnerHandler firstHandler = new SharedOwnerHandler();
        SharedOwnerHandler secondHandler = new SharedOwnerHandler();
        SlottedStorage<ItemVariant> first = ItemBridge.toStorage(firstHandler);
        SlottedStorage<ItemVariant> second = ItemBridge.toStorage(secondHandler);
        ctx.assertTrue(first != second, "Distinct handlers should produce distinct wrappers");
        try (Transaction tx = Transaction.openOuter()) {
            long moved = first.getSlot(0).insert(ItemVariant.of(Items.STONE), 10, tx);
            ctx.assertTrue(moved == 10, "Insert should accept 10, got " + moved);
            ctx.assertTrue(second.getSlot(0).getAmount() == 10, "Distinct wrapper did not see pending insert: " + second.getSlot(0).getAmount());
        }
        ctx.assertTrue(firstHandler.getStackInSlot(0).isEmpty() && secondHandler.getStackInSlot(0).isEmpty(), "Aborted pending insert changed a handler");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void fluidBridgeDistinctWrappersSharePending(GameTestHelper ctx) {
        ctx.setBlock(MACHINE_POS, ModuleCore.DISSOLUTION_CHAMBER.getBlock());
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        Direction secondSide = null;
        Storage<FluidVariant> first = null;
        Storage<FluidVariant> second = null;
        for (Direction direction : Direction.values()) {
            if (Capabilities.FluidHandler.BLOCK.getCapability(level, abs, direction) == null) continue;
            Storage<FluidVariant> storage = FluidStorage.SIDED.find(level, abs, direction);
            if (storage == null) continue;
            if (first == null) {
                first = storage;
            } else if (storage != first) {
                secondSide = direction;
                second = storage;
                break;
            }
        }
        ctx.assertTrue(first != null && second != null, "Need two sides with distinct fluid wrappers (secondSide=" + secondSide + ")");
        IFluidHandler fluids = Capabilities.FluidHandler.BLOCK.getCapability(level, abs, secondSide);
        Fluid pinkSlime = ModuleCore.PINK_SLIME.getSourceFluid().get();
        FluidVariant variant = FluidVariant.of(pinkSlime);
        try (Transaction tx = Transaction.openOuter()) {
            long moved = first.insert(variant, 100L * 81L, tx);
            ctx.assertTrue(moved == 100L * 81L, "Pending insert should accept 100 mB, got " + moved);
            Storage<FluidVariant> secondAgain = FluidStorage.SIDED.find(level, abs, secondSide);
            long visible = 0;
            for (var view : secondAgain) {
                if (!view.isResourceBlank() && view.getResource().equals(variant)) visible += view.getAmount();
            }
            ctx.assertTrue(visible == 100L * 81L, "Second distinct wrapper did not see pending fluid: " + visible);
        }
        ctx.assertTrue(fluidAmount(fluids, pinkSlime) == 0, "Aborted pending insert changed the tank");
        ctx.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void fluidBridgeForeignStoragePartialDroplets(GameTestHelper ctx) {
        Fluid pinkSlime = ModuleCore.PINK_SLIME.getSourceFluid().get();
        FluidVariant variant = FluidVariant.of(pinkSlime);
        PartialDropletStorage storage = new PartialDropletStorage(variant);
        FluidStorage.SIDED.registerForBlocks((level, pos, state, blockEntity, side) -> storage, Blocks.TARGET);
        ctx.setBlock(MACHINE_POS, Blocks.TARGET);
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(MACHINE_POS);
        IFluidHandler handler = Capabilities.FluidHandler.BLOCK.getCapability(level, abs, Direction.UP);
        ctx.assertTrue(handler != null, "Foreign fluid storage wrapper missing");
        ctx.assertTrue(handler.getTankCapacity(0) == Integer.MAX_VALUE, "Capacity should clamp to int max, got " + handler.getTankCapacity(0));
        ctx.assertTrue(handler.getFluidInTank(0).getAmount() == Integer.MAX_VALUE, "Amount should clamp to int max, got " + handler.getFluidInTank(0).getAmount());
        long before = storage.amount();
        int filled = handler.fill(new FluidStack(pinkSlime, 100), IFluidHandler.FluidAction.EXECUTE);
        ctx.assertTrue(filled == 1, "Foreign partial-droplet storage should move only 1 mB, got " + filled);
        ctx.assertTrue(storage.amount() - before == 81, "Foreign storage should commit exactly 81 droplets, committed " + (storage.amount() - before));
        ctx.succeed();
    }


    private static Direction findItemSide(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (Capabilities.ItemHandler.BLOCK.getCapability(level, pos, direction) != null) return direction;
        }
        return null;
    }

    private static boolean containsItem(IItemHandler handler, net.minecraft.world.item.Item item) {
        if (handler == null) return false;
        for (int i = 0; i < handler.getSlots(); i++) {
            if (handler.getStackInSlot(i).is(item)) return true;
        }
        return false;
    }

    private static int insertIntoAnySlot(IItemHandler handler, ItemStack stack) {
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack remainder = handler.insertItem(i, stack.copy(), true);
            if (remainder.isEmpty()) {
                handler.insertItem(i, stack.copy(), false);
                return i;
            }
        }
        return -1;
    }

    private static int fluidAmount(IFluidHandler handler, Fluid fluid) {
        int total = 0;
        for (int i = 0; i < handler.getTanks(); i++) {
            if (handler.getFluidInTank(i).getFluid() == fluid) total += handler.getFluidInTank(i).getAmount();
        }
        return total;
    }

    private static final class PartialDropletStorage extends SnapshotParticipant<Long> implements Storage<FluidVariant> {
        private final FluidVariant variant;
        private final long capacity;
        private long amount;

        private PartialDropletStorage(FluidVariant variant) {
            this.variant = variant;
            this.amount = dev.xhyrom.graft.fluid.FluidBridge.DROPLETS_PER_MB * ((long) Integer.MAX_VALUE + 5L);
            this.capacity = this.amount + dev.xhyrom.graft.fluid.FluidBridge.DROPLETS_PER_MB * 1000L;
        }

        private long amount() {
            return this.amount;
        }

        @Override
        protected Long createSnapshot() {
            return this.amount;
        }

        @Override
        protected void readSnapshot(Long snapshot) {
            this.amount = snapshot;
        }

        @Override
        public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            if (!resource.equals(this.variant) || maxAmount <= 0 || this.amount >= this.capacity) return 0;
            long accepted = Math.min(Math.min(maxAmount, 100L), this.capacity - this.amount);
            if (accepted <= 0) return 0;
            this.updateSnapshots(transaction);
            this.amount += accepted;
            return accepted;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            return 0;
        }

        @Override
        public Iterator<StorageView<FluidVariant>> iterator() {
            return List.<StorageView<FluidVariant>>of(new StorageView<>() {
                @Override
                public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
                    return 0;
                }

                @Override
                public boolean isResourceBlank() {
                    return PartialDropletStorage.this.amount == 0;
                }

                @Override
                public FluidVariant getResource() {
                    return PartialDropletStorage.this.amount == 0 ? FluidVariant.blank() : PartialDropletStorage.this.variant;
                }

                @Override
                public long getAmount() {
                    return PartialDropletStorage.this.amount;
                }

                @Override
                public long getCapacity() {
                    return PartialDropletStorage.this.capacity;
                }
            }).iterator();
        }
    }
}

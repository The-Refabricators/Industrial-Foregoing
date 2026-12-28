package com.buuz135.industrial.gametest;

import dev.xhyrom.neoport.neoforge.capabilities.Capabilities;
import dev.xhyrom.neoport.neoforge.energy.IEnergyStorage;
import dev.xhyrom.neoport.neoforge.fluids.FluidStack;
import dev.xhyrom.neoport.neoforge.fluids.capability.IFluidHandler;
import dev.xhyrom.neoport.neoforge.items.IItemHandler;
import com.buuz135.industrial.block.core.tile.DissolutionChamberTile;
import com.buuz135.industrial.module.ModuleAgricultureHusbandry;
import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.module.ModuleTool;
import com.buuz135.industrial.utils.IFAttachments;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import team.reborn.energy.api.EnergyStorage;

import java.util.Optional;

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
        var method = dev.xhyrom.neoport.fml.util.ObfuscationReflectionHelper.findMethodWithReturnType(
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
}

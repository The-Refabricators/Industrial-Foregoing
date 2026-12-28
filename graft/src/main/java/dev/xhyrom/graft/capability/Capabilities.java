package dev.xhyrom.graft.capability;

import dev.xhyrom.graft.capability.transfer.WeakIdentityCache;
import dev.xhyrom.graft.energy.EnergyBridge;
import dev.xhyrom.graft.energy.IEnergyStorage;
import dev.xhyrom.graft.fluid.FluidBridge;
import dev.xhyrom.graft.fluid.capability.IFluidHandler;
import dev.xhyrom.graft.fluid.capability.IFluidHandlerItem;
import dev.xhyrom.graft.fluid.capability.wrapper.FluidBucketWrapper;
import dev.xhyrom.graft.item.IItemHandler;
import dev.xhyrom.graft.item.ItemBridge;
import dev.xhyrom.graft.item.wrapper.InvWrapper;
import dev.xhyrom.graft.item.wrapper.PlayerInvWrapper;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public final class Capabilities {
    private static final WeakIdentityCache<Entity, IItemHandler> ENTITY_INVENTORIES = new WeakIdentityCache<>();

    private Capabilities() {}

    public static final class EnergyStorage {
        public static final BlockCapability<IEnergyStorage, @Nullable Direction> BLOCK = BlockCapability.createSided(create("energy"), IEnergyStorage.class, EnergyBridge::findBlock);
        public static final EntityCapability<IEnergyStorage, @Nullable Direction> ENTITY = new EntityCapability<>(create("energy"), IEnergyStorage.class, (entity, side) -> null);
        public static final ItemCapability<IEnergyStorage, Void> ITEM = ItemCapability.createVoid(create("energy"), IEnergyStorage.class, EnergyBridge::findItem);

        private EnergyStorage() {}
    }

    public static final class FluidHandler {
        public static final BlockCapability<IFluidHandler, @Nullable Direction> BLOCK = BlockCapability.createSided(create("fluid_handler"), IFluidHandler.class, FluidBridge::findBlock);
        public static final EntityCapability<IFluidHandler, @Nullable Direction> ENTITY = new EntityCapability<>(create("fluid_handler"), IFluidHandler.class, (entity, side) -> null);
        public static final ItemCapability<IFluidHandlerItem, Void> ITEM = ItemCapability.createVoid(create("fluid_handler"), IFluidHandlerItem.class, stack -> {
            if (stack.getItem() instanceof BucketItem || stack.is(Items.MILK_BUCKET)) return new FluidBucketWrapper(stack);
            return FluidBridge.findItem(stack);
        });

        private FluidHandler() {}
    }

    public static final class ItemHandler {
        public static final BlockCapability<IItemHandler, @Nullable Direction> BLOCK = BlockCapability.createSided(create("item_handler"), IItemHandler.class, ItemBridge::findBlock);
        /** The whole inventory of an entity. */
        public static final EntityCapability<IItemHandler, Void> ENTITY = new EntityCapability<>(create("item_handler"), IItemHandler.class, (entity, unused) -> findEntityInventory(entity));
        /** The inventory that automation may use, for example of a chest minecart. */
        public static final EntityCapability<IItemHandler, @Nullable Direction> ENTITY_AUTOMATION = new EntityCapability<>(create("item_handler_automation"), IItemHandler.class,
                (entity, side) -> entity instanceof Player ? null : findEntityInventory(entity));
        public static final ItemCapability<IItemHandler, Void> ITEM = ItemCapability.createVoid(create("item_handler"), IItemHandler.class);

        private ItemHandler() {}
    }

    @Nullable
    private static IItemHandler findEntityInventory(Entity entity) {
        if (!(entity instanceof Player) && !(entity instanceof Container)) return null;
        return ENTITY_INVENTORIES.get(entity, key -> {
            if (key instanceof Player player) return new PlayerInvWrapper(player.getInventory());
            return new InvWrapper((Container) key);
        });
    }

    private static ResourceLocation create(String path) {
        return ResourceLocation.fromNamespaceAndPath("graft", path);
    }
}

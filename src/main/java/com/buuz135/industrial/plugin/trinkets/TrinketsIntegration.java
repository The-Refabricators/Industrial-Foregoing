package com.buuz135.industrial.plugin.trinkets;

import com.buuz135.industrial.module.ModuleTool;
import com.buuz135.industrial.plugin.TrinketsPlugin;
import com.hrznstudio.titanium.network.locator.PlayerInventoryFinder;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.Trinket;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import dev.emi.trinkets.api.client.TrinketRendererRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * The only class that directly touches the Trinkets API. It is loaded when the trinkets plugin runs.
 */
public final class TrinketsIntegration {

    private static final String BACK_GROUP = "chest";
    private static final String BACK_SLOT = "back";

    private TrinketsIntegration() {
    }

    public static Optional<TrinketInventory> getInventory(LivingEntity entity, String group, String slot) {
        return TrinketsApi.getTrinketComponent(entity)
                .map(component -> component.getInventory().get(group))
                .map(inventory -> inventory.get(slot));
    }

    public static ItemStack getStack(LivingEntity entity, int index) {
        TrinketInventory inventory = getInventory(entity, BACK_GROUP, BACK_SLOT).orElse(null);
        if (inventory == null || index >= inventory.getContainerSize()) return ItemStack.EMPTY;
        return inventory.getItem(index);
    }

    public static void setStack(LivingEntity entity, int index, ItemStack stack) {
        getInventory(entity, BACK_GROUP, BACK_SLOT).ifPresent(inventory -> {
            if (index < inventory.getContainerSize()) {
                inventory.setItem(index, stack);
                inventory.setChanged();
            }
        });
    }

    public static void registerFinder() {
        PlayerInventoryFinder.FINDERS.put(TrinketsPlugin.TRINKETS, new PlayerInventoryFinder(
                playerEntity -> getInventory(playerEntity, BACK_GROUP, BACK_SLOT).map(TrinketInventory::getContainerSize).orElse(0),
                TrinketsIntegration::getStack,
                TrinketsIntegration::setStack));
    }

    public static void registerTrinkets() {
        TrinketsApi.registerTrinket(ModuleTool.INFINITY_BACKPACK.get(), new Trinket() {
            @Override
            public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
                ModuleTool.INFINITY_BACKPACK.get().inventoryTick(stack, entity.level(), entity, 0, false);
            }
        });
        TrinketsApi.registerTrinket(ModuleTool.MEAT_FEEDER.get(), new Trinket() {
            @Override
            public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
                ModuleTool.MEAT_FEEDER.get().inventoryTick(stack, entity.level(), entity, 0, false);
            }
        });
    }

    public static void registerRenderers() {
        TrinketRendererRegistry.registerRenderer(ModuleTool.INFINITY_BACKPACK.get(), new InfinityBackpackRenderer());
    }
}

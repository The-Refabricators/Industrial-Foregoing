package com.buuz135.industrial.gametest;

import com.buuz135.industrial.item.infinity.item.ItemInfinityBackpack;
import com.buuz135.industrial.item.MeatFeederItem;
import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.module.ModuleTool;
import com.buuz135.industrial.utils.IFFakePlayer;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.Trinket;
import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import dev.xhyrom.neoport.neoforge.fluids.FluidStack;
import dev.xhyrom.neoport.neoforge.fluids.capability.IFluidHandler;

import java.util.Optional;
import java.util.UUID;

/**
 * Exercises the Trinkets integration; only loaded when the trinkets mod is present.
 */
final class TrinketsGameTestHelper {

    private TrinketsGameTestHelper() {
    }

    static void run(GameTestHelper ctx) {
        ServerLevel level = ctx.getLevel();
        IFFakePlayer player = new IFFakePlayer(level, UUID.randomUUID().toString());

        Optional<TrinketComponent> maybeComponent = TrinketsApi.getTrinketComponent(player);
        ctx.assertTrue(maybeComponent.isPresent(), "Trinket component missing on player");
        TrinketComponent component = maybeComponent.get();

        TrinketInventory back = component.getInventory().get("chest").get("back");
        ctx.assertTrue(back != null && back.getContainerSize() >= 1, "Trinkets chest/back slot is unavailable");

        // The tag that validates the back slot accepts the Infinity Backpack.
        ItemStack backpack = new ItemStack(ModuleTool.INFINITY_BACKPACK.get());
        SlotReference backRef = new SlotReference(back, 0);
        ctx.assertTrue(TrinketsApi.evaluatePredicateSet(back.getSlotType().getValidatorPredicates(), backpack, backRef, player),
                "Backpack is not valid for the Trinkets back slot");
        back.setItem(0, backpack);
        back.setChanged();

        ctx.assertTrue(ItemInfinityBackpack.findFirstBackpack(player).isPresent(), "Backpack in the trinket slot is not found by the backpack locator");
        ctx.assertTrue(ItemInfinityBackpack.findAllBackpacks(player).stream().anyMatch(target -> target.getName().equals("trinkets")),
                "Backpack locator does not report the trinkets finder");

        // Ticking the trinket runs the backpack's inventory logic (magnet pulls a nearby item).
        IFluidHandler backpackFluid = dev.xhyrom.neoport.neoforge.capabilities.Capabilities.FluidHandler.ITEM.getCapability(backpack, null);
        ctx.assertTrue(backpackFluid != null, "Backpack has no fluid capability");
        int biofuel = backpackFluid.fill(new FluidStack(ModuleCore.BIOFUEL.getSourceFluid().get(), 1000), IFluidHandler.FluidAction.EXECUTE);
        ctx.assertTrue(biofuel > 0, "Could not fill the backpack with biofuel: " + biofuel);
        ItemEntity drop = new ItemEntity(level, player.getX() + 2.0, player.getY(), player.getZ(), new ItemStack(ModuleCore.PLASTIC.get()));
        drop.setPickUpDelay(0);
        level.addFreshEntity(drop);
        Trinket backpackTrinket = TrinketsApi.getTrinket(backpack.getItem());
        backpackTrinket.tick(backpack, backRef, player);
        ctx.assertTrue(drop.position().distanceTo(player.position()) < 1.0, "Backpack trinket tick did not pull a nearby dropped item");

        // Meat Feeder in the head/hat slot feeds the wearer from stored meat.
        TrinketInventory head = component.getInventory().get("head").get("hat");
        ctx.assertTrue(head != null && head.getContainerSize() >= 1, "Trinkets head/hat slot is unavailable");
        ItemStack feeder = new ItemStack(ModuleTool.MEAT_FEEDER.get());
        SlotReference headRef = new SlotReference(head, 0);
        ctx.assertTrue(TrinketsApi.evaluatePredicateSet(head.getSlotType().getValidatorPredicates(), feeder, headRef, player),
                "Meat Feeder is not valid for the Trinkets head slot");
        IFluidHandler feederFluid = dev.xhyrom.neoport.neoforge.capabilities.Capabilities.FluidHandler.ITEM.getCapability(feeder, null);
        ctx.assertTrue(feederFluid != null, "Meat Feeder has no fluid capability");
        int filled = feederFluid.fill(new FluidStack(ModuleCore.MEAT.getSourceFluid().get(), 800), IFluidHandler.FluidAction.EXECUTE);
        ctx.assertTrue(filled == 800, "Could not fill Meat Feeder: " + filled);
        head.setItem(0, feeder);
        head.setChanged();
        player.getFoodData().setFoodLevel(10);
        player.getFoodData().setSaturation(0.0f);
        TrinketsApi.getTrinket(feeder.getItem()).tick(feeder, headRef, player);
        ctx.assertTrue(player.getFoodData().getFoodLevel() == 11, "Meat Feeder trinket tick did not feed the wearer: food=" + player.getFoodData().getFoodLevel());
        ctx.assertTrue(((MeatFeederItem) feeder.getItem()).getFilledAmount(feeder) == 400, "Meat Feeder did not consume meat: " + ((MeatFeederItem) feeder.getItem()).getFilledAmount(feeder));
    }
}

package dev.xhyrom.neoport.mixin;

import dev.xhyrom.neoport.neoforge.capabilities.ItemCapability;
import dev.xhyrom.neoport.neoforge.common.ItemAbility;
import dev.xhyrom.neoport.neoforge.common.extensions.IItemStackExtension;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Supplier;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements IItemStackExtension {

    private ItemStack neoport$self() {
        return (ItemStack) (Object) this;
    }

    // Each extension method is implemented concretely on ItemStack rather than inherited as an interface
    // default, so another mod that injects its own ItemStack extension interface cannot cause a
    // Conflicting default methods IncompatibleClassChangeError on Fabric.
    @Override
    public <T, C> T getCapability(ItemCapability<T, C> capability, C context) {
        return capability.getCapability(neoport$self(), context);
    }

    @Override
    public <T> T getCapability(ItemCapability<T, Void> capability) {
        return capability.getCapability(neoport$self(), null);
    }

    @Override
    public <T> T get(Supplier<? extends DataComponentType<? extends T>> type) {
        return neoport$self().get(type.get());
    }

    @Override
    public <T> T getOrDefault(Supplier<? extends DataComponentType<? extends T>> type, T defaultValue) {
        return neoport$self().getOrDefault(type.get(), defaultValue);
    }

    @Override
    public boolean has(Supplier<? extends DataComponentType<?>> type) {
        return neoport$self().has(type.get());
    }

    @Override
    public <T> T set(Supplier<? extends DataComponentType<? super T>> type, @Nullable T value) {
        return neoport$self().set(type.get(), value);
    }

    @Override
    public <T> T remove(Supplier<? extends DataComponentType<? extends T>> type) {
        return neoport$self().remove(type.get());
    }

    @Override
    public int getBurnTime(@Nullable RecipeType<?> recipeType) {
        Integer time = neoport$self().isEmpty() ? null : FuelRegistry.INSTANCE.get(neoport$self().getItem());
        return time == null ? 0 : time;
    }

    @Override
    public boolean hasCraftingRemainingItem() {
        return !neoport$self().getRecipeRemainder().isEmpty();
    }

    @Override
    public ItemStack getCraftingRemainingItem() {
        return neoport$self().getRecipeRemainder();
    }

    @Override
    public FoodProperties getFoodProperties(@Nullable LivingEntity entity) {
        return neoport$self().get(DataComponents.FOOD);
    }

    @Override
    public boolean supportsEnchantment(Holder<Enchantment> enchantment) {
        return neoport$self().canBeEnchantedWith(enchantment, EnchantingContext.ACCEPTABLE);
    }

    @Override
    public boolean isBookEnchantable(ItemStack book) {
        return neoport$self().getItem().isBookEnchantable(neoport$self(), book);
    }

    @Override
    public boolean canPerformAction(ItemAbility itemAbility) {
        return neoport$self().getItem().canPerformAction(neoport$self(), itemAbility);
    }

    @WrapOperation(method = {
            "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V",
            "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;getDefaultAttributeModifiers()Lnet/minecraft/world/item/component/ItemAttributeModifiers;"))
    private ItemAttributeModifiers neoport$modifiersOfStack(Item item, Operation<ItemAttributeModifiers> original) {
        return item.getDefaultAttributeModifiers((ItemStack) (Object) this);
    }

    /** Vanilla compares the holder itself, which never matches a {@link dev.xhyrom.neoport.neoforge.registries.DeferredHolder}. */
    @ModifyReturnValue(method = "is(Lnet/minecraft/core/Holder;)Z", at = @At("RETURN"))
    private boolean neoport$isHeldItem(boolean original, Holder<Item> holder) {
        return original || ((ItemStack) (Object) this).getItem() == holder.value();
    }
}

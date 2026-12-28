package dev.xhyrom.graft.mixin;

import dev.xhyrom.graft.capability.ItemCapability;
import dev.xhyrom.graft.item.ItemAbility;
import dev.xhyrom.graft.extension.IItemStackExtension;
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

    private ItemStack graft$self() {
        return (ItemStack) (Object) this;
    }

    // Each extension method is implemented concretely on ItemStack rather than inherited as an interface
    // default, so another mod that injects its own ItemStack extension interface cannot cause a
    // Conflicting default methods IncompatibleClassChangeError on Fabric.
    @Override
    public <T, C> T getCapability(ItemCapability<T, C> capability, C context) {
        return capability.getCapability(graft$self(), context);
    }

    @Override
    public <T> T getCapability(ItemCapability<T, Void> capability) {
        return capability.getCapability(graft$self(), null);
    }

    @Override
    public <T> T get(Supplier<? extends DataComponentType<? extends T>> type) {
        return graft$self().get(type.get());
    }

    @Override
    public <T> T getOrDefault(Supplier<? extends DataComponentType<? extends T>> type, T defaultValue) {
        return graft$self().getOrDefault(type.get(), defaultValue);
    }

    @Override
    public boolean has(Supplier<? extends DataComponentType<?>> type) {
        return graft$self().has(type.get());
    }

    @Override
    public <T> T set(Supplier<? extends DataComponentType<? super T>> type, @Nullable T value) {
        return graft$self().set(type.get(), value);
    }

    @Override
    public <T> T remove(Supplier<? extends DataComponentType<? extends T>> type) {
        return graft$self().remove(type.get());
    }

    @Override
    public int getBurnTime(@Nullable RecipeType<?> recipeType) {
        Integer time = graft$self().isEmpty() ? null : FuelRegistry.INSTANCE.get(graft$self().getItem());
        return time == null ? 0 : time;
    }

    @Override
    public boolean hasCraftingRemainingItem() {
        return !graft$self().getRecipeRemainder().isEmpty();
    }

    @Override
    public ItemStack getCraftingRemainingItem() {
        return graft$self().getRecipeRemainder();
    }

    @Override
    public FoodProperties getFoodProperties(@Nullable LivingEntity entity) {
        return graft$self().get(DataComponents.FOOD);
    }

    @Override
    public boolean supportsEnchantment(Holder<Enchantment> enchantment) {
        return graft$self().canBeEnchantedWith(enchantment, EnchantingContext.ACCEPTABLE);
    }

    @Override
    public boolean isBookEnchantable(ItemStack book) {
        return graft$self().getItem().isBookEnchantable(graft$self(), book);
    }

    @Override
    public boolean canPerformAction(ItemAbility itemAbility) {
        return graft$self().getItem().canPerformAction(graft$self(), itemAbility);
    }

    @WrapOperation(method = {
            "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V",
            "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;getDefaultAttributeModifiers()Lnet/minecraft/world/item/component/ItemAttributeModifiers;"))
    private ItemAttributeModifiers graft$modifiersOfStack(Item item, Operation<ItemAttributeModifiers> original) {
        return item.getDefaultAttributeModifiers((ItemStack) (Object) this);
    }

    /** Vanilla compares the holder itself, which never matches a {@link dev.xhyrom.graft.registry.DeferredHolder}. */
    @ModifyReturnValue(method = "is(Lnet/minecraft/core/Holder;)Z", at = @At("RETURN"))
    private boolean graft$isHeldItem(boolean original, Holder<Item> holder) {
        return original || ((ItemStack) (Object) this).getItem() == holder.value();
    }
}

package dev.xhyrom.graft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.xhyrom.graft.capability.ItemCapability;
import dev.xhyrom.graft.extension.IItemStackExtension;
import dev.xhyrom.graft.item.ItemAbility;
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

    // Concrete overrides prevent conflicting default methods with other mods' ItemStack extension interfaces.
    @Override
    public <T, C> T getCapability(ItemCapability<T, C> capability, C context) {
        return capability.getCapability(this.graft$self(), context);
    }

    @Override
    public <T> T getCapability(ItemCapability<T, Void> capability) {
        return capability.getCapability(this.graft$self(), null);
    }

    @Override
    public <T> T get(Supplier<? extends DataComponentType<? extends T>> type) {
        return this.graft$self().get(type.get());
    }

    @Override
    public <T> T getOrDefault(Supplier<? extends DataComponentType<? extends T>> type, T defaultValue) {
        return this.graft$self().getOrDefault(type.get(), defaultValue);
    }

    @Override
    public boolean has(Supplier<? extends DataComponentType<?>> type) {
        return this.graft$self().has(type.get());
    }

    @Override
    public <T> T set(Supplier<? extends DataComponentType<? super T>> type, @Nullable T value) {
        return this.graft$self().set(type.get(), value);
    }

    @Override
    public <T> T remove(Supplier<? extends DataComponentType<? extends T>> type) {
        return this.graft$self().remove(type.get());
    }

    @Override
    public int getBurnTime(@Nullable RecipeType<?> recipeType) {
        Integer time = this.graft$self().isEmpty() ? null : FuelRegistry.INSTANCE.get(this.graft$self().getItem());
        return time == null ? 0 : time;
    }

    @Override
    public boolean hasCraftingRemainingItem() {
        return !this.graft$self().getRecipeRemainder().isEmpty();
    }

    @Override
    public ItemStack getCraftingRemainingItem() {
        return this.graft$self().getRecipeRemainder();
    }

    @Override
    public FoodProperties getFoodProperties(@Nullable LivingEntity entity) {
        return this.graft$self().get(DataComponents.FOOD);
    }

    @Override
    public boolean supportsEnchantment(Holder<Enchantment> enchantment) {
        return this.graft$self().canBeEnchantedWith(enchantment, EnchantingContext.ACCEPTABLE);
    }

    @Override
    public boolean isBookEnchantable(ItemStack book) {
        return this.graft$self().getItem().isBookEnchantable(this.graft$self(), book);
    }

    @Override
    public boolean canPerformAction(ItemAbility ability) {
        return this.graft$self().getItem().canPerformAction(this.graft$self(), ability);
    }

    @WrapOperation(method = {
            "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V",
            "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;getDefaultAttributeModifiers()Lnet/minecraft/world/item/component/ItemAttributeModifiers;"))
    private ItemAttributeModifiers graft$modifiersOfStack(Item item, Operation<ItemAttributeModifiers> original) {
        return item.getDefaultAttributeModifiers(this.graft$self());
    }

    /** Vanilla compares the holder object, which never matches a deferred holder. */
    @ModifyReturnValue(method = "is(Lnet/minecraft/core/Holder;)Z", at = @At("RETURN"))
    private boolean graft$isHeldItem(boolean original, Holder<Item> holder) {
        return original || this.graft$self().getItem() == holder.value();
    }
}

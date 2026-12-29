package com.buuz135.industrial.plugin.jei.generator;

import net.minecraft.world.item.ItemStack;

public record PitifulGeneratorFuel(ItemStack fuel, int burnTicks, long totalEnergy) {
}

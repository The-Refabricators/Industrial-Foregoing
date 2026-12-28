package dev.xhyrom.graft.event;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public final class EventHooks {
    private EventHooks() {}

    public static boolean onPotionAttemptBrew(NonNullList<ItemStack> input) {
        return false;
    }

    public static void onPotionBrewed(NonNullList<ItemStack> input) {
    }

    public static void finalizeMobSpawn(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        mob.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }
}

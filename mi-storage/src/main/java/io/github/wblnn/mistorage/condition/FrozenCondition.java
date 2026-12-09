package io.github.wblnn.mistorage.condition;

import io.github.muxue1230.mi.api.storage.StorageCondition;
import io.github.muxue1230.mi.api.storage.StorageEnvironment;
import io.github.muxue1230.mi.api.unit.Temperature;
import io.github.wblnn.mistorage.MiStorageIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 冻结条件（mi_storage:frozen）：环境温度不高于 -18°C 时生效。
 */
public final class FrozenCondition implements StorageCondition {
    public static final ResourceLocation ID = MiStorageIds.id("frozen");
    public static final int THRESHOLD = Temperature.ofCelsius(-18.0);

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public boolean appliesTo(ItemStack stack) {
        return stack != null && !stack.isEmpty();
    }

    @Override
    public boolean test(StorageEnvironment env, ItemStack stack) {
        return env != null && env.temperature() <= THRESHOLD;
    }
}

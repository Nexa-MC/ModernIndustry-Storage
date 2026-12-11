package io.github.wblnn.mistorage.neoforge;

import com.mojang.serialization.Codec;
import io.github.wblnn.mistorage.MiStorageIds;
import net.minecraft.core.component.DataComponentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.UUID;

/** 数据组件：满托物品携带 mi_storage:pallet_id，指向 PalletRegistry 里的记录。 */
public final class MiStorageDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(MiStorageIds.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> PALLET_ID =
            DATA_COMPONENTS.registerComponentType("pallet_id",
                    builder -> builder.persistent(Codec.STRING.xmap(UUID::fromString, UUID::toString)));

    private MiStorageDataComponents() {}
}
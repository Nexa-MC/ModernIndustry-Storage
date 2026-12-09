package io.github.wblnn.mistorage;

import io.github.muxue1230.mi.api.MiApi;
import io.github.wblnn.mistorage.condition.FrozenCondition;
import io.github.wblnn.mistorage.logic.RackLogic;
import io.github.wblnn.mistorage.plc.LocQueryCommand;
import io.github.wblnn.mistorage.port.StorageInventoryProvider;

/**
 * MI: Storage 的公共注册入口。只依赖 mi-api 与原版类，不引用 Core 实现包。
 */
public final class MiStorage {
    private MiStorage() {}

    public static void init() {
        MiApi.structures().registerLogicType(MiStorageIds.id("rack"), RackLogic::new);
        MiApi.inventory().registerProvider(10, StorageInventoryProvider.INSTANCE);
        MiApi.storage().registerCondition(new FrozenCondition());
        MiApi.plc().registerCommand(new LocQueryCommand());
    }
}

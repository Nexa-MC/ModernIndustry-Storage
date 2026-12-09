package io.github.wblnn.mistorage.port;

import io.github.muxue1230.mi.api.inventory.InventoryProvider;
import io.github.muxue1230.mi.api.inventory.InventoryView;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

/**
 * 仓储整库视图提供者（priority 10，优先于 Core 的单方块能力）。
 * WP4 之前不产出内容，但注册本身是 S0 验收项。
 */
public final class StorageInventoryProvider implements InventoryProvider {
    public static final StorageInventoryProvider INSTANCE = new StorageInventoryProvider();

    private StorageInventoryProvider() {}

    @Override
    public InventoryView view(ServerLevel level, BlockPos pos, Direction side) {
        return InventoryView.EMPTY;
    }
}

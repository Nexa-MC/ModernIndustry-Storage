package io.github.wblnn.mistorage.port;

import io.github.muxue1230.mi.api.inventory.InventoryProvider;
import io.github.muxue1230.mi.api.inventory.InventoryView;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 仓储整库视图提供者（priority 10，优先于 Core 的单方块能力）。
 *
 * <p>WP4 之前还没有真正的控制器方块实体，所以这里用一张「位置 → 视图」的绑定表顶替：
 * 控制器成型时绑定自己的整库视图，拆除时解绑。绑定是运行期状态，不存档。</p>
 */
public final class StorageInventoryProvider implements InventoryProvider {
    public static final StorageInventoryProvider INSTANCE = new StorageInventoryProvider();

    private static final Map<String, InventoryView> BOUND = new ConcurrentHashMap<>();

    private StorageInventoryProvider() {}

    private static String key(ServerLevel level, BlockPos pos) {
        return level.dimension().location() + "@" + pos.asLong();
    }

    /** 绑定某仓位的整库视图；控制器成型时调用。传 null 等价于解绑。 */
    public static void bind(ServerLevel level, BlockPos pos, InventoryView view) {
        if (view == null) {
            BOUND.remove(key(level, pos));
        } else {
            BOUND.put(key(level, pos), view);
        }
    }

    /** 解绑；控制器拆除或失效时调用。 */
    public static void unbind(ServerLevel level, BlockPos pos) {
        BOUND.remove(key(level, pos));
    }

    @Override
    public InventoryView view(ServerLevel level, BlockPos pos, Direction side) {
        InventoryView bound = BOUND.get(key(level, pos));
        return bound == null ? InventoryView.EMPTY : bound;
    }
}

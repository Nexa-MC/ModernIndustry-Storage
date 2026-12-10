package io.github.wblnn.mistorage.neoforge;

import io.github.wblnn.mistorage.MiStorageIds;
import io.github.wblnn.mistorage.port.AccessPortBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 方块注册表。正式注册的实例才能取 BlockState，测试与运行期都走这里。 */
public final class MiStorageBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MiStorageIds.MOD_ID);

    /** 存取口：变体 input=true 为进料口，false 为出料口。 */
    public static final DeferredBlock<AccessPortBlock> ACCESS_PORT = BLOCKS.register("access_port",
            () -> new AccessPortBlock(BlockBehaviour.Properties.of().strength(2.0f)));

    private MiStorageBlocks() {}
}
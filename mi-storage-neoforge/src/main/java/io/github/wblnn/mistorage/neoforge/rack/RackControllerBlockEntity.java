package io.github.wblnn.mistorage.neoforge.rack;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** 货架控制器方块实体：C1 只承载结构身份，库位状态在 C2 接入。 */
public class RackControllerBlockEntity extends BlockEntity {
    public RackControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
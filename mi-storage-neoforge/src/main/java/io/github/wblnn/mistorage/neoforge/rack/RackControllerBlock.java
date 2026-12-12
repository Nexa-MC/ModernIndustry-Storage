package io.github.wblnn.mistorage.neoforge.rack;

import com.mojang.serialization.MapCodec;
import io.github.wblnn.mistorage.neoforge.MiStorageBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 托盘货架控制器：多方块的主方块，结构 JSON 指向本方块。 */
public class RackControllerBlock extends BaseEntityBlock {
    public static final MapCodec<RackControllerBlock> CODEC = simpleCodec(RackControllerBlock::new);

    public RackControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RackControllerBlockEntity(MiStorageBlockEntities.RACK_CONTROLLER.get(), pos, state);
    }
}
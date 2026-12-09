package io.github.wblnn.mistorage.port;

import io.github.muxue1230.mi.api.multiblock.PortBlock;
import io.github.muxue1230.mi.api.multiblock.PortRole;
import io.github.muxue1230.mi.api.multiblock.PortType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import java.util.Optional;

/**
 * 存取口方块：单个方块实体 + 变体决定固定角色（input=true 为进料口）。
 * 未成型时端点关闭（见 {@link AccessPortEndpoint}）。
 */
public final class AccessPortBlock extends Block implements PortBlock {
    public static final BooleanProperty INPUT = BooleanProperty.create("input");

    public AccessPortBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(INPUT, Boolean.TRUE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(INPUT);
    }

    @Override
    public PortType portType(BlockState state) {
        return PortType.ITEM;
    }

    @Override
    public Optional<PortRole> fixedRole(BlockState state) {
        return Optional.of(state.getValue(INPUT) ? PortRole.INPUT : PortRole.OUTPUT);
    }
}
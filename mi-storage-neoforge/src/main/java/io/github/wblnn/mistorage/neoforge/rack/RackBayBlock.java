package io.github.wblnn.mistorage.neoforge.rack;

import io.github.muxue1230.mi.api.capability.CapabilitySet;
import io.github.muxue1230.mi.api.multiblock.ModuleBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** 货架段：多方块成员，无方块实体（库位索引都在控制器上）。 */
public class RackBayBlock extends Block implements ModuleBlock {
    public static final ResourceLocation MODULE_TYPE = ResourceLocation.fromNamespaceAndPath("mi_storage", "rack_bay");

    public RackBayBlock(Properties properties) {
        super(properties);
    }

    @Override
    public ResourceLocation moduleType(BlockState state) {
        return MODULE_TYPE;
    }

    @Override
    public CapabilitySet capabilities(BlockState state) {
        return CapabilitySet.EMPTY;
    }
}
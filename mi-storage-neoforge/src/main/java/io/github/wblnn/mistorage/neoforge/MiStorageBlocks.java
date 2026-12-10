package io.github.wblnn.mistorage.neoforge;

import io.github.wblnn.mistorage.MiStorageIds;
import io.github.wblnn.mistorage.neoforge.block.CrateTier;
import io.github.wblnn.mistorage.neoforge.block.IndustrialCrateBlock;
import io.github.wblnn.mistorage.port.AccessPortBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 方块与方块物品注册。 */
public final class MiStorageBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MiStorageIds.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MiStorageIds.MOD_ID);

    /** 存取口：input=true 为进料口，false 为出料口。 */
    public static final DeferredBlock<AccessPortBlock> ACCESS_PORT = BLOCKS.register("access_port",
            () -> new AccessPortBlock(BlockBehaviour.Properties.of().strength(2.0f)));

    /** 工业箱三档。 */
    public static final DeferredBlock<IndustrialCrateBlock> CRATE_IRON =
            registerCrate("industrial_crate_iron", CrateTier.IRON, 3.0f);
    public static final DeferredBlock<IndustrialCrateBlock> CRATE_STEEL =
            registerCrate("industrial_crate_steel", CrateTier.STEEL, 4.0f);
    public static final DeferredBlock<IndustrialCrateBlock> CRATE_STAINLESS =
            registerCrate("industrial_crate_stainless", CrateTier.STAINLESS, 5.0f);

    private static DeferredBlock<IndustrialCrateBlock> registerCrate(String name, CrateTier tier, float hardness) {
        DeferredBlock<IndustrialCrateBlock> block = BLOCKS.register(name,
                () -> new IndustrialCrateBlock(BlockBehaviour.Properties.of().strength(hardness), tier));
        ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    static {
        ITEMS.registerSimpleBlockItem(ACCESS_PORT);
    }

    private MiStorageBlocks() {}
}
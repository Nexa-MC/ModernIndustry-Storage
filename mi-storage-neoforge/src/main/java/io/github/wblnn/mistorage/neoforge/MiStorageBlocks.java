package io.github.wblnn.mistorage.neoforge;

import io.github.wblnn.mistorage.MiStorageIds;
import io.github.wblnn.mistorage.neoforge.block.CrateTier;
import io.github.wblnn.mistorage.neoforge.block.IndustrialCrateBlock;
import io.github.wblnn.mistorage.neoforge.pallet.PalletBlock;
import io.github.wblnn.mistorage.neoforge.pallet.PalletItem;
import io.github.wblnn.mistorage.port.AccessPortBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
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

    /** 托盘 / 物料笼：物品带 mi_storage:pallet_id 即为一托，容量 16 / 27 堆。 */
    public static final DeferredItem<PalletItem> PALLET_ITEM =
            ITEMS.registerItem("pallet", props -> new PalletItem(props, 16), new net.minecraft.world.item.Item.Properties());
    public static final DeferredItem<PalletItem> CAGE_ITEM =
            ITEMS.registerItem("cage", props -> new PalletItem(props, 27), new net.minecraft.world.item.Item.Properties());

    public static final DeferredBlock<PalletBlock> PALLET = BLOCKS.register("pallet",
            () -> new PalletBlock(BlockBehaviour.Properties.of().strength(1.0f), PALLET_ITEM));
    public static final DeferredBlock<PalletBlock> CAGE = BLOCKS.register("cage",
            () -> new PalletBlock(BlockBehaviour.Properties.of().strength(1.0f), CAGE_ITEM));

    static {
        ITEMS.registerSimpleBlockItem(ACCESS_PORT);
        ITEMS.registerSimpleBlockItem(PALLET);
        ITEMS.registerSimpleBlockItem(CAGE);
    }

    private MiStorageBlocks() {}
}
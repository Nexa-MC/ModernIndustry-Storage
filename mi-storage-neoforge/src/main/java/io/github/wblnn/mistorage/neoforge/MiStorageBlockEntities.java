package io.github.wblnn.mistorage.neoforge;

import io.github.wblnn.mistorage.MiStorageIds;

import io.github.wblnn.mistorage.neoforge.block.CrateBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 方块实体类型注册。 */
public final class MiStorageBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MiStorageIds.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrateBlockEntity>> CRATE =
            BLOCK_ENTITIES.register("industrial_crate", () -> BlockEntityType.Builder.of(
                    CrateBlockEntity::new,
                    MiStorageBlocks.CRATE_IRON.get(),
                    MiStorageBlocks.CRATE_STEEL.get(),
                    MiStorageBlocks.CRATE_STAINLESS.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<io.github.wblnn.mistorage.neoforge.pallet.PalletBlockEntity>> PALLET =
            BLOCK_ENTITIES.register("pallet", MiStorageBlockEntities::createPalletType);

    private static BlockEntityType<io.github.wblnn.mistorage.neoforge.pallet.PalletBlockEntity> createPalletType() {

        return BlockEntityType.Builder.of(
                (pos, state) -> new io.github.wblnn.mistorage.neoforge.pallet.PalletBlockEntity(PALLET.get(), pos, state),
                MiStorageBlocks.PALLET.get(),
                MiStorageBlocks.CAGE.get()
        ).build(null);
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<io.github.wblnn.mistorage.neoforge.rack.RackControllerBlockEntity>> RACK_CONTROLLER =
            BLOCK_ENTITIES.register("rack_controller", MiStorageBlockEntities::createRackControllerType);

    private static BlockEntityType<io.github.wblnn.mistorage.neoforge.rack.RackControllerBlockEntity> createRackControllerType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new io.github.wblnn.mistorage.neoforge.rack.RackControllerBlockEntity(RACK_CONTROLLER.get(), pos, state),
                MiStorageBlocks.RACK_CONTROLLER.get()
        ).build(null);
    }

    private MiStorageBlockEntities() {}
}
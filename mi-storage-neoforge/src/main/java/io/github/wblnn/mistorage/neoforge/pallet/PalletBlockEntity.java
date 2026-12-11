package io.github.wblnn.mistorage.neoforge.pallet;

import io.github.wblnn.mistorage.data.PalletRecord;
import io.github.wblnn.mistorage.data.PalletRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/**
 * 托盘方块实体：只持有 UUID，内容与批次都在 {@link PalletRegistry} 里。
 * 不存物品栈，所以「一托一物」由登记簿保证。
 */
public class PalletBlockEntity extends BlockEntity {
    private UUID palletId;
    /** 掉落是否已经发生过（避免 playerWillDestroy 与 onRemove 双掉）。 */
    private boolean dropped;

    public PalletBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean dropped() {
        return dropped;
    }

    /** 标记已掉落并返回本次是否应该真的掉。 */
    public boolean markDropped() {
        if (dropped) {
            return false;
        }
        dropped = true;
        return true;
    }

    public UUID palletId() {
        return palletId;
    }

    public void setPalletId(UUID id) {
        this.palletId = id;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    /** 当前托盘记录；没有 UUID 或记录已被删除时为 null。 */
    public PalletRecord record() {
        if (palletId == null || !(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return null;
        }
        return PalletRegistry.get(serverLevel).get(palletId);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (palletId != null) {
            tag.putUUID("PalletId", palletId);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        palletId = tag.hasUUID("PalletId") ? tag.getUUID("PalletId") : null;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
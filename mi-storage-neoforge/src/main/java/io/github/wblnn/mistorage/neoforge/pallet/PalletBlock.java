package io.github.wblnn.mistorage.neoforge.pallet;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * 托盘 / 物料笼方块：放置时从物品的 pallet_id 组件绑定记录，拾起时原样带回组件。
 */
public class PalletBlock extends BaseEntityBlock {
    public static final MapCodec<PalletBlock> CODEC = simpleCodec(PalletBlock::new);

    private final java.util.function.Supplier<PalletItem> item;

    /** codec 用：不绑定具体托盘物品，仅用于反序列化。 */
    public PalletBlock(Properties properties) {
        this(properties, () -> null);
    }

    public PalletBlock(Properties properties, java.util.function.Supplier<PalletItem> item) {
        super(properties);
        this.item = item;
    }

    public PalletItem palletItem() {
        return item.get();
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
        return new PalletBlockEntity(io.github.wblnn.mistorage.neoforge.MiStorageBlockEntities.PALLET.get(), pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        UUID id = PalletItem.palletId(stack);
        if (id != null && level.getBlockEntity(pos) instanceof PalletBlockEntity be) {
            be.setPalletId(id);
        }
    }

    /** 掉落带 pallet_id 组件的托盘物品（而不是空托）。 */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of();
    }

    /** 玩家破坏：创造模式不掉（避免凭空刷托盘）；生存模式掉回带组件的托盘物品。 */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof PalletBlockEntity be) {
            // 关键：创造模式也要标记「已处理」，否则随后的 onRemove 会替玩家把托盘掉出来
            boolean first = be.markDropped();
            if (first && !player.isCreative()) {
                Block.popResource(level, pos, dropStack(be.palletId()));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** 非玩家路径（爆炸 / /setblock）兜底掉一次；玩家路径已掉过则跳过。 */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            dropOnce(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /**
     * 掉一次方块物品。有 pallet_id 掉满托（带组件），没有则掉**空托**——
     * 否则 /setblock 摆出来的托盘被破坏时会连方块物品一起吞掉。
     */
    private ItemStack dropStack(UUID id) {
        return id == null ? new ItemStack(item.get()) : PalletItem.withPallet(item.get(), id);
    }

    private void dropOnce(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof PalletBlockEntity be && be.markDropped()) {
            Block.popResource(level, pos, dropStack(be.palletId()));
        }
    }
}
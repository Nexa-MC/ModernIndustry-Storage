package io.github.wblnn.mistorage.neoforge.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerPlayer;

/**
 * 工业箱：单方块容器。
 *
 * <p>三档容量由方块实例携带（{@link CrateTier}）。之所以不用 EnumProperty 做变体：
 * 物品模型无法选择 BlockState 变体，玩家会拿不到对应档位；三档拆成三个方块更直白。</p>
 */
public class IndustrialCrateBlock extends BaseEntityBlock {
    public static final MapCodec<IndustrialCrateBlock> CODEC = simpleCodec(IndustrialCrateBlock::new);

    private final CrateTier tier;

    public IndustrialCrateBlock(Properties properties) {
        this(properties, CrateTier.IRON);
    }

    public IndustrialCrateBlock(Properties properties, CrateTier tier) {
        super(properties);
        this.tier = tier;
    }

    public CrateTier tier() {
        return tier;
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
        return new CrateBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(pos) instanceof CrateBlockEntity crate && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(crate);
        }
        return InteractionResult.CONSUME;
    }

    /**
     * 方块被移除时把内容掉出去。走 onRemove 是因为它覆盖所有移除路径
     * （玩家挖、爆炸、/setblock），避免像只用 playerWillDestroy 那样漏掉非玩家路径。
     *
     * <p>债务：创造模式破坏也会掉内容，WP4 再按玩家游戏模式细分。</p>
     */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof CrateBlockEntity crate) {
            for (int slot = 0; slot < crate.getContainerSize(); slot++) {
                ItemStack stack = crate.getItem(slot);
                if (!stack.isEmpty()) {
                    Block.popResource(level, pos, stack.copy());
                }
            }
            crate.clearContent();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
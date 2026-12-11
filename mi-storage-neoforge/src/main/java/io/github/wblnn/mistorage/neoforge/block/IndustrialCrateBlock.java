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
     * 玩家破坏：**创造模式不掉内容**，生存模式在这里掉。
     * 用 {@link CrateBlockEntity#dropContents} 打标记，后面的 onRemove 就不会重复掉。
     */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && !player.isCreative()
                && level.getBlockEntity(pos) instanceof CrateBlockEntity crate) {
            crate.dropContents(level, pos);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /**
     * 非玩家路径（爆炸 / {@code /setblock} / 活塞等）：onRemove 兜底掉落。
     * 若 playerWillDestroy 已经掉过，{@code dropContents} 的标记会让这里什么都不做。
     */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof CrateBlockEntity crate) {
            crate.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
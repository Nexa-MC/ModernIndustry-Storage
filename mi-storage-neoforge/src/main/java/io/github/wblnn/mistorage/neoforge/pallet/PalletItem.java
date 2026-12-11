package io.github.wblnn.mistorage.neoforge.pallet;

import io.github.wblnn.mistorage.neoforge.MiStorageDataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.UUID;

/**
 * 托盘 / 物料笼物品：同时是方块物品（放置即成型）。
 *
 * <p>空托可堆叠；带 {@code mi_storage:pallet_id} 的满托语义上不可堆叠（一个物品代表一托），
 * 但组件相同的两个满托在原版里仍会合并 —— 由 rack 层的库位语义保证不会真的合并消耗。</p>
 */
public class PalletItem extends BlockItem {
    private final int capacityStacks;

    public PalletItem(Block block, Properties properties, int capacityStacks) {
        super(block, properties);
        this.capacityStacks = capacityStacks;
    }

    public int capacityStacks() {
        return capacityStacks;
    }

    public static UUID palletId(ItemStack stack) {
        return stack.get(MiStorageDataComponents.PALLET_ID.get());
    }

    public static ItemStack withPallet(Item item, UUID id) {
        ItemStack stack = new ItemStack(item);
        stack.set(MiStorageDataComponents.PALLET_ID.get(), id);
        return stack;
    }
}
package io.github.wblnn.mistorage.neoforge.pallet;

import io.github.wblnn.mistorage.neoforge.MiStorageDataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * 托盘 / 物料笼物品。
 *
 * <p>空托可堆叠；带 {@code mi_storage:pallet_id} 的满托不可堆叠（一个物品只代表一托）。</p>
 */
public class PalletItem extends Item {
    private final int capacityStacks;

    public PalletItem(Properties properties, int capacityStacks) {
        super(properties);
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

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }
}
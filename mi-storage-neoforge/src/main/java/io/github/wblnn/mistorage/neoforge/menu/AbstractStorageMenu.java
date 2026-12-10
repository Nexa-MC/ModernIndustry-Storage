package io.github.wblnn.mistorage.neoforge.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import org.jetbrains.annotations.Nullable;

/**
 * 仓储类 GUI 的公共基类：统一格位布局、玩家背包区与 quickMove 规则，供工业箱与后续货架/存取口复用。
 */
public abstract class AbstractStorageMenu extends AbstractContainerMenu {
    protected static final int SLOT_SIZE = 18;

    protected final Container container;
    protected final Inventory playerInventory;

    protected AbstractStorageMenu(@Nullable MenuType<?> type, int containerId, Inventory playerInventory, Container container) {
        super(type, containerId);
        this.playerInventory = playerInventory;
        this.container = container;
    }

    /** 按 9 列网格铺容器槽位，返回占用行数。 */
    protected void addStorageSlots(Container container, int count, int startX, int startY) {
        for (int index = 0; index < count; index++) {
            int row = index / 9;
            int col = index % 9;
            this.addSlot(new Slot(container, index, startX + col * SLOT_SIZE, startY + row * SLOT_SIZE));
        }
    }

    /** 玩家背包 + 快捷栏。 */
    protected void addPlayerInventory(int startX, int startY) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, startX + col * SLOT_SIZE, startY + row * SLOT_SIZE));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, startX + col * SLOT_SIZE, startY + 3 * SLOT_SIZE + 4));
        }
    }

    public int storageSlots() {
        return container.getContainerSize();
    }

    public Container container() {
        return container;
    }

    /** 容器槽 <-> 玩家背包 的通用搬运。 */
    protected ItemStack quickMove(Player player, int index, int storageSlotCount) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index < storageSlotCount) {
                if (!this.moveItemStackTo(stack, storageSlotCount, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, storageSlotCount, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return copy;
    }
}
package io.github.wblnn.mistorage.logic;

import io.github.muxue1230.mi.api.multiblock.DropSink;
import io.github.muxue1230.mi.api.multiblock.StructureContext;
import io.github.muxue1230.mi.api.multiblock.StructureLogic;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 托盘货架逻辑（mi_storage:rack）。
 * 库位索引挂在控制器上，不为每库位建方块实体。
 */
public final class RackLogic implements StructureLogic {
    public static final int DEFAULT_SLOTS_PER_SEGMENT = 8;

    private final int slotsPerSegment;
    private final List<ItemStack> inventory = new ArrayList<>();

    public RackLogic(CompoundTag parameters) {
        this.slotsPerSegment = parameters != null && parameters.contains("slots_per_segment")
                ? Math.max(1, parameters.getInt("slots_per_segment"))
                : DEFAULT_SLOTS_PER_SEGMENT;
    }

    public int capacity(int segments) {
        return Math.max(0, segments) * slotsPerSegment;
    }

    /**
     * 顺序填充：先补同物品的已有堆，再占用空闲库位。
     *
     * @return 放不下的余量（原样返回副本）
     */
    public ItemStack insert(ItemStack stack, int capacity) {
        ItemStack remaining = stack.copy();
        if (remaining.isEmpty() || capacity <= 0) {
            return remaining;
        }
        for (ItemStack slot : inventory) {
            if (remaining.isEmpty()) {
                break;
            }
            if (ItemStack.isSameItemSameComponents(slot, remaining)) {
                int room = slot.getMaxStackSize() - slot.getCount();
                if (room > 0) {
                    int moved = Math.min(room, remaining.getCount());
                    slot.grow(moved);
                    remaining.shrink(moved);
                }
            }
        }
        while (!remaining.isEmpty() && inventory.size() < capacity) {
            int moved = Math.min(remaining.getCount(), remaining.getMaxStackSize());
            inventory.add(remaining.copyWithCount(moved));
            remaining.shrink(moved);
        }
        return remaining;
    }

    public int totalCount() {
        int total = 0;
        for (ItemStack slot : inventory) {
            total += slot.getCount();
        }
        return total;
    }

    public int usedSlots() {
        return inventory.size();
    }

    @Override
    public void onFormed(StructureContext ctx) {
        ctx.setActive(true);
        ctx.idle();
        ctx.markDirty();
    }

    @Override
    public void tick(StructureContext ctx, int dt) {
        // WP0/WP1：未接 PLC 且无任务，控制器保持空闲，不做全扫描。
        ctx.idle();
    }

    @Override
    public void onDismantled(StructureContext ctx, DropSink sink) {
        for (ItemStack stack : inventory) {
            if (!stack.isEmpty()) {
                sink.itemQueued(stack.copy());
            }
        }
        inventory.clear();
        ctx.setActive(false);
    }

    @Override
    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (ItemStack stack : inventory) {
            if (!stack.isEmpty()) {
                CompoundTag entry = new CompoundTag();
                entry.putByte("Slot", (byte) list.size());
                list.add(stack.save(registries, entry));
            }
        }
        tag.put("Items", list);
        tag.putInt("SlotsPerSegment", slotsPerSegment);
    }

    @Override
    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        inventory.clear();
        ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            ItemStack stack = ItemStack.parseOptional(registries, entry);
            if (!stack.isEmpty()) {
                inventory.add(stack);
            }
        }
    }
}

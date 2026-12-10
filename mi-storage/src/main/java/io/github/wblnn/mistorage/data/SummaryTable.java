package io.github.wblnn.mistorage.data;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntLists;
import net.minecraft.world.item.Item;

import java.util.LinkedHashMap;
import java.util.Map;

/** 汇总表：物品 → 数量 + 库位列表，随存取增量更新。 */
public final class SummaryTable {
    private final Map<Item, Long> counts = new LinkedHashMap<>();
    private final Map<Item, IntArrayList> locations = new LinkedHashMap<>();

    public void add(Item item, int count, int loc) {
        if (count <= 0) {
            return;
        }
        counts.merge(item, (long) count, Long::sum);
        IntArrayList list = locations.computeIfAbsent(item, k -> new IntArrayList());
        if (!list.contains(loc)) {
            list.add(loc);
        }
    }

    public void remove(Item item, int count, int loc) {
        if (count <= 0) {
            return;
        }
        long left = counts.getOrDefault(item, 0L) - count;
        if (left <= 0) {
            counts.remove(item);
            locations.remove(item);
        } else {
            counts.put(item, left);
            IntArrayList list = locations.get(item);
            if (list != null) {
                list.rem(loc);
                if (list.isEmpty()) {
                    locations.remove(item);
                }
            }
        }
    }

    public long count(Item item) {
        return counts.getOrDefault(item, 0L);
    }

    public IntList locations(Item item) {
        IntArrayList list = locations.get(item);
        return list == null ? IntLists.emptyList() : IntLists.unmodifiable(new IntArrayList(list));
    }

    public int itemKinds() {
        return counts.size();
    }

    public long totalCount() {
        long total = 0;
        for (long c : counts.values()) {
            total += c;
        }
        return total;
    }
}
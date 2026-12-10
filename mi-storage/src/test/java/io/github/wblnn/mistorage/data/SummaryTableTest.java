package io.github.wblnn.mistorage.data;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SummaryTableTest extends McTestBase {

    @Test
    void addAndRemoveTrackCountsAndLocations() {
        SummaryTable table = new SummaryTable();
        table.add(Items.IRON_INGOT, 64, 0);
        table.add(Items.IRON_INGOT, 32, 1);
        table.add(Items.COPPER_INGOT, 16, 2);

        assertEquals(96L, table.count(Items.IRON_INGOT));
        assertEquals(2, table.locations(Items.IRON_INGOT).size());
        assertEquals(112L, table.totalCount());

        table.remove(Items.IRON_INGOT, 32, 1);
        assertEquals(64L, table.count(Items.IRON_INGOT));
        assertEquals(1, table.locations(Items.IRON_INGOT).size());
        assertEquals(0, table.locations(Items.IRON_INGOT).getInt(0));

        table.remove(Items.IRON_INGOT, 64, 0);
        assertEquals(0L, table.count(Items.IRON_INGOT));
        assertTrue(table.locations(Items.IRON_INGOT).isEmpty());
    }

    @Test
    void summaryAndIndexStayConsistentUnderRandomOps() {
        Random random = new Random(424242L);
        int slots = 256;
        LocationIndex index = new LocationIndex(slots);
        SummaryTable table = new SummaryTable();
        Item[] kinds = {Items.IRON_INGOT, Items.COPPER_INGOT, Items.GOLD_INGOT};
        int[] counts = new int[slots];
        Item[] owners = new Item[slots];
        UUID[] ids = new UUID[slots];

        for (int step = 0; step < 4000; step++) {
            int loc = random.nextInt(slots);
            boolean clearing = random.nextBoolean();
            if (clearing) {
                if (owners[loc] != null) {
                    table.remove(owners[loc], counts[loc], loc);
                    index.set(loc, null);
                    owners[loc] = null;
                    counts[loc] = 0;
                    ids[loc] = null;
                }
            } else {
                if (owners[loc] != null) {
                    table.remove(owners[loc], counts[loc], loc);
                }
                Item item = kinds[random.nextInt(kinds.length)];
                int amount = 1 + random.nextInt(64);
                UUID id = UUID.randomUUID();
                owners[loc] = item;
                counts[loc] = amount;
                ids[loc] = id;
                index.set(loc, id);
                table.add(item, amount, loc);
            }
        }

        for (Item item : kinds) {
            long expected = 0;
            int expectedLocs = 0;
            for (int loc = 0; loc < slots; loc++) {
                if (owners[loc] == item) {
                    expected += counts[loc];
                    expectedLocs++;
                }
            }
            assertEquals(expected, table.count(item), "物品 " + item + " 数量不一致");
            assertEquals(expectedLocs, table.locations(item).size(), "物品 " + item + " 库位表不一致");
        }

        int occupied = 0;
        for (int loc = 0; loc < slots; loc++) {
            if (index.get(loc) != null) {
                occupied++;
                assertEquals(ids[loc], index.get(loc), "槽位 " + loc + " 的 UUID 不一致");
            }
        }
        assertEquals(index.occupied(), occupied);
        assertEquals(table.totalCount(), sumCounts(counts));
    }

    private static long sumCounts(int[] counts) {
        long total = 0;
        for (int c : counts) {
            total += c;
        }
        return total;
    }
}
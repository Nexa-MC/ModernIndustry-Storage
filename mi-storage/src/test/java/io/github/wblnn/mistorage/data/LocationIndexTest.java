package io.github.wblnn.mistorage.data;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocationIndexTest {

    @Test
    void emptyIndexIsAllFree() {
        LocationIndex index = new LocationIndex(16);
        assertEquals(16, index.size());
        assertEquals(0, index.occupied());
        assertEquals(16, index.free());
        assertNull(index.get(3));
    }

    @Test
    void setAndClearMaintainsCounters() {
        LocationIndex index = new LocationIndex(4);
        UUID a = UUID.randomUUID();
        index.set(0, a);
        index.set(1, a);
        assertEquals(a, index.get(0));
        assertEquals(a, index.get(1));
        assertEquals(2, index.occupied());
        assertEquals(2, index.free());

        index.set(0, null);
        assertEquals(1, index.occupied());
        assertNull(index.get(0));
        assertEquals(1, index.palette().size(), "同一 UUID 只应占一个调色板位");
    }

    @Test
    void rejectsOutOfRange() {
        LocationIndex index = new LocationIndex(2);
        assertThrows(IndexOutOfBoundsException.class, () -> index.set(2, UUID.randomUUID()));
        assertThrows(IndexOutOfBoundsException.class, () -> index.get(-1));
        assertThrows(IllegalArgumentException.class, () -> new LocationIndex(-1));
    }

    @Test
    void randomOperationSequenceRoundTrips() {
        Random random = new Random(20261210L);
        LocationIndex index = new LocationIndex(512);
        List<UUID> pool = new ArrayList<>();

        for (int step = 0; step < 5000; step++) {
            int loc = random.nextInt(index.size());
            if (random.nextInt(3) == 0) {
                index.set(loc, null);
            } else {
                if (pool.isEmpty() || random.nextInt(4) == 0) {
                    pool.add(UUID.randomUUID());
                }
                index.set(loc, pool.get(random.nextInt(pool.size())));
            }
        }

        CompoundTag saved = index.save();
        LocationIndex restored = new LocationIndex(512);
        restored.load(saved);

        assertEquals(index.occupied(), restored.occupied());
        for (int i = 0; i < index.size(); i++) {
            assertEquals(index.get(i), restored.get(i), "槽位 " + i + " 不一致");
        }
    }

    @Test
    void twentyThousandSlotsRoundTrip() {
        LocationIndex index = new LocationIndex(20_000);
        Random random = new Random(7L);
        List<UUID> pool = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            pool.add(UUID.randomUUID());
        }
        for (int loc = 0; loc < index.size(); loc++) {
            if (random.nextInt(2) == 0) {
                index.set(loc, pool.get(random.nextInt(pool.size())));
            }
        }

        CompoundTag saved = index.save();
        LocationIndex restored = new LocationIndex(20_000);
        restored.load(saved);

        assertEquals(index.occupied(), restored.occupied());
        assertEquals(restored.occupied(), restored.size() - restored.free());
        for (int loc = 0; loc < index.size(); loc += 97) {
            assertEquals(index.get(loc), restored.get(loc), "槽位 " + loc + " 不一致");
        }
        assertTrue(saved.getByteArray("slots").length <= 2 * 20_000, "调色板索引 >127 时 varint 为 2 字节，仍应远小于 int 定长");
    }
}
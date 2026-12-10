package io.github.wblnn.mistorage.data;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 守恒不变量：索引 + 在途 + 端口 + 已掉落 的总量，在
 * insert / extract / move / cancel / dismantle 下恒定。
 */
class ConservationTest extends McTestBase {

    /** 极简仓库模型：库位由 LocationIndex 表示，数量与 UUID 记在旁边。 */
    private static final class Warehouse {
        final LocationIndex index;
        final Map<UUID, Integer> amounts = new HashMap<>();
        final List<UUID> inTransit = new ArrayList<>();
        final List<UUID> port = new ArrayList<>();
        final List<UUID> dropped = new ArrayList<>();

        Warehouse(int slots) {
            this.index = new LocationIndex(slots);
        }

        long total() {
            long total = 0;
            for (int loc = 0; loc < index.size(); loc++) {
                UUID id = index.get(loc);
                if (id != null) {
                    total += amounts.getOrDefault(id, 0);
                }
            }
            for (UUID id : inTransit) {
                total += amounts.getOrDefault(id, 0);
            }
            for (UUID id : port) {
                total += amounts.getOrDefault(id, 0);
            }
            for (UUID id : dropped) {
                total += amounts.getOrDefault(id, 0);
            }
            return total;
        }

        void insert(UUID id, int count, int loc) {
            if (index.get(loc) != null) {
                throw new IllegalStateException("库位 " + loc + " 已被占用，不能直接覆盖");
            }
            amounts.put(id, count);
            index.set(loc, id);
        }

        void extract(int loc) {
            UUID id = index.get(loc);
            if (id == null) {
                return;
            }
            index.set(loc, null);
            inTransit.add(id);
        }

        void move(int from, int to) {
            if (from == to) {
                return;
            }
            UUID id = index.get(from);
            if (id == null || index.get(to) != null) {
                return;
            }
            index.set(from, null);
            index.set(to, id);
        }

        /** 取消搬运：货物退回端口，不允许凭空消失。 */
        void cancel(UUID id) {
            if (inTransit.remove(id)) {
                port.add(id);
            }
        }

        void toPort(UUID id) {
            if (inTransit.remove(id)) {
                port.add(id);
            }
        }

        void dismantle() {
            for (int loc = 0; loc < index.size(); loc++) {
                UUID id = index.get(loc);
                if (id != null) {
                    index.set(loc, null);
                    dropped.add(id);
                }
            }
        }
    }

    /** 手写序列：每一步都断言总量不变，便于定位。 */
    @Test
    void totalIsInvariantThroughScriptedLifecycle() {
        Warehouse warehouse = new Warehouse(8);
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID c = UUID.randomUUID();

        warehouse.insert(a, 10, 0);
        warehouse.insert(b, 20, 1);
        warehouse.insert(c, 5, 2);
        assertEquals(35L, warehouse.total(), "初始入库后应为 35");

        warehouse.extract(0);
        assertEquals(35L, warehouse.total(), "取出到在途后不变");
        assertEquals(2, warehouse.index.occupied());

        warehouse.toPort(a);
        assertEquals(35L, warehouse.total(), "在途转到端口后不变");
        assertTrue(warehouse.inTransit.isEmpty());

        warehouse.move(1, 5);
        assertEquals(35L, warehouse.total(), "库位内移动后不变");
        assertEquals(b, warehouse.index.get(5));
        assertEquals(35L, warehouse.total());

        warehouse.extract(5);
        warehouse.cancel(b);
        assertEquals(35L, warehouse.total(), "取消搬运应退回端口，不能消失");

        warehouse.dismantle();
        assertEquals(35L, warehouse.total(), "拆除后总量不变（全部转为掉落）");
        assertEquals(0, warehouse.index.occupied());
        assertEquals(1, warehouse.dropped.size(), "拆除时槽里只剩 c 一个托盘");
    }

    @Test
    void totalIsInvariantUnderRandomOperations() {
        Random random = new Random(2026_12_10L);
        Warehouse warehouse = new Warehouse(64);
        long expected = 0;
        int nextLoc = 0;

        for (int step = 0; step < 3000; step++) {
            int op = random.nextInt(6);
            switch (op) {
                case 0, 1 -> {
                    if (nextLoc < warehouse.index.size()) {
                        UUID id = UUID.randomUUID();
                        int count = 1 + random.nextInt(64);
                        warehouse.insert(id, count, nextLoc++);
                        expected += count;
                    }
                }
                case 2 -> {
                    List<Integer> filled = filled(warehouse);
                    if (!filled.isEmpty()) {
                        warehouse.extract(filled.get(random.nextInt(filled.size())));
                    }
                }
                case 3 -> {
                    List<Integer> filled = filled(warehouse);
                    if (!filled.isEmpty()) {
                        int target = nextLoc == 0 ? 0 : random.nextInt(nextLoc);
                        warehouse.move(filled.get(random.nextInt(filled.size())), target);
                    }
                }
                case 4 -> {
                    if (!warehouse.inTransit.isEmpty()) {
                        if (random.nextBoolean()) {
                            warehouse.cancel(warehouse.inTransit.get(0));
                        } else {
                            warehouse.toPort(warehouse.inTransit.get(0));
                        }
                    }
                }
                default -> {
                    if (random.nextInt(20) == 0) {
                        warehouse.dismantle();
                    }
                }
            }
            assertEquals(expected, warehouse.total(),
                    "第 " + step + " 步守恒被破坏（op=" + op + ", occupied=" + warehouse.index.occupied()
                            + ", transit=" + warehouse.inTransit.size() + ", port=" + warehouse.port.size()
                            + ", dropped=" + warehouse.dropped.size() + "）");
        }
        assertTrue(expected > 0, "用例应当真的搬过货");
    }

    private static List<Integer> filled(Warehouse warehouse) {
        List<Integer> result = new ArrayList<>();
        for (int loc = 0; loc < warehouse.index.size(); loc++) {
            if (warehouse.index.get(loc) != null) {
                result.add(loc);
            }
        }
        return result;
    }
}

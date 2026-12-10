package io.github.wblnn.mistorage.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** G3 基线：2 万库位的存档体积与加载耗时，写进 docs/perf-baseline.md。 */
class PerfBaselineTest {
    private static final int SLOTS = 20_000;
    private static final int ROUNDS = 5;

    @Test
    void twentyThousandSlotsBaseline() throws IOException {
        LocationIndex index = new LocationIndex(SLOTS);
        Random random = new Random(20261210L);
        List<UUID> pool = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            pool.add(UUID.randomUUID());
        }
        for (int loc = 0; loc < SLOTS; loc++) {
            if (random.nextInt(4) != 0) {
                index.set(loc, pool.get(random.nextInt(pool.size())));
            }
        }

        CompoundTag tag = index.save();
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        NbtIo.writeCompressed(tag, raw);
        byte[] compressed = raw.toByteArray();

        long bestNanos = Long.MAX_VALUE;
        long totalNanos = 0;
        for (int round = 0; round < ROUNDS; round++) {
            long start = System.nanoTime();
            CompoundTag read = NbtIo.readCompressed(new ByteArrayInputStream(compressed), NbtAccounter.unlimitedHeap());
            LocationIndex restored = new LocationIndex(SLOTS);
            restored.load(read);
            long elapsed = System.nanoTime() - start;
            totalNanos += elapsed;
            bestNanos = Math.min(bestNanos, elapsed);
            assertEquals(index.occupied(), restored.occupied());
        }

        double avgMs = totalNanos / (double) ROUNDS / 1_000_000.0;
        double bestMs = bestNanos / 1_000_000.0;
        assertTrue(compressed.length > 0);

        Path out = Path.of("..", "docs", "perf-baseline.md");
        String md = """
                # 性能基线（G3）

                > 由 `:mi-storage:test` 的 `PerfBaselineTest` 自动生成，2026-12-10。

                ## LocationIndex · 2 万库位

                | 指标 | 值 |
                |---|---|
                | 库位数 | %d |
                | 占用库位 | %d |
                | 调色板条目 | %d |
                | 序列化后 gzip 字节数 | %d |
                | 每库位平均字节 | %.2f |
                | 反序列化耗时（平均 / %d 次） | %.2f ms |
                | 反序列化耗时（最快） | %.2f ms |

                说明：槽位用变长整型编码，占用越稀疏体积越小；上表是 75%% 占用下的实测值。
                机器为开发机，绝对值只用于同一台机器上的回归比较。
                """.formatted(
                SLOTS,
                index.occupied(),
                index.palette().size(),
                compressed.length,
                compressed.length / (double) SLOTS,
                ROUNDS,
                avgMs,
                bestMs);

        Files.createDirectories(out.getParent());
        Files.writeString(out, md, StandardCharsets.UTF_8);
        System.out.printf("[perf] slots=%d occupied=%d gz=%d bytes avg=%.2fms best=%.2fms%n",
                SLOTS, index.occupied(), compressed.length, avgMs, bestMs);
    }
}
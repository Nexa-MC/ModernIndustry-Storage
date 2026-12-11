package io.github.wblnn.mistorage.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.Tag;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 库位索引：UUID 调色板 + 变长整型槽位表，紧凑序列化。
 *
 * <p>槽位值 0 表示空闲；n>0 表示调色板第 n-1 个 UUID。库位状态预留了
 * 空闲/占用/预留/锁定的扩展位，本轮只验占用与空闲。</p>
 */
public final class LocationIndex {
    public static final byte STATE_EMPTY = 0;
    public static final byte STATE_OCCUPIED = 1;
    public static final byte STATE_RESERVED = 2;
    public static final byte STATE_LOCKED = 3;

    private final int[] slots;
    private final List<UUID> palette = new ArrayList<>();
    private final Map<UUID, Integer> paletteIndex = new HashMap<>();
    private int occupied;

    public LocationIndex(int size) {
        if (size < 0) {
            throw new IllegalArgumentException("size < 0: " + size);
        }
        this.slots = new int[size];
    }

    public int size() {
        return slots.length;
    }

    public UUID get(int loc) {
        checkLoc(loc);
        int v = slots[loc];
        return v == 0 ? null : palette.get(v - 1);
    }

    public void set(int loc, UUID pallet) {
        checkLoc(loc);
        int old = slots[loc];
        if (pallet == null) {
            if (old != 0) {
                slots[loc] = 0;
                occupied--;
            }
            return;
        }
        int idx = paletteIndex.computeIfAbsent(pallet, id -> {
            palette.add(id);
            return palette.size();
        });
        slots[loc] = idx;
        if (old == 0) {
            occupied++;
        }
    }

    public int occupied() {
        return occupied;
    }

    public int free() {
        return slots.length - occupied;
    }

    public List<UUID> palette() {
        return List.copyOf(palette);
    }

    private void checkLoc(int loc) {
        if (loc < 0 || loc >= slots.length) {
            throw new IndexOutOfBoundsException("loc " + loc + " / size " + slots.length);
        }
    }

    // ---------------- 序列化 ----------------

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("size", slots.length);
        tag.putInt("occupied", occupied);

        ListTag paletteTag = new ListTag();
        for (UUID id : palette) {
            paletteTag.add(new LongArrayTag(new long[]{id.getMostSignificantBits(), id.getLeastSignificantBits()}));
        }
        tag.put("palette", paletteTag);

        ByteArrayOutputStream out = new ByteArrayOutputStream(slots.length);
        for (int v : slots) {
            writeVarInt(out, v);
        }
        tag.putByteArray("slots", out.toByteArray());
        return tag;
    }

    public void load(CompoundTag tag) {
        int size = tag.getInt("size");
        if (size != slots.length) {
            throw new IllegalArgumentException("库位数不匹配: 存档 " + size + " / 实例 " + slots.length);
        }
        palette.clear();
        paletteIndex.clear();
        ListTag paletteTag = tag.getList("palette", Tag.TAG_LONG_ARRAY);
        for (int i = 0; i < paletteTag.size(); i++) {
            long[] bits = paletteTag.getLongArray(i);
            UUID id = new UUID(bits[0], bits[1]);
            palette.add(id);
            paletteIndex.put(id, palette.size());
        }
        byte[] encoded = tag.getByteArray("slots");
        if (encoded.length == 0 && slots.length > 0) {
            throw new IllegalArgumentException("库位索引损坏: slots 为空但有 " + slots.length + " 个库位");
        }
        int cursor = 0;
        int occ = 0;
        for (int i = 0; i < slots.length; i++) {
            int shift = 0;
            int value = 0;
            while (true) {
                if (cursor >= encoded.length) {
                    throw new IllegalArgumentException(
                            "库位索引损坏: 第 " + i + " 个库位的变长整数越界（已消费 " + cursor
                                    + " / " + encoded.length + " 字节，期望 " + slots.length + " 个库位）");
                }
                int b = encoded[cursor++] & 0xFF;
                value |= (b & 0x7F) << shift;
                if ((b & 0x80) == 0) {
                    break;
                }
                shift += 7;
                if (shift > 28) {
                    throw new IllegalArgumentException(
                            "库位索引损坏: 第 " + i + " 个库位的变长整数超过 5 字节");
                }
            }
            if (value < 0 || value > palette.size()) {
                throw new IllegalArgumentException(
                        "库位索引损坏: 第 " + i + " 个库位引用了不存在的调色板项 " + value
                                + "（调色板大小 " + palette.size() + "）");
            }
            slots[i] = value;
            if (value != 0) {
                occ++;
            }
        }
        if (cursor != encoded.length) {
            throw new IllegalArgumentException(
                    "库位索引损坏: 解码 " + slots.length + " 个库位只用了 " + cursor
                            + " 字节，实际有 " + encoded.length + " 字节（尾部多余数据）");
        }
        occupied = occ;
    }

    private static void writeVarInt(ByteArrayOutputStream out, int value) {
        int v = value;
        while ((v & ~0x7F) != 0) {
            out.write((v & 0x7F) | 0x80);
            v >>>= 7;
        }
        out.write(v);
    }
}
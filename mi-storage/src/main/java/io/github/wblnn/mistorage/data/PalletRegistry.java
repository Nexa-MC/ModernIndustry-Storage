package io.github.wblnn.mistorage.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 中央托盘登记簿（每个维度一份）。
 *
 * <p>满托物品只带 UUID 组件，托盘内容与批次全部记在这里，避免污染物品 NBT。
 * 一托一物，不做混装。</p>
 */
public final class PalletRegistry extends SavedData {
    public static final String DATA_NAME = "mi_storage_pallets";

    private final Map<UUID, PalletRecord> pallets = new LinkedHashMap<>();
    private long nextSerial = 1L;

    public static PalletRegistry get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<PalletRegistry>(PalletRegistry::new, PalletRegistry::load, net.minecraft.util.datafix.DataFixTypes.LEVEL),
                DATA_NAME);
    }

    public PalletRecord get(UUID id) {
        return pallets.get(id);
    }

    public int size() {
        return pallets.size();
    }

    /** 新建一托并把登记簿的序号推进一格，返回新 UUID。 */
    public UUID create(Item item, int count, Batch batch) {
        UUID id = UUID.randomUUID();
        Batch effective = batch == null ? null : new Batch(nextSerial, batch.origin(), batch.producedAt(), batch.purity());
        pallets.put(id, new PalletRecord(id, item, count, "", effective));
        nextSerial++;
        setDirty();
        return id;
    }

    /**
     * 更新托盘记录。**一托一物是硬约束**：已有记录的物品种类不允许被改掉，
     * 否则就会出现一托混装，库位索引与汇总表也会对不上。
     *
     * @throws IllegalArgumentException id 已存在且物品种类不同
     */
    public void update(UUID id, PalletRecord record) {
        PalletRecord existing = pallets.get(id);
        if (existing != null && existing.item() != record.item()) {
            throw new IllegalArgumentException("托盘 " + id + " 已装 " + existing.item()
                    + "，不允许改成 " + record.item() + "（一托一物）");
        }
        pallets.put(id, record);
        setDirty();
    }

    public void remove(UUID id) {
        if (pallets.remove(id) != null) {
            setDirty();
        }
    }

    public long nextSerial() {
        return nextSerial;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("next_serial", nextSerial);
        ListTag list = new ListTag();
        for (PalletRecord record : pallets.values()) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("id", record.id());
            entry.putString("item", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(record.item()).toString());
            entry.putInt("count", record.count());
            entry.putString("label", record.label());
            if (record.batch() != null) {
                CompoundTag batchTag = new CompoundTag();
                batchTag.putLong("serial", record.batch().serial());
                batchTag.putString("origin", record.batch().origin().toString());
                batchTag.putLong("produced_at", record.batch().producedAt());
                batchTag.putString("purity", record.batch().purity().getSerializedName());
                entry.put("batch", batchTag);
            }
            list.add(entry);
        }
        tag.put("pallets", list);
        return tag;
    }

    private static PalletRegistry load(CompoundTag tag, HolderLookup.Provider registries) {
        PalletRegistry registry = new PalletRegistry();
        registry.nextSerial = Math.max(1L, tag.getLong("next_serial"));
        ListTag list = tag.getList("pallets", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            UUID id = entry.getUUID("id");
            Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                    net.minecraft.resources.ResourceLocation.parse(entry.getString("item")));
            Batch batch = null;
            if (entry.contains("batch", Tag.TAG_COMPOUND)) {
                CompoundTag batchTag = entry.getCompound("batch");
                batch = new Batch(
                        batchTag.getLong("serial"),
                        net.minecraft.resources.ResourceLocation.parse(batchTag.getString("origin")),
                        batchTag.getLong("produced_at"),
                        io.github.muxue1230.mi.api.material.PurityGrade.valueOf(batchTag.getString("purity").toUpperCase(java.util.Locale.ROOT)));
            }
            registry.pallets.put(id, new PalletRecord(id, item, entry.getInt("count"), entry.getString("label"), batch));
        }
        return registry;
    }
}
package io.github.wblnn.mistorage.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

import java.util.UUID;

/**
 * 托盘记录：一托一物，内容登记在中央登记簿里，物品本身只带 UUID 组件。
 *
 * @param id    托盘 UUID
 * @param item  单一物品种类
 * @param count 数量
 * @param label 显示名（来自 {@code DataLabeled}）
 * @param batch 所属批次
 */
public record PalletRecord(UUID id, Item item, int count, String label, Batch batch) {
    public static final Codec<UUID> UUID_CODEC =
            Codec.STRING.xmap(UUID::fromString, UUID::toString);

    public static final Codec<PalletRecord> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUID_CODEC.fieldOf("id").forGetter(PalletRecord::id),
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(PalletRecord::item),
            Codec.INT.fieldOf("count").forGetter(PalletRecord::count),
            Codec.STRING.optionalFieldOf("label", "").forGetter(PalletRecord::label),
            Batch.CODEC.fieldOf("batch").forGetter(PalletRecord::batch)
    ).apply(instance, PalletRecord::new));
}
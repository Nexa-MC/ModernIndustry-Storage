package io.github.wblnn.mistorage.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.muxue1230.mi.api.material.PurityGrade;
import net.minecraft.resources.ResourceLocation;

/**
 * 生产批次。只存在 {@link PalletRegistry} 里，**不写进所含物品的 NBT/组件**。
 *
 * @param serial     全局单调序号
 * @param origin     产出位置/来源维度
 * @param producedAt 产出时刻（gameTime）
 * @param purity     纯度等级
 */
public record Batch(long serial, ResourceLocation origin, long producedAt, PurityGrade purity) {
    public static final Codec<Batch> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("serial").forGetter(Batch::serial),
            ResourceLocation.CODEC.fieldOf("origin").forGetter(Batch::origin),
            Codec.LONG.fieldOf("produced_at").forGetter(Batch::producedAt),
            PurityGrade.CODEC.fieldOf("purity").forGetter(Batch::purity)
    ).apply(instance, Batch::new));
}
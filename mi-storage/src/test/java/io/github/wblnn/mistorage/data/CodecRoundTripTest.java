package io.github.wblnn.mistorage.data;

import com.mojang.serialization.DataResult;
import io.github.muxue1230.mi.api.material.PurityGrade;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodecRoundTripTest extends McTestBase {

    @Test
    void batchRoundTrips() {
        Batch batch = new Batch(42L, ResourceLocation.parse("minecraft:overworld"), 12345L, PurityGrade.HIGH);
        DataResult<Tag> encoded = Batch.CODEC.encodeStart(NbtOps.INSTANCE, batch);
        assertTrue(encoded.result().isPresent(), "Batch 应当能编码: " + encoded.error().map(Object::toString).orElse(""));

        Batch decoded = Batch.CODEC.parse(NbtOps.INSTANCE, encoded.result().orElseThrow()).result().orElseThrow();
        assertEquals(batch, decoded);
    }

    @Test
    void palletRecordRoundTrips() {
        Batch batch = new Batch(7L, ResourceLocation.parse("minecraft:the_nether"), 999L, PurityGrade.INDUSTRIAL);
        PalletRecord record = new PalletRecord(UUID.randomUUID(), Items.IRON_INGOT, 64, "货架 A-1", batch);

        DataResult<Tag> encoded = PalletRecord.CODEC.encodeStart(NbtOps.INSTANCE, record);
        assertTrue(encoded.result().isPresent(), "PalletRecord 应当能编码");

        PalletRecord decoded = PalletRecord.CODEC.parse(NbtOps.INSTANCE, encoded.result().orElseThrow())
                .result().orElseThrow();
        assertEquals(record, decoded);
    }

    @Test
    void emptyLabelRoundTrips() {
        Batch batch = new Batch(1L, ResourceLocation.parse("minecraft:overworld"), 0L, PurityGrade.CRUDE);
        PalletRecord record = new PalletRecord(UUID.randomUUID(), Items.COPPER_INGOT, 16, "", batch);
        Tag tag = PalletRecord.CODEC.encodeStart(NbtOps.INSTANCE, record).result().orElseThrow();
        PalletRecord decoded = PalletRecord.CODEC.parse(NbtOps.INSTANCE, tag).result().orElseThrow();
        assertEquals(record, decoded);
    }
}
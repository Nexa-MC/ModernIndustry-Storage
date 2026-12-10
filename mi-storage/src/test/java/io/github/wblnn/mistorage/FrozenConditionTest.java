package io.github.wblnn.mistorage;

import io.github.muxue1230.mi.api.storage.StorageEnvironment;
import io.github.wblnn.mistorage.data.McTestBase;
import io.github.muxue1230.mi.api.unit.Temperature;
import io.github.wblnn.mistorage.condition.FrozenCondition;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FrozenConditionTest extends McTestBase {
    private static StorageEnvironment envAt(double celsius) {
        return new StorageEnvironment(Temperature.ofCelsius(celsius), 0.5, Set.of());
    }

    @Test
    void idIsNamespaced() {
        assertEquals("mi_storage:frozen", new FrozenCondition().id().toString());
    }

    @Test
    void triggersAtOrBelowMinus18() {
        FrozenCondition c = new FrozenCondition();
        ItemStack stack = new ItemStack(net.minecraft.world.item.Items.IRON_INGOT);
        assertTrue(c.test(envAt(-30.0), stack), "-30C 应冻结");
        assertTrue(c.test(envAt(-18.0), stack), "-18C 是阈值，应冻结");
        assertFalse(c.test(envAt(-17.9), stack), "-17.9C 不应冻结");
        assertFalse(c.test(envAt(20.0), stack), "常温不应冻结");
    }

    @Test
    void emptyStackIsNotApplicable() {
        FrozenCondition c = new FrozenCondition();
        assertFalse(c.appliesTo(ItemStack.EMPTY));
        assertTrue(c.appliesTo(new ItemStack(net.minecraft.world.item.Items.IRON_INGOT)));
    }

    @Test
    void thresholdMatchesCelsiusConversion() {
        assertEquals(2552, FrozenCondition.THRESHOLD);
    }
}
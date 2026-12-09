package io.github.wblnn.mistorage;

import io.github.muxue1230.mi.api.plc.PlcApi;
import io.github.muxue1230.mi.api.plc.PlcCommand;
import io.github.muxue1230.mi.api.plc.PlcContext;
import io.github.wblnn.mistorage.plc.LocQueryCommand;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocQueryCommandTest {

    private static final class StubContext implements PlcContext {
        private int budget;
        private final CompoundTag state = new CompoundTag();

        StubContext(int budget) {
            this.budget = budget;
        }

        @Override public ServerLevel level() { return null; }
        @Override public BlockPos plcPos() { return BlockPos.ZERO; }
        @Override public long gameTime() { return 0L; }
        @Override public int budget() { return budget; }

        @Override
        public boolean spend(int units) {
            if (units < 0 || units > budget) {
                return false;
            }
            budget -= units;
            return true;
        }

        @Override public CompoundTag state() { return state; }
    }

    @Test
    void idIsNamespaced() {
        assertEquals("mi_storage:loc_query", new LocQueryCommand().id().toString());
    }

    @Test
    void finishesWhenBudgetIsEnough() {
        LocQueryCommand cmd = new LocQueryCommand();
        int perSlot = PlcApi.inventoryCost(1);
        StubContext ctx = new StubContext(perSlot * 4 + 16);
        CompoundTag args = new CompoundTag();
        args.putInt("slots", 4);
        CompoundTag out = new CompoundTag();

        assertEquals(PlcCommand.Status.DONE, cmd.execute(ctx, args, out));
        assertEquals(4, out.getInt("scanned"));
        assertEquals(4, ctx.state().getInt("scanned"));
    }

    @Test
    void returnsPendingAndKeepsProgressWhenBudgetRunsOut() {
        int perSlot = PlcApi.inventoryCost(1);
        if (perSlot == 0) {
            return; // 预算不随格数增长时，本用例无意义
        }
        LocQueryCommand cmd = new LocQueryCommand();
        CompoundTag args = new CompoundTag();
        args.putInt("slots", 10);

        StubContext ctx = new StubContext(perSlot * 3 + 1);
        CompoundTag out = new CompoundTag();
        assertEquals(PlcCommand.Status.PENDING, cmd.execute(ctx, args, out));

        int progressed = ctx.state().getInt("scanned");
        assertTrue(progressed > 0 && progressed < 10, "应保留部分进度，实际=" + progressed);
    }

    @Test
    void zeroSlotsIsDoneImmediately() {
        LocQueryCommand cmd = new LocQueryCommand();
        StubContext ctx = new StubContext(0);
        assertEquals(PlcCommand.Status.DONE, cmd.execute(ctx, new CompoundTag(), new CompoundTag()));
    }
}
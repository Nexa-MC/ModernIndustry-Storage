package io.github.wblnn.mistorage.port;

import io.github.muxue1230.mi.api.port.ItemEndpoint;
import io.github.muxue1230.mi.api.port.PortRateLimit;
import io.github.muxue1230.mi.api.port.TokenBucket;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongSupplier;
import java.util.function.Predicate;

/**
 * 存取口端点：未成型时拒绝一切进出；成型后 insert 受 {@link TokenBucket} 限速。
 */
public final class AccessPortEndpoint implements ItemEndpoint, PortRateLimit.Limited {
    private final PortRateLimit limit;
    private final TokenBucket bucket;
    private final LongSupplier gameTime;
    private final List<ItemStack> buffer = new ArrayList<>();
    private boolean formed;

    public AccessPortEndpoint(PortRateLimit limit, LongSupplier gameTime) {
        this.limit = limit;
        this.bucket = new TokenBucket(limit);
        this.gameTime = gameTime;
    }

    public boolean formed() {
        return formed;
    }

    public void setFormed(boolean formed) {
        this.formed = formed;
    }

    @Override
    public PortRateLimit rateLimit() {
        return limit;
    }

    @Override
    public TokenBucket bucket() {
        return bucket;
    }

    @Override
    public ItemStack insert(ItemStack stack, boolean simulate) {
        if (!formed || stack.isEmpty()) {
            return stack;
        }
        long allowed = bucket.take(stack.getCount(), gameTime.getAsLong());
        if (allowed <= 0) {
            return stack;
        }
        int moved = (int) Math.min(allowed, stack.getCount());
        if (!simulate) {
            buffer.add(stack.copyWithCount(moved));
        }
        ItemStack leftover = stack.copy();
        leftover.shrink(moved);
        return leftover;
    }

    @Override
    public ItemStack extract(Predicate<ItemStack> filter, int maxCount, boolean simulate) {
        if (!formed || maxCount <= 0) {
            return ItemStack.EMPTY;
        }
        for (int i = 0; i < buffer.size(); i++) {
            ItemStack slot = buffer.get(i);
            if (filter.test(slot)) {
                int moved = Math.min(maxCount, slot.getCount());
                ItemStack out = slot.copyWithCount(moved);
                if (!simulate) {
                    slot.shrink(moved);
                    if (slot.isEmpty()) {
                        buffer.remove(i);
                    }
                }
                return out;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public int count(Predicate<ItemStack> filter) {
        int total = 0;
        for (ItemStack slot : buffer) {
            if (filter.test(slot)) {
                total += slot.getCount();
            }
        }
        return total;
    }
}
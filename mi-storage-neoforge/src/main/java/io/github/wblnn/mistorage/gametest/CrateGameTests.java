package io.github.wblnn.mistorage.gametest;

import io.github.wblnn.mistorage.neoforge.MiStorageBlocks;
import io.github.wblnn.mistorage.neoforge.block.CrateBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** WP3 工业箱竖切验收。 */
@GameTestHolder("mi_storage")
@PrefixGameTestTemplate(false)
public final class CrateGameTests {
    private static final String TEMPLATE = "empty";

    private static ItemStack iron(int count) {
        return new ItemStack(Items.IRON_INGOT, count);
    }

    private static CrateBlockEntity place(GameTestHelper helper, Block block) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block.defaultBlockState());
        return helper.getBlockEntity(pos);
    }

    // ---------------- 1. 插入/取出 ----------------

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void crate_insert_extract(GameTestHelper helper) {
        CrateBlockEntity crate = place(helper, MiStorageBlocks.CRATE_IRON.get());

        ItemStack leftover = crate.removeItem(0, 0);
        helper.assertTrue(leftover.isEmpty(), "空箱取出应为空");

        crate.setItem(0, iron(64));
        helper.assertValueEqual(64, crate.getItem(0).getCount(), "槽 0 应有 64 个铁锭");
        helper.assertTrue(!crate.isEmpty(), "有物品时不应为空");

        ItemStack taken = crate.removeItem(0, 16);
        helper.assertValueEqual(16, taken.getCount(), "应取出 16 个");
        helper.assertValueEqual(48, crate.getItem(0).getCount(), "槽 0 应剩 48 个");

        crate.clearContent();
        helper.assertTrue(crate.isEmpty(), "清空后应为空");
        helper.succeed();
    }

    // ---------------- 2. 锁定格拒异种 ----------------

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void crate_locked_slot_rejects_other_items(GameTestHelper helper) {
        CrateBlockEntity crate = place(helper, MiStorageBlocks.CRATE_IRON.get());

        crate.setItem(0, iron(8));
        crate.toggleLock(0);
        helper.assertTrue(crate.isLocked(0), "空手点击后槽 0 应被锁定");
        helper.assertValueEqual(Items.IRON_INGOT, crate.lockedItem(0), "锁定的应是铁锭");

        helper.assertTrue(crate.canPlaceItem(0, iron(1)), "锁定格应接受同种物品");
        helper.assertFalse(crate.canPlaceItem(0, new ItemStack(Items.COPPER_INGOT)),
                "锁定格必须拒绝异种物品");

        crate.toggleLock(0);
        helper.assertFalse(crate.isLocked(0), "再次点击应解锁");
        helper.assertTrue(crate.canPlaceItem(0, new ItemStack(Items.COPPER_INGOT)),
                "解锁后应接受任意物品");
        helper.succeed();
    }

    // ---------------- 3. 三档容量 ----------------

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void crate_tiers_have_expected_capacity(GameTestHelper helper) {
        CrateBlockEntity ironCrate = place(helper, MiStorageBlocks.CRATE_IRON.get());
        helper.assertValueEqual(54, ironCrate.getContainerSize(), "铁箱容量应为 54");

        CrateBlockEntity steelCrate = place(helper, MiStorageBlocks.CRATE_STEEL.get());
        helper.assertValueEqual(81, steelCrate.getContainerSize(), "钢箱容量应为 81");

        CrateBlockEntity stainlessCrate = place(helper, MiStorageBlocks.CRATE_STAINLESS.get());
        helper.assertValueEqual(108, stainlessCrate.getContainerSize(), "不锈钢箱容量应为 108");
        helper.succeed();
    }

    // ---------------- 4. save/load 往返 ----------------

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void crate_save_load_roundtrip(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        CrateBlockEntity crate = place(helper, MiStorageBlocks.CRATE_STEEL.get());
        crate.setItem(3, iron(37));
        crate.setItem(80, new ItemStack(Items.GOLD_INGOT, 5));
        crate.setLock(3, Items.IRON_INGOT);
        crate.setLabel("货架 A-1");

        CompoundTag tag = crate.saveWithoutMetadata(level.registryAccess());
        BlockState state = crate.getBlockState();
        CrateBlockEntity restored = new CrateBlockEntity(crate.getBlockPos(), state);
        restored.loadWithComponents(tag, level.registryAccess());

        helper.assertValueEqual(81, restored.getContainerSize(), "读档后容量应一致");
        helper.assertValueEqual(37, restored.getItem(3).getCount(), "槽 3 数量应一致");
        helper.assertTrue(restored.getItem(3).is(Items.IRON_INGOT), "槽 3 物品应一致");
        helper.assertValueEqual(5, restored.getItem(80).getCount(), "槽 80 数量应一致");
        helper.assertTrue(restored.isLocked(3), "槽 3 的锁应保留");
        helper.assertValueEqual(Items.IRON_INGOT, restored.lockedItem(3), "锁定的物品应一致");
        helper.assertValueEqual("货架 A-1", restored.label(), "命名牌标签应保留");
        helper.succeed();
    }

    // ---------------- 5. 拆除掉落守恒 ----------------

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void crate_dismantle_drops_contents(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, MiStorageBlocks.CRATE_IRON.get().defaultBlockState());
        CrateBlockEntity crate = helper.getBlockEntity(pos);
        crate.setItem(0, iron(64));
        crate.setItem(1, iron(16));
        helper.assertValueEqual(80, crate.getItem(0).getCount() + crate.getItem(1).getCount(), "拆除前应有 80 个");

        helper.destroyBlock(pos);

        helper.runAfterDelay(2, () -> {
            int total = 0;
            var box = new net.minecraft.world.phys.AABB(helper.absolutePos(pos)).inflate(3.0);
            for (net.minecraft.world.entity.item.ItemEntity entity : helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) {
                if (entity.getItem().is(Items.IRON_INGOT)) {
                    total += entity.getItem().getCount();
                }
            }
            helper.assertValueEqual(80, total, "拆除后掉落的铁锭总量应为 80");
            helper.succeed();
        });
    }
}
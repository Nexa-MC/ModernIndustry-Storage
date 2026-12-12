package io.github.wblnn.mistorage.gametest;

import io.github.wblnn.mistorage.data.PalletRegistry;
import io.github.wblnn.mistorage.neoforge.MiStorageBlocks;
import io.github.wblnn.mistorage.neoforge.pallet.PalletBlockEntity;
import io.github.wblnn.mistorage.neoforge.pallet.PalletItem;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

/** WP4 Step0：托盘掉落语义（创造不掉、生存掉一次、爆炸掉一次，UUID 保持一致）。 */
@GameTestHolder("mi_storage")
@PrefixGameTestTemplate(false)
public final class PalletGameTests {
    private static final String TEMPLATE = "empty";

    /** 放置托盘方块并通过 PalletRegistry 播种一个真实记录（不是手写 UUID）。 */
    private static UUID seedPallet(GameTestHelper helper, BlockPos pos) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(pos, MiStorageBlocks.PALLET.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(pos);

        PalletBlockEntity be = level.getBlockEntity(abs) instanceof PalletBlockEntity p ? p : null;
        helper.assertTrue(be != null, "托盘方块实体应存在");
        helper.assertTrue(be.palletId() == null, "刚放置的托盘还不应有 palletId");

        UUID id = PalletRegistry.get(level).create(Items.IRON_INGOT, 64, null);
        be.setPalletId(id);
        helper.assertTrue(be.palletId() != null, "BE 应已播种 palletId");
        helper.assertValueEqual(id, be.palletId(), "播种的 UUID 应一致");
        return id;
    }

    private static List<ItemEntity> palletsNear(GameTestHelper helper, BlockPos relative) {
        AABB box = new AABB(helper.absolutePos(relative)).inflate(4.0);
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, box,
                e -> e.getItem().is(MiStorageBlocks.PALLET_ITEM.get()));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void pallet_creative_no_drop(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        UUID id = seedPallet(helper, pos);

        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(pos);
        BlockState state = level.getBlockState(abs);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.getAbilities().instabuild = true;
        helper.assertTrue(player.isCreative(), "mock 玩家应为创造模式");

        state.getBlock().playerWillDestroy(level, abs, state, player);
        level.removeBlock(abs, false);

        helper.assertValueEqual(0, palletsNear(helper, pos).size(), "创造模式破坏不应掉出托盘");
        helper.assertTrue(PalletRegistry.get(level).get(id) != null,
                "创造破坏不应删除登记簿记录");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void survival_one_drop_same_uuid(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        UUID id = seedPallet(helper, pos);

        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(pos);
        BlockState state = level.getBlockState(abs);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getAbilities().instabuild = false;
        helper.assertFalse(player.isCreative(), "mock 玩家不应是创造模式");

        state.getBlock().playerWillDestroy(level, abs, state, player);
        level.removeBlock(abs, false);

        List<ItemEntity> drops = palletsNear(helper, pos);
        helper.assertValueEqual(1, drops.size(), "生存破坏应恰好掉出 1 个托盘");
        helper.assertValueEqual(id, PalletItem.palletId(drops.get(0).getItem()),
                "掉落托盘必须保留同一个 pallet_id");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void explosion_one_drop(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        UUID id = seedPallet(helper, pos);

        ServerLevel level = helper.getLevel();
        var absolute = helper.absolutePos(pos);
        level.explode(null, absolute.getX() + 0.5, absolute.getY() + 0.5, absolute.getZ() + 0.5,
                1.0f, net.minecraft.world.level.Level.ExplosionInteraction.MOB);

        List<ItemEntity> drops = palletsNear(helper, pos);
        helper.assertValueEqual(1, drops.size(), "爆炸应当只掉出 1 个托盘（不双掉）");
        helper.assertValueEqual(id, PalletItem.palletId(drops.get(0).getItem()),
                "爆炸掉落也要保留 pallet_id");
        helper.succeed();
    }

    /** /setblock 摆出来的托盘没有 palletId，破坏时必须掉回一个空托，不能吞方块物品。 */
    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void setblock_pallet_drops_empty(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        ServerLevel level = helper.getLevel();
        helper.setBlock(pos, MiStorageBlocks.PALLET.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(pos);
        helper.assertTrue(level.getBlockEntity(abs) instanceof PalletBlockEntity,
                "托盘方块实体应存在");
        helper.assertTrue(((PalletBlockEntity) level.getBlockEntity(abs)).palletId() == null,
                "setblock 摆的托盘没有 palletId");

        level.destroyBlock(abs, false);

        List<ItemEntity> drops = palletsNear(helper, pos);
        helper.assertValueEqual(1, drops.size(), "空托盘破坏应掉出 1 个空托");
        helper.assertTrue(PalletItem.palletId(drops.get(0).getItem()) == null,
                "掉落的应是空托（无 pallet_id）");
        helper.succeed();
    }
}

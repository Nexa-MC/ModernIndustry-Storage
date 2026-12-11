package io.github.wblnn.mistorage.gametest;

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
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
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

    private static ItemStack placePallet(GameTestHelper helper, BlockPos pos, UUID id) {
        ItemStack stack = PalletItem.withPallet(MiStorageBlocks.PALLET_ITEM.get(), id);
        helper.setBlock(pos, MiStorageBlocks.PALLET.get().defaultBlockState());
        PalletBlockEntity be = helper.getBlockEntity(pos);
        be.setPalletId(id);
        return stack;
    }

    private static List<ItemEntity> palletsNear(GameTestHelper helper, BlockPos relative) {
        AABB box = new AABB(helper.absolutePos(relative)).inflate(4.0);
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, box,
                e -> e.getItem().is(MiStorageBlocks.PALLET_ITEM.get()));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void pallet_creative_no_drop(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        UUID id = UUID.randomUUID();
        placePallet(helper, pos, id);

        ServerLevel level = helper.getLevel();
        BlockState state = level.getBlockState(pos);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.getAbilities().instabuild = true;

        state.getBlock().playerWillDestroy(level, pos, state, player);
        level.removeBlock(pos, false);

        helper.assertValueEqual(0, palletsNear(helper, pos).size(), "创造模式破坏不应掉出托盘");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void survival_one_drop_same_uuid(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        UUID id = UUID.randomUUID();
        placePallet(helper, pos, id);

        ServerLevel level = helper.getLevel();
        BlockState state = level.getBlockState(pos);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getAbilities().instabuild = false;
        helper.assertFalse(player.isCreative(), "mock 玩家不应是创造模式");

        state.getBlock().playerWillDestroy(level, pos, state, player);
        if (level.getBlockState(pos).is(MiStorageBlocks.PALLET.get())) {
            level.destroyBlock(pos, false);
        }

        List<ItemEntity> drops = palletsNear(helper, pos);
        helper.assertValueEqual(1, drops.size(), "生存破坏应恰好掉出 1 个托盘");
        ItemStack dropped = drops.get(0).getItem();
        helper.assertValueEqual(id, PalletItem.palletId(dropped), "掉落托盘必须保留同一个 pallet_id");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void explosion_one_drop(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        UUID id = UUID.randomUUID();
        placePallet(helper, pos, id);

        ServerLevel level = helper.getLevel();
        var absolute = helper.absolutePos(pos);
        level.explode(null, absolute.getX() + 0.5, absolute.getY() + 0.5, absolute.getZ() + 0.5,
                1.0f, net.minecraft.world.level.Level.ExplosionInteraction.NONE);

        List<ItemEntity> drops = palletsNear(helper, pos);
        helper.assertValueEqual(1, drops.size(), "爆炸应当只掉出 1 个托盘（不双掉）");
        helper.assertValueEqual(id, PalletItem.palletId(drops.get(0).getItem()), "爆炸掉落也要保留 pallet_id");
        helper.succeed();
    }


}
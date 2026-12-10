package io.github.wblnn.mistorage.neoforge;

import io.github.muxue1230.mi.api.MiApi;
import io.github.wblnn.mistorage.MiStorage;
import io.github.wblnn.mistorage.MiStorageIds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(MiStorageIds.MOD_ID)
public final class MiStorageNeoForge {
    private static final Logger LOGGER = LoggerFactory.getLogger("mi_storage");

    public MiStorageNeoForge(IEventBus modBus) {
        modBus.addListener(RegisterCapabilitiesEvent.class, this::onCapabilities);
        MiStorageBlocks.BLOCKS.register(modBus);

        boolean structures = MiApi.structures() != null;
        boolean inventory = MiApi.inventory() != null;
        boolean plc = MiApi.plc() != null;
        LOGGER.info("[mi_storage] Core API 可用性: structures={} inventory={} plc={} materials={}",
                structures, inventory, plc, MiApi.materials() != null);

        if (!structures || !inventory || !plc) {
            LOGGER.error("[mi_storage] Core API 不可用，跳过注册。请确认 mods 里有 Modern Industry Core。");
            return;
        }

        try {
            MiStorage.init();
            MiApi.Internal.markStorageInstalled();
            LOGGER.info("[mi_storage] 注册完成, storage().installed()={}", MiApi.storage().installed());
        } catch (Throwable t) {
            LOGGER.error("[mi_storage] 注册失败", t);
        }
    }

    private void onCapabilities(RegisterCapabilitiesEvent event) {
        // WP4：存取口 / 工业箱方块实体在此注册 ItemHandler 能力
    }
}

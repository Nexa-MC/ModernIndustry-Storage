package io.github.wblnn.mistorage.neoforge.client;

import io.github.wblnn.mistorage.neoforge.MiStorageMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** 客户端专用注册（专用服务器上不会加载这个类）。 */
public final class MiStorageClient {
    private MiStorageClient() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(RegisterMenuScreensEvent.class, MiStorageClient::onScreens);
    }

    private static void onScreens(RegisterMenuScreensEvent event) {
        event.register(MiStorageMenus.CRATE.get(), CrateScreen::new);
    }
}
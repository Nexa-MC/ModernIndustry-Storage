package io.github.wblnn.mistorage.neoforge.client;

import io.github.wblnn.mistorage.neoforge.menu.CrateMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 工业箱界面。 */
public class CrateScreen extends AbstractStorageScreen<CrateMenu> {
    public CrateScreen(CrateMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }
}
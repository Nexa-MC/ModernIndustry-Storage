package io.github.wblnn.mistorage.neoforge.client;

import io.github.wblnn.mistorage.neoforge.menu.AbstractStorageMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * 仓储类 GUI 基类：不依赖贴图，直接画一块底板 + 槽位。
 * 发布前若要美化，只替换这里的 renderBg 即可，子类不用动。
 */
public abstract class AbstractStorageScreen<T extends AbstractStorageMenu> extends AbstractContainerScreen<T> {
    protected static final int PADDING = 8;
    protected static final int SLOT_SIZE = 18;

    protected AbstractStorageScreen(T menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    protected int rows() {
        return (menu.storageSlots() + 8) / 9;
    }

    @Override
    protected void init() {
        this.imageWidth = PADDING * 2 + 9 * SLOT_SIZE;
        this.imageHeight = 18 + rows() * SLOT_SIZE + 14 + 3 * SLOT_SIZE + 4 + 18 + 6;
        this.inventoryLabelY = this.imageHeight - 94;
        super.init();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xC0101010);
        graphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF2B2B2B);
        int slotTop = y + 18;
        int slotBottom = slotTop + rows() * SLOT_SIZE;
        graphics.fill(x + PADDING, slotTop, x + PADDING + 9 * SLOT_SIZE, slotBottom, 0xFF1A1A1A);
        for (int row = 0; row < rows(); row++) {
            for (int col = 0; col < 9; col++) {
                int sx = x + PADDING + col * SLOT_SIZE;
                int sy = slotTop + row * SLOT_SIZE;
                graphics.fill(sx, sy, sx + 16, sy + 16, 0xFF3C3C3C);
            }
        }
    }
}
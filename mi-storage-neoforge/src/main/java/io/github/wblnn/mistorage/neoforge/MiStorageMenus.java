package io.github.wblnn.mistorage.neoforge;

import io.github.wblnn.mistorage.MiStorageIds;

import io.github.wblnn.mistorage.neoforge.menu.CrateMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 菜单类型注册。 */
public final class MiStorageMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, MiStorageIds.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<CrateMenu>> CRATE =
            MENUS.<MenuType<CrateMenu>>register("industrial_crate",
                    () -> IMenuTypeExtension.create((id, inv, buf) -> new CrateMenu(id, inv, buf)));

    private MiStorageMenus() {}
}
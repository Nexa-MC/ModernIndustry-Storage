package io.github.wblnn.mistorage;

import net.minecraft.resources.ResourceLocation;

public final class MiStorageIds {
    public static final String MOD_ID = "mi_storage";

    private MiStorageIds() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}

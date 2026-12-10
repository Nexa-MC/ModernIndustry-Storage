package io.github.wblnn.mistorage.neoforge.block;

import net.minecraft.util.StringRepresentable;

/** 工业箱三档容量：54 / 81 / 108 槽。 */
public enum CrateTier implements StringRepresentable {
    IRON("iron", 54),
    STEEL("steel", 81),
    STAINLESS("stainless", 108);

    private final String name;
    private final int slots;

    CrateTier(String name, int slots) {
        this.name = name;
        this.slots = slots;
    }

    public int slots() {
        return slots;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
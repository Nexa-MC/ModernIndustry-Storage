package io.github.wblnn.mistorage.data;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeEach;

/**
 * 所有碰到注册表（Item / ItemStack）的单测都继承它。
 *
 * <p>{@code BuiltInRegistries} 的类初始化一旦失败就会在整个 JVM 里永久失败，
 * 所以 bootstrap 必须尽量早：静态块兜底一次，每个测试方法前再 ensure 一次。</p>
 */
public abstract class McTestBase {
    private static boolean booted;

    protected McTestBase() {}

    static synchronized void ensure() {
        if (booted) {
            return;
        }
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        booted = true;
    }

    static {
        ensure();
    }

    @BeforeEach
    void bootstrapBeforeEach() {
        ensure();
    }
}
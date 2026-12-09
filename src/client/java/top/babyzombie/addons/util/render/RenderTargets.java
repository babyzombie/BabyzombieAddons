package top.babyzombie.addons.util.render;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.pipeline.TextureTarget;

/**
 * {@link TextureTarget} 的跨版本工厂。
 * <p>26.2 的构造参数是 {@code (name, w, h, useDepth: boolean, colorFormat)}，
 * 26.3 改成 {@code (name, w, h, colorFormat, depthFormat)}。</p>
 */
public final class RenderTargets {
    private RenderTargets() {}

    /** 带深度缓冲的颜色目标（RGBA8 + D32）。 */
    public static TextureTarget colorWithDepth(String name, int width, int height) {
        //? if >=26.3 {
        /*return new TextureTarget(name, width, height, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
        *///?} else {
        return new TextureTarget(name, width, height, true, GpuFormat.RGBA8_UNORM);
        //?}
    }
}
